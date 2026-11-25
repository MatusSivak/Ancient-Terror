package sk.sivak.eldritchhorror.core.eventlistener.encounter.location;

import org.junit.After;
import org.junit.Test;
import rx.Single;
import sk.sivak.eldritchhorror.core.commandqueue.AbstractCommand;
import sk.sivak.eldritchhorror.core.commandqueue.CommandQueueFacadeImpl;
import sk.sivak.eldritchhorror.core.commandqueue.CommandQueueImpl;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.service.EncounterService;
import sk.sivak.eldritchhorror.core.service.Service;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class LocationPaperOrderTest {
    private final CommandQueueFacadeImpl facade = new CommandQueueFacadeImpl();
    private final List<String> events = new ArrayList<>();
    private boolean paperOpen = true;

    @After public void cleanup() {
        CommandQueueImpl.nullifyInstance();
        ServicePlatform.nullifyInstance();
    }

    @Test public void locationSelectionNarratesBeforeClosingAndTravelling() {
        runScenario(false);
    }

    @Test public void nestedHoldPreservesTheSamePaperOrder() {
        runScenario(true);
    }

    private void runScenario(boolean nested) {
        CommandQueueImpl.nullifyInstance();
        CommandQueueImpl queue = CommandQueueImpl.get();
        List<Throwable> errors = new ArrayList<>();
        queue.setThrowableConsumer(errors::add);
        ServicePlatform.get().setService((Service) Proxy.newProxyInstance(Service.class.getClassLoader(),
                new Class<?>[]{Service.class}, (proxy, method, args) -> {
                    if (method.getName().equals("hold")) facade.hold();
                    else if (method.getName().equals("release")) facade.release();
                    else throw new AssertionError(method.getName());
                    return null;
                }));
        ServicePlatform.get().setEncounterService((EncounterService) Proxy.newProxyInstance(
                EncounterService.class.getClassLoader(), new Class<?>[]{EncounterService.class}, (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "typeFlavor":
                            enqueue("flavor", () -> assertTrue("Narration after paper closed", paperOpen));
                            return null;
                        case "displayButtons":
                            return Single.<Integer>create(subscriber -> {
                                AbstractCommand<Object, Integer> button = command("OK", () ->
                                        assertTrue("Acknowledgement after paper closed", paperOpen));
                                button.addOnCompletedListener(subscriber);
                                facade.execute(button);
                            });
                        case "finishTypewriterPaper":
                            enqueue("finish", () -> paperOpen = false);
                            return null;
                        default: throw new AssertionError(method.getName());
                    }
                }));
        // San Francisco 10 calls this inherited helper from the location-selection
        // subscriber. Use the real insertion queue rather than immediate UI stubs.
        SanFrancisco10Encounter encounter = new SanFrancisco10Encounter();
        enqueue("selected destination", () -> {
            if (nested) facade.hold();
            encounter.finishAfterFlavor("The journey is ready.", () -> enqueue("travel", () ->
                    assertFalse("Travel began before paper closed", paperOpen)));
            if (nested) facade.release();
        });
        for (int frame = 0; frame < 20; frame++) queue.tick();
        assertEquals("Queue errors: " + errors, 0, errors.size());
        assertEquals(Arrays.asList("selected destination", "flavor", "OK", "finish", "travel"), events);
        assertFalse(paperOpen);
    }

    private void enqueue(String name, Runnable action) { facade.execute(command(name, action)); }

    private AbstractCommand<Object, Integer> command(String name, Runnable action) {
        return new AbstractCommand<Object, Integer>() {
            @Override public String getName() { return name; }
            @Override public Single<Integer> execute() {
                return Single.fromCallable(() -> {
                    events.add(name);
                    action.run();
                    return 0;
                });
            }
        };
    }
}
