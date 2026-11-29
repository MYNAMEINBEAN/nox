package dev.noxclient.module.competitor;

import dev.noxclient.module.Category;
import dev.noxclient.module.Module;
import dev.noxclient.setting.Setting;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.vehicle.minecart.MinecartChest;
import net.minecraft.world.entity.vehicle.minecart.MinecartHopper;
import net.minecraft.world.entity.vehicle.minecart.MinecartTNT;
import net.minecraft.world.entity.npc.wanderingtrader.WanderingTrader;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Corz passive hunt-intel + Water AntiTrap merge: spawners, wandering traders,
 *  armor stands, deep players and raid-trap contraption detection (container/hopper
 *  minecarts, armor-stand clusters). */
public class HuntScanner extends Module {
    public static final Map<BlockPos, Integer> HITS = new ConcurrentHashMap<>();
    public static final Map<BlockPos, String> LABELS = new ConcurrentHashMap<>();
    private final Setting.Num radius = add(new Setting.Num("Radius chunks", 5, 1, 12));
    private final Setting.Num rescanSeconds = add(new Setting.Num("Rescan seconds", 8, 2, 60));
    private final Setting.Bool spawners = add(new Setting.Bool("Spawners", true));
    private final Setting.Bool traders = add(new Setting.Bool("Wandering traders", true));
    private final Setting.Bool armorStands = add(new Setting.Bool("Armor stands", true));
    private final Setting.Bool deepPlayers = add(new Setting.Bool("Deep players", true));
    private final Setting.Bool traps = add(new Setting.Bool("Trap contraptions", true));
    private final Map<ChunkPos, Long> scanned = new ConcurrentHashMap<>();

    public HuntScanner() { super("HuntScanner", "Passive spawner/trader/stand/deep-player radar", Category.DONUTSMP); }
    @Override protected void onDisable() { HITS.clear(); LABELS.clear(); scanned.clear(); }

    @Override public void onTick() {
        if (mc.level == null || mc.player == null) return;
        scanEntities();
        scanChunks();
        prune();
    }
    private void scanEntities() {
        java.util.List<BlockPos> stands = new java.util.ArrayList<>();
        for (Entity e : mc.level.entitiesForRendering()) {
            if (traders.on() && e instanceof WanderingTrader) hit(e.blockPosition(), 0xFF55FFFF, "wandering trader");
            else if (e instanceof ArmorStand) {
                if (armorStands.on()) hit(e.blockPosition(), 0xFFFFFF55, "armor stand");
                stands.add(e.blockPosition());
            }
            else if (deepPlayers.on() && e instanceof Player p && p != mc.player && p.getY() < 35)
                hit(e.blockPosition(), 0xFFFF5555, "deep player");
            // Water AntiTrap: chest/hopper minecarts near bases are almost always
            // collection or trap contraptions worth knowing about before raiding.
            else if (traps.on() && (e instanceof MinecartChest || e instanceof MinecartHopper || e instanceof MinecartTNT))
                hit(e.blockPosition(), 0xFFFF8800, "trap minecart");
        }
        // clustered armor stands (3+ within a few blocks) mark kill-traps/arena setups
        if (traps.on() && stands.size() >= 3) {
            for (int i = 0; i < stands.size(); i++) {
                int near = 0;
                for (int j = 0; j < stands.size(); j++)
                    if (i != j && stands.get(i).distSqr(stands.get(j)) < 36) near++;
                if (near >= 2) hit(stands.get(i), 0xFFFF3333, "stand cluster");
            }
        }
    }
    private void scanChunks() {
        long now = System.currentTimeMillis();
        ChunkPos pc = mc.player.chunkPosition();
        int r = radius.intVal();
        for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
            if ((dx * dx + dz * dz) % 5 != (int)(mc.level.getGameTime() % 5)) continue;
            ChunkPos cp = new ChunkPos(pc.x() + dx, pc.z() + dz);
            Long last = scanned.get(cp);
            if (last != null && now - last < rescanSeconds.get() * 1000) continue;
            if (!mc.level.hasChunk(cp.x(), cp.z())) continue;
            scanned.put(cp, now);
            if (!spawners.on()) continue;
            var chunk = mc.level.getChunk(cp.x(), cp.z());
            for (var be : chunk.getBlockEntities().values()) {
                if (be instanceof SpawnerBlockEntity) hit(be.getBlockPos(), 0xFFFFAA00, "spawner");
            }
        }
    }
    private void hit(BlockPos pos, int color, String label) {
        HITS.put(pos.immutable(), color);
        LABELS.put(pos.immutable(), label);
    }
    private void prune() {
        double max = radius.get() * 16 + 32;
        HITS.keySet().removeIf(p -> p.distSqr(mc.player.blockPosition()) > max * max);
        LABELS.keySet().removeIf(p -> !HITS.containsKey(p));
        scanned.keySet().removeIf(c -> Math.abs(c.x() - mc.player.chunkPosition().x()) > radius.intVal() + 3
            || Math.abs(c.z() - mc.player.chunkPosition().z()) > radius.intVal() + 3);
    }
    @Override public String status() { return HITS.size() + " hunt marks"; }
}
