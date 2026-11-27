package sk.sivak.eldritchhorror.core.view.components.combat;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager;
import sk.sivak.eldritchhorror.core.view.utils.FastForwardAction;

import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioSystem;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class FireballHitSoundTest {
    private Application previousApp;
    private boolean previousFastForward;
    private Object previousAssets;
    private Field assetsField;
    private CustomAssetManager assets;
    private final List<String> played = new ArrayList<>();
    private final Set<String> queuedSounds = new HashSet<>();

    @Before public void setup() throws Exception {
        previousApp = Gdx.app;
        Gdx.app = null;
        previousFastForward = FastForwardAction.isOn();
        FastForwardAction.turnOff();
        assets = new CustomAssetManager() {
            @Override public synchronized boolean isLoaded(String name, Class type) { return true; }
            @Override public synchronized <T> T get(String name, Class<T> type) {
                return type.cast(Proxy.newProxyInstance(Sound.class.getClassLoader(), new Class[]{Sound.class},
                        (proxy, method, args) -> {
                            if (method.getName().equals("hashCode")) return System.identityHashCode(proxy);
                            if (method.getName().equals("equals")) return proxy == args[0];
                            if (method.getName().equals("play")) {
                                played.add(name);
                                return 1L;
                            }
                            throw new AssertionError(method.getName());
                        }));
            }
            @Override public synchronized <T> void load(String name, Class<T> type) {
                if (type == Sound.class) queuedSounds.add(name);
            }
        };
        assetsField = CustomAssetManager.class.getDeclaredField("instance");
        assetsField.setAccessible(true);
        previousAssets = assetsField.get(null);
        assetsField.set(null, assets);
    }

    @After public void cleanup() throws Exception {
        assetsField.set(null, previousAssets);
        assets.dispose();
        Gdx.app = previousApp;
        if (previousFastForward) FastForwardAction.turnOn(); else FastForwardAction.turnOff();
    }

    @Test public void investigatorHitSoundIsPreloadedAndPlaysWhenNotFastForwarding() throws Exception {
        Method queue = CustomAssetManager.class.getDeclaredMethod("queueTextures1");
        queue.setAccessible(true);
        queue.invoke(assets);
        assertTrue(queuedSounds.contains(CustomAssetManager.FIREBALL_HIT_INVESTIGATOR_SOUND));

        CombatSounds.playFireballInvestigatorHit();
        assertEquals(Collections.singletonList(CustomAssetManager.FIREBALL_HIT_INVESTIGATOR_SOUND), played);

        played.clear();
        FastForwardAction.turnOn();
        CombatSounds.playFireballInvestigatorHit();
        assertTrue(played.isEmpty());
    }

    @Test public void packagedInvestigatorHitWavIsMonoPcmWithinSoundPoolBudget() throws Exception {
        Path root = Paths.get("").toAbsolutePath();
        while (root != null && !Files.isDirectory(root.resolve("assets/sounds"))) root = root.getParent();
        assertNotNull("Cannot find game assets", root);
        Path wavPath = root.resolve("assets").resolve(CustomAssetManager.FIREBALL_HIT_INVESTIGATOR_SOUND);
        assertTrue("Missing sound: " + wavPath, Files.isRegularFile(wavPath));
        AudioFileFormat wav = AudioSystem.getAudioFileFormat(wavPath.toFile());
        assertEquals(1, wav.getFormat().getChannels());
        assertEquals(16, wav.getFormat().getSampleSizeInBits());
        assertEquals(44100f, wav.getFormat().getSampleRate(), 0f);
        assertTrue(wav.getFrameLength() > 0);
        assertTrue(wav.getFrameLength() * wav.getFormat().getFrameSize() < 1_000_000);
    }
}
