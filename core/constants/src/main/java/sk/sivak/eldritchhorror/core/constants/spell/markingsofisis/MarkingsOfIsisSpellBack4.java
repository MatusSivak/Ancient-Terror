package sk.sivak.eldritchhorror.core.constants.spell.markingsofisis;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class MarkingsOfIsisSpellBack4 extends AbstractSpellBack {

    public MarkingsOfIsisSpellBack4() {
        // Discard this card unless you discard 1 Improvement token.
        addSpellEffect("0", new SpellEffectImpl("Borrowed mastery demands a steep toll from the skills you worked to build."));

        // Lose 1 Sanity unless you discard 1 Improvement token.
        addSpellEffect("1", new SpellEffectImpl("The glowing script feeds on your poise unless you surrender hard-won training."));

        // You may spend 1 Sanity to improve 1 skill of your choice.
        addSpellEffect("2+", new SpellEffectImpl("You open your mind to the ancient script, trading quiet peace for sharper skill."));
    }
}
