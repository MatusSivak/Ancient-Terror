package sk.sivak.eldritchhorror.core.eventlistener.condition;

import sk.sivak.eldritchhorror.core.constants.condition.lostintimeandspace.LostInTimeAndSpaceCondition;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.eventlistener.EventListenerImpl;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventqueue.EventListener;
import sk.sivak.eldritchhorror.core.eventtype.BeforeAfterEvent;
import sk.sivak.eldritchhorror.core.eventtype.DirectEvent;
import sk.sivak.eldritchhorror.core.eventtype.data.encounter.AvailableEncounters;
import sk.sivak.eldritchhorror.core.eventtype.data.encounter.ConditionEncounter;

import java.util.Arrays;
import java.util.List;


public class LostInTimeAndSpaceListener extends AbstractConditionListener<LostInTimeAndSpaceCondition> {

    private BeforeShowActiveInvestigatorListener beforeShowActiveInvestigatorListener;
    private AddEncounterListener addEncounterListener;


    @Override
    protected List<EventListener> getEventListeners() {
        return Arrays.asList(beforeShowActiveInvestigatorListener, addEncounterListener);
    }

    @Override
    protected void register() {
        beforeShowActiveInvestigatorListener = new BeforeShowActiveInvestigatorListener();
        addEncounterListener = new AddEncounterListener();


        getEventQueue().addBeforeEventListener(beforeShowActiveInvestigatorListener, BeforeAfterEvent.SHOW_ACTIVE_INVESTIGATOR);
        getEventQueue().addDirectEventListener(addEncounterListener, DirectEvent.COLLECT_COMMON_ENCOUNTERS);



        ServicePlatform.get().getService().addEventCommand(in -> {
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getInvestigatorService().lostInTimeAndSpace(investigatorId);
            ServicePlatform.get().getInvestigatorService().convertTo(Object.class, () -> in);
            ServicePlatform.get().getService().release();
        });


    }

    private boolean isLost() {
        return ServicePlatform.get().getInvestigators().getInvestigator(investigatorId).isLostInTimeAndSpace();
    }

    private class BeforeShowActiveInvestigatorListener extends EventListenerImpl<InvestigatorId> {

        @Override
        public void onNotify(InvestigatorId eventData) {
            if (eventData != investigatorId || !isLost()) {
                return;
            }
            ServicePlatform.get().getInvestigatorService().showLostInTimeAndSpace(eventData);
        }

        @Override
        public Class<InvestigatorId> getDataClass() {
            return InvestigatorId.class;
        }
    }

    private class AddEncounterListener extends EventListenerImpl<AvailableEncounters> {

        @Override
        public void onNotify(AvailableEncounters eventData) {
            if (!isOwner() || !isLost()) {
                return;
            }

            eventData.addEncounter(new ConditionEncounter(conditionInfo));
        }

        @Override
        public Class<AvailableEncounters> getDataClass() {
            return AvailableEncounters.class;
        }
    }

}


