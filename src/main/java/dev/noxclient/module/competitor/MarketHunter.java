package dev.noxclient.module.competitor;

import dev.noxclient.module.Category;
import dev.noxclient.module.Module;
import dev.noxclient.setting.Setting;
import dev.noxclient.util.Legitifier;
import dev.noxclient.util.LorePrice;
import dev.noxclient.util.SellGui;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Corz AutoAuctionFlipper/SpecialItemBuyer concept: observe AH prices, snipe real discounts,
 *  optionally relist with a configurable sell command. Fresh implementation with an
 *  in-memory price book — no blind buys unless explicit reference prices are configured. */
public class MarketHunter extends Module {
    private final Setting.Mode mode = add(new Setting.Mode("Mode", "Observe", "Observe", "Snipe", "Flip"));
    private final Setting.Str search = add(new Setting.Str("Search term", ""));
    private final Setting.Bool autoOpen = add(new Setting.Bool("Auto open AH", true));
    private final Setting.Str items = add(new Setting.Str("Item filter", ""));
    private final Setting.Str references = add(new Setting.Str("Reference prices", "netherite_ingot=2500,diamond=400"));
    private final Setting.Num maxPrice = add(new Setting.Num("Max buy price", 25000, 1, 100_000_000));
    private final Setting.Num minDiscount = add(new Setting.Num("Min discount %", 25, 1, 95));
    private final Setting.Num pageDelay = add(new Setting.Num("Page delay seconds", 5, 1, 30));
    private final Setting.Num buyCooldown = add(new Setting.Num("Buy cooldown seconds", 7, 1, 90));
    private final Setting.Str listCommand = add(new Setting.Str("Relist command", "ah sell"));
    private final Setting.Num undercut = add(new Setting.Num("Relist undercut %", 3, 0, 40));
    private final Setting.Bool webhook = add(new Setting.Bool("Discord webhook", true));
    private final Setting.Bool chatLog = add(new Setting.Bool("Chat log", true));

    private static final Map<String, Double> PRICE_BOOK = new ConcurrentHashMap<>();
    private static final Set<String> SEEN = ConcurrentHashMap.newKeySet();
    private static final java.util.ArrayDeque<Flip> FLIPS = new java.util.ArrayDeque<>();
    private record Flip(String key, String name, double paid, double reference) {}

    private final java.util.Random rnd = new java.util.Random();
    private long nextOpen, nextPage, nextBuy, lastConfirm;
    private boolean opened;

    public MarketHunter() { super("MarketHunter", "AH price-book sniper and relister", Category.DONUTSMP); risky = true; }

    @Override protected void onEnable() {
        opened = false; nextOpen = System.currentTimeMillis() + 700 + rnd.nextInt(900);
    }

    @Override public void onTick() {
        if (mc.player == null || mc.gameMode == null || mc.getConnection() == null) return;
        if (dev.noxclient.util.StaffGuard.quiet()) return;
        long now = System.currentTimeMillis();
        if (autoOpen.on() && !opened && now >= nextOpen) {
            String cmd = "ah" + (search.get().isBlank() ? "" : " " + search.get().trim());
            mc.getConnection().sendCommand(cmd);
            opened = true;
            say("/" + cmd);
            return;
        }
        AbstractContainerMenu menu = mc.player.containerMenu;
        if (menu == mc.player.inventoryMenu) return;
        if (clickConfirmIfPresent(menu)) { lastConfirm = now; return; }
        if ("Flip".equals(mode.get())) relistQueued();
        scan(menu, now);
    }

    private void scan(AbstractContainerMenu menu, long now) {
        ItemStack buyStack = null; Slot buySlot = null; double buyPrice = 0, buyRef = 0; String buyKey = null;
        int listings = 0;
        for (Slot slot : menu.slots) {
            if (slot.container == mc.player.getInventory()) continue;
            ItemStack st = slot.getItem();
            if (st.isEmpty() || navOrFiller(st)) continue;
            Double price = LorePrice.of(st);
            if (price == null || price <= 0) continue;
            String key = key(st);
            if (!wanted(st)) continue;
            listings++;
            Double old = PRICE_BOOK.get(key);
            double explicit = explicitReference(st);
            double reference = explicit > 0 ? explicit : old != null ? old : -1;
            boolean previouslySeen = SEEN.contains(key) || explicit > 0;
            if (old == null || price < old) PRICE_BOOK.put(key, price);
            SEEN.add(key);
            if (!"Observe".equals(mode.get()) && previouslySeen && reference > 0
                && price <= maxPrice.get() && price <= reference * (1 - minDiscount.get() / 100)
                && now >= nextBuy && buyStack == null) {
                buyStack = st; buySlot = slot; buyPrice = price; buyRef = reference; buyKey = key;
            }
        }
        if (buySlot != null) {
            mc.gameMode.handleContainerInput(menu.containerId, buySlot.index, 0, ContainerInput.PICKUP, mc.player);
            if (FLIPS.size() < 8) FLIPS.add(new Flip(buyKey, buyStack.getHoverName().getString(), buyPrice, buyRef));
            nextBuy = now + (long)(buyCooldown.get() * 1000 * (.75 + rnd.nextDouble() * .5));
            lastConfirm = now;
            mark("sniped " + buyStack.getHoverName().getString());
            say("sniped " + buyStack.getHoverName().getString() + " for $" + (long)buyPrice
                + " (ref $" + (long)buyRef + ")");
            if (webhook.on()) dev.noxclient.util.Webhook.embed("NOX MarketHunter",
                "Sniped **" + buyStack.getHoverName().getString() + "**", 0x55ff88,
                Map.of("Paid", "$" + (long)buyPrice, "Reference", "$" + (long)buyRef));
            return;
        }
        if (listings > 0 && now >= nextPage && Legitifier.ready(this, 1.0 / Math.max(1, pageDelay.get()), .45)) {
            Slot next = findNextPage(menu);
            if (next != null) {
                mc.gameMode.handleContainerInput(menu.containerId, next.index, 0, ContainerInput.PICKUP, mc.player);
                nextPage = now + (long)(pageDelay.get() * 1000 * (.8 + rnd.nextDouble() * .5));
                mark("paged auction house");
            }
        }
    }

