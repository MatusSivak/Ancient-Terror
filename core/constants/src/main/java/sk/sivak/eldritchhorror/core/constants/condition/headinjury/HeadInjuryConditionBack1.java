package sk.sivak.eldritchhorror.core.constants.condition.headinjury;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class HeadInjuryConditionBack1 extends AbstractConditionBack {

    public HeadInjuryConditionBack1() {
        title = "Sudden Hemorrhage";
        flavorText = "Without warning, a thunderclap bursts behind your brow and the street pitches sideways like a listing steamer. " +
                "You drop to one knee, taste copper on your tongue, and wake shivering on the cobbles with half an hour gone.";
        effectText = "[#BAD]Lose 3 Health.[]\n" +
                "[#GOOD]Then discard this card.[]";
    }
}
