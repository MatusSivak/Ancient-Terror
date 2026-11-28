package sk.sivak.eldritchhorror.core.view.game;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.AlphaAction;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import rx.functions.Action0;
import rx.subjects.PublishSubject;
import sk.sivak.eldritchhorror.core.constants.tracker.GoogleServicesHolder;
import sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager;
import sk.sivak.eldritchhorror.core.view.components.action.SelectActionComponent;
import sk.sivak.eldritchhorror.core.view.components.effect.NoiseEffect;
import sk.sivak.eldritchhorror.core.view.components.hud.InvestigatorHud;
import sk.sivak.eldritchhorror.core.view.components.skill.ImproveSkillComponent;
import sk.sivak.eldritchhorror.core.view.components.table.LabelTable;
import sk.sivak.eldritchhorror.core.view.draganddrop.impl.SourceTargetGroup;
import sk.sivak.eldritchhorror.core.view.utils.FastForwardAction;
import sk.sivak.eldritchhorror.core.view.utils.PromptStyle;
import sk.sivak.eldritchhorror.core.view.utils.ViewportLayout;

import static com.badlogic.gdx.scenes.scene2d.actions.Actions.sequence;
import static sk.sivak.eldritchhorror.core.constants.ViewProperties.*;

/**
 * @author msivak
 */
public class InfoStage {

    private static InfoStage instance;
    private static boolean supressTextOnLabel;
    private final InvestigatorHud investigatorHud;
    private final Stage stage;
    private final Label label;
    private final Image grayBackground;
    private final FastForwardButton fastForwardButton;
    private final MenuButton menuButton;
    private final Group smallActors;
    private final Group diceLayer;
    private final Group cardResolutionBackgrounds;
    /** Roaming combat creatures: above the HUD, below panels, cards, dice, full-screen cards and buttons. */
    private final Group creatureLayer;
    private final Group bigActors;
    private final Group buttonLayer;
    private final Group chalkboardLayer;
    private final Group touchBlockerLayer;
    private final Group tutorialGuideLayer;
    private final Group noiseEffectLayer;
    private final Group hudButtonsLayer;
    private float bottomHeight = 5;
    private PublishSubject<Actor> addSmallActorSubject;
    private final PublishSubject<Actor> hideActorSubject;
    private final Runnable removeSafeAreaListener;

    public InfoStage() {
        stage = new Stage(ViewportLayout.createCenteredViewport());
        addSmallActorSubject = PublishSubject.create();
        hideActorSubject = PublishSubject.create();
        grayBackground = createGrayBackground();
        label = createLabel();
        fastForwardButton = new FastForwardButton();
        menuButton = new MenuButton();
        investigatorHud = createInvestigatorHud();
        smallActors = new Group();
        buttonLayer = new Group();
        chalkboardLayer = new Group();
        touchBlockerLayer = new Group();
        tutorialGuideLayer = new Group();
        tutorialGuideLayer.setTouchable(Touchable.disabled);
        hudButtonsLayer = new Group();
        diceLayer = new Group();
        cardResolutionBackgrounds = new Group();
        creatureLayer = new Group();
        noiseEffectLayer = new Group();
        bigActors = new Group() {
            @Override
            public void act(float delta) {
                super.act(delta);
                if (getChildren().size == 1) {
                    if (getChildren().get(0) instanceof SelectActionComponent ||
                            getChildren().get(0) instanceof SourceTargetGroup ||
                            getChildren().get(0) instanceof ImproveSkillComponent) {
                        showSmallActors();
                    } else {
                        hideSmallActors();
                    }
                } else if (getChildren().size > 1) {
                    hideSmallActors();
                } else {
                    showSmallActors();
                }
            }
        };

        grayBackground.setVisible(false);
        stage.addActor(cardResolutionBackgrounds);
        stage.addActor(grayBackground);
        stage.addActor(label);
        stage.addActor(investigatorHud);
        // The roaming combat monster sits behind panels, cards and dice so it never hides what the player works with.
        stage.addActor(creatureLayer);
        stage.addActor(smallActors);
        stage.addActor(diceLayer);
        stage.addActor(bigActors);
        stage.addActor(buttonLayer);

        stage.addActor(hudButtonsLayer);
        stage.addActor(touchBlockerLayer);
        stage.addActor(tutorialGuideLayer);
        stage.addActor(chalkboardLayer);
        stage.addActor(noiseEffectLayer);

        supressTextOnLabel = !GoogleServicesHolder.isTutorialPassed();
        updateLayout();
        removeSafeAreaListener = ViewportLayout.addSafeAreaListener(this::updateLayout);
    }

