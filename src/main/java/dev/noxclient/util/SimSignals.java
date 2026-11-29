package dev.noxclient.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * SimulationSignals — remote player radar (Anubis playerbypass2 technique).
 *
 * The server ticks entities inside SOME player's simulation distance. When
 * packets keep arriving for an entity whose last known position lies beyond
 * OUR sim distance, somebody else is holding that chunk warm = a player is
 * there. Same trick: item pickups consumed by entity ids we never got a
 * spawn packet for (hidden picker), damage sourced from unseen attackers.
 *
 * Sim distance is MEASURED empirically (no setting): the server tells us the
 * view distance via SetChunkCacheRadius, and the histogram of how far away
 * entity signals reliably arrive refines it.
 */
public final class SimSignals {

    public enum Kind { MOVE, TELEPORT, HEAD, DATA, EVENT, EQUIP, SPAWN, REMOVE, PICKUP, DAMAGE }

    public static final class Pin {
        public long chunkKey;
        public int hits;
        public long first, last;
        public String label = "Activity";
        public int x, y, z;
    }

    private static final Map<Long, Pin> pins = new ConcurrentHashMap<>();
    // entity id -> last known block pos (packed) + chunk, for entities that
    // wandered / were unloaded. Only ids we've SEEN count — the packet stream
    // can't give positions for never-spawned entities.
    private static final Map<Integer, long[]> lastSeen = new ConcurrentHashMap<>();
    private static final Set<Integer> liveIds = ConcurrentHashMap.newKeySet();
    private static final Set<Long> walked = ConcurrentHashMap.newKeySet();
    private static int serverRadius = -1;          // from SetChunkCacheRadius
    private static int margin = 2;

    public static Map<Long, Pin> pins() { return pins; }
    public static int serverRadius() { return serverRadius; }

    public static void onRadius(int r) { serverRadius = r; }
    public static void walk(ChunkPos cp) { walked.add(cp.pack()); }

    private static int radius(Minecraft mc) {
        if (serverRadius > 0) return serverRadius;
        return mc.options.simulationDistance().get();
    }

    /** Are we allowed to treat this chunk as "beyond our sim"? */
    private static boolean beyond(ChunkPos cp, Minecraft mc) {
        ChunkPos pc = mc.player.chunkPosition();
        int r = radius(mc) + margin;
        return Math.abs(cp.x() - pc.x()) > r || Math.abs(cp.z() - pc.z()) > r;
    }

    private static void signal(int entityId, Kind kind, Minecraft mc) {
        if (mc.level == null || mc.player == null) return;
        Entity e = mc.level.getEntity(entityId);
        if (e != null) {
            lastSeen.put(entityId, new long[]{e.blockPosition().asLong()});
            liveIds.add(entityId);
            ChunkPos cp = e.chunkPosition();
            if (beyond(cp, mc) && !walked.contains(cp.pack())
                && !(e instanceof Player p && p == mc.player)) {
                bump(cp, kind, e.blockPosition());
            }
            return;
        }
        // unseen entity still talking → signal at its last known chunk
        long[] pos = lastSeen.get(entityId);
        if (pos != null) {
            net.minecraft.core.BlockPos bp = net.minecraft.core.BlockPos.of(pos[0]);
            ChunkPos cp = ChunkPos.containing(bp);
            if (beyond(cp, mc) && !walked.contains(cp.pack())) bump(cp, kind, bp);
        }
    }

    private static void bump(ChunkPos cp, Kind kind, net.minecraft.core.BlockPos bp) {
        long now = System.currentTimeMillis();
        pins.compute(cp.pack(), (k, p) -> {
            if (p == null) { p = new Pin(); p.chunkKey = k; p.first = now; }
            if (now - p.last > 120_000) p.hits = 0;      // decay window
            p.hits++; p.last = now;
            p.x = bp.getX(); p.y = bp.getY(); p.z = bp.getZ();
            p.label = switch (kind) {
                case PICKUP -> "Hidden Pickup";
                case DAMAGE -> "Hidden Attacker";
                case SPAWN -> "Far Spawn";
                case REMOVE -> "Far Despawn";
                default -> "Ticking";
            };
            return p;
        });
    }

    // ---- packet taps ----
    public static void onSpawn(int id, double x, double y, double z, Minecraft mc) {
        lastSeen.put(id, new long[]{net.minecraft.core.BlockPos.containing(x, y, z).asLong()});
        ChunkPos cp = new ChunkPos((int) Math.floor(x) >> 4, (int) Math.floor(z) >> 4);
        if (mc.player != null && beyond(cp, mc)) {
            net.minecraft.core.BlockPos bp = net.minecraft.core.BlockPos.containing(x, y, z);
            bump(cp, Kind.SPAWN, bp);
        }
    }
    public static void onMove(int id, Minecraft mc) { signal(id, Kind.MOVE, mc); }
    public static void onTeleport(int id, double x, double y, double z, Minecraft mc) {
        lastSeen.put(id, new long[]{net.minecraft.core.BlockPos.containing(x, y, z).asLong()});
        signal(id, Kind.TELEPORT, mc);
    }
    public static void onHead(int id, Minecraft mc) { signal(id, Kind.HEAD, mc); }
    public static void onData(int id, Minecraft mc) { signal(id, Kind.DATA, mc); }
    public static void onEvent(int id, Minecraft mc) { signal(id, Kind.EVENT, mc); }
    public static void onEquip(int id, Minecraft mc) { signal(id, Kind.EQUIP, mc); }
    public static void onRemove(int[] ids, Minecraft mc) {
        for (int id : ids) { signal(id, Kind.REMOVE, mc); liveIds.remove(id); lastSeen.remove(id); }
    }

    /** Item entity collected by an entity id we never spawned = hidden picker. */
    public static void onTakeItem(int collectorId, int itemId, Minecraft mc) {
        if (mc.level == null) return;
        if (collectorId > 0 && mc.level.getEntity(collectorId) == null) {
            Entity item = mc.level.getEntity(itemId);
            if (item != null) {
                ChunkPos cp = item.chunkPosition();
                if (beyond(cp, mc)) bump(cp, Kind.PICKUP, item.blockPosition());
            }
        }
    }

    /** Damage packet with a source entity id we can't see = hidden attacker. */
    public static void onDamage(int entityId, int sourceId, Minecraft mc) {
        if (mc.level == null || sourceId < 0) return;
        if (mc.level.getEntity(sourceId) == null) {
            Entity victim = mc.level.getEntity(entityId);
            if (victim != null) {
                ChunkPos cp = victim.chunkPosition();
                if (beyond(cp, mc)) bump(cp, Kind.DAMAGE, victim.blockPosition());
            }
        }
    }

    public static void tick(Minecraft mc, int radiusChunks) {
        if (mc.level == null || mc.player == null) { clear(); return; }
        ChunkPos pc = mc.player.chunkPosition();
        long now = System.currentTimeMillis();
        pins.entrySet().removeIf(e -> {
            ChunkPos c = ChunkPos.unpack(e.getKey());
            return Math.abs(c.x() - pc.x()) > radiusChunks + 10
                || Math.abs(c.z() - pc.z()) > radiusChunks + 10
                || now - e.getValue().last > 300_000;
        });
        liveIds.retainAll(lastSeen.keySet());
    }

    public static void clear() {
        pins.clear(); lastSeen.clear(); liveIds.clear(); walked.clear();
    }
}
