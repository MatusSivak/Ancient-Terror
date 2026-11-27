package sk.sivak.eldritchhorror.core.view.components.tutorial;

import com.badlogic.gdx.audio.Music;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class TutorialNarrationPlayerTest {

    private String language;
    private Set<String> existingAssets;
    private Map<String, FakeMusic> createdClips;
    private float duckMultiplier;
    private float lastFadeDuration;
    private boolean savedMuted;

    @Before
    public void setUp() {
        language = "en";
        existingAssets = new HashSet<>();
        createdClips = new HashMap<>();
        duckMultiplier = 1f;
        lastFadeDuration = -1f;
        savedMuted = false;
        TutorialNarrationPlayer.setBackendForTesting(new TutorialNarrationPlayer.Backend() {
            @Override
            public String getLanguage() {
                return language;
            }

            @Override
            public boolean assetExists(String path) {
                return existingAssets.contains(path);
            }

            @Override
            public Music createMusic(String path) {
                FakeMusic fake = new FakeMusic(path);
                createdClips.put(path, fake);
                return fake.proxy;
            }

            @Override
            public void setMusicDuckMultiplier(float multiplier) {
                duckMultiplier = multiplier;
                lastFadeDuration = 0f;
            }

            @Override
            public void setMusicDuckMultiplier(float multiplier, float fadeDurationSeconds) {
                duckMultiplier = multiplier;
                lastFadeDuration = fadeDurationSeconds;
            }

            @Override
            public boolean readMutedPreference() {
                return savedMuted;
            }

            @Override
            public void writeMutedPreference(boolean muted) {
                savedMuted = muted;
            }
        });
    }

    @After
    public void tearDown() {
        TutorialNarrationPlayer.setBackendForTesting(null);
    }

    @Test
    public void prefersOggOverMp3AndWavAndDucksMusicUntilCompletion() {
        String ogg = "sounds/tutorial/en/tutorial.intro.welcome.ogg";
        String wav = "sounds/tutorial/en/tutorial.intro.welcome.wav";
        existingAssets.add(wav);
        existingAssets.add(ogg);

        TutorialNarrationPlayer.play("tutorial.intro.welcome");

        FakeMusic clip = createdClips.get(ogg);
        assertNotNull(clip);
        assertTrue(clip.playing);
        assertFalse(clip.looping);
        assertEquals(TutorialNarrationPlayer.VOICE_VOLUME, clip.volume, 0.001f);
        assertEquals(TutorialNarrationPlayer.MUSIC_DUCK_MULTIPLIER, duckMultiplier, 0.001f);

        clip.finish();
        assertTrue(clip.stopped);
        assertTrue(clip.disposed);
        assertEquals(1f, duckMultiplier, 0.001f);
    }

    @Test
    public void startingNewLineStopsAndDisposesPreviousLine() {
        String firstPath = "sounds/tutorial/en/tutorial.intro.welcome.wav";
        String secondPath = "sounds/tutorial/en/tutorial.intro.preventAncientOne.wav";
        existingAssets.add(firstPath);
        existingAssets.add(secondPath);

        TutorialNarrationPlayer.play("tutorial.intro.welcome");
        FakeMusic first = createdClips.get(firstPath);
        TutorialNarrationPlayer.play("tutorial.intro.preventAncientOne");
        FakeMusic second = createdClips.get(secondPath);

        assertTrue(first.stopped);
        assertTrue(first.disposed);
        assertTrue(second.playing);
        assertEquals(TutorialNarrationPlayer.MUSIC_DUCK_MULTIPLIER, duckMultiplier, 0.001f);

        TutorialNarrationPlayer.stop();
        assertTrue(second.stopped);
        assertTrue(second.disposed);
        assertEquals(1f, duckMultiplier, 0.001f);
    }

    @Test
    public void ignoresNonTutorialKeysAndOtherLanguagesWithoutClips() {
        existingAssets.add("sounds/tutorial/en/tutorial.intro.welcome.wav");

        TutorialNarrationPlayer.play("azathoth.ending");
        assertTrue(createdClips.isEmpty());
        assertEquals(1f, duckMultiplier, 0.001f);

        language = "sk";
        TutorialNarrationPlayer.play("tutorial.intro.welcome");
        assertTrue(createdClips.isEmpty());
        assertEquals(1f, duckMultiplier, 0.001f);
    }

    @Test
    public void readsClipDurationsAndMatchesTypingSpeedToNarrator() {
        TutorialNarrationPlayer.setBackendForTesting(new TutorialNarrationPlayer.Backend() {
            @Override public String getLanguage() { return "en"; }
            @Override public boolean assetExists(String path) { return false; }
            @Override public Music createMusic(String path) { return null; }
            @Override public void setMusicDuckMultiplier(float multiplier) { }
            @Override public String readAssetText(String path) {
                return "sounds/tutorial/en/durations.properties".equals(path)
                        ? "tutorial.intro.welcome=5.10\ntutorial.ancientOne.azathothIntro=6.80\n"
                        : null;
            }
        });

        assertEquals(5.10f, TutorialNarrationPlayer.getClipDurationSeconds("tutorial.intro.welcome"), 0.001f);
        assertEquals(-1f, TutorialNarrationPlayer.getClipDurationSeconds("tutorial.missing"), 0.001f);

        String welcome = "Welcome to Ancient Terror! Follow the gold arrows and highlights to learn the basics.";
        float welcomeSpeed = Chalkboard.computeSpeedModifier(welcome, 5.10f, true);
        assertTrue("Expected slower reveal (~0.55-0.70), got " + welcomeSpeed,
                welcomeSpeed > 0.50f && welcomeSpeed < 0.72f);

        float silentSpeed = Chalkboard.computeSpeedModifier(welcome, -1f, false);
        assertEquals(0.85f, silentSpeed, 0.001f);
    }

    @Test
    public void mutePersistsStopsPlaybackAndUnmuteReplayRestartsLine() {
        String ogg = "sounds/tutorial/en/tutorial.intro.welcome.ogg";
        existingAssets.add(ogg);

        TutorialNarrationPlayer.play("tutorial.intro.welcome");
        FakeMusic first = createdClips.get(ogg);
        assertTrue(first.playing);

        assertTrue(TutorialNarrationPlayer.toggleMuted());
        assertTrue(savedMuted);
        assertTrue(first.stopped);
        assertTrue(first.disposed);
        assertEquals(1f, duckMultiplier, 0.001f);
        assertEquals(TutorialNarrationPlayer.UNDUCK_SECONDS, lastFadeDuration, 0.001f);

        // Playing while muted does not create audio, but still remembers the key for replay
        createdClips.clear();
        TutorialNarrationPlayer.play("tutorial.intro.welcome");
        assertTrue(createdClips.isEmpty());

        assertFalse(TutorialNarrationPlayer.toggleMuted());
        assertFalse(savedMuted);
        TutorialNarrationPlayer.replay();
        FakeMusic replayed = createdClips.get(ogg);
        assertNotNull(replayed);
        assertTrue(replayed.playing);
        assertEquals(TutorialNarrationPlayer.MUSIC_DUCK_MULTIPLIER, duckMultiplier, 0.001f);
    }

    @Test
    public void pauseAndResumeRespectLifecycleState() {
        String ogg = "sounds/tutorial/en/tutorial.intro.welcome.ogg";
        existingAssets.add(ogg);

        TutorialNarrationPlayer.play("tutorial.intro.welcome");
        FakeMusic clip = createdClips.get(ogg);
        assertTrue(clip.playing);

        TutorialNarrationPlayer.pause();
        assertTrue(clip.paused);
        assertFalse(clip.playing);
        assertEquals(1f, duckMultiplier, 0.001f);

        TutorialNarrationPlayer.resume();
        assertTrue(clip.playing);
        assertEquals(TutorialNarrationPlayer.MUSIC_DUCK_MULTIPLIER, duckMultiplier, 0.001f);
    }

    private static final class FakeMusic {
        final String path;
        final Music proxy;
        boolean playing;
        boolean paused;
        boolean stopped;
        boolean disposed;
        boolean looping = true;
        float volume;
        Music.OnCompletionListener completionListener;

        FakeMusic(String path) {
            this.path = path;
            this.proxy = (Music) Proxy.newProxyInstance(Music.class.getClassLoader(), new Class[]{Music.class},
                    (p, method, args) -> {
                        switch (method.getName()) {
                            case "play":
                                playing = true;
                                paused = false;
                                return null;
                            case "pause":
                                paused = true;
                                playing = false;
                                return null;
                            case "isPlaying":
                                return playing;
                            case "stop":
                                stopped = true;
                                playing = false;
                                return null;
                            case "dispose":
                                disposed = true;
                                return null;
                            case "setLooping":
                                looping = (Boolean) args[0];
                                return null;
                            case "setVolume":
                                volume = (Float) args[0];
                                return null;
                            case "setOnCompletionListener":
                                completionListener = (Music.OnCompletionListener) args[0];
                                return null;
                            case "hashCode":
                                return System.identityHashCode(p);
                            case "equals":
                                return p == args[0];
                            default:
                                return null;
                        }
                    });
        }

        void finish() {
            if (completionListener != null) {
                completionListener.onCompletion(proxy);
            }
        }
    }
}
