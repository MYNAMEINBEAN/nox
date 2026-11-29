package dev.noxclient.module.competitor;

import dev.noxclient.module.Category;
import dev.noxclient.module.Module;
import dev.noxclient.setting.Setting;
import net.minecraft.client.Minecraft;

/** 67 NameProtect/SkinProtect merge — stream-safe identity masking. */
public class ClipPrivacy extends Module {
    public final Setting.Str alias = add(new Setting.Str("Your alias", "You"));
    public final Setting.Mode others = add(new Setting.Mode("Others", "Aliases", "Aliases", "Blank", "Player #"));
    public final Setting.Bool selfOnly = add(new Setting.Bool("Self only", false));
    public final Setting.Bool hideSkin = add(new Setting.Bool("Hide skin", true));
    public final Setting.Bool hideCoords = add(new Setting.Bool("Hide coords", true));
    public ClipPrivacy() { super("ClipPrivacy", "Masks names and skins in clips", Category.RENDER); }
    public static ClipPrivacy get() {
        return dev.noxclient.NoxClient.INSTANCE == null ? null :
            dev.noxclient.NoxClient.INSTANCE.modules.get("ClipPrivacy") instanceof ClipPrivacy c ? c : null;
    }
    public static boolean active() { ClipPrivacy c = get(); return c != null && c.isEnabled(); }
    public static String replacement(boolean self) {
        ClipPrivacy c = get(); if (c == null) return "Player";
        return self ? c.alias.get() : switch (c.others.get()) {
            case "Blank" -> " "; case "Player #" -> "Player"; default -> "Player"; };
    }
    public static boolean coordsHidden() { ClipPrivacy c = get(); return c != null && c.isEnabled() && c.hideCoords.on(); }
    public static boolean maskSkinSelf() { ClipPrivacy c = get(); return c != null && c.isEnabled() && c.hideSkin.on(); }
}
