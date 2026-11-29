package dev.noxclient.module.competitor;

import dev.noxclient.module.Category;
import dev.noxclient.module.Module;
import dev.noxclient.setting.Setting;
import net.minecraft.network.chat.Component;

/** Corz SilentHome/HomeHop + Water AutoChunkLoader merge: jittered DonutSMP
 *  home/RTP command chains, plus a chunk-loader cycle that keeps base chunks
 *  entity-ticking by rotating /home visits on a long cooldown. */
public class SilentHome extends Module {
    private final Setting.Mode workflow = add(new Setting.Mode("Workflow", "RTP then home", "Home", "Set home", "RTP then home", "Home then RTP", "Chunk loader"));
    private final Setting.Str homeName = add(new Setting.Str("Home name", "base"));
    private final Setting.Num warmupSeconds = add(new Setting.Num("Warmup seconds", 8, 2, 30));
    private final Setting.Num jitterSeconds = add(new Setting.Num("Jitter seconds", 5, 0, 20));
    private final Setting.Str secondHome = add(new Setting.Str("Second home", ""));
    private final Setting.Num chunkCycleMin = add(new Setting.Num("Chunk cycle minutes", 6, 1, 60));
    private final Setting.Bool repeat = add(new Setting.Bool("Repeat", false));
    private final Setting.Bool chatLog = add(new Setting.Bool("Chat log", true));
    private final java.util.Random rnd = new java.util.Random();
    private java.util.ArrayDeque<String> queue = new java.util.ArrayDeque<>();
    private long nextAt; private boolean ran;

    public SilentHome() { super("SilentHome", "Safe jittered home/RTP command routing", Category.DONUTSMP); }

    @Override protected void onEnable() { ran = false; prepare(); }
    private void prepare() {
        queue.clear();
        String h = homeName.get().trim().replaceAll("[^A-Za-z0-9_\\-]", "");
        if (h.isEmpty()) h = "base";
        switch (workflow.get()) {
            case "Chunk loader" -> {
                // Water AutoChunkLoader approach: ping-pong between homes on a slow
                // cycle; every arrival re-tickets the region's chunks server-side.
                String h2 = secondHome.get().trim().replaceAll("[^A-Za-z0-9_\\-]", "");
                if (h2.isEmpty()) h2 = h;
                queue.add("home " + h);
                queue.add("home " + h2);
                repeat.set(true);
            }
            case "Home" -> queue.add("home " + h);
            case "Set home" -> queue.add("sethome " + h);
            case "Home then RTP" -> { queue.add("home " + h); queue.add("rtp"); }
            default -> { queue.add("rtp"); queue.add("home " + h); }
        }
        nextAt = System.currentTimeMillis() + 500 + rnd.nextInt(900);
    }

    @Override public void onTick() {
        if (mc.player == null || mc.getConnection() == null) return;
        if (dev.noxclient.util.StaffGuard.quiet()) { nextAt = System.currentTimeMillis() + 1000; return; }
        long now = System.currentTimeMillis();
        if (now < nextAt) return;
        String cmd = queue.poll();
        if (cmd == null) {
            ran = true;
            if (repeat.on()) prepare(); else setEnabled(false);
            return;
        }
        mc.getConnection().sendCommand(cmd);
        mark("sent /" + cmd);
        say("/" + cmd);
        double base = workflow.get().equals("Chunk loader") ? chunkCycleMin.get() * 60
            : queue.isEmpty() ? 1.0 : warmupSeconds.get();
        double jitter = rnd.nextDouble() * jitterSeconds.get();
        nextAt = now + (long)((base + jitter) * 1000);
    }
    private void say(String s) {
        if (chatLog.on() && mc.player != null) mc.player.sendSystemMessage(Component.literal("§7[NOX] home: " + s));
    }
    @Override public String status() {
        if (!queue.isEmpty()) return "queued " + queue.peek();
        return ran ? "workflow complete" : "waiting";
    }
}
