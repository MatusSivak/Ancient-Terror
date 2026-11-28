package sk.sivak.eldritchhorror.core.view.components.sheet.ancientone;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Container;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import com.kotcrab.vis.ui.widget.VisTable;
import rx.Completable;
import rx.functions.Action0;
import sk.sivak.eldritchhorror.core.constants.ancientone.AncientOneInfo;
import sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager;
import sk.sivak.eldritchhorror.core.view.bigactors.BigActorsManager;
import sk.sivak.eldritchhorror.core.view.components.sheet.DisplayHide;
import sk.sivak.eldritchhorror.core.view.components.track.DoomTrackWidget;
import sk.sivak.eldritchhorror.core.view.game.HudButtons;
import sk.sivak.eldritchhorror.core.view.game.InfoStage;
import sk.sivak.eldritchhorror.core.view.game.OnScreenActors;
import sk.sivak.eldritchhorror.core.view.utils.FastForwardAction;
import sk.sivak.eldritchhorror.core.view.utils.GameplaySounds;

import java.util.ArrayList;
import java.util.List;

import static sk.sivak.eldritchhorror.core.constants.ViewProperties.VIEWPORT_HEIGHT;
import static sk.sivak.eldritchhorror.core.constants.ViewProperties.VIEWPORT_WIDTH;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.ANCIENT_ONE_DIALOG_BACKGROUND;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.NEW_FONT_SOURCE_SERIF_4;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.PURE_WHITE_BACKGROUND;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.RECKONING;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.getBitmapFontNew;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.getTexture;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.getTextureRegion;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.getTextureRegionDrawable;
import static sk.sivak.eldritchhorror.core.view.utils.UiText.get;

/** Shared parchment sheet layout matching YigCard and AzathothCard. */
abstract class AbstractAncientOneSheetCard extends VisTable implements AncientOneCard {

    static final Color INK = Color.valueOf("30271E");
    static final Color DANGER = Color.valueOf("8C292D");
    static final float SHEET_WIDTH = 1067 * AzathothCard.SCALE;
    static final float SHEET_HEIGHT = 748 * AzathothCard.SCALE;
    static final float LORE_WIDTH = 278f;
    static final float RULES_WIDTH = 400f;
    static final float MARKER_WIDTH = 68f;
    static final float VALUE_WIDTH = 312f;

    private final DisplayHide displayHide;
    protected AncientOneInfo ancientOneInfo;
    private Image hitImage;
    private Action0 beforeDisplayAction;
    protected final List<Image> powerTokens = new ArrayList<>();

    protected AbstractAncientOneSheetCard() {
        displayHide = new DisplayHide(this, BigActorsManager.BigActorKey.ANCIENT_ONE);
        displayHide.setActorKey(OnScreenActors.ActorKey.ANCIENT_ONE_CARD);
        setTransform(true);
    }

    @Override
    public void init(AncientOneInfo info) {
        if (this.ancientOneInfo == info) {
            updatePowerTokens();
            return;
        }
        this.ancientOneInfo = info;
        powerTokens.clear();
        getColor().a = 1f;
        clear();
        pad(16, 36, 12, 36);
        setBackground(getTextureRegionDrawable(ANCIENT_ONE_DIALOG_BACKGROUND));

        Image art = new Image(getTexture(getArtworkPath(info)));
        art.setScaling(Scaling.fit);
        add(art).colspan(2).width(696).height(getArtworkHeight()).padBottom(4).row();

        add(createLore(info)).width(LORE_WIDTH).top().padRight(18);
        add(createRules(info)).width(RULES_WIDTH).top();

        setSize(SHEET_WIDTH, SHEET_HEIGHT);
        validate();
        validate();
        addHitImage();
        AncientOneStyles.addCloseButton(this);
    }

    protected abstract String getArtworkPath(AncientOneInfo info);

    protected abstract String getTitleKey(AncientOneInfo info);

