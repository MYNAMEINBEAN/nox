package dev.noxclient.module.competitor;

import dev.noxclient.module.Category;
import dev.noxclient.module.Module;
import dev.noxclient.setting.Setting;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Merged Anubis/67 storage ESP: typed filters, hide-opened, range-limited scan. */
public class ContainerESP extends Module {
    public static final Map<BlockPos, Integer> HITS = new ConcurrentHashMap<>();
    private final Setting.Num range = add(new Setting.Num("Range blocks", 128, 16, 256));
    private final Setting.Bool chests = add(new Setting.Bool("Chests", true));
    private final Setting.Bool shulkers = add(new Setting.Bool("Shulkers", true));
    private final Setting.Bool barrels = add(new Setting.Bool("Barrels", true));
    private final Setting.Bool furnaces = add(new Setting.Bool("Furnaces", false));
    private final Setting.Bool hoppers = add(new Setting.Bool("Hoppers", true));
    public final Setting.Bool tracers = add(new Setting.Bool("Tracers", false));
    public final Setting.Bool hideOpened = add(new Setting.Bool("Hide opened", false));
    private final java.util.Map<ChunkPos, Long> scanned = new java.util.HashMap<>();
    private final java.util.Set<BlockPos> opened = java.util.concurrent.ConcurrentHashMap.newKeySet();

    public ContainerESP() { super("ContainerESP", "Chests, barrels and shulkers through walls", Category.RENDER); }

    public static void noteOpened(BlockPos pos) {
        var inst = dev.noxclient.NoxClient.INSTANCE;
        if (inst != null && inst.modules.get("ContainerESP") instanceof ContainerESP c) c.opened.add(pos.immutable());
    }

    @Override public void onTick() {
        if (mc.level == null || mc.player == null) return;
        ChunkPos pc = mc.player.chunkPosition();
        int r = Math.max(1, range.intVal() >> 4);
        long now = System.currentTimeMillis();
        int lim = r + 1;
        HITS.keySet().removeIf(p -> Math.abs((p.getX() >> 4) - pc.x()) > lim || Math.abs((p.getZ() >> 4) - pc.z()) > lim);
        scanned.keySet().removeIf(c -> Math.abs(c.x() - pc.x()) > lim || Math.abs(c.z() - pc.z()) > lim);
        int budget = 2;
        outer:
        for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
            ChunkPos cp = new ChunkPos(pc.x() + dx, pc.z() + dz);
            Long at = scanned.get(cp);
            if ((at != null && now - at < 15000) || !mc.level.hasChunk(cp.x(), cp.z())) continue;
            scanned.put(cp, now);
            if (--budget < 0) break outer;
            var chunk = mc.level.getChunk(cp.x(), cp.z());
            for (var be : chunk.getBlockEntities().values()) {
                var b = be.getBlockState().getBlock(); int col = 0;
                if ((b == Blocks.CHEST || b == Blocks.TRAPPED_CHEST) && chests.on()) col = 0xFFFF4545;
                else if (b == Blocks.ENDER_CHEST && chests.on()) col = 0xFF40E0FF;
                else if (b instanceof ShulkerBoxBlock && shulkers.on()) col = 0xFFB44DFF;
                else if (b == Blocks.BARREL && barrels.on()) col = 0xFFFFAA40;
                else if ((b == Blocks.FURNACE || b == Blocks.BLAST_FURNACE || b == Blocks.SMOKER) && furnaces.on()) col = 0xFFAAAAAA;
                else if ((b == Blocks.HOPPER || b == Blocks.DROPPER || b == Blocks.DISPENSER || b == Blocks.CRAFTER) && hoppers.on()) col = 0xFF7AE08A;
                if (col != 0) {
                    var pos = be.getBlockPos().immutable();
                    if (!(hideOpened.on() && opened.contains(pos))) HITS.put(pos, col);
                    else HITS.remove(pos);
                }
            }
        }
    }
    @Override protected void onDisable() { HITS.clear(); scanned.clear(); }
    @Override public String status() { return HITS.size() + " containers"; }
}