    public static void resize(int width, int height) {
        ViewportLayout.updateCentered(get().stage.getViewport(), width, height);
        get().updateLayout();
    }

    private void updateLayout() {
        investigatorHud.updateLayout();
        fastForwardButton.updateLayout();
        menuButton.updateLayout();
        if (HudButtons.getInstance() != null) {
            HudButtons.getInstance().updateLayout();
        }
        if (label.getWidth() > 0f) {
            label.setPosition(VIEWPORT_WIDTH / 2f - label.getWidth() / 2f,
                    ViewportLayout.safeTop(stage.getViewport()) - label.getHeight() - PromptStyle.PAD_Y - 8f);
            grayBackground.setPosition(label.getX() - PromptStyle.PAD_X,
                    label.getY() - PromptStyle.PAD_Y);
        }
        for (Actor bg : cardResolutionBackgrounds.getChildren()) {
            if (bg instanceof Image) {
                ViewportLayout.coverViewport((Image) bg, stage.getViewport());
            }
        }
        for (Actor actor : noiseEffectLayer.getChildren()) {
            if (actor instanceof NoiseEffect) {
                ((NoiseEffect) actor).syncBounds();
            }
        }
    }

    public static void displayFastForwardButton() {
        if (GoogleServicesHolder.isTutorialPassed()) {
            get().stage.addActor(get().fastForwardButton);
            get().fastForwardButton.updateLayout();
        }
    }

    public static void displayMenuButton(Skin skin) {
        if (GoogleServicesHolder.isTutorialPassed()) {
            get().stage.addActor(get().menuButton);
            get().menuButton.setSkinProperty(skin);
            get().menuButton.updateLayout();
        }
    }

    private boolean hidingSmallActors = false;
    private boolean showingSmallActors = false;

    private void showSmallActors() {
        if (showingSmallActors) {
            return;
        }
        showingSmallActors = true;
        hidingSmallActors = false;
        Group[] groups = new Group[] {smallActors, buttonLayer, creatureLayer};
        for (Group group : groups) {
            group.clearActions();
            group.addAction(Actions.sequence(
                    Actions.alpha(1,0.5f),
                    Actions.run(() -> showingSmallActors = false)
            ));
        }
    }

    private void hideSmallActors() {
        if (hidingSmallActors) {
            return;
        }
        hidingSmallActors = true;
        showingSmallActors = false;
        Group[] groups = new Group[] {smallActors, buttonLayer, creatureLayer};
        for (Group group : groups) {
            group.clearActions();
            group.addAction(Actions.sequence(
                    Actions.alpha(0,0.5f),
                    Actions.run(() -> hidingSmallActors = false)
            ));
        }
    }

    private static InfoStage get() {
        if (instance == null) {
            instance = new InfoStage();
        }
        return instance;
    }

    public static void nullifyInstance() {
        if (instance != null) {
            instance.dispose();
        }
        instance = null;
    }

    public static FastForwardButton getFastForwardButton() {
        return get().fastForwardButton;
    }

    public static Stage getStageSafe() {
        return get().stage;
    }

    public static Group getCardResolutionBackgrounds() {
        return get().cardResolutionBackgrounds;
    }

    public static void addSmallActorToInfoStage(Actor actor) {
        get().smallActors.addActor(actor);
        get().addSmallActorSubject.onNext(actor);
    }

