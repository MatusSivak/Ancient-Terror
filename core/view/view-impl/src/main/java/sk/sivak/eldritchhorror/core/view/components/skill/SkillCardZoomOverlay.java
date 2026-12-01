package sk.sivak.eldritchhorror.core.view.components.skill;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import sk.sivak.eldritchhorror.core.constants.skill.SkillId;
import sk.sivak.eldritchhorror.core.view.components.card.CardTemplate;
import sk.sivak.eldritchhorror.core.view.draganddrop.impl.CardClickListener;
import sk.sivak.eldritchhorror.core.view.utils.SelectionPanelStyle;
import sk.sivak.eldritchhorror.core.view.utils.UiSounds;

import java.util.List;

import static com.badlogic.gdx.scenes.scene2d.actions.Actions.alpha;
import static com.badlogic.gdx.scenes.scene2d.actions.Actions.parallel;
import static com.badlogic.gdx.scenes.scene2d.actions.Actions.sequence;
import static sk.sivak.eldritchhorror.core.constants.ViewProperties.FADING_EFFECT_DURATION;
import static sk.sivak.eldritchhorror.core.constants.ViewProperties.VIEWPORT_HEIGHT;
import static sk.sivak.eldritchhorror.core.constants.ViewProperties.VIEWPORT_WIDTH;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.NEW_FONT_SOURCE_SERIF_4;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.PURE_WHITE_BACKGROUND;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.getBitmapFontNew;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.getTextureRegionDrawable;
import static sk.sivak.eldritchhorror.core.view.components.card.CardTemplate.CARD_HEIGHT;
import static sk.sivak.eldritchhorror.core.view.components.card.CardTemplate.CARD_WIDTH;

/**
 * Displays a zoomed Skill card centered on the stage with a dimmed backdrop.
 * Zooms out from and back into the skill button's icon. Clicking another skill button
 * zooms the previous card back into its icon and zooms the newly clicked skill card in.
 */
public final class SkillCardZoomOverlay extends Group {
    private static final String OVERLAY_NAME = "skill-card-zoom-overlay";
    private static final float DURATION = FADING_EFFECT_DURATION / 1.5f;
    private static final float BACKDROP_ALPHA = 0.58f;
    private static final float MIN_START_SCALE = 0.03f;
    private static final float SWIPE_THRESHOLD = 65f;
    private static final float NAV_BUTTON_SIZE = 64f;
    private static final float NAV_BUTTON_GAP = 26f;

    private final Image backdrop;
    private final Table prevButton;
    private final Table nextButton;
    private CardTemplate activeCard;
    private Actor activeSource;
    private float anchorX;
    private float anchorY;
    private float anchorScaleX;
    private float anchorScaleY;
    private float touchDownStageX;
    private boolean swiped;
    private boolean closing;

    private SkillCardZoomOverlay(SkillId skillId, Actor source) {
        setName(OVERLAY_NAME);
        setBounds(0, 0, VIEWPORT_WIDTH, VIEWPORT_HEIGHT);

        backdrop = new Image(getTextureRegionDrawable(PURE_WHITE_BACKGROUND));
        backdrop.setBounds(0, 0, VIEWPORT_WIDTH, VIEWPORT_HEIGHT);
        backdrop.setColor(0f, 0f, 0f, 0f);
        addActor(backdrop);

        backdrop.addAction(alpha(BACKDROP_ALPHA, DURATION, Interpolation.sine));

        float halfCardWidth = (CARD_WIDTH * CardClickListener.SCALE_AMOUNT) / 2f;
        float navY = (VIEWPORT_HEIGHT - NAV_BUTTON_SIZE) / 2f - 6f;
        prevButton = createNavButton("<", -1);
        prevButton.setBounds(VIEWPORT_WIDTH / 2f - halfCardWidth - NAV_BUTTON_GAP - NAV_BUTTON_SIZE, navY, NAV_BUTTON_SIZE, NAV_BUTTON_SIZE);
        nextButton = createNavButton(">", 1);
        nextButton.setBounds(VIEWPORT_WIDTH / 2f + halfCardWidth + NAV_BUTTON_GAP, navY, NAV_BUTTON_SIZE, NAV_BUTTON_SIZE);
        addActor(prevButton);
        addActor(nextButton);

        zoomIn(skillId, source);
        updateNavButtonsVisibility();

        addListener(new ClickListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                event.stop();
                touchDownStageX = event.getStageX();
                swiped = false;
                return super.touchDown(event, x, y, pointer, button);
            }

            @Override
            public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                float dx = event.getStageX() - touchDownStageX;
                if (!closing && Math.abs(dx) >= SWIPE_THRESHOLD && getSiblingButtons().size() > 1) {
                    swiped = true;
                    stepSibling(dx < 0f ? 1 : -1);
                }
                super.touchUp(event, x, y, pointer, button);
            }

