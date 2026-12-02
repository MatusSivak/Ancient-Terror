package sk.sivak.eldritchhorror.core.action.impl.encounter.execute;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
import sk.sivak.eldritchhorror.core.action.ServicePlatform;
import sk.sivak.eldritchhorror.core.constants.location.CitySpecialty;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.constants.tracker.GoogleServicesHolder;
import sk.sivak.eldritchhorror.core.eventtype.data.encounter.LocationEncounter;
import sk.sivak.eldritchhorror.core.model.LocationEncounterDeckWrite;

import static sk.sivak.eldritchhorror.core.constants.tracker.AnalyticsCategory.ENCOUNTER;

public class LocationEncounterExecutor {

    private static final Logger logger = LogManager.getLogger(LocationEncounterExecutor.class);

    public static void execute(LocationEncounter input) {
        LocationEncounterDeckWrite locationEncounterDeck = ServicePlatform.get().getLocationEncounterDeck();
        LocationId cityLocation = input.getLocationId();
        CitySpecialty resolvedSpecialty = input.getCitySpecialty();
        LocationEncounter.LocationEncounterType deckType;
        int page;
        String headerName;

        if (cityLocation != null && resolvedSpecialty != null) {
            LocationEncounterDeckWrite.DrawnCard drawn = locationEncounterDeck.drawSpecialtyCard(resolvedSpecialty);
            deckType = LocationEncounter.LocationEncounterType.valueOf(drawn.getDeckKey());
            page = drawn.getPage();
            headerName = cityLocation.toString();
            logger.info("Drawing " + headerName + " (" + resolvedSpecialty + " -> " + deckType + ") page=" + page);
            GoogleServicesHolder.getAnalyticsTracker().trackInteraction(ENCOUNTER, "Location", headerName + ":" + resolvedSpecialty.name());
        } else {
            deckType = input.getLocationEncounterType();
            page = locationEncounterDeck.drawCard(deckType.getLocationName());
            headerName = deckType.getLocationName();
            cityLocation = ServicePlatform.get().getInvestigators().getActiveInvestigator().getCurrentLocationId();
            logger.info("Drawing " + headerName + " page=" + page);
            GoogleServicesHolder.getAnalyticsTracker().trackInteraction(ENCOUNTER, "Location", headerName);
        }

        ServicePlatform.get().getService().hold();
        ServicePlatform.get().getService().hideSelectEncounterTable();
        ServicePlatform.get().getService().showLocationBackground(cityLocation);
        ServicePlatform.get().getEventListenerProvider().executeLocationEncounter(page, deckType, headerName);
        ServicePlatform.get().getEncounterService().endOfEncounter(input);
        ServicePlatform.get().getService().hideBackground();
        if (cityLocation != null && resolvedSpecialty != null && resolvedSpecialty.isSpecial()) {
            ServicePlatform.get().getService().relocateSpecialCity(cityLocation);
        }
        ServicePlatform.get().getEncounterService().insertDefeatSequencePoint();
        ServicePlatform.get().getService().release();
    }
}
