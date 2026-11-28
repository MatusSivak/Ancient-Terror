package sk.sivak.eldritchhorror.core.constants.condition.darkpact;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class DarkPactConditionBack2 extends AbstractConditionBack {

    public DarkPactConditionBack2() {
        title = "Names in the Margin";
        flavorText = "In a fever dream, a gaunt clerk in moth-eaten wool opens a black register and guides your numb hand across the page. " +
                "You wake tasting ink, realizing you have signed your allies as collateral.";
        effectText = "[#BAD]Each other investigator\n" +
                "gains a Cursed Condition\n" +
                "unless he gains a Dark Pact Condition.[]\n" +
                "[#GOOD]Then discard this card.[]";
    }
}
