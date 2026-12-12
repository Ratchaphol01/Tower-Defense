package utils;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.EnumMap;
import java.util.Map;
import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaException;
import javafx.scene.media.MediaPlayer;

/**
 * Manages looping menu and battle music separately from one-shot sound effects.
 * {@link application.Main} shares one manager with the menu and game sessions so their volume
 * settings persist. It uses JavaFX media playback and limits repeated combat sounds per effect.
 */
public final class SoundManager implements AutoCloseable {
    /**
     * Sound events with a bundled filename and a flag for combat volume and rate limiting. The
     * controller and view use these event values to request playback.
     */
    public enum Effect { //เอาไว้ระบุว่าแต่ละเหตุการใช้เสียงอะไร
        /** Menu or gameplay button click. */
        CLICK("button_click.wav", false),
        /** Successful hero deployment. */
        HERO_DEPLOY("hero_deploy.wav", false),
        /** Successful hero upgrade. */
        HERO_UPGRADE("hero_upgrade.wav", false),
        /** Beginning of a new wave. */
        WAVE_START("wave_start.wav", false),
        /** Result cue when all waves are cleared. */
        VICTORY("victory.wav", false),
        /** Result cue when the base reaches zero HP. */
        DEFEAT("defeat.wav", false),
        /** Launch of an archer's visual arrow. */
        ARROW_RELEASE("archer_attack.wav", true),
        /** Arrival of a visual arrow at its fixed impact point. */
        ARROW_IMPACT("arrow_hit.wav", true),
        /** Launch of a gunner's visual shot. */
        GUNSHOT("gunner_attack.wav", true),
        /** Arrival of an explosive shot. */
        EXPLOSION("explosion.wav", true),
        /** Launch of a mage's visual bolt. */
        MAGIC_RELEASE("mage_attack.wav", true),
        /** Arrival of a visual magic bolt. */
        MAGIC_IMPACT("magic_hit.wav", true),
        /** Removal of a defeated enemy. */
        ENEMY_DEATH("enemy_death.wav", true),
        /** Damage from an enemy reaching the base. */
        BASE_HIT("base_damage.wav", true);

        /** Name of the bundled WAV asset for this event. */
        private final String filename;
        /** Whether combat gain and rate limiting apply to this event. */
        private final boolean combat;

        /**
         * Associates an event with a sound resource and playback rules.
         *
         * @param filename WAV filename within the effects folder
         * @param combat whether to reduce gain and limit repeated playback
         */
        Effect(String filename, boolean combat) {
            this.filename = filename;
            this.combat = combat;
        }
    }

    /** Multiplier applied to combat effect volume. */
    private static final double COMBAT_GAIN = 0.6;
    /** Minimum interval between plays of the same combat effect in nanoseconds. */
    private static final long COMBAT_COOLDOWN_NANOS = 65_000_000L;
    /** Effect clips that were successfully loaded. */
    private final Map<Effect, AudioClip> effects = new EnumMap<>(Effect.class); //new enum class effect
    /** Per-effect timestamp of the last accepted combat sound. */
    private final Map<Effect, Long> lastCombatPlayback = new EnumMap<>(Effect.class);
    /** Resolved URL of the menu music, if available. */
    private final URL menuMusic = musicSource("menu_bgm.mp3");
    /** Resolved URL of the battle music, if available. */
    private final URL gameMusic = musicSource("game_bgm.mp3");
    /** Stored music volume used by the player and settings. */
    private double musicVolume = 0.35;
    /** Stored volume used for new effect playback. */
    private double effectsVolume = 0.55;
    /** Current looping player, or {@code null} when no player is active. */
    private MediaPlayer music;
    /** URL of the track loaded in the current player. */
    private URL currentTrack;

    /**
     * Loads available effects and prepares music URLs. Missing audio and clips that cannot be
     * created are left silent.
     */
    public SoundManager() {
        for (Effect effect : Effect.values()) {
            URL source = AssetLoader.resource("sounds/sfx/" + effect.filename);
            if (source != null) {
                try {
                    effects.put(effect, new AudioClip(source.toExternalForm())); //toExternalForm() แปลง ui to string
                } catch (MediaException ignored) {
                    // Unavailable clips stay silent for this session.
                }
            }
        }
    }

    //1. source.openStream() เปิดอ่านข้อมูลเพลงที่อยู่ข้างใน JAR
    //2. createTempFile(...) สร้างไฟล์ .mp3 เปล่าบนดิสก์ แล้ว deleteOnExit() ตั้งให้ลบตอนโปรแกรมปิดตามปกติ
    //3. Files.copy(...) เอาข้อมูลเพลงจาก JAR มาใส่ไฟล์นั้น
    //4. track.toUri().toURL() คืนตำแหน่งไฟล์ใหม่ เช่น file:/tmp/tower-music-123.mp3 ถ้าอ่านหรือคัดลอกไม่ได้ catch จะคืน URL เดิมให้ลองใช้
    /**
     * Resolves a music resource. For a packaged resource, attempts to copy the MP3 to a temporary
     * file for native playback and falls back to the original URL on an I/O failure.
     *
     * @param filename MP3 filename relative to the background music folder
     * @return the resource or temporary-file URL, or {@code null} if absent
     */
    private static URL musicSource(String filename) {
        URL source = AssetLoader.resource("sounds/bgm/" + filename);
        if (source == null || !"jar".equals(source.getProtocol())) {
            return source;
        }

        // The native macOS music player needs a file URL for packaged MP3s.
        try (InputStream stream = source.openStream()) {
            Path track = Files.createTempFile("tower-music-", ".mp3");
            track.toFile().deleteOnExit();
            Files.copy(stream, track, StandardCopyOption.REPLACE_EXISTING);
            return track.toUri().toURL();
        } catch (IOException ignored) {
            return source;
        }
    }

