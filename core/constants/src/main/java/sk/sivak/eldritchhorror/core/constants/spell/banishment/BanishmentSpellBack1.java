package sk.sivak.eldritchhorror.core.constants.spell.banishment;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class BanishmentSpellBack1 extends AbstractSpellBack {

    public BanishmentSpellBack1() {
        // If you rolled any 1's, discard this card.
        addSpellEffect("0", new SpellEffectImpl("The chalk circle flickers and sputters; one false cadence could snap the binding phrase from your memory for good."));
        // Lose 1 Sanity.
        addSpellEffect("1+", new SpellEffectImpl("As the threshold slams shut across the distance, an impossible geometry lingers painfully behind your eyelids."));
    }
}
