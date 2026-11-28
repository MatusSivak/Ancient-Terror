package sk.sivak.eldritchhorror.core.constants.spell.markingsofisis;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class MarkingsOfIsisSpellBack3 extends AbstractSpellBack {

    public MarkingsOfIsisSpellBack3() {
        // Lose 1 Health and 1 Sanity unless you discard this card.
        addSpellEffect("0-2", new SpellEffectImpl("The awakened sigils blaze too fiercely, searing both sinew and thought."));

        // If you do not have a Boon Condition, gain 1 Boon Condition.
        addSpellEffect("3+", new SpellEffectImpl("The ancient script answers your resolve with a rare and steady benediction."));
    }
}
