package sk.sivak.eldritchhorror.core.constants.spell.fleshward;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class FleshWardSpellBack3 extends AbstractSpellBack {

    public FleshWardSpellBack3() {
        // That investigator gains 1 Illness Condition.
        addSpellEffect("0", new SpellEffectImpl("The distorted charm sours the humors beneath the skin, leaving the target feverish and weak."));

        // Lose 1 Sanity.
        addSpellEffect("1", new SpellEffectImpl("Rewriting living tissue for even a second leaves an unsettling chill crawling up your spine."));

        // No additional effect.
        addSpellEffect("2+", new SpellEffectImpl("The barrier snaps into place right on cue, turning aside the harm with effortless precision."));
    }
}
