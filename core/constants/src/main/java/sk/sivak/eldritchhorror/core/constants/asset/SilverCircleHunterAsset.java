package sk.sivak.eldritchhorror.core.constants.asset;

public class SilverCircleHunterAsset extends AbstractAssetInfo {

    public SilverCircleHunterAsset() {
        traits.add(AssetTrait.ALLY);
    }

    @Override
    public AssetId getId() {
        return AssetId.SILVER_CIRCLE_HUNTER;
    }

    @Override
    public String getName() {
        return "Silver Circle Hunter";
    }

    @Override
    public int getCost() {
        return 4;
    }

    @Override
    public String getDescription() {
        return "+1 Strength and +1 Will.\n" +
                "\n" +
                "Strength and Will tests:\n" +
                "reroll 1 die.";
    }
}
