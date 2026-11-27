package sk.sivak.eldritchhorror.core.constants.spell.blessingofisis;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class BlessingOfIsisSpellBack3 extends AbstractSpellBack {

    public BlessingOfIsisSpellBack3() {
        // Lose 1 Sanity.
        addSpellEffect("0-1", new SpellEffectImpl("Distant temple bells reverberate inside your skull long after the final syllable fades into silence."));
        // The chosen investigator gains 1 Clue.
        addSpellEffect("2+", new SpellEffectImpl("An amber gleam reveals faint hieroglyphs in the dust, gifting your ally a vital piece of the puzzle."));
    }
}
