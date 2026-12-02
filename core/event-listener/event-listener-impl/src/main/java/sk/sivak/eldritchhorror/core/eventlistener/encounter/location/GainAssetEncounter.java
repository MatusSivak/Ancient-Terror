package sk.sivak.eldritchhorror.core.eventlistener.encounter.location;

import sk.sivak.eldritchhorror.core.constants.asset.AssetInfo;
import sk.sivak.eldritchhorror.core.constants.asset.AssetTrait;
import sk.sivak.eldritchhorror.core.constants.condition.ConditionId;
import sk.sivak.eldritchhorror.core.constants.investigator.Stat;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.encounter.template.TestPassFlavorInfoFailFlavorInfoTemplate;
import sk.sivak.eldritchhorror.core.eventtype.data.encounter.LocationEncounter;
import sk.sivak.eldritchhorror.core.eventtype.data.investigator.DelayedData;

import static sk.sivak.eldritchhorror.core.eventlistener.encounter.utils.EncounterUtils.getActiveInvestigatorId;

/**
 * 16 encounters for the 6 generic cities each game, primarily rewarding cards from the Asset deck
 * (Items, Allies, Weapons, Trinkets, Services, or general Assets).
 */
public class GainAssetEncounter extends AbstractLocationEncounter {

    private final int page;

    public GainAssetEncounter(int page) {
        super(page, LocationEncounter.LocationEncounterType.GAIN_ASSET);
        this.page = page;
    }

    @Override
    protected void execute() {
        Stat stat;
        int modifier;
        Runnable onPass;
        Runnable onFail;
        switch (page) {
            case 1:
                stat = Stat.INFLUENCE; modifier = 0;
                onPass = () -> gainAssetByTrait(AssetTrait.ITEM);
                onFail = () -> ServicePlatform.get().getGameService().gainCondition(ConditionId.DEBT);
                break;
            case 2:
                stat = Stat.OBSERVATION; modifier = 0;
                onPass = () -> gainAssetByTrait(AssetTrait.TRINKET);
                onFail = () -> ServicePlatform.get().getInvestigatorService().becomeDelayed(new DelayedData(getActiveInvestigatorId(), true));
                break;
            case 3:
                stat = Stat.INFLUENCE; modifier = 0;
                onPass = () -> gainAssetByTrait(AssetTrait.ALLY);
                onFail = () -> ServicePlatform.get().getTokenService().loseSanity(1);
                break;
            case 4:
                stat = Stat.STRENGTH; modifier = 0;
                onPass = () -> gainAssetByTrait(AssetTrait.WEAPON);
                onFail = () -> ServicePlatform.get().getTokenService().loseHealth(1);
                break;
            case 5:
                stat = Stat.LORE; modifier = 0;
                onPass = () -> gainAssetByTrait(AssetTrait.TOME);
                onFail = () -> ServicePlatform.get().getTokenService().loseSanity(1);
                break;
            case 6:
                stat = Stat.INFLUENCE; modifier = 0;
                onPass = () -> gainAssetByTrait(AssetTrait.SERVICE);
                onFail = () -> ServicePlatform.get().getGameService().gainCondition(ConditionId.DEBT);
                break;
            case 7:
                stat = Stat.OBSERVATION; modifier = 0;
                onPass = this::gainRandomAsset;
                onFail = () -> ServicePlatform.get().getTokenService().loseHealth(1);
                break;
            case 8:
                stat = Stat.WILL; modifier = 0;
                onPass = () -> gainAssetByTrait(AssetTrait.TRINKET);
                onFail = () -> ServicePlatform.get().getTokenService().loseSanity(1);
                break;
            case 9:
                stat = Stat.INFLUENCE; modifier = -1;
                onPass = () -> {
                    ServicePlatform.get().getService().hold();
                    gainAssetByTrait(AssetTrait.ITEM);
                    ServicePlatform.get().getTokenService().gainFocus();
                    ServicePlatform.get().getService().release();
                };
                onFail = () -> ServicePlatform.get().getGameService().gainCondition(ConditionId.DETAINED);
                break;
            case 10:
                stat = Stat.STRENGTH; modifier = 0;
                onPass = () -> gainAssetByTrait(AssetTrait.ITEM);
                onFail = () -> ServicePlatform.get().getTokenService().loseHealth(1);
                break;
            case 11:
                stat = Stat.OBSERVATION; modifier = 0;
                onPass = () -> gainAssetByTrait(AssetTrait.WEAPON);
                onFail = () -> ServicePlatform.get().getInvestigatorService().becomeDelayed(new DelayedData(getActiveInvestigatorId(), true));
                break;
            case 12:
                stat = Stat.LORE; modifier = 0;
                onPass = this::gainRandomAsset;
                onFail = () -> ServicePlatform.get().getTokenService().loseSanity(1);
                break;
            case 13:
                stat = Stat.INFLUENCE; modifier = 0;
                onPass = this::gainRandomAsset;
                onFail = () -> ServicePlatform.get().getInvestigatorService().becomeDelayed(new DelayedData(getActiveInvestigatorId(), true));
                break;
            case 14:
                stat = Stat.WILL; modifier = 0;
                onPass = () -> gainAssetByTrait(AssetTrait.ALLY);
                onFail = () -> ServicePlatform.get().getTokenService().loseSanity(1);
                break;
            case 15:
                stat = Stat.STRENGTH; modifier = 0;
                onPass = this::gainRandomAsset;
                onFail = () -> ServicePlatform.get().getTokenService().loseHealth(1);
                break;
            default:
                stat = Stat.OBSERVATION; modifier = 0;
                onPass = () -> gainAssetByTrait(AssetTrait.SERVICE);
                onFail = () -> ServicePlatform.get().getGameService().gainCondition(ConditionId.DEBT);
                break;
        }

        new TestPassFlavorInfoFailFlavorInfoTemplate(
                getTextBuilder(),
                stat,
                modifier,
                onPass,
                onFail
        ).withOutcomeFlavors().execute();
    }

    private void gainAssetByTrait(AssetTrait trait) {
        AssetInfo asset = ServicePlatform.get().getAssetDeck().findFirst(trait);
        if (asset == null) {
            asset = ServicePlatform.get().getAssetDeck().findFirst(AssetTrait.ITEM);
        }
        if (asset != null) {
            ServicePlatform.get().getGameService().gainAsset(asset);
        }
    }

    private void gainRandomAsset() {
        AssetInfo asset = ServicePlatform.get().getAssetDeck().findFirst(AssetTrait.ITEM);
        if (asset == null) {
            asset = ServicePlatform.get().getAssetDeck().findFirst(AssetTrait.ALLY);
        }
        if (asset != null) {
            ServicePlatform.get().getGameService().gainAsset(asset);
        }
    }
}
