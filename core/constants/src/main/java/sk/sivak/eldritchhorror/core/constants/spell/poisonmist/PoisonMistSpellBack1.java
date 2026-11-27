package sk.sivak.eldritchhorror.core.constants.spell.poisonmist;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class PoisonMistSpellBack1 extends AbstractSpellBack {

    public PoisonMistSpellBack1() {
        // Gain a Poisoned Condition.
        addSpellEffect("0", new SpellEffectImpl("A shift in the night breeze drives the emerald fume straight back into your own lungs."));
        // Lose 1 Health.
        addSpellEffect("1-2", new SpellEffectImpl("Stray wisps of biting vapor blister your knuckles as the lethal cloud rolls outward."));
        // Add 2 successes to your test result.
        addSpellEffect("3+", new SpellEffectImpl("A dense wall of corrosive haze surges across the square, felling even tougher horrors in its path."));
    }
}
