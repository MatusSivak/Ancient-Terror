package sk.sivak.eldritchhorror.core.constants.spell.clairvoyance;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class ClairvoyanceSpellBack1 extends AbstractSpellBack {

    public ClairvoyanceSpellBack1() {
        // Discard this card unless you gain a Paranoia Condition.
        addSpellEffect("0", new SpellEffectImpl("Unseen gazes turn back toward your projected sight, threatening to plant relentless suspicion unless you sever the link."));
        // No additional effect.
        addSpellEffect("1-2", new SpellEffectImpl("Distance dissolves like morning mist as your remote vision settles cleanly over the distant scene."));
        // You may roll 1 additional die when resolving tests during the Research Encounter.
        addSpellEffect("3+", new SpellEffectImpl("Every scrap of paper and whispered rumor leaps into razor-sharp relief, giving you a clear edge."));
    }
}
