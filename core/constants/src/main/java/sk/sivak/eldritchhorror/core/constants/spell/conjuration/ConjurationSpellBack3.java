package sk.sivak.eldritchhorror.core.constants.spell.conjuration;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class ConjurationSpellBack3 extends AbstractSpellBack {

    public ConjurationSpellBack3() {
        // Discard this card and each Item possession you have.
        addSpellEffect("0", new SpellEffectImpl("The transmutation reverses in a blinding flash, reducing both the ritual scroll and every carried item to fine dust."));
        // Lose 1 Sanity.
        addSpellEffect("1-3", new SpellEffectImpl("The boundary between thought and solid matter blurs uncomfortably as the summoning finishes."));
        // You may gain 1 Artifact instead of gaining an Asset.
        addSpellEffect("4+", new SpellEffectImpl("Rather than ordinary supplies, the resonant sigils tug a priceless relic out of forgotten vaults."));
    }
}
