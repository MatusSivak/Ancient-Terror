package sk.sivak.eldritchhorror.core.model.util;

import sk.sivak.eldritchhorror.core.constants.gate.Gate;
import sk.sivak.eldritchhorror.core.constants.gate.GateColor;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;

import java.util.Collections;
import java.util.List;
import java.util.Random;

import static sk.sivak.eldritchhorror.core.constants.gate.GateColor.*;

/**
 * Builds the global Gate stack across all 30 world-map spaces with weighted random colors
 * (Red 40%, Green 40%, Blue 20% — Blue spawns half as often as Red or Green because it triggers twice on the Omen track).
 *
 * @author msivak
 */
public class GateHelper {

    private static final Random DEFAULT_RANDOM = new Random();

    public static GateColor randomWeightedColor() {
        return randomWeightedColor(DEFAULT_RANDOM);
    }

    public static GateColor randomWeightedColor(Random random) {
        int roll = random.nextInt(5);
        if (roll < 2) {
            return RED;
        }
        if (roll < 4) {
            return GREEN;
        }
        return BLUE;
    }

    public void initGateStack(List<Gate> gateList) {
        initGateStack(gateList, DEFAULT_RANDOM);
    }

    public void initGateStack(List<Gate> gateList, Random random) {
        for (LocationId locationId : LocationId.values()) {
            gateList.add(new Gate(randomWeightedColor(random), locationId));
        }
        Collections.shuffle(gateList, random);
    }
}