    public static PublishSubject<Actor> getAddSmallActorSubject() {
        return get().addSmallActorSubject;
    }

    public static PublishSubject<Actor> getHideActorSubject() {
        return get().hideActorSubject;
    }

    public static void addActorToButtonLayer(Actor actor) {
        get().buttonLayer.addActor(actor);
    }

    public static Group getCreatureLayer() {
        return get().creatureLayer;
    }

    public static Group getDiceLayer() {
        return get().diceLayer;
    }

    public static Group getTouchBlockerLayer() {
        return get().touchBlockerLayer;
    }

    public static Group getTutorialGuideLayer() {
        return get().tutorialGuideLayer;
    }

    public static boolean hasVisibleBigActor() {
        for (Actor actor : get().bigActors.getChildren()) {
            if (actor.isVisible() && actor.getColor().a > .1f) return true;
        }
        return false;
    }

    public static Group getHudButtonsLayer() {
        return get().hudButtonsLayer;
    }

    public static Group getNoiseEffectLayer() {
        return get().noiseEffectLayer;
    }

    public static Group getChalkboardLayer() {
        return get().chalkboardLayer;
    }

    public static void addBigActor(OnScreenActors.ActorKey actorKey, Actor actor, Action0 hideAction, Action0 showAction) {
        OnScreenActors.register(actorKey, actor, hideAction, showAction);
        get().bigActors.addActor(actor);
    }

    public static void addActionToInfoStage(Action action) {
        get().stage.addAction(action);
    }

    public static InvestigatorHud getInvestigatorHud() {
        return get().investigatorHud;
    }

    public static void hideLabel(String expectedText) {

        if (!expectedText.equals(get().label.getText().toString())) {
            return;
        }
        if (get().label.getActions().size > 0) {
            get().label.clearActions();
        }
        AlphaAction alphaActionOut = new AlphaAction();
        alphaActionOut.setActor(get().label);
        alphaActionOut.setAlpha(0);
        alphaActionOut.setDuration(NORMAL_ACTION_DURATION);
        get().label.addAction(alphaActionOut);

        AlphaAction alphaActionOut2 = new AlphaAction();
        alphaActionOut2.setActor(get().grayBackground);
        alphaActionOut2.setAlpha(0);
        alphaActionOut2.setDuration(NORMAL_ACTION_DURATION);
        get().grayBackground.addAction(alphaActionOut2);

    }



    private static void showBackground(boolean fadeAway) {
        if (supressTextOnLabel) return;
        Image grayBackground = get().grayBackground;
        grayBackground.setVisible(true);
        grayBackground.clearActions();
        grayBackground.getColor().a = 0;
        float labelWidth = get().label.getWidth();
        float labelHeight = get().label.getHeight();
        grayBackground.setSize(labelWidth + 2 * PromptStyle.PAD_X, labelHeight + 2 * PromptStyle.PAD_Y);
        grayBackground.setPosition(get().label.getX() - PromptStyle.PAD_X,
                get().label.getY() - PromptStyle.PAD_Y);

        AlphaAction alphaActionIn = new AlphaAction();
        alphaActionIn.setActor(grayBackground);
        alphaActionIn.setAlpha(1f);
        alphaActionIn.setDuration(NORMAL_ACTION_DURATION);

        AlphaAction alphaActionOut = new AlphaAction();
        alphaActionOut.setActor(grayBackground);
        alphaActionOut.setAlpha(0f);
        alphaActionOut.setDuration(NORMAL_ACTION_DURATION);

        if (fadeAway) {
            grayBackground.addAction(sequence(alphaActionIn, Actions.delay(NORMAL_ACTION_DURATION * 2), alphaActionOut));
        } else {
            grayBackground.addAction(alphaActionIn);
        }
    }

    public static void displayText(String text) {
        if (get().label.getText().toString().equals(text)) {
            return;
        }
        displayTextForce(text);
    }

