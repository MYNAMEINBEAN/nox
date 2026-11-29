package dev.noxclient.module.competitor;

import dev.noxclient.module.Category;
import dev.noxclient.module.Module;
import dev.noxclient.setting.Setting;
import net.minecraft.client.player.RemotePlayer;

/** 67-style detached camera: smooth free look/scout while the body stays put. */
public class CameraDetach extends Module {
    public final Setting.Num speed = add(new Setting.Num("Speed", 1.0, .1, 5.0));
    public final Setting.Num vertical = add(new Setting.Num("Vertical multiplier", 1.0, .2, 5.0));
    public final Setting.Bool smoothing = add(new Setting.Bool("Smoothing", true));
    public final Setting.Bool bodyKeys = add(new Setting.Bool("Body uses movement keys", false));
    public final Setting.Num lookSensitivity = add(new Setting.Num("Look sensitivity", .5, .1, 2.0));
    private RemotePlayer cam;
    private double vx, vy, vz;

    public CameraDetach() { super("CameraDetach", "Detached spectator camera", Category.MOVEMENT); }

    @Override protected void onEnable() {
        if (mc.player == null || mc.level == null) { setEnabled(false); return; }
        cam = new RemotePlayer(mc.level, mc.player.getGameProfile());
        cam.setPos(mc.player.getX(), mc.player.getY() + 1.62, mc.player.getZ());
        cam.setYRot(mc.player.getYRot()); cam.setXRot(mc.player.getXRot());
        mc.setCameraEntity(cam);
    }
    @Override public void onTick() {
        if (cam == null || mc.player == null) return;
        cam.setYRot(mc.player.getYRot()); cam.setXRot(mc.player.getXRot());
        var mv = mc.player.input.getMoveVector();
        double s = speed.get() * .5;
        float yaw = (float)Math.toRadians(cam.getYRot());
        double fx = -Math.sin(yaw), fz = Math.cos(yaw), rx = fz, rz = -fx;
        double tx = (fx * mv.y + rx * mv.x) * s;
        double ty = (mc.options.keyJump.isDown() ? s : mc.options.keyShift.isDown() ? -s : 0) * vertical.get();
        double tz = (fz * mv.y + rz * mv.x) * s;
        if (smoothing.on()) { vx += (tx - vx) * .35; vy += (ty - vy) * .35; vz += (tz - vz) * .35; }
        else { vx = tx; vy = ty; vz = tz; }
        cam.setPos(cam.getX() + vx, cam.getY() + vy, cam.getZ() + vz);
    }
    @Override protected void onDisable() {
        if (mc.player != null) mc.setCameraEntity(mc.player);
        cam = null; vx = vy = vz = 0;
    }
    @Override public String status() { return cam == null ? "inactive" : "camera " + cam.blockPosition().toShortString(); }
}
