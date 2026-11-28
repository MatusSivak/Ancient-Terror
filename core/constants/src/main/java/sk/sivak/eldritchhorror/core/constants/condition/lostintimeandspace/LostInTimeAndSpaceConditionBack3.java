package sk.sivak.eldritchhorror.core.constants.condition.lostintimeandspace;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class LostInTimeAndSpaceConditionBack3 extends AbstractConditionBack {

    public LostInTimeAndSpaceConditionBack3() {
        title = "The Borrowed Shadow";

        flavorText = "Out of the silver mist steps a gray-faced traveler wearing your coat, your posture, and the timbre of your voice. " +
                "It offers a safe road home in exchange for your memories, testing every word you speak for a crack in your poise.";

        effectText = "Test Influence-1. If you pass,\n" +
                "[#GOOD]place your Investigator on a space of your choice.[]\n" +
                "If you fail, [#BAD]spawn 1 Gate and spawn the Doppelganger Epic Monster on that space.\n" +
                "Then place your Investigator on a random space.[]\n" +
                "[#GOOD]Then discard this card.[]";
    }
}
