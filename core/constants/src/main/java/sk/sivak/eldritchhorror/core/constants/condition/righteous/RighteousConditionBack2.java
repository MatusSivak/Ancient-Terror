package sk.sivak.eldritchhorror.core.constants.condition.righteous;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class RighteousConditionBack2 extends AbstractConditionBack {

    public RighteousConditionBack2() {
        title = "Pact of the Brass Lantern";
        flavorText = "By candlelight beneath a vaulted cellar observatory, three elders of the Concord of the Brass Lantern answer your urgent summons. " +
                "Their copper instruments hum as a fierce counter-litany stitches the bruised fabric of the sky back together.";
        effectText = "[#GOOD]Close 1 Gate of your choice on any space[]\n" +
                "or [#GOOD]retreat Doom.[]\n" +
                "[#BAD]Then discard this card.[]";
    }
}
