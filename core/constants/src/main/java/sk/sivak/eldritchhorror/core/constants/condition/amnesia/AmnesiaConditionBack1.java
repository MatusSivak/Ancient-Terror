package sk.sivak.eldritchhorror.core.constants.condition.amnesia;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class AmnesiaConditionBack1 extends AbstractConditionBack {

    public AmnesiaConditionBack1() {
        title = "Signed in Blank";
        flavorText = "A stamped promissory note slips from your coat lining, bearing your unmistakable signature and a staggering sum. " +
                "You have no idea who lent the money or where a single cent of it went.";
        effectText = "[#BAD]Gain a Debt Condition.[]\n" +
                "[#GOOD]Then discard this card.[]";
    }
}
