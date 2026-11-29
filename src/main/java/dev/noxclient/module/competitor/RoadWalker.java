package dev.noxclient.module.competitor;

import dev.noxclient.module.Category;
import dev.noxclient.module.Module;
import dev.noxclient.setting.Setting;

/** Simple 67-style persistent forward walk — input state only, no packets. */
public class RoadWalker extends Module {
    private final Setting.Bool sprint = add(new Setting.Bool("Sprint", true));
    private final Setting.Bool jump = add(new Setting.Bool("Auto jump", false));
    public RoadWalker() { super("RoadWalker", "Keeps walking forward", Category.MOVEMENT); }
    @Override public void onTick() {
        if (mc.player == null) return;
        mc.options.keyUp.setDown(true);
        if (sprint.on()) mc.player.setSprinting(true);
        if (jump.on() && mc.player.onGround()) mc.player.jumpFromGround();
    }
    @Override protected void onDisable() { if (mc != null) mc.options.keyUp.setDown(false); }
}
