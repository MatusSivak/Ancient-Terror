package sk.sivak.eldritchhorror.core.constants.spell.feedthemind;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class FeedTheMindSpellBack1 extends AbstractSpellBack {

    public FeedTheMindSpellBack1() {
        // Discard this card unless you lose 2 Sanity.
        addSpellEffect("0-2", new SpellEffectImpl("Borrowed recollections surge too fast through the conduit, leaving you to either break the spell or endure the mental shock."));
        // The chosen investigator may improve 1 additional skill of his choice.
        addSpellEffect("3+", new SpellEffectImpl("Centuries of disciplined craft unfold smoothly, honing a second talent alongside the first."));
    }
}
