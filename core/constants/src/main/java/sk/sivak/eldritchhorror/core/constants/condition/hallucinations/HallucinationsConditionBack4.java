package sk.sivak.eldritchhorror.core.constants.condition.hallucinations;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class HallucinationsConditionBack4 extends AbstractConditionBack {

    public HallucinationsConditionBack4() {
        title = "Doorway to Nowhere";
        flavorText = "You turn a familiar brass knob and step not into the hallway, but onto a narrow catwalk suspended above a gulf of violet haze and spinning brass rings. " +
                "Behind you, the wooden doorframe shrinks to a pinpoint and vanishes.";
        effectText = "[#BAD]Gain a Lost in Time and Space Condition.[]\n" +
                "[#GOOD]Then discard this card.[]";
    }
}
