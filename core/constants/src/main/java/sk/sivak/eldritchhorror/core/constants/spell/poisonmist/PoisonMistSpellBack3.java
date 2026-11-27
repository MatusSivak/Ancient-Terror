package sk.sivak.eldritchhorror.core.constants.spell.poisonmist;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class PoisonMistSpellBack3 extends AbstractSpellBack {

    public PoisonMistSpellBack3() {
        // Discard this card unless you lose 2 Health.
        addSpellEffect("0", new SpellEffectImpl("The cauldron of fumes turns hungry, forcing you to either abandon the spell or choke down its venom."));
        // Lose 1 Health.
        addSpellEffect("1", new SpellEffectImpl("Acidity burns the back of your throat as you force the green cloud away from your face."));
        // Each Monster remaining on your space loses 1 Health.
        addSpellEffect("2+", new SpellEffectImpl("Stubborn pockets of caustic vapor hang low to the cobblestones, continuing to eat at every surviving beast."));
    }
}
