package sk.sivak.eldritchhorror.core.constants.condition.blessed;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class BlessedConditionBack4 extends AbstractConditionBack {

    public BlessedConditionBack4() {
        title = "Fortune's Ward";
        flavorText = "Every locked door yields a half-turn sooner, and every narrow escape breaks cleanly your way. " +
                "Some unseen providence has tipped the scales in favor of your circle.";
        effectText = "[#GOOD]You or another investigator\n" +
                "gain Boon Condition.\n" +
                "Then flip this card.[]";
    }
}
