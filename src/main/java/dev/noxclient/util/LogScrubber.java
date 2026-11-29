package dev.noxclient.util;

import java.util.regex.Pattern;

/** Defensive opsec scrubber for exported logs/crash reports.
 *  Redacts home paths, webhook tokens, session-like tokens and exact block
 *  coordinates while keeping enough structure for debugging. */
public final class LogScrubber {
    private static final Pattern WEBHOOK = Pattern.compile(
        "https://discord(?:app)?\\.com/api/webhooks/\\d+/[\\w-]+", Pattern.CASE_INSENSITIVE);
    private static final Pattern TOKEN = Pattern.compile(
        "\\b(?:token|session|accessToken|authorization|webhook)[=: ]+[\"']?[\\w.\\-/+=]{12,}[\"']?",
        Pattern.CASE_INSENSITIVE);
    private static final Pattern HOME = Pattern.compile(
        "(?:/home/[\\w.-]+|/var/home/[\\w.-]+|C:\\\\Users\\\\[^\\s\\\\]+)");
    private static final Pattern COORDS = Pattern.compile(
        "\\b(-?\\d{2,7})(?:\\.\\d+)?[, ]+(-?\\d{1,3})(?:\\.\\d+)?[, ]+(-?\\d{2,7})(?:\\.\\d+)?\\b");

    private LogScrubber() {}

    public static String scrub(String raw) {
        if (raw == null) return "";
        String out = WEBHOOK.matcher(raw).replaceAll("[redacted-webhook]");
        out = TOKEN.matcher(out).replaceAll("[redacted-token]");
        out = HOME.matcher(out).replaceAll("[redacted-home]");
        out = COORDS.matcher(out).replaceAll(m -> {
            try {
                long x = Math.round(Long.parseLong(m.group(1)) / 16.0) * 16;
                long z = Math.round(Long.parseLong(m.group(3)) / 16.0) * 16;
                return x + " " + m.group(2) + " " + z + " [xz-rounded]";
            } catch (Throwable t) { return "[redacted-coords]"; }
        });
        return out;
    }
}
