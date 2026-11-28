package sk.sivak.eldritchhorror.core.view.components.sheet.ancientone;

import com.badlogic.gdx.scenes.scene2d.ui.Table;
import sk.sivak.eldritchhorror.core.constants.ancientone.AncientOneInfo;
import sk.sivak.eldritchhorror.core.view.map.vortex.VortexImage;

import static sk.sivak.eldritchhorror.core.view.utils.UiText.get;

public class CthulhuCard extends AbstractAncientOneSheetCard {

    @Override
    protected String getArtworkPath(AncientOneInfo info) {
        return "ancient_one/CTHULHU.png";
    }

    @Override
    protected String getTitleKey(AncientOneInfo info) {
        return "ancientOne.cthulhu.name";
    }

    @Override
    protected float getArtworkHeight() {
        return 216f;
    }

    @Override
    protected Table createRules(AncientOneInfo info) {
        Table rules = new Table();
        addRule(rules, null, VortexImage.build(), get(info.getSpecialText()), false);
        addReckoningRule(rules, info);
        addMidnightRule(rules, info);
        addVictoryRule(rules, info);
        return rules;
    }
}
