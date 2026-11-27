package sk.sivak.eldritchhorror.core.view.components.tutorial;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.utils.Align;
import com.rafaskoberg.gdx.typinglabel.TypingAdapter;
import com.rafaskoberg.gdx.typinglabel.TypingConfig;
import com.rafaskoberg.gdx.typinglabel.TypingLabel;
import rx.Completable;
import rx.Single;
import rx.functions.Action0;
import rx.subjects.PublishSubject;
import sk.sivak.eldritchhorror.core.constants.tracker.AnalyticsCategory;
import sk.sivak.eldritchhorror.core.constants.tracker.GoogleServicesHolder;
import sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager;
import sk.sivak.eldritchhorror.core.view.utils.AncientTerrorMenuStyles;
import sk.sivak.eldritchhorror.core.view.utils.ButtonUtils;

import java.util.Locale;

import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.NEW_FONT_SOURCE_SERIF_4;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.NEW_FONT_SPECIAL_ELITE;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.PURE_WHITE_BACKGROUND;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.RESERVE_BACKGROUND;
import static sk.sivak.eldritchhorror.core.view.utils.UiText.get;

/**
 * 1920s noir Investigator Case Briefing panel used throughout the tutorial
 * (and legacy choice prompts), with chapter progress bar, speaking indicator,
 * and narration-synced text reveal speed.
 */
public class Chalkboard extends Group {
    private static final float CARD_WIDTH = 440f;
    private static final float CARD_HEIGHT = 276f;
    private static final float PAD_X = 28f;
    private static final float PAD_BOTTOM = 22f;
    private static final float HEADER_BAND = 42f;
    private static final float FONT_SCALE = 0.56f;
    private static final float DIALOG_BUTTON_WIDTH = 176f;
    private static final float DIALOG_BUTTON_HEIGHT = 64f;
    private static final float FALLBACK_NARRATED_SPEED = 0.56f;
    private static final float SILENT_SPEED = 0.85f;
    private static final float NARRATION_REVEAL_RATIO = 0.94f;

    private static final Color DOSSIER_TINT = new Color(0.84f, 0.87f, 0.82f, 0.97f);
    private static final Color INK_CREAM = new Color(0xf2e5caff);
    private static final Color BRASS_GOLD = new Color(0xe8c477ff);
    private static final Color BRASS_MUTED = new Color(0x9a7d46ff);
    private static final Color SHADOW_COLOR = new Color(0.02f, 0.03f, 0.03f, 0.62f);

    private final TypingLabel textArea;
    private final Skin skin;
    private final Label headerLabel;
    private final Label continueHint;
    private final Color savedColor = new Color();

    private boolean visible = false;
    private PublishSubject<Object> publishSubject;
    private String lastHintKey;
    private float hintPulseTime;
    private float voiceWaveTime;
    private boolean waitOnClick = true;
    private boolean hasChoiceButtons;
    private TutorialProgress.Step currentStep;

    public Chalkboard(Skin skin) {
        TypingConfig.INTERVAL_MULTIPLIERS_BY_CHAR.put('\n', 0f);
        this.skin = skin;

        setSize(CARD_WIDTH, CARD_HEIGHT);

        headerLabel = new Label("", new Label.LabelStyle(
                CustomAssetManager.getBitmapFontNew(NEW_FONT_SPECIAL_ELITE, 28), BRASS_GOLD));
        headerLabel.setFontScale(0.56f);
        headerLabel.setAlignment(Align.left);
        addActor(headerLabel);

        Label.LabelStyle labelStyle = new Label.LabelStyle(
                CustomAssetManager.getBitmapFontNew(NEW_FONT_SOURCE_SERIF_4, 44), INK_CREAM);
        textArea = new SafeTypingLabel("", labelStyle);
        textArea.getStyle().font.getData().markupEnabled = true;
        textArea.setFontScale(FONT_SCALE);
        textArea.setAlignment(Align.left, Align.center);
        textArea.setWrap(true);
        addActor(textArea);

        continueHint = new Label("", new Label.LabelStyle(
                CustomAssetManager.getBitmapFontNew(NEW_FONT_SPECIAL_ELITE, 28), BRASS_GOLD));
        continueHint.setFontScale(0.60f);
        continueHint.setAlignment(Align.center);
        addActor(continueHint);

        resetChalkboard();

        setOrigin(Align.center);
        setScale(0f);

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
        return display(text, true, null);
    }

