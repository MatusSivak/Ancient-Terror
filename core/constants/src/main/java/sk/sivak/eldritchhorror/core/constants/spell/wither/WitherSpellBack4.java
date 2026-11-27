package sk.sivak.eldritchhorror.core.constants.spell.wither;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class WitherSpellBack4 extends AbstractSpellBack {

    public WitherSpellBack4() {
        // Gain 1 Illness Condition.
        addSpellEffect("0", new SpellEffectImpl("The blighted mist clings to your own breath, planting a deep, shivering sickness in your chest."));

        // Lose 1 Health.
        addSpellEffect("1", new SpellEffectImpl("Channeling rot leaves your knuckles chalk-pale and your energy noticeably depleted."));

        // Reduce the Monster's damage by 1 to a minimum of 1.
        addSpellEffect("2+", new SpellEffectImpl("The monster's limbs stiffen and sag under the hex, taking the lethal sting out of its retaliation."));
    }
}
