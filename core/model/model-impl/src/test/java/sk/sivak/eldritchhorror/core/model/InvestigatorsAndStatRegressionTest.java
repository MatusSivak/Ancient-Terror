package sk.sivak.eldritchhorror.core.model;

import org.junit.Test;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.investigator.Stat;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.model.save.InvestigatorsSaveData;

import static org.junit.Assert.*;

public class InvestigatorsAndStatRegressionTest {

    @Test
    public void loseImprovementOnUnimprovedStatDoesNotThrowNpe() {
        Investigator investigator = new Investigator();
        investigator.loseImprovement(Stat.LORE, 1);
        assertEquals(0, investigator.getStatBonus(Stat.LORE));
    }

    @Test
    public void defeatedCauseSurvivesSaveLoadRoundTripAndNewGameResetsCounter() {
        Investigators investigators = new Investigators();
        investigators.initAvailableInvestigators(false);
        investigators.initWithPlayers(1);
        InvestigatorId id = investigators.getAvailableInvestigators().get(0).getInvestigatorId();
        investigators.initSelectedInvestigators(new sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorInfo[]{
                investigators.getAvailableInvestigators().get(0)
        });
        InvestigatorWrite inv = investigators.getInvestigator(id);
        inv.setCurrentLocationId(LocationId.LONDON);
        inv.setCurrentHealth(0);
        inv.setCurrentSanity(4);
        investigators.defeatInvestigator(id);
        assertEquals(1, investigators.getDefeatedOrDevouredCount());

        InvestigatorsSaveData firstSave = investigators.save();
        assertTrue(firstSave.getDefeatedInvestigators().get(0).getDefeatedByHealth());

        // Reload and re-save 10 times: must stay deterministically defeatedByHealth == true
        for (int i = 0; i < 10; i++) {
            Investigators reloaded = new Investigators();
            reloaded.load(firstSave, false);
            InvestigatorsSaveData reSaved = reloaded.save();
            assertTrue("Defeated cause flipped on roundtrip " + i,
                    reSaved.getDefeatedInvestigators().get(0).getDefeatedByHealth());
        }

        // New game resets defeatedOrDevouredCount
        investigators.initAvailableInvestigators(false);
        assertEquals(0, investigators.getDefeatedOrDevouredCount());
    }
}
