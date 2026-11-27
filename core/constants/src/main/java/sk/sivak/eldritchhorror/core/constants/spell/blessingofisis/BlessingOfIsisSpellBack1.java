package sk.sivak.eldritchhorror.core.constants.spell.blessingofisis;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class BlessingOfIsisSpellBack1 extends AbstractSpellBack {

    public BlessingOfIsisSpellBack1() {
        // The chosen investigator gains 1 Cursed Condition.
        addSpellEffect("0", new SpellEffectImpl("The sacred incense turns acrid and black, twisting the invocation into a bitter omen that clings to your ally."));
        // Lose 1 Sanity.
        addSpellEffect("1", new SpellEffectImpl("A blinding radiance floods the room, briefly overwhelming your senses with the weight of ancient majesty."));
        // No additional effects.
        addSpellEffect("2+", new SpellEffectImpl("Golden warmth settles quietly over the circle like desert sunlight at dawn, steady and unburdened."));
    }
}
