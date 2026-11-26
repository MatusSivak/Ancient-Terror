import com.badlogic.gdx.*;
import com.badlogic.gdx.backends.lwjgl.*;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.*;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.kotcrab.vis.ui.VisUI;
import sk.sivak.eldritchhorror.core.constants.investigator.*;
import sk.sivak.eldritchhorror.core.view.components.investigator.InvestigatorSketch;
import sk.sivak.eldritchhorror.core.view.initgame.FullGamePurchaseDialog;
import sk.sivak.eldritchhorror.core.view.utils.UiText;
import sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager;
import sk.sivak.eldritchhorror.core.view.game.InfoStage;
import sk.sivak.eldritchhorror.core.view.question.QuestionView;
import sk.sivak.eldritchhorror.core.constants.question.Question;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/** Production widgets rendered offscreen; never loads a save or buys anything. */
public class InvestigatorPreview extends ApplicationAdapter {
    private Stage stage;
    public static void main(String[] args) {
        LwjglApplicationConfiguration.disableAudio=true;
        LwjglApplicationConfiguration c=new LwjglApplicationConfiguration();
        c.width=960;c.height=540;c.x=-10000;c.y=-10000;c.forceExit=false;
        new LwjglApplication(new InvestigatorPreview(),c);
    }
    @Override public void create() {
        try {
            VisUI.load();stage=new Stage(new FitViewport(960,540));
            Gdx.gl.glViewport(43, 7, 874, 526);
            for (InvestigatorId id : InvestigatorId.values()) {
                InvestigatorSketch sketch = new InvestigatorSketch(id);
                java.nio.IntBuffer viewport = BufferUtils.newIntBuffer(16);
                Gdx.gl.glGetIntegerv(GL20.GL_VIEWPORT, viewport);
                require(viewport.get(0)==43 && viewport.get(1)==7 && viewport.get(2)==874 && viewport.get(3)==526,
                        "First portrait generation changed the letterboxed viewport: " + id);
                Image image = (Image) sketch.getCells().get(0).getActor();
                TextureRegionDrawable portrait = (TextureRegionDrawable) image.getDrawable();
                require(portrait.getRegion().getRegionWidth() == 320 && portrait.getRegion().getRegionHeight() == 340,
                        "Selection must use the rounded portrait crop: " + id);
                require(portrait.getRegion().getTexture() != CustomAssetManager.getInvestigatorTexture(id),
                        "Selection still uses the full image: " + id);
                require(portrait.getRegion().getTexture().getTextureData().isManaged(),
                        "Portrait cannot reload after context loss: " + id);
                require(portrait.getRegion().getTexture() == CustomAssetManager.getInvestigatorPortraitDrawable(id).getRegion().getTexture(),
                        "Repeated selections must reuse their portrait: " + id);
            }
            stage.getViewport().apply();
            for (int page = 0; page < 4; page++) {
                stage.clear();
                Table grid = new Table(); grid.setFillParent(true);
                for (int i = page * 8; i < Math.min(InvestigatorId.values().length, page * 8 + 8); i++) {
                    grid.add(new InvestigatorSketch(InvestigatorId.values()[i])).size(148, 180).pad(6);
                    if (i % 4 == 3) grid.row();
                }
                stage.addActor(grid); stage.act(0); draw("centered-roster-" + (page + 1));
            }
            stage.clear();
            com.badlogic.gdx.graphics.g2d.TextureRegion circular =
                    sk.sivak.eldritchhorror.core.view.components.card.CardMaskedImageBuilder
                            .buildMaskedInvestigatorTextureRegion("investigator/THE_ASTRONOMER.png", true);
            require(circular.getRegionWidth() == 320 && circular.getRegionHeight() == 320,
                    "Circular investigator action portrait size changed");
            Table row=new Table();row.setFillParent(true);
            for(InvestigatorId id:new InvestigatorId[]{InvestigatorId.THE_BUTLER,InvestigatorId.THE_PRIEST,InvestigatorId.THE_NUN,InvestigatorId.THE_EXPLORER}){
                Table column=new Table();
                InvestigatorSketch locked=new InvestigatorSketch(id);locked.showLocked();
                column.add(locked).size(148,180).padBottom(8).row();
                InvestigatorSketch unlocked=new InvestigatorSketch(id);
                column.add(unlocked).size(148,180);
                row.add(column).pad(10);
                String title=UiText.get("investigator.profession."+id.name().toLowerCase(java.util.Locale.ROOT));
                if(title.contains("investigator.profession"))throw new AssertionError("Missing title "+id);
            }
            stage.addActor(row);stage.act(0);draw("locked-and-unlocked");
            stage.clear();FullGamePurchaseDialog.show(stage,()->{});
            for(int i=0;i<60;i++)stage.act(1f/60f);
            draw("full-game-offer");
            stage.dispose();
            stage = InfoStage.getStageSafe();
            new sk.sivak.eldritchhorror.core.view.game.HudButtons(null);
            previewQuestion("Cast Flesh Ward?", InvestigatorId.THE_BUTLER, "flesh-ward");
            previewQuestion("Cast Instill Bravery?", InvestigatorId.THE_NUN, "instill-bravery");
            previewQuestion("Cast Flesh Ward?", InvestigatorId.THE_PROFESSOR, "centered-professor-question");
            previewQuestion("Cast Instill Bravery?", InvestigatorId.THE_ASTRONOMER, "centered-astronomer-question");
            previewQuestion("Gate closed: the Priest gains a Boon.\nRecover 1 Sanity before continuing.",
                    InvestigatorId.THE_PRIEST, "multiline-effect");
            String spell = "card/spell/FLESH_WARD.jpg";
            require(CustomAssetManager.getPromptPortraitDrawable(spell).getRegion().getTexture()
                    == CustomAssetManager.getTexture(spell), "Non-investigator prompt artwork changed");
            Texture previous = CustomAssetManager.getInvestigatorPortraitDrawable(InvestigatorId.THE_BUTLER).getRegion().getTexture();
            CustomAssetManager.nullifyInstance();
            require(previous != CustomAssetManager.getInvestigatorPortraitDrawable(InvestigatorId.THE_BUTLER).getRegion().getTexture(),
                    "Asset reset retained a disposed portrait");
            System.out.println("PASS: all 28 investigator cutouts, shared prompt portraits, cache reset, lock badges and question responses.");
        } catch(Throwable failure){failure.printStackTrace();System.exit(1);}
        finally{Gdx.app.exit();}
    }
    private void previewQuestion(String title, InvestigatorId id, String name) throws Exception {
        InfoStage.setBottomHeight(5);
        Question<Boolean> question = new Question<>();
        question.setTitle(title);
        question.setPortraitBeforeTitle(id);
        question.setHideTestUi(true);
        question.setOptions(Question.Option.noYesOptions);
        QuestionView view = new QuestionView();
        AtomicInteger answered = new AtomicInteger();
        view.ask(question).subscribe(answer -> answered.incrementAndGet());
        for (int i=0;i<120;i++) stage.act(1f/60f);
        java.lang.reflect.Field panelField = QuestionView.class.getDeclaredField("labelTable");
        panelField.setAccessible(true);
        Table panel = (Table) panelField.get(view);
        Image portrait = (Image) panel.getCells().get(0).getActor();
        require(((TextureRegionDrawable) portrait.getDrawable()).getRegion().getTexture()
                        == CustomAssetManager.getInvestigatorPortraitDrawable(id).getRegion().getTexture(),
                "Question does not share the selection cutout: " + title);
        for (Actor child : panel.getChildren()) {
            require(child.getX() >= 0 && child.getRight() <= panel.getWidth()+.1f
                    && child.getY() >= 0 && child.getTop() <= panel.getHeight()+.1f, "Prompt content clipped");
        }
        draw(name);
        java.lang.reflect.Field buttonsField = QuestionView.class.getDeclaredField("buttons");
        buttonsField.setAccessible(true);
        Button button = ((List<Button>) buttonsField.get(view)).get(0);
        require(panel.getY() >= button.getTop()+4.9f, "Portrait overlaps the answers");
        Vector2 point = button.localToStageCoordinates(new Vector2(button.getWidth()/2,button.getHeight()/2));
        stage.stageToScreenCoordinates(point);
        stage.touchDown((int)point.x,(int)point.y,0,0);
        stage.touchUp((int)point.x,(int)point.y,0,0);
        for (int i=0;i<120;i++) stage.act(1f/60f);
        require(answered.get()==1 && panel.getParent()==null && InfoStage.getBottomHeight()==5,
                "Question failed to answer, dismiss or restore layout: answers=" + answered.get()
                        + ", parent=" + panel.getParent() + ", bottom=" + InfoStage.getBottomHeight());
    }
    private static void require(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
    private void draw(String name)throws Exception{
        Gdx.gl.glClearColor(.06f,.09f,.07f,1);Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);stage.draw();
        Pixmap pixels=ScreenUtils.getFrameBufferPixmap(0,0,960,540);
        PixmapIO.PNG png=new PixmapIO.PNG();png.setFlipY(true);
        png.write(Gdx.files.local("../build/investigator-preview/"+name+".png"),pixels);
        png.dispose();pixels.dispose();
    }
    @Override public void dispose(){if(stage!=null)stage.dispose();VisUI.dispose();}
}

