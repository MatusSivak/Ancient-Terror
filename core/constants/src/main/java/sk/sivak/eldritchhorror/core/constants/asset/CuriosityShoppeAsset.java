package sk.sivak.eldritchhorror.core.constants.asset;

public class CuriosityShoppeAsset extends AbstractAssetInfo {

    public CuriosityShoppeAsset() {
        traits.add(AssetTrait.SERVICE);
    }

    @Override
    public AssetId getId() {
        return AssetId.CURIOSITY_SHOPPE;
    }

    @Override
    public String getName() {
        return "Curiosity Shoppe";
    }

    @Override
    public int getCost() {
        return 4;
    }

    @Override
    public String getDescription() {
        return "When gained: gain 1 Artifact.\n" +
                "Then discard this card.";
    }
}
