package dev.noxclient.module.competitor;

import dev.noxclient.module.Category;
import dev.noxclient.module.Module;
import dev.noxclient.setting.Setting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ChestMenu;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/** Corz/Venom-style sell GUI state machine: open, deposit, confirm, close. */
public class SellAssistant extends Module {
    private final Setting.Mode filterMode = add(new Setting.Mode("Filter", "Whitelist", "Whitelist", "Blacklist"));
    private final Setting.Str items = add(new Setting.Str("Items", "cobblestone,dirt"));
    private final Setting.Num interval = add(new Setting.Num("Interval seconds", 20, 3, 120));
    private final Setting.Num jitter = add(new Setting.Num("Jitter %", 35, 0, 90));
    private final Setting.Num fullAt = add(new Setting.Num("Inventory full at", 32, 0, 36));
    private final Setting.Bool close = add(new Setting.Bool("Close GUI", true));
    private final Setting.Bool chatLog = add(new Setting.Bool("Chat log", true));
    private enum S { IDLE, OPEN, DEPOSIT, CONFIRM }
    private S state = S.IDLE;
    private int delay = 20, retries;
    private long nextRun;
    private final java.util.Random rnd = new java.util.Random();

    public SellAssistant() { super("SellAssistant", "Automates the DonutSMP sell GUI", Category.DONUTSMP); }

    @Override protected void onEnable() { state = S.IDLE; retries = 0; delay = 30; nextRun = 0; }
    @Override public void onTick() {
        if (mc.player == null || mc.getConnection() == null || mc.gameMode == null) return;
        if (dev.noxclient.util.StaffGuard.quiet()) { state = S.IDLE; return; }
        if (delay-- > 0) return;
        switch (state) {
            case IDLE -> idle();
            case OPEN -> open();
            case DEPOSIT -> deposit();
            case CONFIRM -> confirm();
        }
    }
    private void idle() {
        boolean due = nextRun == 0 || System.currentTimeMillis() >= nextRun;
        boolean full = fullAt.get() > 0 && usedSlots() >= fullAt.get();
        if ((!due && !full) || !hasSellable()) { delay = 20; return; }
        mc.getConnection().sendCommand("sell");
        state = S.OPEN; retries = 0; delay = 12 + rnd.nextInt(16);
    }
    private void open() {
        if (dev.noxclient.util.SellGui.container() != null) { state = S.DEPOSIT; delay = 6 + rnd.nextInt(8); return; }
        if (++retries > 8) { schedule(); state = S.IDLE; delay = 40; say("sell GUI did not open"); }
        else { if (retries == 4) mc.getConnection().sendCommand("sell"); delay = 10 + rnd.nextInt(10); }
    }
    private void deposit() {
        ChestMenu menu = dev.noxclient.util.SellGui.container();
        if (menu == null) { finish(false); return; }
        if (dev.noxclient.util.SellGui.clickDialogYes()) { delay = 8 + rnd.nextInt(8); return; }
        boolean wl = "Whitelist".equals(filterMode.get());
        if (dev.noxclient.util.SellGui.depositNext(menu, parse(), wl)) { mark("deposited stack"); delay = 3 + rnd.nextInt(6); return; }
        state = S.CONFIRM; delay = 8 + rnd.nextInt(10);
    }
    private void confirm() {
        ChestMenu menu = dev.noxclient.util.SellGui.container();
        if (menu != null && dev.noxclient.util.SellGui.clickConfirm(menu)) { delay = 10 + rnd.nextInt(10); return; }
        if (dev.noxclient.util.SellGui.clickDialogYes()) { delay = 8 + rnd.nextInt(8); return; }
        finish(true);
    }
    private void finish(boolean sold) {
        if (close.on()) dev.noxclient.util.SellGui.close();
        if (sold) { mark("sold batch"); say("sold batch"); }
        state = S.IDLE; schedule(); delay = 15 + rnd.nextInt(15);
    }
    private void schedule() {
        double j = 1 + (rnd.nextDouble() * 2 - 1) * jitter.get() / 100;
        nextRun = System.currentTimeMillis() + Math.max(1000, (long)(interval.get() * 1000 * j));
    }
    private boolean hasSellable() {
        Set<String> f = parse(); boolean wl = "Whitelist".equals(filterMode.get());
        if (wl && f.isEmpty()) return false;
        var inv = mc.player.getInventory();
        for (int i = 0; i < Math.min(36, inv.getContainerSize()); i++) {
            var st = inv.getItem(i);
            if (!st.isEmpty() && matches(st, f) == wl) return true;
        }
        return false;
    }
    private boolean matches(net.minecraft.world.item.ItemStack st, Set<String> filter) {
        String id = BuiltInRegistries.ITEM.getKey(st.getItem()).toString();
        String shortId = id.substring(id.indexOf(':') + 1);
        String name = st.getHoverName().getString().toLowerCase(java.util.Locale.ROOT);
        for (String raw : filter) {
            String x = raw.toLowerCase(java.util.Locale.ROOT);
            if (id.equalsIgnoreCase(x) || shortId.equalsIgnoreCase(x) || name.contains(x)) return true;
        }
        return false;
    }
    private int usedSlots() {
        int n = 0; var inv = mc.player.getInventory();
        for (int i = 0; i < Math.min(36, inv.getContainerSize()); i++) if (!inv.getItem(i).isEmpty()) n++;
        return n;
    }
    private Set<String> parse() {
        return Arrays.stream(items.get().split(",")).map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toSet());
    }
    private void say(String s) {
        if (chatLog.on() && mc.player != null) mc.player.sendSystemMessage(Component.literal("§7[NOX] sell: " + s));
    }
    @Override public String status() { return state.name().toLowerCase(java.util.Locale.ROOT); }
}
