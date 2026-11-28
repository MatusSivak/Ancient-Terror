package sk.sivak.eldritchhorror.core.constants.condition.detained;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class DetainedConditionBack1 extends AbstractConditionBack {

    public DetainedConditionBack1() {
        title = "Stagnant Cistern";
        flavorText = "Locked in a damp basement cell with no rations, thirst drives you toward a corroded tap dripping oily condensation. " +
                "Strange iridescent streaks swirl across the tin cup as you study it.";

        effectText = "[#BAD]Spend 1 Clue[] or test Observation-1. If you fail,\n" +
                "[#BAD]gain a Poisoned Condition\n" +
                "and a Hallucinations Condition\n" +
                "and become Delayed.[]\n" +
                "[#GOOD]Then, discard this card.[]";
    }
}
