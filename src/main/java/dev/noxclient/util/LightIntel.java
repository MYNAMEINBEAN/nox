package dev.noxclient.util;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.SectionPos;
import net.minecraft.network.protocol.game.ClientboundLightUpdatePacketData;
import net.minecraft.world.level.ChunkPos;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.LongConsumer;

/**
 * Server-light intelligence — the passive channel every top client uses and
 * NOX was missing. We keep OUR OWN copy of the light arrays the server pushes
 * (independent of the client light engine) and derive four signals:
 *
 *  1. ZEROED skylight — a sky-light section the server explicitly sent as
 *     all-zero below surface level means its light engine recomputed that
 *     column = a roof occludes the sky or a cave was sealed = built base.
 *  2. Blocklight diffs — every incoming light update is diffed against the
 *     stored baseline; changed nibbles = the server pushed a light change
 *     there = someone placed/broke/lit blocks (visible through solid walls).
 *  3. Light-5 cells — amethyst buds glow at exactly 5; a light-5 cell at an
 *     air block = hidden bud (server-light leak defeats anti-xray visually)
 *     and also the spawner signature.
 *  4. Deltas decay over time; a chunk that keeps changing = active player.
 *
 * Pure passive listener — zero extra packets.
 */
public final class LightIntel {

    // ---- classification of one skylight payload ----
    public enum SkySig { NORMAL, EMPTY, ZEROED, UNIFORM }

    public static final class ChunkInfo {
        public ChunkPos cp;
        public int zeroedSections;          // ZEROED skylight payloads below surface
        public int changedNibbles;          // blocklight nibbles changed since baseline
        public int sectionsTouched;
        public int maxDelta;                // strongest single-cell light jump
        public long lastChange;
        public int posX, posY, posZ;        // weighted centroid of changed cells
        private double wx, wy, wz;
        public int light5Cells;

        void bumpDelta(int x, int y, int z, int d) {
            changedNibbles++;
            if (d > maxDelta) maxDelta = d;
            wx += x; wy += y; wz += z;
            posX = (int)(wx / changedNibbles); posY = (int)(wy / changedNibbles); posZ = (int)(wz / changedNibbles);
            lastChange = System.currentTimeMillis();
        }
    }

    private static final Map<Long, byte[]> blockLight = new ConcurrentHashMap<>();
    private static final Map<Long, SkySig> skySig = new ConcurrentHashMap<>();
    private static final Map<Long, short[]> light5 = new ConcurrentHashMap<>();
    private static final Map<Long, ChunkInfo> chunks = new ConcurrentHashMap<>();
    private static final Set<Long> dirty = ConcurrentHashMap.newKeySet();
    private static final List<LongConsumer> dirtyListeners = new CopyOnWriteArrayList<>();
    private static final int SURFACE_Y = 62;
    private static final long LRU_MS = 300_000;

    public static void addDirtyListener(LongConsumer l) { dirtyListeners.add(l); }
    public static Map<Long, ChunkInfo> chunks() { return chunks; }
    public static boolean consumeDirty(long chunkKey) { return dirty.remove(chunkKey); }
    public static Set<Long> dirty() { return dirty; }
    public static int skyScore(ChunkPos cp) {
        int s = 0;
        for (var e : chunks.entrySet()) {
            long k = e.getKey();
            if (((int)(k >> 32) ) == cp.x() && ((int)(k & 0xFFFFFFFFL)) == cp.z()) s = Math.max(s, score(e.getValue()));
        }
        return s;
    }
    public static int score(ChunkInfo ci) {
        int s = ci.zeroedSections * 12 + Math.min(20, ci.changedNibbles / 8) + ci.light5Cells * 2;
        if (System.currentTimeMillis() - ci.lastChange < 60_000) s += Math.min(15, ci.changedNibbles / 40);
        return s;
    }

