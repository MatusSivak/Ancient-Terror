package sk.sivak.eldritchhorror.core.constants.asset;

public class SilverCircleDiscipleAsset extends AbstractAssetInfo {

    public SilverCircleDiscipleAsset() {
        traits.add(AssetTrait.ALLY);
    }

    @Override
    public AssetId getId() {
        return AssetId.SILVER_CIRCLE_DISCIPLE;
    }

    @Override
    public String getName() {
        return "Silver Circle Disciple";
    }

    @Override
    public int getCost() {
        return 4;
    }

    @Override
    public String getDescription() {
        return "+1 Lore and +1 Influence.\n" +
                "\n" +
                "Lore and Influence tests:\n" +
                "reroll 1 die.";
    }
}
