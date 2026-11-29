package dev.noxclient.module.competitor;

import dev.noxclient.module.Category;
import dev.noxclient.module.Module;
import dev.noxclient.setting.Setting;

/** 67-style consolidated HUD controls for the rewritten overlay. */
public class ClientHud extends Module {
    public final Setting.Bool watermark = add(new Setting.Bool("Watermark", true));
    public final Setting.Bool arrayList = add(new Setting.Bool("ArrayList", true));
    public final Setting.Bool fps = add(new Setting.Bool("FPS", true));
    public final Setting.Bool ping = add(new Setting.Bool("Ping", false));
    public final Setting.Bool coordinates = add(new Setting.Bool("Coordinates", true));
    public final Setting.Bool direction = add(new Setting.Bool("Direction", true));
    public final Setting.Bool tps = add(new Setting.Bool("TPS", false));
    public ClientHud() { super("ClientHud", "Consolidated NOX HUD", Category.RENDER); setEnabled(true); }
}