    public static void ingest(int cx, int cz, ClientboundLightUpdatePacketData d, ClientLevel level) {
        if (level == null || d == null) return;
        int base = level.getMinSectionY() - 1;   // light masks index from one section below world
        long ck = ChunkPos.pack(cx, cz);
        ChunkInfo ci = chunks.computeIfAbsent(ck, k -> { ChunkInfo c = new ChunkInfo(); c.cp = new ChunkPos(cx, cz); return c; });

        // ---- skylight classification ----
        List<byte[]> skyData = d.skyUpdates();
        int idx = 0;
        BitSet skyMask = d.skyYMask(), skyEmpty = d.emptySkyYMask();
        for (int i = skyMask.nextSetBit(0); i >= 0; i = skyMask.nextSetBit(i + 1)) {
            int secY = base + i;
            byte[] data = idx < skyData.size() ? skyData.get(idx++) : null;
            long sk = SectionPos.asLong(cx, secY, cz);
            if (data == null) { skySig.put(sk, SkySig.EMPTY); continue; }
            skySig.put(sk, classify(data));
            int top = (secY << 4) + 15;
            if (top < SURFACE_Y && classify(data) == SkySig.ZEROED) {
                ci.zeroedSections++;
                ci.lastChange = System.currentTimeMillis();
                dirty.add(ck); notifyDirty(ck);
            }
        }
        for (int i = skyEmpty.nextSetBit(0); i >= 0; i = skyEmpty.nextSetBit(i + 1))
            skySig.put(SectionPos.asLong(cx, base + i, cz), SkySig.EMPTY);

        // ---- blocklight store + diff + light5 ----
        List<byte[]> blockData = d.blockUpdates();
        idx = 0;
        BitSet blockMask = d.blockYMask(), blockEmpty = d.emptyBlockYMask();
        for (int i = blockMask.nextSetBit(0); i >= 0; i = blockMask.nextSetBit(i + 1)) {
            int secY = base + i;
            byte[] data = idx < blockData.size() ? blockData.get(idx++) : null;
            long sk = SectionPos.asLong(cx, secY, cz);
            if (data == null || data.length != 2048) { blockLight.remove(sk); light5.remove(sk); continue; }
            byte[] prev = blockLight.put(sk, data.clone());
            indexLight5(sk, data, ci);
            if (prev != null && prev.length == 2048) {
                ci.sectionsTouched++;
                int sBase = secY << 4;
                for (int b = 0; b < 2048; b++) {
                    int o = prev[b] & 0xFF, n = data[b] & 0xFF;
                    if (o == n) continue;
                    int lo = (n & 0xF) - (o & 0xF), hi = ((n >> 4) & 0xF) - ((o >> 4) & 0xF);
                    int cell = (b << 1);
                    int x = cx << 4 | (cell & 0xF), y = sBase | (cell >> 8 & 0xF), z = cz << 4 | (cell >> 4 & 0xF);
                    if (lo != 0) ci.bumpDelta(x, y, z, Math.abs(lo));
                    x = cx << 4 | (cell + 1 & 0xF); y = sBase | (cell + 1 >> 8 & 0xF); z = cz << 4 | (cell + 1 >> 4 & 0xF);
                    if (hi != 0) ci.bumpDelta(x, y, z, Math.abs(hi));
                }
                if (ci.changedNibbles > 0) { dirty.add(ck); notifyDirty(ck); }
            }
        }
        for (int i = blockEmpty.nextSetBit(0); i >= 0; i = blockEmpty.nextSetBit(i + 1)) {
            long sk = SectionPos.asLong(cx, base + i, cz);
            blockLight.remove(sk); light5.remove(sk);
        }
    }

    static SkySig classify(byte[] data) {
        boolean allZero = true, allFull = true;
        for (byte b : data) {
            if (b != 0) allZero = false;
            if (b != (byte) 0xFF) allFull = false;
            if (!allZero && !allFull) return SkySig.NORMAL;
        }
        if (allZero) return SkySig.ZEROED;
        if (allFull) return SkySig.UNIFORM;
        return SkySig.NORMAL;
    }

