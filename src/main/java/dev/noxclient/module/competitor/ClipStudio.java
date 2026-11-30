package dev.noxclient.module.competitor;

import com.mojang.blaze3d.platform.InputConstants;
import dev.noxclient.module.Category;
import dev.noxclient.module.Module;
import dev.noxclient.module.ModuleManager;
import dev.noxclient.setting.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;

import java.util.UUID;

/** Client-side clip/screenshot staging toolkit — fake balance HUD element,
 *  staged chat lines and extra tab entries. Everything is render/local only:
 *  nothing is sent to the server, nothing modifies real state.
 *  Own NOX look — no copied competitor screens. */
public class ClipStudio extends Module {
    public final Setting.Bool fakeBalance = add(new Setting.Bool("Balance HUD", true));
    public final Setting.Str balance = add(new Setting.Str("Balance text", "$12,450,000"));
    public final Setting.Str balanceLabel = add(new Setting.Str("Balance label", "balance"));
    public final Setting.Bool fakeChat = add(new Setting.Bool("Chat lines", true));
    public final Setting.Mode chatTemplate = add(new Setting.Mode("Chat template",
        "Pay received", "Pay received", "Pay sent", "Crate win", "Spawner ping", "Kill feed", "Custom"));
    public final Setting.Str chatArg1 = add(new Setting.Str("Name/Item", "xShadow"));
    public final Setting.Str chatArg2 = add(new Setting.Str("Amount/Extra", "$250,000"));
    public final Setting.Str chatCustom = add(new Setting.Str("Custom line", "[NOX] staged line"));
    public final Setting.Bind fireKey = add(new Setting.Bind("Fire keybind", -1));
    public final Setting.Bool fakeTab = add(new Setting.Bool("Tab entries", false));
    public final Setting.Str tabNames = add(new Setting.Str("Tab names", "clipdev, nox_fan, m4ster"));

    public ClipStudio() {
        super("ClipStudio", "Staged screenshot/clip dressing — client-side only", Category.MISC);
    }

    public String balanceText() {
        String b = balance.get();
        return b == null || b.isEmpty() ? "$0" : b;
    }

    public String balanceLabel() {
        String l = balanceLabel.get();
        return l == null ? "" : l;
    }

    @Override protected void onEnable() { lastKey = 0; tabSeeded = false; }
    @Override protected void onDisable() { tabSeeded = false; }

    private int lastKey;
    private boolean tabSeeded;

    @Override public void onTick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        int key = fireKey.get().intValue();
        boolean down = key > 0 && (InputConstants.isKeyDown(key) || ModuleManager.FAKE_KEYS.contains(key));
        if (down && key != lastKey) fireChat(mc);
        if (!down) lastKey = 0; else lastKey = key;
        if (fakeTab.on()) ensureFakeTab(mc);
    }

    /** Inject one staged chat line (local only — never reaches the server). */
    public void fireChat(Minecraft mc) {
        if (!fakeChat.on()) return;
        String who = chatArg1.get() == null ? "player" : chatArg1.get();
        String amt = chatArg2.get() == null ? "" : chatArg2.get();
        String line;
        switch (String.valueOf(chatTemplate.get())) {
            case "Pay sent"     -> line = "\u00A7a\u2714 \u00A77You sent \u00A7f" + amt + " \u00A77to \u00A7f" + who;
            case "Crate win"    -> line = "\u00A7d\u2726 \u00A77" + who + " \u00A77won \u00A7f" + amt + " \u00A77from a crate";
            case "Spawner ping" -> line = "\u00A7b\u25C8 \u00A77scanner: spawner cluster tagged near \u00A7f" + who;
            case "Kill feed"    -> line = "\u00A7c\u2620 \u00A7f" + who + " \u00A77was eliminated by \u00A7f" + mc.player.getName().getString();
            case "Custom"       -> line = chatCustom.get() == null ? "" : chatCustom.get();
            default             -> line = "\u00A7a\u2714 \u00A7f" + who + " \u00A77sent you \u00A7f" + amt;
        }
        if (!line.isEmpty()) mc.gui.chatListener().handleSystemMessage(Component.literal(line), false);
    }

    /** Fake tab entries: append staged PlayerInfo rows so the tab list looks
     *  populated in recordings. Only touches the client-side listing map. */
    private void ensureFakeTab(Minecraft mc) {
        if (tabSeeded || mc.getConnection() == null) return;
        tabSeeded = true;
        java.util.Map<UUID, PlayerInfo> map = playerInfoMap(mc);
        if (map == null) return;
        String names = tabNames.get() == null ? "" : tabNames.get();
        for (String n : names.split(",")) {
            n = n.trim();
            if (n.isEmpty()) continue;
            try {
                var prof = new com.mojang.authlib.GameProfile(
                    UUID.nameUUIDFromBytes(("noxclip:" + n).getBytes()), n);
                if (map.containsKey(prof.id())) continue;
                PlayerInfo pi = new PlayerInfo(prof, false);
                java.lang.reflect.Method sl = PlayerInfo.class.getDeclaredMethod("setLatency", int.class);
                sl.setAccessible(true);
                sl.invoke(pi, 20 + (int) (Math.random() * 60));
                java.lang.reflect.Method sg = PlayerInfo.class.getDeclaredMethod("setGameMode", net.minecraft.world.level.GameType.class);
                sg.setAccessible(true);
                sg.invoke(pi, net.minecraft.world.level.GameType.SURVIVAL);
                pi.setTabListDisplayName(Component.literal("\u00A77" + n));
                map.put(prof.id(), pi);
            } catch (Throwable ignored) {}
        }
    }

    @SuppressWarnings("unchecked")
    private static java.util.Map<UUID, PlayerInfo> playerInfoMap(Minecraft mc) {
        java.util.Map<UUID, PlayerInfo> fallback = null;
        try {
            for (java.lang.reflect.Field f : mc.getConnection().getClass().getDeclaredFields()) {
                if (!java.util.Map.class.isAssignableFrom(f.getType())) continue;
                f.setAccessible(true);
                Object v = f.get(mc.getConnection());
                if (!(v instanceof java.util.Map<?, ?> m)) continue;
                // prefer the map whose values are PlayerInfo
                for (Object val : m.values())
                    if (val instanceof PlayerInfo) return (java.util.Map<UUID, PlayerInfo>) m;
                if (fallback == null && f.getName().toLowerCase().contains("player"))
                    fallback = (java.util.Map<UUID, PlayerInfo>) m;
            }
        } catch (Throwable ignored) {}
        return fallback;
    }
}
