package sk.sivak.eldritchhorror.core.constants.condition.cursed;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class CursedConditionBack4 extends AbstractConditionBack {

    public CursedConditionBack4() {
        title = "Blood Eclipse";
        flavorText = "A bruised halo forms around the moon, pulling at your pulse like a tide. " +
                "Under a crimson sky, the boundary between worlds grows paper-thin.";
        effectText = "If the Omen is on the red space of the track,\n" +
                "[#BAD]you are Devoured.[]\n" +
                "If the Omen is not on the red space of the track,\n" +
                "[#BAD]spawn 2 Gates.[]\n" +
                "[#GOOD]Then discard this card.[]";
    }
}
