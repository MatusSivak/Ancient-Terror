package sk.sivak.eldritchhorror.core.eventlistener.investigator;

import sk.sivak.eldritchhorror.core.constants.asset.AssetId;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.eventlistener.EventListenerImpl;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventtype.BeforeAfterEvent;
import sk.sivak.eldritchhorror.core.eventtype.data.GainAssetFromDeckData;
import sk.sivak.eldritchhorror.core.eventtype.data.action.RestData;
import sk.sivak.eldritchhorror.core.model.InvestigatorRead;

public class TheDoctorInitListener extends AbstractInvestigatorInitListener {

    private FieldTriageListener fieldTriageListener;

    @Override
    protected InvestigatorId getInvestigatorId() {
        return InvestigatorId.THE_DOCTOR;
    }

    @Override
    protected void initInvestigator() {
        justRegisterListeners();
        getService().hold();
        getService().gainAssetFromDeck(getInvestigatorId(), AssetId.MEDICAL_JOURNAL);
        getService().gainAssetFromDeck(getInvestigatorId(), AssetId.BANDAGES);
        getService().convertFromTo(GainAssetFromDeckData.class, InvestigatorId.class, in -> eventData);
        getService().registerNewInvestigatorAction(getInvestigatorId());
        getService().release();
    }

    @Override
    public void justRegisterListeners() {
        if (fieldTriageListener == null) {
            fieldTriageListener = new FieldTriageListener();
        }
        getEventQueue().addBeforeEventListener(fieldTriageListener, BeforeAfterEvent.REST);
    }

    @Override
    public void unregisterInvestigator() {
        if (fieldTriageListener != null) {
            getEventQueue().unregisterListener(fieldTriageListener);
        }
        getEventQueue().unregisterListener(this);
    }

    private class FieldTriageListener extends EventListenerImpl<RestData> {
        @Override
        public void onNotify(RestData eventData) {
            InvestigatorRead active = ServicePlatform.get().getInvestigators().getActiveInvestigator();
            if (active == null || active.getCurrentLocationId() == null) {
                return;
            }
            LocationId restLocation = active.getCurrentLocationId();
            for (InvestigatorRead owner : getAbilityOwners()) {
                if (owner != null && !owner.isLostInTimeAndSpace() && owner.getCurrentLocationId() == restLocation) {
                    eventData.setHealthGained(eventData.getHealthGained() + 1);
                    eventData.setSanityGained(eventData.getSanityGained() + 1);
                    return;
                }
            }
        }

        @Override
        public Class<RestData> getDataClass() {
            return RestData.class;
        }
    }
}
