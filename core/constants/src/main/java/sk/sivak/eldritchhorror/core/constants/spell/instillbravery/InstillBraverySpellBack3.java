package sk.sivak.eldritchhorror.core.constants.spell.instillbravery;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class InstillBraverySpellBack3 extends AbstractSpellBack {

    public InstillBraverySpellBack3() {
        // That investigator gains 1 Madness Condition.
        addSpellEffect("0", new SpellEffectImpl("Forcing false courage onto a frayed mind snaps its delicate balance into lasting delusion."));

        // Lose 1 Health.
        addSpellEffect("1", new SpellEffectImpl("A sudden nosebleed and heavy pulse mark the physical cost of shielding another's resolve."));

        // No additional effect.
        addSpellEffect("2+", new SpellEffectImpl("Quiet determination takes hold in an instant, steadying breath and hand without any price."));
    }
}
