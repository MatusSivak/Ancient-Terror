package sk.sivak.eldritchhorror.core.model.util;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
import sk.sivak.eldritchhorror.core.constants.location.Location;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.constants.location.Path;
import sk.sivak.eldritchhorror.core.constants.location.PathType;

import java.util.Map;

import static sk.sivak.eldritchhorror.core.constants.location.LocationId.*;
import static sk.sivak.eldritchhorror.core.constants.location.LocationType.*;

/**
 * Initializes the 30-space world map graph (12 Cities, 9 Wilderness, 9 Sea) with 56 symmetric routes.
 *
 * @author msivak
 */
public class LocationHelper {

    private static final Logger logger = LogManager.getLogger(LocationHelper.class);

    public void initLocations(Map<LocationId, Location> locations) {
        // === 12 CITIES ===
        locations.put(SAN_FRANCISCO, new Location(SAN_FRANCISCO, CITY,
                new Path(NEW_YORK, PathType.TRAIN),
                new Path(MEXICO_CITY, PathType.TRAIN),
                new Path(YUKON, PathType.WALK),
                new Path(NORTH_PACIFIC, PathType.SHIP),
                new Path(SOUTH_PACIFIC, PathType.SHIP)
        ));

        locations.put(NEW_YORK, new Location(NEW_YORK, CITY,
                new Path(SAN_FRANCISCO, PathType.TRAIN),
                new Path(MEXICO_CITY, PathType.TRAIN),
                new Path(YUKON, PathType.WALK),
                new Path(GREENLAND, PathType.SHIP),
                new Path(MID_ATLANTIC, PathType.SHIP)
        ));

        locations.put(MEXICO_CITY, new Location(MEXICO_CITY, CITY,
                new Path(SAN_FRANCISCO, PathType.TRAIN),
                new Path(NEW_YORK, PathType.TRAIN),
                new Path(THE_AMAZON, PathType.WALK),
                new Path(MID_ATLANTIC, PathType.SHIP)
        ));

        locations.put(BUENOS_AIRES, new Location(BUENOS_AIRES, CITY,
                new Path(THE_AMAZON, PathType.WALK),
                new Path(SOUTH_PACIFIC, PathType.SHIP),
                new Path(MID_ATLANTIC, PathType.SHIP),
                new Path(SOUTH_ATLANTIC, PathType.SHIP),
                new Path(WEDDELL_SEA, PathType.SHIP)
        ));

        locations.put(PARIS, new Location(PARIS, CITY,
                new Path(MOSCOW, PathType.TRAIN),
                new Path(GREENLAND, PathType.SHIP),
                new Path(ARCTIC_SEA, PathType.SHIP),
                new Path(MID_ATLANTIC, PathType.SHIP),
                new Path(DAKAR, PathType.SHIP)
        ));

        locations.put(MOSCOW, new Location(MOSCOW, CITY,
                new Path(PARIS, PathType.TRAIN),
                new Path(THE_PYRAMIDS, PathType.TRAIN),
                new Path(TUNGUSKA, PathType.TRAIN)
        ));

        locations.put(DAKAR, new Location(DAKAR, CITY,
                new Path(THE_PYRAMIDS, PathType.WALK),
                new Path(THE_HEART_OF_AFRICA, PathType.WALK),
                new Path(PARIS, PathType.SHIP),
                new Path(MID_ATLANTIC, PathType.SHIP),
                new Path(SOUTH_ATLANTIC, PathType.SHIP)
        ));

        locations.put(CAPE_TOWN, new Location(CAPE_TOWN, CITY,
                new Path(THE_HEART_OF_AFRICA, PathType.WALK),
                new Path(SOUTH_ATLANTIC, PathType.SHIP),
                new Path(INDIAN_OCEAN, PathType.SHIP)
        ));

        locations.put(BOMBAY, new Location(BOMBAY, CITY,
                new Path(THE_PYRAMIDS, PathType.TRAIN),
                new Path(HONG_KONG, PathType.TRAIN),
                new Path(THE_HIMALAYAS, PathType.WALK),
                new Path(INDIAN_OCEAN, PathType.SHIP),
                new Path(SOUTH_CHINA_SEA, PathType.SHIP)
        ));

        locations.put(HONG_KONG, new Location(HONG_KONG, CITY,
                new Path(BOMBAY, PathType.TRAIN),
                new Path(TUNGUSKA, PathType.TRAIN),
                new Path(THE_HIMALAYAS, PathType.WALK),
                new Path(SOUTH_CHINA_SEA, PathType.SHIP),
                new Path(TOKYO, PathType.SHIP)
        ));

        locations.put(TOKYO, new Location(TOKYO, CITY,
                new Path(HONG_KONG, PathType.SHIP),
                new Path(SOUTH_CHINA_SEA, PathType.SHIP),
                new Path(NORTH_PACIFIC, PathType.SHIP),
                new Path(KAMCHATKA, PathType.SHIP)
        ));

        locations.put(SYDNEY, new Location(SYDNEY, CITY,
                new Path(THE_OUTBACK, PathType.WALK),
                new Path(SOUTH_CHINA_SEA, PathType.SHIP),
                new Path(ANTARCTICA, PathType.SHIP),
                new Path(SOUTH_PACIFIC, PathType.SHIP)
        ));

        // === 9 WILDERNESS SPACES (5 Expeditions + 4 Frontiers) ===
        locations.put(THE_AMAZON, new Location(THE_AMAZON, WILDERNESS,
                new Path(MEXICO_CITY, PathType.WALK),
                new Path(BUENOS_AIRES, PathType.WALK)
        ));

        locations.put(THE_PYRAMIDS, new Location(THE_PYRAMIDS, WILDERNESS,
                new Path(MOSCOW, PathType.TRAIN),
                new Path(BOMBAY, PathType.TRAIN),
                new Path(DAKAR, PathType.WALK),
                new Path(THE_HEART_OF_AFRICA, PathType.WALK)
        ));

        locations.put(THE_HEART_OF_AFRICA, new Location(THE_HEART_OF_AFRICA, WILDERNESS,
                new Path(DAKAR, PathType.WALK),
                new Path(THE_PYRAMIDS, PathType.WALK),
                new Path(CAPE_TOWN, PathType.WALK)
        ));

        locations.put(THE_HIMALAYAS, new Location(THE_HIMALAYAS, WILDERNESS,
                new Path(BOMBAY, PathType.WALK),
                new Path(HONG_KONG, PathType.WALK),
                new Path(TUNGUSKA, PathType.WALK)
        ));

        locations.put(TUNGUSKA, new Location(TUNGUSKA, WILDERNESS,
                new Path(MOSCOW, PathType.TRAIN),
                new Path(KAMCHATKA, PathType.TRAIN),
                new Path(HONG_KONG, PathType.TRAIN),
                new Path(THE_HIMALAYAS, PathType.WALK)
        ));

        locations.put(YUKON, new Location(YUKON, WILDERNESS,
                new Path(SAN_FRANCISCO, PathType.WALK),
                new Path(NEW_YORK, PathType.WALK),
                new Path(KAMCHATKA, PathType.SHIP)
        ));

        locations.put(GREENLAND, new Location(GREENLAND, WILDERNESS,
                new Path(NEW_YORK, PathType.SHIP),
                new Path(PARIS, PathType.SHIP),
                new Path(ARCTIC_SEA, PathType.SHIP)
        ));

        locations.put(KAMCHATKA, new Location(KAMCHATKA, WILDERNESS,
                new Path(TUNGUSKA, PathType.TRAIN),
                new Path(YUKON, PathType.SHIP),
                new Path(TOKYO, PathType.SHIP)
        ));

        locations.put(THE_OUTBACK, new Location(THE_OUTBACK, WILDERNESS,
                new Path(SYDNEY, PathType.WALK),
                new Path(INDIAN_OCEAN, PathType.SHIP)
        ));

        // === 9 SEA SPACES (1 Expedition + 8 Ocean Hubs) ===
        locations.put(ANTARCTICA, new Location(ANTARCTICA, SEA,
                new Path(WEDDELL_SEA, PathType.SHIP),
                new Path(INDIAN_OCEAN, PathType.SHIP),
                new Path(SYDNEY, PathType.SHIP)
        ));

        locations.put(ARCTIC_SEA, new Location(ARCTIC_SEA, SEA,
                new Path(GREENLAND, PathType.SHIP),
                new Path(PARIS, PathType.SHIP)
        ));

        locations.put(NORTH_PACIFIC, new Location(NORTH_PACIFIC, SEA,
                new Path(SAN_FRANCISCO, PathType.SHIP),
                new Path(TOKYO, PathType.SHIP)
        ));

        locations.put(SOUTH_PACIFIC, new Location(SOUTH_PACIFIC, SEA,
                new Path(SAN_FRANCISCO, PathType.SHIP),
                new Path(BUENOS_AIRES, PathType.SHIP),
                new Path(SYDNEY, PathType.SHIP)
        ));

        locations.put(MID_ATLANTIC, new Location(MID_ATLANTIC, SEA,
                new Path(NEW_YORK, PathType.SHIP),
                new Path(MEXICO_CITY, PathType.SHIP),
                new Path(PARIS, PathType.SHIP),
                new Path(DAKAR, PathType.SHIP),
                new Path(BUENOS_AIRES, PathType.SHIP)
        ));

        locations.put(SOUTH_ATLANTIC, new Location(SOUTH_ATLANTIC, SEA,
                new Path(DAKAR, PathType.SHIP),
                new Path(BUENOS_AIRES, PathType.SHIP),
                new Path(CAPE_TOWN, PathType.SHIP),
                new Path(WEDDELL_SEA, PathType.SHIP)
        ));

        locations.put(WEDDELL_SEA, new Location(WEDDELL_SEA, SEA,
                new Path(BUENOS_AIRES, PathType.SHIP),
                new Path(SOUTH_ATLANTIC, PathType.SHIP),
                new Path(ANTARCTICA, PathType.SHIP)
        ));

        locations.put(INDIAN_OCEAN, new Location(INDIAN_OCEAN, SEA,
                new Path(CAPE_TOWN, PathType.SHIP),
                new Path(BOMBAY, PathType.SHIP),
                new Path(ANTARCTICA, PathType.SHIP),
                new Path(THE_OUTBACK, PathType.SHIP),
                new Path(SOUTH_CHINA_SEA, PathType.SHIP)
        ));

        locations.put(SOUTH_CHINA_SEA, new Location(SOUTH_CHINA_SEA, SEA,
                new Path(BOMBAY, PathType.SHIP),
                new Path(INDIAN_OCEAN, PathType.SHIP),
                new Path(HONG_KONG, PathType.SHIP),
                new Path(TOKYO, PathType.SHIP),
                new Path(SYDNEY, PathType.SHIP)
        ));

        logger.info("Locations connected (30 spaces)");
    }
}
