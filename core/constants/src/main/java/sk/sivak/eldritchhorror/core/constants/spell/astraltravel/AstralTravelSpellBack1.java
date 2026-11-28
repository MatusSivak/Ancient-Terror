package sk.sivak.eldritchhorror.core.constants.spell.astraltravel;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class AstralTravelSpellBack1 extends AbstractSpellBack {

    public AstralTravelSpellBack1() {
        // If you rolled any 1's, discard this card.
        addSpellEffect("0", new SpellEffectImpl("Midway through the silver dark, the syllable of return slips from your tongue."));

        // Lose 1 Sanity.
        addSpellEffect("1", new SpellEffectImpl("The starlit rift clings behind your eyes, humming long after you land."));

        // You may move to an adjacent space of your choice.
        addSpellEffect("2+", new SpellEffectImpl("The corridor of light folds back on itself, opening a second threshold."));
    }
}
