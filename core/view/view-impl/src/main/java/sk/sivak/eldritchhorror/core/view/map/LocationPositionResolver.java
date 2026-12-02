package sk.sivak.eldritchhorror.core.view.map;

import com.badlogic.gdx.math.Vector2;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;

import static sk.sivak.eldritchhorror.core.constants.ViewProperties.MAP_HEIGHT;
import static sk.sivak.eldritchhorror.core.constants.ViewProperties.MAP_WIDTH;

/**
 * Resolves world-space coordinates (2955×1774 LibGDX bottom-left origin) for all 30 locations.
 *
 * @author msivak
 */
public class LocationPositionResolver {

    public static Vector2 resolve(LocationId locationId) {
        Vector2 vector2 = resolveInternal(locationId);
        vector2.y = MAP_HEIGHT - vector2.y;
        return vector2;
    }

    public static Vector2[] resolveAll(LocationId locationId) {
        Vector2[] result = new Vector2[3];
        Vector2 vector2 = resolveInternal(locationId);
        vector2.y = MAP_HEIGHT - vector2.y;

        result[0] = new Vector2(vector2.x - MAP_WIDTH, vector2.y);
        result[1] = vector2;
        result[2] = new Vector2(vector2.x + MAP_WIDTH, vector2.y);
        return result;
    }

    private static Vector2 resolveInternal(LocationId locationId) {
        switch (locationId) {
            // 12 Cities
            case SAN_FRANCISCO:
                return new Vector2(385, 635);
            case NEW_YORK:
                return new Vector2(815, 610);
            case MEXICO_CITY:
                return new Vector2(625, 835);
            case BUENOS_AIRES:
                return new Vector2(915, 1370);
            case PARIS:
                return new Vector2(1425, 525);
            case MOSCOW:
                return new Vector2(1775, 420);
            case DAKAR:
                return new Vector2(1340, 855);
            case CAPE_TOWN:
                return new Vector2(1600, 1295);
            case BOMBAY:
                return new Vector2(2035, 845);
            case HONG_KONG:
                return new Vector2(2410, 755);
            case TOKYO:
                return new Vector2(2625, 635);
            case SYDNEY:
                return new Vector2(2620, 1320);

            // 9 Wilderness spaces
            case THE_AMAZON:
                return new Vector2(890, 1085);
            case THE_PYRAMIDS:
                return new Vector2(1675, 740);
            case THE_HEART_OF_AFRICA:
                return new Vector2(1615, 1015);
            case THE_HIMALAYAS:
                return new Vector2(2165, 665);
            case TUNGUSKA:
                return new Vector2(2240, 405);
            case YUKON:
                return new Vector2(215, 385);
            case GREENLAND:
                return new Vector2(1095, 305);
            case KAMCHATKA:
                return new Vector2(2760, 380);
            case THE_OUTBACK:
                return new Vector2(2390, 1225);

            // 9 Sea spaces
            case ANTARCTICA:
                return new Vector2(1995, 1585);
            case ARCTIC_SEA:
                return new Vector2(1685, 185);
            case NORTH_PACIFIC:
                return new Vector2(125, 760);
            case SOUTH_PACIFIC:
                return new Vector2(295, 1290);
            case MID_ATLANTIC:
                return new Vector2(1065, 765);
            case SOUTH_ATLANTIC:
                return new Vector2(1270, 1265);
            case WEDDELL_SEA:
                return new Vector2(1390, 1520);
            case INDIAN_OCEAN:
                return new Vector2(1995, 1270);
            case SOUTH_CHINA_SEA:
                return new Vector2(2295, 995);
        }
        throw new IllegalArgumentException("Invalid space: " + locationId);
    }
}
