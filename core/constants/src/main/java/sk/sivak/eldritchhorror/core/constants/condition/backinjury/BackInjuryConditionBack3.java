package sk.sivak.eldritchhorror.core.constants.condition.backinjury;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class BackInjuryConditionBack3 extends AbstractConditionBack {

    public BackInjuryConditionBack3() {
        title = "Crushed Vertebra";
        flavorText = "Your spine gives out with a sickening pop beneath the weight of your satchel. " +
                "Barely able to stand upright, you must leave almost everything behind.";
        effectText = "[#BAD]Discard all but 1 of your Item possessions.[]\n" +
                "[#GOOD]Then discard this card.[]";
    }
}
