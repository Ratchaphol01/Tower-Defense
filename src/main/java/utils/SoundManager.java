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

public final class SoundManager implements AutoCloseable {
    public enum Effect {
        CLICK("button_click.wav", false),
        HERO_DEPLOY("hero_deploy.wav", false),
        HERO_UPGRADE("hero_upgrade.wav", false),
        WAVE_START("wave_start.wav", false),
        VICTORY("victory.wav", false),
        DEFEAT("defeat.wav", false),
        ARROW_RELEASE("archer_attack.wav", true),
        ARROW_IMPACT("arrow_hit.wav", true),
        GUNSHOT("gunner_attack.wav", true),
        EXPLOSION("explosion.wav", true),
        MAGIC_RELEASE("mage_attack.wav", true),
        MAGIC_IMPACT("magic_hit.wav", true),
        ENEMY_DEATH("enemy_death.wav", true),
        BASE_HIT("base_damage.wav", true);

        private final String filename;
        private final boolean combat;

        Effect(String filename, boolean combat) {
            this.filename = filename;
            this.combat = combat;
        }
    }

    private static final double COMBAT_GAIN = 0.6;
    private static final long COMBAT_COOLDOWN_NANOS = 65_000_000L;
    private final Map<Effect, AudioClip> effects = new EnumMap<>(Effect.class);
    private final Map<Effect, Long> lastCombatPlayback = new EnumMap<>(Effect.class);
    private final URL menuMusic = musicSource("menu_bgm.mp3");
    private final URL gameMusic = musicSource("game_bgm.mp3");
    private double musicVolume = 0.35;
    private double effectsVolume = 0.55;
    private MediaPlayer music;
    private URL currentTrack;

    public SoundManager() {
        for (Effect effect : Effect.values()) {
            URL source = AssetLoader.resource("sounds/sfx/" + effect.filename);
            if (source != null) {
                try {
                    effects.put(effect, new AudioClip(source.toExternalForm()));
                } catch (MediaException ignored) {
                    // Unavailable clips stay silent for this session.
                }
            }
        }
    }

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

    public double getMusicVolume() {
        return musicVolume;
    }

    public void setMusicVolume(double volume) {
        musicVolume = volume;
        if (music != null) {
            music.setVolume(volume);
        }
    }

    public double getEffectsVolume() {
        return effectsVolume;
    }

    public void setEffectsVolume(double volume) {
        effectsVolume = volume;
        if (volume == 0) {
            stopEffects();
        }
    }

    public void playMenuMusic() {
        playMusic(menuMusic);
    }

    public void playGameMusic() {
        playMusic(gameMusic);
    }

    private void playMusic(URL track) {
        if (music != null && currentTrack.equals(track)) {
            return;
        }
        stopMusic();
        if (track == null) {
            return;
        }

        try {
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

    public void playEffect(Effect effect) {
        AudioClip clip = effects.get(effect);
        if (effectsVolume <= 0 || clip == null) {
            return;
        }

        if (effect.combat) {
            long now = System.nanoTime();
            Long last = lastCombatPlayback.get(effect);
            if (last != null && now - last < COMBAT_COOLDOWN_NANOS) {
                return;
            }
            lastCombatPlayback.put(effect, now);
        }
        clip.play(effectsVolume * (effect.combat ? COMBAT_GAIN : 1));
    }

    public void stopEffects() {
        for (AudioClip clip : effects.values()) {
            clip.stop();
        }
        lastCombatPlayback.clear();
    }

    @Override
    public void close() {
        stopMusic();
        stopEffects();
        effects.clear();
    }
}
