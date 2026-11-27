package sk.sivak.eldritchhorror.core.constants.spell.wither;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class WitherSpellBack2 extends AbstractSpellBack {

    public WitherSpellBack2() {
        // Discard this card unless you gain an Internal Injury Condition.
        addSpellEffect("0", new SpellEffectImpl("The crushing cadence misfires inside your own chest, leaving you to sever the spell or suffer deep bruising."));

        // Lose 1 Sanity.
        addSpellEffect("1", new SpellEffectImpl("Watching muscle and sinew slacken under unnatural decay turns your nerves ice-cold."));

        // You may reroll 1 die during the Strength test.
        addSpellEffect("2+", new SpellEffectImpl("A lingering pulse of weakness keeps the monster off-balance, opening a fresh chance to land a clean blow."));
    }
}
