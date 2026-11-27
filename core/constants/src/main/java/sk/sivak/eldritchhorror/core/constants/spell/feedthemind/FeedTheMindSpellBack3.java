package sk.sivak.eldritchhorror.core.constants.spell.feedthemind;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class FeedTheMindSpellBack3 extends AbstractSpellBack {

    public FeedTheMindSpellBack3() {
        // Discard this card unless you gain an Amnesia Condition.
        addSpellEffect("0", new SpellEffectImpl("The mental siphon pulls in reverse, threatening to wipe away your own recollections unless you abandon the rite."));
        // Lose 1 Sanity.
        addSpellEffect("1", new SpellEffectImpl("Sharp flashes of alien scholarship throb behind your temples long after the trance ends."));
        // No additional effect.
        addSpellEffect("2+", new SpellEffectImpl("Fresh insight settles cleanly like inked notes in a tidy ledger, leaving your mind calm and clear."));
    }
}