    /**
     * Provides the current setting for the music slider.
     *
     * @return stored music volume
     */
    public double getMusicVolume() {
        return musicVolume;
    }

    /**
     * Stores the requested volume and applies it to the current player if present.
     *
     * @param volume requested volume, normally from zero to one
     */
    public void setMusicVolume(double volume) {
        musicVolume = volume;
        if (music != null) {
            music.setVolume(volume);
        }
    }

    /**
     * Provides the current setting for the sound effects slider.
     *
     * @return stored effects volume
     */
    public double getEffectsVolume() {
        return effectsVolume;
    }

    /**
     * Stores the volume used by future effects. Setting it to zero also stops current effects and
     * clears their cooldown history.
     *
     * @param volume requested volume, normally from zero to one
     */
    public void setEffectsVolume(double volume) {
        effectsVolume = volume;
        if (volume == 0) {
            stopEffects();
        }
    }

    /**
     * Selects looping menu music and reuses the current player if it already has this track.
     */
    public void playMenuMusic() {
        playMusic(menuMusic);
    }

    /**
     * Selects looping battle music and reuses the current player if it already has this track.
     */
    public void playGameMusic() {
        playMusic(gameMusic);
    }

    /**
     * Keeps an existing player for the same track. Otherwise disposes the old player, starts the
     * new track on a loop and clears it if playback reports a media error.
     *
     * @param track track URL, or {@code null} to leave music stopped
     */
    private void playMusic(URL track) {
        //ถ้าขอเพลงเดิม ให้เล่นต่อไป
        if (music != null && currentTrack.equals(track)) {
            return;
        }
        //ถ้าขอเพลงใหม่ ให้หยุดเพลงเก่าก่อน
        stopMusic();
        if (track == null) {
            return;
        }

        try {
            //สร้างตัวเล่นและเปิดเพลงใหม่
            MediaPlayer player = new MediaPlayer(new Media(track.toExternalForm()));
            music = player;
            currentTrack = track;
            player.setCycleCount(MediaPlayer.INDEFINITE);
            player.setVolume(musicVolume);
            player.setOnError(() -> {
                if (music == player) {
                    stopMusic();
                }
            });
            player.play();
        } catch (MediaException ignored) {
            stopMusic();
        }
    }

    /**
     * Stops and disposes the current player if present, then leaves the manager ready to select
     * another track.
     */
    public void stopMusic() {
        if (music != null) {
            MediaPlayer player = music;
            music = null;
            currentTrack = null;
            try {
                player.stop();
            } finally {
                player.dispose();
            }
        }
    }

    /**
     * Plays the requested loaded clip when effects are audible. Combat clips use reduced gain and
     * repeated requests for the same effect within 65 milliseconds are ignored.
     *
     * @param effect event whose clip should play
     */
    public void playEffect(Effect effect) {
        //หาเสียงที่จะเล่น
        AudioClip clip = effects.get(effect);
        if (effectsVolume <= 0 || clip == null) {
            return;
        }

        if (effect.combat) {
            //- now คือค่าเวลาตอนที่ขอเล่นเสียง ใช้ System.nanoTime() เพื่อเอามาลบหาเวลาที่ผ่านไป
            //- last คือค่าที่บันทึกไว้ครั้งล่าสุดสำหรับ เอฟเฟกต์ชนิดนี้ ใช้ Long เพราะ Map อาจคืน null ถ้ายังไม่มีข้อมูล ซึ่ง long เก็บ null ไม่ได้
            long now = System.nanoTime();
            Long last = lastCombatPlayback.get(effect);
            if (last != null && now - last < COMBAT_COOLDOWN_NANOS) {//เคยเล่นเสียงนี้แล้ว และเวลาที่ผ่านไปยังไม่ถึง 65 มิลลิวินาที
                return;
            }
            lastCombatPlayback.put(effect, now);
        }
        clip.play(effectsVolume * (effect.combat ? COMBAT_GAIN : 1));
    }

    /**
     * Stops all loaded effect clips and resets their combat playback timestamps.
     */
    public void stopEffects() {
        for (AudioClip clip : effects.values()) {
            clip.stop();
        }
        lastCombatPlayback.clear();
    }

    /**
     * Disposes the music player, stops all effect playback and clears the loaded clips.
     */
    @Override
    public void close() {
        stopMusic();
        stopEffects();
        effects.clear();
    }
}
