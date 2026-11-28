package sk.sivak.eldritchhorror.core.constants.condition.leginjury;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class LegInjuryConditionBack4 extends AbstractConditionBack {

    public LegInjuryConditionBack4() {
        title = "Missed Departure";
        flavorText = "Swelling locks your ankle stiff just as the whistle blows for the evening departure. " +
                "By the time you limp down the platform, the last carriage lantern is already fading into the fog.";
        effectText = "[#BAD]Become Delayed.\n" +
                "Then flip this card.[]";
    }
}
