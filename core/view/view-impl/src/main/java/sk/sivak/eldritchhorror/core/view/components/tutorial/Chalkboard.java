package sk.sivak.eldritchhorror.core.view.components.tutorial;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import com.rafaskoberg.gdx.typinglabel.TypingAdapter;
import com.rafaskoberg.gdx.typinglabel.TypingConfig;
import com.rafaskoberg.gdx.typinglabel.TypingLabel;
import rx.Completable;
import rx.Single;
import rx.functions.Action;
import rx.functions.Action0;
import rx.subjects.PublishSubject;
import sk.sivak.eldritchhorror.core.constants.tracker.AnalyticsCategory;
import sk.sivak.eldritchhorror.core.constants.tracker.GoogleServicesHolder;
import sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager;
import sk.sivak.eldritchhorror.core.view.utils.ButtonUtils;

import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.NEW_FONT_SPECIAL_ELITE;
import static sk.sivak.eldritchhorror.core.view.utils.UiText.get;

public class Chalkboard extends Group {
    private static final float BACKGROUND_SCALE = 0.38f;
    private static final float FONT_SCALE = 0.55f;
    private static final float DIALOG_BUTTON_WIDTH = 176f;
    private static final float DIALOG_BUTTON_HEIGHT = 64f;
    private static final float BORDER_SIZE = 70;
    private static final int TEXTURE_WIDTH = 1007;
    private static final int TEXTURE_HEIGHT = 650;
    private Image background;
    private final TypingLabel textArea;
    private final Skin skin;
    private boolean visible = false;
    private PublishSubject<Object> publishSubject;
    private Label continueHint;
    private String lastHintKey;
    private float hintPulseTime;
    private boolean waitOnClick = true;
    private boolean hasChoiceButtons;

    public Chalkboard(Skin skin) {
        TypingConfig.INTERVAL_MULTIPLIERS_BY_CHAR.put('\n',0);
        this.skin = skin;
        CustomAssetManager.getTextureAsync("tutorial/chalkboard.jpg").subscribe(chalkboardTexture -> {
            background = new Image(chalkboardTexture);
            background.setScaling(Scaling.fit);
            background.setColor(Color.WHITE);
            background.setSize(TEXTURE_WIDTH * BACKGROUND_SCALE, TEXTURE_HEIGHT * BACKGROUND_SCALE);
            addActorAt(0, background);
        });



        Label.LabelStyle labelStyle = new Label.LabelStyle(CustomAssetManager.getBitmapFontNew(CustomAssetManager.NEW_FONT_SOURCE_SERIF_4, 44), Color.WHITE);
        textArea = new SafeTypingLabel("", labelStyle);
        textArea.getStyle().font.getData().markupEnabled = true;
        textArea.setFontScale(FONT_SCALE);
        textArea.setAlignment(Align.left, Align.center);
        textArea.setWrap(true);
        textArea.setPosition(BORDER_SIZE * BACKGROUND_SCALE, BORDER_SIZE * BACKGROUND_SCALE);

        setSize(TEXTURE_WIDTH * BACKGROUND_SCALE, TEXTURE_HEIGHT * BACKGROUND_SCALE);

        addActor(textArea);
        continueHint = new Label("", new Label.LabelStyle(
                CustomAssetManager.getBitmapFontNew(NEW_FONT_SPECIAL_ELITE, 28), new Color(1f, .84f, .48f, 1f)));
        continueHint.setFontScale(.62f);
        continueHint.setAlignment(Align.center);
        addActor(continueHint);
        resetChalkboard();

        setOrigin(Align.center);
        setScale(0);

        ButtonUtils.addClickListener(this, () -> {
            if (!textArea.hasEnded()) {
                textArea.skipToTheEnd();
                return;
            }
            if (!waitOnClick || hasChoiceButtons || publishSubject == null) return;
            publishSubject.onNext("XYZ");
            publishSubject.onCompleted();
        });
    }

    public Completable display(String text) {
        return display(text, true);
    }

    public Completable display(String text, boolean waitOnClick) {
        this.waitOnClick = waitOnClick;
        this.hintPulseTime = 0f;
        publishSubject = PublishSubject.create();
        if (visible) {
            restartTextAreaSafe(text);
        } else {
            visible = true;
            restartTextAreaSafe(text);
            clearActions();
            addAction(Actions.scaleTo(1f, 1f, 0.45f, Interpolation.swingOut));
        }
        return publishSubject.toCompletable();
    }

    public void setWaitOnClick(boolean waitOnClick) {
        this.waitOnClick = waitOnClick;
    }

