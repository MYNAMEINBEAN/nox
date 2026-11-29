package dev.noxclient.module.competitor;

import dev.noxclient.module.Category;
import dev.noxclient.module.Module;
import dev.noxclient.setting.Setting;
import dev.noxclient.util.MoveGuard;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** 67-style smooth aim assist — rotations ride vanilla packets via MoveGuard. */
public class LegitAim extends Module {
    private final Setting.Num range = add(new Setting.Num("Range", 4.0, 1.0, 8.0));
    private final Setting.Num speed = add(new Setting.Num("Speed", 4.0, 1.0, 10.0));
    private final Setting.Num smooth = add(new Setting.Num("Smoothness", 6.0, 1.0, 10.0));
    private final Setting.Num fov = add(new Setting.Num("FOV", 120, 10, 180));
    private final Setting.Bool vertical = add(new Setting.Bool("Vertical", true));
    private final Setting.Bool players = add(new Setting.Bool("Players", true));
    private final Setting.Bool hostiles = add(new Setting.Bool("Hostiles", false));
    private final Setting.Bool wallCheck = add(new Setting.Bool("Wall check", true));
    private final Setting.Bool sticky = add(new Setting.Bool("Sticky target", true));
    private final Setting.Mode part = add(new Setting.Mode("Target", "Body", "Body", "Head", "Feet", "Nearest"));
    private LivingEntity target;

    public LegitAim() { super("LegitAim", "Smooth humanized aim assist", Category.COMBAT); risky = true; }

    @Override public void onTick() {
        if (mc.player == null || mc.level == null) { target = null; return; }
        if (!valid(target)) target = acquire();
        if (target == null) return;
        Vec3 eye = mc.player.getEyePosition();
        Vec3 aim = target.getEyePosition();
        if ("Body".equals(part.get())) aim = target.position().add(0, target.getBbHeight() * .55, 0);
        else if ("Feet".equals(part.get())) aim = target.position().add(0, .2, 0);
        else if ("Nearest".equals(part.get())) aim = target.getBoundingBox().getCenter();
        double dx = aim.x - eye.x, dz = aim.z - eye.z, dy = aim.y - eye.y;
        float wantYaw = (float)(Math.toDegrees(Math.atan2(dz, dx)) - 90);
        float wantPitch = (float)-Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
        float yawDelta = net.minecraft.util.Mth.wrapDegrees(wantYaw - mc.player.getYRot());
        if (Math.abs(yawDelta) > fov.get()) return;
        float strength = (float)Math.max(.04, Math.min(.35, speed.get() / Math.max(1.0, smooth.get()) * .055));
        float yaw = mc.player.getYRot() + yawDelta * strength;
        float pitch = mc.player.getXRot();
        if (vertical.on()) pitch += net.minecraft.util.Mth.wrapDegrees(wantPitch - pitch) * strength;
        MoveGuard.requestRot(yaw, net.minecraft.util.Mth.clamp(pitch, -89f, 89f));
    }

    private LivingEntity acquire() {
        LivingEntity best = null; double bd = Double.MAX_VALUE;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof LivingEntity le) || e == mc.player || !le.isAlive()) continue;
            if (le instanceof Player && !players.on()) continue;
            if (!(le instanceof Player) && (!hostiles.on() || !(le instanceof Monster))) continue;
            double d = mc.player.distanceToSqr(le);
            if (d > range.get() * range.get() || d >= bd) continue;
            if (wallCheck.on() && !mc.player.hasLineOfSight(le)) continue;
            bd = d; best = le;
        }
        return best;
    }

    private boolean valid(LivingEntity le) {
        if (!sticky.on()) return false;
        return le != null && le.isAlive() && mc.player != null
            && mc.player.distanceToSqr(le) <= range.get() * range.get()
            && (!wallCheck.on() || mc.player.hasLineOfSight(le));
    }

    @Override public String status() { return target == null ? "no target" : "tracking " + target.getName().getString(); }
}
