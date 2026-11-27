package sk.sivak.eldritchhorror.core.constants.spell.healingwords;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class HealingWordsSpellBack2 extends AbstractSpellBack {

    public HealingWordsSpellBack2() {
        // That investigator loses 1 Health.
        addSpellEffect("0", new SpellEffectImpl("A jarring mispronunciation turns the lullaby harsh, leaving the resting patient stiff and sore."));

        // No additional effect.
        addSpellEffect("1", new SpellEffectImpl("Quiet, steady phrasing eases the night's recovery, asking nothing further in return."));

        // That investigator may discard 1 Illness or Injury Condition
        addSpellEffect("2+", new SpellEffectImpl("Deep, restorative warmth sweeps through aching limbs, purging even stubborn bodily afflictions."));

    }
}
