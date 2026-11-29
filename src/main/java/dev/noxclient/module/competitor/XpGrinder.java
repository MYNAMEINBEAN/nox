package dev.noxclient.module.competitor;

import dev.noxclient.module.Category;
import dev.noxclient.module.Module;
import dev.noxclient.setting.Setting;
import dev.noxclient.util.Legitifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;

/** Corz AutoXP concept: consume experience bottles at human, variable pace. */
public class XpGrinder extends Module {
    private final Setting.Num cps = add(new Setting.Num("Throws per second", 3.2, .5, 8));
    private final Setting.Bool autoSelect = add(new Setting.Bool("Auto select", true));
    private final Setting.Bool restoreSlot = add(new Setting.Bool("Restore slot", true));
    private final Setting.Bool onlyWhenStationary = add(new Setting.Bool("Only stationary", false));
    private int lastSlot = -1, cooldown;

    public XpGrinder() { super("XpGrinder", "Human-paced XP bottle throwing", Category.DONUTSMP); }

    @Override protected void onEnable() { lastSlot = -1; cooldown = 10; }

    @Override public void onTick() {
        if (mc.player == null || mc.gameMode == null) return;
        if (dev.noxclient.util.StaffGuard.quiet()) return;
        if (onlyWhenStationary.on() && mc.player.getDeltaMovement().horizontalDistanceSqr() > .0004) return;
        if (cooldown-- > 0) return;
        var inv = mc.player.getInventory();
        int slot = inv.getSelectedItem().is(Items.EXPERIENCE_BOTTLE) ? inv.getSelectedSlot() : findBottle();
        if (slot < 0) { restore(); cooldown = 20; return; }
        if (!Legitifier.ready(this, cps.get(), .35)) return;
        if (inv.getSelectedSlot() != slot) {
            if (!autoSelect.on()) return;
            if (lastSlot < 0) lastSlot = inv.getSelectedSlot();
            inv.setSelectedSlot(slot);
            mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket(slot));
            cooldown = 2 + (int)(Math.random() * 3);
            return;
        }
        mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
        mc.player.swing(InteractionHand.MAIN_HAND, net.minecraft.world.item.component.SwingAnimation.DEFAULT, true);
        mark("threw xp bottle");
        cooldown = 2 + (int)(Math.random() * 5);
    }

    private int findBottle() {
        var inv = mc.player.getInventory();
        for (int i = 0; i < 9; i++) if (inv.getItem(i).is(Items.EXPERIENCE_BOTTLE)) return i;
        return -1;
    }
    private void restore() {
        if (!restoreSlot.on() || lastSlot < 0 || mc.player == null) return;
        mc.player.getInventory().setSelectedSlot(lastSlot);
        mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket(lastSlot));
        lastSlot = -1;
    }
    @Override protected void onDisable() { restore(); }
    @Override public String status() {
        if (mc.player == null) return "off";
        return mc.player.getInventory().getSelectedItem().is(Items.EXPERIENCE_BOTTLE) || findBottle() >= 0 ? "bottles ready" : "no xp bottles in hotbar";
    }
}
