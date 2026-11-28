package sk.sivak.eldritchhorror.core.constants.spell.markingsofisis;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellInfo;
import sk.sivak.eldritchhorror.core.constants.spell.SpellId;
import sk.sivak.eldritchhorror.core.constants.spell.SpellTrait;

public class MarkingsOfIsisSpell extends AbstractSpellInfo {

    public MarkingsOfIsisSpell() {
        traits.add(SpellTrait.GLAMOUR);
    }

    @Override
    public String getName() {
        return "Markings of Isis";
    }

    @Override
    public String getDescription() {
        return "+1 to all skills.\n" +
                "Once per round, tests: reroll 1 die.\n" +
                "\n" +
                "RECKONING: Test Lore-1, then flip this card.";
    }

    @Override
    public SpellId getId() {
        return SpellId.MARKINGS_OF_ISIS;
    }

    @Override
    public boolean hasReckoning() {
        return true;
    }
}
