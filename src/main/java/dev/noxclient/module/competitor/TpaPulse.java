package dev.noxclient.module.competitor;

import dev.noxclient.module.Category;
import dev.noxclient.module.Module;
import dev.noxclient.setting.Setting;

/** 67-style humanized TPA request pulse. */
public class TpaPulse extends Module {
    private final Setting.Mode mode = add(new Setting.Mode("Mode", "TPA", "TPA", "TPAHere"));
    private final Setting.Str target = add(new Setting.Str("Target", ""));
    private final Setting.Num delayMs = add(new Setting.Num("Delay ms", 2000, 250, 10000));
    private final Setting.Num humanize = add(new Setting.Num("Humanize %", 25, 0, 60));
    private final Setting.Bool notify = add(new Setting.Bool("Notify", false));
    private long next;
    private final java.util.Random rnd = new java.util.Random();
    public TpaPulse() { super("TpaPulse", "Sends human-paced TPA requests", Category.DONUTSMP); }
    @Override public void onTick() {
        if (mc.getConnection() == null || target.get().isBlank()) return;
        long now = System.currentTimeMillis();
        if (now < next) return;
        mc.getConnection().sendCommand(("TPAHere".equals(mode.get()) ? "tpahere " : "tpa ") + target.get().trim());
        if (notify.on()) dev.noxclient.gui.Toasts.push("TPA sent to " + target.get(), 0xFF9AD5FF);
        double j = 1 + (rnd.nextDouble() * 2 - 1) * humanize.get() / 100;
        next = now + Math.max(250, (long)(delayMs.get() * j));
        mark("sent tpa");
    }
}
