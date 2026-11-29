package dev.noxclient.util;

import java.util.concurrent.atomic.AtomicLong;

/**
 * StaffGuard — global quiet window for staff-reactive automation.
 *
 * Threat model (nice-plot spec): staff-reactive correlations are THE giveaway
 * — if an admin joins/vanishes and the player instantly RTPs away or stops
 * digging, that timing correlation is detectable server-side and by staff
 * watching logs. So automated, server-visible behavior must not change
 * *inside* the detection window around a staff event.
 *
 * Two directions, both gated:
 *   quiet()    — true while staff is present or shortly after a staff event;
 *                modules that START automated actions must hold off. The
 *                delay itself is jittered per event so our "reaction" never
 *                lands on a fixed offset after join/leave packets.
 *   bump()     — called by staff detection (StaffLive) on join AND each poll
 *                while staff remains online (vanish = presence drops, but a
 *                vanished admin is exactly when you least want to act).
 *
 * NOT applied to: purely passive listeners (all intel/finder sniffing keeps
 * running — passivity is already invisible) and panic-style disables that
 * are themselves the required behavior (e.g. SusChunkFinder's teleport
 * anti-leak runs regardless).
 */
public final class StaffGuard {
    private StaffGuard() {}

    private static final AtomicLong lastStaffMs = new AtomicLong(0);
    private static final AtomicLong quietUntil = new AtomicLong(0);

    /** Default post-event hold time; jitter ±40% applied per bump. */
    public static final long BASE_QUIET_MS = 45_000;

    /** Staff event observed (join, or still-online poll). */
    public static void bump() {
        long now = System.currentTimeMillis();
        lastStaffMs.set(now);
        // jittered quiet window: 45s ± 40% — never a fixed correlation offset
        long jitter = (long) (BASE_QUIET_MS * (0.6 + Math.random() * 0.8));
        quietUntil.set(now + jitter);
    }

    /** True while inside the post-staff-event quiet window. */
    public static boolean quiet() {
        return System.currentTimeMillis() < quietUntil.get();
    }

    /** True if staff was seen within the last `ms`. */
    public static boolean staffRecent(long ms) {
        long t = lastStaffMs.get();
        return t != 0 && System.currentTimeMillis() - t < ms;
    }

    /** Remaining quiet ms (0 when not quiet) — for module status lines. */
    public static long quietLeft() {
        return Math.max(0, quietUntil.get() - System.currentTimeMillis());
    }

    public static void clear() { lastStaffMs.set(0); quietUntil.set(0); }
}
