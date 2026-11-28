package sk.sivak.eldritchhorror.core.constants.condition.poisoned;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class PoisonedConditionBack4 extends AbstractConditionBack {

    public PoisonedConditionBack4() {
        title = "Alchemical Blight";
        flavorText = "Cold fire threads through your pulse, leaving faint silver frost along your knuckles. " +
                "Ordinary medicine cannot touch this eldritch ichor; only a swift counter-rite can purge it before it consumes your occult focus.";
        effectText = "Test Lore. If you pass,\n" +
                "[#GOOD]discard this card.[]\n" +
                "If you fail, the blight blots a forbidden rite from your memory.\n" +
                "[#BAD]Discard 1 Spell\n" +
                "and flip this card.[]";
    }
}
