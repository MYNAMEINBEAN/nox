package dev.noxclient.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunkSection;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * PaletteLeak — passive anti-xray defeat (Anubis NetheriteChunkTracker /
 * AmethystBypassModule technique, no packets needed).
 *
 * Server-side ore obfuscators swap the CELL entries of hidden blocks but
 * frequently leave the hidden block's state id inside the section PALETTE
 * (they'd have to re-encode the container to strip it). So: a section whose
 * block-state palette *mentions* ancient_debris / budding amethyst / buds
 * while the cells never use it = a hidden block was there on the wire.
 *
 * The client's own LevelChunkSection keeps the exact wire palette after
 * chunk decode, so maybeHas()+count() on it recovers the same signal the
 * raw-buffer parsers get — zero allocation, zero packets.
 */
public final class PaletteLeak {

    public static final class Leak {
        public ChunkPos cp;
        public int sectionY;
        public int kind;              // 0=debris 1=amethyst
        public long at;
    }

    private static final Map<Long, List<Leak>> leaks = new ConcurrentHashMap<>();
    private static final Set<Long> scanned = ConcurrentHashMap.newKeySet();
    private static final long TTL_MS = 240_000;

    private static final java.util.function.Predicate<BlockState> DEBRIS =
        st -> st.is(Blocks.ANCIENT_DEBRIS);
    private static final java.util.function.Predicate<BlockState> AMETHYST =
        st -> st.is(Blocks.BUDDING_AMETHYST) || st.is(Blocks.AMETHYST_CLUSTER)
            || st.is(Blocks.LARGE_AMETHYST_BUD) || st.is(Blocks.MEDIUM_AMETHYST_BUD)
            || st.is(Blocks.SMALL_AMETHYST_BUD);

    public static Map<Long, List<Leak>> leaks() { return leaks; }
    public static boolean antiXraySuspected() { return !leaks.isEmpty(); }

    /** Scan a freshly-applied chunk (call right after chunk load). */
    public static void scanChunk(ClientLevel level, int cx, int cz) {
        long ck = ChunkPos.pack(cx, cz);
        if (!scanned.add(ck)) return;
        var chunk = level.getChunkSource().getChunk(cx, cz, false);
        if (chunk == null) return;
        List<Leak> found = null;
        int minY = chunk.getMinSectionY();
        LevelChunkSection[] secs = chunk.getSections();
        for (int s = 0; s < secs.length; s++) {
            var sec = secs[s];
            if (sec == null || sec.hasOnlyAir()) continue;
            int secY = minY + s;
            int kind = -1;
            if (sec.maybeHas(DEBRIS)) {
                int[] cells = {0};
                sec.getStates().count((st, n) -> { if (DEBRIS.test(st)) cells[0] += n; });
                if (cells[0] == 0) kind = 0;   // palette mentions debris, no cell uses it
            }
            if (kind < 0 && sec.maybeHas(AMETHYST)) {
                int[] cells = {0};
                sec.getStates().count((st, n) -> { if (AMETHYST.test(st)) cells[0] += n; });
                if (cells[0] == 0) kind = 1;
            }
            if (kind >= 0) {
                Leak l = new Leak();
                l.cp = new ChunkPos(cx, cz); l.sectionY = secY; l.kind = kind;
                l.at = System.currentTimeMillis();
                if (found == null) found = new ArrayList<>(4);
                found.add(l);
            }
        }
        if (found != null) leaks.merge(ck, found, (a, b) -> { a.addAll(b); return a; });
        else leaks.remove(ck);
    }

    /** Re-mark a chunk dirty so the next chunk packet re-checks it. */
    public static void invalidate(int cx, int cz) { scanned.remove(ChunkPos.pack(cx, cz)); }

    public static List<Leak> chunkLeaks(ChunkPos cp) {
        return leaks.getOrDefault(cp.pack(), List.of());
    }

    public static void tick(Minecraft mc, int radiusChunks) {
        if (mc.level == null || mc.player == null) { clear(); return; }
        ChunkPos pc = mc.player.chunkPosition();
        long now = System.currentTimeMillis();
        leaks.entrySet().removeIf(e -> {
            ChunkPos c = ChunkPos.unpack(e.getKey());
            if (Math.abs(c.x() - pc.x()) > radiusChunks + 6
                || Math.abs(c.z() - pc.z()) > radiusChunks + 6) return true;
            e.getValue().removeIf(l -> now - l.at > TTL_MS);
            return e.getValue().isEmpty();
        });
    }

    public static void clear() { leaks.clear(); scanned.clear(); }
}
