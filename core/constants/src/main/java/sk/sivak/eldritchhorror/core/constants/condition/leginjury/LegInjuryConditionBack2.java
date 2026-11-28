package sk.sivak.eldritchhorror.core.constants.condition.leginjury;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class LegInjuryConditionBack2 extends AbstractConditionBack {

    public LegInjuryConditionBack2() {
        title = "Slipped Splint";
        flavorText = "The makeshift splint shifts on the slick cobblestones, wrenching the torn muscle with a sharp stab of pain. " +
                "A street-corner apothecary offers to rebind the limb properly if you can spare the time to sit still.";
        effectText = "[#BAD]Lose 1 Health.[]\n" +
                "You may [#BAD]become Delayed[] to [#GOOD]discard this card.[]\n" +
                "If you do not discard it, [#BAD]flip this card.[]";
    }
}
