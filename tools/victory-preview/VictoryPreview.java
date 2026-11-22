import com.badlogic.gdx.*;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.backends.lwjgl.*;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.ScreenUtils;
import com.kotcrab.vis.ui.VisUI;
import java.io.InputStreamReader;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import rx.Completable;
import sk.sivak.eldritchhorror.core.constants.ancientone.AncientOneId;
import sk.sivak.eldritchhorror.core.controller.GameController;
import sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager;
import sk.sivak.eldritchhorror.core.view.components.typewriter.*;
import sk.sivak.eldritchhorror.core.view.game.*;
import sk.sivak.eldritchhorror.core.view.utils.FastForwardAction;

/** Real victory papers and artwork, offscreen; never reads saves or submits records. */
public class VictoryPreview extends ApplicationAdapter {
    private Stage stage;

    public static void main(String[] args) {
        LwjglApplicationConfiguration.disableAudio = true;
        LwjglApplicationConfiguration config = new LwjglApplicationConfiguration();
        config.width = 960; config.height = 540;
        config.x = -10000; config.y = -10000; config.forceExit = false;
        new LwjglApplication(new VictoryPreview(), config);
    }

    @Override public void create() {
        try {
            Sound silent = (Sound) Proxy.newProxyInstance(Sound.class.getClassLoader(), new Class[]{Sound.class},
                    (p,m,a) -> m.getReturnType() == long.class ? 0L : null);
            Gdx.audio = (Audio) Proxy.newProxyInstance(Audio.class.getClassLoader(), new Class[]{Audio.class},
                    (p,m,a) -> silent);
            VisUI.load();
            stage = InfoStage.getStageSafe();
            new HudButtons((GameController) Proxy.newProxyInstance(GameController.class.getClassLoader(),
                    new Class[]{GameController.class}, (p,m,a) -> null)).init();
            FastForwardAction.turnOn();
            TypewriterViewImpl view = new TypewriterViewImpl();
            for (AncientOneId id : AncientOneId.values()) {
                CustomAssetManager.getTexture(CardResolutionArtwork.victoryTextureName(id));
                for (String language : new String[]{"en", "sk"}) {
                    Properties epilogue = new Properties();
                    String resource = "epilogue" + (language.equals("sk") ? "_sk" : "") + ".properties";
                    try (InputStreamReader reader = new InputStreamReader(getClass().getClassLoader().getResourceAsStream(resource), StandardCharsets.UTF_8)) {
                        epilogue.load(reader);
                    }
                    complete(view.showVictoryPaper(id));
                    if (InfoStage.getCardResolutionBackgrounds().getChildren().size != 1)
                        throw new AssertionError("Missing/duplicated victory background");
                    complete(view.typeHeader(id == AncientOneId.YIG ? epilogue.getProperty("SERPENTS_NEST.title", "Serpents Nest ending") : id.toPrettyString()));
                    complete(view.typeFlavor(id == AncientOneId.YIG ? epilogue.getProperty("SERPENTS_NEST") : epilogue.getProperty("victory.congratulations")));
                    capture(id.name() + "-" + language);
                    complete(view.finishPaper());
                    for (int i = 0; i < 90; i++) stage.act(1f / 60);
                    if (InfoStage.getCardResolutionBackgrounds().getChildren().size != 0)
                        throw new AssertionError("Victory artwork leaked after dismissal");
                }
                System.out.println("PASS: " + id + " artwork, paper and cleanup in English and Slovak");
            }
        } catch (Throwable failure) { failure.printStackTrace(); System.exit(1); }
        finally { FastForwardAction.turnOff(); Gdx.app.exit(); }
    }

    private void complete(Completable operation) {
        boolean[] done = {false};
        operation.subscribe(() -> done[0] = true, e -> { throw new RuntimeException(e); });
        for (int i = 0; i < 10000 && !done[0]; i++) stage.act(1f / 60);
        if (!done[0]) throw new AssertionError("Paper operation did not complete");
        for (int i = 0; i < 90; i++) stage.act(1f / 60);
    }

    private void capture(String name) throws java.io.IOException {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.draw();
        Pixmap pixels = ScreenUtils.getFrameBufferPixmap(0, 0, 960, 540);
        PixmapIO.PNG png = new PixmapIO.PNG();
        png.setFlipY(true);
        png.write(Gdx.files.local("../build/victory-preview/" + name + ".png"), pixels);
        png.dispose(); pixels.dispose();
    }

    @Override public void dispose() { if (stage != null) stage.dispose(); }
}
