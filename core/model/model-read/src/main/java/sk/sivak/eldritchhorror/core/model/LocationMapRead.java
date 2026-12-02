package sk.sivak.eldritchhorror.core.model;

import java8.features.function.Predicate;
import sk.sivak.eldritchhorror.core.constants.location.CitySpecialty;
import sk.sivak.eldritchhorror.core.constants.location.FindNearestData;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.constants.location.LocationInfo;

import java.util.Map;

/**
 * @author msivak
 */
public interface LocationMapRead {

    LocationInfo getLocationInfo(LocationId locationId);

    FindNearestData findNearest(LocationId startingLocation, Predicate<LocationInfo> predicate);

    CitySpecialty getCitySpecialty(LocationId locationId);

    Map<LocationId, CitySpecialty> getCitySpecialties();

}
