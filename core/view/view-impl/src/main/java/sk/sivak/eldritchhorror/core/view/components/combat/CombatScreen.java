package sk.sivak.eldritchhorror.core.view.components.combat;

import com.badlogic.gdx.InputMultiplexer;
import sk.sivak.eldritchhorror.core.view.utils.BackKeyHandler;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.RepeatAction;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.ButtonGroup;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.utils.Align;
import com.kotcrab.vis.ui.VisUI;
import sk.sivak.eldritchhorror.core.constants.ViewProperties;
import sk.sivak.eldritchhorror.core.constants.artifact.ArtifactId;
import sk.sivak.eldritchhorror.core.constants.asset.AssetId;
import sk.sivak.eldritchhorror.core.constants.condition.ConditionId;
import sk.sivak.eldritchhorror.core.constants.spell.SpellId;
import sk.sivak.eldritchhorror.core.view.ScreenType;
import sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager;
import sk.sivak.eldritchhorror.core.view.components.table.ActorFrame;
import sk.sivak.eldritchhorror.core.view.components.table.ArtifactsCollectionTable;
import sk.sivak.eldritchhorror.core.view.components.table.AssetsCollectionTable;
import sk.sivak.eldritchhorror.core.view.components.table.CardsCollectionTable;
import sk.sivak.eldritchhorror.core.view.components.table.ConditionsCollectionTable;
import sk.sivak.eldritchhorror.core.view.components.table.SkillsCollectionTable;
import sk.sivak.eldritchhorror.core.view.components.table.SpellsCollectionTable;
import sk.sivak.eldritchhorror.core.view.handler.ChangeScreenHandler;
import sk.sivak.eldritchhorror.core.view.utils.AncientTerrorMenuStyles;
import sk.sivak.eldritchhorror.core.view.utils.ButtonUtils;
import sk.sivak.eldritchhorror.core.view.utils.MyMoveToAction;
import sk.sivak.eldritchhorror.core.view.utils.ViewportLayout;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

import static sk.sivak.eldritchhorror.core.constants.ViewProperties.VIEWPORT_HEIGHT;
import static sk.sivak.eldritchhorror.core.constants.ViewProperties.VIEWPORT_WIDTH;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.SPLASH;
import static sk.sivak.eldritchhorror.core.view.utils.RectangleUtils.randomPointInRectangle;
import static sk.sivak.eldritchhorror.core.view.utils.UiText.get;

public class CombatScreen implements Screen {
    private Stage stage;
    private Image background;
    private Label fpsLabel;

    private List<AssetId> unlockedAssets = new LinkedList<>();
    private List<AssetId> discoveredAssets = new LinkedList<>();

    private List<ArtifactId> unlockedArtifacts = new LinkedList<>();
    private List<ArtifactId> discoveredArtifacts = new LinkedList<>();

    private List<SpellId> discoveredSpells = new LinkedList<>();

    private List<ConditionId> discoveredConditions = new LinkedList<>();

    private ScrollPane scrollPane;
    private Skin skin;
    private ChangeScreenHandler changeScreenHandler;
    private boolean screenInitialized;

