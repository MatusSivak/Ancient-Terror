package sk.sivak.eldritchhorror.core.view.components.tutorial;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Dialog;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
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
import sk.sivak.eldritchhorror.core.view.utils.UiSounds;

import java.util.Locale;

import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.NEW_FONT_SOURCE_SERIF_4;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.NEW_FONT_SPECIAL_ELITE;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.PURE_WHITE_BACKGROUND;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.RESERVE_BACKGROUND;
import static sk.sivak.eldritchhorror.core.view.utils.UiText.get;

/**
 * 1920s noir Investigator Case Briefing panel used throughout the tutorial
 * (and legacy choice prompts), with chapter progress bar, interactive voice
 * mute/replay controls, narration-synced text reveal, auto-fitted height,
 * and desktop keyboard advance (Space / Enter).
 */
public class Chalkboard extends Group {
    private static final float CARD_WIDTH = 440f;
    private static final float CARD_HEIGHT = 276f;
    static final float MIN_CARD_HEIGHT = 204f;
    static final float MAX_CARD_HEIGHT = 286f;
    private static final float PAD_X = 28f;
    private static final float PAD_BOTTOM = 22f;
    private static final float HEADER_BAND = 42f;
    private static final float HINT_BAND = 26f;
    private static final float HEADER_ICON_SIZE = 24f;
    private static final float FONT_SCALE = 0.56f;
    private static final float DIALOG_BUTTON_WIDTH = 176f;
    private static final float DIALOG_BUTTON_HEIGHT = 64f;
    private static final float FALLBACK_NARRATED_SPEED = 0.56f;
    private static final float SILENT_SPEED = 0.85f;
    private static final float NARRATION_REVEAL_RATIO = 0.94f;
    private static final float KEY_ADVANCE_GUARD_SECONDS = 0.15f;

    private static final Color DOSSIER_TINT = new Color(0.84f, 0.87f, 0.82f, 0.97f);
    private static final Color INK_CREAM = new Color(0xf2e5caff);
    private static final Color BRASS_GOLD = new Color(0xe8c477ff);
    private static final Color BRASS_MUTED = new Color(0x9a7d46ff);
    private static final Color MUTE_SLASH = new Color(0.90f, 0.42f, 0.34f, 1f);
    private static final Color SHADOW_COLOR = new Color(0.02f, 0.03f, 0.03f, 0.62f);

    private final TypingLabel textArea;
    private final Skin skin;
    private final Label headerLabel;
    private final Label continueHint;
    private final Actor voiceToggleActor;
    private final Actor replayActor;
    private final Color savedColor = new Color();
    private final GlyphLayout measureLayout = new GlyphLayout();

    private boolean visible = false;
    private PublishSubject<Object> publishSubject;
    private String lastHintKey;
    private String currentTextKey;
    private float hintPulseTime;
    private float voiceWaveTime;
    private float shownElapsed;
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

        replayActor = new Actor();
        replayActor.addListener(new ClickListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                event.stop();
                return super.touchDown(event, x, y, pointer, button);
            }

