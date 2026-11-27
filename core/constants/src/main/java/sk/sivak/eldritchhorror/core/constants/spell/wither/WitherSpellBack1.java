package sk.sivak.eldritchhorror.core.constants.spell.wither;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class WitherSpellBack1 extends AbstractSpellBack {

    public WitherSpellBack1() {
        // Discard this card unless you lose 2 Sanity.
        addSpellEffect("0-1", new SpellEffectImpl("The draining hex curls back toward its caster, forcing you to let the spell die or suffer a jarring mental chill."));

        //  Lose 1 Sanity and gain +5 Strength during that encounter instead.
        addSpellEffect("2+", new SpellEffectImpl("A ferocious wave of decay saps the monster's vigor and floods your strike with terrifying might."));
    }
}
