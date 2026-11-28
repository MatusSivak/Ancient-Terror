package sk.sivak.eldritchhorror.core.constants.condition.leginjury;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class LegInjuryConditionBack1 extends AbstractConditionBack {

    public LegInjuryConditionBack1() {
        title = "Creeping Gangrene";
        flavorText = "When you roll up your trouser cuff to change the dressing, angry crimson veins spiderweb up from your swollen calf. " +
                "A clammy fever settles into your bones before you can even fetch fresh linen.";
        effectText = "[#BAD]Gain an Illness Condition.[]\n" +
                "[#GOOD]Then discard this card.[]";
    }
}
