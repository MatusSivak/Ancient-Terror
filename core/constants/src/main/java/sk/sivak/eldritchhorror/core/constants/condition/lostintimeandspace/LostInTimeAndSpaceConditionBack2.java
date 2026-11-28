package sk.sivak.eldritchhorror.core.constants.condition.lostintimeandspace;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class LostInTimeAndSpaceConditionBack2 extends AbstractConditionBack {

    public LostInTimeAndSpaceConditionBack2() {
        title = "Crooked Geometry";

        flavorText = "You stand upon a desolate terrace of black basalt where impossible angles bend the starlight into spiral corridors. " +
                "Scratching a half-remembered formula into the dust, you attempt to fold the geometry back toward home.";

        effectText = "Test Lore-1. If you pass,\n" +
                "[#GOOD]place your investigator on a space of your choice.[]\n" +
                "If you fail, [#BAD]spawn 1 Gate and place your Investigator on that space.\n" +
                "Then encounter that Gate.[]\n" +
                "[#GOOD]Then discard this card.[]";
    }
}
