package dev.noxclient.module.competitor;

import dev.noxclient.module.Category;
import dev.noxclient.module.Module;
import dev.noxclient.setting.Setting;
import net.minecraft.world.item.Items;

/** 67-style context elytra/chestplate swap using only legitimate use-item packets. */
public class ElytraKeySwap extends Module {
    private final Setting.Num swapDelay = add(new Setting.Num("Swap delay ticks", 0, 0, 20));
    private final Setting.Bool switchBack = add(new Setting.Bool("Switch back on ground", true));
    private final Setting.Bool rocketAssist = add(new Setting.Bool("Firework assist", false));
    private int cooldown;

    public ElytraKeySwap() { super("ElytraKeySwap", "Swaps chestplate and elytra by movement context", Category.COMBAT); }

    @Override public void onTick() {
        if (mc.player == null || mc.gameMode == null) return;
        if (cooldown > 0) { cooldown--; return; }
        var chest = mc.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST);
        boolean elytra = chest.is(Items.ELYTRA);
        boolean airborne = !mc.player.onGround() && mc.player.getDeltaMovement().y < -0.15;
        if (airborne && !elytra && equip(Items.ELYTRA)) cooldown = Math.max(1, swapDelay.intVal());
        else if (switchBack.on() && mc.player.onGround() && elytra && equip(null)) cooldown = Math.max(1, swapDelay.intVal());
        if (rocketAssist.on() && mc.player.isFallFlying() && mc.player.tickCount % 30 == 0) useHotbar(Items.FIREWORK_ROCKET);
    }
    private boolean equip(net.minecraft.world.item.Item wanted) {
        var inv = mc.player.getInventory();
        for (int i = 0; i < 9; i++) {
            var st = inv.getItem(i);
            var eq = st.get(net.minecraft.core.component.DataComponents.EQUIPPABLE);
            boolean hit = wanted != null ? st.is(wanted)
                : eq != null && eq.slot() == net.minecraft.world.entity.EquipmentSlot.CHEST && !st.is(Items.ELYTRA);
            if (!hit) continue;
            int prev = inv.getSelectedSlot(); inv.setSelectedSlot(i);
            mc.gameMode.useItem(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND);
            inv.setSelectedSlot(prev); mark("chest item swapped"); return true;
        }
        return false;
    }
    private void useHotbar(net.minecraft.world.item.Item item) {
        var inv = mc.player.getInventory();
        for (int i = 0; i < 9; i++) if (inv.getItem(i).is(item)) {
            int prev = inv.getSelectedSlot(); inv.setSelectedSlot(i);
            mc.gameMode.useItem(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND);
            inv.setSelectedSlot(prev); return;
        }
    }
}
