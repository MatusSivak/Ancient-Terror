package sk.sivak.eldritchhorror.core.constants.spell.astraltravel;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class AstralTravelSpellBack4 extends AbstractSpellBack {

    public AstralTravelSpellBack4() {
        // Become Delayed unless you discard this card.
        addSpellEffect("0", new SpellEffectImpl("The passage drags against the clock, stranding you half a beat behind the world."));

        // Lose 1 Sanity.
        addSpellEffect("1", new SpellEffectImpl("Splinters of displaced places crowd your thoughts until your focus fractures."));

        // Another investigator of your choice on any space may move to your space.
        addSpellEffect("2+", new SpellEffectImpl("You hold the folded path open long enough to draw a companion straight to your side."));
    }
}
