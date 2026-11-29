package dev.noxclient.module.competitor;

import dev.noxclient.module.Category;
import dev.noxclient.module.Module;
import dev.noxclient.setting.Setting;

/** 67-style optical zoom; CameraFovMixin consumes factor/smoothing. */
public class OpticZoom extends Module {
    public final Setting.Num factor = add(new Setting.Num("Factor", 4, 2, 10));
    public final Setting.Bool smooth = add(new Setting.Bool("Smooth", true));
    public OpticZoom() { super("OpticZoom", "Optical zoom", Category.MOVEMENT); defaults(-1, "Hold"); }
}
