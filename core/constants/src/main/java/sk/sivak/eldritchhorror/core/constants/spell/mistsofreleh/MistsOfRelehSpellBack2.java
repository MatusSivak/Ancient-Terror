package sk.sivak.eldritchhorror.core.constants.spell.mistsofreleh;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class MistsOfRelehSpellBack2 extends AbstractSpellBack {

    public MistsOfRelehSpellBack2() {
        // Discard this card unless you gain a Hallucinations Condition.
        addSpellEffect("0", new SpellEffectImpl("Tall, impossible silhouettes sway inside the fogbank, threatening to haunt your sight unless you let the spell go."));

        // Lose 1 Sanity.
        addSpellEffect("1+", new SpellEffectImpl("The shroud conceals you well enough, yet cold drafts inside the vapor whisper names you do not recognize."));

    }
}
