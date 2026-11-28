package sk.sivak.eldritchhorror.core.constants.condition.debt;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class DebtConditionBack3 extends AbstractConditionBack {

    public DebtConditionBack3() {
        title = "Rough Collection";
        flavorText = "Three thugs with brass knuckles step out from behind the coal chute, blocking both ends of the lane. " +
                "They have orders to take the balance out of your hide.";
        effectText = "Test Strength. If you fail,\n" +
                "[#BAD]lose 3 Health.[]\n" +
                "[#GOOD]Then discard this card.[]";
    }
}
