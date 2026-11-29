package dev.noxclient.module.competitor;

import dev.noxclient.module.Category;
import dev.noxclient.module.Module;
import dev.noxclient.setting.Setting;
import dev.noxclient.util.Legitifier;
import net.minecraft.world.item.Items;

/** 67-style offhand totem restock with human reaction dwell and hotbar preference. */
public class TotemGuard extends Module {
    private final Setting.Num delay = add(new Setting.Num("Action CPS", 6, 1, 15));
    private final Setting.Bool hotbarFirst = add(new Setting.Bool("Hotbar first", true));
    private final Setting.Num hotbarSlot = add(new Setting.Num("Preferred hotbar slot", 1, 1, 9));
    private final Setting.Num reactionMs = add(new Setting.Num("Reaction ms", 220, 0, 1500));
    private final Setting.Num jitterMs = add(new Setting.Num("Reaction jitter ms", 180, 0, 800));
    private final Setting.Bool force = add(new Setting.Bool("Force replace non-totem", false));
    private long emptySince = -1, reactAt;
    private final java.util.Random rnd = new java.util.Random();

    public TotemGuard() { super("TotemGuard", "Restocks totems into the offhand", Category.COMBAT); }

    @Override public void onTick() {
        if (mc.player == null || mc.gameMode == null) return;
        boolean has = mc.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING);
        if (has || (!force.on() && !mc.player.getOffhandItem().isEmpty())) { emptySince = -1; return; }
        long now = System.currentTimeMillis();
        if (emptySince < 0) { emptySince = now; reactAt = now + (long)(reactionMs.get() + rnd.nextDouble() * jitterMs.get()); return; }
        if (now < reactAt || !Legitifier.ready(this, delay.get(), .4)) return;
        int preferred = hotbarSlot.intVal() - 1;
        if (hotbarFirst.on() && preferred >= 0 && mc.player.getInventory().getItem(preferred).is(Items.TOTEM_OF_UNDYING)) {
            swapHotbar(preferred); return;
        }
        for (int i = 0; i < 9; i++) if (mc.player.getInventory().getItem(i).is(Items.TOTEM_OF_UNDYING)) {
            swapHotbar(i); return;
        }
        if (!(mc.gui.screen() instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>)) return;
        for (int i = 9; i < 36; i++) if (mc.player.getInventory().getItem(i).is(Items.TOTEM_OF_UNDYING)) {
            mc.gameMode.handleContainerInput(mc.player.inventoryMenu.containerId, i, 0,
                net.minecraft.world.inventory.ContainerInput.PICKUP, mc.player);
            mc.gameMode.handleContainerInput(mc.player.inventoryMenu.containerId, 45, 0,
                net.minecraft.world.inventory.ContainerInput.PICKUP, mc.player);
            mark("inventory totem moved"); return;
        }
    }
    private void swapHotbar(int slot) {
        var inv = mc.player.getInventory();
        int prev = inv.getSelectedSlot();
        mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket(slot));
        inv.setSelectedSlot(slot);
        mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundPlayerActionPacket(
            net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action.SWAP_ITEM_WITH_OFFHAND,
            net.minecraft.core.BlockPos.ZERO, net.minecraft.core.Direction.DOWN));
        mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket(prev));
        inv.setSelectedSlot(prev);
        mark("hotbar totem swapped");
    }
    @Override public String status() {
        return mc.player != null && mc.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING) ? "totem ready" : "watching offhand";
    }
}
