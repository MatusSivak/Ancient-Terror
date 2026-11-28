package sk.sivak.eldritchhorror.core.constants.condition.righteous;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class RighteousConditionBack1 extends AbstractConditionBack {

    public RighteousConditionBack1() {
        title = "Raid on the Wharf";
        flavorText = "Following a midnight lead to a boarded dockside warehouse, you kick open the side door with a flare in hand. " +
                "The startled conspirators bolt into the fog, leaving behind an unlocked strongbox crammed with star-charts and ledgers.";

        effectText = "[#GOOD]Advance the active Mystery[]\n" +
                "or [#GOOD]gain 2 Clues.[]\n" +
                "[#BAD]Then discard this card.[]";
    }
}
