package sk.sivak.eldritchhorror.core.view.components.skill;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Container;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import sk.sivak.eldritchhorror.core.constants.skill.SkillId;
import sk.sivak.eldritchhorror.core.constants.skill.SkillTrait;
import sk.sivak.eldritchhorror.core.view.components.card.CardMaskedImageBuilder;
import sk.sivak.eldritchhorror.core.view.components.card.CardTemplate;
import sk.sivak.eldritchhorror.core.view.utils.SelectionPanelStyle;
import sk.sivak.eldritchhorror.core.view.utils.UiSounds;

import java.util.Collections;
import java.util.List;

import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.ACTION_BUTTON_CARD_MASK;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.ACTION_BUTTON_CARD_MASK_SHADOW;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.ACTION_BUTTON_ENABLED_NORMAL;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.NEW_FONT_SOURCE_SERIF_4;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.getBitmapFontNew;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.getTextureAsync;
import static sk.sivak.eldritchhorror.core.view.utils.UiText.get;

/**
 * Displays an investigator's owned skills as clickable buttons (with icon, name, and Action/Ability accent).
 * Clicking any button opens the full zoomed Skill card.
 */
public class SkillButtonsTable extends Table {

    private static final Color NAME_INK = new Color(0xf2e5caff);
    private static final Color ACTION_TRAIT_COLOR = new Color(0xf2b5a5ff);
    private static final Color ABILITY_TRAIT_COLOR = new Color(0xa8cce8ff);

    private final int columns;
    private final float iconSize;
    private final float nameFontSize;
    private final float traitFontSize;
    private final boolean assignTutorialNames;

    public SkillButtonsTable(int columns, float iconSize, float nameFontSize, float traitFontSize, boolean assignTutorialNames) {
        this.columns = Math.max(1, columns);
        this.iconSize = iconSize;
        this.nameFontSize = nameFontSize;
        this.traitFontSize = traitFontSize;
        this.assignTutorialNames = assignTutorialNames;
        top().left();
    }

    public void init(List<SkillId> skills) {
        clear();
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
            SkillButton button = new SkillButton(skillId, iconSize, nameFontSize, traitFontSize);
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
            add(button)
                    .growX()
                    .uniformX()
                    .minWidth(0)
                    .padRight(lastInRow ? 0f : 8f)
                    .padBottom(lastRow ? 0f : 8f);
            col++;
            if (col >= columns) {
                col = 0;
                row();
            }
        }
        if (col > 0 && safeSkills.size() > columns) {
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

    static final class SkillButton extends Table {
        private static final float CUTOUT_SCALE = 0.85f;
        private static final float CUTOUT_ASPECT = 320f / 340f;

        private final SkillId skillId;
        private final Stack iconBadge;

        SkillButton(SkillId skillId, float iconSize, float nameFontSize, float traitFontSize) {
            this.skillId = skillId;
            boolean action = skillId.getTrait() == SkillTrait.ACTION;
            String fill = action ? "3A1B18D8" : "192938D8";
            String border = action ? "A64C3EFF" : "527DA3FF";
            setBackground(SelectionPanelStyle.panel(fill, border, 5f, 8f));
            setTouchable(Touchable.enabled);
            left();

            Image frame = new Image();
            frame.setScaling(Scaling.fit);
            getTextureAsync(ACTION_BUTTON_ENABLED_NORMAL).subscribe(frameTexture -> {
                Runnable applyFrame = () -> frame.setDrawable(new TextureRegionDrawable(new TextureRegion(frameTexture)));
                if (Gdx.app != null) {
                    Gdx.app.postRunnable(applyFrame);
                } else {
                    applyFrame.run();
                }
            });

            Image cutout = new Image();
            cutout.setScaling(Scaling.fit);
            getTextureAsync(ACTION_BUTTON_CARD_MASK).subscribe(mask ->
                    getTextureAsync(ACTION_BUTTON_CARD_MASK_SHADOW).subscribe(shadow ->
                            getTextureAsync(CardTemplate.getSkillPicturePath(skillId)).subscribe(texture -> {
                                Runnable applyCutout = () -> cutout.setDrawable(
                                        new TextureRegionDrawable(CardMaskedImageBuilder.buildMaskedTextureRegion(texture)));
                                if (Gdx.app != null) {
                                    Gdx.app.postRunnable(applyCutout);
                                } else {
                                    applyCutout.run();
                                }
                            })));

            float cutoutHeight = iconSize * CUTOUT_SCALE;
            float cutoutWidth = cutoutHeight * CUTOUT_ASPECT;
            Container<Image> cutoutHolder = new Container<>(cutout);
            cutoutHolder.size(cutoutWidth, cutoutHeight).align(Align.center);

            iconBadge = new Stack();
            iconBadge.add(frame);
            iconBadge.add(cutoutHolder);
            add(iconBadge).size(iconSize, iconSize).padRight(10f);

            SkillInfo info = new SkillInfo(skillId);
            Table textColumn = new Table();
            textColumn.left();

            Label nameLabel = new Label(info.getName(), new Label.LabelStyle(
                    getBitmapFontNew(NEW_FONT_SOURCE_SERIF_4, 40), NAME_INK));
            nameLabel.setFontScale(nameFontSize / 40f);
            nameLabel.setWrap(true);
            nameLabel.setAlignment(Align.left);
            textColumn.add(nameLabel).growX().minWidth(0).left().row();

            Label traitLabel = new Label(get(skillId.getTrait().getLocalizationKey()), new Label.LabelStyle(
                    getBitmapFontNew(NEW_FONT_SOURCE_SERIF_4, 40),
                    action ? ACTION_TRAIT_COLOR : ABILITY_TRAIT_COLOR));
            traitLabel.setFontScale(traitFontSize / 40f);
            traitLabel.setAlignment(Align.left);
            textColumn.add(traitLabel).left().padTop(2f);

            add(textColumn).growX().minWidth(0).left();

            addListener(new ClickListener() {
                @Override
                public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
                    event.stop();
                    return super.touchDown(event, x, y, pointer, button);
                }

                @Override
                public void clicked(InputEvent event, float x, float y) {
                    event.stop();
                    UiSounds.userAction(() -> SkillCardZoomOverlay.show(getStage(), skillId, iconBadge));
                }
            });
        }

        SkillId getSkillId() {
            return skillId;
        }

        Actor getIconActor() {
            return iconBadge;
        }
    }
}
