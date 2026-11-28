package sk.sivak.eldritchhorror.core.eventlistener.asset;

import sk.sivak.eldritchhorror.core.constants.asset.SilverCircleDiscipleAsset;
import sk.sivak.eldritchhorror.core.constants.investigator.Stat;

public class SilverCircleDiscipleListener extends AbstractDualStatRerollAssetListener<SilverCircleDiscipleAsset> {

    public SilverCircleDiscipleListener() {
        super(Stat.LORE, Stat.INFLUENCE);
    }
}
