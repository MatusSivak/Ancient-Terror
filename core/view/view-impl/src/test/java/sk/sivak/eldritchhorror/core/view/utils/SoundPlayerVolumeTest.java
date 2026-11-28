package sk.sivak.eldritchhorror.core.view.utils;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.audio.Sound;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SoundPlayerVolumeTest {

    private Application previousApp;
    private final Map<String, Object> saved = new HashMap<>();

    @Before
    public void setup() {
        previousApp = Gdx.app;
        SoundPlayer.resetSfxVolumeCache();
        Preferences preferences = (Preferences) Proxy.newProxyInstance(
                Preferences.class.getClassLoader(),
                new Class[]{Preferences.class},
                (proxy, method, args) -> {
                    String name = method.getName();
                    if (name.startsWith("get")) {
                        return saved.containsKey(args[0]) ? saved.get(args[0]) : args[1];
                    }
                    if (name.startsWith("put")) {
                        saved.put((String) args[0], args[1]);
                        return proxy;
                    }
                    return null;
                });
        Gdx.app = (Application) Proxy.newProxyInstance(
                Application.class.getClassLoader(),
                new Class[]{Application.class},
                (proxy, method, args) -> {
                    if ("getPreferences".equals(method.getName())) return preferences;
                    if ("getType".equals(method.getName())) return Application.ApplicationType.Desktop;
                    return null;
                });
    }

    @After
    public void cleanup() {
        SoundPlayer.resetSfxVolumeCache();
        Gdx.app = previousApp;
    }

    @Test
    public void sfxVolumeScalesPlaybackPersistsAndMutesAtZero() {
        List<Float> playedVolumes = new ArrayList<>();
        Sound sound = (Sound) Proxy.newProxyInstance(
                Sound.class.getClassLoader(),
                new Class[]{Sound.class},
                (proxy, method, args) -> {
                    if ("play".equals(method.getName())) {
                        playedVolumes.add((Float) args[0]);
                        return 1L;
                    }
                    return null;
                });

        assertEquals(1f, SoundPlayer.getSfxVolume(), 0.001f);
        assertTrue(SoundPlayer.isSfxEnabled());

        SoundPlayer.setSfxVolume(0.4f);
        assertEquals(0.4f, SoundPlayer.getSfxVolume(), 0.001f);
        assertEquals(0.4f, (Float) saved.get("sfx_volume"), 0.001f);

        SoundPlayer.play(sound, 0.5f, 1f, 0f, false);
        assertEquals(1, playedVolumes.size());
        assertEquals(0.2f, playedVolumes.get(0), 0.001f);

        SoundPlayer.setSfxVolume(0f);
        assertFalse(SoundPlayer.isSfxEnabled());
        SoundPlayer.play(sound, 0.8f, 1f, 0f, false);
        assertEquals(1, playedVolumes.size());

        // Reload from persisted preferences
        SoundPlayer.resetSfxVolumeCache();
        assertEquals(0f, SoundPlayer.getSfxVolume(), 0.001f);
    }
}
