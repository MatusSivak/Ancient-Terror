package sk.sivak.eldritchhorror.core.constants.condition.lostintimeandspace;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class LostInTimeAndSpaceConditionBack4 extends AbstractConditionBack {

    public LostInTimeAndSpaceConditionBack4() {
        title = "The Meridian Ferryman";

        flavorText = "A lantern-lit skiff glides out of the starless dark, its faceless boatman holding out a charred ledger and an iron pen. " +
                "One signature buys gentle passage to any shore on Earth; refusing means hurling yourself into the tearing wake.";

        effectText = "You may gain a [#BAD]Dark Pact Condition[] to\n" +
                "[#GOOD]place your Investigator on a space of your choice.[]\n" +
                "If you do not gain the Condition,\n" +
                "[#BAD]spawn 1 Gate, place your Investigator on that space,\n" +
                "and advance the Omen by 1.[]\n" +
                "[#GOOD]Then discard this card.[]";
    }
}
