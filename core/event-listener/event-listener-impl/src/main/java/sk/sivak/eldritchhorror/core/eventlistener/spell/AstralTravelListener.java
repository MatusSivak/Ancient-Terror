package sk.sivak.eldritchhorror.core.eventlistener.spell;

import sk.sivak.eldritchhorror.core.constants.action.ActionPhaseAction;
import sk.sivak.eldritchhorror.core.constants.displayasset.DisplayAssetResponseType;
import sk.sivak.eldritchhorror.core.constants.displayasset.HideType;
import sk.sivak.eldritchhorror.core.constants.displayasset.ShowCardRequest;
import sk.sivak.eldritchhorror.core.constants.displayasset.ShowCardResponse;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.location.LocationInfo;
import sk.sivak.eldritchhorror.core.constants.spell.astraltravel.AstralTravelSpell;
import sk.sivak.eldritchhorror.core.eventlistener.EventListenerImpl;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventqueue.EventListener;
import sk.sivak.eldritchhorror.core.eventtype.BeforeAfterEvent;
import sk.sivak.eldritchhorror.core.eventtype.DirectEvent;
import sk.sivak.eldritchhorror.core.eventtype.data.basic.TravelData;
import sk.sivak.eldritchhorror.core.eventtype.data.token.SpendData;

import java.util.Arrays;
import java.util.List;

public class AstralTravelListener extends AbstractSpellListener<AstralTravelSpell> {

    private AfterSelectTravelTicketLocationListener afterTravelTicketListener;
    private ResetTravelFlagListener resetTravelFlagListener;
    private SpellReckoningListener reckoningListener;
    private boolean usedInCurrentTravel = false;

    @Override
    protected List<EventListener> getEventListeners() {
        return Arrays.asList(afterTravelTicketListener, resetTravelFlagListener, reckoningListener);
    }

    @Override
    protected void register() {
        afterTravelTicketListener = new AfterSelectTravelTicketLocationListener();
        getEventQueue().addAfterEventListener(afterTravelTicketListener, BeforeAfterEvent.SELECT_TRAVEL_TICKET_LOCATION);

        resetTravelFlagListener = new ResetTravelFlagListener();
        getEventQueue().addBeforeEventListener(resetTravelFlagListener, BeforeAfterEvent.EXECUTE_ACTION);

        reckoningListener = new SpellReckoningListener(this);
        getEventQueue().addDirectEventListener(reckoningListener, DirectEvent.RECKONING_CARDS_2);
    }

    private class ResetTravelFlagListener extends EventListenerImpl<ActionPhaseAction> {

        @Override
        public void onNotify(ActionPhaseAction eventData) {
            usedInCurrentTravel = false;
        }

        @Override
        public Class<ActionPhaseAction> getDataClass() {
            return ActionPhaseAction.class;
        }
    }

    private class AfterSelectTravelTicketLocationListener extends EventListenerImpl<LocationInfo.Connection> {

        @Override
        public void onNotify(LocationInfo.Connection eventData) {
            if (eventData != null) {
                return;
            }
            InvestigatorId activeInvestigatorId = ServicePlatform.get().getInvestigators().getActiveInvestigatorId();
            if (activeInvestigatorId != spellOwnerId) {
                return;
            }
            if (usedInCurrentTravel) {
                usedInCurrentTravel = false;
                return;
            }
            ServicePlatform.get().getService().addEventCommand(input -> {
                ServicePlatform.get().getTokenService().canSpend(0, 0, 0, 1).subscribe(this::onCanSpend);
            });
        }

        private void onCanSpend(SpendData spendData) {
            if (!spendData.hasEnough()) {
                end();
                return;
            }
            ShowCardRequest request = new ShowCardRequest();
            request.setHideType(HideType.RETURN);
            request.setSpellInfo(spellInfo);
            request.setTitle("Spend 1 Sanity to move 1 additional space?");
            request.setDisplayAssetResponseType(DisplayAssetResponseType.YES_NO);
            ServicePlatform.get().getGameService().showCard(request).subscribe(this::onShowCard);
        }

        private void onShowCard(ShowCardResponse showCardResponse) {
            if (ShowCardResponse.YES == showCardResponse) {
                ServicePlatform.get().getTokenService().spend(0, 0, 0, 1).subscribe(this::onSpend);
            } else {
                end();
            }
        }

        private void onSpend(SpendData spendData) {
            if (spendData.hasEnough()) {
                usedInCurrentTravel = true;
                ServicePlatform.get().getService().hold();
                spendData.pay();
                ServicePlatform.get().getBasicActionService().moveSpaces(new TravelData(false), 1);
                ServicePlatform.get().getBasicActionService().selectTravelTicketLocation();
                ServicePlatform.get().getService().convertToNull();
                ServicePlatform.get().getService().release();
            } else {
                end();
            }
        }

        private void end() {
            ServicePlatform.get().getService().convertToNull();
        }

        @Override
        public Class<LocationInfo.Connection> getDataClass() {
            return LocationInfo.Connection.class;
        }
    }
}
