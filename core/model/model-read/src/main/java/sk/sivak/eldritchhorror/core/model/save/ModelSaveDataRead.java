package sk.sivak.eldritchhorror.core.model.save;

public interface ModelSaveDataRead {
    int getInvestigatorCount();

    int getCurrentRound();

    long getPlayTimeMillis();

    Difficulty getDifficulty();

    enum Difficulty {
        EASY,
        NORMAL
    }
}