    protected abstract Table createRules(AncientOneInfo info);

    protected float getArtworkHeight() {
        return 214f;
    }

    protected int getRuleFontSize() {
        return 14;
    }

    protected float getRuleRowPadBottom() {
        return 8f;
    }

    protected float getRuleIconSize() {
        return 42f;
    }

    private Table createLore(AncientOneInfo info) {
        Table lore = new Table();
        lore.defaults().growX();

        Label title = AncientOneStyles.title(get(getTitleKey(info)));
        title.validate();
        if (title.getPrefWidth() > LORE_WIDTH) {
            title.setFontScale(title.getFontScaleX() * (LORE_WIDTH / title.getPrefWidth()));
        }
        lore.add(title).padTop(-6).padBottom(-4).row();

        if (info.isAwaken()) {
            lore.add(AncientOneStyles.awakenedLabel()).padBottom(3).row();
        }

        Label subtitle = createLabel(get(info.getAltName()), 16, AncientOneStyles.BRONZE, Align.center);
        lore.add(subtitle).width(LORE_WIDTH).padBottom(8).row();
        lore.add(AncientOneStyles.divider()).height(1).padBottom(10).row();

        Label flavor = createLabel(get(info.getFlavorText()), 12, Color.DARK_GRAY, Align.top | Align.center);
        lore.add(flavor).width(LORE_WIDTH).padBottom(6).row();
        return lore;
    }

    protected void addRule(Table rules, String heading, Actor icon, String text, boolean danger) {
        float iconSize = getRuleIconSize();
        Table marker = new Table();
        if (icon != null) {
            marker.add(icon).size(iconSize);
        }
        if (heading != null) {
            Label headingLabel = createLabel(heading, 14, AncientOneStyles.BRONZE, Align.center);
            marker.add(headingLabel).width(MARKER_WIDTH);
        }
        Label value = createLabel(text, getRuleFontSize(), danger ? DANGER : INK, Align.left);
        float padBottom = getRuleRowPadBottom();
        rules.add(marker).width(MARKER_WIDTH).padRight(10).minHeight(iconSize).padBottom(padBottom);
        rules.add(value).width(VALUE_WIDTH).padBottom(padBottom).row();
    }

    protected void addReckoningRule(Table rules, AncientOneInfo info) {
        Image reckoning = new Image(getTextureRegionDrawable(RECKONING));
        reckoning.setScaling(Scaling.fit);
        addRule(rules, null, reckoning, get(info.getReckoningText()), false);
    }

    protected void addMidnightRule(Table rules, AncientOneInfo info) {
        DoomTrackWidget clock = new DoomTrackWidget();
        clock.updateDoom(0);
        clock.setScale(getRuleIconSize() / 593f);
        addRule(rules, null, clock, get(info.getMidnightText()), true);
    }

    protected void addVictoryRule(Table rules, AncientOneInfo info) {
        addRule(rules, get("ancientOne.victory"), null, get(info.getWinText()), false);
    }

    protected interface TokenFactory {
        Image create();
    }

    protected void addTokenTrack(Table rules, String heading, int count, float tokenSize, float spacing, TokenFactory factory) {
        Label headingLabel = createLabel(heading, 14, AncientOneStyles.BRONZE, Align.center);
        Table track = new Table();
        track.align(Align.left);
        int activeCount = ancientOneInfo.getPower();
        for (int i = 0; i < count; i++) {
            Image token = factory.create();
            token.setScaling(Scaling.fit);
            token.setAlign(Align.center);
            token.setSize(tokenSize, tokenSize);
            token.setOrigin(tokenSize / 2f, tokenSize / 2f);
            applyTokenState(token, i < activeCount);
            powerTokens.add(token);
            Container<Image> slot = new Container<>(token);
            slot.size(tokenSize);
            if (i > 0) {
                track.add(slot).padLeft(spacing);
            } else {
                track.add(slot);
            }
        }
        float padBottom = getRuleRowPadBottom();
        rules.add(headingLabel).width(MARKER_WIDTH).padRight(10).minHeight(tokenSize).padBottom(padBottom);
        rules.add(track).width(VALUE_WIDTH).align(Align.left).padBottom(padBottom).row();
    }

