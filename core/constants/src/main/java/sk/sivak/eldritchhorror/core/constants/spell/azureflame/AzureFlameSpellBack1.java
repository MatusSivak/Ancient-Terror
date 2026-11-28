package sk.sivak.eldritchhorror.core.constants.spell.azureflame;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class AzureFlameSpellBack1 extends AbstractSpellBack {

    public AzureFlameSpellBack1() {
        // If you rolled any 1's, discard this card.
        addSpellEffect("0", new SpellEffectImpl("The blue fire gutters and resists your grasp, slipping back into cold ash."));

        // Lose 1 Sanity.
        addSpellEffect("1", new SpellEffectImpl("Keeping the fierce azure blaze leashed drains the calm from your mind."));

        // No effect.
        addSpellEffect("2+", new SpellEffectImpl("Cold cobalt fire coils smoothly around your knuckles, obedient to your will."));
    }
}
