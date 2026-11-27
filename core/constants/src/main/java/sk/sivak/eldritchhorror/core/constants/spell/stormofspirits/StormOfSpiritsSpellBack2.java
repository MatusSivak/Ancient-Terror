package sk.sivak.eldritchhorror.core.constants.spell.stormofspirits;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class StormOfSpiritsSpellBack2 extends AbstractSpellBack {

    public StormOfSpiritsSpellBack2() {
        // Lose 1 Sanity.
        addSpellEffect("0", new SpellEffectImpl("Unruly wraiths screech through your thoughts, refusing to bow until your nerves feel raw."));

        // If you defeat the Monster, you may spend 1 Sanity to gain 1 Clue.
        addSpellEffect("1+", new SpellEffectImpl("As the tempest batters your foe, keen-eyed phantoms stand ready to pluck secrets from its final breath."));
    }
}
