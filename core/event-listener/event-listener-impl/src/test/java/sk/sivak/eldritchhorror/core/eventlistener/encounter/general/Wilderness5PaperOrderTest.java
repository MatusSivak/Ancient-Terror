package sk.sivak.eldritchhorror.core.eventlistener.encounter.general;

import org.junit.After;
import org.junit.Test;
import rx.Single;
import sk.sivak.eldritchhorror.core.commandqueue.AbstractCommand;
import sk.sivak.eldritchhorror.core.commandqueue.CommandQueueFacadeImpl;
import sk.sivak.eldritchhorror.core.commandqueue.CommandQueueImpl;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventtype.data.token.SpendData;
import sk.sivak.eldritchhorror.core.service.*;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

/** Regression test for EmptyStackException when Wilderness5 types flavor after closing the paper. */
public class Wilderness5PaperOrderTest {
    private final CommandQueueFacadeImpl facade = new CommandQueueFacadeImpl();
    private final List<String> events = new ArrayList<>();
    private boolean paperOpen;

    @After public void cleanup() {
        CommandQueueImpl.nullifyInstance();
        ServicePlatform.nullifyInstance();
    }

    @Test public void spendingClueTypesFlavorBeforeConfirmationAndClosesBeforeGainingArtifact() {
        runScenario(true);
        assertEquals(Arrays.asList(
                "showPaper", "header", "flavor", "info", "buttons:2",
                "spend", "flavor", "info", "buttons:1", "finish", "pay", "gainArtifact"), events);
        assertFalse(paperOpen);
    }

    @Test public void missingClueTypesFlavorBeforeConfirmationAndClosing() {
        runScenario(false);
        assertEquals(Arrays.asList(
                "showPaper", "header", "flavor", "info", "buttons:2",
                "spend", "flavor", "info", "buttons:1", "finish"), events);
        assertFalse(paperOpen);
    }

    private void runScenario(boolean hasClue) {
        events.clear();
        paperOpen = false;
        CommandQueueImpl.nullifyInstance();
        CommandQueueImpl queue = CommandQueueImpl.get();
        List<Throwable> errors = new ArrayList<>();
        queue.setThrowableConsumer(errors::add);

        ServicePlatform p = ServicePlatform.get();
        p.setService((Service) Proxy.newProxyInstance(Service.class.getClassLoader(),
                new Class<?>[]{Service.class}, (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "hold": facade.hold(); return null;
                        case "release": facade.release(); return null;
                        case "convertToNull": return null;
                        default: throw new AssertionError(method.getName());
                    }
                }));
        p.setEncounterService((EncounterService) Proxy.newProxyInstance(EncounterService.class.getClassLoader(),
                new Class<?>[]{EncounterService.class}, (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "showTypewriterPaper":
                            enqueue("showPaper", () -> paperOpen = true);
                            return null;
                        case "typeHeader":
                            enqueue("header", () -> assertTrue("Header typed while paper closed", paperOpen));
                            return null;
                        case "typeFlavor":
                            enqueue("flavor", () -> assertTrue("Flavor typed while paper closed", paperOpen));
                            return null;
                        case "typeInfo":
                            enqueue("info", () -> assertTrue("Info typed while paper closed", paperOpen));
                            return null;
                        case "displayButtons":
                            String[] buttons = (String[]) args[0];
                            int result = buttons.length == 2 ? 1 : 0; // Yes, then OK
                            return Single.<Integer>create(sub -> {
                                AbstractCommand<Object, Integer> cmd = command("buttons:" + buttons.length, () ->
                                        assertTrue("Buttons displayed while paper closed", paperOpen), result);
                                cmd.addOnCompletedListener(sub);
                                facade.execute(cmd);
                            });
                        case "finishTypewriterPaper":
                            enqueue("finish", () -> {
                                assertTrue("Paper finished twice", paperOpen);
                                paperOpen = false;
                            });
                            return null;
                        default: throw new AssertionError(method.getName());
                    }
                }));
        p.setTokenService((TokenService) Proxy.newProxyInstance(TokenService.class.getClassLoader(),
                new Class<?>[]{TokenService.class}, (proxy, method, args) -> {
                    if (method.getName().equals("spend")) {
                        SpendData spend = new SpendData();
                        spend.setHasEnough(hasClue);
                        spend.setPayAction(() -> enqueue("pay", () -> assertFalse("Paid before paper closed", paperOpen)));
                        return Single.<SpendData>create(sub -> {
                            AbstractCommand<Object, SpendData> cmd = command("spend", () -> {}, spend);
                            cmd.addOnCompletedListener(sub);
                            facade.execute(cmd);
                        });
                    }
                    throw new AssertionError(method.getName());
                }));
        p.setGameService((GameService) Proxy.newProxyInstance(GameService.class.getClassLoader(),
                new Class<?>[]{GameService.class}, (proxy, method, args) -> {
                    if (method.getName().equals("gainArtifact")) {
                        enqueue("gainArtifact", () -> assertFalse("Artifact gained before paper closed", paperOpen));
                        return null;
                    }
                    throw new AssertionError(method.getName());
                }));

        new Wilderness5Encounter().executeWhole();
        for (int frame = 0; frame < 40; frame++) queue.tick();
        assertEquals("Queue errors: " + errors, 0, errors.size());
    }

    private void enqueue(String name, Runnable action) {
        facade.execute(command(name, action, 0));
    }

    private <T> AbstractCommand<Object, T> command(String name, Runnable action, T result) {
        return new AbstractCommand<Object, T>() {
            @Override public String getName() { return name; }
            @Override public Single<T> execute() {
                return Single.fromCallable(() -> {
                    events.add(name);
                    action.run();
                    return result;
                });
            }
        };
    }
}
