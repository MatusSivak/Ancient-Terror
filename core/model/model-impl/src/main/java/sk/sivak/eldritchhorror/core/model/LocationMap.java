package sk.sivak.eldritchhorror.core.model;

import java8.features.function.Predicate;
import sk.sivak.eldritchhorror.core.constants.location.CitySpecialty;
import sk.sivak.eldritchhorror.core.constants.location.FindNearestData;
import sk.sivak.eldritchhorror.core.constants.location.Location;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.constants.location.LocationInfo;
import sk.sivak.eldritchhorror.core.constants.tracker.GoogleServicesHolder;
import sk.sivak.eldritchhorror.core.model.util.LocationHelper;
import sk.sivak.eldritchhorror.core.model.util.LocationUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author msivak
 */
public class LocationMap implements LocationMapWrite {

    private Map<LocationId, Location> locations;
    private Map<LocationId, CitySpecialty> citySpecialties = new EnumMap<>(LocationId.class);

    @Override
    public void initLocations() {
        locations = new HashMap<>();
        new LocationHelper().initLocations(locations);
        initCitySpecialties();
    }

    private void initCitySpecialties() {
        citySpecialties = new EnumMap<>(LocationId.class);
        List<LocationId> cities = new ArrayList<>(LocationId.getCities());
        Collections.shuffle(cities);
        List<CitySpecialty> specials = new ArrayList<>(CitySpecialty.getSpecialTypes());
        Collections.shuffle(specials);

        if (!GoogleServicesHolder.isTutorialPassed()) {
            // Ensure Moscow offers Improve Attribute during the guided tutorial.
            cities.remove(LocationId.MOSCOW);
            cities.add(0, LocationId.MOSCOW);
            specials.remove(CitySpecialty.IMPROVE_ATTRIBUTE);
            specials.add(0, CitySpecialty.IMPROVE_ATTRIBUTE);
        }

        for (int i = 0; i < cities.size(); i++) {
            CitySpecialty specialty = i < specials.size() ? specials.get(i) : CitySpecialty.GAIN_ASSET;
            citySpecialties.put(cities.get(i), specialty);
        }
    }

    @Override
    public void loadCitySpecialties(Map<LocationId, CitySpecialty> loaded) {
        if (loaded == null || loaded.isEmpty()) {
            return;
        }
        citySpecialties = new EnumMap<>(LocationId.class);
        for (LocationId city : LocationId.getCities()) {
            CitySpecialty specialty = loaded.get(city);
            citySpecialties.put(city, specialty != null ? specialty : CitySpecialty.GAIN_ASSET);
        }
    }

    @Override
    public CitySpecialty getCitySpecialty(LocationId locationId) {
        if (locationId == null) {
            return null;
        }
        return citySpecialties.get(locationId);
    }

    @Override
    public Map<LocationId, CitySpecialty> getCitySpecialties() {
        return Collections.unmodifiableMap(citySpecialties);
    }

    @Override
    public LocationId relocateCitySpecialty(LocationId fromCity) {
        if (fromCity == null || !fromCity.isCity()) {
            return null;
        }
        CitySpecialty specialty = citySpecialties.get(fromCity);
        if (specialty == null || !specialty.isSpecial()) {
            return null;
        }
        List<LocationId> genericCities = new ArrayList<>();
        for (LocationId city : LocationId.getCities()) {
            if (city == fromCity) {
                continue;
            }
            CitySpecialty current = citySpecialties.get(city);
            if (current == null || !current.isSpecial()) {
                genericCities.add(city);
            }
        }
        if (genericCities.isEmpty()) {
            return null;
        }
        Collections.shuffle(genericCities);
        LocationId destination = genericCities.get(0);
        citySpecialties.put(fromCity, CitySpecialty.GAIN_ASSET);
        citySpecialties.put(destination, specialty);
        return destination;
    }

    @Override
    public LocationInfo getLocationInfo(LocationId locationId) {
        if (locationId == null) {
            return new Location(null, null);
        }
        return locations.get(locationId);
    }

    @Override
    public FindNearestData findNearest(LocationId startingLocation, Predicate<LocationInfo> predicate) {
        return LocationUtils.findNearest(this, startingLocation, predicate);
    }

}
