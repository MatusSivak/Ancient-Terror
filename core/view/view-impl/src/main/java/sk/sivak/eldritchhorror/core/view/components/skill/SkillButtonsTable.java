package sk.sivak.eldritchhorror.core.view.components.skill;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Align;
import sk.sivak.eldritchhorror.core.constants.skill.SkillId;
import sk.sivak.eldritchhorror.core.constants.skill.SkillTrait;
import sk.sivak.eldritchhorror.core.view.components.card.CardTemplate;
import sk.sivak.eldritchhorror.core.view.utils.SelectionPanelStyle;
import sk.sivak.eldritchhorror.core.view.utils.MarkupText;
import sk.sivak.eldritchhorror.core.view.utils.UiSounds;

import java.util.Collections;
import java.util.List;

import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.NEW_FONT_SOURCE_SERIF_4;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.PURE_WHITE_BACKGROUND;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.getBitmapFontNew;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.getTexture;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.getTextureAsync;
import static sk.sivak.eldritchhorror.core.view.utils.UiText.get;

/**
 * Displays an investigator's owned skills as clickable banner buttons showing the skill's
 * title and trait, or just its rules in the investigator sheet, over cropped card artwork.
 * Clicking any button opens the full zoomed Skill card.
 */
public class SkillButtonsTable extends Table {

    private static final Color NAME_INK = new Color(0xf7ecd4ff);
    private static final Color ACTION_TRAIT_COLOR = new Color(0xf4baaaff);
    private static final Color ABILITY_TRAIT_COLOR = new Color(0xb4d6f2ff);
    private static final Color ACTION_ACCENT = new Color(0xc95d4bff);
    private static final Color ABILITY_ACCENT = new Color(0x6098ccff);
    private static final Color ACTION_SCRIM = new Color(0x220e0cc2);
    private static final Color ABILITY_SCRIM = new Color(0x0d1824c2);
    private static final Color ACTION_SCRIM_PRESSED = new Color(0x361814a8);
    private static final Color ABILITY_SCRIM_PRESSED = new Color(0x162a3ea8);

    private final int columns;
    private final float buttonWidth;
    private final float buttonHeight;
    private final float nameFontSize;
    private final float traitFontSize;
    private final boolean assignTutorialNames;
    private final boolean showDescriptions;
    private final java.util.List<SkillButton> buttons = new java.util.ArrayList<>();

    public SkillButtonsTable(int columns, float buttonHeight, float nameFontSize, float traitFontSize, boolean assignTutorialNames) {
        this(columns, 0f, buttonHeight, nameFontSize, traitFontSize, assignTutorialNames);
    }

    public SkillButtonsTable(int columns, float buttonWidth, float buttonHeight, float nameFontSize, float traitFontSize, boolean assignTutorialNames) {
        this(columns, buttonWidth, buttonHeight, nameFontSize, traitFontSize, assignTutorialNames, false);
    }

    public SkillButtonsTable(int columns, float buttonWidth, float buttonHeight, float nameFontSize, float traitFontSize,
                             boolean assignTutorialNames, boolean showDescriptions) {
        this.columns = Math.max(1, columns);
        this.buttonWidth = buttonWidth;
        this.buttonHeight = buttonHeight;
        this.nameFontSize = nameFontSize;
        this.traitFontSize = traitFontSize;
        this.assignTutorialNames = assignTutorialNames;
        this.showDescriptions = showDescriptions;
        top().left();
    }

