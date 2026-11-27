package sk.sivak.eldritchhorror.core.view.components.tutorial;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.files.FileHandle;
import sk.sivak.eldritchhorror.core.view.music.NewMusicBox;
import sk.sivak.eldritchhorror.core.view.utils.UiText;

import java.util.Locale;

/**
 * Streams tutorial voice-over clips one line at a time, cancelling cleanly on advance/hide
 * and gently ducking background music while the narrator is speaking.
 */
public final class TutorialNarrationPlayer {

    static final String ROOT_PATH = "sounds/tutorial/";
    static final String[] EXTENSIONS = {".ogg", ".mp3", ".wav"};
    static final float VOICE_VOLUME = 1.0f;
    static final float MUSIC_DUCK_MULTIPLIER = 0.22f;

    interface Backend {
        String getLanguage();
        boolean assetExists(String path);
        Music createMusic(String path);
        void setMusicDuckMultiplier(float multiplier);
    }

    private static final Backend DEFAULT_BACKEND = new Backend() {
        @Override
        public String getLanguage() {
            return UiText.getLanguage();
        }

        @Override
        public boolean assetExists(String path) {
            return Gdx.files != null && Gdx.files.internal(path).exists();
        }

        @Override
        public Music createMusic(String path) {
            if (Gdx.audio == null || Gdx.files == null) {
                return null;
            }
            FileHandle file = Gdx.files.internal(path);
            return file.exists() ? Gdx.audio.newMusic(file) : null;
        }

        @Override
        public void setMusicDuckMultiplier(float multiplier) {
            if (Gdx.app != null) {
                NewMusicBox.getInstance().setDuckMultiplier(multiplier);
            }
        }
    };

    private static Backend backend = DEFAULT_BACKEND;
    private static Music currentClip;

    private TutorialNarrationPlayer() {
    }

    static void setBackendForTesting(Backend testBackend) {
        stop();
        backend = testBackend == null ? DEFAULT_BACKEND : testBackend;
    }

    /** Plays the localized narration clip for a {@code tutorial.*} key if one is bundled. */
    public static void play(String textKey) {
        stop();
        String path = resolveAssetPath(textKey);
        if (path == null) {
            return;
        }
        try {
            Music clip = backend.createMusic(path);
            if (clip == null) {
                return;
            }
            currentClip = clip;
            clip.setLooping(false);
            clip.setVolume(VOICE_VOLUME);
            clip.setOnCompletionListener(completed -> {
                if (currentClip == completed) {
                    stop();
                }
            });
            backend.setMusicDuckMultiplier(MUSIC_DUCK_MULTIPLIER);
            clip.play();
        } catch (RuntimeException e) {
            stop();
            if (Gdx.app != null) {
                Gdx.app.error("TutorialNarrationPlayer", "Failed to play " + path, e);
            }
        }
    }

    /** Returns true while a narration voice clip is actively playing. */
    public static boolean isPlaying() {
        Music clip = currentClip;
        if (clip == null) {
            return false;
        }
        try {
            return clip.isPlaying();
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    /** Stops and disposes the active narration clip, restoring background music volume. */
    public static void stop() {
        Music clip = currentClip;
        currentClip = null;
        if (clip != null) {
            try {
                clip.setOnCompletionListener(null);
                clip.stop();
                clip.dispose();
            } catch (RuntimeException ignored) {
                // Ignore disposal issues during shutdown or screen transitions.
            }
            backend.setMusicDuckMultiplier(1f);
        }
    }

    static String resolveAssetPath(String textKey) {
        if (textKey == null || !textKey.startsWith("tutorial.")) {
            return null;
        }
        String language = normalizeLanguage(backend.getLanguage());
        for (String ext : EXTENSIONS) {
            String candidate = ROOT_PATH + language + "/" + textKey + ext;
            if (backend.assetExists(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    private static String normalizeLanguage(String language) {
        if (language == null || language.trim().isEmpty()) {
            return "en";
        }
        String lower = language.trim().toLowerCase(Locale.ROOT);
        int sep = lower.indexOf('-');
        return sep > 0 ? lower.substring(0, sep) : lower;
    }
}
