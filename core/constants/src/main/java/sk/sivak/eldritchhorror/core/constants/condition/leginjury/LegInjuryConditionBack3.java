package sk.sivak.eldritchhorror.core.constants.condition.leginjury;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class LegInjuryConditionBack3 extends AbstractConditionBack {

    public LegInjuryConditionBack3() {
        title = "Buckling Sinew";
        flavorText = "Halfway across the station concourse, your injured leg gives out beneath a sudden cramp. " +
                "Forcing yourself onward at speed will rip the healing tendon anew, unless you pause to let the spasm subside.";
        effectText = "[#BAD]Lose 2 Health[] unless you [#BAD]become Delayed.[]\n" +
                "[#BAD]Then flip this card.[]";
    }
}
