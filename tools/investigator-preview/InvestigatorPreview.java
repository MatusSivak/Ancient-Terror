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
import sk.sivak.eldritchhorror.core.constants.action.ActionButtonData;
import sk.sivak.eldritchhorror.core.eventlistener.action.ActionButtonDataImpl;
import sk.sivak.eldritchhorror.core.view.components.action.ActionButton;
import sk.sivak.eldritchhorror.core.view.components.sheet.investigator.*;
import sk.sivak.eldritchhorror.core.view.components.skill.SkillButtonsTable;
import sk.sivak.eldritchhorror.core.view.components.skill.SkillCardZoomOverlay;
import sk.sivak.eldritchhorror.core.constants.skill.SkillId;
import sk.sivak.eldritchhorror.core.model.Investigators;
import com.badlogic.gdx.scenes.scene2d.Group;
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
            previewReplacedPortraits();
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
            previewSheetDescriptions();
            previewQuestion("Cast Flesh Ward?", InvestigatorId.THE_BUTLER, "flesh-ward");
            previewQuestion("Cast Instill Bravery?", InvestigatorId.THE_NUN, "instill-bravery");
            previewQuestion("Cast Flesh Ward?", InvestigatorId.THE_PROFESSOR, "centered-professor-question");
            previewQuestion("Cast Instill Bravery?", InvestigatorId.THE_ASTRONOMER, "centered-astronomer-question");
            previewQuestion("Continue?", InvestigatorId.THE_DOCTOR, "centered-doctor-question");
            previewQuestion("Continue?", InvestigatorId.THE_AVIATOR, "centered-aviator-question");
            previewQuestion("Gate closed: the Priest gains a Boon.\nRecover 1 Sanity before continuing.",
                    InvestigatorId.THE_PRIEST, "multiline-effect");
            String spell = "card/spell/FLESH_WARD.jpg";
            require(CustomAssetManager.getPromptPortraitDrawable(spell).getRegion().getTexture()
                    == CustomAssetManager.getTexture(spell), "Non-investigator prompt artwork changed");
            Texture previous = CustomAssetManager.getInvestigatorPortraitDrawable(InvestigatorId.THE_BUTLER).getRegion().getTexture();
            CustomAssetManager.nullifyInstance();
            require(previous != CustomAssetManager.getInvestigatorPortraitDrawable(InvestigatorId.THE_BUTLER).getRegion().getTexture(),
                    "Asset reset retained a disposed portrait");
            System.out.println("PASS: all " + InvestigatorId.values().length
                    + " investigator cutouts, replacement portrait buttons, shared prompt portraits, cache reset, lock badges and question responses.");
        } catch(Throwable failure){failure.printStackTrace();System.exit(1);}
        finally{Gdx.app.exit();}
    }
    private void previewReplacedPortraits() throws Exception {
        stage.clear();
        Table rows = new Table(); rows.setFillParent(true);
        for (InvestigatorId id : new InvestigatorId[]{InvestigatorId.THE_DOCTOR, InvestigatorId.THE_AVIATOR}) {
            rows.add(new Image(CustomAssetManager.getInvestigatorDrawable(id))).size(128, 192).pad(8);
            rows.add(new InvestigatorSketch(id)).size(148, 180).pad(8);
            InvestigatorSketch locked = new InvestigatorSketch(id); locked.showLocked();
            rows.add(locked).size(148, 180).pad(8);
            for (boolean circular : new boolean[]{false, true}) {
                for (boolean enabled : new boolean[]{true, false}) {
                    ActionButtonDataImpl data = new ActionButtonDataImpl();
                    data.setActionButtonId(ActionButtonData.ActionButtonId.INVESTIGATOR);
                    data.setTexturePath("investigator/" + id.name() + ".png");
                    data.setActionName(id.name());
                    data.setScaleDownPercentage(1f);
                    data.setNeedsMask(true);
                    data.setEnabled(enabled);
                    ActionButton button = ActionButton.build(data, circular);
                    java.lang.reflect.Field iconField = ActionButton.class.getDeclaredField("icon");
                    iconField.setAccessible(true);
                    TextureRegionDrawable icon = (TextureRegionDrawable) ((Image) iconField.get(button)).getDrawable();
                    require(icon.getRegion().getRegionWidth() == 320
                                    && icon.getRegion().getRegionHeight() == (circular ? 320 : 340),
                            "Replacement portrait button has wrong dimensions: " + id);
                    if (!circular) {
                        Pixmap selected = CustomAssetManager.getInvestigatorPortraitDrawable(id)
                                .getRegion().getTexture().getTextureData().consumePixmap();
                        Pixmap action = icon.getRegion().getTexture().getTextureData().consumePixmap();
                        require(selected.getPixels().duplicate().equals(action.getPixels().duplicate()),
                                "Action and selection portrait crops differ: " + id);
                    }
                    rows.add(button).size(100, 100).pad(4);
                }
            }
            rows.row();
        }
        stage.addActor(rows); stage.act(0); draw("doctor-aviator-portrait-surfaces");
    }
    private void previewSheetDescriptions() throws Exception {
        Investigators roster = new Investigators();
        roster.initAvailableInvestigators(true);
        for (InvestigatorInfo info : roster.getAvailableInvestigators()) {
            sk.sivak.eldritchhorror.core.controller.InvestigatorBasicsImpl investigator =
                    new sk.sivak.eldritchhorror.core.controller.InvestigatorBasicsImpl(info.getInvestigatorId(), null);
            investigator.setInvestigatorName(info.getInvestigatorName());
            investigator.setCurrentHealth(info.getMaxHealth());
            investigator.setMaxHealth(info.getMaxHealth());
            investigator.setCurrentSanity(info.getMaxSanity());
            investigator.setMaxSanity(info.getMaxSanity());
            for (Stat stat : Stat.values()) investigator.setStatValue(stat, info.getBaseStat(stat), 0);
            PassportTable passport = new PassportTable();
            passport.init(new BioTableData.Builder().fromInvestigatorBasics(investigator).build(),
                    new StatsTableData.Builder().fromInvestigatorBasics(investigator).build(),
                    new TokensTableData.Builder().fromInvestigatorBasics(investigator).build(),
                    new SpecialTableData.Builder().fromInvestigatorBasics(investigator).build(),
                    java.util.Collections.emptyList());
            passport.prepareBasicInfoTab();
            passport.setPosition(90, 15);
            stage.addActor(passport);
            for (int i = 0; i < 4; i++) { stage.act(0); passport.validate(); }
            List<Label> rules = new java.util.ArrayList<>();
            collectSkillLabels(passport, rules);
            List<SkillId> skills = investigator.getSkills();
            require(rules.size() == skills.size(), "Sheet must show only one description per skill: " + info.getInvestigatorId());
            for (int i = 0; i < skills.size(); i++) {
                Label label = rules.get(i);
                String expected = sk.sivak.eldritchhorror.core.view.utils.MarkupText.markupWithKeywords(
                        UiText.get(skills.get(i).getDescriptionKey()), "F7ECD4");
                require(expected.equals(label.getText().toString()), "Sheet displays a skill name or trait instead of rules");
                require(label.getPrefHeight() <= label.getHeight() + 1, "Skill rules clipped: " + skills.get(i));
                Vector2 bottom = label.localToStageCoordinates(new Vector2(0, 0));
                Vector2 top = label.localToStageCoordinates(new Vector2(label.getWidth(), label.getHeight()));
                require(bottom.x >= 0 && bottom.y >= 0 && top.x <= 960 && top.y <= 540,
                        "Skill rules outside the screen: " + skills.get(i));
            }
            if (info.getInvestigatorId() == InvestigatorId.THE_DOCTOR || info.getInvestigatorId() == InvestigatorId.THE_AVIATOR) {
                draw("sheet-descriptions-" + info.getInvestigatorId().name().toLowerCase(java.util.Locale.ROOT));
                Vector2 click = rules.get(0).localToStageCoordinates(new Vector2(rules.get(0).getWidth()/2, rules.get(0).getHeight()/2));
                stage.stageToScreenCoordinates(click);
                stage.touchDown((int) click.x, (int) click.y, 0, 0);
                stage.touchUp((int) click.x, (int) click.y, 0, 0);
                for (int i=0;i<60;i++) stage.act(1f/60f);
                require(SkillCardZoomOverlay.dismissIfOpen(stage), "Description button did not open its skill card");
                for (int i=0;i<60;i++) stage.act(1f/60f);
            }
            passport.remove();
        }
        System.out.println("PASS: all investigator sheet descriptions fit and description buttons open their skill cards.");
    }
    private static void collectSkillLabels(Actor actor, List<Label> labels) {
        if (actor instanceof Label && SkillButtonsTable.isInsideSkillButton(actor)) labels.add((Label) actor);
        if (actor instanceof Group) for (Actor child : ((Group) actor).getChildren()) collectSkillLabels(child, labels);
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

