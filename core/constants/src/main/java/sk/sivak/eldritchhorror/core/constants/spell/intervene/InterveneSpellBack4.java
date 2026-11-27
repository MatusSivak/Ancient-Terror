package sk.sivak.eldritchhorror.core.constants.spell.intervene;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class InterveneSpellBack4 extends AbstractSpellBack {

    public InterveneSpellBack4() {
        // That investigator gains 1 Madness Condition unless you discard this card.
        addSpellEffect("0", new SpellEffectImpl("Chaotic echoes spill across the link into your ally's thoughts, demanding you break the spell or risk their sanity."));

        // Lose 1 Health.
        addSpellEffect("1-2", new SpellEffectImpl("Every jarring recoil from the distant skirmish lands like a dull bruise across your own shoulders."));

        //  Reduce the Monster's damage by 1 to a minimum of 1.
        addSpellEffect("3+", new SpellEffectImpl("An unseen gust catches the creature mid-lunge, robbing its counterstrike of its worst force."));
    }
}
