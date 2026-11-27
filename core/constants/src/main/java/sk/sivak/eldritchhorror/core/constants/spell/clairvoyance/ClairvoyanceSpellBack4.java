package sk.sivak.eldritchhorror.core.constants.spell.clairvoyance;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class ClairvoyanceSpellBack4 extends AbstractSpellBack {

    public ClairvoyanceSpellBack4() {
        // If you rolled any 1's, discard this card.
        addSpellEffect("0", new SpellEffectImpl("The crystal surface clouds over with soot-dark haze, threatening to extinguish the technique altogether."));
        // Lose 1 Sanity unless you gain a Paranoia Condition.
        addSpellEffect("1", new SpellEffectImpl("Shapes move just behind the edge of your scrying mirror, whispering that someone is watching you in return."));
        // Spawn 1 Clue.
        addSpellEffect("2+", new SpellEffectImpl("As your gaze sweeps the horizon, a fresh anomaly glints elsewhere on the map, ripe for investigation."));
    }
}
