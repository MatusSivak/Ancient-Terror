package sk.sivak.eldritchhorror.core.constants.spell.shriveling;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class ShrivelingSpellBack1 extends AbstractSpellBack {

    public ShrivelingSpellBack1() {
        // Discard this card unless you lose 2 Sanity.
        addSpellEffect("0-1", new SpellEffectImpl("Crackling violet static rebounds against your temples, demanding either your clarity or the incantation itself."));
        // No additional effect.
        addSpellEffect("2", new SpellEffectImpl("A clean arc of withering light strikes true and dissipates before it can lash back at you."));
        // The chosen Monster loses Health equal to your test result instead.
        addSpellEffect("3+", new SpellEffectImpl("A relentless pillar of pale energy engulfs your quarry, scouring it with devastating force."));
    }
}
