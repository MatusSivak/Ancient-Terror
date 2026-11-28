package sk.sivak.eldritchhorror.core.eventlistener.back.condition.poisoned;

import rx.Single;
import sk.sivak.eldritchhorror.core.constants.condition.ConditionId;
import sk.sivak.eldritchhorror.core.constants.condition.ConditionInfo;
import sk.sivak.eldritchhorror.core.constants.displayasset.DisplayAssetResponseType;
import sk.sivak.eldritchhorror.core.constants.displayasset.HideType;
import sk.sivak.eldritchhorror.core.constants.displayasset.ShowCardRequest;
import sk.sivak.eldritchhorror.core.constants.displayasset.ShowCardResponse;
import sk.sivak.eldritchhorror.core.constants.investigator.Stat;
import sk.sivak.eldritchhorror.core.constants.location.LocationType;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.back.condition.AbstractConditionBackListener;
import sk.sivak.eldritchhorror.core.eventlistener.typewriter.TypewriterUtils;

public class PoisonedConditionBackListener1 extends AbstractConditionBackListener{

    public PoisonedConditionBackListener1(ConditionInfo conditionInfo) {
        super(conditionInfo);
    }

    @Override
    protected void execute() {
        if (isOnCity()) {
            TypewriterUtils.displayTestConditionButton(Stat.INFLUENCE, -1, getConditionInfo(), this::onSuccess, this::onFail);
        } else {
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getEncounterService().typeFlavor("No backcountry dispensary stocks the rare tincture you need. With no city apothecary in reach, the venom keeps its slow hold on your blood.");
            TypewriterUtils.confirmInfos("[#BAD]You are not in the City[]").subscribe(() -> {
                ServicePlatform.get().getEncounterService().finishTypewriterPaper();
            });
            ServicePlatform.get().getService().release();
        }
    }

    private void onSuccess() {
        ServicePlatform.get().getService().hold();
        ServicePlatform.get().getEncounterService().typeFlavor("A few well-chosen names and a steady tone persuade the apothecary to unlock his cabinet. One bitter draft clears the cold numbness from your veins.");
        TypewriterUtils.confirmInfos("[#GOOD]Discard this card[]").subscribe(this::onConfirmSuccessResult);
        ServicePlatform.get().getService().release();
    }

    private void onConfirmSuccessResult() {
        ServicePlatform.get().getEncounterService().hold();
        ServicePlatform.get().getEncounterService().finishTypewriterPaper();
        discardThisCard();
        ServicePlatform.get().getEncounterService().release();
    }

    private void discardThisCard() {
        ShowCardRequest showCardRequest = new ShowCardRequest();
        showCardRequest.setConditionInfo(getConditionInfo());
        showCardRequest.setHideType(HideType.DISCARD_ALWAYS);
        showCardRequest.setTitle("Discard Poisoned Condition");
        showCardRequest.setDisplayAssetResponseType(DisplayAssetResponseType.OK);
        Single<ShowCardResponse> displayCondition = ServicePlatform.get().getGameService().showCard(showCardRequest);
        displayCondition.subscribe(response -> {
            ServicePlatform.get().getService().discardConditionFromInvestigator(getActiveInvestigatorId(), getConditionInfo());
        });
    }

    private void onFail() {
        if (ServicePlatform.get().getConditionsDeck().hasCondition(getActiveInvestigatorId(), ConditionId.DEBT)) {
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getEncounterService().typeFlavor("The apothecary glances at your thin purse and recognizes your name from his creditors' ledger. He locks the cabinet shut and shows you the door.");
            TypewriterUtils.confirmInfos("[#BAD]You cannot afford the antidote[]").subscribe(() -> {
                ServicePlatform.get().getEncounterService().finishTypewriterPaper();
            });
            ServicePlatform.get().getService().release();
        } else {
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getEncounterService().typeFlavor("Your purse falls short of the apothecary's fee for the antidote.");
            TypewriterUtils.noYesQuestion("[#BAD]Gain a Debt Condition[] to [#GOOD]Discard this card?[]", this::onNotGainDebt, this::onGainDebt);
            ServicePlatform.get().getService().release();
        }

    }

    private void onGainDebt() {
        ServicePlatform.get().getService().hold();
        ServicePlatform.get().getEncounterService().typeFlavor("You sign a steep promissory note with trembling fingers and swallow the bitter vial whole. The venom ebbs, though the apothecary's collectors will soon come calling.");
        ServicePlatform.get().getEncounterService().finishTypewriterPaper();
        ServicePlatform.get().getGameService().gainCondition(ConditionId.DEBT);
        discardThisCard();
        ServicePlatform.get().getService().release();
    }

    private void onNotGainDebt() {
        ServicePlatform.get().getService().hold();
        ServicePlatform.get().getEncounterService().typeFlavor("You push the promissory note back across the counter and stagger into the fog, leaving the venom to run its course.");
        ServicePlatform.get().getEncounterService().finishTypewriterPaper();
        ServicePlatform.get().getService().release();
    }

    private boolean isOnCity() {
        return ServicePlatform.get().getLocationMap().getLocationInfo(getActiveInvestigator().getCurrentLocationId()).getLocationType() == LocationType.CITY;
    }
}
