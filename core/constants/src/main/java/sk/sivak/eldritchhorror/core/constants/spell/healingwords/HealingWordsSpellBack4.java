package sk.sivak.eldritchhorror.core.constants.spell.healingwords;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class HealingWordsSpellBack4 extends AbstractSpellBack {

    public HealingWordsSpellBack4() {
        // That investigator loses 1 Health and 1 Sanity.
        addSpellEffect("0", new SpellEffectImpl("The broken chant sours the air around the cot, draining strength and peace of mind alike."));

        // No additional effect.
        addSpellEffect("1-2", new SpellEffectImpl("Unbroken rest returns color to tired cheeks, leaving the spell ready for another night."));

        // That investigator may discard a Cursed Condition.
        addSpellEffect("3+", new SpellEffectImpl("Silver harmony washes over the sleeper, snapping the dark hex that had clung to their heels."));
    }
}
