package sk.sivak.eldritchhorror.core.constants.location;

import java.util.*;

/**
 * All 30 locations on the world map: 12 cities, 9 wilderness spaces (including 5 land expeditions),
 * and 9 sea spaces (including Antarctica).
 *
 * @author msivak
 */
public enum LocationId {
    // 12 Cities
    SAN_FRANCISCO,
    NEW_YORK,
    MEXICO_CITY,
    BUENOS_AIRES,
    PARIS,
    MOSCOW,
    DAKAR,
    CAPE_TOWN,
    BOMBAY,
    HONG_KONG,
    TOKYO,
    SYDNEY,

    // 9 Wilderness spaces (5 Expeditions + 4 Frontiers)
    THE_AMAZON,
    THE_PYRAMIDS,
    THE_HEART_OF_AFRICA,
    THE_HIMALAYAS,
    TUNGUSKA,
    YUKON,
    GREENLAND,
    KAMCHATKA,
    THE_OUTBACK,

    // 9 Sea spaces (1 Expedition + 8 Ocean hubs)
    ANTARCTICA,
    ARCTIC_SEA,
    NORTH_PACIFIC,
    SOUTH_PACIFIC,
    MID_ATLANTIC,
    SOUTH_ATLANTIC,
    WEDDELL_SEA,
    INDIAN_OCEAN,
    SOUTH_CHINA_SEA;

    private static final List<LocationId> CITIES = Collections.unmodifiableList(Arrays.asList(
            SAN_FRANCISCO,
            NEW_YORK,
            MEXICO_CITY,
            BUENOS_AIRES,
            PARIS,
            MOSCOW,
            DAKAR,
            CAPE_TOWN,
            BOMBAY,
            HONG_KONG,
            TOKYO,
            SYDNEY
    ));

    public static List<LocationId> getCities() {
        return CITIES;
    }

    public boolean isCity() {
        return CITIES.contains(this);
    }

    public static List<LocationId> getRandomLocations(int count) {
        Stack<LocationId> locations = new Stack<>();
        locations.addAll(Arrays.asList(values()));
        Collections.shuffle(locations);
        List<LocationId> result = new LinkedList<>();
        for (int i = 0; i < count && !locations.isEmpty(); i++) {
            result.add(locations.pop());
        }
        return result;
    }

    @Override
    public String toString() {
        if (this == THE_HEART_OF_AFRICA) {
            return "The Heart of Africa";
        }
        if (this == MID_ATLANTIC) {
            return "Mid-Atlantic";
        }
        String[] words = name().split("_");
        StringBuilder result = new StringBuilder();
        for (String word : words) {
            word = word.toLowerCase();
            result.append(word.substring(0, 1).toUpperCase()).append(word.substring(1).toLowerCase()).append(" ");
        }
        return result.substring(0, result.length() - 1);
    }

    public String lastWordToLowercase() {
        String[] words = name().split("_");
        return words[words.length - 1].toLowerCase();
    }

    public String lastWordToCamelCase() {
        String lowercase = lastWordToLowercase();
        return lowercase.substring(0, 1).toUpperCase() + lowercase.substring(1);
    }
}
