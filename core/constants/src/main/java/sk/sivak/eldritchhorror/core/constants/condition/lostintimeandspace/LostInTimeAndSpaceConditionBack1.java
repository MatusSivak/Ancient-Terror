package sk.sivak.eldritchhorror.core.constants.condition.lostintimeandspace;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class LostInTimeAndSpaceConditionBack1 extends AbstractConditionBack {

    public LostInTimeAndSpaceConditionBack1() {
        title = "The Shattered Tide";
        flavorText = "You drift past colossal shards of frozen glass under a sky of burned-out suns, watching pale winged silhouettes wheel around a faint tear leading home. " +
                "One careless motion will draw the whole flock through the breach behind you.";
        effectText = "Test Observation-1. If you pass,\n" +
                "[#GOOD]place your Investigator on a space of your choice.[]\n" +
                "If you fail, [#BAD]spawn 1 Gate and resolve a Monster Surge on that space.[]\n" +
                "Then place your Investigator on that space and [#BAD]become Delayed.[]\n" +
                "[#GOOD]Then discard this card.[]";
    }
}
