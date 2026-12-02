package sk.sivak.eldritchhorror.core.model;

import sk.sivak.eldritchhorror.core.constants.location.CitySpecialty;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;

import java.util.Map;

/**
 * @author msivak
 */
public interface LocationMapWrite extends LocationMapRead {

    void initLocations();

    void loadCitySpecialties(Map<LocationId, CitySpecialty> specialties);

    /**
     * Moves the special city specialty from {@code fromCity} to a random city that does not currently
     * have a special specialty, turning {@code fromCity} into a generic city.
     *
     * @return the newly designated special city, or {@code null} if {@code fromCity} is not a special city
     */
    LocationId relocateCitySpecialty(LocationId fromCity);
}
