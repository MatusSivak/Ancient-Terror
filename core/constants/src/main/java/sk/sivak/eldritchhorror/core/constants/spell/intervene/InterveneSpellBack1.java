package sk.sivak.eldritchhorror.core.constants.spell.intervene;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class InterveneSpellBack1 extends AbstractSpellBack {

    public InterveneSpellBack1() {
        // If you rolled any 1's, discard this card.
        addSpellEffect("0", new SpellEffectImpl("Your distant tether frays in the static, risking the loss of the guiding phrase altogether."));

        //  Lose 1 Sanity.
        addSpellEffect("1-2", new SpellEffectImpl("Watching your ally trade blows across miles of darkness leaves your own nerves ragged."));

        //  No additional effect.
        addSpellEffect("3+", new SpellEffectImpl("Your distant aid lands right on the beat, lending crisp momentum without a hint of strain."));
    }
}