            @Override
            public void clicked(InputEvent event, float x, float y) {
                event.stop();
                if (swiped) {
                    swiped = false;
                    return;
                }
                handleClick(event.getStageX(), event.getStageY());
            }
        });
    }

    private Table createNavButton(String symbol, int delta) {
        Table btn = new Table();
        btn.setBackground(SelectionPanelStyle.panel("241B16CC", "C8A96EFF", 5f, 4f));
        btn.setTouchable(Touchable.enabled);
        Label label = new Label(symbol, new Label.LabelStyle(
                getBitmapFontNew(NEW_FONT_SOURCE_SERIF_4, 40), new Color(0xf2e5caff)));
        label.setAlignment(Align.center);
        btn.add(label).center();
        btn.getColor().a = 0f;
        btn.addAction(alpha(0.9f, DURATION, Interpolation.sine));
        btn.addListener(new ClickListener() {
            @Override
            public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                event.stop();
                return super.touchDown(event, x, y, pointer, button);
            }

            @Override
            public void clicked(InputEvent event, float x, float y) {
                event.stop();
                if (!closing) {
                    UiSounds.userAction(() -> stepSibling(delta));
                }
            }
        });
        return btn;
    }

    private List<SkillButtonsTable.SkillButton> getSiblingButtons() {
        SkillButtonsTable.SkillButton current = SkillButtonsTable.findSkillButton(activeSource);
        if (current == null || current.getOwnerTable() == null) {
            return java.util.Collections.emptyList();
        }
        return current.getOwnerTable().getButtons();
    }

    private void updateNavButtonsVisibility() {
        boolean visible = !closing && getSiblingButtons().size() > 1;
        prevButton.setVisible(visible);
        nextButton.setVisible(visible);
        if (visible) {
            prevButton.toFront();
            nextButton.toFront();
        }
    }

    private void stepSibling(int delta) {
        List<SkillButtonsTable.SkillButton> siblings = getSiblingButtons();
        if (siblings.size() <= 1) {
            return;
        }
        int currentIndex = -1;
        for (int i = 0; i < siblings.size(); i++) {
            if (siblings.get(i).getIconActor() == activeSource) {
                currentIndex = i;
                break;
            }
        }
        if (currentIndex < 0) {
            return;
        }
        int nextIndex = (currentIndex + delta + siblings.size()) % siblings.size();
        SkillButtonsTable.SkillButton next = siblings.get(nextIndex);
        switchTo(next.getSkillId(), next.getIconActor());
    }

    private void handleClick(float stageX, float stageY) {
        if (closing) {
            return;
        }
        if (isInsideActiveCard(stageX, stageY)) {
            dismiss(true);
            return;
        }
        SkillButtonsTable.SkillButton otherButton = findSkillButtonUnderneath(stageX, stageY);
        if (otherButton != null && otherButton.getIconActor() != activeSource) {
            switchTo(otherButton.getSkillId(), otherButton.getIconActor());
            return;
        }
        dismiss(true);
    }

    private boolean isInsideActiveCard(float stageX, float stageY) {
        if (activeCard == null) {
            return false;
        }
        Vector2 local = activeCard.stageToLocalCoordinates(new Vector2(stageX, stageY));
        return local.x >= 0f && local.x <= CARD_WIDTH && local.y >= 0f && local.y <= CARD_HEIGHT;
    }

    private SkillButtonsTable.SkillButton findSkillButtonUnderneath(float stageX, float stageY) {
        Stage stage = getStage();
        if (stage == null) {
            return null;
        }
        Touchable previous = getTouchable();
        setTouchable(Touchable.disabled);
        try {
            Actor hit = stage.hit(stageX, stageY, true);
            return SkillButtonsTable.findSkillButton(hit);
        } finally {
            setTouchable(previous);
        }
    }

    private void zoomIn(SkillId skillId, Actor source) {
        this.activeSource = source;
        CardTemplate card = CardTemplate.buildCard(new SkillInfo(skillId));
        float originX = CARD_WIDTH / 2f;
        float originY = CARD_HEIGHT / 2f;
        card.setOrigin(originX, originY);

        float[] anchor = computeAnchor(source);
        this.anchorX = anchor[0];
        this.anchorY = anchor[1];
        this.anchorScaleX = anchor[2];
        this.anchorScaleY = anchor[3];

        float targetX = VIEWPORT_WIDTH / 2f - originX;
        float targetY = VIEWPORT_HEIGHT / 2f - originY - 6f;

        card.setScale(anchorScaleX, anchorScaleY);
        card.setPosition(anchorX, anchorY);
        addActor(card);
        this.activeCard = card;

        UiSounds.play(UiSounds.cardOpenCue(card));

        card.addAction(parallel(
                Actions.scaleTo(CardClickListener.SCALE_AMOUNT, CardClickListener.SCALE_AMOUNT, DURATION, Interpolation.sine),
                Actions.moveTo(targetX, targetY, DURATION, Interpolation.sine)
        ));
    }

    private void switchTo(SkillId nextSkillId, Actor nextSource) {
        zoomOutCard(activeCard, activeSource, anchorX, anchorY, anchorScaleX, anchorScaleY, null);
        zoomIn(nextSkillId, nextSource);
        updateNavButtonsVisibility();
    }

    private static void zoomOutCard(CardTemplate card, Actor source,
                                    float fallbackX, float fallbackY,
                                    float fallbackScaleX, float fallbackScaleY,
                                    Runnable afterRemoved) {
        if (card == null) {
            if (afterRemoved != null) {
                afterRemoved.run();
            }
            return;
        }
        float endX = fallbackX;
        float endY = fallbackY;
        float endScaleX = fallbackScaleX;
        float endScaleY = fallbackScaleY;
        if (source != null && source.getStage() != null) {
            float[] currentAnchor = computeAnchor(source);
            endX = currentAnchor[0];
            endY = currentAnchor[1];
            endScaleX = currentAnchor[2];
            endScaleY = currentAnchor[3];
        }
        card.setTouchable(Touchable.disabled);
        card.clearActions();
        card.addAction(sequence(
                parallel(
                        Actions.scaleTo(endScaleX, endScaleY, DURATION, Interpolation.sine),
                        Actions.moveTo(endX, endY, DURATION, Interpolation.sine),
                        alpha(0f, DURATION, Interpolation.sine)
                ),
                Actions.run(() -> {
                    card.remove();
                    if (afterRemoved != null) {
                        afterRemoved.run();
                    }
                })
        ));
    }

    private static float[] computeAnchor(Actor source) {
        float originX = CARD_WIDTH / 2f;
        float originY = CARD_HEIGHT / 2f;
        if (source == null || source.getStage() == null) {
            return new float[]{
                    VIEWPORT_WIDTH / 2f - originX,
                    VIEWPORT_HEIGHT / 2f - originY,
                    0.12f,
                    0.12f
            };
        }
        Vector2 bottomLeft = source.localToStageCoordinates(new Vector2(0f, 0f));
        Vector2 topRight = source.localToStageCoordinates(new Vector2(source.getWidth(), source.getHeight()));
        float centerX = (bottomLeft.x + topRight.x) / 2f;
        float centerY = (bottomLeft.y + topRight.y) / 2f;
        float width = Math.abs(topRight.x - bottomLeft.x);
        float height = Math.abs(topRight.y - bottomLeft.y);
        float scaleX = width > 0f ? Math.max(MIN_START_SCALE, width / CARD_WIDTH) : 0.06f;
        float scaleY = height > 0f ? Math.max(MIN_START_SCALE, height / CARD_HEIGHT) : 0.06f;
        return new float[]{
                centerX - originX,
                centerY - originY,
                scaleX,
                scaleY
        };
    }

    public static void show(Stage stage, SkillId skillId, Actor source) {
        if (stage == null || skillId == null) {
            return;
        }
        SkillCardZoomOverlay existing = find(stage);
        if (existing != null && !existing.closing) {
            if (existing.activeSource == source) {
                existing.dismiss(true);
            } else {
                existing.switchTo(skillId, source);
            }
            return;
        }
        dismissIfOpen(stage);
        stage.addActor(new SkillCardZoomOverlay(skillId, source));
    }

    public static boolean isOpen(Stage stage) {
        return find(stage) != null;
    }

    public static boolean dismissIfOpen(Stage stage) {
        SkillCardZoomOverlay overlay = find(stage);
        if (overlay != null) {
            overlay.dismiss(false);
            return true;
        }
        return false;
    }

    private static SkillCardZoomOverlay find(Stage stage) {
        if (stage == null) {
            return null;
        }
        Actor actor = stage.getRoot().findActor(OVERLAY_NAME);
        return actor instanceof SkillCardZoomOverlay ? (SkillCardZoomOverlay) actor : null;
    }

    private void dismiss(boolean animated) {
        if (closing) {
            return;
        }
        closing = true;
        setTouchable(Touchable.disabled);
        setName(null);
        if (!animated) {
            remove();
            return;
        }
        UiSounds.play(UiSounds.Cue.CARD_CLOSE);
        prevButton.clearActions();
        prevButton.addAction(alpha(0f, DURATION, Interpolation.sine));
        nextButton.clearActions();
        nextButton.addAction(alpha(0f, DURATION, Interpolation.sine));
        backdrop.clearActions();
        backdrop.addAction(alpha(0f, DURATION, Interpolation.sine));
        zoomOutCard(activeCard, activeSource, anchorX, anchorY, anchorScaleX, anchorScaleY, this::remove);
    }
}
