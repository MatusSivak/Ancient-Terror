package sk.sivak.eldritchhorror.core.constants.spell.voiceofra;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class VoiceOfRaSpellBack1 extends AbstractSpellBack {

    public VoiceOfRaSpellBack1() {
        // Lose 1 Sanity and gain 1 Madness Condition unless you discard this card.
        addSpellEffect("0", new SpellEffectImpl("The sunlit command turns relentless and deafening, leaving you to silence the charm or lose your grip."));

        // Lose 1 Sanity.
        addSpellEffect("1", new SpellEffectImpl("Blazing imperatives echo through your skull, leaving you frayed and sleepless."));

        // You may spend 1 Sanity to recover 1 Health.
        addSpellEffect("2+", new SpellEffectImpl("The stern inner herald offers a stark bargain: trade calm of mind to knit torn flesh."));
    }
}