    public Completable display(String text, boolean waitOnClick) {
        return display(text, waitOnClick, null);
    }

    public Completable display(String text, boolean waitOnClick, String textKey) {
        this.waitOnClick = waitOnClick;
        this.hintPulseTime = 0f;
        this.currentStep = TutorialProgress.forKey(textKey);
        setTouchable(Touchable.enabled);
        updateHeader();
        layoutContent();
        publishSubject = PublishSubject.create();
        if (visible) {
            restartTextAreaSafe(text, textKey);
        } else {
            visible = true;
            restartTextAreaSafe(text, textKey);
            clearActions();
            addAction(Actions.scaleTo(1f, 1f, 0.38f, Interpolation.swingOut));
        }
        return publishSubject.toCompletable();
    }

    public void setWaitOnClick(boolean waitOnClick) {
        this.waitOnClick = waitOnClick;
    }

    private void updateHeader() {
        if (currentStep == null || hasChoiceButtons) {
            headerLabel.setVisible(false);
            headerLabel.setText("");
            return;
        }
        String chapterTitle = get(currentStep.titleKey);
        headerLabel.setText(currentStep.chapter + "/" + currentStep.total + " — " + chapterTitle);
        headerLabel.setVisible(true);
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        float dt = Math.min(delta, 0.1f);
        if (TutorialNarrationPlayer.isPlaying()) {
            voiceWaveTime += dt;
        }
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
            hintPulseTime += dt;
            continueHint.getColor().a = 0.68f + 0.32f * (0.5f + 0.5f * MathUtils.sin(hintPulseTime * 3.5f));
        } else {
            hintPulseTime = 0f;
            continueHint.getColor().a = 0.78f;
        }
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        float sx = getScaleX();
        float sy = getScaleY();
        if (sx <= 0.001f || sy <= 0.001f) {
            return;
        }
        float alpha = getColor().a * parentAlpha;
        float w = getWidth() * sx;
        float h = getHeight() * sy;
        float x = getX() + getOriginX() * (1f - sx);
        float y = getY() + getOriginY() * (1f - sy);

        savedColor.set(batch.getColor());
        Texture white = CustomAssetManager.getTexture(PURE_WHITE_BACKGROUND);
        TextureRegion bg = CustomAssetManager.getTextureRegion(RESERVE_BACKGROUND);

        // Drop shadow
        batch.setColor(SHADOW_COLOR.r, SHADOW_COLOR.g, SHADOW_COLOR.b, SHADOW_COLOR.a * alpha);
        batch.draw(white, x + 5f, y - 6f, w, h);

        // Dark green 1920s dossier felt/paper background
        if (bg != null) {
            batch.setColor(DOSSIER_TINT.r, DOSSIER_TINT.g, DOSSIER_TINT.b, DOSSIER_TINT.a * alpha);
            batch.draw(bg, x, y, w, h);
        } else {
            batch.setColor(0.08f, 0.12f, 0.10f, 0.96f * alpha);
            batch.draw(white, x, y, w, h);
        }

        // Subtle dark scrim inside so cream serif text stays ultra-legible
        batch.setColor(0.03f, 0.05f, 0.04f, 0.36f * alpha);
        batch.draw(white, x + 8f * sx, y + 8f * sy, w - 16f * sx, h - 16f * sy);

