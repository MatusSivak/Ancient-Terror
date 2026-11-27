package sk.sivak.eldritchhorror.core.constants.spell.voiceofra;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class VoiceOfRaSpellBack3 extends AbstractSpellBack {

    public VoiceOfRaSpellBack3() {
        // Discard this card unless you spend 1 Focus.
        addSpellEffect("0", new SpellEffectImpl("The radiant presence dims rapidly, slipping out of reach unless sharp concentration pins it down."));

        // Lose 1 Sanity.
        addSpellEffect("1-2", new SpellEffectImpl("Enduring the insistent cadence wears away at your composure piece by piece."));

        // You may spend 1 Health or 1 Sanity to gain 1 Focus.
        addSpellEffect("3+", new SpellEffectImpl("Steadying the blazing voice sharpens your awareness to a razor edge, if you can spare the strength."));
    }
}
