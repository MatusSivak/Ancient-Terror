package sk.sivak.eldritchhorror.core.constants.spell.azureflame;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class AzureFlameSpellBack2 extends AbstractSpellBack {

    public AzureFlameSpellBack2() {
        // Gain 1 Injury Condition unless you discard this card.
        addSpellEffect("0", new SpellEffectImpl("The restless sapphire blaze whips back across your sleeves and sears your skin."));

        // Lose 1 Health unless you gain 1 Injury Condition.
        addSpellEffect("1-2", new SpellEffectImpl("Channeling the white-hot arc leaves scorched lines across your palms."));

        // The nearest Monster loses 2 Health.
        addSpellEffect("3+", new SpellEffectImpl("You hurl a ribbon of blue fire into the distance, scorching a stalking horror."));
    }
}
