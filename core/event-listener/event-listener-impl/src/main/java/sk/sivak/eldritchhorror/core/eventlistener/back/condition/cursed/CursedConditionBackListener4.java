package sk.sivak.eldritchhorror.core.eventlistener.back.condition.cursed;

import rx.Single;
import sk.sivak.eldritchhorror.core.constants.condition.ConditionId;
import sk.sivak.eldritchhorror.core.constants.condition.ConditionInfo;
import sk.sivak.eldritchhorror.core.constants.displayasset.DisplayAssetResponseType;
import sk.sivak.eldritchhorror.core.constants.displayasset.HideType;
import sk.sivak.eldritchhorror.core.constants.displayasset.ShowCardRequest;
import sk.sivak.eldritchhorror.core.constants.displayasset.ShowCardResponse;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.constants.location.LocationInfo;
import sk.sivak.eldritchhorror.core.constants.location.LocationType;
import sk.sivak.eldritchhorror.core.constants.omen.OmenColor;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.typewriter.TypewriterUtils;

public class CursedConditionBackListener4 extends AbstractCursedConditionBackListener {

    public CursedConditionBackListener4(ConditionInfo conditionInfo) {
        super(conditionInfo);
    }

    @Override
    protected void execute() {
        if (ServicePlatform.get().getOmenTrack().getCurrentOmen().getOmenColor() == OmenColor.RED) {
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getEncounterService().typeFlavor("The crimson moon swells until it fills your vision, and the veil splits directly beneath your boots. Cold starlight swallows your scream before anyone can reach you.");
            TypewriterUtils.confirmInfos("[#BAD]You are Devoured[]").subscribe(() -> {
                ServicePlatform.get().getEncounterService().hold();
                ServicePlatform.get().getEncounterService().finishTypewriterPaper();
                ServicePlatform.get().getInvestigatorService().devourInvestigator(getActiveInvestigatorId());
                ServicePlatform.get().getEncounterService().release();
            });
            ServicePlatform.get().getService().release();
        } else {
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getEncounterService().typeFlavor("The bruised halo spares your flesh for now, yet its dark tide rips two fresh wounds through the waking world. As the eclipse passes, the curse loosens its grip on your throat.");
            TypewriterUtils.confirmInfos(
                    "[#BAD]Spawn two Gates[]",
                    "[#GOOD]Discard this card[]").subscribe(() -> {
                ServicePlatform.get().getEncounterService().hold();
                ServicePlatform.get().getEncounterService().finishTypewriterPaper();
                ServicePlatform.get().getGameService().spawnGates(2, 1).subscribe();
                ServicePlatform.get().getService().moveCameraToLocation(ServicePlatform.get().getInvestigators().getActiveInvestigator().getCurrentLocationId());
                discardThisCard();
                ServicePlatform.get().getEncounterService().release();
            });
            ServicePlatform.get().getService().release();
        }
    }

    private void discardThisCard() {
        ShowCardRequest showCardRequest = new ShowCardRequest();
        showCardRequest.setConditionInfo(getConditionInfo());
        showCardRequest.setHideType(HideType.DISCARD_ALWAYS);
        showCardRequest.setTitle("Discard Cursed Condition");
        showCardRequest.setDisplayAssetResponseType(DisplayAssetResponseType.OK);
        Single<ShowCardResponse> displayCondition = ServicePlatform.get().getGameService().showCard(showCardRequest);
        displayCondition.subscribe(response -> {
            ServicePlatform.get().getService().discardConditionFromInvestigator(getActiveInvestigatorId(), getConditionInfo());
        });
    }
}
