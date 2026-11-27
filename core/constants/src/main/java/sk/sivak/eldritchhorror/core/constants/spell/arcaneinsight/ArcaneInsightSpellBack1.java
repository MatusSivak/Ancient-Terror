package sk.sivak.eldritchhorror.core.constants.spell.arcaneinsight;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class ArcaneInsightSpellBack1 extends AbstractSpellBack {

    public ArcaneInsightSpellBack1() {
        // Discard this card unless YOU have a Tome possession.
        addSpellEffect("0", new SpellEffectImpl("The ink-dark script refuses to hold its shape; without a bound treatise to anchor the formula, the rite threatens to unravel."));
        // Lose 1 Sanity.
        addSpellEffect("1-2", new SpellEffectImpl("A sudden torrent of forbidden footnotes crowds behind your eyes, leaving an ache no sleep will quiet."));
        // If THAT investigator has a Tome possession, he gains 1 Spell.
        addSpellEffect("3+", new SpellEffectImpl("Hidden margins flare with silver light, offering a deeper incantation to anyone carrying the right volume."));
    }
}
