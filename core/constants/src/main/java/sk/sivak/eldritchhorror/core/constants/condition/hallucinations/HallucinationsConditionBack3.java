package sk.sivak.eldritchhorror.core.constants.condition.hallucinations;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class HallucinationsConditionBack3 extends AbstractConditionBack {

    public HallucinationsConditionBack3() {
        title = "Breathing Wallpaper";
        flavorText = "The shadows along the baseboard swell and contract like the ribs of a sleeping beast, keeping time with a slow, wet ticking behind your eyes. " +
                "You blink hard until the corners of the room settle, yet the dread lingers.";
        effectText = "[#BAD]Lose 1 Sanity.\n" +
                "Then flip this card.[]";
    }
}
