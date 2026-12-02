package sk.sivak.eldritchhorror.core.eventlistener.action.character;

import org.junit.Test;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorInfo;
import sk.sivak.eldritchhorror.core.constants.skill.SkillId;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventtype.data.CollectAvailableActionsData;
import sk.sivak.eldritchhorror.core.model.CluePoolRead;
import sk.sivak.eldritchhorror.core.model.Investigators;

import java.lang.reflect.Proxy;
import java.util.List;

import static org.junit.Assert.assertEquals;

public class SkillActionVisibilityTest {

    private static InvestigatorInfo find(List<InvestigatorInfo> list, InvestigatorId id) {
        for (InvestigatorInfo info : list) {
            if (info.getInvestigatorId() == id) {
                return info;
            }
        }
        throw new AssertionError("Missing investigator " + id);
    }

    @Test
    public void investigatorWhoLearnsAnotherActionSkillSeesThatAction() {
        Investigators investigators = new Investigators();
        investigators.initAvailableInvestigators(true);
        investigators.initWithPlayers(2);
        investigators.initSelectedInvestigators(new InvestigatorInfo[]{
                find(investigators.getAvailableInvestigators(), InvestigatorId.THE_SOLDIER),
                find(investigators.getAvailableInvestigators(), InvestigatorId.THE_SPY)
        });
        investigators.initActiveInvestigator();

        ServicePlatform platform = ServicePlatform.get();
        platform.setInvestigators(investigators);
        platform.setCluePoolRead((CluePoolRead) Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class[]{CluePoolRead.class},
                (proxy, method, args) -> 0));

        TheSpyActionListener spyActionListener = new TheSpyActionListener();

        CollectAvailableActionsData beforeLearning = new CollectAvailableActionsData();
        spyActionListener.onNotify(beforeLearning);
        assertEquals(0, beforeLearning.getActionPhaseActions().size());

        investigators.getInvestigator(InvestigatorId.THE_SOLDIER).learnSkill(SkillId.THE_SPY_ACTION);

        CollectAvailableActionsData afterLearning = new CollectAvailableActionsData();
        spyActionListener.onNotify(afterLearning);
        assertEquals(1, afterLearning.getActionPhaseActions().size());
        assertEquals(
                SkillId.THE_SPY_ACTION.getNameKey(),
                afterLearning.getActionPhaseActions().get(0).getActionButtonData().getActionName());
        assertEquals(
                SkillId.THE_SPY_ACTION.getDescriptionKey(),
                afterLearning.getActionPhaseActions().get(0).getGeneralDescription());
        assertEquals(
                "investigator/THE_SOLDIER.png",
                afterLearning.getActionPhaseActions().get(0).getActionButtonData().getTexturePath());
        assertEquals(true, afterLearning.getActionPhaseActions().get(0).getActionButtonData().needsMask());

        investigators.changeActiveInvestigator(InvestigatorId.THE_SPY);
        CollectAvailableActionsData afterSwitching = new CollectAvailableActionsData();
        spyActionListener.onNotify(afterSwitching);
        assertEquals(1, afterSwitching.getActionPhaseActions().size());
        assertEquals("investigator/THE_SPY.png",
                afterSwitching.getActionPhaseActions().get(0).getActionButtonData().getTexturePath());
    }
}
