package sk.sivak.eldritchhorror.core.model;

import org.junit.Test;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorInfo;
import sk.sivak.eldritchhorror.core.constants.skill.SkillId;
import sk.sivak.eldritchhorror.core.model.save.InvestigatorsSaveData;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class InvestigatorSkillsTest {

    private static InvestigatorInfo find(List<InvestigatorInfo> list, InvestigatorId id) {
        for (InvestigatorInfo info : list) {
            if (info.getInvestigatorId() == id) {
                return info;
            }
        }
        throw new AssertionError("Missing investigator " + id);
    }

    @Test
    public void investigatorStartsWithOwnActionAndAbilityAndCanLearnMore() {
        Investigators investigators = new Investigators();
        investigators.initAvailableInvestigators(true);
        investigators.initWithPlayers(2);
        investigators.initSelectedInvestigators(new InvestigatorInfo[]{
                find(investigators.getAvailableInvestigators(), InvestigatorId.THE_SPY),
                find(investigators.getAvailableInvestigators(), InvestigatorId.THE_SOLDIER)
        });

        InvestigatorWrite spy = investigators.getInvestigator(InvestigatorId.THE_SPY);
        assertEquals(Arrays.asList(SkillId.THE_SPY_ACTION, SkillId.THE_SPY_ABILITY), spy.getSkills());
        assertTrue(spy.hasSkill(SkillId.THE_SPY_ACTION));
        assertFalse(spy.hasSkill(SkillId.THE_SOLDIER_ACTION));

        spy.learnSkill(SkillId.THE_SOLDIER_ACTION);
        spy.learnSkill(SkillId.THE_SOLDIER_ACTION); // deduplicated
        assertEquals(Arrays.asList(SkillId.THE_SPY_ACTION, SkillId.THE_SPY_ABILITY, SkillId.THE_SOLDIER_ACTION), spy.getSkills());

        List<? extends InvestigatorRead> soldierActionOwners = investigators.getInvestigatorsWithSkill(SkillId.THE_SOLDIER_ACTION);
        assertEquals(2, soldierActionOwners.size());
    }

    @Test
    public void saveAndLoadPreservesLearnedSkillsAndSupportsLegacySaves() {
        Investigators original = new Investigators();
        original.initAvailableInvestigators(true);
        original.initWithPlayers(1);
        original.initSelectedInvestigators(new InvestigatorInfo[]{
                find(original.getAvailableInvestigators(), InvestigatorId.THE_SPY)
        });
        original.getInvestigator(InvestigatorId.THE_SPY).learnSkill(SkillId.THE_ASTRONOMER_ABILITY);

        InvestigatorsSaveData saved = original.save();

        Investigators restored = new Investigators();
        restored.load(saved, true);
        assertEquals(
                Arrays.asList(SkillId.THE_SPY_ACTION, SkillId.THE_SPY_ABILITY, SkillId.THE_ASTRONOMER_ABILITY),
                restored.getInvestigator(InvestigatorId.THE_SPY).getSkills());

        // Simulate legacy save without a skills list.
        InvestigatorsSaveData.InvestigatorSaveData legacyEntry =
                (InvestigatorsSaveData.InvestigatorSaveData) saved.getSelectedInvestigators().get(0);
        legacyEntry.setSkills(null);

        Investigators legacyRestored = new Investigators();
        legacyRestored.load(saved, true);
        assertEquals(
                Arrays.asList(SkillId.THE_SPY_ACTION, SkillId.THE_SPY_ABILITY),
                legacyRestored.getInvestigator(InvestigatorId.THE_SPY).getSkills());
    }
}
