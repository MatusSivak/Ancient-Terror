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

    private AerialReconListener aerialReconListener;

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
        if (aerialReconListener == null) {
            aerialReconListener = new AerialReconListener();
        }
        getEventQueue().addBeforeEventListener(aerialReconListener, BeforeAfterEvent.EXECUTE_ACTION);
    }

    @Override
    public void unregisterInvestigator() {
        if (aerialReconListener != null) {
            getEventQueue().unregisterListener(aerialReconListener);
        }
        getEventQueue().unregisterListener(this);
    }

    private class AerialReconListener extends EventListenerImpl<ActionPhaseAction> {
        @Override
        public void onNotify(ActionPhaseAction eventData) {
            if (!isActiveInvestigatorWithAbility()) {
                return;
            }
            if (eventData == null || eventData.getActionButtonData() == null
                    || eventData.getActionButtonData().getActionButtonId() != ActionButtonData.ActionButtonId.TRAVEL) {
                return;
            }
            InvestigatorRead active = ServicePlatform.get().getInvestigators().getActiveInvestigator();
            if (active == null || active.getFocusTokens() >= 2) {
                return;
            }
            ServicePlatform.get().getTokenService().gainFocus();
        }

        @Override
        public Class<ActionPhaseAction> getDataClass() {
            return ActionPhaseAction.class;
        }
    }
}
