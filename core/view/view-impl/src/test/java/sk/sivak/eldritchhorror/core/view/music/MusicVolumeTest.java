package sk.sivak.eldritchhorror.core.view.music;

import com.badlogic.gdx.*;
import com.badlogic.gdx.audio.Music;
import java.lang.reflect.*;
import java.util.*;
import org.junit.*;
import static org.junit.Assert.*;

public class MusicVolumeTest {
    private Application previousApp;
    private Object previousInstance;
    private Field instance;
    private final Map<String, Object> saved = new HashMap<>();

    @Before public void setup() throws Exception {
        previousApp = Gdx.app;
        instance = NewMusicBox.class.getDeclaredField("instance");
        instance.setAccessible(true);
        previousInstance = instance.get(null);
        instance.set(null, null);
        Preferences preferences = (Preferences) Proxy.newProxyInstance(Preferences.class.getClassLoader(),
                new Class[]{Preferences.class}, (p, method, args) -> {
                    String name = method.getName();
                    if (name.startsWith("get")) return saved.containsKey(args[0]) ? saved.get(args[0]) : args[1];
                    if (name.startsWith("put")) { saved.put((String) args[0], args[1]); return p; }
                    return null;
                });
        Gdx.app = (Application) Proxy.newProxyInstance(Application.class.getClassLoader(),
                new Class[]{Application.class}, (p, method, args) -> preferences);
    }

    @After public void cleanup() throws Exception {
        Gdx.app = previousApp;
        instance.set(null, previousInstance);
    }

    @Test public void oldMutePreferenceMigratesAndVolumeSurvivesRestart() {
        saved.put("music_disabled", true);
        NewMusicBox box = new NewMusicBox();
        assertEquals(0f, box.getVolume(), 0f);
        box.setVolume(0.37f); // Works before any track has started.
        assertEquals(0.37f, new NewMusicBox().getVolume(), 0f);
        assertEquals(false, saved.get("music_disabled"));
    }

    @Test public void volumeChangesRescaleBothFadingTracksAndUnmuteAtCurrentFadePosition() {
        NewMusicBox box = NewMusicBox.getInstance();
        float[] incoming = {0f}, outgoing = {0f};
        MusicFadeInAction fadeIn = new MusicFadeInAction(music(incoming), 1f);
        MusicFadeOutAction fadeOut = new MusicFadeOutAction(music(outgoing), 1f);
        fadeIn.act(0.25f);
        fadeOut.act(0.25f);
        box.setVolume(0.4f);
        assertEquals(0.1f, incoming[0], 0.001f);
        assertEquals(0.3f, outgoing[0], 0.001f);
        box.setVolume(0f);
        fadeIn.act(0.25f);
        fadeOut.act(0.25f);
        assertEquals(0f, incoming[0], 0f);
        assertEquals(0f, outgoing[0], 0f);
        box.setVolume(0.6f);
        assertEquals(0.3f, incoming[0], 0.001f);
        assertEquals(0.3f, outgoing[0], 0.001f);
        fadeIn.act(0.5f);
        fadeOut.act(0.5f);
        assertEquals(0.6f, incoming[0], 0.001f);
        assertEquals(0f, outgoing[0], 0f);
    }

    @Test public void duckMultiplierScalesActiveTracksWithoutChangingSavedVolume() {
        NewMusicBox box = NewMusicBox.getInstance();
        float[] track = {0f};
        box.setVolume(0.8f);
        box.setTrackVolume(music(track), 0.5f);
        assertEquals(0.4f, track[0], 0.001f);

        box.setDuckMultiplier(0.25f);
        assertEquals(0.8f, box.getVolume(), 0.001f);
        assertEquals(0.1f, track[0], 0.001f);

        box.setDuckMultiplier(1f);
        assertEquals(0.4f, track[0], 0.001f);
    }

    @Test public void duckFadeActionSmoothlyRampsBackWithoutChangingSavedVolume() {
        NewMusicBox box = NewMusicBox.getInstance();
        float[] track = {0f};
        box.setVolume(1f);
        box.setTrackVolume(music(track), 1f);
        box.setDuckMultiplier(0.2f);
        assertEquals(0.2f, track[0], 0.001f);

        com.badlogic.gdx.scenes.scene2d.Action fade = box.createDuckFadeAction(1f, 0.4f);
        assertFalse(fade.act(0.2f));
        assertEquals(0.6f, box.getDuckMultiplier(), 0.001f);
        assertEquals(0.6f, track[0], 0.001f);
        assertEquals(1f, box.getVolume(), 0.001f);

        assertTrue(fade.act(0.2f));
        assertEquals(1f, box.getDuckMultiplier(), 0.001f);
        assertEquals(1f, track[0], 0.001f);
    }

    @Test public void fadeOutPausesTrackAndFadeInResumesTrack() {
        NewMusicBox box = NewMusicBox.getInstance();
        boolean[] playingIn = {false}, playingOut = {true};
        float[] volIn = {0f}, volOut = {1f};
        Music inTrack = musicWithState(volIn, playingIn);
        Music outTrack = musicWithState(volOut, playingOut);

        MusicFadeInAction fadeIn = new MusicFadeInAction(inTrack, 1f);
        MusicFadeOutAction fadeOut = new MusicFadeOutAction(outTrack, 1f);
        fadeIn.act(0.5f);
        assertTrue(playingIn[0]);
        assertTrue(volIn[0] > 0f);

        fadeOut.act(1f);
        assertFalse(playingOut[0]);
        assertEquals(0f, volOut[0], 0f);
    }

    private Music music(float[] volume) {
        return musicWithState(volume, new boolean[]{false});
    }

    private Music musicWithState(float[] volume, boolean[] playing) {
        return (Music) Proxy.newProxyInstance(Music.class.getClassLoader(), new Class[]{Music.class},
                (p, method, args) -> {
                    if (method.getName().equals("hashCode")) return System.identityHashCode(p);
                    if (method.getName().equals("equals")) return p == args[0];
                    if (method.getName().equals("setVolume")) volume[0] = (Float) args[0];
                    if (method.getName().equals("play")) playing[0] = true;
                    if (method.getName().equals("pause") || method.getName().equals("stop")) playing[0] = false;
                    if (method.getName().equals("isPlaying")) return playing[0];
                    return null;
                });
    }
}
