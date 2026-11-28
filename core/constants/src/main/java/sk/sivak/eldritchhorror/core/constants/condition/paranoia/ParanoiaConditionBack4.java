package sk.sivak.eldritchhorror.core.constants.condition.paranoia;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class ParanoiaConditionBack4 extends AbstractConditionBack {

    public ParanoiaConditionBack4() {
        title = "Compromised Training";
        flavorText = "A chilling thought takes hold: every tutor, manual, and drill that shaped your craft was designed to lead you into a trap. " +
                "You tear up your study journals and swear off every habit you once trusted.";
        effectText = "[#BAD]Discard all of your Improvements.[]\n" +
                "[#GOOD]Then discard this card.[]";
    }
}
