package sk.sivak.eldritchhorror.core.constants.spell.healingwords;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class HealingWordsSpellBack3 extends AbstractSpellBack {

    public HealingWordsSpellBack3() {
        // That investigator loses 1 Sanity.
        addSpellEffect("0", new SpellEffectImpl("Restless murmurs seep into the quiet room, twisting peaceful slumber into cold night terrors."));

        // No additional effect.
        addSpellEffect("1", new SpellEffectImpl("Soft syllables keep dark thoughts at bay until morning arrives clear and untroubled."));

        // That investigator may discard 1 Madness Condition.
        addSpellEffect("2+", new SpellEffectImpl("A gentle stillness untangles knotted fears, clearing away the lingering shadows of madness."));

    }
}
