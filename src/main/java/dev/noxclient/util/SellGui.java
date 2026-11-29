package dev.noxclient.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.dialog.DialogScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Locale;

/** DonutSMP /sell container primitives — server-opened ChestMenu only. */
public final class SellGui {
    private static final Minecraft mc = Minecraft.getInstance();

    private SellGui() {}

    public static ChestMenu container() {
        if (mc.player == null) return null;
        AbstractContainerMenu menu = mc.player.containerMenu;
        return menu instanceof ChestMenu chest ? chest : null;
    }

    public static int containerSlots(ChestMenu menu) { return menu.getRowCount() * 9; }
    public static int usableSlots(ChestMenu menu) { return Math.max(0, containerSlots(menu) - 9); }

    public static int firstEmptyUsableSlot(ChestMenu menu) {
        int end = Math.min(usableSlots(menu), menu.slots.size());
        for (int i = 0; i < end; i++)
            if (menu.getSlot(i).getItem().isEmpty()) return i;
        return -1;
    }

    public static boolean clickConfirm(ChestMenu menu) {
        int slot = findConfirmSlot(menu);
        if (slot < 0) return false;
        click(menu, slot, ContainerInput.PICKUP);
        return true;
    }

    public static int findConfirmSlot(ChestMenu menu) {
        int end = Math.min(containerSlots(menu), menu.slots.size());
        for (int i = 0; i < end; i++)
            if (isConfirmButton(menu.getSlot(i).getItem())) return i;
        return -1;
    }

    public static boolean isConfirmButton(ItemStack stack) {
        if (stack.isEmpty()) return false;
        String id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        // MC 26.x moved colored items into ColorCollection constants, so match
        // registry ids instead of removed Items.LIME_* fields.
        if ((id.contains("lime") || id.contains("green"))
            && (id.contains("stained_glass_pane") || id.contains("dye"))) return true;
        String name = stack.getHoverName().getString().toLowerCase(Locale.ROOT);
        if (name.equals("no") || name.contains("cancel") || name.contains("decline")) return false;
        return name.contains("yes") || name.contains("confirm") || name.contains("accept") || name.contains("sell");
    }

    /** Move one matching player-inventory stack into the sell container.
     *  Whitelist mode: matching only; blacklist mode: everything except matching. */
    public static boolean depositNext(ChestMenu menu, java.util.Set<String> filter, boolean whitelist) {
        if (firstEmptyUsableSlot(menu) < 0) return false;
        for (int i = 0; i < menu.slots.size(); i++) {
            var slot = menu.getSlot(i);
            if (slot.container != mc.player.getInventory()) continue;
            ItemStack stack = slot.getItem();
            if (stack.isEmpty()) continue;
            boolean match = matches(stack, filter);
            if (match != whitelist) continue;
            click(menu, i, ContainerInput.QUICK_MOVE);
            return true;
        }
        return false;
    }

    private static boolean matches(ItemStack stack, java.util.Set<String> filter) {
        if (filter.isEmpty()) return false;
        String id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        String shortId = id.substring(id.indexOf(':') + 1);
        String name = stack.getHoverName().getString().toLowerCase(Locale.ROOT);
        for (String raw : filter) {
            String f = raw.toLowerCase(Locale.ROOT);
            if (id.equalsIgnoreCase(f) || shortId.equalsIgnoreCase(f) || name.contains(f)) return true;
        }
        return false;
    }

    public static void click(AbstractContainerMenu menu, int slot, ContainerInput input) {
        try {
            mc.gameMode.handleContainerInput(menu.containerId, slot, 0, input, mc.player);
        } catch (Throwable ignored) {}
    }

    /** Handles the vanilla/server dialog confirmation variant. */
    public static boolean clickDialogYes() {
        if (!(mc.gui.screen() instanceof DialogScreen<?>)) return false;
        return pressMatching(mc.gui.screen().children());
    }

    private static boolean pressMatching(List<? extends GuiEventListener> children) {
        for (GuiEventListener child : children) {
            if (child instanceof AbstractButton button) {
                String name = button.getMessage().getString().toLowerCase(Locale.ROOT);
                if (name.equals("no") || name.contains("cancel") || name.contains("decline")) continue;
                if (name.contains("yes") || name.contains("confirm") || name.contains("accept")
                    || name.contains("sell") || name.contains("ok")) {
                    try { button.onPress(null); } catch (Throwable ignored) { return false; }
                    return true;
                }
            }
            if (child instanceof ContainerEventHandler nested && pressMatching(nested.children())) return true;
        }
        return false;
    }

    public static void close() {
        if (mc.gui.screen() != null) mc.setScreenAndShow(null);
    }
}
