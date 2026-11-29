package dev.noxclient.module.competitor;

import dev.noxclient.module.Category;
import dev.noxclient.module.Module;
import dev.noxclient.setting.Setting;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Multi-signal basefinding scanner: weighted growth inference (67/Anubis)
 *  fused with Water TuffChunkV2-style statistical player-construction signals
 *  (surface tuff, redstone components) and block-entity density. */
public class GrowthChunkScan extends Module {
    public static final Map<ChunkPos, Integer> SCORES = new ConcurrentHashMap<>();
    public static final Map<ChunkPos, String> REASONS = new ConcurrentHashMap<>();
    private final Setting.Num sensitivity = add(new Setting.Num("Sensitivity", 3, 1, 10));
    private final Setting.Bool growth = add(new Setting.Bool("Growth signals", true));
    private final Setting.Bool construction = add(new Setting.Bool("Construction signals", true));
    private final Setting.Bool blockEntities = add(new Setting.Bool("Block entity density", true));
    private final Setting.Num scanSpeed = add(new Setting.Num("Chunks per tick", 8, 2, 24));
    private final java.util.Map<ChunkPos, Long> scanned = new java.util.HashMap<>();
    public GrowthChunkScan() { super("GrowthChunkScan", "Multi-signal unnatural chunk evidence", Category.DONUTSMP); }

    @Override public void onTick() {
        if (mc.level == null || mc.player == null) return;
        ChunkPos pc = mc.player.chunkPosition();
        long now = System.currentTimeMillis();
        int rad = 8;
        SCORES.keySet().removeIf(c -> Math.abs(c.x() - pc.x()) > rad + 2 || Math.abs(c.z() - pc.z()) > rad + 2);
        REASONS.keySet().removeIf(c -> !SCORES.containsKey(c));
        int budget = scanSpeed.intVal();
        for (int dx = -rad; dx <= rad && budget > 0; dx++) for (int dz = -rad; dz <= rad && budget > 0; dz++) {
            ChunkPos cp = new ChunkPos(pc.x() + dx, pc.z() + dz);
            Long at = scanned.get(cp);
            if ((at != null && now - at < 12000) || !mc.level.hasChunk(cp.x(), cp.z())) continue;
            scanned.put(cp, now); budget--;
            int score = scan(cp);
            if (score >= sensitivity.intVal() * 5) SCORES.put(cp, score); else { SCORES.remove(cp); REASONS.remove(cp); }
        }
    }

    private int scan(ChunkPos cp) {
        int score = 0;
        StringBuilder why = new StringBuilder();
        int x0 = cp.getMinBlockX(), z0 = cp.getMinBlockZ();
        int minY = mc.level.getMinY(), maxY = Math.min(mc.level.getMaxY(), 96);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int tuffHigh = 0, redstone = 0;
        for (int x = 0; x < 16; x += 2) for (int z = 0; z < 16; z += 2)
            for (int y = minY; y < maxY; y += 3) {
                pos.set(x0 + x, y, z0 + z);
                var b = mc.level.getBlockState(pos).getBlock();
                if (growth.on()) {
                    if (b == Blocks.AMETHYST_CLUSTER || b == Blocks.LARGE_AMETHYST_BUD) score += 12;
                    else if (b == Blocks.KELP || b == Blocks.BAMBOO) score += 3;
                    else if (b == Blocks.SWEET_BERRY_BUSH) score += 3;
                    else if (b == Blocks.VINE) score += 2;
                    else if (b == Blocks.POINTED_DRIPSTONE) score += 4;
                }
                if (construction.on()) {
                    // Water TuffChunkV2: tuff far above its natural deepslate-band generation
                    // is almost always player-placed base construction.
                    if (b == Blocks.TUFF && y > 0) tuffHigh++;
                    // redstone infrastructure never generates in the world: pure player evidence
                    else if (b == Blocks.REPEATER || b == Blocks.COMPARATOR) redstone += 3;
                    else if (b == Blocks.REDSTONE_WIRE || b == Blocks.OBSERVER) redstone += 2;
                    else if (b == Blocks.PISTON || b == Blocks.STICKY_PISTON || b == Blocks.HOPPER) redstone += 2;
                }
            }
        if (tuffHigh > 0) { score += Math.min(30, tuffHigh * 6); why.append("tuff x").append(tuffHigh).append(' '); }
        if (redstone > 0) { score += Math.min(40, redstone * 4); why.append("redstone ").append(redstone).append(' '); }
        if (score >= 12 && why.length() == 0) why.append("growth");
        if (blockEntities.on() && mc.level.hasChunk(cp.x(), cp.z())) {
            int bes = mc.level.getChunk(cp.x(), cp.z()).getBlockEntities().size();
            // stacked storage columns / dense container rooms are a classic base signature
            if (bes >= 8) { int add = Math.min(40, (bes - 6) * 4); score += add; why.append("be x").append(bes); }
        }
        if (score > 0 && why.length() > 0) REASONS.put(cp, why.toString().trim());
        return score;
    }

    @Override public String status() { return SCORES.size() + " suspicious chunks"; }
}
