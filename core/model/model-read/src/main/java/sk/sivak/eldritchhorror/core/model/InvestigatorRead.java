package sk.sivak.eldritchhorror.core.model;

import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorInfo;
import sk.sivak.eldritchhorror.core.constants.investigator.Stat;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.constants.skill.SkillId;

import java.util.List;
import java.util.Map;

/**
 * @author msivak
 */
public interface InvestigatorRead {

    boolean isPassiveAbilityDisabled();

    void setPassiveAbilityDisabled(boolean passiveAbilityDisabled);

    InvestigatorInfo getInfo();

    int getCurrentHealth();

    int getCurrentSanity();

    LocationId getCurrentLocationId();

    int getTrainTickets();

    int getShipTickets();

    int getFocusTokens();

    int getStatBonus(Stat stat);

    Map<Stat, Integer> getStatBonusMap();

    boolean isDelayed();

    boolean isLostInTimeAndSpace();

    void setLostInTimeAndSpace(boolean lostInTimeAndSpace);

    List<SkillId> getSkills();

    boolean hasSkill(SkillId skillId);
}
