package dev.noxclient.module.competitor;

import dev.noxclient.module.Category;
import dev.noxclient.module.Module;
import dev.noxclient.setting.Setting;
import dev.noxclient.util.Legitifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** 67/Corz-style crosshair trigger with acquire dwell, jitter and miss chance. */
public class CrosshairTrigger extends Module {
    private final Setting.Num minDelay = add(new Setting.Num("Min delay ms", 90, 0, 400));
    private final Setting.Num maxDelay = add(new Setting.Num("Max delay ms", 140, 20, 700));
    private final Setting.Bool playersOnly = add(new Setting.Bool("Players only", true));
    private final Setting.Bool weaponOnly = add(new Setting.Bool("Weapon only", false));
    private final Setting.Bool onlyCrit = add(new Setting.Bool("Only crit charge", false));
    private final Setting.Bool shieldCheck = add(new Setting.Bool("Shield check", false));
    private final Setting.Num dwellMs = add(new Setting.Num("Acquire dwell ms", 110, 0, 600));
    private final Setting.Num missPct = add(new Setting.Num("Human miss %", 8, 0, 40));
    private int targetId = -1; private long targetSince, nextAt;
    private final java.util.Random rnd = new java.util.Random();

    public CrosshairTrigger() { super("CrosshairTrigger", "Human-timed attacks on crosshair targets", Category.COMBAT); risky = true; }

    @Override public void onTick() {
        if (mc.player == null || mc.level == null || mc.gameMode == null) { targetId = -1; return; }
        if (!(mc.crosshairPickEntity instanceof LivingEntity le) || !le.isAlive()) { targetId = -1; return; }
        if (playersOnly.on() && !(le instanceof Player)) return;
        if (weaponOnly.on()) {
            String item = mc.player.getMainHandItem().toString().toLowerCase(java.util.Locale.ROOT);
            if (!item.contains("sword") && !item.contains("axe") && !item.contains("mace")) return;
        }
        if (onlyCrit.on() && mc.player.getAttackStrengthScale(0) < .95f) return;
        if (shieldCheck.on() && le instanceof Player p && p.isBlocking()) return;
        long now = System.currentTimeMillis();
        if (le.getId() != targetId) { targetId = le.getId(); targetSince = now; return; }
        if (now - targetSince < dwellMs.get()) return;
        if (now < nextAt) return;
        if (rnd.nextDouble() * 100 < missPct.get()) { schedule(now); return; }
        if (!Legitifier.ready(this, 12, .35)) return;
        mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND,
            net.minecraft.world.item.component.SwingAnimation.DEFAULT, true);
        mc.gameMode.attack(mc.player, le);
        mark("crosshair hit");
        schedule(now);
    }
    private void schedule(long now) {
        double a = minDelay.get(), b = Math.max(a, maxDelay.get());
        nextAt = now + (long)(a + rnd.nextDouble() * (b - a));
    }
    @Override public String status() { return targetId >= 0 ? "target acquired" : "waiting for crosshair target"; }
}
