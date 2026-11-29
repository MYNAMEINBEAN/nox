package dev.noxclient.module.competitor;

import dev.noxclient.module.Category;
import dev.noxclient.module.Module;
import dev.noxclient.setting.Setting;

/** 67-style fullbright through the lightmap hook. */
public class BrightWorld extends Module {
    private final Setting.Num gamma = add(new Setting.Num("Gamma", 12, 1, 15));
    public BrightWorld() { super("BrightWorld", "Maximum brightness everywhere", Category.RENDER); }
    public float scale() { return Math.min(1f, gamma.floatVal() / 15f); }
}
