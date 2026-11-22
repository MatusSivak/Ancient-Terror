package sk.sivak.eldritchhorror.core.model;

import org.junit.Test;
import sk.sivak.eldritchhorror.core.model.save.ModelSaveData;
import static org.junit.Assert.*;

public class GamePlayTimeTest {
    @Test public void countsWallTimeAcrossPausesAndResumesWithoutCountingTimeAway() {
        long[] now = {0};
        GamePlayTime timer = new GamePlayTime(() -> now[0]);
        timer.restore(0);
        now[0] += 5_000_000_000L;
        assertEquals(0, timer.millis());
        timer.setRunning(true);
        now[0] += 2_500_000_000L;
        timer.setRunning(true); // Repeated screen/lifecycle notifications do not reset the start.
        assertEquals(2500, timer.millis());
        timer.setRunning(false);
        now[0] += 86_400_000_000_000L;
        assertEquals(2500, timer.millis());
        timer.setRunning(true);
        now[0] += 1_500_000_000L;
        assertEquals(4000, timer.millis());
        timer.finish();
        timer.setRunning(true);
        now[0] += 50_000_000_000L;
        assertEquals(4000, timer.millis());
    }

    @Test public void restoresAccumulatedTimeAndStartsFreshForANewGame() {
        long[] now = {99_000_000_000L};
        GamePlayTime timer = new GamePlayTime(() -> now[0]);
        timer.restore(7200500);
        now[0] += 3_600_000_000_000L;
        assertEquals(7200500, timer.millis());
        timer.setRunning(true);
        now[0] += 500_000_000L;
        assertEquals(7201000, timer.millis());
        timer.finish();
        timer.restore(0);
        timer.setRunning(true);
        now[0] += 1_000_000_000L;
        assertEquals(1000, timer.millis());
    }

    @Test public void modelPreservesDurationThroughSaveLoadAndAcceptsLegacySaves() {
        ModelSaveData saved = new ModelSaveData();
        saved.setInvestigatorCount(2);
        saved.setPlayTimeMillis(123456);
        Model model = new Model();
        model.load(saved);
        assertEquals(123456, model.getPlayTimeMillis());
        assertEquals(123456, model.save().getPlayTimeMillis());
        ModelSaveData legacy = new ModelSaveData();
        legacy.setInvestigatorCount(2);
        model.load(legacy);
        assertEquals(0, model.getPlayTimeMillis());
    }
}
