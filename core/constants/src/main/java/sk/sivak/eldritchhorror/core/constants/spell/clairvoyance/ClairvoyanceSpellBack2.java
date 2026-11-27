package sk.sivak.eldritchhorror.core.constants.spell.clairvoyance;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class ClairvoyanceSpellBack2 extends AbstractSpellBack {

    public ClairvoyanceSpellBack2() {
        // Discard the chosen Clue.
        addSpellEffect("0", new SpellEffectImpl("Your clumsy astral reach disturbs the faraway site, scattering the fragile evidence before anyone can claim it."));
        // Lose 1 Sanity.
        addSpellEffect("1-2", new SpellEffectImpl("Stretching your awareness across leagues of dark terrain leaves your thoughts dizzy and unmoored."));
        // Gain 1 Clue.
        addSpellEffect("3+", new SpellEffectImpl("Along the edge of the vision, a second overlooked detail snaps into focus and lodges cleanly in your memory."));
    }
}
