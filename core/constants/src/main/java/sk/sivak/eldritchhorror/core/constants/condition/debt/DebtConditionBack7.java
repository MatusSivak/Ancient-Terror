package sk.sivak.eldritchhorror.core.constants.condition.debt;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class DebtConditionBack7 extends AbstractConditionBack {

    public DebtConditionBack7() {
        title = "Hollow Interest";
        flavorText = "A gaunt figure in spectacles and a slate-gray overcoat intercepts you at dusk. " +
                "\"Gold was never the currency,\" he whispers, laying an icy palm against your temple as your memories begin to unravel.";
        effectText = "Test Will. If you fail,\n" +
                "a jagged hollow opens inside your mind.\n" +
                "[#BAD]Lose 3 Sanity.[]\n" +
                "[#GOOD]Then discard this card.[]";
    }
}
