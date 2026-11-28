package sk.sivak.eldritchhorror.core.constants.asset;

public class WillfulAristocratAsset extends AbstractAssetInfo {

    public WillfulAristocratAsset() {
        traits.add(AssetTrait.ALLY);
    }

    @Override
    public AssetId getId() {
        return AssetId.WILLFUL_ARISTOCRAT;
    }

    @Override
    public String getName() {
        return "Willful Aristocrat";
    }

    @Override
    public int getCost() {
        return 4;
    }

    @Override
    public String getDescription() {
        return "+1 Influence and +1 Will.\n" +
                "\n" +
                "Influence and Will tests:\n" +
                "reroll 1 die.";
    }
}
