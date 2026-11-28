package sk.sivak.eldritchhorror.core.constants.asset;

public class GatlingGunAsset extends AbstractAssetInfo {

    public GatlingGunAsset() {
        traits.add(AssetTrait.ITEM);
        traits.add(AssetTrait.WEAPON);
    }

    @Override
    public AssetId getId() {
        return AssetId.GATLING_GUN;
    }

    @Override
    public String getName() {
        return "Gatling Gun";
    }

    @Override
    public int getCost() {
        return 4;
    }

    @Override
    public String getDescription() {
        return "Combat: +5 Strength.\n" +
                "\n" +
                "Combat Strength tests:\n" +
                "reroll 2 matching dice.";
    }
}
