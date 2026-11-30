package dev.noxclient.module.competitor;

import dev.noxclient.module.Category;
import dev.noxclient.module.Module;
import dev.noxclient.setting.Setting;
import dev.noxclient.media.MediaService;

/** Discord Rich Presence control: what the NOX activity card shows.
 *  Presence itself rides NoxRPC's IPC implementation (native/flatpak/snap
 *  sockets on Linux+macOS, named pipes on Windows). */
public class DiscordPresence extends Module {
    public final Setting.Bool showServer = add(new Setting.Bool("Show server", true));
    public final Setting.Bool showMusic = add(new Setting.Bool("Show music", true));
    public final Setting.Bool showVersion = add(new Setting.Bool("Show version", true));

    public DiscordPresence() { super("DiscordPresence", "Discord rich presence control", Category.MISC); setEnabled(true); }

    @Override protected void onEnable() {
        if (dev.noxclient.NoxClient.INSTANCE != null && dev.noxclient.NoxClient.INSTANCE.rpc != null) dev.noxclient.NoxClient.INSTANCE.rpc.setEnabled(true);
    }
    @Override protected void onDisable() {
        if (dev.noxclient.NoxClient.INSTANCE != null && dev.noxclient.NoxClient.INSTANCE.rpc != null) dev.noxclient.NoxClient.INSTANCE.rpc.setEnabled(false);
    }

    public static DiscordPresence get() {
        return dev.noxclient.NoxClient.INSTANCE == null ? null :
            dev.noxclient.NoxClient.INSTANCE.modules.get("DiscordPresence") instanceof DiscordPresence m ? m : null;
    }
    /** State line for the activity card, honoring user privacy toggles. */
    public static String stateLine(String server) {
        DiscordPresence m = get();
        if (m != null && m.showMusic.on() && MediaService.active())
            return "\u266a " + MediaService.artist() + " - " + MediaService.title();
        if (m == null || m.showServer.on())
            return server != null ? "playing " + server : "on DonutSMP";
        return "on DonutSMP";
    }
    public static boolean versionShown() {
        DiscordPresence m = get();
        return m == null || m.showVersion.on();
    }
}
