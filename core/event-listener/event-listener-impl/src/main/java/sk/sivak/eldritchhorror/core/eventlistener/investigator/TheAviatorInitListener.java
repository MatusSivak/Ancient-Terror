package sk.sivak.eldritchhorror.core.eventlistener.investigator;

import sk.sivak.eldritchhorror.core.constants.action.ActionButtonData;
import sk.sivak.eldritchhorror.core.constants.action.ActionPhaseAction;
import sk.sivak.eldritchhorror.core.constants.asset.AssetId;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.eventlistener.EventListenerImpl;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventtype.BeforeAfterEvent;
import sk.sivak.eldritchhorror.core.eventtype.data.GainAssetFromDeckData;
import sk.sivak.eldritchhorror.core.model.InvestigatorRead;

public class TheAviatorInitListener extends AbstractInvestigatorInitListener {

    private TravelActionTracker travelActionTracker;
    private AerialReconListener aerialReconListener;
    private boolean travelActionActive;

    @Override
    protected InvestigatorId getInvestigatorId() {
        return InvestigatorId.THE_AVIATOR;
    }

    @Override
    protected void initInvestigator() {
        justRegisterListeners();
        getService().hold();
        getService().gainAssetFromDeck(getInvestigatorId(), AssetId.EXPEDITION_MAP);
        getService().gainAssetFromDeck(getInvestigatorId(), AssetId.POCKET_WATCH);
        getService().convertFromTo(GainAssetFromDeckData.class, InvestigatorId.class, in -> eventData);
        getService().registerNewInvestigatorAction(getInvestigatorId());
        getService().release();
    }

    @Override
    public void justRegisterListeners() {
        if (travelActionTracker == null) {
            travelActionTracker = new TravelActionTracker();
        }
        if (aerialReconListener == null) {
            aerialReconListener = new AerialReconListener();
        }
        getEventQueue().addBeforeEventListener(travelActionTracker, BeforeAfterEvent.EXECUTE_ACTION);
        getEventQueue().addAfterEventListener(aerialReconListener, BeforeAfterEvent.TRAVEL_TO_LOCATION);
    }

    @Override
    public void unregisterInvestigator() {
        if (travelActionTracker != null) {
            getEventQueue().unregisterListener(travelActionTracker);
        }
        if (aerialReconListener != null) {
            getEventQueue().unregisterListener(aerialReconListener);
        }
        getEventQueue().unregisterListener(this);
    }

    private class TravelActionTracker extends EventListenerImpl<ActionPhaseAction> {
        @Override
        public void onNotify(ActionPhaseAction eventData) {
            travelActionActive = isActiveInvestigatorWithAbility()
                    && eventData != null
                    && eventData.getActionButtonData() != null
                    && eventData.getActionButtonData().getActionButtonId() == ActionButtonData.ActionButtonId.TRAVEL;
        }

        @Override
        public Class<ActionPhaseAction> getDataClass() {
            return ActionPhaseAction.class;
        }
    }

    private class AerialReconListener extends EventListenerImpl<InvestigatorId> {
        @Override
        public void onNotify(InvestigatorId eventData) {
            if (!travelActionActive || !isActiveInvestigatorWithAbility()) {
                return;
            }
            travelActionActive = false;
            InvestigatorRead active = ServicePlatform.get().getInvestigators().getActiveInvestigator();
            if (active == null || active.getFocusTokens() >= 2) {
                return;
            }
            InvestigatorId arrived = eventData;
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getTokenService().gainFocus();
            ServicePlatform.get().getService().convertTo(InvestigatorId.class, () -> arrived);
            ServicePlatform.get().getService().release();
        }

        @Override
        public Class<InvestigatorId> getDataClass() {
            return InvestigatorId.class;
        }
    }
}
