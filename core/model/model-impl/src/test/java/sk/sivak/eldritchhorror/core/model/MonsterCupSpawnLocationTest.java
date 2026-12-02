package sk.sivak.eldritchhorror.core.model;

import org.junit.Before;
import org.junit.Test;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.constants.monster.MonsterInfo;
import sk.sivak.eldritchhorror.core.constants.monster.NonEpicMonsterId;
import sk.sivak.eldritchhorror.core.constants.tracker.GoogleServicesHolder;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class MonsterCupSpawnLocationTest {

    private MonsterCup cup;

    @Before
    public void setUp() {
        GoogleServicesHolder.setTutorialPassed(true);
        cup = new MonsterCup();
        cup.setPremiumMonstersAvailableSupplier(() -> true);
        cup.createMonsterCup();
    }

    @Test
    public void fixedLocationMonstersSpawnDirectlyInTheirHomeLocationWhenNotOverridden() {
        NonEpicMonsterId[] ids = {
                NonEpicMonsterId.COLOUR_OUT_OF_SPACE,
                NonEpicMonsterId.CTHONIAN,
                NonEpicMonsterId.ELDER_THING,
                NonEpicMonsterId.GIANT_PENGUIN,
                NonEpicMonsterId.GNOPH_KEH,
                NonEpicMonsterId.HONORED_DEAD,
                NonEpicMonsterId.MUMMY,
                NonEpicMonsterId.SERPENT_PEOPLE
        };
        LocationId[] expected = {
                LocationId.TUNGUSKA,
                LocationId.THE_HEART_OF_AFRICA,
                LocationId.ANTARCTICA,
                LocationId.ANTARCTICA,
                LocationId.THE_HIMALAYAS,
                LocationId.THE_PYRAMIDS,
                LocationId.THE_PYRAMIDS,
                LocationId.THE_AMAZON
        };

        for (int i = 0; i < ids.length; i++) {
            MonsterInfo spawned = cup.spawnMonster(ids[i], LocationId.LONDON, false);
            assertNotNull("Expected monster " + ids[i], spawned);
            assertEquals(expected[i], spawned.getCurrentLocation());
            assertTrue(cup.containsMonster(expected[i], ids[i]));
        }
    }

    @Test
    public void overrideSpawnLocationKeepsRequestedLocation() {
        MonsterInfo spawned = cup.spawnMonster(NonEpicMonsterId.COLOUR_OUT_OF_SPACE, LocationId.LONDON, true);
        assertNotNull(spawned);
        assertEquals(LocationId.LONDON, spawned.getCurrentLocation());
        assertTrue(cup.containsMonster(LocationId.LONDON, NonEpicMonsterId.COLOUR_OUT_OF_SPACE));
    }
}
