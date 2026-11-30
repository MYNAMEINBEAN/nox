package dev.noxclient.module.competitor;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.InputConstants;
import dev.noxclient.module.Category;
import dev.noxclient.module.Module;
import dev.noxclient.module.ModuleManager;
import dev.noxclient.setting.Setting;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.ContainerInput;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/** Nitro-style inventory presets — save the whole inventory (armor, main,
 *  hotbar, offhand) as a named layout and restore it with human-paced
 *  container clicks while the inventory screen is open. Vanilla click
 *  packets only — the same thing a fast human does by hand.
 *  Inventory menu slots: 5-8 armor, 9-35 main, 36-44 hotbar, 45 offhand. */
public class InventoryPresets extends Module {
    public final Setting.Str preset = add(new Setting.Str("Preset", "pvp"));
    public final Setting.Bind saveKey = add(new Setting.Bind("Save key", -1));
    public final Setting.Bind loadKey = add(new Setting.Bind("Load key", -1));
    public final Setting.Num paceMs = add(new Setting.Num("Click pace ms", 160, 60, 600));

    public InventoryPresets() {
        super("InventoryPresets", "Named inventory loadouts — save/restore with paced clicks", Category.MISC);
    }

    private static final Path FILE = FabricLoader.getInstance().getGameDir().resolve("nox_presets.json");
    private static final int SLOTS_MIN = 5, SLOTS_MAX = 45;   // armor..offhand
    private final ArrayDeque<Integer> clickQueue = new ArrayDeque<>();
    private long lastClick;
    private int lastSave, lastLoad;

    @Override public void onTick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        pumpKeys(mc);
        pumpQueue(mc);
    }

    private void pumpKeys(Minecraft mc) {
        int sk = saveKey.get().intValue(), lk = loadKey.get().intValue();
        boolean sDown = sk > 0 && (InputConstants.isKeyDown(sk) || ModuleManager.FAKE_KEYS.contains(sk));
        boolean lDown = lk > 0 && (InputConstants.isKeyDown(lk) || ModuleManager.FAKE_KEYS.contains(lk));
        if (sDown && sk != lastSave) save(mc);
        if (lDown && lk != lastLoad) load(mc);
        lastSave = sDown ? sk : 0;
        lastLoad = lDown ? lk : 0;
    }

    /* ---------------- save ---------------- */

    public void save(Minecraft mc) {
        JsonObject root = readAll();
        JsonObject layout = new JsonObject();
        for (int s = SLOTS_MIN; s <= SLOTS_MAX; s++) {
            var st = mc.player.containerMenu.getSlot(s).getItem();
            if (!st.isEmpty())
                layout.addProperty(String.valueOf(s), BuiltInRegistries.ITEM.getKey(st.getItem()).toString());
        }
        root.add(name(), layout);
        try {
            Files.writeString(FILE, new Gson().toJson(root));
            toast("preset '" + name() + "' saved (" + layout.size() + " slots)");
        } catch (Exception e) { toast("save failed: " + e.getMessage()); }
    }

    /* ---------------- load ---------------- */

    public void load(Minecraft mc) {
        JsonObject layout = readAll().getAsJsonObject(name());
        if (layout == null) { toast("no preset '" + name() + "'"); return; }
        // virtual copy of the inventory for planning
        String[] cur = new String[SLOTS_MAX + 1];
        for (int s = SLOTS_MIN; s <= SLOTS_MAX; s++) {
            var st = mc.player.containerMenu.getSlot(s).getItem();
            cur[s] = st.isEmpty() ? "" : BuiltInRegistries.ITEM.getKey(st.getItem()).toString();
        }
        String[] want = new String[SLOTS_MAX + 1];
        for (int s = SLOTS_MIN; s <= SLOTS_MAX; s++) want[s] = "";
        for (var e : layout.entrySet()) {
            int s = Integer.parseInt(e.getKey());
            if (s >= SLOTS_MIN && s <= SLOTS_MAX) want[s] = e.getValue().getAsString();
        }
        List<int[]> swaps = new ArrayList<>();
        for (int i = SLOTS_MIN; i <= SLOTS_MAX; i++) {
            if (cur[i].equals(want[i])) continue;
            int j = find(cur, want, want[i], i);
            if (j < 0) continue;                 // item simply isn't here — skip
            swaps.add(new int[]{i, j});
            String t = cur[i]; cur[i] = cur[j]; cur[j] = t;
        }
        clickQueue.clear();
        for (int[] sw : swaps) { clickQueue.add(sw[0]); clickQueue.add(sw[1]); clickQueue.add(sw[0]); }
        toast("loading '" + name() + "' — " + swaps.size() + " swaps");
    }

    /** Find a slot whose virtual content matches `want` — prefer slots not
     *  already correct, so we don't disturb finished positions. */
    private static int find(String[] cur, String[] wantArr, String want, int except) {
        int fallback = -1;
        for (int s = SLOTS_MIN; s <= SLOTS_MAX; s++) {
            if (s == except || !cur[s].equals(want)) continue;
            if (!cur[s].equals(wantArr[s])) return s;   // prefer wrong slots
            if (fallback < 0) fallback = s;             // correct slots only as fallback
        }
        return fallback;
    }

    private void pumpQueue(Minecraft mc) {
        if (clickQueue.isEmpty()) return;
        long now = System.currentTimeMillis();
        if (now - lastClick < paceMs.get()) return;
        lastClick = now;
        int slot = clickQueue.poll();
        var menu = mc.player.containerMenu;
        mc.gameMode.handleContainerInput(menu.containerId, slot, 0, ContainerInput.PICKUP, mc.player);
    }

    /* ---------------- storage ---------------- */

    private String name() {
        String n = preset.get();
        return n == null || n.isEmpty() ? "default" : n;
    }

    private static JsonObject readAll() {
        try {
            if (Files.exists(FILE))
                return com.google.gson.JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
        } catch (Exception ignored) {}
        return new JsonObject();
    }

    private void toast(String msg) {
        dev.noxclient.gui.Toasts.push("InvPresets: " + msg, 0xFF8B5CF6);
    }
}