    protected void updatePowerTokens() {
        if (ancientOneInfo == null || powerTokens.isEmpty()) {
            return;
        }
        int activeCount = ancientOneInfo.getPower();
        for (int i = 0; i < powerTokens.size(); i++) {
            applyTokenState(powerTokens.get(i), i < activeCount);
        }
    }

    private void applyTokenState(Image token, boolean active) {
        if (active) {
            token.setScale(1f);
            token.getColor().a = 1f;
        } else {
            token.setScale(0.55f);
            token.getColor().a = 0.30f;
        }
    }

    protected Completable animatePowerIncrease(int increment) {
        return Completable.create(onSub -> {
            int displayedPower = ancientOneInfo.getPower();
            int animated = 0;
            for (int i = displayedPower; i < Math.min(displayedPower + increment, powerTokens.size()); i++) {
                Image token = powerTokens.get(i);
                token.addAction(new FastForwardAction<>(Actions.delay(animated * 0.5f, Actions.parallel(
                        Actions.scaleTo(1f, 1f, 1f),
                        Actions.alpha(1f, 1f)
                ))));
                animated++;
            }
            if (animated > 0) {
                GameplaySounds.play(GameplaySounds.Cue.ANCIENT_POWER);
            }
            setAfterHideAction(onSub::onCompleted);
        });
    }

    protected Label createLabel(String text, int size, Color color, int align) {
        Label label = new Label(text, new Label.LabelStyle(
                getBitmapFontNew(NEW_FONT_SOURCE_SERIF_4, AncientOneStyles.RULE_FONT_SIZE), color));
        label.setFontScale(size / (float) AncientOneStyles.RULE_FONT_SIZE);
        label.setWrap(true);
        label.setAlignment(align);
        return label;
    }

    private void addHitImage() {
        hitImage = new Image(getTextureRegion(PURE_WHITE_BACKGROUND));
        addActor(hitImage);
        hitImage.getColor().a = 0.0f;
    }

    @Override
    protected void positionChanged() {
        super.positionChanged();
        if (hitImage != null) {
            hitImage.setBounds(-getX(), -getY(), VIEWPORT_WIDTH, VIEWPORT_HEIGHT);
        }
    }

    @Override
    public Actor getActor() {
        return this;
    }

    @Override
    public void setAfterHideAction(Action0 afterHideAction) {
        displayHide.setAfterHideAction(afterHideAction);
    }

    @Override
    public void setAfterDisplayAction(Action0 afterDisplayAction) {
        displayHide.setAfterDisplayAction(afterDisplayAction);
    }

    @Override
    public void setBeforeDisplayAction(Action0 beforeDisplayAction) {
        this.beforeDisplayAction = beforeDisplayAction;
    }

    @Override
    public void displayOrHide() {
        displayHide.setDisplayedY(VIEWPORT_HEIGHT / 2f - getHeight() / 2f);
        if (beforeDisplayAction == null) {
            displayHide.setBeforeDisplayAction(() -> {
                InfoStage.getInvestigatorHud().hide().subscribe();
                HudButtons.getTrackHud().hide().subscribe();
            });
        } else {
            displayHide.setBeforeDisplayAction(beforeDisplayAction);
        }
        displayHide.setBeforeHideAction(() -> {
            InfoStage.getInvestigatorHud().show().subscribe();
            HudButtons.getTrackHud().show().subscribe();
        });
        displayHide.displayOrHide().subscribe();
    }

    @Override
    public Completable increaseAncientOnePower(int increment) {
        return Completable.complete();
    }
}