    @Override
    public void show() {
        if (screenInitialized) {
            Gdx.input.setInputProcessor(new InputMultiplexer(stage, new BackKeyHandler(() -> changeScreenHandler.changeScreen(ScreenType.INIT_GAME))));
            return;
        }
        screenInitialized = true;
        if (!VisUI.isLoaded()) {
            VisUI.load();
        }
        stage = new Stage(ViewportLayout.createCenteredViewport());
        background = new Image(CustomAssetManager.getTexture(SPLASH));
        ViewportLayout.coverViewport(background, stage.getViewport());

        background.setScale(1.25f);
        float baseLeft = ViewportLayout.left(stage.getViewport());
        float baseBottom = ViewportLayout.bottom(stage.getViewport());
        MyMoveToAction moveToAction = new MyMoveToAction(new Vector2(baseLeft, baseBottom),
                () -> {
                    float left = ViewportLayout.left(stage.getViewport());
                    float bottom = ViewportLayout.bottom(stage.getViewport());
                    return randomPointInRectangle(new Vector2(left, bottom),
                            ViewportLayout.width(stage.getViewport()) * 0.25f,
                            ViewportLayout.height(stage.getViewport()) * 0.25f);
                }, 30f, 1.25f);
        background.addAction(Actions.repeat(RepeatAction.FOREVER,
                moveToAction));
        stage.addActor(background);
        new ThunderEffect(background).execute();

        TextButton buttonAssets = buildButton(get("combat.assets"));
        TextButton buttonArtifacts = buildButton(get("combat.artifacts"));
        TextButton buttonSpells = buildButton(get("combat.spells"));
        TextButton buttonConditions = buildButton(get("combat.conditions"));
        TextButton buttonSkills = buildButton(get("combat.skills"));
        new ButtonGroup<TextButton>(buttonAssets, buttonArtifacts, buttonSpells, buttonConditions, buttonSkills);

        Table buttonsTable = new Table();
        buttonsTable.pad(15);
        buttonsTable.setHeight(ViewProperties.VIEWPORT_HEIGHT);
        buttonsTable.align(Align.topLeft);

        ButtonUtils.addClickListener(buttonAssets, () -> {
            AssetsCollectionTable table = new AssetsCollectionTable();
            table.setUnlocked(unlockedAssets);
            table.setDiscovered(discoveredAssets);
            initNewTable(table);
        });
        ButtonUtils.addClickListener(buttonArtifacts, () -> {
            ArtifactsCollectionTable table = new ArtifactsCollectionTable();
            table.setUnlocked(unlockedArtifacts);
            table.setDiscovered(discoveredArtifacts);
            initNewTable(table);
        });
        ButtonUtils.addClickListener(buttonSpells, () -> {
            SpellsCollectionTable table = new SpellsCollectionTable();
            table.setUnlocked(Arrays.asList(SpellId.values()));
            table.setDiscovered(discoveredSpells);
            initNewTable(table);
        });
        ButtonUtils.addClickListener(buttonConditions, () -> {
            ConditionsCollectionTable table = new ConditionsCollectionTable();
            table.setUnlocked(Arrays.asList(ConditionId.values()));
            table.setDiscovered(discoveredConditions);
            initNewTable(table);
        });
        ButtonUtils.addClickListener(buttonSkills, () -> initNewTable(new SkillsCollectionTable()));

        for (TextButton button : new TextButton[]{buttonAssets, buttonArtifacts, buttonSpells, buttonConditions, buttonSkills}) {
            buttonsTable.add(button).width(175f).height(50f).padBottom(8f).row();
        }

        TextButton backButton = buildButton(get("combat.back"));
        AncientTerrorMenuStyles.makeMomentary(backButton);
        ButtonUtils.addClickListener(backButton, () -> changeScreenHandler.changeScreen(ScreenType.INIT_GAME));
        buttonsTable.add(backButton).width(175f).height(50f).align(Align.bottomLeft).expandY();

        AssetsCollectionTable table = new AssetsCollectionTable();
        table.setUnlocked(unlockedAssets);
        table.setDiscovered(discoveredAssets);
        table.init();

        buttonAssets.setChecked(true);

        scrollPane = new ScrollPane(table);
        scrollPane.setSize(table.getWidth(),ViewProperties.VIEWPORT_HEIGHT - 30);
        scrollPane.setPosition(VIEWPORT_WIDTH - scrollPane.getWidth() - 15, 15);
        scrollPane.setOverscroll(false, false);

        stage.addActor(new ActorFrame(scrollPane, 5));
        stage.addActor(scrollPane);


        fpsLabel = new Label("XX", new Label.LabelStyle(CustomAssetManager.getBitmapFontNew(CustomAssetManager.NEW_FONT_SPECIAL_ELITE, 42), Color.YELLOW));
        fpsLabel.setPosition(0, ViewProperties.VIEWPORT_HEIGHT - fpsLabel.getHeight());
//        stage.addActor(fpsLabel);

        Gdx.input.setInputProcessor(new InputMultiplexer(stage, new BackKeyHandler(() -> changeScreenHandler.changeScreen(ScreenType.INIT_GAME))));

        buttonsTable.validate();
        stage.addActor(buttonsTable);


    }


    private TextButton buildButton(String title) {
        TextButton button = new TextButton(title, AncientTerrorMenuStyles.button());
        AncientTerrorMenuStyles.addFocusHighlight(button);
        button.getLabel().setFontScale(0.35f);
        button.setSize(175f, 50f);
        return button;
    }

    private void initNewTable(CardsCollectionTable table) {
        table.init();

        scrollPane.remove();
        scrollPane = new ScrollPane(table);
        scrollPane.setSize(table.getWidth(), ViewProperties.VIEWPORT_HEIGHT - 30);
        scrollPane.setPosition(VIEWPORT_WIDTH - scrollPane.getWidth() - 15, 15);
        scrollPane.setOverscroll(false, false);
        stage.addActor(scrollPane);
    }

    public void setUnlockedAssets(List<AssetId> unlockedAssets) {
        this.unlockedAssets = unlockedAssets;
    }

    public void setDiscoveredAssets(List<AssetId> discoveredAssets) {
        this.discoveredAssets = discoveredAssets;
    }

    public void setUnlockedArtifacts(List<ArtifactId> unlockedArtifacts) {
        this.unlockedArtifacts = unlockedArtifacts;
    }

    public void setDiscoveredArtifacts(List<ArtifactId> discoveredArtifacts) {
        this.discoveredArtifacts = discoveredArtifacts;
    }

    public void setDiscoveredSpells(List<SpellId> discoveredSpells) {
        this.discoveredSpells = discoveredSpells;
    }

    public void setDiscoveredConditions(List<ConditionId> discoveredConditions) {
        this.discoveredConditions = discoveredConditions;
    }

    private float totalTime = 0f;

    @Override
    public void render(float delta) {
        if (totalTime > 0.125f) {
            fpsLabel.setText("" + Math.round(1 / delta));
            totalTime = 0;
        }
        totalTime += delta;
        Gdx.gl.glClearColor(0, 0, 0, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        ViewportLayout.updateCentered(stage.getViewport(), width, height);
        if (background != null) {
            ViewportLayout.coverViewportSize(background, stage.getViewport());
        }
    }

    @Override
    public void pause() {

    }

    @Override
    public void resume() {

    }

    @Override
    public void hide() {

    }

    @Override
    public void dispose() {

    }


    public void setDefaultSkin(Skin skin) {
        this.skin = skin;
    }

    public void setChangeScreenHandler(ChangeScreenHandler changeScreenHandler) {
        this.changeScreenHandler = changeScreenHandler;
    }
}
