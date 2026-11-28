package sk.sivak.eldritchhorror.core.constants.spell.azureflame;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class AzureFlameSpellBack3 extends AbstractSpellBack {

    public AzureFlameSpellBack3() {
        // Gain 1 Madness Condition unless you discard this card.
        addSpellEffect("0", new SpellEffectImpl("Pale embers flicker inside your thoughts until reason begins to splinter."));

        // Lose 1 Sanity unless you gain 1 Madness Condition.
        addSpellEffect("1-2", new SpellEffectImpl("A bright blue flash sears behind your eyelids, scorching half-remembered names."));

        // Discard the nearest Monster with toughness 3 or less.
        addSpellEffect("3+", new SpellEffectImpl("A spear of azure lightning arcs across the sky and reduces a lesser fiend to cinders."));
    }
}
