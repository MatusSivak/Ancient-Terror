package sk.sivak.eldritchhorror.core.view.components.tutorial;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import rx.Completable;
import rx.subjects.AsyncSubject;
import sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager;
import sk.sivak.eldritchhorror.core.view.game.InfoStage;
import sk.sivak.eldritchhorror.core.view.utils.ButtonUtils;
import sk.sivak.eldritchhorror.core.view.utils.SoundPlayer;
import sk.sivak.eldritchhorror.core.view.utils.ViewportLayout;

import static sk.sivak.eldritchhorror.core.constants.ViewProperties.VIEWPORT_HEIGHT;
import static sk.sivak.eldritchhorror.core.constants.ViewProperties.VIEWPORT_WIDTH;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.*;
import static sk.sivak.eldritchhorror.core.view.utils.UiText.get;

/** Illustrated defeat sheet shared by Ancient Ones, separate from tutorial chalkboards. */
public class AncientOneEndingDialog extends Group {
    private final String soundPath;
    private static final Color INK = Color.valueOf("30251F");
    private static final Color RED_INK = Color.valueOf("792C2D");
    private static final Color BRONZE = Color.valueOf("88704D");
    private static final float CARD_WIDTH = 780;
    private static final float CARD_HEIGHT = 480;
    private Music openingSound;
    private final AsyncSubject<Void> dismissed = AsyncSubject.create();

    public static boolean isEndingTextKey(String textKey) {
        return AzathothEndingDialog.TEXT_KEY.equals(textKey)
                || YigEndingDialog.TEXT_KEY.equals(textKey)
                || CthulhuEndingDialog.TEXT_KEY.equals(textKey)
                || ShubNiggurathEndingDialog.TEXT_KEY.equals(textKey)
                || YogSothothEndingDialog.TEXT_KEY.equals(textKey);
    }

    public static AncientOneEndingDialog createForTextKey(String textKey) {
        if (AzathothEndingDialog.TEXT_KEY.equals(textKey)) {
            return new AzathothEndingDialog();
        }
        if (YigEndingDialog.TEXT_KEY.equals(textKey)) {
            return new YigEndingDialog();
        }
        if (CthulhuEndingDialog.TEXT_KEY.equals(textKey)) {
            return new CthulhuEndingDialog();
        }
        if (ShubNiggurathEndingDialog.TEXT_KEY.equals(textKey)) {
            return new ShubNiggurathEndingDialog();
        }
        if (YogSothothEndingDialog.TEXT_KEY.equals(textKey)) {
            return new YogSothothEndingDialog();
        }
        return null;
    }

    protected AncientOneEndingDialog(String name, String textKey, String prefix, String artPath, String soundPath) {
        this.soundPath = soundPath;
        ViewportLayout.fillViewport(this, InfoStage.getStageSafe().getViewport());
        setTouchable(Touchable.enabled);

        Image dimmer = solid(Color.valueOf("09080DDD"));
        dimmer.setSize(getWidth(), getHeight());
        addActor(dimmer);

        Group card = new Group();
        card.setBounds((getWidth() - CARD_WIDTH) / 2, (getHeight() - CARD_HEIGHT) / 2,
                CARD_WIDTH, CARD_HEIGHT);
        addActor(card);
        Image background = new Image(CustomAssetManager.getTexture(ANCIENT_ONE_DIALOG_BACKGROUND));
        background.setSize(CARD_WIDTH, CARD_HEIGHT);
        card.addActor(background);

        label(card, name, NEW_FONT_SPECIAL_ELITE, 32, INK, 40, 408, 700, 52, Align.center);
        label(card, get(prefix + ".ending.subtitle"), NEW_FONT_SPECIAL_ELITE, 14, RED_INK,
                40, 393, 700, 22, Align.center);
        line(card, 40, 382, 700);

        Image frame = solid(BRONZE);
        frame.setBounds(39, 125, 344, 232);
        card.addActor(frame);
        Image art = new Image(CustomAssetManager.getTexture(artPath));
        art.setScaling(Scaling.fit);
        art.setBounds(41, 127, 340, 228);
        card.addActor(art);

        label(card, get(prefix + ".ending.title"), NEW_FONT_SPECIAL_ELITE, 23, RED_INK,
                408, 298, 332, 74, Align.topLeft);
        Label story = label(card, get(textKey), NEW_FONT_SPECIAL_ELITE, 18, INK,
                408, 91, 332, 224, Align.topLeft);
        // Keep the localized story within its panel even if font metrics change.
        while (story.getPrefHeight() > story.getHeight() && story.getFontScaleY() > 0.8f) {
            story.setFontScale(story.getFontScaleY() - 0.025f);
        }

        line(card, 40, 73, 700);
        label(card, get(prefix + ".ending.defeat"), NEW_FONT_SPECIAL_ELITE, 18, RED_INK,
                80, 24, 395, 40, Align.left);

        TextureRegionDrawable white = getTextureRegionDrawable(PURE_WHITE_BACKGROUND);
        TextButton.TextButtonStyle style = new TextButton.TextButtonStyle();
        style.font = getBitmapFontNew(NEW_FONT_SPECIAL_ELITE, 18);
        style.fontColor = Color.valueOf("F4E5CA");
        style.up = white.tint(RED_INK);
        style.over = white.tint(Color.valueOf("953B3C"));
        style.down = white.tint(Color.valueOf("542022"));
        TextButton continueButton = new TextButton(get(prefix + ".ending.continue"), style);
        continueButton.setBounds(500, 25, 170, 40);
        card.addActor(continueButton);
        ButtonUtils.addClickListener(continueButton, () -> {
            continueButton.setTouchable(Touchable.disabled);
            remove();
            dismissed.onCompleted();
        });

        getColor().a = 0;
        addAction(Actions.parallel(Actions.fadeIn(0.6f), Actions.run(this::playOpeningSound)));
    }

    private void playOpeningSound() {
        if (Gdx.audio == null) return;
        float sfxVolume = SoundPlayer.getSfxVolume();
        if (sfxVolume <= 0f) return;
        try {
            // Music is prepared before play on Android. SoundPool can still be
            // loading a newly created Sound when its first play is requested.
            openingSound = Gdx.audio.newMusic(Gdx.files.internal(soundPath));
            openingSound.setLooping(false);
            openingSound.setVolume(sfxVolume);
            openingSound.play();
        } catch (RuntimeException failure) {
            // A missing audio device must not block the end-of-game controls.
            Gdx.app.error("AncientOneEndingDialog", "Could not play ending sound", failure);
        }
    }

    @Override
    public boolean remove() {
        clearActions();
        if (openingSound != null) {
            openingSound.stop();
            openingSound.dispose();
            openingSound = null;
        }
        return super.remove();
    }

    public Completable awaitDismissal() {
        return dismissed.toCompletable();
    }

    private static Label label(Group parent, String text, String font, int size, Color color,
                               float x, float y, float width, float height, int alignment) {
        Label label = new Label(text, new Label.LabelStyle(getBitmapFontNew(font, size), color));
        label.setWrap(true);
        label.setAlignment(alignment);
        label.setBounds(x, y, width, height);
        parent.addActor(label);
        return label;
    }

    private static Image solid(Color color) {
        Image image = new Image(getTextureRegionDrawable(PURE_WHITE_BACKGROUND));
        image.setColor(color);
        return image;
    }

    private static void line(Group card, float x, float y, float width) {
        Image line = solid(BRONZE);
        line.setBounds(x, y, width, 1);
        card.addActor(line);
    }
}
