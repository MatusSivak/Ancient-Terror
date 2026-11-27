package sk.sivak.eldritchhorror.core.constants.spell.plumbthevoid;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class PlumbTheVoidSpellBack3 extends AbstractSpellBack {

    public PlumbTheVoidSpellBack3() {
        // The chosen investigator loses 1 Sanity and moves to a random space.
        addSpellEffect("0", new SpellEffectImpl("The coordinates drift at the last moment, spitting a dazed traveler out beneath unfamiliar skies."));

        // The chosen investigator loses 1 Sanity.
        addSpellEffect("1+", new SpellEffectImpl("One brief stride across the lightless gap reaches the destination, yet leaves the traveler trembling."));
    }
}
