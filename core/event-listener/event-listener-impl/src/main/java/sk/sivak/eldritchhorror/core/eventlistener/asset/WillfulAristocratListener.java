package sk.sivak.eldritchhorror.core.eventlistener.asset;

import sk.sivak.eldritchhorror.core.constants.asset.WillfulAristocratAsset;
import sk.sivak.eldritchhorror.core.constants.investigator.Stat;

public class WillfulAristocratListener extends AbstractDualStatRerollAssetListener<WillfulAristocratAsset> {

    public WillfulAristocratListener() {
        super(Stat.INFLUENCE, Stat.WILL);
    }
}
