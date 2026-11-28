package sk.sivak.eldritchhorror.core.constants.condition.detained;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class DetainedConditionBack4 extends AbstractConditionBack {

    public DetainedConditionBack4() {
        title = "Hard Labor";
        flavorText = "Rather than answer your demand for a lawyer, the warden chains you to a coal detail in the freezing yard. " +
                "Unless you give them the names they want, your body will have to endure the punishment.";
        effectText = "[#BAD]Spend 1 Clue[] or test Strength-1. If you fail,\n" +
                "[#BAD]lose 3 Health\n" +
                "and gain an Internal Injury Condition.[]\n" +
                "[#GOOD]Then, discard this card.[]";
    }
}
