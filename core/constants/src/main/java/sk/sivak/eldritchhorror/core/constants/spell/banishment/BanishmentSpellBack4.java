package sk.sivak.eldritchhorror.core.constants.spell.banishment;

import sk.sivak.eldritchhorror.core.constants.spell.AbstractSpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffectImpl;

public class BanishmentSpellBack4 extends AbstractSpellBack {

    public BanishmentSpellBack4() {
        // Move 1 Monster on any space to your space and immediately encounter it.
        addSpellEffect("0", new SpellEffectImpl("The tether misfires and reels the wrong way, yanking a snarling terror straight into the room beside you."));
        // Lose 1 Sanity.
        addSpellEffect("1-2", new SpellEffectImpl("For a heartbeat you stand face-to-face with the bleak void beyond the gate, and the chill refuses to fade."));
        // Discard 1 Monster of your choice on that space regardless of its toughness instead.
        addSpellEffect("3+", new SpellEffectImpl("Even the heaviest monstrosity cannot resist the iron pull of the closing seal as it vanishes without a trace."));
    }
}
