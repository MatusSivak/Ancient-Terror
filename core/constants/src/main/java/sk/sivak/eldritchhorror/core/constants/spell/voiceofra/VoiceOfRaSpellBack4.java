package sk.sivak.eldritchhorror.core.constants.spell.voiceofra;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class VoiceOfRaSpellBack4 extends AbstractSpellBack {

    public VoiceOfRaSpellBack4() {
        // If you rolled any 1's, discard this card.
        addSpellEffect("0", new SpellEffectImpl("The brass-bright echo falls abruptly silent, hovering on the edge of vanishing altogether."));

        // Lose 1 Sanity.
        addSpellEffect("1-2", new SpellEffectImpl("Ceaseless solar commands drum behind your brow, robbing you of any moment's peace."));

        // You may spend 1 Health and 1 Sanity to immediately perform 1 additional action.
        addSpellEffect("3+", new SpellEffectImpl("A surge of imperial urgency urges you forward right now, if you dare pay its steep physical and mental price."));
    }
}
