package sk.sivak.eldritchhorror.core.constants.condition.paranoia;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class ParanoiaConditionBack3 extends AbstractConditionBack {

    public ParanoiaConditionBack3() {
        title = "Eyes in the Crowd";
        flavorText = "Every overcoat on the boulevard seems to slow when you slow, and every folded newspaper conceals a pair of watching eyes. " +
                "In the clamor of the city streets, the certainty of being surrounded closes in like a vise.";
        effectText = "If you are on a City space, the press of watching strangers frays your mind.\n" +
                "[#BAD]Lose 2 Sanity.\n" +
                "Then flip this card.[]";
    }
}