    public void init(List<SkillId> skills) {
        clear();
        buttons.clear();
        List<SkillId> safeSkills = skills == null ? Collections.emptyList() : skills;
        if (safeSkills.isEmpty()) {
            return;
        }
        boolean assignedActionTutorial = false;
        boolean assignedAbilityTutorial = false;

        int col = 0;
        for (int i = 0; i < safeSkills.size(); i++) {
            SkillId skillId = safeSkills.get(i);
            if (skillId == null) {
                continue;
            }
            SkillButton button = new SkillButton(this, skillId, buttonHeight, nameFontSize, traitFontSize);
            buttons.add(button);
            if (assignTutorialNames) {
                if (skillId.getTrait() == SkillTrait.ACTION && !assignedActionTutorial) {
                    button.setName("tutorial.investigator.action");
                    assignedActionTutorial = true;
                } else if (skillId.getTrait() == SkillTrait.ABILITY && !assignedAbilityTutorial) {
                    button.setName("tutorial.investigator.ability");
                    assignedAbilityTutorial = true;
                }
            }
            boolean lastInRow = (col == columns - 1) || (i == safeSkills.size() - 1);
            boolean lastRow = (i / columns) == ((safeSkills.size() - 1) / columns);
            if (buttonWidth > 0f) {
                add(button)
                        .width(buttonWidth)
                        .minHeight(buttonHeight)
                        .padRight(lastInRow ? 0f : 8f)
                        .padBottom(lastRow ? 0f : 8f);
            } else {
                add(button)
                        .growX()
                        .uniformX()
                        .minWidth(0)
                        .minHeight(buttonHeight)
                        .padRight(lastInRow ? 0f : 8f)
                        .padBottom(lastRow ? 0f : 8f);
            }
            col++;
            if (col >= columns) {
                col = 0;
                row();
            }
        }
        if (buttonWidth <= 0f && col > 0 && safeSkills.size() > columns) {
            while (col < columns) {
                add().growX().uniformX().minWidth(0);
                col++;
            }
        }
    }

    public static boolean isInsideSkillButton(Actor actor) {
        return findSkillButton(actor) != null;
    }

    static SkillButton findSkillButton(Actor actor) {
        for (Actor current = actor; current != null; current = current.getParent()) {
            if (current instanceof SkillButton) {
                return (SkillButton) current;
            }
        }
        return null;
    }

    List<SkillButton> getButtons() {
        return Collections.unmodifiableList(buttons);
    }

    static final class SkillButton extends Table {
        private static final float BORDER_INSET = 2f;
        private static final float ACCENT_WIDTH = 4f;

        private final SkillButtonsTable ownerTable;
        private final SkillId skillId;
        private final boolean action;
        private Texture artwork;
        private boolean pressed;

