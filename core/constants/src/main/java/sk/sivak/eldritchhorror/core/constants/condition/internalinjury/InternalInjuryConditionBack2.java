package sk.sivak.eldritchhorror.core.constants.condition.internalinjury;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class InternalInjuryConditionBack2 extends AbstractConditionBack {

    public InternalInjuryConditionBack2() {
        title = "Deep Bruising";
        flavorText = "Every jolt of a carriage wheel or sudden turn sends a hot, tearing ache beneath your ribs. " +
                "You bite down on a folded handkerchief and press on, knowing the hurt inside has not begun to mend.";
        effectText = "[#BAD]Lose 1 Health.\n" +
                "Then flip this card.[]";
    }
}
