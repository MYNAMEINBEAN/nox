package dev.noxclient.module.competitor;

import dev.noxclient.module.Category;
import dev.noxclient.module.Module;
import dev.noxclient.setting.Setting;
import dev.noxclient.gui.Toasts;

/** Anubis auto-relog refresh plus the PanicPay evacuation chain: on staff detection
 *  optionally sell the inventory, pay the balance to a trusted account and disconnect. */
public class RelogGuard extends Module {
    private final Setting.Num depthY = add(new Setting.Num("Below Y", -8, -60, 40));
    private final Setting.Num staleSec = add(new Setting.Num("Stale after seconds", 120, 30, 600));
    private final Setting.Num cooldownSec = add(new Setting.Num("Cooldown seconds", 300, 60, 1800));
    private final Setting.Bool panicEvac = add(new Setting.Bool("Panic evacuate", false));
    private final Setting.Bool panicSell = add(new Setting.Bool("Panic sell first", true));
    private final Setting.Str panicTarget = add(new Setting.Str("Panic pay target", ""));
    private int panicStep = -1; private long panicAt;
    private net.minecraft.client.multiplayer.ServerData server;
    private long reconnectAt = -1, lastFire, lastLight = System.currentTimeMillis();
    public RelogGuard() { super("RelogGuard", "Relogs to refresh passive chunk intel", Category.DONUTSMP); }
    public static void noteLightData() {
        if (dev.noxclient.NoxClient.INSTANCE != null
            && dev.noxclient.NoxClient.INSTANCE.modules.get("RelogGuard") instanceof RelogGuard r)
            r.lastLight = System.currentTimeMillis();
    }
    @Override public void onTick() {
        long now = System.currentTimeMillis();
        tickPanic(now);
        if (server != null && mc.level == null) {
            if (reconnectAt < 0) reconnectAt = now + 1200;
            if (now < reconnectAt) return;
            var s = server; server = null; reconnectAt = -1;
            try {
                net.minecraft.client.gui.screens.ConnectScreen.startConnecting(
                    new net.minecraft.client.gui.screens.TitleScreen(), mc,
                    net.minecraft.client.multiplayer.resolver.ServerAddress.parseString(s.ip), s, false, null);
                Toasts.push("RelogGuard: rejoining for fresh light data", 0xFF9AD5FF);
            } catch (Throwable ignored) {}
            return;
        }
        if (mc.player == null || mc.getCurrentServer() == null) return;
        if (dev.noxclient.util.StaffGuard.quiet() || dev.noxclient.util.AntiCheats.blocksActiveAutomation()) return;
        if (mc.player.getY() >= depthY.get()) return;
        if (now - lastLight < staleSec.get() * 1000L || now - lastFire < cooldownSec.get() * 1000L) return;
        if (mc.player.getDeltaMovement().horizontalDistanceSqr() < .0004) return;
        server = mc.getCurrentServer(); lastFire = now;
        mark("relog refresh"); mc.disconnectWithProgressScreen();
    }

    /** Anubis PanicPay chain, input-only through chat commands: sell everything,
     *  wire the balance to a trusted account, then get out. Triggered by staff
     *  detection; target must be configured explicitly or the chain stays inert. */
    private void tickPanic(long now) {
        if (!panicEvac.on()) { panicStep = -1; return; }
        String target = panicTarget.get().trim();
        if (target.isEmpty()) return;
        if (!dev.noxclient.util.StaffGuard.quiet()) { panicStep = -1; return; }
        if (mc.player == null || mc.getConnection() == null) return;
        if (panicStep < 0) { panicStep = 0; panicAt = now + 600; mark("panic evacuate triggered"); return; }
        if (now < panicAt) return;
        switch (panicStep) {
            case 0 -> {
                if (panicSell.on()) mc.getConnection().sendCommand("sell all");
                panicStep = 1; panicAt = now + 2500;
            }
            case 1 -> {
                mc.getConnection().sendCommand("pay " + target + " all");
                panicStep = 2; panicAt = now + 1800;
            }
            case 2 -> {
                panicStep = -1;
                Toasts.push("Panic evacuate: paid " + target + ", disconnecting", 0xFFFF5555);
                mc.disconnectWithProgressScreen();
            }
        }
    }
}