        // Outer antique brass frame + inner hairline rule
        batch.setColor(BRASS_GOLD.r, BRASS_GOLD.g, BRASS_GOLD.b, 0.88f * alpha);
        drawBorder(batch, white, x, y, w, h, Math.max(1.5f, 2f * sx));
        batch.setColor(BRASS_MUTED.r, BRASS_MUTED.g, BRASS_MUTED.b, 0.55f * alpha);
        float inset = 7f * sx;
        drawBorder(batch, white, x + inset, y + inset, w - inset * 2f, h - inset * 2f, 1f);

        // Corner brass accents
        drawCornerAccents(batch, white, x, y, w, h, 14f * sx, Math.max(2f, 3f * sx), alpha);

        // Header divider & chapter progress bar
        if (currentStep != null && !hasChoiceButtons) {
            float barX = x + inset + 2f;
            float barW = w - (inset + 2f) * 2f;
            float barH = Math.max(2.5f, 3.5f * sy);
            float barY = y + h - inset - barH - 2f;

            batch.setColor(BRASS_MUTED.r, BRASS_MUTED.g, BRASS_MUTED.b, 0.32f * alpha);
            batch.draw(white, barX, barY, barW, barH);
            batch.setColor(BRASS_GOLD.r, BRASS_GOLD.g, BRASS_GOLD.b, 0.95f * alpha);
            batch.draw(white, barX, barY, barW * currentStep.fraction(), barH);

            float ruleY = y + h - HEADER_BAND * sy;
            batch.setColor(BRASS_MUTED.r, BRASS_MUTED.g, BRASS_MUTED.b, 0.50f * alpha);
            batch.draw(white, x + PAD_X * sx, ruleY, w - PAD_X * 2f * sx, 1f);

            // Subtle animated voice bars while narrator speaks
            if (TutorialNarrationPlayer.isPlaying()) {
                float baseRight = x + w - PAD_X * sx - 18f * sx;
                float baseY = ruleY + 8f * sy;
                batch.setColor(BRASS_GOLD.r, BRASS_GOLD.g, BRASS_GOLD.b, 0.92f * alpha);
                for (int i = 0; i < 4; i++) {
                    float wave = 0.35f + 0.65f * (0.5f + 0.5f * MathUtils.sin(voiceWaveTime * 9.5f + i * 1.4f));
                    float bh = (4f + 10f * wave) * sy;
                    batch.draw(white, baseRight + i * 5f * sx, baseY, 2.8f * sx, bh);
                }
            }
        }

