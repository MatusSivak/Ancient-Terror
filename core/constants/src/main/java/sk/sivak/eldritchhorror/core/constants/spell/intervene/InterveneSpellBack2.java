package sk.sivak.eldritchhorror.core.constants.spell.intervene;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class InterveneSpellBack2 extends AbstractSpellBack {

    public InterveneSpellBack2() {
        // That investigator loses 2 Sanity unless you discard this card.
        addSpellEffect("0-1", new SpellEffectImpl("Too much raw force floods the telepathic bridge, threatening to rattle your ally's mind unless you drop the spell."));

        //  That investigator loses 1 Sanity and may reroll up to 2 dice when resolving the Strength test during that encounter.
        addSpellEffect("2+", new SpellEffectImpl("Wild spectral strength surges into your partner's strike; unsettling to feel, yet deadly accurate."));
    }
}
