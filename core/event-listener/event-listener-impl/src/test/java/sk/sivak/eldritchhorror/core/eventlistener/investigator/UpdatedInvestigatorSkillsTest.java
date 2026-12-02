package sk.sivak.eldritchhorror.core.eventlistener.investigator;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import rx.Single;
import sk.sivak.eldritchhorror.core.constants.action.ActionPhaseAction;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorInfo;
import sk.sivak.eldritchhorror.core.constants.investigator.Stat;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.constants.question.Answer;
import sk.sivak.eldritchhorror.core.constants.question.Question;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.action.ActionPhaseListener;
import sk.sivak.eldritchhorror.core.eventlistener.action.character.TheAstronomerActionListener;
import sk.sivak.eldritchhorror.core.eventlistener.action.character.TheBootleggerActionListener;
import sk.sivak.eldritchhorror.core.eventlistener.action.character.TheButlerActionListener;
import sk.sivak.eldritchhorror.core.eventqueue.EventQueueImpl;
import sk.sivak.eldritchhorror.core.eventtype.BeforeAfterEvent;
import sk.sivak.eldritchhorror.core.eventtype.DirectEvent;
import sk.sivak.eldritchhorror.core.eventtype.data.CollectAvailableActionsData;
import sk.sivak.eldritchhorror.core.eventtype.data.basic.TravelData;
import sk.sivak.eldritchhorror.core.eventtype.data.test.TestData;
import sk.sivak.eldritchhorror.core.model.ConditionsDeck;
import sk.sivak.eldritchhorror.core.model.Investigators;
import sk.sivak.eldritchhorror.core.model.LocationMap;
import sk.sivak.eldritchhorror.core.model.action.PerformedActions;
import sk.sivak.eldritchhorror.core.service.BasicActionService;
import sk.sivak.eldritchhorror.core.service.DoomOmenService;
import sk.sivak.eldritchhorror.core.service.GameService;
import sk.sivak.eldritchhorror.core.service.InvestigatorService;
import sk.sivak.eldritchhorror.core.service.Service;
import sk.sivak.eldritchhorror.core.service.TestService;
import sk.sivak.eldritchhorror.core.service.TokenService;

