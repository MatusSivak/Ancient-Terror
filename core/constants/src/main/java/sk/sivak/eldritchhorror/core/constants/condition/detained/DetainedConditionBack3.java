package sk.sivak.eldritchhorror.core.constants.condition.detained;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class DetainedConditionBack3 extends AbstractConditionBack {

    public DetainedConditionBack3() {
        title = "The Quiet Room";
        flavorText = "When threats fail, your captors seal you inside a pitch-black chamber where a metronome clicks endlessly behind the brick. " +
                "Every hour feels like a week as your own thoughts turn against you.";
        effectText = "[#BAD]Spend 1 Clue[] or test Will-1. If you fail,\n" +
                "[#BAD]lose 3 Sanity\n" +
                "and gain a Paranoia Condition.[]\n" +
                "[#GOOD]Then, discard this card.[]";
    }
}
