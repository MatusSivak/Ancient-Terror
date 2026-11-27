package sk.sivak.eldritchhorror.core.constants.spell.arcaneinsight;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class ArcaneInsightSpellBack4 extends AbstractSpellBack {

    public ArcaneInsightSpellBack4() {
        // That investigator loses 2 Sanity unless he has a Tome possession.
        addSpellEffect("0-2", new SpellEffectImpl("Too many centuries of buried lore press inward at once; without a written guide to filter the noise, reason buckles."));
        // No additional effect.
        addSpellEffect("3+", new SpellEffectImpl("The obscure notation yields effortlessly, leaving your thoughts sharp, steady, and untouched by the abyss."));
    }
}
