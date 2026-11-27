package sk.sivak.eldritchhorror.core.constants.spell.stormofspirits;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class StormOfSpiritsSpellBack3 extends AbstractSpellBack {

    public StormOfSpiritsSpellBack3() {
        // Lose 1 Health
        addSpellEffect("0", new SpellEffectImpl("The freezing whirlwind slices back across your own shoulders before tearing loose into the dark."));

        // For each Health you lose from the test, you may spend 1 Sanity. That Monster loses 1 Health for each Sanity you spend.
        addSpellEffect("1+", new SpellEffectImpl("Fierce guardian shades circle close, poised to answer every drop of your blood with vengeful fury."));
    }
}
