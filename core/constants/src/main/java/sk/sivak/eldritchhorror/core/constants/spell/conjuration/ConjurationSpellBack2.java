package sk.sivak.eldritchhorror.core.constants.spell.conjuration;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class ConjurationSpellBack2 extends AbstractSpellBack {

    public ConjurationSpellBack2() {
        // Discard this card unless you discard 1 Item Asset.
        addSpellEffect("0", new SpellEffectImpl("The exchange stalls mid-transmutation, demanding either the formula itself or an existing piece of equipment as balance."));
        // Lose 1 Sanity.
        addSpellEffect("1", new SpellEffectImpl("Cold fingers seem to brush yours from the empty air as the newly formed object drops into your palm."));
        // You may gain any number of Item or Trinket Assets from the reserve with total value equal to or less than your test result.
        addSpellEffect("2+", new SpellEffectImpl("Shimmering outlines multiply across the workbench, letting you draw forth a whole cache of supplies."));
    }
}
