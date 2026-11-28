package sk.sivak.eldritchhorror.core.view.components.sheet.ancientone;

import com.badlogic.gdx.scenes.scene2d.ui.Table;
import sk.sivak.eldritchhorror.core.constants.ancientone.AncientOneInfo;

public class YogSothothCard extends AbstractAncientOneSheetCard {

    @Override
    protected String getArtworkPath(AncientOneInfo info) {
        return "ancient_one/YOG_SOTHOTH.png";
    }

    @Override
    protected String getTitleKey(AncientOneInfo info) {
        return "ancientOne.yogSothoth.name";
    }

    @Override
    protected float getArtworkHeight() {
        return 220f;
    }

    @Override
    protected Table createRules(AncientOneInfo info) {
        Table rules = new Table();
        addReckoningRule(rules, info);
        addMidnightRule(rules, info);
        addVictoryRule(rules, info);
        return rules;
    }
}
