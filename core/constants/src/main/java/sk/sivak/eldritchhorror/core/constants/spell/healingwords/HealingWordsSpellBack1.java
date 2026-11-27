package sk.sivak.eldritchhorror.core.constants.spell.healingwords;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class HealingWordsSpellBack1 extends AbstractSpellBack {

    public HealingWordsSpellBack1() {
        // If you rolled any 1's, discard this card
        addSpellEffect("0", new SpellEffectImpl("The soothing verse falters into a dry whisper, risking the loss of its restorative cadence."));

        // No additional effect.
        addSpellEffect("1+", new SpellEffectImpl("Calm melody settles over the shelter, letting rest mend both weariness and dread without any catch."));

    }
}