            @Override
            public void clicked(InputEvent event, float x, float y) {
                event.stop();
                UiSounds.play(UiSounds.Cue.BUTTON_CLICK);
                TutorialNarrationPlayer.replay();
            }
        });
        addActor(replayActor);

        voiceToggleActor = new Actor();
        voiceToggleActor.addListener(new ClickListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                event.stop();
                return super.touchDown(event, x, y, pointer, button);
            }

            @Override
            public void clicked(InputEvent event, float x, float y) {
                event.stop();
                UiSounds.play(UiSounds.Cue.BUTTON_CLICK);
                boolean nowMuted = TutorialNarrationPlayer.toggleMuted();
                if (!nowMuted) {
                    TutorialNarrationPlayer.replay();
                }
                updateVoiceControlVisibility();
            }
        });
        addActor(voiceToggleActor);

        resetChalkboard();

        setOrigin(Align.center);
        setScale(0f);

        addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (event.getTarget() == voiceToggleActor || event.getTarget() == replayActor) {
                    return;
                }
                handleAdvanceTap();
            }
        });
    }

    private void handleAdvanceTap() {
        if (!textArea.hasEnded()) {
            textArea.skipToTheEnd();
            return;
        }
        if (!waitOnClick || hasChoiceButtons || publishSubject == null) return;
        UiSounds.play(UiSounds.Cue.BUTTON_CLICK);
        publishSubject.onNext("XYZ");
        publishSubject.onCompleted();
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
        this.shownElapsed = 0f;
        this.currentTextKey = textKey;
        this.currentStep = TutorialProgress.forKey(textKey);
        setTouchable(Touchable.enabled);
        if (!hasChoiceButtons) {
            float targetHeight = computeHeightForBody(text, currentStep != null);
            setSize(CARD_WIDTH, targetHeight);
            setOrigin(Align.center);
        }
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

    private float computeHeightForBody(String text, boolean hasHeader) {
        if (text == null || text.isEmpty()) {
            return MIN_CARD_HEIGHT;
        }
        BitmapFont font = textArea.getStyle().font;
        float oldScaleX = font.getData().scaleX;
        float oldScaleY = font.getData().scaleY;
        try {
            font.getData().setScale(FONT_SCALE);
            measureLayout.setText(font, text, INK_CREAM, CARD_WIDTH - 2f * PAD_X, Align.left, true);
            return computePreferredHeight(measureLayout.height, hasHeader);
        } finally {
            font.getData().setScale(oldScaleX, oldScaleY);
        }
    }

    static float computePreferredHeight(float textHeight, boolean hasHeader) {
        float topReserved = hasHeader ? HEADER_BAND + 6f : 22f;
        float desired = topReserved + PAD_BOTTOM + HINT_BAND + Math.max(0f, textHeight) + 28f;
        return MathUtils.clamp(desired, MIN_CARD_HEIGHT, MAX_CARD_HEIGHT);
    }

    private boolean hasHeaderVoiceControls() {
        return currentStep != null && !hasChoiceButtons && TutorialNarrationPlayer.hasClipForKey(currentTextKey);
    }

    private void updateHeader() {
        if (currentStep == null || hasChoiceButtons) {
            headerLabel.setVisible(false);
            headerLabel.setText("");
            updateVoiceControlVisibility();
            return;
        }
        String chapterTitle = get(currentStep.titleKey);
        headerLabel.setText(currentStep.chapter + "/" + currentStep.total + " — " + chapterTitle);
        headerLabel.setVisible(true);
        updateVoiceControlVisibility();
    }

    private void updateVoiceControlVisibility() {
        boolean showControls = hasHeaderVoiceControls();
        boolean showReplay = showControls && !TutorialNarrationPlayer.isMuted();
        voiceToggleActor.setVisible(showControls);
        voiceToggleActor.setTouchable(showControls ? Touchable.enabled : Touchable.disabled);
        replayActor.setVisible(showReplay);
        replayActor.setTouchable(showReplay ? Touchable.enabled : Touchable.disabled);
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        float dt = Math.min(delta, 0.1f);
        shownElapsed += dt;
        if (TutorialNarrationPlayer.isPlaying()) {
            voiceWaveTime += dt;
        }
        updateVoiceControlVisibility();
        if (visible && !hasChoiceButtons && shownElapsed >= KEY_ADVANCE_GUARD_SECONDS
                && Gdx.input != null && getStage() != null && !hasModalDialogOpen(getStage())) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE) || Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
                handleAdvanceTap();
            }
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

    private static boolean hasModalDialogOpen(Stage stage) {
        for (Actor child : stage.getRoot().getChildren()) {
            if (child instanceof Dialog && child.isVisible()) {
                return true;
            }
        }
        return false;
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

        // Header divider, chapter progress bar, and interactive voice controls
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

            if (hasHeaderVoiceControls()) {
                drawHeaderVoiceControls(batch, white, x, y, sx, sy, alpha);
            }
        }

        batch.setColor(savedColor);
        super.draw(batch, parentAlpha);
    }

    private void drawHeaderVoiceControls(Batch batch, Texture white, float x, float y,
                                         float sx, float sy, float alpha) {
        boolean muted = TutorialNarrationPlayer.isMuted();
        boolean playing = TutorialNarrationPlayer.isPlaying();

        // Replay play-icon button (left of speaker bars, shown when unmuted)
        if (!muted) {
            float rx = x + replayActor.getX() * sx;
            float ry = y + replayActor.getY() * sy;
            float rw = replayActor.getWidth() * sx;
            float rh = replayActor.getHeight() * sy;

            batch.setColor(BRASS_MUTED.r, BRASS_MUTED.g, BRASS_MUTED.b, 0.45f * alpha);
            drawBorder(batch, white, rx + 2f * sx, ry + 3f * sy, rw - 4f * sx, rh - 6f * sy, 1f);

            batch.setColor(BRASS_GOLD.r, BRASS_GOLD.g, BRASS_GOLD.b, 0.88f * alpha);
            float triX = rx + 8f * sx;
            float triCenterY = ry + rh / 2f;
            for (int col = 0; col < 5; col++) {
                float colH = (10f - col * 2f) * sy;
                batch.draw(white, triX + col * 1.8f * sx, triCenterY - colH / 2f, 1.8f * sx, colH);
            }
        }

        // Voice toggle (equalizer bars when active/idle, slashed dim bars when muted)
        float vx = x + voiceToggleActor.getX() * sx;
        float vy = y + voiceToggleActor.getY() * sy;
        float vw = voiceToggleActor.getWidth() * sx;
        float vh = voiceToggleActor.getHeight() * sy;

        batch.setColor(BRASS_MUTED.r, BRASS_MUTED.g, BRASS_MUTED.b, (muted ? 0.30f : 0.45f) * alpha);
        drawBorder(batch, white, vx + 1f * sx, vy + 3f * sy, vw - 2f * sx, vh - 6f * sy, 1f);

        float[] idleHeights = {5f, 9f, 12f, 7f};
        float barsLeft = vx + 4f * sx;
        float barsBaseY = vy + 6f * sy;
        float barAlpha = muted ? 0.30f : (playing ? 0.94f : 0.72f);
        batch.setColor(BRASS_GOLD.r, BRASS_GOLD.g, BRASS_GOLD.b, barAlpha * alpha);
        for (int i = 0; i < 4; i++) {
            float bh;
            if (playing && !muted) {
                float wave = 0.35f + 0.65f * (0.5f + 0.5f * MathUtils.sin(voiceWaveTime * 9.5f + i * 1.4f));
                bh = (4f + 9f * wave) * sy;
            } else {
                bh = idleHeights[i] * sy;
            }
            batch.draw(white, barsLeft + i * 4.2f * sx, barsBaseY, 2.4f * sx, bh);
        }

        if (muted) {
            batch.setColor(MUTE_SLASH.r, MUTE_SLASH.g, MUTE_SLASH.b, 0.90f * alpha);
            int steps = 10;
            for (int s = 0; s < steps; s++) {
                float t = s / (float) (steps - 1);
                float px = vx + (4f + t * 14f) * sx;
                float py = vy + (17f - t * 12f) * sy;
                batch.draw(white, px, py, 2.2f * sx, 2.2f * sy);
            }
        }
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
            float duration = TutorialNarrationPlayer.isMuted()
                    ? -1f : TutorialNarrationPlayer.getClipDurationSeconds(textKey);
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
        currentTextKey = null;
        setSize(CARD_WIDTH, CARD_HEIGHT);
        setOrigin(Align.center);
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
        float rightHeaderMargin = hasHeaderVoiceControls() ? 60f : 0f;
        if (headerLabel != null) {
            headerLabel.setBounds(PAD_X, getHeight() - HEADER_BAND + 4f,
                    getWidth() - 2f * PAD_X - rightHeaderMargin, 22f);
        }
        if (voiceToggleActor != null && replayActor != null) {
            float iconY = getHeight() - HEADER_BAND + 2f;
            voiceToggleActor.setBounds(getWidth() - PAD_X - HEADER_ICON_SIZE, iconY,
                    HEADER_ICON_SIZE, HEADER_ICON_SIZE);
            replayActor.setBounds(getWidth() - PAD_X - HEADER_ICON_SIZE * 2f - 6f, iconY,
                    HEADER_ICON_SIZE, HEADER_ICON_SIZE);
        }
        if (textArea != null) {
            textArea.setPosition(PAD_X, PAD_BOTTOM + HINT_BAND);
            textArea.setSize(getWidth() - 2f * PAD_X, getHeight() - topReserved - PAD_BOTTOM - HINT_BAND);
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
