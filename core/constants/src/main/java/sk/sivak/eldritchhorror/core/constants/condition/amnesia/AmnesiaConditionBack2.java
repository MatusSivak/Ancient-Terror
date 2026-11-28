package sk.sivak.eldritchhorror.core.constants.condition.amnesia;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class AmnesiaConditionBack2 extends AbstractConditionBack {

    public AmnesiaConditionBack2() {
        title = "Wax and Ash";
        flavorText = "Black candle wax clings to your cuffs, and a sudden flash of memory brings back a cellar chant and an iron seal pressed into your palm. " +
                "Whatever answered your call now expects payment.";
        effectText = "[#BAD]Gain a Dark Pact Condition.[]\n" +
                "[#GOOD]Then discard this card.[]";
    }
}
