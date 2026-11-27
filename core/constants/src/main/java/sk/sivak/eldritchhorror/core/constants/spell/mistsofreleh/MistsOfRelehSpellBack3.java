package sk.sivak.eldritchhorror.core.constants.spell.mistsofreleh;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class MistsOfRelehSpellBack3 extends AbstractSpellBack {

    public MistsOfRelehSpellBack3() {
        // If you rolled any 1's, discard this card.
        addSpellEffect("0", new SpellEffectImpl("The conjured haze thins in a sudden crosswind, threatening to carry the incantation away with it."));

        // Lose 1 Sanity.
        addSpellEffect("1+", new SpellEffectImpl("Stepping through unnatural fog blurs sound and direction, leaving an eerie unease behind."));
    }
}
