package sk.sivak.eldritchhorror.core.model;

import org.junit.After;
import org.junit.Test;
import sk.sivak.eldritchhorror.core.constants.gate.Gate;
import sk.sivak.eldritchhorror.core.constants.gate.GateColor;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorInfo;
import sk.sivak.eldritchhorror.core.constants.location.CitySpecialty;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.constants.location.LocationInfo;
import sk.sivak.eldritchhorror.core.constants.location.LocationType;
import sk.sivak.eldritchhorror.core.constants.location.PathType;
import sk.sivak.eldritchhorror.core.constants.tracker.GoogleServicesHolder;
import sk.sivak.eldritchhorror.core.model.encounter.LocationEncounterDeck;
import sk.sivak.eldritchhorror.core.model.util.GateHelper;
import sk.sivak.eldritchhorror.core.model.util.InvestigatorsHelper;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Random;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class WorldMapAndSpecialtyTest {

    private final boolean previousTutorialPassed = GoogleServicesHolder.isTutorialPassed();

    @After
    public void restoreTutorialFlag() {
        GoogleServicesHolder.setTutorialPassed(previousTutorialPassed);
    }

    @Test
    public void worldMapHas30ConnectedSpacesWithSymmetricRoutesAndExpectedTypeCounts() {
        GoogleServicesHolder.setTutorialPassed(true);
        LocationMap map = new LocationMap();
        map.initLocations();

        assertEquals(30, LocationId.values().length);
        int cities = 0, wilderness = 0, sea = 0;
        for (LocationId id : LocationId.values()) {
            LocationInfo info = map.getLocationInfo(id);
            assertNotNull("Missing LocationInfo for " + id, info);
            if (info.getLocationType() == LocationType.CITY) cities++;
            else if (info.getLocationType() == LocationType.WILDERNESS) wilderness++;
            else if (info.getLocationType() == LocationType.SEA) sea++;

            assertTrue("No connections for " + id, !info.getConnections().isEmpty());
            for (LocationInfo.Connection conn : info.getConnections()) {
                LocationInfo neighbor = map.getLocationInfo(conn.getLocationId());
                assertNotNull("Missing neighbor " + conn.getLocationId(), neighbor);
                boolean reverseMatches = neighbor.getConnections().stream()
                        .anyMatch(back -> back.getLocationId() == id && back.getPathType() == conn.getPathType());
                assertTrue("Asymmetric route " + id + " <-> " + conn.getLocationId(), reverseMatches);
            }
        }
        assertEquals(12, cities);
        assertEquals(9, wilderness);
        assertEquals(9, sea);

        Set<LocationId> visited = EnumSet.noneOf(LocationId.class);
        Queue<LocationId> queue = new ArrayDeque<>();
        visited.add(LocationId.PARIS);
        queue.add(LocationId.PARIS);
        while (!queue.isEmpty()) {
            LocationId current = queue.poll();
            for (LocationInfo.Connection conn : map.getLocationInfo(current).getConnections()) {
                if (visited.add(conn.getLocationId())) {
                    queue.add(conn.getLocationId());
                }
            }
        }
        assertEquals("Every space on the 30-space map must be reachable", 30, visited.size());
    }

    @Test
    public void dynamicCitySpecialtiesAssignSixUniqueSpecialCitiesAndSixGenericCities() {
        GoogleServicesHolder.setTutorialPassed(true);
        LocationMap map = new LocationMap();
        map.initLocations();

        Map<LocationId, CitySpecialty> specialties = map.getCitySpecialties();
        assertEquals(12, specialties.size());
        Set<CitySpecialty> seenSpecial = EnumSet.noneOf(CitySpecialty.class);
        int genericCount = 0;
        for (LocationId city : LocationId.getCities()) {
            CitySpecialty specialty = specialties.get(city);
            assertNotNull("Missing specialty for " + city, specialty);
            if (specialty.isSpecial()) {
                assertTrue("Duplicate special city specialty: " + specialty, seenSpecial.add(specialty));
            } else {
                assertEquals(CitySpecialty.GAIN_ASSET, specialty);
                genericCount++;
            }
        }
        assertEquals(6, seenSpecial.size());
        assertEquals(6, genericCount);
    }

    @Test
    public void tutorialPinsMoscowToImproveAttributeAndSaveLoadRestoresSpecialties() {
        GoogleServicesHolder.setTutorialPassed(false);
        LocationMap tutorialMap = new LocationMap();
        tutorialMap.initLocations();
        assertEquals(CitySpecialty.IMPROVE_ATTRIBUTE, tutorialMap.getCitySpecialty(LocationId.MOSCOW));

        GoogleServicesHolder.setTutorialPassed(true);
        Map<LocationId, CitySpecialty> custom = new EnumMap<>(LocationId.class);
        custom.put(LocationId.TOKYO, CitySpecialty.LEARN_SKILL);
        custom.put(LocationId.PARIS, CitySpecialty.GAIN_ARTIFACT);
        custom.put(LocationId.NEW_YORK, CitySpecialty.GAIN_ASSET);

        LocationMap restored = new LocationMap();
        restored.initLocations();
        restored.loadCitySpecialties(custom);
        assertEquals(CitySpecialty.LEARN_SKILL, restored.getCitySpecialty(LocationId.TOKYO));
        assertEquals(CitySpecialty.GAIN_ARTIFACT, restored.getCitySpecialty(LocationId.PARIS));
        assertEquals(CitySpecialty.GAIN_ASSET, restored.getCitySpecialty(LocationId.NEW_YORK));
    }

    @Test
    public void weightedGateStackCoversAll30SpacesWithBlueHalfAsLikely() {
        GoogleServicesHolder.setTutorialPassed(true);
        GateHelper helper = new GateHelper();
        Random seeded = new Random(42L);
        Set<LocationId> seenLocations = EnumSet.noneOf(LocationId.class);
        int red = 0, green = 0, blue = 0;
        for (int trial = 0; trial < 100; trial++) {
            List<Gate> gates = new ArrayList<>();
            helper.initGateStack(gates, seeded);
            assertEquals(30, gates.size());
            for (Gate gate : gates) {
                seenLocations.add(gate.getLocationId());
                if (gate.getGateColor() == GateColor.RED) red++;
                else if (gate.getGateColor() == GateColor.GREEN) green++;
                else if (gate.getGateColor() == GateColor.BLUE) blue++;
            }
        }
        assertEquals(30, seenLocations.size());
        int total = red + green + blue;
        double blueRatio = (double) blue / total;
        double redRatio = (double) red / total;
        double greenRatio = (double) green / total;
        assertTrue("Expected BLUE ratio near 0.20, got " + blueRatio, blueRatio > 0.16 && blueRatio < 0.24);
        assertTrue("Expected RED ratio near 0.40, got " + redRatio, redRatio > 0.36 && redRatio < 0.44);
        assertTrue("Expected GREEN ratio near 0.40, got " + greenRatio, greenRatio > 0.36 && greenRatio < 0.44);
    }

    @Test
    public void locationEncounterDeckSupportsAllSevenSpecialtiesAndTutorialFirstDraw() {
        GoogleServicesHolder.setTutorialPassed(false);
        LocationEncounterDeck deck = new LocationEncounterDeck();
        deck.init();
        LocationEncounterDeckWrite.DrawnCard tutorialFirst = deck.drawSpecialtyCard(CitySpecialty.IMPROVE_ATTRIBUTE);
        assertEquals("ISTANBUL", tutorialFirst.getDeckKey());
        assertEquals(4, tutorialFirst.getPage());

        GoogleServicesHolder.setTutorialPassed(true);
        deck.init();
        for (CitySpecialty specialty : CitySpecialty.values()) {
            LocationEncounterDeckWrite.DrawnCard drawn = deck.drawSpecialtyCard(specialty);
            assertNotNull("Null encounter for " + specialty, drawn);
            assertTrue(drawn.getPage() >= 1 && drawn.getPage() <= 16);
        }
    }

    @Test
    public void investigatorsAreDistributedAcrossWorldMapAndMatchRoleSynergies() {
        LocationMap map = new LocationMap();
        map.initLocations();
        List<InvestigatorInfo> all = InvestigatorsHelper.initAvailableInvestigators(true);
        assertEquals(30, all.size());

        Map<LocationId, Integer> counts = new EnumMap<>(LocationId.class);
        Map<InvestigatorId, LocationId> byId = new EnumMap<>(InvestigatorId.class);
        for (InvestigatorInfo info : all) {
            LocationId loc = info.getLocationId();
            assertNotNull("Missing starting location for " + info.getInvestigatorId(), loc);
            counts.merge(loc, 1, Integer::sum);
            byId.put(info.getInvestigatorId(), loc);
        }

        assertTrue("Expected broad world distribution (>= 22 distinct spaces), got " + counts.size(), counts.size() >= 22);
        for (Map.Entry<LocationId, Integer> entry : counts.entrySet()) {
            assertTrue("Too many investigators clustered at " + entry.getKey() + ": " + entry.getValue(), entry.getValue() <= 2);
        }

        // Tutorial & mechanical role invariants
        assertEquals(LocationId.PARIS, byId.get(InvestigatorId.THE_SPY));
        assertEquals(LocationType.SEA, map.getLocationInfo(byId.get(InvestigatorId.THE_SAILOR)).getLocationType());
        assertEquals(LocationType.WILDERNESS, map.getLocationInfo(byId.get(InvestigatorId.THE_EXPEDITION_LEADER)).getLocationType());
        assertTrue(map.getLocationInfo(byId.get(InvestigatorId.THE_EXPLORER)).getConnections().stream()
                .anyMatch(c -> c.getPathType() == PathType.WALK));
        assertTrue(map.getLocationInfo(byId.get(InvestigatorId.THE_BOOTLEGGER)).getConnections().stream()
                .anyMatch(c -> c.getPathType() == PathType.TRAIN || c.getPathType() == PathType.SHIP));
        assertTrue(byId.get(InvestigatorId.THE_POLITICIAN).isCity());
        assertTrue(byId.get(InvestigatorId.THE_SALESMAN).isCity());
        assertTrue(map.getLocationInfo(byId.get(InvestigatorId.THE_NUN)).getConnections().stream()
                .anyMatch(c -> c.getPathType() == PathType.SHIP));
        assertTrue(map.getLocationInfo(byId.get(InvestigatorId.THE_DILETTANTE)).getConnections().stream()
                .anyMatch(c -> c.getPathType() == PathType.SHIP));
    }

    @Test
    public void relocatingSpecialCityMovesCircleToNonSpecialCityAndPreservesSixSpecialCities() {
        GoogleServicesHolder.setTutorialPassed(true);
        LocationMap map = new LocationMap();
        map.initLocations();

        for (int step = 0; step < 25; step++) {
            LocationId specialCity = null;
            LocationId genericCity = null;
            for (LocationId city : LocationId.getCities()) {
                CitySpecialty sp = map.getCitySpecialty(city);
                if (sp.isSpecial() && specialCity == null) specialCity = city;
                if (!sp.isSpecial() && genericCity == null) genericCity = city;
            }
            assertNotNull(specialCity);
            assertNotNull(genericCity);

            // Generic city and non-city must not relocate
            assertEquals(null, map.relocateCitySpecialty(genericCity));
            assertEquals(null, map.relocateCitySpecialty(LocationId.THE_AMAZON));

            CitySpecialty movedSpecialty = map.getCitySpecialty(specialCity);
            Set<LocationId> previouslyGeneric = EnumSet.noneOf(LocationId.class);
            for (LocationId city : LocationId.getCities()) {
                if (!map.getCitySpecialty(city).isSpecial()) {
                    previouslyGeneric.add(city);
                }
            }

            LocationId destination = map.relocateCitySpecialty(specialCity);
            assertNotNull(destination);
            assertTrue("Must move to a city that did not already have a circle", previouslyGeneric.contains(destination));
            assertEquals(CitySpecialty.GAIN_ASSET, map.getCitySpecialty(specialCity));
            assertEquals(movedSpecialty, map.getCitySpecialty(destination));

            Set<CitySpecialty> uniqueSpecials = EnumSet.noneOf(CitySpecialty.class);
            int genericCount = 0;
            for (LocationId city : LocationId.getCities()) {
                CitySpecialty sp = map.getCitySpecialty(city);
                if (sp.isSpecial()) {
                    assertTrue("Duplicate special specialty after relocation: " + sp, uniqueSpecials.add(sp));
                } else {
                    genericCount++;
                }
            }
            assertEquals(6, uniqueSpecials.size());
            assertEquals(6, genericCount);
        }
    }
}
