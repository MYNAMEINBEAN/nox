package dev.noxclient.physics;

/** Generic GUI animation timing helpers retained as infrastructure. */
public final class AnimationSystem {
    private static long start = System.nanoTime();
    public static void tick(net.minecraft.client.Minecraft mc) {}
    public static float seconds() { return (System.nanoTime() - start) / 1_000_000_000f; }
    public static float approach(float cur, float target, float speed, float dt) {
        float t = 1f - (float)Math.exp(-speed * Math.max(.001f, dt));
        return cur + (target - cur) * t;
    }
    private AnimationSystem() {}
}
