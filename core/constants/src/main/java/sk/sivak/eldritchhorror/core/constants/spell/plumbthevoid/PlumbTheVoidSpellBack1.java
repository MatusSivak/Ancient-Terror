package sk.sivak.eldritchhorror.core.constants.spell.plumbthevoid;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class PlumbTheVoidSpellBack1 extends AbstractSpellBack {

    public PlumbTheVoidSpellBack1() {
        // The chosen investigator loses 3 Health
        addSpellEffect("0", new SpellEffectImpl("The spatial fold collapses with brutal force, slamming the traveler onto the stones battered and bleeding."));

        // Lose 1 Sanity
        addSpellEffect("1-2", new SpellEffectImpl("Holding a shortcut open through starless emptiness leaves a vertiginous ringing in your ears."));

        // You may perform an additional action
        addSpellEffect("3+", new SpellEffectImpl("The clean rift steals a heartbeat back from the clock, granting you precious extra time to act."));
    }
}
