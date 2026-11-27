package sk.sivak.eldritchhorror.core.constants.spell.shriveling;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class ShrivelingSpellBack2 extends AbstractSpellBack {

    public ShrivelingSpellBack2() {
        // Lose 2 Health.
        addSpellEffect("0", new SpellEffectImpl("Heat erupts inside your own sleeves instead of leaping outward, leaving raw burns across your arms."));
        // Lose 1 Sanity.
        addSpellEffect("1", new SpellEffectImpl("The ozone sting and shrill crack of the blast leave an unsettling tremor behind your eyes."));
        // Each other Monster on your space also loses 2 Health.
        addSpellEffect("2+", new SpellEffectImpl("Forked arcs leap from target to target, scorching every other monster crowding the area."));
    }
}
