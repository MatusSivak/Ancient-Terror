package sk.sivak.eldritchhorror.core.constants.condition.cursed;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class CursedConditionBack5 extends AbstractConditionBack {

    public CursedConditionBack5() {
        title = "Salt in the Veins";
        flavorText = "Brine coats your lips even miles inland, and your skin tightens with a cold, iridescent sheen. " +
                "A muffled roar of surf pulses inside your skull, calling you beneath the waves.";
        effectText = "If you are on a Sea space, the abyssal transformation claims you completely,\n" +
                "[#BAD]you are devoured.[]\n" +
                "If you are not on a Sea space, the violent spasm tears through your body.\n" +
                "[#BAD]Lose 3 Health[]\n" +
                "and [#GOOD]discard this card.[]";
    }
}
