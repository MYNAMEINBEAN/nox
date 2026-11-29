package dev.noxclient.render;

/** CustomSky was removed in the competitor rebuild; shader sky is disabled. */
public final class NoxShaderSky {
    public static boolean active() { return false; }
    public static void prepareFrame() {}
    public static boolean render(com.mojang.renderpearl.api.commands.RenderPass pass) { return false; }
    private NoxShaderSky() {}
}
