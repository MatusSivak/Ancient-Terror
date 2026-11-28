package sk.sivak.eldritchhorror.core.eventlistener.back.condition.lostintimeandspace;

import rx.Single;
import sk.sivak.eldritchhorror.core.constants.condition.ConditionInfo;
import sk.sivak.eldritchhorror.core.constants.displayasset.DisplayAssetResponseType;
import sk.sivak.eldritchhorror.core.constants.displayasset.HideType;
import sk.sivak.eldritchhorror.core.constants.displayasset.ShowCardRequest;
import sk.sivak.eldritchhorror.core.constants.displayasset.ShowCardResponse;
import sk.sivak.eldritchhorror.core.constants.investigator.Stat;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.back.condition.AbstractConditionBackListener;
import sk.sivak.eldritchhorror.core.eventlistener.typewriter.TypewriterUtils;
import sk.sivak.eldritchhorror.core.eventtype.data.basic.SelectLocationData;
import sk.sivak.eldritchhorror.core.eventtype.data.investigator.DelayedData;

public class LostInTimeAndSpaceBackListener1 extends AbstractConditionBackListener {

    public LostInTimeAndSpaceBackListener1(ConditionInfo conditionInfo) {
        super(conditionInfo);
    }

    @Override
    protected void execute() {
        TypewriterUtils.displayTestButton(Stat.OBSERVATION, -1, this::onSuccess, this::onFail);
    }

    private void onSuccess() {
        ServicePlatform.get().getService().hold();
        ServicePlatform.get().getEncounterService().typeFlavor("Timing the wide sweep of the pale wings, you slip silently through the shimmering tear unseen. Solid earth rushes back beneath your boots wherever you choose to step.");
        TypewriterUtils.confirmInfos(
                "[#GOOD]Place your Investigator\non a space of your choice.[]",
                "[#GOOD]Discard this card[]").subscribe(() -> {
            ServicePlatform.get().getEncounterService().hold();
            ServicePlatform.get().getEncounterService().finishTypewriterPaper();
            ServicePlatform.get().getInvestigatorService().hideLostInTimeAndSpace(getActiveInvestigatorId());
            ServicePlatform.get().getGameService().selectLocation(new SelectLocationData(null)).subscribe(this::onSelectLocation);
            ServicePlatform.get().getEncounterService().release();
        });
        ServicePlatform.get().getService().release();
    }

    private void onFail() {
        ServicePlatform.get().getService().hold();
        ServicePlatform.get().getEncounterService().typeFlavor("A drifting shard rings like a cracked bell at your touch, and the pale silhouettes shriek as they dive after you. You tumble back into the waking world bruised and breathless as the whole flock pours through the breach.");
        TypewriterUtils.confirmInfos(
                "[#BAD]One Gate is spawned[]",
                "[#BAD]Resolve a Monster Surge on that space[]",
                "Place your Investigator on that space",
                "[#BAD]Become Delayed[]",
                "[#GOOD]Discard this card[]").subscribe(() -> {
            ServicePlatform.get().getEncounterService().hold();
            ServicePlatform.get().getEncounterService().finishTypewriterPaper();
            ServicePlatform.get().getInvestigatorService().hideLostInTimeAndSpace(getActiveInvestigatorId());
            ServicePlatform.get().getGameService().spawnGates(1, 1 + ServicePlatform.get().getModel().getReferenceCard().getMonsterSurge()).subscribe(gateSpawnData -> {
                ServicePlatform.get().getService().hold();
                LocationId targetLocation = (!gateSpawnData.isEmpty() && gateSpawnData.get(0).getGate() != null)
                        ? gateSpawnData.get(0).getGate().getLocationId()
                        : LocationId.getRandomLocations(1).get(0);
                ServicePlatform.get().getInvestigatorService().spawnInvestigator(getActiveInvestigatorId(), targetLocation);
                ServicePlatform.get().getInvestigatorService().becomeDelayed(new DelayedData(getActiveInvestigatorId(), true));
                discardThisCard();
                ServicePlatform.get().getService().release();
            });
            ServicePlatform.get().getEncounterService().release();
        });
        ServicePlatform.get().getService().release();
    }


    private void onSelectLocation(LocationId locationId) {
        ServicePlatform.get().getService().hold();
        ServicePlatform.get().getInvestigatorService().spawnInvestigator(getActiveInvestigatorId(), locationId);
        discardThisCard();
        ServicePlatform.get().getService().release();
    }

    private void discardThisCard() {
        ShowCardRequest showCardRequest = new ShowCardRequest();
        showCardRequest.setConditionInfo(getConditionInfo());
        showCardRequest.setHideType(HideType.DISCARD_ALWAYS);
        showCardRequest.setTitle("Discard Lost in Time and Space Condition");
        showCardRequest.setDisplayAssetResponseType(DisplayAssetResponseType.OK);
        Single<ShowCardResponse> displayCondition = ServicePlatform.get().getGameService().showCard(showCardRequest);
        displayCondition.subscribe(response -> {
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getService().discardConditionFromInvestigator(getActiveInvestigatorId(), getConditionInfo());
            ServicePlatform.get().getService().release();
        });
    }
}
