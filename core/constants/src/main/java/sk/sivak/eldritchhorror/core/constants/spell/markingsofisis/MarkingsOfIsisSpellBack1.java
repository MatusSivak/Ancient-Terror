package sk.sivak.eldritchhorror.core.constants.spell.markingsofisis;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class MarkingsOfIsisSpellBack1 extends AbstractSpellBack {

    public MarkingsOfIsisSpellBack1() {
        // If you rolled any 1's, discard this card.
        addSpellEffect("0", new SpellEffectImpl("The luminous glyphs along your forearms pale until only faint lines remain."));

        // Lose 1 Sanity.
        addSpellEffect("1", new SpellEffectImpl("Maintaining the glowing sigils pulls steadily at the edges of your composure."));

        // You may discard 1 Illness, Injury, or Madness Condition.
        addSpellEffect("2+", new SpellEffectImpl("Warm gilded lines trace your skin, easing old wounds and quiet dread alike."));
    }
}
