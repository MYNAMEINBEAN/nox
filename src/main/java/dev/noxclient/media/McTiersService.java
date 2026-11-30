package dev.noxclient.media;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Gooba-style mctiers lookup — PREPARED scaffold, not yet wired into nametags.
 *
 *  Resolves a player name to tiers per kit (sword, axe, mace, uhc, pot, smp,
 *  nethop, crystal + subtiers) from the public mctiers.io API, cached in
 *  memory. Everything is async — never blocks the render or client tick.
 *
 *  Wiring plan (next batch):
 *   1. PlayerWallhack/NametagRenderMixin calls {@link #lookup(String)} per
 *      visible player (deduped internally — one fetch per name per session).
 *   2. {@link #tierBadge(String)} returns a compact string like
 *      "HT2 sword · LT3 mace" or "" while loading/unknown.
 *   3. Optional icon textures (Gooba ships axe/mace/pot/sword pngs) can be
 *      re-created in NOX style — do NOT ship Gooba's ripped textures.
 */
public final class McTiersService {
    private McTiersService() {}

    private static final String PROFILE_API = "https://mctiers.io/api/profile/%s";
    private static final String MOJANG_API  = "https://api.minecraftservices.com/minecraft/profile/lookup/name/%s";
    private static final HttpClient HTTP = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(6)).followRedirects(HttpClient.Redirect.NORMAL).build();

    /** name -> fetch state: null = unknown, "LOADING", or cached json key set */
    private static final Map<String, JsonObject> cache = new ConcurrentHashMap<>();
    private static final Map<String, Long> inflight = new ConcurrentHashMap<>();

    /** Kits we surface, in display order. Keys match the api response. */
    public static final String[] KITS = {
        "sword", "axe", "mace", "crystal", "uhc", "pot", "smp", "nethop"
    };

    /** Kick off an async lookup if needed. Cheap to call every frame. */
    public static void lookup(String playerName) {
        if (playerName == null || playerName.isEmpty()) return;
        String key = playerName.toLowerCase();
        if (cache.containsKey(key)) return;
        Long started = inflight.putIfAbsent(key, System.currentTimeMillis());
        if (started != null) return;
        Thread.ofVirtual().start(() -> {
            try {
                JsonObject profile = fetchProfile(playerName);
                cache.put(key, profile == null ? new JsonObject() : profile);
            } catch (Throwable t) {
                cache.put(key, new JsonObject());   // negative-cache, no retry storm
            } finally {
                inflight.remove(key);
            }
        });
    }

    /** Compact badge text: best 2 tiers, e.g. "HT2 sword · LT1 mace".
     *  "" while loading or when the player has no rankings. */
    public static String tierBadge(String playerName) {
        JsonObject p = cache.get(playerName == null ? "" : playerName.toLowerCase());
        if (p == null || !p.has("rankings")) return "";
        StringBuilder sb = new StringBuilder();
        for (String kit : KITS) {
            if (!p.getAsJsonObject("rankings").has(kit)) continue;
            JsonObject r = p.getAsJsonObject("rankings").getAsJsonObject(kit);
            if (!r.has("tier") || !r.has("pos")) continue;
            int tier = r.get("tier").getAsInt();
            int pos = r.get("pos").getAsInt();
            if (tier <= 0) continue;
            if (sb.length() > 0) sb.append(" · ");
            sb.append(pos > 0 ? "HT" : "LT").append(tier).append(' ').append(kit);
            if (countOccurrences(sb) >= 2) break;
        }
        return sb.toString();
    }

    private static int countOccurrences(StringBuilder sb) {
        int n = 1;
        for (int i = 0; i < sb.length(); i++) if (sb.charAt(i) == '·') n++;
        return n;
    }

    public static boolean ready(String playerName) {
        return cache.containsKey(playerName == null ? "" : playerName.toLowerCase());
    }

    /* ---------------- http ---------------- */

    private static JsonObject fetchProfile(String name) throws Exception {
        // mctiers profiles key off the mojang uuid — resolve first
        HttpRequest ureq = HttpRequest.newBuilder(URI.create(MOJANG_API.formatted(name)))
            .timeout(Duration.ofSeconds(8)).GET().build();
        HttpResponse<String> ur = HTTP.send(ureq, HttpResponse.BodyHandlers.ofString());
        if (ur.statusCode() != 200) return null;
        JsonObject u = JsonParser.parseString(ur.body()).getAsJsonObject();
        String uuid = u.get("id").getAsString();
        HttpRequest preq = HttpRequest.newBuilder(URI.create(PROFILE_API.formatted(uuid)))
            .timeout(Duration.ofSeconds(8)).header("User-Agent", "NOX-Client").GET().build();
        HttpResponse<String> pr = HTTP.send(preq, HttpResponse.BodyHandlers.ofString());
        if (pr.statusCode() != 200) return null;
        return JsonParser.parseString(pr.body()).getAsJsonObject();
    }
}