        SkillButton(SkillButtonsTable ownerTable, SkillId skillId, float minHeight, float nameFontSize, float traitFontSize) {
            this.ownerTable = ownerTable;
            this.skillId = skillId;
            this.action = skillId.getTrait() == SkillTrait.ACTION;

            String fill = action ? "341714E0" : "152433E0";
            String border = action ? "B55A4BFF" : "5C8AB5FF";
            String pressedFill = action ? "4A211CE8" : "1E344AE8";
            String pressedBorder = action ? "E5A482FF" : "8DC2F0FF";
            Drawable normalBg = SelectionPanelStyle.panel(fill, border, 3f, 0f);
            Drawable pressedBg = SelectionPanelStyle.panel(pressedFill, pressedBorder, 3f, 0f);
            setBackground(normalBg);
            setTouchable(Touchable.enabled);
            pad(8f, 16f, 8f, 14f);
            left();

            getTextureAsync(CardTemplate.getSkillPicturePath(skillId)).subscribe(texture -> {
                Runnable applyArt = () -> artwork = texture;
                if (Gdx.app != null) {
                    Gdx.app.postRunnable(applyArt);
                } else {
                    applyArt.run();
                }
            });

            SkillInfo info = new SkillInfo(skillId);
            Table textColumn = new Table();
            textColumn.left();

            Label nameLabel = new Label(ownerTable.showDescriptions
                    ? MarkupText.markupWithKeywords(info.getDescription(), "F7ECD4") : info.getName(), new Label.LabelStyle(
                    getBitmapFontNew(NEW_FONT_SOURCE_SERIF_4, 40), NAME_INK));
            nameLabel.getStyle().font.getData().markupEnabled = true;
            nameLabel.setFontScale(nameFontSize / 40f);
            nameLabel.setWrap(true);
            nameLabel.setAlignment(Align.left);
            textColumn.add(nameLabel).growX().minWidth(0).left().row();

            if (!ownerTable.showDescriptions) {
                Label traitLabel = new Label(get(skillId.getTrait().getLocalizationKey()).toUpperCase(), new Label.LabelStyle(
                        getBitmapFontNew(NEW_FONT_SOURCE_SERIF_4, 40),
                        action ? ACTION_TRAIT_COLOR : ABILITY_TRAIT_COLOR));
                traitLabel.setFontScale(traitFontSize / 40f);
                traitLabel.setAlignment(Align.left);
                textColumn.add(traitLabel).left().padTop(2f);
            }

            add(textColumn).growX().minWidth(0).left();

            addListener(new ClickListener() {
                private void setPressedVisual(boolean isPressed) {
                    pressed = isPressed;
                    setBackground(isPressed ? pressedBg : normalBg);
                }

                @Override
                public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                    event.stop();
                    setPressedVisual(true);
                    return super.touchDown(event, x, y, pointer, button);
                }

                @Override
                public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
                    setPressedVisual(false);
                    super.touchUp(event, x, y, pointer, button);
                }

                @Override
                public void exit(InputEvent event, float x, float y, int pointer, Actor toActor) {
                    if (pointer != -1) {
                        setPressedVisual(false);
                    }
                    super.exit(event, x, y, pointer, toActor);
                }

                @Override
                public void clicked(InputEvent event, float x, float y) {
                    event.stop();
                    setPressedVisual(false);
                    UiSounds.userAction(() -> SkillCardZoomOverlay.show(getStage(), skillId, SkillButton.this));
                }
            });
        }

        @Override
        protected void drawBackground(Batch batch, float parentAlpha, float x, float y) {
            super.drawBackground(batch, parentAlpha, x, y);

            float innerX = x + BORDER_INSET;
            float innerY = y + BORDER_INSET;
            float innerW = Math.max(0f, getWidth() - BORDER_INSET * 2f);
            float innerH = Math.max(0f, getHeight() - BORDER_INSET * 2f);
            if (innerW <= 0f || innerH <= 0f) {
                return;
            }

            Color prevColor = batch.getColor().cpy();
            if (artwork != null) {
                int texW = artwork.getWidth();
                int texH = artwork.getHeight();
                float targetAspect = innerW / innerH;
                float texAspect = (float) texW / (float) texH;
                int srcW = texW;
                int srcH = texH;
                int srcX = 0;
                int srcY = 0;
                if (texAspect > targetAspect) {
                    srcW = Math.max(1, Math.round(texH * targetAspect));
                    srcX = (texW - srcW) / 2;
                } else {
                    srcH = Math.max(1, Math.round(texW / targetAspect));
                    srcY = Math.round((texH - srcH) * 0.35f);
                }
                batch.setColor(1f, 1f, 1f, parentAlpha);
                batch.draw(artwork, innerX, innerY, innerW, innerH, srcX, srcY, srcW, srcH, false, false);

                Texture white = getTexture(PURE_WHITE_BACKGROUND);
                Color scrim = pressed
                        ? (action ? ACTION_SCRIM_PRESSED : ABILITY_SCRIM_PRESSED)
                        : (action ? ACTION_SCRIM : ABILITY_SCRIM);
                batch.setColor(scrim.r, scrim.g, scrim.b, scrim.a * parentAlpha);
                batch.draw(white, innerX, innerY, innerW, innerH);
            }

            Texture white = getTexture(PURE_WHITE_BACKGROUND);
            Color accent = action ? ACTION_ACCENT : ABILITY_ACCENT;
            batch.setColor(accent.r, accent.g, accent.b, accent.a * parentAlpha);
            batch.draw(white, innerX, innerY, Math.min(ACCENT_WIDTH, innerW), innerH);

            batch.setColor(prevColor);
        }

        SkillButtonsTable getOwnerTable() {
            return ownerTable;
        }

        SkillId getSkillId() {
            return skillId;
        }

        Actor getIconActor() {
            return this;
        }
    }
}
