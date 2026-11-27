package sk.sivak.eldritchhorror.core.constants.spell.fleshward;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class FleshWardSpellBack1 extends AbstractSpellBack {

    public FleshWardSpellBack1() {
        // If you did not roll any 4's, discard this card.
        addSpellEffect("0", new SpellEffectImpl("The protective rune cools into lifeless grey marks, threatening to vanish from your repertoire if luck fails."));

        // Lose 1 Sanity.
        addSpellEffect("1+", new SpellEffectImpl("Watching skin briefly ripple like hammered iron turns your stomach even as the blow glances harmlessly off."));
    }
}
