package dev.noxclient.module;

/** Group anchor — a real module whose card represents a folder of member
 *  modules. Toggling arms every member; toggling off disarms only what it
 *  armed. RMB on its card opens the member folder (full module cards with
 *  every setting intact). Subclasses hook per-member behavior via onArm. */
public class SuiteModule extends Module {
    private final String[] members;
    protected final java.util.Set<String> armed = new java.util.HashSet<>();

    public SuiteModule(String name, String desc, Category cat, String... members) {
        super(name, desc, cat);
        this.members = members;
    }

    public String[] members() { return members; }
    public int memberCount() { return members.length; }

    @Override protected void onEnable() {
        for (String n : members) {
            Module m = dev.noxclient.NoxClient.INSTANCE.modules.get(n);
            if (m == null || m == this) continue;
            onArm(m);
            if (!m.isEnabled()) {
                try { m.setEnabled(true); } catch (Throwable ignored) {}
                if (m.isEnabled()) armed.add(n);
            }
        }
    }

    @Override protected void onDisable() {
        for (String n : armed) {
            Module m = dev.noxclient.NoxClient.INSTANCE.modules.get(n);
            if (m != null) {
                try { m.setEnabled(false); } catch (Throwable ignored) {}
            }
        }
        armed.clear();
        onDisarmed();
    }

    /** Called for every member before it is enabled (e.g. quiet its chat). */
    protected void onArm(Module m) {}
    /** Called after the suite disarmed. */
    protected void onDisarmed() {}
}
