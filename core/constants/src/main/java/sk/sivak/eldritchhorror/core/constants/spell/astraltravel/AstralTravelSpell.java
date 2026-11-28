package sk.sivak.eldritchhorror.core.constants.spell.astraltravel;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellInfo;
import sk.sivak.eldritchhorror.core.constants.spell.SpellId;
import sk.sivak.eldritchhorror.core.constants.spell.SpellTrait;

public class AstralTravelSpell extends AbstractSpellInfo {

    public AstralTravelSpell() {
        traits.add(SpellTrait.GLAMOUR);
    }

    @Override
    public String getName() {
        return "Astral Travel";
    }

    @Override
    public String getDescription() {
        return "During a Travel action:\n" +
                "1 Sanity → move 1 extra space.\n" +
                "\n" +
                "RECKONING: Test Lore, then flip this card.";
    }

    @Override
    public SpellId getId() {
        return SpellId.ASTRAL_TRAVEL;
    }

    @Override
    public boolean hasReckoning() {
        return true;
    }
}
