package sk.sivak.eldritchhorror.core.constants.spell.banishment;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class BanishmentSpellBack3 extends AbstractSpellBack {

    public BanishmentSpellBack3() {
        // Resolve a Monster surge on the nearest space containing a Gate.
        addSpellEffect("0", new SpellEffectImpl("The repulsion seal inverts like a faulty valve, dragging fresh abominations out of the nearest breach instead."));
        // Lose 1 Sanity.
        addSpellEffect("1-2", new SpellEffectImpl("Brief, jagged silhouettes claw against the closing doorway, etching their shrieks deep into your nerves."));
        // Discard any number of Monsters on that space with total toughness equal to or less than your test result instead.
        addSpellEffect("3+", new SpellEffectImpl("A sweeping vortex of pale fire scours the threshold, sweeping every lesser intruder clean off the board."));
    }
}
