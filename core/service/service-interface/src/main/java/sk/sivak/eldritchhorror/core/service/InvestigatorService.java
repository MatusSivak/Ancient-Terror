package sk.sivak.eldritchhorror.core.service;

import rx.Single;
import sk.sivak.eldritchhorror.core.constants.gate.GateInfo;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.investigator.Stat;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.eventtype.data.investigator.DelayedData;
import sk.sivak.eldritchhorror.core.eventtype.data.investigator.InvestigatorRestriction;
import sk.sivak.eldritchhorror.core.eventtype.data.investigator.LoseImprovementData;

/**
 * @author msivak
 */
public interface InvestigatorService extends CommonService {

    void changeActiveInvestigator();

    void unsetActiveInvestigator();

    void changeActiveInvestigator(InvestigatorId investigatorId);

    void showActiveInvestigator(boolean displayTransition);

    void changeAndShowActiveInvestigator();

    Single<InvestigatorId> selectInvestigator(InvestigatorRestriction investigatorRestriction);

    /** Improve the specified skill, or let the player choose when skill is null. */
    void improveSkill(Stat skill);

    /** Offer up to 3 unowned Skill cards and grant the chosen one to the active investigator. */
    void learnNewSkill();

    void loseImprovement(LoseImprovementData loseImprovementData);

    void becomeDelayed(DelayedData delayedData);

    void endDelayed(InvestigatorId investigatorId);

    void lostInTimeAndSpace(InvestigatorId investigatorId);

    void showLostInTimeAndSpace(InvestigatorId investigatorId);

    void hideLostInTimeAndSpace(InvestigatorId investigatorId);

    void removeInvestigatorFromPlace(InvestigatorId investigatorId);

    void spawnInvestigator(InvestigatorId investigatorId, LocationId locationId);


    void putGateToTop(GateInfo selectedGate);

    void putGateToBottom(GateInfo selectedGate);

    Single<Boolean> spendCluesAsGroup(int cluesCount);

    void devourInvestigator(InvestigatorId investigatorId);

    void defeatInvestigator(InvestigatorId investigatorId, boolean health);

    void discardDefeatedInvestigator(InvestigatorId investigatorId);

    void removeDefeatedInvestigator(InvestigatorId investigatorId);

    void selectReplacingInvestigator(InvestigatorId removedInvestigator);

    void replaceInvestigators();
}
