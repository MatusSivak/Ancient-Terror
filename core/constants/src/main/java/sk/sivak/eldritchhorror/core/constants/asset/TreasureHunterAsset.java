package sk.sivak.eldritchhorror.core.constants.asset;

public class TreasureHunterAsset extends AbstractAssetInfo {

    public TreasureHunterAsset() {
        traits.add(AssetTrait.ALLY);
    }

    @Override
    public AssetId getId() {
        return AssetId.TREASURE_HUNTER;
    }

    @Override
    public String getName() {
        return "Treasure Hunter";
    }

    @Override
    public int getCost() {
        return 4;
    }

    @Override
    public String getDescription() {
        return "+1 Observation and +1 Strength.\n" +
                "\n" +
                "Observation and Strength tests:\n" +
                "reroll 1 die.";
    }
}
