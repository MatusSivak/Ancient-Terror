package sk.sivak.eldritchhorror.core.constants.spell.astraltravel;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class AstralTravelSpellBack2 extends AbstractSpellBack {

    public AstralTravelSpellBack2() {
        // Lose 2 Sanity unless you discard this card.
        addSpellEffect("0-1", new SpellEffectImpl("The current twists and blurs until every landmark looks like a mirage."));

        // You are no longer Delayed and gain 1 Focus.
        addSpellEffect("2+", new SpellEffectImpl("You step cleanly across the seam of hours and arrive steady and clearheaded."));
    }
}
