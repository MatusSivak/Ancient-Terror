package sk.sivak.eldritchhorror.core.constants.condition.poisoned;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class PoisonedConditionBack3 extends AbstractConditionBack {

    public PoisonedConditionBack3() {
        title = "Nightshade Delirium";
        flavorText = "The strange venom seeps into your optic nerves, making gaslights bloom into violet halos and shadows peel off the plaster like living soot. " +
                "You clench your fists and force your thoughts back to solid ground.";
        effectText = "Test Will-1. If you pass,\n" +
                "[#GOOD]discard this card.[]\n" +
                "If you fail,\n" +
                "[#BAD]gain a Hallucinations Condition\n" +
                "and flip this card.[]";
    }
}
