package sk.sivak.eldritchhorror.core.constants.monster;

import sk.sivak.eldritchhorror.core.constants.location.LocationId;

/**
 * @author msivak
 */
public class GnophKehMonster extends AbstractMonsterInfo {

    public GnophKehMonster() {
        super("Gnoph-Keh",
                0, 1, -2, 2, 3);
        setReckoning(true);
        setReckoningText("Each investigator here loses 1 Health.");
        setSpawnLocation(sk.sivak.eldritchhorror.core.constants.location.LocationId.THE_HIMALAYAS);
        setSpawnText("Spawns in the Himalayas.");
    }
}
