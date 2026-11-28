package sk.sivak.eldritchhorror.core.constants.condition.debt;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class DebtConditionBack2 extends AbstractConditionBack {

    public DebtConditionBack2() {
        title = "Bitter Toast";
        flavorText = "Your lender waves off the overdue ledger with a genial laugh and pours two glasses of amber cordial. " +
                "Halfway through the glass, an oily metallic tang sears the back of your throat.";
        effectText = "[#BAD]Gain a Poisoned Condition.[]\n" +
                "[#GOOD]Then discard this card.[]";
    }
}
