package sk.sivak.eldritchhorror.core.constants.condition.debt;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class DebtConditionBack8 extends AbstractConditionBack {

    public DebtConditionBack8() {
        title = "The Pendulum's Terms";
        flavorText = "Beneath a flickering gaslamp, a soft-spoken syndicate broker swings a heavy obsidian fob on a silver chain. " +
                "He offers to buy out your note tonight -- in exchange for one future favor, no questions asked.";
        effectText = "You may gain a [#BAD]Dark Pact Condition.[]\n" +
                "If you do not, the swinging obsidian fob drags you into a dark trance,\n" +
                "[#BAD]advance Doom.[]\n" +
                "[#GOOD]Then discard this card.[]";
    }
}
