package sk.sivak.eldritchhorror.core.constants.condition.backinjury;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class BackInjuryConditionBack2 extends AbstractConditionBack {

    public BackInjuryConditionBack2() {
        title = "Sudden Seizure";
        flavorText = "A pinched nerve locks your shoulders mid-stride, sending your gear clattering across the cobblestones. " +
                "By the time the cramp eases, hours have slipped past.";
        effectText = "[#BAD]Discard 1 Item possession and become Delayed.[]\n" +
                "[#GOOD]Then discard this card.[]";
    }
}
