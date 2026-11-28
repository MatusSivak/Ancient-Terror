package sk.sivak.eldritchhorror.core.constants.condition.blessed;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class BlessedConditionBack5 extends AbstractConditionBack {

    public BlessedConditionBack5() {
        title = "Quiet Sanctuary";
        flavorText = "An elderly caretaker offers you tea beside a hearth fragrant with cedar and wild thyme. " +
                "You sleep through the night without a single nightmare and wake remarkably restored.";
        effectText = "[#GOOD]Recover 2 Health and 2 Sanity.\n" +
                "Then flip this card.[]";
    }
}