    @Override public void act(float delta) {
        super.act(delta);
        continueHint.setVisible(!hasChoiceButtons);
        if (hasChoiceButtons) return;
        boolean ended = textArea.hasEnded();
        String hintKey = !ended ? "tutorial.hint.reveal"
                : waitOnClick ? "tutorial.hint.continue" : "tutorial.hint.target";
        if (!hintKey.equals(lastHintKey)) {
            lastHintKey = hintKey;
            continueHint.setText(get(hintKey));
        }
        if (ended) {
            hintPulseTime += Math.min(delta, 0.1f);
            continueHint.getColor().a = 0.68f + 0.32f * (0.5f + 0.5f * MathUtils.sin(hintPulseTime * 3.5f));
        } else {
            hintPulseTime = 0f;
            continueHint.getColor().a = 0.78f;
        }
    }

    private void restartTextAreaSafe(String text) {
        try {
            textArea.restart(text);
        } catch (Exception e) {
            GoogleServicesHolder.getAnalyticsTracker().trackInteraction(AnalyticsCategory.EXCEPTION,
                    "textArea.restart(text) - " + e.toString(), text);
            // lets ignore this
        }


    }

    public Single<Boolean> displayWithNoYesButtons(String text) {
        hasChoiceButtons = true;
        textArea.setPosition(BORDER_SIZE * BACKGROUND_SCALE, BORDER_SIZE * BACKGROUND_SCALE + 50);
        textArea.setSize(getWidth() - 2*BORDER_SIZE*BACKGROUND_SCALE, getHeight() - 2*BORDER_SIZE*BACKGROUND_SCALE - 50);
        Table buttonsTable = new Table();
        buttonsTable.align(Align.bottom);
        buttonsTable.setX(getWidth()/2f);
        buttonsTable.pad(BORDER_SIZE * BACKGROUND_SCALE);
        addActor(buttonsTable);

        PublishSubject<Boolean> selectedValue = PublishSubject.create();
        Action0 showButtons = () -> {
            if (buttonsTable.hasChildren()) return;
            TextButton noButton = createNiceButton(get("dialog.no"));
            noButton.getLabel().setColor(Color.RED);
            buttonsTable.add(noButton).padRight(10).size(DIALOG_BUTTON_WIDTH, DIALOG_BUTTON_HEIGHT);
            ButtonUtils.addClickListener(noButton, () -> {
                hide(() -> {
                    resetChalkboard();
                    buttonsTable.remove();
                    selectedValue.onNext(false);
                    selectedValue.onCompleted();
                });

            });


            TextButton yesButton = createNiceButton(get("dialog.yes"));
            buttonsTable.add(yesButton).size(DIALOG_BUTTON_WIDTH, DIALOG_BUTTON_HEIGHT);
            yesButton.getLabel().setColor(Color.GREEN);
            ButtonUtils.addClickListener(yesButton, () -> {
                hide(() -> {
                    resetChalkboard();
                    buttonsTable.remove();
                    selectedValue.onNext(true);
                    selectedValue.onCompleted();
                });
            });
        };

        textArea.setTypingListener(new TypingAdapter() {
            @Override
            public void end() {
                showButtons.call();
            }
        });
        display(text).subscribe();
        return selectedValue.toSingle();
    }

    private void resetChalkboard() {
        hasChoiceButtons = false;
        float border = BORDER_SIZE * BACKGROUND_SCALE;
        textArea.setPosition(border, border + 23);
        textArea.setSize(getWidth() - 2 * border, getHeight() - 2 * border - 23);
        if (continueHint != null) continueHint.setBounds(border, border - 3, getWidth() - 2 * border, 20);
    }

    private TextButton createNiceButton(String text) {
        TextButton niceButton = new TextButton(text, skin);
        niceButton.getLabel().setFontScale(0.58f);
        niceButton.getLabel().setStyle(new Label.LabelStyle(CustomAssetManager.getBitmapFontNew(NEW_FONT_SPECIAL_ELITE, 42), Color.WHITE));
        return niceButton;
    }

    public void hide() {
        hide(() -> {});
    }

    public void hide(Action0 onHideAction) {
        if (!visible) {
            return;
        }
        visible = false;
        clearActions();
        addAction(Actions.sequence(
                Actions.scaleTo(0f, 0f, 0.3f, Interpolation.swingIn),
                Actions.run(() -> {
                    textArea.setText("");
                    onHideAction.call();
                })
        ));
    }

    @Override
    protected void sizeChanged() {
        super.sizeChanged();
        if (background != null) {
            background.setSize(getWidth(), getHeight());
        }
        if (textArea != null) resetChalkboard();
    }

}
