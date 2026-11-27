package sk.sivak.eldritchhorror.core.constants.spell.blessingofisis;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class BlessingOfIsisSpellBack4 extends AbstractSpellBack {

    public BlessingOfIsisSpellBack4() {
        // If you rolled any 1's, discard this card.
        addSpellEffect("0", new SpellEffectImpl("The ancient hymn falters on your tongue, hanging by a thread that any misstep could sever completely."));
        // The chosen investigator loses 1 Sanity.
        addSpellEffect("1", new SpellEffectImpl("The solemn chant strikes a dissonant chord, rattling your companion with an eerie, unearthly dread."));
        // The chosen investigator recovers 1 Health and 1 Sanity.
        addSpellEffect("2+", new SpellEffectImpl("Gentle amber light knits frayed nerves and bruised flesh alike, restoring calm strength to your ally."));
    }
}
