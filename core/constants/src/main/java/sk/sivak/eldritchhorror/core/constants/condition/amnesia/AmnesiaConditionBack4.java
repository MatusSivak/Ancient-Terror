package sk.sivak.eldritchhorror.core.constants.condition.amnesia;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class AmnesiaConditionBack4 extends AbstractConditionBack {

    public AmnesiaConditionBack4() {
        title = "The Broken Charm";
        flavorText = "You wake with chalk dust under your fingernails and the splintered halves of an old ward in your pocket. " +
                "Whatever blight that talisman kept at bay has settled squarely onto your shoulders.";
        effectText = "[#BAD]Gain a Cursed Condition.[]\n" +
                "[#GOOD]Then discard this card.[]";
    }
}
