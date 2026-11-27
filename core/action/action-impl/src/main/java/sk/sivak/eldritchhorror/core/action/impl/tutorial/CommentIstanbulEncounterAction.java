package sk.sivak.eldritchhorror.core.action.impl.tutorial;

import rx.Single;
import sk.sivak.eldritchhorror.core.action.Action;
import sk.sivak.eldritchhorror.core.action.ServicePlatform;
import sk.sivak.eldritchhorror.core.constants.ViewProperties;
import sk.sivak.eldritchhorror.core.constants.encounter.EncounterType;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;

import java.util.List;

/**
 * Displays a short, wry noir reaction tailored to whichever optional Istanbul encounter
 * the player chose after defeating the Maniac (Gate, City/General, Istanbul/Location, or Skip).
 */
public class CommentIstanbulEncounterAction implements Action<Object, Object> {

    @Override
    public Single<Object> execute() {
        return Single.create(onSub -> {
            List<EncounterType> performed = ServicePlatform.get()
                    .getPerformedEncounters()
                    .getPerformedEncounters(InvestigatorId.THE_SPY);
            String key = resolveDialogKey(performed);
            if (key != null) {
                ServicePlatform.get().getService().hold();
                ServicePlatform.get().getTutorialService().displayChalkboard(
                        key, ViewProperties.VIEWPORT_WIDTH / 2, ViewProperties.VIEWPORT_HEIGHT / 2, true);
                ServicePlatform.get().getService().release();
            }
            onSub.onSuccess(null);
        });
    }

    static String resolveDialogKey(List<EncounterType> performed) {
        if (performed == null) {
            return null;
        }
        if (performed.contains(EncounterType.OTHER_WORLD)) {
            return "tutorial.encounterPhase.istanbulGate";
        }
        if (performed.contains(EncounterType.GENERAL)) {
            return "tutorial.encounterPhase.istanbulCity";
        }
        if (performed.contains(EncounterType.LOCATION)) {
            return "tutorial.encounterPhase.istanbulLocation";
        }
        if (performed.contains(EncounterType.SKIP)) {
            return "tutorial.encounterPhase.istanbulSkip";
        }
        return null;
    }

    @Override
    public void setInput(Object input) {
    }
}
