package sk.sivak.eldritchhorror.core.constants.condition.poisoned;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class PoisonedConditionBack1 extends AbstractConditionBack {

    public PoisonedConditionBack1() {
        title = "The Apothecary's Price";
        flavorText = "Dark numbness creeps up your wrists while every ordinary tonic fails to touch the venom. " +
                "Only a well-connected city apothecary keeps the rare antidote under lock and key, and his terms are steep.";
        effectText = "If you are on a City space, test Influence-1. If you pass,\n" +
                "[#GOOD]discard this card.[]\n" +
                "If you fail, your purse falls short of the apothecary's fee.\n" +
                "You may [#BAD]gain a Debt Condition[] to [#GOOD]discard this card.[]\n" +
                "[#BAD]Then flip this card.[]";
    }
}
