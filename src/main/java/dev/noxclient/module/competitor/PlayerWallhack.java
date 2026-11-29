package dev.noxclient.module.competitor;

import dev.noxclient.module.Category;
import dev.noxclient.module.Module;
import dev.noxclient.setting.Setting;

/** 67/Corz-style player ESP; rendering is centralized in NoxOverlay. */
public class PlayerWallhack extends Module {
    public final Setting.Mode style = add(new Setting.Mode("Style", "Box", "Box", "Outline", "Glow"));
    public final Setting.Bool tracers = add(new Setting.Bool("Tracers", false));
    public final Setting.Bool names = add(new Setting.Bool("Names", true));
    public final Setting.Bool health = add(new Setting.Bool("Health", true));
    public final Setting.Num maxDist = add(new Setting.Num("Max distance", 160, 24, 512));
    public PlayerWallhack() { super("PlayerWallhack", "Highlights players through walls", Category.RENDER); }
}