        batch.setColor(savedColor);
        super.draw(batch, parentAlpha);
    }

    private void drawBorder(Batch batch, Texture white, float x, float y, float w, float h, float t) {
        batch.draw(white, x, y, w, t);
        batch.draw(white, x, y + h - t, w, t);
        batch.draw(white, x, y, t, h);
        batch.draw(white, x + w - t, y, t, h);
    }

    private void drawCornerAccents(Batch batch, Texture white, float x, float y, float w, float h,
                                   float len, float t, float alpha) {
        batch.setColor(BRASS_GOLD.r, BRASS_GOLD.g, BRASS_GOLD.b, 0.95f * alpha);
        // Bottom-left
        batch.draw(white, x, y, len, t);
        batch.draw(white, x, y, t, len);
        // Bottom-right
        batch.draw(white, x + w - len, y, len, t);
        batch.draw(white, x + w - t, y, t, len);
        // Top-left
        batch.draw(white, x, y + h - t, len, t);
        batch.draw(white, x, y + h - len, t, len);
        // Top-right
        batch.draw(white, x + w - len, y + h - t, len, t);
        batch.draw(white, x + w - t, y + h - len, t, len);
    }

    private void restartTextAreaSafe(String text, String textKey) {
        try {
            String body = text == null ? "" : text;
            if (body.isEmpty()) {
                textArea.restart("");
                return;
            }
            float duration = TutorialNarrationPlayer.getClipDurationSeconds(textKey);
            float speed = computeSpeedModifier(body, duration, TutorialNarrationPlayer.isPlaying());
            String prefix = String.format(Locale.ROOT, "{SPEED=%.3f}", speed);
            textArea.restart(prefix + body);
        } catch (Exception e) {
            GoogleServicesHolder.getAnalyticsTracker().trackInteraction(AnalyticsCategory.EXCEPTION,
                    "textArea.restart(text) - " + e.toString(), text);
        }
    }

    /**
     * Computes a {@code TypingLabel} {@code {SPEED=...}} multiplier so text reveal tracks the
     * spoken narration clip duration (finishing right as the final word lands).
     */
    static float computeSpeedModifier(String body, float clipDurationSeconds, boolean narrationActive) {
        if (clipDurationSeconds > 0f && body != null && !body.isEmpty()) {
            float units = 0f;
            for (int i = 0; i < body.length(); i++) {
                char c = body.charAt(i);
                if (c == '\n') continue;
                units += TypingConfig.INTERVAL_MULTIPLIERS_BY_CHAR.get(c, 1f);
            }
            if (units > 0f) {
                float targetSeconds = Math.max(0.5f, clipDurationSeconds * NARRATION_REVEAL_RATIO);
                float defaultDuration = units * TypingConfig.DEFAULT_SPEED_PER_CHAR;
                return MathUtils.clamp(defaultDuration / targetSeconds, 0.25f, 1.10f);
            }
        }
        return narrationActive ? FALLBACK_NARRATED_SPEED : SILENT_SPEED;
    }

    public Single<Boolean> displayWithNoYesButtons(String text) {
        hasChoiceButtons = true;
        currentStep = null;
        updateHeader();
        textArea.setPosition(PAD_X, PAD_BOTTOM + 64f);
        textArea.setSize(getWidth() - 2f * PAD_X, getHeight() - PAD_BOTTOM - 86f);
        Table buttonsTable = new Table();
        buttonsTable.align(Align.bottom);
        buttonsTable.setX(getWidth() / 2f);
        buttonsTable.pad(PAD_BOTTOM);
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
        display(text, true, null).subscribe();
        return selectedValue.toSingle();
    }

    private void resetChalkboard() {
        hasChoiceButtons = false;
        layoutContent();
    }

    private void layoutContent() {
        if (hasChoiceButtons) {
            return;
        }
        float topReserved = currentStep != null ? HEADER_BAND + 6f : 22f;
        float hintBand = 26f;
        if (headerLabel != null) {
            headerLabel.setBounds(PAD_X, getHeight() - HEADER_BAND + 4f, getWidth() - 2f * PAD_X - 28f, 22f);
        }
        if (textArea != null) {
            textArea.setPosition(PAD_X, PAD_BOTTOM + hintBand);
            textArea.setSize(getWidth() - 2f * PAD_X, getHeight() - topReserved - PAD_BOTTOM - hintBand);
        }
        if (continueHint != null) {
            continueHint.setBounds(PAD_X, PAD_BOTTOM - 4f, getWidth() - 2f * PAD_X, 22f);
        }
    }

    private TextButton createNiceButton(String text) {
        TextButton button = new TextButton(text, AncientTerrorMenuStyles.button());
        AncientTerrorMenuStyles.makeMomentary(button);
        AncientTerrorMenuStyles.addFocusHighlight(button);
        button.getLabel().setFontScale(0.42f);
        return button;
    }

    public void hide() {
        hide(() -> {});
    }

    public void hide(Action0 onHideAction) {
        if (!visible) {
            return;
        }
        visible = false;
        setTouchable(Touchable.disabled);
        clearActions();
        addAction(Actions.sequence(
                Actions.scaleTo(0f, 0f, 0.28f, Interpolation.swingIn),
                Actions.run(() -> {
                    textArea.setText("");
                    onHideAction.call();
                })
        ));
    }

    @Override
    protected void sizeChanged() {
        super.sizeChanged();
        layoutContent();
    }
}
