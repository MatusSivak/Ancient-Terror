package sk.sivak.eldritchhorror.core.constants.spell.fleshward;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class FleshWardSpellBack4 extends AbstractSpellBack {

    public FleshWardSpellBack4() {
        // If you rolled any 1's, discard this card.
        addSpellEffect("0", new SpellEffectImpl("The defensive syllables fracture under sudden pressure, on the verge of fading from memory."));

        // That investigator loses 1 Sanity.
        addSpellEffect("1-2", new SpellEffectImpl("Feeling bone lock rigid like stone saves the body, yet leaves the target deeply unnerved."));

        // Prevent that investigator from losing up to 4 Health instead.
        addSpellEffect("3+", new SpellEffectImpl("Fortress-thick resonance wraps your ally in unyielding armor, shrugging off a lethal blow."));
    }
}
