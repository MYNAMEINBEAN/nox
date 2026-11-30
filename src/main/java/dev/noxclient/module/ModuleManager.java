package dev.noxclient.module;

import dev.noxclient.NoxClient;
import dev.noxclient.module.competitor.*;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import dev.noxclient.gui.NoxWindowScreen;

import java.util.ArrayList;
import java.util.List;

/** Fresh competitor-derived module set. The 160 first-party modules were
 *  archived in .unlazy/nox-competitor-rebuild/removed-modules; only the curated
 *  replacements below are registered. */
public class ModuleManager {
    private final List<Module> all = new ArrayList<>();

    public void registerAll() {
        reg(new LegitAim());
        reg(new CrosshairTrigger());
        reg(new TotemGuard());
        reg(new ElytraKeySwap());
        reg(new CameraDetach());
        reg(new RoadWalker());
        reg(new OpticZoom());
        reg(new BrightWorld());
        reg(new PlayerWallhack());
        reg(new ContainerESP());
        reg(new DonutRegionMap());
        reg(new StaffWatch());
        reg(new ClipPrivacy());
        reg(new ClipStudio());
        reg(new InventoryPresets());
        reg(new GrowthChunkScan());
        reg(new BaseLightRadar());
        reg(new RemotePresenceRadar());
        reg(new SellAssistant());
        reg(new ChestSeller());
        reg(new MarketHunter());
        reg(new SchematicBuilder());
        reg(new SilentHome());
        reg(new XpGrinder());
        reg(new AutoMiner());
        reg(new HuntScanner());
        reg(new CombatKit());
        reg(new TpaPulse());
        reg(new CoordCapture());
        reg(new RelogGuard());
        reg(new ClientHud());
        reg(new ThemeControl());
        reg(new MusicHud());
        reg(new DiscordPresence());
    }

    private void reg(Module m) { all.add(m); }
    /** Late registration API retained for addons/premium infrastructure. */
    public void register(Module m) { reg(m); }
    /** Unload a dynamically registered module (premium pack drop). */
    public boolean remove(String name) {
        Module m = get(name);
        if (m == null) return false;
        if (m.isEnabled()) m.restore(false);
        return all.remove(m);
    }
    public List<Module> all() { return all; }
    public List<Module> by(Category c) { return all.stream().filter(m -> m.category == c).toList(); }
    public Module get(String name) {
        return all.stream().filter(m -> m.name.equalsIgnoreCase(name)).findFirst().orElse(null);
    }
    public void tick(Minecraft mc) {
        NoxClient.INSTANCE.config.tickPresetKeys();
        for (Module m : all) {
            if (m.keybind() > 0) {
                boolean down = InputConstants.isKeyDown(m.keybind())
                    || FAKE_KEYS.contains(m.keybind());
                if (m.holdMode()) {
                    pressed.put(m, down);
                    if (!NoxWindowScreen.open && down != m.isEnabled() && !(down && m.gated()))
                        m.setEnabled(down);
                } else {
                    Boolean was = pressed.put(m, down);
                    if (!NoxWindowScreen.open && down && was != Boolean.TRUE) m.toggle();
                }
            }
            if (m.isEnabled()) {
                try { m.onTick(); } catch (Throwable t) {
                    m.lastError = String.valueOf(t);
                    m.lastErrorAt = System.currentTimeMillis();
                    if (failed.add(m)) {
                        t.printStackTrace();
                        if (mc.player != null) mc.player.sendSystemMessage(
                            net.minecraft.network.chat.Component.literal(
                                "§c[NOX] " + m.name + " error: " + t));
                    }
                }
            }
        }
    }

    private final java.util.WeakHashMap<Module, Boolean> pressed = new java.util.WeakHashMap<>();
    /** Debug/test only — synthetic key states injected by DebugConsole. */
    public static final java.util.Set<Integer> FAKE_KEYS = new java.util.HashSet<>();
    private final java.util.Set<Module> failed = java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());
}