    public static void displayTextForce(String text) {
        displayTextOnLabel(text, true);
        showBackground(true);
    }

    public static void displayTextDontHide(String text) {
        displayTextOnLabel(text, false);
        showBackground(false);
    }

    private static void displayTextOnLabel(String text, boolean fadeAway) {
        if (supressTextOnLabel) {
            return;
        }
        Label label = get().label;
        label.clearActions();
        label.getColor().a = 0f;
        label.setText(text);
        label.setWrap(false);
        float width = Math.min(label.getPrefWidth() + 8f, PromptStyle.MAX_WIDTH - 2 * PromptStyle.PAD_X);
        label.setWrap(true);
        label.setWidth(width);
        label.setHeight(label.getPrefHeight());
        label.setPosition(VIEWPORT_WIDTH / 2f - width / 2f,
                ViewportLayout.safeTop(get().stage.getViewport()) - label.getHeight() - PromptStyle.PAD_Y - 8f);

        AlphaAction alphaActionIn = new AlphaAction();
        alphaActionIn.setActor(label);
        alphaActionIn.setAlpha(1);
        alphaActionIn.setDuration(NORMAL_ACTION_DURATION);

        AlphaAction alphaActionOut = new AlphaAction();
        alphaActionOut.setActor(label);
        alphaActionOut.setAlpha(0);
        alphaActionOut.setDuration(NORMAL_ACTION_DURATION);

        if (fadeAway) {
            label.addAction(sequence(alphaActionIn, Actions.delay(NORMAL_ACTION_DURATION * 2), alphaActionOut));
        } else {
            label.addAction(sequence(alphaActionIn));
        }
    }

    public static void showButton(Button button) {
        showButton(button,
                VIEWPORT_WIDTH / 2f - button.getWidth() / 2,
                5);
    }

    public static void showButton(Button button, float posX, float posY) {
        showButton(button, posX, posY, true);
    }

    public static void showButton(Button button, float posX, float posY, boolean hide) {
        get().buttonLayer.addActor(button);
        button.getColor().a = 0f;
        button.setPosition(posX,
                posY);
        AlphaAction alphaActionIn = new AlphaAction();
        alphaActionIn.setActor(button);
        alphaActionIn.setAlpha(1);
        alphaActionIn.setDuration(NORMAL_ACTION_DURATION);

        if (hide && !hasHideOnClickListener(button)) {
            button.addListener(new HideOnClickListener(button));
        }
        button.addAction(alphaActionIn);
    }

    // Buttons are often reused and shown repeatedly; attach the hide listener only once per button.
    private static boolean hasHideOnClickListener(Button button) {
        Array<EventListener> listeners = button.getListeners();
        for (int i = 0; i < listeners.size; i++) {
            if (listeners.get(i) instanceof HideOnClickListener) {
                return true;
            }
        }
        return false;
    }

    private static final class HideOnClickListener extends ClickListener {
        private final Button button;

        HideOnClickListener(Button button) {
            this.button = button;
        }

        @Override
        public void clicked(InputEvent event, float x, float y) {
            if (button.isDisabled()) {
                return;
            }
            hideActor(button);
        }
    }

    public static void hideActor(Actor actor) {
        hideActor(actor, null);
    }

    public static void hideActor(Actor actor, Action0 onHideAction) {
        get().hideActorSubject.onNext(actor);
        actor.setTouchable(Touchable.disabled);
        actor.addAction(new FastForwardAction<>(sequence(createHideAction(actor, 1f),
                Actions.run(() -> {
                    if (onHideAction != null) {
                        onHideAction.call();
                    }
                    actor.remove();
                }))));
    }

    public static void hideActor(Actor actor, Action0 onHideAction, float durationMultiplier) {
        actor.setTouchable(Touchable.disabled);
        actor.addAction(new FastForwardAction<>(sequence(createHideAction(actor, durationMultiplier),
                Actions.run(() -> {
                    actor.remove();
                    if (onHideAction != null) {
                        onHideAction.call();
                    }
                }))));
    }

