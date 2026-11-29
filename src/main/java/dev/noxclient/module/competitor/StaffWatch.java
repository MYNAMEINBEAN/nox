package dev.noxclient.module.competitor;

import dev.noxclient.module.Category;
import dev.noxclient.module.Module;
import dev.noxclient.setting.Setting;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** 67-style staff roster: star/rank/custom-name detection with join alerts. */
public class StaffWatch extends Module {
    public static final Map<String, String> STAFF = new ConcurrentHashMap<>();
    private final Setting.Str names = add(new Setting.Str("Staff names", ""));
    private final Setting.Str ranks = add(new Setting.Str("Rank keywords", "owner,admin,mod,helper,staff"));
    private final Setting.Str stars = add(new Setting.Str("Star symbols", "★☆✦✧✪✫✬✭✮✯⛤"));
    private final Setting.Bool alerts = add(new Setting.Bool("Alerts", true));
    private final Setting.Bool sound = add(new Setting.Bool("Alert sound", true));
    private final Setting.Num maxRows = add(new Setting.Num("Max rows", 6, 1, 20));
    public StaffWatch() { super("StaffWatch", "Lists online staff and vanished-risk signals", Category.RENDER); }

    @Override public void onTick() {
        if (mc.getConnection() == null) { STAFF.clear(); return; }
        var now = new java.util.HashMap<String, String>();
        for (var info : mc.getConnection().getListedOnlinePlayers()) {
            String name = info.getProfile().name();
            String display = info.getTabListDisplayName() != null ? info.getTabListDisplayName().getString() : name;
            String low = (name + " " + display).toLowerCase(Locale.ROOT);
            String rank = null;
            for (String s : names.get().split(",")) if (!s.isBlank() && name.equalsIgnoreCase(s.trim())) rank = "known";
            for (String s : ranks.get().split(",")) if (!s.isBlank() && low.contains(s.trim().toLowerCase(Locale.ROOT))) rank = s.trim();
            for (int i = 0; i < stars.get().length(); i++) if (display.indexOf(stars.get().charAt(i)) >= 0) rank = rank == null ? "star" : rank + "+star";
            if (rank != null) now.put(name, rank);
        }
        if (alerts.on()) for (String n : now.keySet()) if (!STAFF.containsKey(n)) {
            dev.noxclient.gui.Toasts.push("Staff online: " + n, 0xFFFF6666);
            if (sound.on() && mc.player != null) mc.player.playSound(net.minecraft.sounds.SoundEvents.NOTE_BLOCK_BELL.value(), .6f, 1.2f);
        }
        STAFF.clear(); STAFF.putAll(now);
    }
    public int maxRows() { return maxRows.intVal(); }
    @Override public String status() { return STAFF.size() + " staff online"; }
}
