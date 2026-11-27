package sk.sivak.eldritchhorror.core.constants.spell.clairvoyance;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class ClairvoyanceSpellBack3 extends AbstractSpellBack {

    public ClairvoyanceSpellBack3() {
        // If you rolled any 1's, discard the nearest Clue on the game board.
        addSpellEffect("0", new SpellEffectImpl("Static and shadow fracture the scrying glass; one slip risks blotting out the nearest trail of evidence."));
        // Roll 1 less die when resolving tests during the Research Encounter.
        addSpellEffect("1-2", new SpellEffectImpl("The remote image blurs at the margins, making details frustratingly hard to read."));
        // No additional effect.
        addSpellEffect("3+", new SpellEffectImpl("Your second sight holds steady as polished quartz, revealing the distant ground without strain."));
    }
}
