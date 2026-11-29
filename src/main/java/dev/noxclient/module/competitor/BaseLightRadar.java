package dev.noxclient.module.competitor;

import dev.noxclient.module.Category;
import dev.noxclient.module.Module;
import dev.noxclient.setting.Setting;
import dev.noxclient.util.LightIntel;

/** Anubis prime technique: passive server blocklight/skylight intelligence. */
public class BaseLightRadar extends Module {
    private final Setting.Num minScore = add(new Setting.Num("Min score", 12, 1, 80));
    private final Setting.Bool zeroedSky = add(new Setting.Bool("Skylight structures", true));
    private final Setting.Bool blocklight = add(new Setting.Bool("Blocklight diffs", true));
    private final Setting.Bool light5 = add(new Setting.Bool("Hidden light-5 buds", true));
    public BaseLightRadar() { super("BaseLightRadar", "Passive server-light base radar", Category.DONUTSMP); }

    @Override public void onTick() {
        if (mc.player == null) return;
        int best = 0;
        for (var ci : LightIntel.chunks().values()) {
            int score = 0;
            if (zeroedSky.on()) score += ci.zeroedSections * 12;
            if (blocklight.on()) score += Math.min(30, ci.changedNibbles / 6);
            if (light5.on()) score += ci.light5Cells * 2;
            if (System.currentTimeMillis() - ci.lastChange < 60000) score += 8;
            if (score >= minScore.get()) best = Math.max(best, score);
        }
        if (best > 0) mark("light evidence score " + best);
    }
    @Override public String status() {
        int hot = 0;
        for (var ci : LightIntel.chunks().values()) if (LightIntel.score(ci) >= minScore.get()) hot++;
        return hot + " light-hot chunks";
    }
}
