package sk.sivak.eldritchhorror.core.constants.condition.detained;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class DetainedConditionBack2 extends AbstractConditionBack {

    public DetainedConditionBack2() {
        title = "Night Shift";
        flavorText = "Your jailers hammer you with questions until dawn, offering nothing but a bare bulb and a cold bench. " +
                "Your only chance is to talk the weary turnkey into looking the other way before the next shift arrives.";
        effectText = "[#BAD]Spend 1 Clue[] or test Influence-1. If you fail,\n" +
                "the interrogators drag you into the cellar and leave you broken in the dark.\n" +
                "[#BAD]Lose 2 Health and 2 Sanity.[]\n" +
                "[#GOOD]Then, discard this card.[]";
    }
}
