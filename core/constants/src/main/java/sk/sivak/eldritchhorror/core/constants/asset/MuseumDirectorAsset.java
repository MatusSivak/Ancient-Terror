package sk.sivak.eldritchhorror.core.constants.asset;

public class MuseumDirectorAsset extends AbstractAssetInfo {

    public MuseumDirectorAsset() {
        traits.add(AssetTrait.ALLY);
    }

    @Override
    public AssetId getId() {
        return AssetId.MUSEUM_DIRECTOR;
    }

    @Override
    public String getName() {
        return "Museum Director";
    }

    @Override
    public int getCost() {
        return 4;
    }

    @Override
    public String getDescription() {
        return "When gained from deck or reserve:\n" +
                "gain 1 Artifact.\n" +
                "\n" +
                "Combat Will tests:\n" +
                "roll 1 additional die.";
    }
}
