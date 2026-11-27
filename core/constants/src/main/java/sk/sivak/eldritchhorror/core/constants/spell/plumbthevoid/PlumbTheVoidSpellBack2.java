package sk.sivak.eldritchhorror.core.constants.spell.plumbthevoid;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class PlumbTheVoidSpellBack2 extends AbstractSpellBack {

    public PlumbTheVoidSpellBack2() {
        // Discard this card unless you gain an Amnesia Condition.
        addSpellEffect("0-1", new SpellEffectImpl("The corridor between continents blinks shut in a white glare, threatening to erase your bearings unless you surrender the rite."));

        // No additional effect.
        addSpellEffect("2+", new SpellEffectImpl("Two distant points meet for a quiet breath, delivering the traveler safely without leaving a mark."));
    }
}
