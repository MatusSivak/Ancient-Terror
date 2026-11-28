package sk.sivak.eldritchhorror.core.constants.condition.backinjury;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class BackInjuryConditionBack1 extends AbstractConditionBack {

    public BackInjuryConditionBack1() {
        title = "Brand in the Dark";
        flavorText = "Feverish agony tears between your shoulder blades all night, as though a white-hot stylus were scoring your skin.";
        effectText = "[#BAD]Lose 2 Health and 2 Sanity.[]\n" +
                "At daybreak, a mirror reveals blistered geometric runes burned along your spine (Test Lore-1).\n" +
                "If you pass, [#GOOD]gain 1 Clue.\n" +
                "Then discard this card.[]";
    }
}
