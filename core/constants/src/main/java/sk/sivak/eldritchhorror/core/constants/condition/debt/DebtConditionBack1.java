package sk.sivak.eldritchhorror.core.constants.condition.debt;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class DebtConditionBack1 extends AbstractConditionBack {

    public DebtConditionBack1() {
        title = "Midnight Knock";
        flavorText = "Two burly enforcers slip past your hotel latch and demand secrets worth more than cash. " +
                "Refuse them, and you will wake up bound in the back of a freight van miles from nowhere.";

        effectText = "You may [#BAD]spend 1 Clue.[]\n" +
                "If you do not spend the Clue,\n" +
                "[#BAD]move to a random space and become Delayed.[]\n" +
                "[#GOOD]Then discard this card.[]";
    }
}
