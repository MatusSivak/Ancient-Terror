package sk.sivak.eldritchhorror.core.constants.spell.instillbravery;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class InstillBraverySpellBack4 extends AbstractSpellBack {

    public InstillBraverySpellBack4() {
        // If you rolled any 1's, discard this card.
        addSpellEffect("0", new SpellEffectImpl("Panic swallows the incantation mid-breath, leaving the charm fragile and ready to dissolve."));

        // That investigator loses 1 Health.
        addSpellEffect("1-2", new SpellEffectImpl("Steel-tight adrenaline locks every muscle against fear, leaving the target bruised and winded."));

        // Prevent that investigator from losing up to 4 Sanity instead.
        addSpellEffect("3+", new SpellEffectImpl("Bright, defiant resolve blazes through the dread, shielding the mind from a shattering shock."));
    }
}
