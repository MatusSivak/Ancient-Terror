package sk.sivak.eldritchhorror.core.eventtype.data.encounter;

import com.badlogic.gdx.math.Vector2;
import sk.sivak.eldritchhorror.core.constants.encounter.EncounterButtonData;
import sk.sivak.eldritchhorror.core.constants.encounter.EncounterType;
import sk.sivak.eldritchhorror.core.constants.location.CitySpecialty;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;

public class LocationEncounter extends Encounter {

    private final LocationId locationId;
    private final CitySpecialty citySpecialty;
    private final LocationEncounterType locationEncounterType;

    public LocationEncounter(LocationId locationId, CitySpecialty citySpecialty) {
        super(EncounterType.LOCATION);
        this.locationId = locationId;
        this.citySpecialty = citySpecialty != null ? citySpecialty : CitySpecialty.GAIN_ASSET;
        this.locationEncounterType = null;
    }

    public LocationEncounter(LocationEncounterType locationEncounterType) {
        super(EncounterType.LOCATION);
        this.locationId = null;
        this.citySpecialty = null;
        this.locationEncounterType = locationEncounterType;
    }

    public LocationId getLocationId() {
        return locationId;
    }

    public CitySpecialty getCitySpecialty() {
        return citySpecialty;
    }

    public LocationEncounterType getLocationEncounterType() {
        return locationEncounterType;
    }

    @Override
    public EncounterButtonData buildButtonData() {
        EncounterButtonData encounterButtonData = super.buildButtonData();
        if (locationId != null && citySpecialty != null) {
            encounterButtonData.setButtonIcon(citySpecialty.isSpecial() ? "encounter/big_city.png" : "encounter/CITY.png");
            encounterButtonData.setFirstLine(locationId.toString());
            if (citySpecialty.isSpecial()) {
                encounterButtonData.setSecondLine(citySpecialty.getI18nKey());
            }
        } else if (locationEncounterType != null) {
            encounterButtonData.setButtonIcon("encounter/big_city.png");
            encounterButtonData.setFirstLine(locationEncounterType.locationName);
            encounterButtonData.setSecondLine(locationEncounterType.locationEffect);
        }
        encounterButtonData.setOffset(new Vector2(0, 1));
        return encounterButtonData;
    }

    public enum LocationEncounterType {
        SAN_FRANCISCO("San Francisco", "Improve Observation"),
        BUENOS_AIRES("Buenos Aires", "Gain Ritual Spells"),
        ARKHAM("Arkham", "Gain Incantation Spells"),
        LONDON("London", "Spawn Clues"),
        ROME("Rome", "Improve Will"),
        ISTANBUL("Istanbul", "Improve Influence"),
        SHANGHAI("Shanghai", "Improve Lore"),
        TOKYO("Tokyo", "Defeat Monsters"),
        SYDNEY("Sydney", "Improve Strength"),
        LEARN_SKILL("Learn Skill", "Learn Skill"),
        GAIN_ARTIFACT("Gain Artifact", "Gain Artifact"),
        GAIN_ASSET("Gain Asset", "Gain Assets");

        private final String locationName;
        private final String locationEffect;

        LocationEncounterType(String locationName, String locationEffect) {
            this.locationName = locationName;
            this.locationEffect = locationEffect;
        }

        public String getLocationName() {
            return locationName;
        }

        public String getLocationEffect() {
            return locationEffect;
        }
    }
}