import java.lang.reflect.Proxy;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class UpdatedInvestigatorSkillsTest {

    private Investigators investigators;
    private EventQueueImpl events;
    private PerformedActions performed;
    private boolean acceptQuestion;
    private int questions;
    private int omenSelections;
    private int focusGained;
    private int ticketsGained;
    private int trades;
    private int freeActions;
    private TravelData lastMove;
    private int testSuccesses;
    private Stat testedStat;

    @Before
    public void setup() {
        ServicePlatform.nullifyInstance();
        investigators = new Investigators();
        investigators.initAvailableInvestigators(true);
        InvestigatorId[] ids = {
                InvestigatorId.THE_ACTRESS,
                InvestigatorId.THE_ASTRONOMER,
                InvestigatorId.THE_BOOTLEGGER,
                InvestigatorId.THE_BUTLER
        };
        investigators.initWithPlayers(ids.length);
        InvestigatorInfo[] selected = new InvestigatorInfo[ids.length];
        for (int i = 0; i < ids.length; i++) {
            for (InvestigatorInfo info : investigators.getAvailableInvestigators()) {
                if (info.getInvestigatorId() == ids[i]) {
                    selected[i] = info;
                }
            }
        }
        investigators.initSelectedInvestigators(selected);
        investigators.changeActiveInvestigator(InvestigatorId.THE_ACTRESS);

        ConditionsDeck conditions = new ConditionsDeck();
        conditions.createDeck();
        events = new EventQueueImpl();
        performed = new PerformedActions();
        performed.clearPerformedActionsMap();
        performed.init(ids);
        LocationMap map = new LocationMap();
        map.initLocations();

        ServicePlatform.get().setInvestigators(investigators);
        ServicePlatform.get().setConditionsDeck(conditions);
        ServicePlatform.get().setEventQueue(events);
        ServicePlatform.get().setPerformedActions(performed);
        ServicePlatform.get().setLocationMap(map);

        ServicePlatform.get().setService(proxy(Service.class, (method, args) -> null));
        ServicePlatform.get().setInvestigatorService(proxy(InvestigatorService.class, (method, args) -> null));
        ServicePlatform.get().setDoomOmenService(proxy(DoomOmenService.class, (method, args) -> {
            if (method.equals("selectNewOmen")) {
                omenSelections++;
            }
            return null;
        }));
        ServicePlatform.get().setTokenService(proxy(TokenService.class, (method, args) -> {
            if (method.equals("gainFocus")) {
                focusGained++;
            }
            return null;
        }));
        ServicePlatform.get().setBasicActionService(proxy(BasicActionService.class, (method, args) -> {
            if (method.equals("moveSpaces")) {
                lastMove = (TravelData) args[0];
            }
            if (method.equals("gainTravelTicket")) {
                ticketsGained++;
            }
            if (method.equals("trade")) {
                trades++;
            }
            if (method.equals("addFreeAction")) {
                freeActions++;
            }
            return null;
        }));
        ServicePlatform.get().setGameService(proxy(GameService.class, (method, args) -> {
            if (method.equals("ask")) {
                questions++;
                Answer<Boolean, Object> answer = new Answer<>();
                answer.setResponseData(acceptQuestion);
                return Single.just(answer);
            }
            return null;
        }));
        ServicePlatform.get().setTestService(proxy(TestService.class, (method, args) -> {
            if (method.equals("test")) {
                testedStat = (Stat) args[0];
                TestData data = new TestData();
                data.setDiceRolls(Collections.emptyList());
                data.setScoreBonus(testSuccesses);
                return Single.just(data);
            }
            if (method.equals("rerollDie")) {
                rerollDieCalls++;
            }
            return null;
        }));
    }

    private int rerollDieCalls;

    @After
    public void cleanup() {
        ServicePlatform.nullifyInstance();
    }

    @Test
    public void actressMethodActingRerollsOneDieOnlyForImprovedSkill() {
        new TheActressInitListener().justRegisterListeners();
        investigators.changeActiveInvestigator(InvestigatorId.THE_ACTRESS);
        rerollDieCalls = 0;

        TestData unimprovedTest = failedRollTestData(Stat.LORE);
        events.fireAfterEvent(BeforeAfterEvent.SHOW_ROLLED_DICES, unimprovedTest);
        assertEquals(0, questions);
        assertEquals(0, rerollDieCalls);

        acceptQuestion = true;
        investigators.getInvestigator(InvestigatorId.THE_ACTRESS).improveStat(Stat.LORE);
        TestData improvedTest = failedRollTestData(Stat.LORE);
        events.fireAfterEvent(BeforeAfterEvent.SHOW_ROLLED_DICES, improvedTest);
        assertEquals(1, questions);
        assertEquals(1, rerollDieCalls);

        TestData otherUnimprovedTest = failedRollTestData(Stat.STRENGTH);
        events.fireAfterEvent(BeforeAfterEvent.SHOW_ROLLED_DICES, otherUnimprovedTest);
        assertEquals(1, questions);
        assertEquals(1, rerollDieCalls);
    }

    private TestData failedRollTestData(Stat stat) {
        TestData data = new TestData();
        data.setStat(stat);
        data.setCalculatedDicePool(3);
        data.setMinScoreToEndTest(1);
        data.setDiceRolls(Collections.emptyList());
        return data;
    }

    @Test
    public void astronomerChartTheHeavensTestsObservationMovesOmenAndGainsFocus() {
        investigators.changeActiveInvestigator(InvestigatorId.THE_ASTRONOMER);
        ActionPhaseAction action = action(new TheAstronomerActionListener());
        assertFalse(action.isDisabled());

        testSuccesses = 0;
        action.execute();
        assertEquals(Stat.OBSERVATION, testedStat);
        assertEquals(0, omenSelections);
        assertEquals(0, focusGained);

        testSuccesses = 1;
        action.execute();
        assertEquals(1, omenSelections);
        assertEquals(1, focusGained);
    }

    @Test
    public void bootleggerMovingAloneDoesNotGrantTicket() {
        investigators.changeActiveInvestigator(InvestigatorId.THE_BOOTLEGGER);
        investigators.getInvestigator(InvestigatorId.THE_BOOTLEGGER).setCurrentLocationId(LocationId.PARIS);
        investigators.getInvestigator(InvestigatorId.THE_ACTRESS).setCurrentLocationId(LocationId.MOSCOW);
        investigators.getInvestigator(InvestigatorId.THE_ASTRONOMER).setCurrentLocationId(LocationId.MOSCOW);
        investigators.getInvestigator(InvestigatorId.THE_BUTLER).setCurrentLocationId(LocationId.MOSCOW);

        ActionPhaseAction action = action(new TheBootleggerActionListener());
        assertFalse(action.isDisabled());
        action.execute();
        assertNotNull(lastMove);
        assertEquals(0, questions);
        assertEquals(0, ticketsGained);
    }

    @Test
    public void butlerSwiftHandoffOnlyWorksOnCurrentSpace() {
        investigators.changeActiveInvestigator(InvestigatorId.THE_BUTLER);
        investigators.getInvestigator(InvestigatorId.THE_BUTLER).setCurrentLocationId(LocationId.PARIS);
        investigators.getInvestigator(InvestigatorId.THE_ACTRESS).setCurrentLocationId(LocationId.GREENLAND);
        investigators.getInvestigator(InvestigatorId.THE_ASTRONOMER).setCurrentLocationId(LocationId.MOSCOW);
        investigators.getInvestigator(InvestigatorId.THE_BOOTLEGGER).setCurrentLocationId(LocationId.MOSCOW);

        assertTrue(action(new TheButlerActionListener()).isDisabled());

        investigators.getInvestigator(InvestigatorId.THE_ACTRESS).setCurrentLocationId(LocationId.PARIS);
        ActionPhaseAction action = action(new TheButlerActionListener());
        assertFalse(action.isDisabled());
        action.execute();
        assertEquals(1, trades);
        assertEquals(1, freeActions);
    }

    private ActionPhaseAction action(ActionPhaseListener listener) {
        CollectAvailableActionsData data = new CollectAvailableActionsData();
        listener.onNotify(data);
        assertEquals(1, data.getActionPhaseActions().size());
        return data.getActionPhaseActions().get(0);
    }

    private interface Call {
        Object invoke(String method, Object[] args);
    }

    private <T> T proxy(Class<T> type, Call call) {
        return type.cast(Proxy.newProxyInstance(getClass().getClassLoader(), new Class[]{type}, (p, m, a) -> call.invoke(m.getName(), a)));
    }
}
