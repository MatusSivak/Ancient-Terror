package sk.sivak.eldritchhorror.core.view.components.sheet.ancientone;

import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import rx.Completable;
import sk.sivak.eldritchhorror.core.constants.ancientone.AncientOneInfo;
import sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager;
import sk.sivak.eldritchhorror.core.view.map.vortex.VortexImage;

import static sk.sivak.eldritchhorror.core.view.utils.UiText.get;

public class AwakenCthulhuCard extends AbstractAncientOneSheetCard {

    @Override
    protected String getArtworkPath(AncientOneInfo info) {
        return "ancient_one/CTHULHU_AWAKEN.png";
    }

    @Override
    protected String getTitleKey(AncientOneInfo info) {
        return "ancientOne.cthulhu.name";
    }

    @Override
    protected float getArtworkHeight() {
        return 202f;
    }

    @Override
    protected int getRuleFontSize() {
        return 13;
    }

    @Override
    protected float getRuleRowPadBottom() {
        return 6f;
    }

    @Override
    protected float getRuleIconSize() {
        return 36f;
    }

    @Override
    protected Table createRules(AncientOneInfo info) {
        Table rules = new Table();
        addTokenTrack(rules, get("ancientOne.power"), 10, 26f, 4f,
                () -> new Image(CustomAssetManager.getTexture("gate/gate.png")));
        addRule(rules, null, VortexImage.build(), get(info.getSpecialText()), false);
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
