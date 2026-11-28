package sk.sivak.eldritchhorror.core.constants.condition.amnesia;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class AmnesiaConditionBack3 extends AbstractConditionBack {

    public AmnesiaConditionBack3() {
        title = "Warrant at Dawn";
        flavorText = "Two detectives wait on the boardinghouse steps with a stack of witness statements and a brass key found at a ransacked museum. " +
                "You cannot account for last Tuesday, and they are taking you in.";
        effectText = "[#BAD]Gain a Detained Condition.[]\n" +
                "[#GOOD]Then discard this card.[]";
    }
}
