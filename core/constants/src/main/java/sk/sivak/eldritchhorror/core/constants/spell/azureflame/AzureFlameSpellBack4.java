package sk.sivak.eldritchhorror.core.constants.spell.azureflame;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class AzureFlameSpellBack4 extends AbstractSpellBack {

    public AzureFlameSpellBack4() {
        // Lose 2 Health unless you discard this card.
        addSpellEffect("0-1", new SpellEffectImpl("The banked flame erupts without warning, blistering everything within reach."));

        // Each Monster on your space or an adjacent space loses 1 Health.
        addSpellEffect("2+", new SpellEffectImpl("A ring of sapphire fire surges outward from your feet, singeing every foe nearby."));
    }
}
