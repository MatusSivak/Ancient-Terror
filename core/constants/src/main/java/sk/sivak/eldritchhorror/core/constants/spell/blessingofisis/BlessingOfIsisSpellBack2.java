package sk.sivak.eldritchhorror.core.constants.spell.blessingofisis;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class BlessingOfIsisSpellBack2 extends AbstractSpellBack {

    public BlessingOfIsisSpellBack2() {
        // Lose 1 Health.
        addSpellEffect("0-2", new SpellEffectImpl("Calling down the old solar liturgy leaves your chest tight and your hands trembling with sudden exhaustion."));
        // Each investigator on your space that does not have a Blessed Condition may gain a Blessed Condition.
        addSpellEffect("3+", new SpellEffectImpl("A luminous hush washes across everyone gathered nearby, anointing each willing soul with quiet fortune."));
    }
}
