package sk.sivak.eldritchhorror.core.model.save;

import sk.sivak.eldritchhorror.core.constants.location.CitySpecialty;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;

import java.util.Map;

public class ModelSaveData implements SaveDataWrite.ModelSaveDataWrite {
    private int investigatorCount;
    private int currentRound;
    private Difficulty difficulty;
    private long playTimeMillis;
    private Map<LocationId, CitySpecialty> citySpecialties;

    @Override public long getPlayTimeMillis() { return playTimeMillis; }
    public void setPlayTimeMillis(long millis) { playTimeMillis = millis; }

    @Override
    public Map<LocationId, CitySpecialty> getCitySpecialties() {
        return citySpecialties;
    }

    @Override
    public void setCitySpecialties(Map<LocationId, CitySpecialty> citySpecialties) {
        this.citySpecialties = citySpecialties;
    }

    public void setInvestigatorCount(int investigatorCount) {
        this.investigatorCount = investigatorCount;
    }

    public void setCurrentRound(int currentRound) {
        this.currentRound = currentRound;
    }

    @Override
    public int getInvestigatorCount() {
        return investigatorCount;
    }

    @Override
    public int getCurrentRound() {
        return currentRound;
    }

    @Override
    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }
}
