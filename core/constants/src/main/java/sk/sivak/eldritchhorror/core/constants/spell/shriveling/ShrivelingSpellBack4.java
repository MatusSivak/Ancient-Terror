package sk.sivak.eldritchhorror.core.constants.spell.shriveling;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class ShrivelingSpellBack4 extends AbstractSpellBack {

    public ShrivelingSpellBack4() {
        // Immediately resolve a Combat Encounter against each Monster on your space in the order of your choice.
        addSpellEffect("0-1", new SpellEffectImpl("The crackling discharge lights up the street like a flare, bringing every nearby beast charging straight at you."));
        //No additional effect.
        addSpellEffect("2+", new SpellEffectImpl("A tight, disciplined strike drains the creature's vigor and fades cleanly into the night."));
    }
}
