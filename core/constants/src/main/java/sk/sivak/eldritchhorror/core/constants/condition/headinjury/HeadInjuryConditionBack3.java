package sk.sivak.eldritchhorror.core.constants.condition.headinjury;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class HeadInjuryConditionBack3 extends AbstractConditionBack {

    public HeadInjuryConditionBack3() {
        title = "Shattered Discipline";
        flavorText = "A dull throbbing settles behind your forehead, dulling every reflex you spent years honing. " +
                "Names slip off your tongue, steady hands begin to shake, and lessons once second nature dissolve like chalk in the rain.";
        effectText = "[#BAD]Lose 1 Sanity\n" +
                "and discard all of your Improvements.[]\n" +
                "[#GOOD]Then discard this card.[]";
    }
}
