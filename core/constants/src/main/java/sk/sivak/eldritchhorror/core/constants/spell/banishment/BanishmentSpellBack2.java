package sk.sivak.eldritchhorror.core.constants.spell.banishment;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class BanishmentSpellBack2 extends AbstractSpellBack {

    public BanishmentSpellBack2() {
        // Lose 2 Sanity unless you discard this card.
        addSpellEffect("0-2", new SpellEffectImpl("A cold pressure pushes back through the rift, forcing a grim choice between your composure and the fragile ward."));
        // Discard 1 additional Monster on that space with toughness equal to or less than your test result.
        addSpellEffect("3+", new SpellEffectImpl("A second thunderclap rips through the dimensional seam, hurling another prowling horror back into the outer dark."));
    }
}
