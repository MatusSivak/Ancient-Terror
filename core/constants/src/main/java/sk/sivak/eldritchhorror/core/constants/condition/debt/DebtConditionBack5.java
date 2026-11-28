package sk.sivak.eldritchhorror.core.constants.condition.debt;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class DebtConditionBack5 extends AbstractConditionBack {

    public DebtConditionBack5() {
        title = "Tip-Off";
        flavorText = "A nervous bellhop slips a torn telegram under your door: your creditors have greased the palms of the local magistrate. " +
                "Squad cars are already circling the block, and you need a way out fast.";
        effectText = "Test Observation. If you fail,\n" +
                "move to the nearest City space\n" +
                "[#BAD]and gain a Detained Condition[]\n" +
                "unless you [#BAD]discard 1 Ally.[]\n" +
                "[#GOOD]Then discard this card.[]";
    }
}
