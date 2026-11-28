package sk.sivak.eldritchhorror.core.constants.condition.internalinjury;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class InternalInjuryConditionBack1 extends AbstractConditionBack {

    public InternalInjuryConditionBack1() {
        title = "Stolen Breath";
        flavorText = "A jagged spasm wrenches beneath your breastbone, doubling you over against an iron railing in a cold sweat. " +
                "Your lungs refuse to fill until you sit motionless for the better part of an hour, gripping your coat tight.";
        effectText = "[#BAD]Lose 1 Health\n" +
                "and become Delayed.[]\n" +
                "[#GOOD]Then discard this card.[]";
    }
}
