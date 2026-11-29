package dev.noxclient.util;

import net.minecraft.core.BlockPos;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * Chat coord scraper — players post base/stash coords in public chat on
 * DonutSMP all the time ("meet at 1240 64 -8800", "griefed 500 70 300").
 * Every matching triple becomes an ESP mark + StashIndex entry.
 *
 * Guards against false positives:
 *  - middle number must be a plausible Y (-64..320)
 *  - outers must look like XZ (|v| >= 64 — small triples are prices/times)
 *  - triple deduped for 10 minutes
 *  - the sender's own coords are not excluded — your own messages can also
 *    confirm a location
 */
public final class CoordLeak {
    /** Three ints separated by spaces/commas/slashes/colons. */
    private static final Pattern TRIPLE = Pattern.compile(
        "(-?\\d{2,7})[\\s,/:;|]+(-?\\d{1,3})[\\s,/:;|]+(-?\\d{2,7})");
    /** Two-number "x z" form only counts near coord-ish keywords. */
    private static final Pattern PAIR = Pattern.compile(
        "(-?\\d{2,7})[\\s,/:;|]+(-?\\d{2,7})");
    private static final Pattern KEYWORD = Pattern.compile(
        "(coord|coordenada|kord|cords|location|loc|base|stash|dupe|grief|tp|teleport|come|meet|raid)",
        Pattern.CASE_INSENSITIVE);
    private static final long DEDUP_MS = 600_000;
    private static final Map<Long, Long> seen = new ConcurrentHashMap<>();

    public static void onChat(String text) {
        if (text == null || text.isBlank()) return;
        long now = System.currentTimeMillis();
        seen.values().removeIf(t -> now - t > DEDUP_MS);

        var m = TRIPLE.matcher(text);
        while (m.find()) {
            int x = Integer.parseInt(m.group(1));
            int y = Integer.parseInt(m.group(2));
            int z = Integer.parseInt(m.group(3));
            if (y < -64 || y > 320) continue;              // middle must be Y
            if (Math.abs(x) < 64 && Math.abs(z) < 64) continue; // near-spawn noise
            leak(x, y, z, text, now);
            return;                                       // one hit per message
        }
        // two-number form needs a keyword to count
        if (!KEYWORD.matcher(text).find()) return;
        m = PAIR.matcher(text);
        while (m.find()) {
            int x = Integer.parseInt(m.group(1));
            int z = Integer.parseInt(m.group(2));
            if (Math.abs(x) < 64 || Math.abs(z) < 64) continue;
            if (Math.abs(x) == Math.abs(z) && Math.abs(x) < 1000) continue; // "100 100" junk
            leak(x, 64, z, text, now);
            return;
        }
    }

    private static void leak(int x, int y, int z, String text, long now) {
        long key = (((long) x) << 40) | (((long) z & 0xFFFFFFL) << 16) | (y & 0xFFFF);
        if (seen.putIfAbsent(key, now) != null) return;
        BlockPos pos = new BlockPos(x, y, z);
        EspMarks.put(pos, 0xFF55FFFF, "chat coords");
        StashIndex.add("chat", "chat coords x" + x + " z" + z, pos);
        dev.noxclient.gui.Toasts.pushKeyed("coordleak",
            "◆ coords in chat: " + x + " " + y + " " + z, 0xFF55FFFF, 12_000);
    }

    private CoordLeak() {}
}
