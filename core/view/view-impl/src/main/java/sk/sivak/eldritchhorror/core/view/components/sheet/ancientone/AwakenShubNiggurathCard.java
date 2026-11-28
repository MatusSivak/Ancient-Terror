package sk.sivak.eldritchhorror.core.view.components.sheet.ancientone;

import com.badlogic.gdx.scenes.scene2d.ui.Table;
import sk.sivak.eldritchhorror.core.constants.ancientone.AncientOneInfo;
import sk.sivak.eldritchhorror.core.view.components.combat.FireballImage;

import static sk.sivak.eldritchhorror.core.view.utils.UiText.get;

public class AwakenShubNiggurathCard extends AbstractAncientOneSheetCard {

    @Override
    protected String getArtworkPath(AncientOneInfo info) {
        return "ancient_one/SHUB_NIGGURATH_AWAKEN.png";
    }

    @Override
    protected String getTitleKey(AncientOneInfo info) {
        return "ancientOne.shubNiggurath.name";
    }

    @Override
    protected float getArtworkHeight() {
        return 212f;
    }

    @Override
    protected int getRuleFontSize() {
        return 13;
    }

    @Override
    protected Table createRules(AncientOneInfo info) {
        Table rules = new Table();
        addTokenTrack(rules, get("ancientOne.monsters"), 5, 34f, 6f,
                () -> new FireballImage(FireballImage.Kind.HORROR));
        addReckoningRule(rules, info);
        addMidnightRule(rules, info);
        addVictoryRule(rules, info);
        return rules;
    }
}
