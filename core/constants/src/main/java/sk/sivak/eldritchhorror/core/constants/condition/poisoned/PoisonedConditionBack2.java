package sk.sivak.eldritchhorror.core.constants.condition.poisoned;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class PoisonedConditionBack2 extends AbstractConditionBack {

    public PoisonedConditionBack2() {
        title = "Blackened Veins";
        flavorText = "Dark, ink-colored veins creep up your throat and a bitter, sulfurous sweat soaks your collar. " +
                "You clench your jaw to keep upright, trying to hide how badly the toxin is wracking your frame.";
        effectText = "Test Strength. If you pass,\n" +
                "[#GOOD]discard this card.[]\n" +
                "If you fail, a horrified companion backs away, fearing the contagion.\n" +
                "[#BAD]discard 1 Ally Asset\n" +
                "and flip this card.[]";
    }
}
