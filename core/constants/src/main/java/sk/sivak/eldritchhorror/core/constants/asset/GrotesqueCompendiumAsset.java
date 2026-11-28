package sk.sivak.eldritchhorror.core.constants.asset;

public class GrotesqueCompendiumAsset extends AbstractAssetInfo {

    public GrotesqueCompendiumAsset() {
        traits.add(AssetTrait.ITEM);
        traits.add(AssetTrait.TOME);
    }

    @Override
    public AssetId getId() {
        return AssetId.GROTESQUE_COMPENDIUM;
    }

    @Override
    public String getName() {
        return "Grotesque Compendium";
    }

    @Override
    public int getCost() {
        return 4;
    }

    @Override
    public String getDescription() {
        return "Spell tests: +4 Lore.\n" +
                "\n" +
                "Spell tests:\n" +
                "each 6 counts as 2 successes.";
    }
}
