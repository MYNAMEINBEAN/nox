package dev.noxclient.module.competitor;

import dev.noxclient.module.Category;
import dev.noxclient.module.Module;
import dev.noxclient.setting.Setting;
import dev.noxclient.util.Interact;
import dev.noxclient.util.Legitifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Corz combat-meta merge: HitSwap + WTap input reset + shield/mace pressure,
 *  nitro KeepSprint re-press and the Anubis fall-tier mace damage gate. */
public class CombatKit extends Module {
    private final Setting.Bool hitSwap = add(new Setting.Bool("Hit swap", true));
    private final Setting.Bool preferMace = add(new Setting.Bool("Prefer mace while falling", true));
    private final Setting.Bool shieldBreaker = add(new Setting.Bool("Shield pressure", true));
    private final Setting.Bool wTap = add(new Setting.Bool("WTap sprint reset", true));
    private final Setting.Bool keepSprint = add(new Setting.Bool("Keep sprint", true));
    private final Setting.Bool maceModel = add(new Setting.Bool("Mace damage model", true));
    private final Setting.Num cps = add(new Setting.Num("Pressure CPS", 7, 1, 14));
    private final Setting.Num switchBackTicks = add(new Setting.Num("Switch back ticks", 4, 0, 12));
    private int original = -1, restoreIn, releaseForward;
    private boolean forwardWasDown = true;
    private float lastStrength = 1;

    public CombatKit() { super("CombatKit", "Smart weapon selection and shield pressure", Category.COMBAT); risky = true; }

    @Override protected void onDisable() {
        restore();
        if (releaseForward > 0) mc.options.keyUp.setDown(forwardWasDown);
        releaseForward = 0;
    }

    @Override public void onTick() {
        if (mc.player == null || mc.level == null || mc.gameMode == null) return;
        tickWTap();
        if (keepSprint.on()) tickKeepSprint();
        if (restoreIn > 0 && --restoreIn == 0) restore();
        LivingEntity target = mc.crosshairPickEntity instanceof LivingEntity le && le.isAlive() ? le : null;
        if (target == null || !Interact.inAttackReach(target)) return;
        if (hitSwap.on()) selectWeapon(target);
        if (shieldBreaker.on() && target instanceof Player p && p.isBlocking() && axeInHand())
            pressure(target);
        lastStrength = mc.player.getAttackStrengthScale(0);
    }
    private void pressure(LivingEntity target) {
        if (mc.player.getAttackStrengthScale(0) < .95f || !Legitifier.ready(this, cps.get(), .35)) return;
        Interact.aim(target.getEyePosition());
        mc.player.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true);
        mc.gameMode.attack(mc.player, target);
        mark("shield pressure hit");
    }
    private void selectWeapon(LivingEntity target) {
        int wanted = -1;
        if (target instanceof Player p && p.isBlocking()) wanted = findAxe();
        if (wanted < 0 && preferMace.on() && mc.player.fallDistance > 1.4f && maceWorthIt()) wanted = findItem(Items.MACE);
        if (wanted < 0) wanted = bestMelee();
        var inv = mc.player.getInventory();
        if (wanted < 0 || wanted == inv.getSelectedSlot()) return;
        if (original < 0) original = inv.getSelectedSlot();
        inv.setSelectedSlot(wanted);
        mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket(wanted));
        restoreIn = switchBackTicks.intVal();
        mark("hit swap");
    }
    private void restore() {
        if (original < 0 || mc.player == null) return;
        mc.player.getInventory().setSelectedSlot(original);
        mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket(original));
        original = -1;
    }
    /** Anubis MaceModule fall-tier model: bonus is 4*fall up to 3 blocks,
     *  12+2*(fall-3) up to 8, then 22+(fall-8). Only worth swapping when the
     *  expected smash bonus beats a plain sword crit by a real margin. */
    private boolean maceWorthIt() {
        if (!maceModel.on()) return true;
        double fall = mc.player.fallDistance;
        double bonus = fall <= 3 ? 4 * fall : fall <= 8 ? 12 + 2 * (fall - 3) : 22 + (fall - 8);
        return bonus >= 6.0;
    }
    private void tickKeepSprint() {
        // nitro KeepSprint input-only variant: vanilla drops sprint server-side on
        // attack; re-pressing the sprint input right after the hit restores it
        // without touching any packets.
        float now = mc.player.getAttackStrengthScale(0);
        if (lastStrength > .9f && now < .4f && mc.player.isSprinting() == false
            && mc.options.keyUp.isDown() && !mc.player.isShiftKeyDown()) {
            mc.options.keySprint.setDown(false);
            mc.options.keySprint.setDown(true);
        }
    }
    private void tickWTap() {
        if (!wTap.on()) return;
        float now = mc.player.getAttackStrengthScale(0);
        if (lastStrength > .6f && now < .25f && releaseForward == 0) {
            forwardWasDown = mc.options.keyUp.isDown();
            releaseForward = 2 + (int)(Math.random() * 2);
        }
        if (releaseForward > 0) {
            mc.options.keyUp.setDown(false);
            releaseForward--;
            if (releaseForward == 0) mc.options.keyUp.setDown(forwardWasDown);
        }
    }
    private boolean axeInHand() {
        String s = mc.player.getMainHandItem().getItem().toString().toLowerCase(java.util.Locale.ROOT);
        return s.contains("axe");
    }
    private int findAxe() {
        for (int i = 0; i < 9; i++) {
            String s = mc.player.getInventory().getItem(i).getItem().toString().toLowerCase(java.util.Locale.ROOT);
            if (s.contains("axe")) return i;
        }
        return -1;
    }
    private int findItem(net.minecraft.world.item.Item item) {
        for (int i = 0; i < 9; i++) if (mc.player.getInventory().getItem(i).is(item)) return i;
        return -1;
    }
    private int bestMelee() {
        int best = -1; double score = -1;
        for (int i = 0; i < 9; i++) {
            ItemStack st = mc.player.getInventory().getItem(i);
            if (st.isEmpty()) continue;
            String id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(st.getItem()).toString();
            double s = 0;
            if (st.is(Items.MACE)) s = 10;
            else if (id.contains("netherite_sword")) s = 9;
            else if (id.contains("diamond_sword")) s = 8;
            else if (id.contains("netherite_axe")) s = 7.5;
            else if (id.contains("spear")) s = 7;
            else if (id.contains("sword")) s = 6;
            else if (id.contains("axe")) s = 5;
            if (s > score) { score = s; best = i; }
        }
        return best;
    }
    @Override public String status() {
        return mc.crosshairPickEntity != null ? "target pressure" : "weapon ready";
    }
}
