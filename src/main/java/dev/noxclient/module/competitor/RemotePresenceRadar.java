package dev.noxclient.module.competitor;

import dev.noxclient.module.Category;
import dev.noxclient.module.Module;
import dev.noxclient.setting.Setting;
import dev.noxclient.util.SimSignals;

/** Anubis playerbypass2: remote entity traffic means someone else is warming chunks. */
public class RemotePresenceRadar extends Module {
    private final Setting.Num radius = add(new Setting.Num("Track radius chunks", 24, 8, 64));
    private final Setting.Bool alerts = add(new Setting.Bool("Alerts", true));
    private int lastPins;
    public RemotePresenceRadar() { super("RemotePresenceRadar", "Detects activity beyond your simulation distance", Category.DONUTSMP); }
    @Override public void onTick() {
        SimSignals.tick(mc, radius.intVal());
        int n = SimSignals.pins().size();
        if (alerts.on() && n > lastPins) dev.noxclient.gui.Toasts.push("Remote presence signal " + n, 0xFFFFAA40);
        lastPins = n;
    }
    @Override public String status() { return SimSignals.pins().size() + " remote pins"; }
}
