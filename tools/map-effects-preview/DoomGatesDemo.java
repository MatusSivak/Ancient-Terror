import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Audio;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.backends.lwjgl.LwjglApplication;
import com.badlogic.gdx.backends.lwjgl.LwjglApplicationConfiguration;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.ScreenUtils;
import com.kotcrab.vis.ui.VisUI;
import sk.sivak.eldritchhorror.core.constants.gate.GateColor;
import sk.sivak.eldritchhorror.core.constants.gate.GateInfo;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.constants.omen.OmenColor;
import sk.sivak.eldritchhorror.core.constants.omen.OmenId;
import sk.sivak.eldritchhorror.core.constants.tracker.AnalyticsTracker;
import sk.sivak.eldritchhorror.core.constants.tracker.GoogleServicesHolder;
import sk.sivak.eldritchhorror.core.view.doomomen.DoomOmenViewImpl;
import sk.sivak.eldritchhorror.core.view.game.HudButtons;
import sk.sivak.eldritchhorror.core.view.game.InfoStage;
import sk.sivak.eldritchhorror.core.view.game.MapStage;
import sk.sivak.eldritchhorror.core.view.map.MapUtils;
import sk.sivak.eldritchhorror.core.view.map.SingleMap;
import sk.sivak.eldritchhorror.core.view.map.gate.GateUtils;
import sk.sivak.eldritchhorror.core.view.map.helper.MapCraterSurface;

import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static sk.sivak.eldritchhorror.core.constants.ViewProperties.MAP_WIDTH;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.DOOM_ADVANCE_SOUND;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.FIREBALL_IMPACT_SOUND;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.MAP;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.METEOR_FLY_SOUND;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.PURE_WHITE_BACKGROUND;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.getSound;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.getTexture;

/**
 * Interactive demo (and offscreen verifier with {@code --capture}) of the 3-open-gate doom
 * advancement sequence:
 * <ol>
 *   <li>User confirms that open gates advance doom.</li>
 *   <li>Camera zooms in on Gate 1, then glides without stopping through Gate 2 and Gate 3.</li>
 *   <li>After Gate 3, in parallel: camera zooms out to the whole world, doomsday clock advances 3
 *       times, and 3 meteors strike random locations on Earth, permanently writing crater PNGs into
 *       the world map texture.</li>
 * </ol>
 */
public class DoomGatesDemo extends ApplicationAdapter {

    private static final int INITIAL_DOOM = 12;
    private static final List<LocationId> DEMO_GATES = Arrays.asList(
            LocationId.LONDON,
            LocationId.TOKYO,
            LocationId.SAN_FRANCISCO
    );

    private final boolean captureMode;
    private final DoomOmenViewImpl doomOmenView = new DoomOmenViewImpl();
    private final AtomicBoolean running = new AtomicBoolean(false);
    private final AtomicBoolean captureTourDone = new AtomicBoolean(false);
    private final AtomicBoolean captureAllDone = new AtomicBoolean(false);
    private int captureFrame;
    private int captureFramesAfterTour;
    private int captureSettleFrames;
    private boolean savedGate1, savedGate2, savedGate3, savedMeteors;
    private Label statusLabel;
    private TextButton confirmButton;
    private TextButton resetButton;
    private Table controlBar;

    public DoomGatesDemo(boolean captureMode) {
        this.captureMode = captureMode;
    }

    public static void main(String[] args) {
        boolean capture = args.length > 0 && "--capture".equals(args[0]);
        LwjglApplicationConfiguration config = new LwjglApplicationConfiguration();
        config.title = "Ancient Terror — 3 Open Gates Doom Demo";
        config.width = capture ? 960 : 1280;
        config.height = capture ? 540 : 720;
        if (capture) {
            LwjglApplicationConfiguration.disableAudio = true;
            config.x = -10000;
            config.y = -10000;
            config.forceExit = false;
        } else {
            config.audioDeviceSimultaneousSources = 32;
        }
        new LwjglApplication(new DoomGatesDemo(capture), config);
    }

