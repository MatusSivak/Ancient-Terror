package sk.sivak.eldritchhorror.core.constants.spell.wither;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class WitherSpellBack3 extends AbstractSpellBack {

    public WitherSpellBack3() {
        // If you rolled any 1's, discard this card.
        addSpellEffect("0", new SpellEffectImpl("The dry, rasping syllables stumble apart, threatening to fade from your mind before the fight ends."));

        // Lose 1 Health.
        addSpellEffect("1", new SpellEffectImpl("A dull cramp knots your forearm as the sap-draining force briefly turns inward."));

        // No additional effect.
        addSpellEffect("2+", new SpellEffectImpl("Grey fatigue washes cleanly over your opponent, leaving your own strength untouched."));
    }
}
