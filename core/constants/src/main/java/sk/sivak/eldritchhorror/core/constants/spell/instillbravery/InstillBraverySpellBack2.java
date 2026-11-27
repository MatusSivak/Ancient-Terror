package sk.sivak.eldritchhorror.core.constants.spell.instillbravery;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class InstillBraverySpellBack2 extends AbstractSpellBack {

    public InstillBraverySpellBack2() {
        // The chosen investigator loses 1 Sanity unless he gains an Hallucinations Condition.
        addSpellEffect("0", new SpellEffectImpl("The overstrained ward cracks like thin glass, flooding the target's senses with phantom sights unless they brace for the shock."));

        // No additional effect.
        addSpellEffect("1-2", new SpellEffectImpl("A steady pulse of resolve anchors the mind against panic, leaving no lingering scar."));

        // Prevent that investigator from losing Sanity up to your test result instead.
        addSpellEffect("3+", new SpellEffectImpl("Unshakable clarity rises like a seawall, turning back even the darkest wave of terror."));
    }
}
