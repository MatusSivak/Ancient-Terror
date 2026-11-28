package sk.sivak.eldritchhorror.core.action.impl.test;

import org.junit.Test;
import sk.sivak.eldritchhorror.core.constants.test.DiceRoll;
import sk.sivak.eldritchhorror.core.eventtype.data.test.TestData;

import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class TestDataScoringTest {

    @Test
    public void isSuccessfulCountsVeryGoodAsTwoSuccesses() {
        TestData testData = new TestData();
        testData.setMinScoreToBeSuccessful(3);
        DiceRoll six = new DiceRoll(DiceRoll.Score.VERY_GOOD);
        DiceRoll five = new DiceRoll(DiceRoll.Score.GOOD);
        testData.setDiceRolls(Arrays.asList(six, five));

        assertEquals(3, testData.getScore());
        assertTrue(testData.isSuccessful());
    }

    @Test
    public void hasFailedDiceRemainsTrueEvenWhenScoreBonusExceedsDicePool() {
        TestData testData = new TestData();
        testData.setBaseStatValue(2);
        testData.setScoreBonus(2);
        testData.setMinScoreToEndTest(4);

        DiceRoll good = new DiceRoll(DiceRoll.Score.GOOD);
        DiceRoll bad = new DiceRoll(DiceRoll.Score.BAD);
        testData.setDiceRolls(Arrays.asList(good, bad));

        assertTrue(testData.getScore() >= testData.getCalculatedDicePool());
        assertFalse(testData.hasReachedMinScoreToEndTest());
        assertTrue(testData.hasFailedDice());
    }
}
