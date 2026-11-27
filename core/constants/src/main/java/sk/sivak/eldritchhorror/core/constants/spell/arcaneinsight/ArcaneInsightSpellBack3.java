package sk.sivak.eldritchhorror.core.constants.spell.arcaneinsight;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class ArcaneInsightSpellBack3 extends AbstractSpellBack {

    public ArcaneInsightSpellBack3() {
        // That investigator discards all of his Clues unless he has a Tome Possession.
        addSpellEffect("0", new SpellEffectImpl("False corridors branch across the mental diagram, scattering hard-won leads unless a scholarly text steadies the trail."));
        // Lose 1 Health.
        addSpellEffect("1-2", new SpellEffectImpl("A sharp metallic taste floods your mouth and crimson beads beneath your nose as the ritual takes its toll."));
        // If that investigator has a Tome possession, he gains 1 additional Clue.
        addSpellEffect("3+", new SpellEffectImpl("Cross-references align with crisp precision, pointing toward an overlooked lead for anyone armed with a grimoire."));
    }
}
