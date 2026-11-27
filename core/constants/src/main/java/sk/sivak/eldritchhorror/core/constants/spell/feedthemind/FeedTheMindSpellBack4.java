package sk.sivak.eldritchhorror.core.constants.spell.feedthemind;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class FeedTheMindSpellBack4 extends AbstractSpellBack {

    public FeedTheMindSpellBack4() {
        // Discard all Improvement tokens unless you discard this card.
        addSpellEffect("0", new SpellEffectImpl("A jarring feedback loop scrambles hard-earned training, forcing you to sacrifice the spell or lose your edge."));
        // The chosen investigator loses 1 Sanity.
        addSpellEffect("1-2", new SpellEffectImpl("Pouring raw expertise straight into an unprepared mind leaves your companion pale and shaken."));
        // The chosen investigator gains 1 Clue.
        addSpellEffect("3+", new SpellEffectImpl("Amidst the flood of sharpened instincts surfaces a concrete lead your companion can put to work at once."));
    }
}
