package sk.sivak.eldritchhorror.core.constants.spell.mistsofreleh;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class MistsOfRelehSpellBack4 extends AbstractSpellBack {

    public MistsOfRelehSpellBack4() {
        // Roll 1 less die when resolving tests during the Encounter Phase this round.
        addSpellEffect("0-1", new SpellEffectImpl("The swirling vapor clings too tightly around your own eyes, making every move harder to judge."));

        // No additional effect.
        addSpellEffect("2+", new SpellEffectImpl("Pale wisps fold around your coat like a tailored cloak, letting you slip past predators unseen."));
    }
}
