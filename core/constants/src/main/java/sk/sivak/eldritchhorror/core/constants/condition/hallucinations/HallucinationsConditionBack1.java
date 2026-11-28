package sk.sivak.eldritchhorror.core.constants.condition.hallucinations;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class HallucinationsConditionBack1 extends AbstractConditionBack {

    public HallucinationsConditionBack1() {
        title = "Ashes of Reason";
        flavorText = "By lamplight, your carefully gathered ciphers twist into mocking squiggles that seem to laugh from the page. " +
                "Convinced the papers are cursed trickery, you rake every note, photograph, and rubbing into the grate and watch them curl to ash.";
        effectText = "[#BAD]Discard all of your Clues.[]\n" +
                "[#GOOD]Then discard this card.[]";
    }
}
