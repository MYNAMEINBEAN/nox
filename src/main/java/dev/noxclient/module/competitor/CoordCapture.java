package dev.noxclient.module.competitor;

import dev.noxclient.module.Category;
import dev.noxclient.module.Module;
import dev.noxclient.setting.Setting;
import com.mojang.blaze3d.platform.InputConstants;

/** Anubis/67/Corz coordinate snap workflow: key copies rounded exact coords. */
public class CoordCapture extends Module {
    private final Setting.Bind key = add(new Setting.Bind("Copy key", InputConstants.KEY_C));
    private final Setting.Bool includeDimension = add(new Setting.Bool("Include dimension", true));
    private final Setting.Bool netherConvert = add(new Setting.Bool("Nether conversion", true));
    private final Setting.Bool toast = add(new Setting.Bool("Toast", true));
    private boolean was;
    public CoordCapture() { super("CoordCapture", "Copies coordinates with one key", Category.DONUTSMP); }
    @Override public void onTick() {
        if (mc.player == null || mc.level == null) return;
        boolean down = key.get() > 0 && (InputConstants.isKeyDown(key.get()) || dev.noxclient.module.ModuleManager.FAKE_KEYS.contains(key.get()));
        if (!down || was) { was = down; return; }
        was = true;
        var p = mc.player.blockPosition();
        String s = p.getX() + " " + p.getY() + " " + p.getZ();
        if (netherConvert.on()) {
            boolean nether = mc.level.dimension().toString().contains("nether");
            s += nether ? " | overworld " + p.getX() * 8 + " " + p.getZ() * 8 : " | nether " + p.getX() / 8 + " " + p.getZ() / 8;
        }
        if (includeDimension.on()) s += " | " + mc.level.dimension().identifier().getPath();
        mc.keyboardHandler.setClipboard(s);
        if (toast.on()) dev.noxclient.gui.Toasts.push("Copied coords", 0xFF9AD5FF);
        mark("copied coords");
    }
}
