package sk.sivak.eldritchhorror.core.constants.spell.astraltravel;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class AstralTravelSpellBack3 extends AbstractSpellBack {

    public AstralTravelSpellBack3() {
        // Move to a random space unless you discard this card.
        addSpellEffect("0", new SpellEffectImpl("The tether snaps in the empty dark, hurling you toward an unfamiliar shore."));

        // Lose 1 Sanity.
        addSpellEffect("1", new SpellEffectImpl("Crossing the starless interval leaves a cold ache behind your temples."));

        // Discard a Detained Condition.
        addSpellEffect("2+", new SpellEffectImpl("Iron bars and locked doors mean nothing to a traveler who walks between moments."));
    }
}
