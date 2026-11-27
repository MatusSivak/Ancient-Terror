package sk.sivak.eldritchhorror.core.constants.spell.shriveling;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class ShrivelingSpellBack3 extends AbstractSpellBack {

    public ShrivelingSpellBack3() {
        // Discard this card unless you gain a Poisoned Condition.
        addSpellEffect("0", new SpellEffectImpl("Blighted residue curls back over your skin, forcing you to abandon the spell or absorb its rot."));
        // Lose 1 Health.
        addSpellEffect("1-2", new SpellEffectImpl("Residual sparks numb your fingertips and leave a painful welt along your forearm."));
        // The chosen Monster loses 4 Health instead.
        addSpellEffect("3+", new SpellEffectImpl("A concentrated lance of ruin tears straight through the creature, collapsing its frame in an instant."));
    }
}