    private static void indexLight5(long sk, byte[] data, ChunkInfo ci) {
        short[] buf = null; int n = 0;
        for (int cell = 0; cell < 4096; cell++) {
            int b = data[cell >> 1] & 0xFF;
            int lv = (cell & 1) == 0 ? b & 0xF : (b >> 4) & 0xF;
            if (lv != 5) continue;
            if (buf == null) buf = new short[16];
            else if (n == buf.length) buf = Arrays.copyOf(buf, buf.length * 2);
            buf[n++] = (short) cell;
        }
        if (n == 0) light5.remove(sk);
        else { light5.put(sk, Arrays.copyOf(buf, n)); ci.light5Cells += n; }
    }

    /** Server-sent blocklight at a block pos, -1 if section unknown. */
    public static int serverLight(int x, int y, int z) {
        byte[] d = blockLight.get(SectionPos.asLong(x >> 4, y >> 4, z >> 4));
        if (d == null) return -1;
        int cell = (y & 15) << 8 | (z & 15) << 4 | (x & 15);
        int b = d[cell >> 1] & 0xFF;
        return (cell & 1) == 0 ? b & 0xF : (b >> 4) & 0xF;
    }

    /** Light-5 cells inside a chunk (hidden buds / spawners). */
    public static List<int[]> light5Cells(int cx, int cz) {
        List<int[]> out = null;
        for (var e : light5.entrySet()) {
            long sk = e.getKey();
            if (SectionPos.x(sk) != cx || SectionPos.z(sk) != cz) continue;
            int sy = SectionPos.y(sk) << 4;
            for (short c : e.getValue()) {
                int cell = c & 0xFFFF;
                if (out == null) out = new ArrayList<>();
                out.add(new int[]{cx << 4 | (cell & 15), sy | (cell >> 8 & 15), cz << 4 | (cell >> 4 & 15)});
            }
        }
        return out == null ? List.of() : out;
    }

    public static SkySig skySig(int x, int y, int z) {
        return skySig.getOrDefault(SectionPos.asLong(x >> 4, y >> 4, z >> 4), SkySig.EMPTY);
    }

    public static void tick(net.minecraft.client.Minecraft mc, int radiusChunks) {
        if (mc.level == null || mc.player == null) { clear(); return; }
        ChunkPos pc = mc.player.chunkPosition();
        long now = System.currentTimeMillis();
        chunks.entrySet().removeIf(e -> {
            ChunkPos c = e.getValue().cp;
            return Math.abs(c.x() - pc.x()) > radiusChunks + 6
                || Math.abs(c.z() - pc.z()) > radiusChunks + 6
                || (now - e.getValue().lastChange > LRU_MS && e.getValue().zeroedSections == 0 && e.getValue().light5Cells == 0);
        });
        blockLight.keySet().removeIf(sk ->
            Math.abs(SectionPos.x(sk) - pc.x()) > radiusChunks + 6 || Math.abs(SectionPos.z(sk) - pc.z()) > radiusChunks + 6);
        skySig.keySet().removeIf(sk ->
            Math.abs(SectionPos.x(sk) - pc.x()) > radiusChunks + 6 || Math.abs(SectionPos.z(sk) - pc.z()) > radiusChunks + 6);
        light5.keySet().removeIf(sk ->
            Math.abs(SectionPos.x(sk) - pc.x()) > radiusChunks + 6 || Math.abs(SectionPos.z(sk) - pc.z()) > radiusChunks + 6);
    }

    /** Test hook: inject a raw section array as if the server sent it. */
    static void testPutBlocklight(int cx, int secY, int cz, byte[] data) {
        blockLight.put(SectionPos.asLong(cx, secY, cz), data);
    }

    private static void notifyDirty(long ck) { for (LongConsumer l : dirtyListeners) l.accept(ck); }

    public static void clear() {
        blockLight.clear(); skySig.clear(); light5.clear(); chunks.clear(); dirty.clear();
    }
}
