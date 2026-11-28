package sk.sivak.eldritchhorror.core.constants.condition.debt;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class DebtConditionBack4 extends AbstractConditionBack {

    public DebtConditionBack4() {
        title = "Borrowed Hours";
        flavorText = "Your creditor is no ordinary banker, but a hooded occultist swinging a smoked-glass censer. " +
                "\"If your pockets are empty, we will take a few evenings of your service,\" he murmurs as pale smoke clouds your mind.";
        effectText = "Test Lore. If you fail,\n" +
                "the pale smoke wipes the following days from your memory.\n" +
                "[#BAD]Gain an Amnesia Condition.[]\n" +
                "[#GOOD]Then discard this card.[]";
    }
}
