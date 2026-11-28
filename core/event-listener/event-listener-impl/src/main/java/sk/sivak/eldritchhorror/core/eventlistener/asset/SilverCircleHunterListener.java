package sk.sivak.eldritchhorror.core.eventlistener.asset;

import sk.sivak.eldritchhorror.core.constants.asset.SilverCircleHunterAsset;
import sk.sivak.eldritchhorror.core.constants.investigator.Stat;

public class SilverCircleHunterListener extends AbstractDualStatRerollAssetListener<SilverCircleHunterAsset> {

    public SilverCircleHunterListener() {
        super(Stat.STRENGTH, Stat.WILL);
    }
}
