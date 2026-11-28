package sk.sivak.eldritchhorror.core.constants.spell.markingsofisis;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class MarkingsOfIsisSpellBack2 extends AbstractSpellBack {

    public MarkingsOfIsisSpellBack2() {
        // Discard this card unless you spend 1 Focus.
        addSpellEffect("0", new SpellEffectImpl("Without disciplined concentration, the sacred script begins to unravel."));

        // Lose 1 Sanity unless you spend 1 Focus.
        addSpellEffect("1", new SpellEffectImpl("Holding the shimmering aura steady wears on your nerves unless you center yourself."));

        // Gain 1 Focus.
        addSpellEffect("2+", new SpellEffectImpl("You breathe in rhythm with the golden script and feel your concentration sharpen."));
    }
}
