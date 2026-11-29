package dev.noxclient.module.competitor;

import dev.noxclient.module.Category;
import dev.noxclient.module.Module;
import dev.noxclient.setting.Setting;

/** DonutSMP region grid HUD — Anubis tunables merged with 67's simple presentation. */
public class DonutRegionMap extends Module {
    public final Setting.Num opacity = add(new Setting.Num("Opacity", 70, 10, 100));
    public final Setting.Bool gridLines = add(new Setting.Bool("Grid lines", true));
    public final Setting.Bool cellNumbers = add(new Setting.Bool("Cell numbers", true));
    public final Setting.Bool legend = add(new Setting.Bool("Legend", true));
    public final Setting.Bool coordinates = add(new Setting.Bool("Coordinates", true));
    public final Setting.Num scale = add(new Setting.Num("Scale", 1.0, .5, 2.0));
    public DonutRegionMap() { super("DonutRegionMap", "DonutSMP server region map", Category.RENDER); }
}
