package sk.sivak.eldritchhorror.core.constants.spell.conjuration;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class ConjurationSpellBack4 extends AbstractSpellBack {

    public ConjurationSpellBack4() {
        // Discard this card unless you lose 3 Health.
        addSpellEffect("0", new SpellEffectImpl("Without enough ether to finish the craft, the circle claws violently for your own vitality to pay the debt."));
        // Lose 1 Health.
        addSpellEffect("1", new SpellEffectImpl("A thin cut opens across your palm as the finished object cools, claiming a drop of vital strength."));
        // No additional effect.
        addSpellEffect("2+", new SpellEffectImpl("Dust gathers, hardens, and gleams into solid form without asking a single ounce more of you."));
    }
}
