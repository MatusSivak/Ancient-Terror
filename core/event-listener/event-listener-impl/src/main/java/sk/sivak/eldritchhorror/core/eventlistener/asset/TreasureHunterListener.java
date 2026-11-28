package sk.sivak.eldritchhorror.core.eventlistener.asset;

import sk.sivak.eldritchhorror.core.constants.asset.TreasureHunterAsset;
import sk.sivak.eldritchhorror.core.constants.investigator.Stat;

public class TreasureHunterListener extends AbstractDualStatRerollAssetListener<TreasureHunterAsset> {

    public TreasureHunterListener() {
        super(Stat.OBSERVATION, Stat.STRENGTH);
    }
}
