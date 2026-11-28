package sk.sivak.eldritchhorror.core.constants.condition.blessed;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class BlessedConditionBack1 extends AbstractConditionBack {

    public BlessedConditionBack1() {
        title = "Shared Grace";
        flavorText = "A quiet certainty steadies your voice when the shadows close in. " +
                "Passing a worn silver keepsake to a weary companion, you feel that same shelter settle over them.";
        effectText = "[#GOOD]Another investigator of your choice\n" +
                "that does not have a Blessed Condition\n" +
                "gains a Blessed Condition.\n" +
                "Then flip this card.[]";
    }
}
