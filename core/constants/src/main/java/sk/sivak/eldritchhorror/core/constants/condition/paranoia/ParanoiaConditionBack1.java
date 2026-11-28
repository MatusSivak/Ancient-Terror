package sk.sivak.eldritchhorror.core.constants.condition.paranoia;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class ParanoiaConditionBack1 extends AbstractConditionBack {

    public ParanoiaConditionBack1() {
        title = "Sudden Ambush";
        flavorText = "A floorboard creaks behind you and a sudden certainty floods your chest: everyone in this room is in on the plot. " +
                "You overturn the table and lash out blindly before anyone can talk you down, sending a loyal companion fleeing.";
        effectText = "[#BAD]Each other investigator\n" +
                "on your space loses 2 Health\n" +
                "and you discard one Ally.\n" +
                "Then flip this card.[]";
    }
}
