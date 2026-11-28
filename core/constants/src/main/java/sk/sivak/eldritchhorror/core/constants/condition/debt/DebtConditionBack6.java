package sk.sivak.eldritchhorror.core.constants.condition.debt;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class DebtConditionBack6 extends AbstractConditionBack {

    public DebtConditionBack6() {
        title = "Seizure Notice";
        flavorText = "A fast-talking broker arrives flanked by two bailiffs and slaps a stamped writ onto your trunk. " +
                "Unless you can talk him into an extension, he intends to cart off your finest equipment.";
        effectText = "Test Influence. If you fail,\n" +
                "[#BAD]discard 2 Item possessions.[]\n" +
                "[#GOOD]Then discard this card.[]";
    }
}
