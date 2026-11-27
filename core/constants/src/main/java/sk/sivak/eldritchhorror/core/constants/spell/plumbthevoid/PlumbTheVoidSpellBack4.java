package sk.sivak.eldritchhorror.core.constants.spell.plumbthevoid;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class PlumbTheVoidSpellBack4 extends AbstractSpellBack {

    public PlumbTheVoidSpellBack4() {
        // The chosen investigator gains a Lost in Time and Space Condition.
        addSpellEffect("0", new SpellEffectImpl("The archway snaps sealed mid-step, casting the traveler adrift among silent, uncharted stars."));

        // Lose 1 Sanity.
        addSpellEffect("1-2", new SpellEffectImpl("Glimpsing the endless hollow beneath the map leaves your thoughts unsteady long after the door shuts."));

        // No additional effect.
        addSpellEffect("3+", new SpellEffectImpl("Oceans and borders fold cleanly like a paper chart, carrying your ally across the world without fuss."));
    }
}
