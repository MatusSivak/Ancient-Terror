package sk.sivak.eldritchhorror.core.constants.spell.intervene;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class InterveneSpellBack3 extends AbstractSpellBack {

    public InterveneSpellBack3() {
        // That investigator gains 1 Injury Condition unless you discard this card.
        addSpellEffect("0", new SpellEffectImpl("A mistimed pulse throws off your companion's footing, risking a nasty wound unless you cut the charm loose."));

        // That investigator loses 1 Sanity.
        addSpellEffect("1-2", new SpellEffectImpl("Phantom whispers crowd your ally's ears as borrowed force steadies their aim."));

        //  That investigator rolls 1 additional die when resolving the Strength test during the encounter.
        addSpellEffect("3+", new SpellEffectImpl("Perfectly synchronized power guides your partner's hand, adding extra weight to the decisive blow."));
    }
}
