package dev.noxclient.module.competitor;

import dev.noxclient.module.Category;
import dev.noxclient.module.Module;
import dev.noxclient.setting.Setting;
import dev.noxclient.media.MediaService;
import dev.noxclient.media.LyricsService;

/** Now-playing card with lrclib synced lyrics, lyrics-mod style. Cross-platform
 *  media capture: playerctl (Linux), osascript/nowplaying-cli (macOS),
 *  Windows GSMTC via a persistent session watcher. */
public class MusicHud extends Module {
    public final Setting.Mode style = add(new Setting.Mode("Style", "Card", "Card", "Compact", "Borderless"));
    public final Setting.Bool lyrics = add(new Setting.Bool("Lyrics", true));
    public final Setting.Num contextLines = add(new Setting.Num("Context lines", 2, 0, 2));
    public final Setting.Bool progress = add(new Setting.Bool("Progress bar", true));
    public final Setting.Num posX = add(new Setting.Num("X", 8, 0, 2000));
    public final Setting.Num posY = add(new Setting.Num("Y", 200, 0, 2000));

    public MusicHud() { super("MusicHud", "Now playing + synced lyrics", Category.RENDER); }

    @Override protected void onEnable() {
        MediaService.start(MediaService.Consumer.SPOTIFY_HUD);
        LyricsService.start();
    }
    @Override protected void onDisable() {
        MediaService.stop(MediaService.Consumer.SPOTIFY_HUD);
        LyricsService.stop();
    }

    public static MusicHud get() {
        return dev.noxclient.NoxClient.INSTANCE == null ? null :
            dev.noxclient.NoxClient.INSTANCE.modules.get("MusicHud") instanceof MusicHud m ? m : null;
    }
    @Override public String status() {
        return MediaService.active() ? MediaService.artist() + " - " + MediaService.title() : "no media";
    }
}
