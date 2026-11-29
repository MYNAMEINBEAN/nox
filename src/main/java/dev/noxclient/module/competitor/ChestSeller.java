package dev.noxclient.module.competitor;

import dev.noxclient.module.Category;
import dev.noxclient.module.Module;
import dev.noxclient.setting.Setting;
import dev.noxclient.util.Interact;
import dev.noxclient.util.SellGui;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.level.block.Blocks;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/** Corz AutoSellChest workflow: loot a storage container, then run the Donut sell GUI. */
public class ChestSeller extends Module {
    private final Setting.Mode filterMode = add(new Setting.Mode("Filter", "Blacklist", "Whitelist", "Blacklist"));
    private final Setting.Str items = add(new Setting.Str("Items", "shulker,totem,netherite,diamond"));
    private final Setting.Num cooldownSeconds = add(new Setting.Num("Cooldown seconds", 20, 3, 180));
    private final Setting.Bool close = add(new Setting.Bool("Close GUI", true));
    private final Setting.Bool chatLog = add(new Setting.Bool("Chat log", true));
    private enum S { FIND, AIM, OPEN, LOOT, SELL_OPEN, SELL_DEPOSIT, SELL_CONFIRM, DONE }
    private S state = S.FIND;
    private BlockPos chest; private int delay, tries; private long nextRun;
    private final java.util.Random rnd = new java.util.Random();

    public ChestSeller() { super("ChestSeller", "Loots a chest and sells the contents", Category.DONUTSMP); risky = true; }
    @Override protected void onEnable() { reset(); }
    private void reset() { state = S.FIND; chest = null; delay = 8; tries = 0; }

    @Override public void onTick() {
        if (mc.player == null || mc.level == null || mc.gameMode == null) return;
        if (dev.noxclient.util.StaffGuard.quiet()) { reset(); return; }
        if (System.currentTimeMillis() < nextRun) return;
        if (delay-- > 0) return;
        switch (state) {
            case FIND -> find();
            case AIM -> aim();
            case OPEN -> open();
            case LOOT -> loot();
            case SELL_OPEN -> sellOpen();
            case SELL_DEPOSIT -> sellDeposit();
            case SELL_CONFIRM -> sellConfirm();
            case DONE -> done();
        }
    }
    private void find() {
        chest = findChest();
        if (chest == null) { say("no chest in reach"); cooldown(); return; }
        Interact.aim(chest);
        state = S.AIM; delay = 3 + rnd.nextInt(5);
    }
    private void aim() {
        if (chest == null) { state = S.FIND; return; }
        if (!Interact.aimReady()) { Interact.aim(chest); delay = 2; return; }
        var hit = Interact.placeOn(chest, Direction.UP);
        mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND, hit);
        state = S.OPEN; tries = 0; delay = 6 + rnd.nextInt(8);
    }
    private void open() {
        if (container() != null && !isSellMenu()) { state = S.LOOT; delay = 4 + rnd.nextInt(5); return; }
        if (++tries > 5) { say("chest did not open"); cooldown(); }
        else { if (tries == 3) state = S.FIND; delay = 8; }
    }
    private void loot() {
        ChestMenu menu = container();
        if (menu == null || isSellMenu()) { state = S.SELL_OPEN; sendSell(); return; }
        int end = Math.min(menu.getRowCount() * 9, menu.slots.size());
        Set<String> filter = parse(); boolean wl = "Whitelist".equals(filterMode.get());
        for (int i = 0; i < end; i++) {
            var st = menu.getSlot(i).getItem();
            if (!st.isEmpty() && matches(st, filter) == wl) {
                SellGui.click(menu, i, ContainerInput.QUICK_MOVE);
                mark("looted chest stack");
                delay = 3 + rnd.nextInt(5);
                return;
            }
        }
        if (close.on()) SellGui.close();
        state = S.SELL_OPEN; delay = 8 + rnd.nextInt(8);
        sendSell();
    }
    private void sellOpen() {
        if (container() != null && isSellMenu()) { state = S.SELL_DEPOSIT; tries = 0; delay = 5 + rnd.nextInt(6); return; }
        if (++tries > 6) { say("sell GUI did not open"); cooldown(); return; }
        if (tries == 3) sendSell();
        delay = 8 + rnd.nextInt(8);
    }
    private void sellDeposit() {
        ChestMenu menu = container();
        if (menu == null) { cooldown(); return; }
        if (SellGui.clickDialogYes()) { delay = 5; return; }
        boolean wl = "Whitelist".equals(filterMode.get());
        if (SellGui.depositNext(menu, parse(), wl)) { mark("deposited loot"); delay = 3 + rnd.nextInt(5); return; }
        state = S.SELL_CONFIRM; delay = 6 + rnd.nextInt(8);
    }
    private void sellConfirm() {
        ChestMenu menu = container();
        if (menu != null && SellGui.clickConfirm(menu)) { delay = 7 + rnd.nextInt(8); return; }
        if (SellGui.clickDialogYes()) { delay = 6; return; }
        mark("sold chest batch"); say("sold chest batch");
        cooldown();
    }
    private void done() { cooldown(); }
    private void cooldown() {
        if (close.on()) SellGui.close();
        nextRun = System.currentTimeMillis() + (long)((cooldownSeconds.get() * (0.75 + rnd.nextDouble() * .5)) * 1000);
        reset();
    }
    private void sendSell() {
        if (mc.getConnection() != null) mc.getConnection().sendCommand("sell");
    }
    private ChestMenu container() {
        return mc.player != null && mc.player.containerMenu instanceof ChestMenu c ? c : null;
    }
    private boolean isSellMenu() {
        if (!(mc.gui.screen() instanceof ContainerScreen cs)) return true;
        String t = cs.getTitle().getString().toLowerCase(java.util.Locale.ROOT);
        return t.contains("sell") || t.contains("shop") || t.contains("confirm");
    }
    private BlockPos findChest() {
        BlockPos p = mc.player.blockPosition();
        int r = 4;
        BlockPos best = null; double bd = Double.MAX_VALUE;
        for (int x = -r; x <= r; x++) for (int y = -2; y <= 2; y++) for (int z = -r; z <= r; z++) {
            BlockPos q = p.offset(x, y, z);
            var b = mc.level.getBlockState(q).getBlock();
            if (b != Blocks.CHEST && b != Blocks.TRAPPED_CHEST && b != Blocks.BARREL) continue;
            double d = q.distSqr(p);
            if (d < bd && Interact.inReach(q)) { bd = d; best = q.immutable(); }
        }
        return best;
    }
    private boolean matches(net.minecraft.world.item.ItemStack st, Set<String> filter) {
        if (filter.isEmpty()) return false;
        String id = BuiltInRegistries.ITEM.getKey(st.getItem()).toString();
        String shortId = id.substring(id.indexOf(':') + 1);
        String name = st.getHoverName().getString().toLowerCase(java.util.Locale.ROOT);
        for (String raw : filter) {
            String x = raw.toLowerCase(java.util.Locale.ROOT);
            if (id.equalsIgnoreCase(x) || shortId.equalsIgnoreCase(x) || name.contains(x)) return true;
        }
        return false;
    }
    private Set<String> parse() {
        return Arrays.stream(items.get().split(",")).map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toSet());
    }
    private void say(String s) {
        if (chatLog.on() && mc.player != null) mc.player.sendSystemMessage(Component.literal("§7[NOX] chestsell: " + s));
    }
    @Override public String status() { return state.name().toLowerCase(java.util.Locale.ROOT); }
}
