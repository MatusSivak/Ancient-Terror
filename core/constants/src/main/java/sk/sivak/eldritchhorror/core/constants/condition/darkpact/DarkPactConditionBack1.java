package sk.sivak.eldritchhorror.core.constants.condition.darkpact;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class DarkPactConditionBack1 extends AbstractConditionBack {

    public DarkPactConditionBack1() {
        title = "Stripped to the Bone";
        flavorText = "The bailiff of your bargain arrives at the stroke of three with an empty leather valise. " +
                "By sunrise, your belongings, your hard-won skills, and nearly all your vitality have been collected as interest.";
        effectText = "[#BAD]Discard all of your possessions\n" +
                "and Improvements\n" +
                "and lose all but 1 Health\n" +
                "and all but 1 Sanity.[]\n" +
                "[#GOOD]Then discard this card.[]";
    }
}
