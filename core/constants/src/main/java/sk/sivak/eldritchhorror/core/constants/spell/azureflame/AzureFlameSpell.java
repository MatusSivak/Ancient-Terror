package sk.sivak.eldritchhorror.core.constants.spell.azureflame;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellInfo;
import sk.sivak.eldritchhorror.core.constants.spell.SpellId;
import sk.sivak.eldritchhorror.core.constants.spell.SpellTrait;

public class AzureFlameSpell extends AbstractSpellInfo {

    public AzureFlameSpell() {
        traits.add(SpellTrait.GLAMOUR);
    }

    @Override
    public String getName() {
        return "Azure Flame";
    }

    @Override
    public String getDescription() {
        return "Combat Strength tests:\n" +
                "each 6 counts as 2 successes.\n" +
                "\n" +
                "RECKONING: Test Lore, then flip this card.";
    }

    @Override
    public SpellId getId() {
        return SpellId.AZURE_FLAME;
    }

    @Override
    public boolean hasReckoning() {
        return true;
    }
}
