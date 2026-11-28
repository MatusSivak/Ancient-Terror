package sk.sivak.eldritchhorror.core.constants.condition.internalinjury;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class InternalInjuryConditionBack3 extends AbstractConditionBack {

    public InternalInjuryConditionBack3() {
        title = "Ruptured Organ";
        flavorText = "Something deep inside your torso gives way with a sickening, white-hot tear. " +
                "Your knees buckle beneath you, the streetlamps narrow to tiny embers, and only stubborn grit keeps you alive until help arrives.";
        effectText = "[#BAD]Lose 3 Health.[]\n" +
                "[#GOOD]Then discard this card.[]";
    }
}