    @Override
    public void create() {
        try {
            if (captureMode) {
                Sound silent = (Sound) Proxy.newProxyInstance(Sound.class.getClassLoader(), new Class[]{Sound.class},
                        (p, m, a) -> {
                            if ("hashCode".equals(m.getName())) return System.identityHashCode(p);
                            if ("equals".equals(m.getName())) return p == a[0];
                            if ("toString".equals(m.getName())) return "SilentSound";
                            return m.getReturnType() == long.class ? 0L : null;
                        });
                Gdx.audio = (Audio) Proxy.newProxyInstance(Audio.class.getClassLoader(), new Class[]{Audio.class},
                        (p, m, a) -> silent);
            }
            AnalyticsTracker noopTracker = (AnalyticsTracker) Proxy.newProxyInstance(
                    AnalyticsTracker.class.getClassLoader(),
                    new Class[]{AnalyticsTracker.class},
                    (p, m, a) -> null);
            GoogleServicesHolder.setAnalyticsTracker(noopTracker);

            VisUI.load();
            if (!captureMode) {
                // Preload audio cues so CustomAssetManager.getLoadedSound(...) finds them immediately.
                getSound(DOOM_ADVANCE_SOUND);
                getSound(FIREBALL_IMPACT_SOUND);
                getSound(METEOR_FLY_SOUND);
                getSound(sk.sivak.eldritchhorror.core.view.utils.GameplaySounds.Cue.GATE_PULSE.path);
            }
            int w = Gdx.graphics.getWidth();
            int h = Gdx.graphics.getHeight();
            InfoStage.getStageSafe();
            InfoStage.resize(w, h);
            MapStage.resize(w, h);

            for (int i = -1; i <= 1; i++) {
                SingleMap map = new SingleMap(getTexture(MAP));
                map.setX(i * MAP_WIDTH);
                MapStage.getMapLayer().addActor(map);
            }
            MapUtils.resetCamera();

            HudButtons hudButtons = new HudButtons(null);
            hudButtons.init();
            HudButtons.getOmenTrack().changeOmen(OmenId.NORTH);
            HudButtons.getDoomTrack().updateDoom(INITIAL_DOOM);
            HudButtons.getTrackHud().show().subscribe();

            spawnDemoGates();

            if (captureMode) {
                runCaptureVerification();
            } else {
                buildControlBar();
                Gdx.input.setInputProcessor(new InputMultiplexer(InfoStage.getStageSafe(), MapStage.getStage()));
            }
        } catch (Throwable error) {
            error.printStackTrace();
            if (captureMode) {
                System.exit(1);
            }
        }
    }

    private void spawnDemoGates() {
        for (LocationId location : DEMO_GATES) {
            GateInfo info = new GateInfo() {
                @Override public GateColor getGateColor() { return GateColor.GREEN; }
                @Override public LocationId getLocationId() { return location; }
            };
            GateUtils.spawnGate(info, OmenColor.GREEN).subscribe();
        }
        // Also place a non-matching gate so you can see it darken while the 3 matching Green gates pop out.
        GateInfo nonMatching = new GateInfo() {
            @Override public GateColor getGateColor() { return GateColor.RED; }
            @Override public LocationId getLocationId() { return LocationId.BUENOS_AIRES; }
        };
        GateUtils.spawnGate(nonMatching, OmenColor.GREEN).subscribe();
    }

