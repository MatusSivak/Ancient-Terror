package sk.sivak.eldritchhorror.core.action.impl.tutorial;

import rx.Single;
import sk.sivak.eldritchhorror.core.action.Action;
import sk.sivak.eldritchhorror.core.action.ServicePlatform;
import sk.sivak.eldritchhorror.core.constants.phase.PhaseType;
import sk.sivak.eldritchhorror.core.constants.test.DiceRoll;
import sk.sivak.eldritchhorror.core.constants.tracker.GoogleServicesHolder;
import sk.sivak.eldritchhorror.core.eventlistener.EventListenerImpl;
import sk.sivak.eldritchhorror.core.eventtype.BeforeAfterEvent;
import sk.sivak.eldritchhorror.core.eventtype.data.test.TestData;

import java.util.List;
import java.util.Random;

/**
 * Guarantees that any condition Reckoning test rolled during the tutorial's Mythos phases
 * (for example, a Leg Injury gained from the optional Istanbul General Encounter) passes cleanly
 * so the scripted 3-round tutorial cannot be derailed by RNG.
 */
public class EnsureTutorialReckoningSuccessAction implements Action<Object, Object> {

    private static AfterRollDicesListener activeListener;

    @Override
    public Single<Object> execute() {
        return Single.create(onSub -> {
            unregister();
            activeListener = new AfterRollDicesListener();
            ServicePlatform.get().getEventQueue().addAfterEventListener(activeListener, BeforeAfterEvent.ROLL_DICES);
            onSub.onSuccess(null);
        });
    }

    public static void unregister() {
        if (activeListener != null && ServicePlatform.get().getEventQueue() != null) {
            ServicePlatform.get().getEventQueue().unregisterListener(activeListener);
            activeListener = null;
        }
    }

    @Override
    public void setInput(Object input) {
    }

    private static final class AfterRollDicesListener extends EventListenerImpl<TestData> {

        private final Random rng = new Random();

        @Override
        public void onNotify(TestData eventData) {
            if (GoogleServicesHolder.isTutorialPassed()) {
                unregister();
                return;
            }
            if (ServicePlatform.get().getPhase() == null
                    || ServicePlatform.get().getPhase().getPhaseType() != PhaseType.MYTHOS) {
                return;
            }
            List<DiceRoll> rolls = eventData.getDiceRolls();
            if (rolls == null || rolls.isEmpty()) {
                return;
            }
            boolean hasSuccess = false;
            for (DiceRoll roll : rolls) {
                if (roll.getDiceValue() >= 5) {
                    hasSuccess = true;
                    break;
                }
            }
            if (!hasSuccess) {
                rolls.get(rng.nextInt(rolls.size())).setDiceValue(rng.nextInt(2) + 5);
            }
        }

        @Override
        public Class<TestData> getDataClass() {
            return TestData.class;
        }
    }
}
