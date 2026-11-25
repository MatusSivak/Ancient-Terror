package sk.sivak.eldritchhorror.core.action.impl.action;

import rx.Single;
import sk.sivak.eldritchhorror.core.action.Action;
import sk.sivak.eldritchhorror.core.action.ServicePlatform;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.eventtype.BeforeAfterEvent;

public class HasAnyFreeActionAction implements Action<Object, Void> {
    @Override
    public Single<Void> execute() {
        return Single.create(onSub -> {
            // Do this before action-start hooks or investigator presentation. Lost investigators
            // still take their encounter turn, but have no action turn this round.
            for (InvestigatorId id : ServicePlatform.get().getInvestigators().getInvestigatorIdsInTurnOrder()) {
                if (ServicePlatform.get().getInvestigators().getInvestigator(id).isLostInTimeAndSpace()) {
                    ServicePlatform.get().getPerformedActions().clearFreeActions(id);
                    if (ServicePlatform.get().getInvestigators().getInvestigator(id).isDelayed()) {
                        ServicePlatform.get().getInvestigatorService().endDelayed(id);
                    }
                }
            }
            InvestigatorId activeInvestigatorId = ServicePlatform.get().getInvestigators().getActiveInvestigatorId();
            boolean wantsToPerformAction = activeInvestigatorId != null
                    && ServicePlatform.get().getPerformedActions().canPerformAction(activeInvestigatorId)
                    && ServicePlatform.get().getPerformedActions().wantsToPerformAction(activeInvestigatorId);
            if (wantsToPerformAction) {
                onSub.onSuccess(null);
            } else {
                ServicePlatform.get().getService().skipBeforeEvent(BeforeAfterEvent.AFTER_ACTION_PERFORMED, null);
                onSub.onSuccess(null);
            }
        });
    }

    @Override
    public void setInput(Object input) {

    }
}
