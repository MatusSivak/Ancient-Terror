package sk.sivak.eldritchhorror.core.constants.spell.instillbravery;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class InstillBraverySpellBack1 extends AbstractSpellBack {

    public InstillBraverySpellBack1() {
        // If you did not roll any 4's, discard this card.
        addSpellEffect("0", new SpellEffectImpl("The rallying verse catches in your throat, threatening to slip away if fate offers no mercy."));

        // Lose 1 Health.
        addSpellEffect("1+", new SpellEffectImpl("Lending iron nerve to a shaken soul drains the warmth straight from your own veins."));
    }
}