    private void relistQueued() {
        Flip f = FLIPS.peek();
        if (f == null) return;
        int slot = findInHotbar(f.name);
        if (slot < 0) return;
        FLIPS.poll();
        var inv = mc.player.getInventory();
        inv.setSelectedSlot(slot);
        mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket(slot));
        long price = Math.max(1, (long)(f.reference * (1 - undercut.get() / 100)));
        mc.getConnection().sendCommand(listCommand.get().trim() + " " + price);
        mark("relisted " + f.name);
        say("relisted " + f.name + " for $" + price + " (paid $" + (long)f.paid + ")");
    }

    private boolean clickConfirmIfPresent(AbstractContainerMenu menu) {
        if (System.currentTimeMillis() - lastConfirm > 6000) return false;
        if (SellGui.clickDialogYes()) return true;
        if (menu instanceof net.minecraft.world.inventory.ChestMenu chest && SellGui.clickConfirm(chest)) return true;
        return false;
    }
    private Slot findNextPage(AbstractContainerMenu menu) {
        for (Slot slot : menu.slots) {
            if (slot.container == mc.player.getInventory()) continue;
            ItemStack st = slot.getItem();
            if (st.isEmpty()) continue;
            String n = st.getHoverName().getString().toLowerCase(Locale.ROOT);
            boolean arrowish = st.is(net.minecraft.world.item.Items.ARROW)
                || st.is(net.minecraft.world.item.Items.SPECTRAL_ARROW)
                || st.is(net.minecraft.world.item.Items.PLAYER_HEAD);
            if (arrowish && (n.contains("next") || n.contains("page") || n.contains("→"))) return slot;
        }
        return null;
    }
    private boolean navOrFiller(ItemStack st) {
        String id = BuiltInRegistries.ITEM.getKey(st.getItem()).toString();
        String n = st.getHoverName().getString().toLowerCase(Locale.ROOT);
        return id.contains("stained_glass_pane") || n.contains("next page") || n.contains("previous page")
            || n.equals("") || n.contains("close") || n.contains("back");
    }
    private boolean wanted(ItemStack st) {
        String filter = items.get().trim();
        if (filter.isEmpty()) return true;
        String id = BuiltInRegistries.ITEM.getKey(st.getItem()).toString().toLowerCase(Locale.ROOT);
        String shortId = id.substring(id.indexOf(':') + 1);
        String name = st.getHoverName().getString().toLowerCase(Locale.ROOT);
        for (String raw : filter.split(",")) {
            String x = raw.trim().toLowerCase(Locale.ROOT);
            if (!x.isEmpty() && (id.contains(x) || shortId.contains(x) || name.contains(x))) return true;
        }
        return false;
    }
    private double explicitReference(ItemStack st) {
        String id = BuiltInRegistries.ITEM.getKey(st.getItem()).toString();
        String shortId = id.substring(id.indexOf(':') + 1).toLowerCase(Locale.ROOT);
        String name = st.getHoverName().getString().toLowerCase(Locale.ROOT);
        for (String ent : references.get().split(",")) {
            String[] kv = ent.trim().split("=");
            if (kv.length != 2) continue;
            String k = kv[0].trim().toLowerCase(Locale.ROOT);
            if (k.isEmpty() || (!shortId.contains(k) && !name.contains(k))) continue;
            try { return Double.parseDouble(kv[1].trim()); } catch (NumberFormatException ignored) {}
        }
        return -1;
    }
    private String key(ItemStack st) {
        String id = BuiltInRegistries.ITEM.getKey(st.getItem()).toString();
        return id + "|" + st.getHoverName().getString().replaceAll("\\s+", " ").trim();
    }
    private int findInHotbar(String name) {
        var inv = mc.player.getInventory();
        for (int i = 0; i < 9; i++) {
            ItemStack st = inv.getItem(i);
            if (!st.isEmpty() && st.getHoverName().getString().equals(name)) return i;
        }
        return -1;
    }
    private void say(String s) {
        if (chatLog.on() && mc.player != null) mc.player.sendSystemMessage(Component.literal("§7[NOX] market: " + s));
    }
    @Override public String status() {
        return PRICE_BOOK.size() + " prices learned, " + FLIPS.size() + " relists queued";
    }
}
