package dev.noxclient.util;

import dev.noxclient.util.LightIntel.SkySig;

import java.util.Arrays;

/** Nibble math + skylight classification — the wire-encoding invariants the
 *  finders depend on. MC-free: operates on raw section arrays only. */
public final class LightIntelTest {
    public static void main(String[] args) {
        check(LightIntel.classify(new byte[2048]) == SkySig.ZEROED, "zeroed skylight = artificial");
        byte[] full = new byte[2048]; Arrays.fill(full, (byte) 0xFF);
        check(LightIntel.classify(full) == SkySig.UNIFORM, "uniform max = lit sky");
        byte[] mixed = new byte[2048]; mixed[7] = 0x3F;
        check(LightIntel.classify(mixed) == SkySig.NORMAL, "mixed = normal");
        byte[] tiny = new byte[10];
        check(LightIntel.classify(tiny) == SkySig.ZEROED, "short array still classifies");

        // nibble roundtrip via test hook: cell index = y<<8|z<<4|x (matches 67Client ServerLightCache)
        byte[] sec = new byte[2048];
        int cell = (3 & 15) << 8 | (5 & 15) << 4 | (9 & 15);   // x=9,y=3,z=5
        sec[cell >> 1] = (byte) (5 << ((cell & 1) * 4));        // light 5 at odd/even nibble
        LightIntel.testPutBlocklight(2, -1, 7, sec);
        check(LightIntel.serverLight((2 << 4) + 9, (-1 << 4) + 3, (7 << 4) + 5) == 5, "light-5 nibble readback");
        check(LightIntel.serverLight((2 << 4) + 9, (-1 << 4) + 3, (7 << 4) + 6) == 0, "adjacent stays dark");
        check(LightIntel.serverLight(0, 100, 0) == -1, "unknown section = -1");

        System.out.println("LightIntel checks PASS");
    }

    private static void check(boolean ok, String m) { if (!ok) throw new AssertionError(m); }
}
