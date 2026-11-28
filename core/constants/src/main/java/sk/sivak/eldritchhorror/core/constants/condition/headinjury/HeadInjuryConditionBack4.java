package sk.sivak.eldritchhorror.core.constants.condition.headinjury;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class HeadInjuryConditionBack4 extends AbstractConditionBack {

    public HeadInjuryConditionBack4() {
        title = "Blank Ledger";
        flavorText = "A wave of dizziness forces you against a brick wall, leaving a fierce ache above your ear. " +
                "When the haze lifts, you stare at the train tickets and scribbled addresses in your coat pocket with no memory of where you have been.";
        effectText = "[#BAD]Lose 1 Health\n" +
                "and gain an Amnesia Condition.[]\n" +
                "[#GOOD]Then discard this card.[]";
    }
}
