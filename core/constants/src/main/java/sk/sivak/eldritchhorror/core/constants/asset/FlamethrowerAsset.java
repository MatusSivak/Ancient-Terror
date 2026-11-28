package sk.sivak.eldritchhorror.core.constants.asset;

public class FlamethrowerAsset extends AbstractAssetInfo {

    public FlamethrowerAsset() {
        traits.add(AssetTrait.ITEM);
        traits.add(AssetTrait.WEAPON);
    }

    @Override
    public AssetId getId() {
        return AssetId.FLAMETHROWER;
    }

    @Override
    public String getName() {
        return "Flamethrower";
    }

    @Override
    public int getCost() {
        return 4;
    }

    @Override
    public String getDescription() {
        return "Combat: +5 Strength.\n" +
                "\n" +
                "Reduce Monster damage by 1\n" +
                "(minimum 1).";
    }
}
