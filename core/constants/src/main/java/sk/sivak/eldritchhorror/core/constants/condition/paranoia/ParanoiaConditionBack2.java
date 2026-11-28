package sk.sivak.eldritchhorror.core.constants.condition.paranoia;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class ParanoiaConditionBack2 extends AbstractConditionBack {

    public ParanoiaConditionBack2() {
        title = "Stolen Evidence";
        flavorText = "Convinced the shopkeeper is hiding something meant to ruin you, you sweep an unmarked parcel off the counter while his back is turned. " +
                "A sharp brass whistle splits the street before you reach the corner.";
        effectText = "[#GOOD]Gain one random Item from the deck.[]\n" +
                "Then, slip past the pursuing constables (Test Observation).\n" +
                "If your test result is less than the value of the Item you gained,\n" +
                "[#BAD]discard that Item and gain a Detained Condition.[]\n" +
                "[#GOOD]Then discard this card.[]";
    }
}
