package sk.sivak.eldritchhorror.core.eventlistener.encounter.location;

import java.lang.reflect.Proxy;
import java.util.*;
import java.util.function.BiFunction;
import org.junit.After;
import org.junit.Test;
import rx.Single;
import sk.sivak.eldritchhorror.core.commandqueue.*;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.constants.monster.*;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.model.*;
import sk.sivak.eldritchhorror.core.service.*;
import static org.junit.Assert.*;

public class TokyoMonsterSelectionPaperTest {
    private final CommandQueueFacadeImpl facade = new CommandQueueFacadeImpl();
    private final List<String> events = new ArrayList<>();
    private boolean visible = true, paperExists = true;

    @After public void cleanup() {
        CommandQueueImpl.nullifyInstance();
        ServicePlatform.nullifyInstance();
    }

    @Test public void chooserIsUncoveredThenExistingPaperReturnsBeforeCombat() { runScenario(false); }
    @Test public void cancelledSelectionRestoresPaperAndFinishesWithoutCombat() { runScenario(true); }

    private void runScenario(boolean cancelled) {
        CommandQueueImpl.nullifyInstance();
        ServicePlatform.nullifyInstance();
        CommandQueueImpl queue = CommandQueueImpl.get();
        List<Throwable> errors = new ArrayList<>();
        queue.setThrowableConsumer(errors::add);
        ServicePlatform.get().setService(mock(Service.class, (n,a) -> common(n)));
        ServicePlatform.get().setEncounterService(mock(EncounterService.class, (n,a) -> {
            switch (n) {
                case "hold": case "release": return common(n);
                case "typeInfo": case "typeFlavor":
                    enqueue(n, () -> assertTrue("Text typed on hidden/closed paper", visible && paperExists)); return null;
                case "hideTypewriterPaper": enqueue("hide", () -> visible = false); return null;
                case "showTypewriterPaper":
                    assertEquals(false, a[0]);
                    enqueue("show", () -> { assertTrue(paperExists); visible = true; }); return null;
                case "finishTypewriterPaper": enqueue("finish", () -> { paperExists = false; visible = false; }); return null;
                case "displayButtons": return Single.<Integer>create(sub -> {
                    AbstractCommand<Object,Integer> button = command("OK", () -> assertTrue(visible));
                    button.addOnCompletedListener(sub);
                    facade.execute(button);
                });
                default: throw new AssertionError(n);
            }
        }));
        List<MonsterInfo> monsters = Arrays.asList(new SkeletonMonster(), new SkeletonMonster());
        ServicePlatform.get().setMonsterCup(mock(MonsterCupWrite.class, (n,a) -> monsters));
        ServicePlatform.get().setMonsterService(mock(MonsterService.class, (n,a) -> {
            if (n.equals("selectSingleMonster")) return Single.<MonsterInfo>create(sub -> {
                enqueue("select", () -> { assertFalse("Encounter paper covers chooser", visible); sub.onSuccess(cancelled ? null : monsters.get(0)); });
            });
            if (n.equals("moveMonster")) { enqueue("move", () -> assertFalse(paperExists)); return null; }
            throw new AssertionError(n);
        }));
        ServicePlatform.get().setInvestigators(mock(InvestigatorsWrite.class, (n,a) ->
                mock(InvestigatorWrite.class, (m,b) -> LocationId.TOKYO)));
        ServicePlatform.get().setTestService(mock(TestService.class, (n,a) -> {
            assertEquals("combat", n);
            enqueue("combat", () -> assertFalse("Combat began before paper finished", paperExists));
            return null;
        }));
        enqueue("encounter", () -> new Tokyo1Encounter().execute());
        for (int i = 0; i < 50; i++) queue.tick();
        assertTrue("Queue errors: " + errors, errors.isEmpty());
        List<String> expected = new ArrayList<>(Arrays.asList("encounter", "typeInfo", "OK", "hide", "select", "show", "typeFlavor", "OK", "finish"));
        if (!cancelled) expected.addAll(Arrays.asList("move", "combat"));
        assertEquals(expected, events);
        assertFalse(paperExists);
    }

    private Object common(String name) {
        if (name.equals("hold")) facade.hold();
        else if (name.equals("release")) facade.release();
        else throw new AssertionError(name);
        return null;
    }

    private void enqueue(String name, Runnable action) { facade.execute(command(name, action)); }
    private AbstractCommand<Object,Integer> command(String name, Runnable action) {
        return new AbstractCommand<Object,Integer>() {
            @Override public String getName() { return name; }
            @Override public Single<Integer> execute() {
                return Single.fromCallable(() -> { events.add(name); action.run(); return 0; });
            }
        };
    }
    @SuppressWarnings("unchecked") private static <T> T mock(Class<T> type, BiFunction<String,Object[],Object> fn) {
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class[]{type}, (p,m,a) -> fn.apply(m.getName(),a));
    }
}
