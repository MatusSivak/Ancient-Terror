package sk.sivak.eldritchhorror.core.constants.condition.cursed;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class CursedConditionBack1 extends AbstractConditionBack {

    public CursedConditionBack1() {
        title = "Bramble and Fang";
        flavorText = "Thick vines seem to coil toward your boots, and pale vipers slip from every hollow log along the trail. " +
                "The untamed earth itself has marked you as prey.";
        effectText = "If you are on a Wilderness space, the swarming vipers close in from every side.\n" +
                "[#BAD]You are Devoured.[]\n" +
                "If you are not on a Wilderness space, a stray fang pierces your ankle.\n" +
                "[#BAD]Gain a Poisoned Condition[]\n" +
                "and [#GOOD]discard this card.[]";
    }
}
