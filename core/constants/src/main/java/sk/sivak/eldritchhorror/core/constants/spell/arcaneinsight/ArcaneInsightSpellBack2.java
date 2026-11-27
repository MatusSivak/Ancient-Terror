package sk.sivak.eldritchhorror.core.constants.spell.arcaneinsight;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class ArcaneInsightSpellBack2 extends AbstractSpellBack {

    public ArcaneInsightSpellBack2() {
        // THAT investigator gains an Amnesia Condition unless he has a Tome possession.
        addSpellEffect("0", new SpellEffectImpl("The cipher snaps shut with a hollow chime, threatening to scour recent memories from an unshielded mind."));
        // THAT investigator loses 1 Sanity for each Clue he has unless he has a Tome possession.
        addSpellEffect("1-2", new SpellEffectImpl("Every fragment of evidence begins whispering at once, a chorus only a proper reference work can keep in order."));
        // No additional effect.
        addSpellEffect("3+", new SpellEffectImpl("Like lantern light over a dusty index, the hidden pattern settles cleanly into place without a single tremor."));
    }
}
