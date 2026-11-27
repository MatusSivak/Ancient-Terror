package sk.sivak.eldritchhorror.core.view.components.tutorial;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.files.FileHandle;
import sk.sivak.eldritchhorror.core.view.music.NewMusicBox;
import sk.sivak.eldritchhorror.core.view.utils.UiText;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Streams tutorial voice-over clips one line at a time, cancelling cleanly on advance/hide,
 * gently ducking background music while speaking, and supporting pause/resume, mute, and replay.
 */
public final class TutorialNarrationPlayer {

    static final String ROOT_PATH = "sounds/tutorial/";
    static final String DURATIONS_FILE = "durations.properties";
    static final String[] EXTENSIONS = {".ogg", ".mp3", ".wav"};
    static final String PREFS_FILE = "AncientTerror.xml";
    static final String PREF_MUTED = "tutorial_narration_muted";
    static final float VOICE_VOLUME = 1.0f;
    static final float MUSIC_DUCK_MULTIPLIER = 0.22f;
    static final float DUCK_DOWN_SECONDS = 0.15f;
    static final float UNDUCK_SECONDS = 0.45f;

    interface Backend {
        String getLanguage();
        boolean assetExists(String path);
        Music createMusic(String path);
        void setMusicDuckMultiplier(float multiplier);
        default void setMusicDuckMultiplier(float multiplier, float fadeDurationSeconds) {
            setMusicDuckMultiplier(multiplier);
        }
        default String readAssetText(String path) { return null; }
        default boolean readMutedPreference() { return false; }
        default void writeMutedPreference(boolean muted) { }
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

        @Override
        public void setMusicDuckMultiplier(float multiplier, float fadeDurationSeconds) {
            if (Gdx.app != null) {
                NewMusicBox.getInstance().fadeDuckMultiplier(multiplier, fadeDurationSeconds);
            }
        }

        @Override
        public String readAssetText(String path) {
            if (Gdx.files == null) return null;
            FileHandle file = Gdx.files.internal(path);
            return file.exists() ? file.readString("UTF-8") : null;
        }

        @Override
        public boolean readMutedPreference() {
            if (Gdx.app == null) return false;
            return Gdx.app.getPreferences(PREFS_FILE).getBoolean(PREF_MUTED, false);
        }

        @Override
        public void writeMutedPreference(boolean muted) {
            if (Gdx.app == null) return;
            Preferences preferences = Gdx.app.getPreferences(PREFS_FILE);
            preferences.putBoolean(PREF_MUTED, muted);
            preferences.flush();
        }
    };

    private static Backend backend = DEFAULT_BACKEND;
    private static Music currentClip;
    private static String lastTextKey;
    private static boolean muted;
    private static boolean mutedLoaded;
    private static boolean pausedByLifecycle;
    private static final Map<String, Map<String, Float>> durationCache = new HashMap<>();

    private TutorialNarrationPlayer() {
    }

    static void setBackendForTesting(Backend testBackend) {
        stopAndClear();
        durationCache.clear();
        muted = false;
        mutedLoaded = false;
        backend = testBackend == null ? DEFAULT_BACKEND : testBackend;
    }

    /** Returns true if a narration clip is bundled for {@code textKey} in the active language. */
    public static boolean hasClipForKey(String textKey) {
        return resolveAssetPath(textKey) != null;
    }

    public static boolean isMuted() {
        if (!mutedLoaded) {
            muted = backend.readMutedPreference();
            mutedLoaded = true;
        }
        return muted;
    }

    public static void setMuted(boolean value) {
        muted = value;
        mutedLoaded = true;
        backend.writeMutedPreference(value);
        if (value) {
            stop();
        }
    }

    /** Toggles narration mute state and returns the new muted state. */
    public static boolean toggleMuted() {
        boolean next = !isMuted();
        setMuted(next);
        return next;
    }

