package sk.sivak.eldritchhorror.core.constants.spell.feedthemind;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class FeedTheMindSpellBack2 extends AbstractSpellBack {

    public FeedTheMindSpellBack2() {
        //  If you did not roll any 4's, discard this card.
        addSpellEffect("0", new SpellEffectImpl("The hypnotic cadence trails off into static, risking the complete loss of the mnemonic key."));
        // Lose 1 Sanity.
        addSpellEffect("1+", new SpellEffectImpl("Sharing another lifetime's instincts leaves strange habits and half-remembered voices echoing in your head."));
    }
}
