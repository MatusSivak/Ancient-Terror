package sk.sivak.eldritchhorror.core.constants.condition.hallucinations;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class HallucinationsConditionBack2 extends AbstractConditionBack {

    public HallucinationsConditionBack2() {
        title = "The Grinning Glass";
        flavorText = "In every mirror, shopfront pane, and polished spoon, your reflection lags a heartbeat behind and wears a wide, impossible smile. " +
                "By the time the glass stops whispering your name, your nerves are frayed to the breaking point.";
        effectText = "[#BAD]Lose 3 Sanity.[]\n" +
                "[#GOOD]Then discard this card.[]";
    }
}
