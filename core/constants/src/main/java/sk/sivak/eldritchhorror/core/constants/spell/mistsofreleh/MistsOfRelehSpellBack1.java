package sk.sivak.eldritchhorror.core.constants.spell.mistsofreleh;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class MistsOfRelehSpellBack1 extends AbstractSpellBack {

    public MistsOfRelehSpellBack1() {
        // Lose 1 Health and 1 Sanity.
        addSpellEffect("0-1", new SpellEffectImpl("Bitter, icy vapor curls into your throat and dims your lantern, chilling body and spirit alike."));

        // No additional effects.
        addSpellEffect("2+", new SpellEffectImpl("A cool silver veil drifts silently across the street, masking your footsteps without a trace of harm."));

    }
}
