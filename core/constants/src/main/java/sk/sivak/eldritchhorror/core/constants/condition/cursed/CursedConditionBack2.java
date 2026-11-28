package sk.sivak.eldritchhorror.core.constants.condition.cursed;

import sk.sivak.eldritchhorror.core.constants.condition.AbstractConditionBack;

public class CursedConditionBack2 extends AbstractConditionBack {

    public CursedConditionBack2() {
        title = "Glass Reflection";
        flavorText = "Your reflection in a rain-streaked shop window lags half a heartbeat behind your stride, then smiles without you. " +
                "Something wearing your face has stepped out of the veil.";
        effectText = "[#BAD]Spawn the Doppelganger Epic Monster[]\n" +
                "on the nearest Gate. If the Doppelganger Epic Monster spawned on your space,\n" +
                "[#BAD]you are Devoured.[]";
    }
}
