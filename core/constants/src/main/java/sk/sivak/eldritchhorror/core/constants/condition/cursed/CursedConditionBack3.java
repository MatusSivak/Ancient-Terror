package sk.sivak.eldritchhorror.core.constants.condition.cursed;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class CursedConditionBack3 extends AbstractConditionBack {

    public CursedConditionBack3() {
        title = "Contagious Malice";
        flavorText = "Clocks stop when you enter a parlor, and milk sours on the table beside you. " +
                "Worst of all, the shadow clinging to your coat has begun reaching for those who travel at your side.";
        effectText = "[#BAD]Another investigator of your choice\n" +
                "that does not have a Cursed Condition\n" +
                "gains a Cursed Condition.\n" +
                "Then flip this card.[]";
    }
}
