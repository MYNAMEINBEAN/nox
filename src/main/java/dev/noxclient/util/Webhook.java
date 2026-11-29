package dev.noxclient.util;

/** Fire-and-forget Discord webhook POSTs. URL lives in <gameDir>/nox/webhook.txt —
 *  never in config/state (it's a secret). No URL = no-op. */
public final class Webhook {
    private static volatile String url;
    private static volatile long loadedAt;

    private Webhook() {}

    public static String url() {
        long now = System.currentTimeMillis();
        if (url == null || now - loadedAt > 60_000) {
            loadedAt = now;
            try {
                java.io.File f = new java.io.File(net.minecraft.client.Minecraft.getInstance()
                    .gameDirectory, "nox/webhook.txt");
                url = f.isFile() ? java.nio.file.Files.readString(f.toPath()).trim() : "";
            } catch (Throwable t) { url = ""; }
        }
        return url;
    }

    /** Posts {"content": msg} — returns quietly on any failure. */
    public static void send(String msg) {
        String u = url();
        if (u.isEmpty()) return;
        Thread.startVirtualThread(() -> {
            try {
                var body = ("{\"content\":\"" + esc(msg) + "\"}")
                    .getBytes(java.nio.charset.StandardCharsets.UTF_8);
                var req = java.net.http.HttpRequest.newBuilder(java.net.URI.create(u))
                    .header("Content-Type", "application/json")
                    .POST(java.net.http.HttpRequest.BodyPublishers.ofByteArray(body)).build();
                java.net.http.HttpClient.newHttpClient()
                    .sendAsync(req, java.net.http.HttpResponse.BodyHandlers.discarding());
            } catch (Throwable ignored) {}
        });
    }

    /** Rich embed post — still fire-and-forget, still no secret in config. */
    public static void embed(String title, String description, int color,
                             java.util.Map<String, String> fields) {
        String u = url();
        if (u.isEmpty()) return;
        Thread.startVirtualThread(() -> {
            try {
                StringBuilder json = new StringBuilder("{\"embeds\":[{");
                json.append("\"title\":\"").append(esc(title)).append("\",");
                json.append("\"description\":\"").append(esc(description)).append("\",");
                json.append("\"color\":").append(color & 0xFFFFFF).append(',');
                json.append("\"fields\":[");
                boolean first = true;
                for (var e : fields.entrySet()) {
                    if (!first) json.append(',');
                    first = false;
                    json.append("{\"name\":\"").append(esc(e.getKey())).append("\",")
                        .append("\"value\":\"").append(esc(e.getValue())).append("\",")
                        .append("\"inline\":true}");
                }
                json.append("]}]}");
                var body = json.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
                var req = java.net.http.HttpRequest.newBuilder(java.net.URI.create(u))
                    .header("Content-Type", "application/json")
                    .POST(java.net.http.HttpRequest.BodyPublishers.ofByteArray(body)).build();
                java.net.http.HttpClient.newHttpClient()
                    .sendAsync(req, java.net.http.HttpResponse.BodyHandlers.discarding());
            } catch (Throwable ignored) {}
        });
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "");
    }
}
