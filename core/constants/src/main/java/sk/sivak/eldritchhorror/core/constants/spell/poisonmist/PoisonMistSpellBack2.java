package sk.sivak.eldritchhorror.core.constants.spell.poisonmist;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class PoisonMistSpellBack2 extends AbstractSpellBack {

    public PoisonMistSpellBack2() {
        // If you rolled any 1's, discard this card.
        addSpellEffect("0", new SpellEffectImpl("The noxious formula fizzles in the damp air, risking a complete breakdown of the recipe."));
        // Lose 1 Sanity.
        addSpellEffect("1+", new SpellEffectImpl("The ghastly hiss of dissolving monsters lingers in your memory long after the air clears."));
    }
}
