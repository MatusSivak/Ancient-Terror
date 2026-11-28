package sk.sivak.eldritchhorror.core.view.components.sheet.ancientone;

import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import rx.Completable;
import sk.sivak.eldritchhorror.core.constants.ancientone.AncientOneInfo;
import sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager;

import static sk.sivak.eldritchhorror.core.view.utils.UiText.get;

public class AwakenYogSothothCard extends AbstractAncientOneSheetCard {

    @Override
    protected String getArtworkPath(AncientOneInfo info) {
        return "ancient_one/YOG_SOTHOTH_AWAKEN.png";
    }

    @Override
    protected String getTitleKey(AncientOneInfo info) {
        return "ancientOne.yogSothoth.name";
    }

    @Override
    protected float getArtworkHeight() {
        return 214f;
    }

    @Override
    protected int getRuleFontSize() {
        return 13;
    }

    @Override
    protected Table createRules(AncientOneInfo info) {
        Table rules = new Table();
        addTokenTrack(rules, get("ancientOne.power"), 3, 34f, 8f,
                () -> new Image(CustomAssetManager.getTexture("gate/gate.png")));
        addReckoningRule(rules, info);
        addMidnightRule(rules, info);
        addVictoryRule(rules, info);
        return rules;
    }

    @Override
    public Completable increaseAncientOnePower(int increment) {
        return animatePowerIncrease(increment);
    }
}
