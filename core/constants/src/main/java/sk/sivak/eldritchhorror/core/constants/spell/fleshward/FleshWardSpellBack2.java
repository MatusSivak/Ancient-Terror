package sk.sivak.eldritchhorror.core.constants.spell.fleshward;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class FleshWardSpellBack2 extends AbstractSpellBack {

    public FleshWardSpellBack2() {
        // The chosen investigator loses 1 Health unless he gains an Internal Injury Condition.
        addSpellEffect("0", new SpellEffectImpl("The botched ward tightens inward instead of outward, bruising ribs and organs beneath the surface."));

        // No additional effect.
        addSpellEffect("1-2", new SpellEffectImpl("A brief metallic sheen catches the impact and dissolves cleanly, leaving no ill aftereffects."));

        // Prevent that investigator from losing Health up to your test result instead.
        addSpellEffect("3+", new SpellEffectImpl("An invisible shell of dense resilience absorbs even a devastating strike without yielding an inch."));
    }
}