    public static void showActor(Actor actor) {
        addSmallActorToInfoStage(actor);
        actor.addAction(new FastForwardAction<>(createShowAction(actor)));
    }

    private static AlphaAction createHideAction(Actor actor, float durationMultiplier) {
        AlphaAction alphaActionOut = new AlphaAction();
        alphaActionOut.setActor(actor);
        alphaActionOut.setAlpha(0);
        alphaActionOut.setDuration(NORMAL_ACTION_DURATION* durationMultiplier);
        return alphaActionOut;
    }

    private static AlphaAction createShowAction(Actor actor) {
        actor.setColor(new Color(0xffffff00));
        AlphaAction alphaActionOut = new AlphaAction();
        alphaActionOut.setActor(actor);
        alphaActionOut.setAlpha(1f);
        alphaActionOut.setDuration(NORMAL_ACTION_DURATION);
        return alphaActionOut;
    }

    public static float getBottomHeight() {
        return get().bottomHeight;
    }

    /** Actual prompt bounds, including standalone buttons that do not reserve bottomHeight. */
    public static float getBottomPromptTop() {
        float top = 0f;
        for (Actor actor : get().buttonLayer.getChildren()) {
            if (actor instanceof Button && isPromptVisible(actor)) top = Math.max(top, actor.getTop());
        }
        for (Actor actor : get().smallActors.getChildren()) {
            if (actor instanceof LabelTable && isPromptVisible(actor)) top = Math.max(top, actor.getTop());
        }
        return Math.max(top, getCardPromptTop());
    }

    /** Only prompts belonging to the open sheet; background controls will be hidden as it opens. */
    public static float getCardPromptTop() {
        float top = 0f;
        for (Actor actor : get().bigActors.getChildren()) {
            if ((actor instanceof LabelTable || actor instanceof Button) && isPromptVisible(actor))
                top = Math.max(top, actor.getTop());
        }
        return top;
    }

    private static boolean isPromptVisible(Actor actor) {
        // Opening a sheet fades whole layers, without changing their children's visible flags.
        for (Actor ancestor = actor; ancestor != null; ancestor = ancestor.getParent()) {
            if (!ancestor.isVisible() || ancestor.getColor().a <= .01f) return false;
        }
        return true;
    }

    public static void setBottomHeight(float bottomHeight) {
        get().bottomHeight = bottomHeight;
    }


    private InvestigatorHud createInvestigatorHud() {
        InvestigatorHud hud = new InvestigatorHud();
        hud.setHeight(VIEWPORT_HEIGHT * HUD_HEIGHT_RATIO);
        hud.setPosition(0, -hud.getHeight() - hud.getHudPadding());
        return hud;
    }

    private Image createGrayBackground() {
        Image created = new Image(PromptStyle.panel());
        created.setTouchable(Touchable.disabled);
        created.setX(VIEWPORT_WIDTH / 2f - created.getWidth() / 2);
        created.setY(VIEWPORT_HEIGHT / 2f - created.getHeight() / 2);
        return created;
    }

    private Label createLabel() {
        Label.LabelStyle labelStyle = new Label.LabelStyle();
        labelStyle.font = CustomAssetManager.getBitmapFontNew(CustomAssetManager.NEW_FONT_SOURCE_SERIF_4, 40);
        labelStyle.fontColor = new Color(0x302A20ff);
        Label createdLabel = new Label("", labelStyle);
        createdLabel.setFontScale(0.5f);
        createdLabel.setAlignment(Align.center);
        createdLabel.setTouchable(Touchable.disabled);
        return createdLabel;
    }

    public static MenuButton getMenuButton() {
        return get().menuButton;
    }

    public static void reset() {
        if (instance != null) {
            instance.dispose();
        }
        instance = new InfoStage();
    }

    private void dispose() {
        removeSafeAreaListener.run();
        stage.clear();
        stage.dispose();
    }
}
