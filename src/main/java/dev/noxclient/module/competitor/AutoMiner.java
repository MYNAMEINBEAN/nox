package dev.noxclient.module.competitor;

import dev.noxclient.module.Category;
import dev.noxclient.module.Module;
import dev.noxclient.setting.Setting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;

/** Corz AutoMine/area-miner lite: input-only forward mining with edge protection. */
public class AutoMiner extends Module {
    private final Setting.Bool walk = add(new Setting.Bool("Walk forward", true));
    private final Setting.Bool sprint = add(new Setting.Bool("Sprint", false));
    private final Setting.Bool mineEyeLevel = add(new Setting.Bool("Mine eye level", true));
    private final Setting.Bool mineFeetLevel = add(new Setting.Bool("Mine feet level", true));
    private final Setting.Bool edgePause = add(new Setting.Bool("Pause at edges", true));
    private final Setting.Num reach = add(new Setting.Num("Reach blocks", 2.4, 1.2, 4.2));
    private BlockPos mining; private int stuck;

    public AutoMiner() { super("AutoMiner", "Conservative forward tunnel miner", Category.DONUTSMP); risky = true; }

    @Override protected void onDisable() {
        if (mc != null) mc.options.keyUp.setDown(false);
        if (mc != null && mc.gameMode != null) mc.gameMode.stopDestroyBlock();
        mining = null;
    }

    @Override public void onTick() {
        if (mc.player == null || mc.level == null || mc.gameMode == null) return;
        if (dev.noxclient.util.StaffGuard.quiet()) { release(); return; }
        boolean moving = walk.on() && (!edgePause.on() || safeAhead());
        mc.options.keyUp.setDown(moving);
        if (moving && sprint.on()) mc.player.setSprinting(true);
        BlockPos target = target();
        if (target == null) {
            if (mining != null) { mc.gameMode.stopDestroyBlock(); mining = null; }
            if (++stuck > 40 && walk.on()) {
                if (mc.player.onGround()) mc.player.jumpFromGround();
                stuck = 0;
            }
            return;
        }
        stuck = 0;
        if (!target.equals(mining)) {
            mc.gameMode.startDestroyBlock(target, Direction.UP);
            mining = target;
        } else {
            mc.gameMode.continueDestroyBlock(target, Direction.UP);
        }
        mark("mining tunnel");
    }
    private void release() {
        mc.options.keyUp.setDown(false);
        if (mc.gameMode != null) mc.gameMode.stopDestroyBlock();
        mining = null;
    }
    private BlockPos target() {
        var dir = mc.player.getDirection();
        double dist = reach.get();
        int bestScore = -1; BlockPos best = null;
        for (int step = 1; step <= Math.max(1, (int)Math.ceil(dist)); step++) {
            BlockPos base = mc.player.blockPosition().relative(dir, step);
            BlockPos[] ps = mineEyeLevel.on() && mineFeetLevel.on()
                ? new BlockPos[]{base.above(), base}
                : mineEyeLevel.on() ? new BlockPos[]{base.above()} : new BlockPos[]{base};
            for (BlockPos p : ps) {
                var state = mc.level.getBlockState(p);
                if (state.isAir() || state.is(Blocks.BEDROCK)) continue;
                float hardness = state.getDestroySpeed(mc.level, p);
                if (hardness < 0) continue;
                int score = 100 - step * 10 - (p.getY() == base.getY() ? 0 : 2);
                if (score > bestScore) { bestScore = score; best = p; }
            }
            if (best != null) return best;
        }
        return null;
    }
    private boolean safeAhead() {
        var dir = mc.player.getDirection();
        BlockPos floor = mc.player.blockPosition().relative(dir, 2).below();
        for (int i = 0; i < 3; i++) {
            if (!mc.level.getBlockState(floor.below(i)).isAir()) return true;
        }
        return false;
    }
    @Override public String status() { return mining != null ? "mining " + mining.toShortString() : "scanning tunnel face"; }
}
