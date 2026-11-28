package sk.sivak.eldritchhorror.core.constants.condition.righteous;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class RighteousConditionBack3 extends AbstractConditionBack {

    public RighteousConditionBack3() {
        title = "Unbroken Resolve";
        flavorText = "Standing soaked beneath a thunder-racked sky, you look straight into the encroaching dark and feel every tremor leave your hands. " +
                "Nothing out there will bend your spirit tonight; you emerge steadier, sharper, and wholly renewed.";
        effectText = "[#GOOD]Discard any number of your Conditions[]\n" +
                "or [#GOOD]improve 2 skills of your choice.[]\n" +
                "[#BAD]Then discard this card.[]";
    }
}
