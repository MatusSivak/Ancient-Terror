package sk.sivak.eldritchhorror.core.action.impl.action;

import java.lang.reflect.Proxy;
import java.util.*;
import java.util.function.BiFunction;
import org.junit.*;
import sk.sivak.eldritchhorror.core.action.ServicePlatform;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.eventtype.AfterActionPerformedData;
import sk.sivak.eldritchhorror.core.model.*;
import sk.sivak.eldritchhorror.core.service.*;
import static org.junit.Assert.*;
import static sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId.*;

public class LostActionPhaseTest {
    private final List<InvestigatorId> order = Arrays.asList(THE_SPY, THE_SAILOR, THE_SOLDIER);
    private final Set<InvestigatorId> lost = EnumSet.noneOf(InvestigatorId.class);
    private final Set<InvestigatorId> noActions = EnumSet.noneOf(InvestigatorId.class);
    private final List<String> calls = new ArrayList<>();
    private InvestigatorId active = THE_SPY;

    @Before public void setup() {
        ServicePlatform.nullifyInstance();
        ServicePlatform.get().setInvestigators(mock(InvestigatorsWrite.class, (n,a) -> {
            switch (n) {
                case "getActiveInvestigatorId": return active;
                case "getInvestigatorOrder": case "getInvestigatorIdsInTurnOrder": return order;
                case "getInvestigator": return mock(InvestigatorWrite.class, (m,b) -> {
                    if (m.equals("isLostInTimeAndSpace")) return lost.contains(a[0]);
                    if (m.equals("isDelayed")) return true;
                    throw new AssertionError(m);
                });
                default: throw new AssertionError(n);
            }
        }));
        ServicePlatform.get().setPerformedActions(mock(PerformedActionsWrite.class, (n,a) -> {
            if (n.equals("clearFreeActions")) { noActions.add((InvestigatorId) a[0]); return null; }
            if (n.equals("canPerformAction")) return !noActions.contains(a[0]);
            if (n.equals("wantsToPerformAction")) return true;
            throw new AssertionError(n);
        }));
        ServicePlatform.get().setInvestigatorService(mock(InvestigatorService.class, (n,a) -> {
            calls.add(n + ":" + (a[0] instanceof InvestigatorId ? ((InvestigatorId) a[0]).name() : a[0]));
            return null;
        }));
        ServicePlatform.get().setGameService(mock(GameService.class, (n,a) -> { calls.add(n); return null; }));
        ServicePlatform.get().setService(mock(Service.class, (n,a) -> { calls.add(n); return null; }));
    }
    @After public void cleanup() { ServicePlatform.nullifyInstance(); }

    @Test public void lostFirstInvestigatorIsSkippedBeforeActionHooks() {
        lost.add(THE_SPY);
        new HasAnyFreeActionAction().execute().toBlocking().value();
        assertTrue(noActions.contains(THE_SPY));
        assertEquals(Arrays.asList("endDelayed:THE_SPY", "skipBeforeEvent"), calls);
    }

    @Test public void lostNextInvestigatorIsNeverPresentedEvenWithSpareActions() {
        lost.add(THE_SAILOR);
        advance();
        assertTrue(calls.contains("changeActiveInvestigator:THE_SOLDIER"));
        assertFalse(calls.contains("changeActiveInvestigator:THE_SAILOR"));
        assertFalse(calls.contains("changeAndShowPhase"));
    }

    @Test public void allLostEndsActionPhaseAndPreservesFirstEncounterInvestigator() {
        lost.addAll(order);
        new HasAnyFreeActionAction().execute().toBlocking().value();
        assertEquals(new HashSet<>(order), noActions);
        calls.clear();
        advance();
        assertEquals(Arrays.asList("hold", "changeActiveInvestigator:THE_SPY", "changeAndShowPhase", "initPhase", "release"), calls);
    }

    @Test public void lostLastInvestigatorDoesNotDelayEndOfPhase() {
        active = THE_SAILOR;
        noActions.add(THE_SPY);
        lost.add(THE_SOLDIER);
        advance();
        assertTrue(calls.contains("changeAndShowPhase"));
        assertFalse(calls.contains("showActiveInvestigator:true"));
    }

    private void advance() {
        WithAfterActionPerformedData action = new WithAfterActionPerformedData();
        AfterActionPerformedData data = new AfterActionPerformedData();
        data.setCanPerformAction(false);
        action.setInput(data);
        action.execute().toBlocking().value();
    }

    @SuppressWarnings("unchecked") private static <T> T mock(Class<T> type, BiFunction<String,Object[],Object> fn) {
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class[]{type}, (p,m,a) -> fn.apply(m.getName(),a));
    }
}