    /** Returns the spoken clip duration in seconds for {@code textKey} in the active language, or {@code -1f} if absent. */
    public static float getClipDurationSeconds(String textKey) {
        if (textKey == null || !textKey.startsWith("tutorial.")) {
            return -1f;
        }
        String language = normalizeLanguage(backend.getLanguage());
        Map<String, Float> map = durationCache.get(language);
        if (map == null) {
            map = loadDurations(language);
            durationCache.put(language, map);
        }
        Float duration = map.get(textKey);
        return duration != null && duration > 0f ? duration : -1f;
    }

    private static Map<String, Float> loadDurations(String language) {
        Map<String, Float> map = new HashMap<>();
        String content = backend.readAssetText(ROOT_PATH + language + "/" + DURATIONS_FILE);
        if (content == null || content.isEmpty()) {
            return map;
        }
        for (String rawLine : content.split("\\r?\\n")) {
            String line = rawLine.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            int eq = line.indexOf('=');
            if (eq <= 0 || eq >= line.length() - 1) continue;
            String key = line.substring(0, eq).trim();
            try {
                float seconds = Float.parseFloat(line.substring(eq + 1).trim());
                if (seconds > 0f) {
                    map.put(key, seconds);
                }
            } catch (NumberFormatException ignored) {
                // Skip malformed entry.
            }
        }
        return map;
    }

    /** Plays the localized narration clip for a {@code tutorial.*} key if one is bundled and not muted. */
    public static void play(String textKey) {
        String path = resolveAssetPath(textKey);
        lastTextKey = path != null ? textKey : null;
        if (path == null || isMuted()) {
            stop();
            return;
        }
        stopActiveClipOnly();
        try {
            Music clip = backend.createMusic(path);
            if (clip == null) {
                backend.setMusicDuckMultiplier(1f, UNDUCK_SECONDS);
                return;
            }
            currentClip = clip;
            pausedByLifecycle = false;
            clip.setLooping(false);
            clip.setVolume(VOICE_VOLUME);
            clip.setOnCompletionListener(completed -> {
                if (currentClip == completed) {
                    stop();
                }
            });
            backend.setMusicDuckMultiplier(MUSIC_DUCK_MULTIPLIER, DUCK_DOWN_SECONDS);
            clip.play();
        } catch (RuntimeException e) {
            stop();
            if (Gdx.app != null) {
                Gdx.app.error("TutorialNarrationPlayer", "Failed to play " + path, e);
            }
        }
    }

    /** Replays the current briefing line's narration clip if available and unmuted. */
    public static void replay() {
        if (lastTextKey != null && !isMuted()) {
            play(lastTextKey);
        }
    }

    /** Pauses active narration when the application goes to the background. */
    public static void pause() {
        Music clip = currentClip;
        if (clip != null && isPlaying()) {
            try {
                clip.pause();
                pausedByLifecycle = true;
                backend.setMusicDuckMultiplier(1f, 0f);
            } catch (RuntimeException ignored) {
                pausedByLifecycle = false;
            }
        }
    }

    /** Resumes narration previously paused by {@link #pause()}. */
    public static void resume() {
        Music clip = currentClip;
        if (pausedByLifecycle && clip != null) {
            pausedByLifecycle = false;
            if (isMuted()) {
                stop();
                return;
            }
            try {
                backend.setMusicDuckMultiplier(MUSIC_DUCK_MULTIPLIER, DUCK_DOWN_SECONDS);
                clip.play();
            } catch (RuntimeException ignored) {
                stop();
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

    /** Stops and disposes the active narration clip, smoothly restoring background music volume. */
    public static void stop() {
        pausedByLifecycle = false;
        if (stopActiveClipOnly()) {
            backend.setMusicDuckMultiplier(1f, UNDUCK_SECONDS);
        }
    }

    /** Stops playback and clears the remembered briefing key (used when hiding or leaving the tutorial). */
    public static void stopAndClear() {
        lastTextKey = null;
        stop();
    }

    private static boolean stopActiveClipOnly() {
        Music clip = currentClip;
        currentClip = null;
        if (clip == null) {
            return false;
        }
        try {
            clip.setOnCompletionListener(null);
            clip.stop();
            clip.dispose();
        } catch (RuntimeException ignored) {
            // Ignore disposal issues during shutdown or screen transitions.
        }
        return true;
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
