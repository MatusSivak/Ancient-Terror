package sk.sivak.eldritchhorror.core.constants.spell.stormofspirits;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class StormOfSpiritsSpellBack4 extends AbstractSpellBack {

    public StormOfSpiritsSpellBack4() {
        // Lose 1 Health and 1 Sanity unless you discard this card.
        addSpellEffect("0", new SpellEffectImpl("Hostile specters whirl inward with icy talons, forcing you to sever the summons or endure their wrath."));

        // If you defeat the Monster, recover 1 Health or 1 Sanity.
        addSpellEffect("1+", new SpellEffectImpl("Should the beast fall, the departing tempest sweeps a bright surge of borrowed vitality back into you."));
    }
}