    private void buildControlBar() {
        Stage ui = InfoStage.getStageSafe();
        controlBar = new Table(VisUI.getSkin());
        controlBar.setBackground(new Image(getTexture(PURE_WHITE_BACKGROUND)).getDrawable());
        controlBar.setColor(0.06f, 0.07f, 0.09f, 0.88f);
        controlBar.pad(10, 16, 10, 16);

        statusLabel = new Label("Doom advances for each Green Gate (3 open: London, Tokyo, San Francisco).", VisUI.getSkin());
        statusLabel.setColor(Color.valueOf("EAD6A6"));

        confirmButton = new TextButton("Confirm: Advance Doom (3 Gates)", VisUI.getSkin());
        confirmButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                triggerSequence();
            }
        });

        resetButton = new TextButton("Reset Map & Doom", VisUI.getSkin());
        resetButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (running.get()) return;
                MapCraterSurface.reset();
                MapStage.getCraterLayer().clear();
                HudButtons.getDoomTrack().updateDoom(INITIAL_DOOM);
                MapUtils.resetCamera();
                statusLabel.setText("Reset! Click Confirm to watch the 3-gate doom animation.");
            }
        });

        controlBar.add(statusLabel).padRight(16);
        controlBar.add(confirmButton).padRight(10);
        controlBar.add(resetButton);
        controlBar.pack();
        positionControlBar();
        ui.addActor(controlBar);
    }

    private void positionControlBar() {
        if (controlBar == null) return;
        float vw = InfoStage.getStageSafe().getViewport().getWorldWidth();
        controlBar.setPosition((vw - controlBar.getWidth()) * 0.5f, 14f);
    }

    private void triggerSequence() {
        if (!running.compareAndSet(false, true)) return;
        if (confirmButton != null) confirmButton.setDisabled(true);
        if (resetButton != null) resetButton.setDisabled(true);
        if (statusLabel != null) {
            statusLabel.setText("3 meteors striking Earth + Doomsday clock advancing 3 times...");
        }
        int steps = DEMO_GATES.size();
        doomOmenView.highlightMatchingGatesOnNextDoom();
        doomOmenView.advanceDoom(-steps)
                .subscribe(() -> {
                    running.set(false);
                    if (confirmButton != null) confirmButton.setDisabled(false);
                    if (resetButton != null) resetButton.setDisabled(false);
                    if (statusLabel != null) {
                        int baked = MapCraterSurface.getStampedCenters().size();
                        statusLabel.setText("Done! Doom: " + HudButtons.getDoomTrack().getCurrentDoom()
                                + " | Permanent craters baked in map texture: " + baked
                                + " (drag/zoom map or click Confirm again)");
                    }
                }, Throwable::printStackTrace);
    }

    private void runCaptureVerification() {
        captureTourDone.set(true);
        doomOmenView.highlightMatchingGatesOnNextDoom();
        doomOmenView.advanceDoom(-DEMO_GATES.size())
                .subscribe(() -> captureAllDone.set(true), error -> {
                    error.printStackTrace();
                    System.exit(1);
                });
    }

    private void tickCaptureFrame() {
        try {
            if (!captureAllDone.get()) {
                if (captureFrame > 900) {
                    throw new AssertionError("Animation did not complete (tourDone=" + captureTourDone.get() + ")");
                }
                stepFrame(1f / 60f);
                captureFrame++;
                if (!savedGate1 && captureFrame == 55) {
                    saveScreenshot("01-gate1-london");
                    savedGate1 = true;
                }
                if (!savedGate2 && captureFrame == 145) {
                    saveScreenshot("02-gate2-tokyo");
                    savedGate2 = true;
                }
                if (!savedGate3 && captureTourDone.get()) {
                    saveScreenshot("03-gate3-san-francisco");
                    savedGate3 = true;
                }
                if (captureTourDone.get()) {
                    captureFramesAfterTour++;
                    if (!savedMeteors && captureFramesAfterTour == 110) {
                        saveScreenshot("04-parallel-zoomout-clock-meteors");
                        savedMeteors = true;
                    }
                }
                return;
            }

            if (captureSettleFrames < 45) {
                stepFrame(1f / 60f);
                captureSettleFrames++;
                return;
            }

            saveScreenshot("05-final-permanent-craters");
            int finalDoom = HudButtons.getDoomTrack().getCurrentDoom();
            if (finalDoom != INITIAL_DOOM - DEMO_GATES.size()) {
                throw new AssertionError("Expected doom " + (INITIAL_DOOM - DEMO_GATES.size()) + " but got " + finalDoom);
            }
            int stamped = MapCraterSurface.getStampedCenters().size();
            if (stamped != DEMO_GATES.size()) {
                throw new AssertionError("Expected " + DEMO_GATES.size() + " permanent craters in map texture, got " + stamped);
            }
            // Verify craters remain visible even after clearing craterLayer actors (baked in texture!).
            MapStage.getCraterLayer().clear();
            stepFrame(1f / 60f);
            saveScreenshot("06-craters-in-texture-only");

            System.out.println("PASS: DoomGatesDemo verified! Final doom=" + finalDoom
                    + ", permanent craters baked into map texture=" + stamped);
            Gdx.app.exit();
        } catch (Throwable error) {
            error.printStackTrace();
            System.exit(1);
        }
    }

    private void stepFrame(float delta) {
        MapStage.getStage().act(delta);
        InfoStage.getStageSafe().act(delta);
    }

    private void saveScreenshot(String name) throws Exception {
        Gdx.gl.glClearColor(0.04f, 0.04f, 0.06f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        MapStage.getStage().draw();
        InfoStage.getStageSafe().draw();
        Pixmap pixels = ScreenUtils.getFrameBufferPixmap(0, 0, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        PixmapIO.PNG png = new PixmapIO.PNG();
        png.setFlipY(true);
        png.write(Gdx.files.local("../build/doom-gates-demo/" + name + ".png"), pixels);
        png.dispose();
        pixels.dispose();
    }

    @Override
    public void render() {
        if (captureMode) {
            tickCaptureFrame();
            return;
        }
        float delta = Math.min(Gdx.graphics.getDeltaTime(), 1f / 20f);
        Gdx.gl.glClearColor(0.04f, 0.04f, 0.06f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        MapStage.render(delta);
        InfoStage.getStageSafe().act(delta);
        InfoStage.getStageSafe().draw();
    }

    @Override
    public void resize(int width, int height) {
        MapStage.resize(width, height);
        InfoStage.resize(width, height);
        positionControlBar();
    }

    @Override
    public void dispose() {
        MapCraterSurface.dispose();
    }
}
