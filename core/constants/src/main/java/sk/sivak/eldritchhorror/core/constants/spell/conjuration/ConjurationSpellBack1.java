package sk.sivak.eldritchhorror.core.constants.spell.conjuration;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class ConjurationSpellBack1 extends AbstractSpellBack {

    public ConjurationSpellBack1() {
        // If you did not roll any 4's, discard this card.
        addSpellEffect("0", new SpellEffectImpl("The alchemical diagram cools without catching a spark, on the brink of collapsing into useless ash."));
        // Lose 1 Sanity.
        addSpellEffect("1-3", new SpellEffectImpl("Pulling solid brass and steel from thin air leaves a dizzying hollow in the corner of your mind."));
        // Gain 1 additional Item or Trinket Asset from the reserve.
        addSpellEffect("4+", new SpellEffectImpl("The lattice hums with surplus resonance, condensing a second useful piece of gear right beside the first."));
    }
}
