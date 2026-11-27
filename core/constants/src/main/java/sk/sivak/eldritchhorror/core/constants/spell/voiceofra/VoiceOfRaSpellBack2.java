package sk.sivak.eldritchhorror.core.constants.spell.voiceofra;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class VoiceOfRaSpellBack2 extends AbstractSpellBack {

    public VoiceOfRaSpellBack2() {
        // Lose 1 Health and gain 1 Injury Condition unless you discard this card.
        addSpellEffect("0", new SpellEffectImpl("Fierce solar heat scorches through your ribs, forcing you to break the covenant or bear a lasting wound."));

        // Lose 1 Health.
        addSpellEffect("1", new SpellEffectImpl("The dry, commanding murmur leaves your chest tight and your limbs heavy with fatigue."));

        // You may spend 1 Health to recover 1 Sanity.
        addSpellEffect("2+", new SpellEffectImpl("A crisp golden resonance offers clear judgment, provided your body pays the toll."));
    }
}
