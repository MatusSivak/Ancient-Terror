package sk.sivak.eldritchhorror.core.constants.condition.righteous;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class RighteousConditionBack4 extends AbstractConditionBack {

    public RighteousConditionBack4() {
        title = "Deadly Volley";
        flavorText = "When a hulking nightmare bursts from the fog-choked alley, you do not flinch or give ground. " +
                "Bracing your aim against an iron lamp-post, you unleash a merciless volley that tears straight through the abomination's hide.";
        effectText = "[#GOOD]One Monster of your choice loses five Health.[]\n" +
                "[#BAD]Then discard this card.[]";
    }
}
