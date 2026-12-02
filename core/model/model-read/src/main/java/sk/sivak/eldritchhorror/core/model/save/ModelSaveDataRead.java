package sk.sivak.eldritchhorror.core.model.save;

import sk.sivak.eldritchhorror.core.constants.location.CitySpecialty;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;

import java.util.Map;

public interface ModelSaveDataRead {
    int getInvestigatorCount();

    int getCurrentRound();

    long getPlayTimeMillis();

    Difficulty getDifficulty();

    Map<LocationId, CitySpecialty> getCitySpecialties();

    enum Difficulty {
        EASY,
        NORMAL
    }
}
