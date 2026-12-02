package sk.sivak.eldritchhorror.core.eventlistener.encounter.location;

import org.junit.After;
import org.junit.Test;
import rx.Single;
import sk.sivak.eldritchhorror.core.commandqueue.AbstractCommand;
import sk.sivak.eldritchhorror.core.commandqueue.CommandQueueFacadeImpl;
import sk.sivak.eldritchhorror.core.commandqueue.CommandQueueImpl;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventtype.data.token.SpendData;
import sk.sivak.eldritchhorror.core.service.BasicActionService;
import sk.sivak.eldritchhorror.core.service.EncounterService;
import sk.sivak.eldritchhorror.core.service.GameService;
import sk.sivak.eldritchhorror.core.service.Service;
import sk.sivak.eldritchhorror.core.service.TokenService;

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

    @Test public void sanFrancisco10HidesPaperWhileSelectingDestination() {
        CommandQueueImpl.nullifyInstance();
        CommandQueueImpl queue = CommandQueueImpl.get();
        List<Throwable> errors = new ArrayList<>();
        queue.setThrowableConsumer(errors::add);
        events.clear();
        paperOpen = false;
        final boolean[] paperVisible = {false};

        ServicePlatform p = ServicePlatform.get();
        p.setService((Service) Proxy.newProxyInstance(Service.class.getClassLoader(),
                new Class<?>[]{Service.class}, (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "hold": facade.hold(); return null;
                        case "release": facade.release(); return null;
                        case "hideBackground": enqueue("hideBg", () -> {}); return null;
                        case "showLocationBackground": enqueue("showBg", () -> {}); return null;
                        case "convertToNull": return null;
                        default: throw new AssertionError(method.getName());
                    }
                }));
        p.setEncounterService((EncounterService) Proxy.newProxyInstance(EncounterService.class.getClassLoader(),
                new Class<?>[]{EncounterService.class}, (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "showTypewriterPaper":
                            boolean isNew = (Boolean) args[0];
                            enqueue(isNew ? "open" : "show", () -> { paperOpen = true; paperVisible[0] = true; });
                            return null;
                        case "hideTypewriterPaper":
                            enqueue("hide", () -> { assertTrue(paperOpen); paperVisible[0] = false; });
                            return null;
                        case "typeHeader":
                            enqueue("header", () -> assertTrue(paperVisible[0]));
                            return null;
                        case "typeFlavor":
                            enqueue("flavor", () -> assertTrue("Flavor while paper hidden", paperVisible[0]));
                            return null;
                        case "typeInfo":
                            enqueue("info", () -> assertTrue("Info while paper hidden", paperVisible[0]));
                            return null;
                        case "displayButtons": {
                            String[] buttons = (String[]) args[0];
                            int result = buttons.length == 2 ? 1 : 0; // Yes, then OK
                            return Single.<Integer>create(sub -> {
                                AbstractCommand<Object, Integer> cmd = new AbstractCommand<Object, Integer>() {
                                    @Override public String getName() { return "buttons:" + buttons.length; }
                                    @Override public Single<Integer> execute() {
                                        return Single.fromCallable(() -> {
                                            events.add("buttons:" + buttons.length);
                                            assertTrue("Buttons while paper hidden", paperVisible[0]);
                                            return result;
                                        });
                                    }
                                };
                                cmd.addOnCompletedListener(sub);
                                facade.execute(cmd);
                            });
                        }
                        case "finishTypewriterPaper":
                            enqueue("finish", () -> { paperOpen = false; paperVisible[0] = false; });
                            return null;
                        default: throw new AssertionError(method.getName());
                    }
                }));
        p.setTokenService((TokenService) Proxy.newProxyInstance(TokenService.class.getClassLoader(),
                new Class<?>[]{TokenService.class}, (proxy, method, args) -> {
                    if (method.getName().equals("spend")) {
                        SpendData sd = new SpendData();
                        sd.setHasEnough(true);
                        sd.setPayAction(() -> enqueue("pay", () -> assertFalse("Paid while paper visible", paperVisible[0])));
                        return Single.<SpendData>create(sub -> {
                            AbstractCommand<Object, SpendData> cmd = new AbstractCommand<Object, SpendData>() {
                                @Override public String getName() { return "spend"; }
                                @Override public Single<SpendData> execute() {
                                    return Single.fromCallable(() -> { events.add("spend"); return sd; });
                                }
                            };
                            cmd.addOnCompletedListener(sub);
                            facade.execute(cmd);
                        });
                    }
                    throw new AssertionError(method.getName());
                }));
        p.setGameService((GameService) Proxy.newProxyInstance(GameService.class.getClassLoader(),
                new Class<?>[]{GameService.class}, (proxy, method, args) -> {
                    if (method.getName().equals("selectLocation")) {
                        return Single.<LocationId>create(sub -> {
                            AbstractCommand<Object, LocationId> cmd = new AbstractCommand<Object, LocationId>() {
                                @Override public String getName() { return "selectLocation"; }
                                @Override public Single<LocationId> execute() {
                                    return Single.fromCallable(() -> {
                                        events.add("selectLocation");
                                        assertFalse("Typewriter paper must be hidden during selectLocation", paperVisible[0]);
                                        return LocationId.PARIS;
                                    });
                                }
                            };
                            cmd.addOnCompletedListener(sub);
                            facade.execute(cmd);
                        });
                    }
                    throw new AssertionError(method.getName());
                }));
        sk.sivak.eldritchhorror.core.model.InvestigatorRead inv = (sk.sivak.eldritchhorror.core.model.InvestigatorRead) Proxy.newProxyInstance(
                sk.sivak.eldritchhorror.core.model.InvestigatorRead.class.getClassLoader(),
                new Class<?>[]{sk.sivak.eldritchhorror.core.model.InvestigatorRead.class},
                (proxy, method, args) -> LocationId.SAN_FRANCISCO);
        p.setInvestigators((sk.sivak.eldritchhorror.core.model.InvestigatorsRead) Proxy.newProxyInstance(
                sk.sivak.eldritchhorror.core.model.InvestigatorsRead.class.getClassLoader(),
                new Class<?>[]{sk.sivak.eldritchhorror.core.model.InvestigatorsRead.class},
                (proxy, method, args) -> inv));
        p.setBasicActionService((BasicActionService) Proxy.newProxyInstance(BasicActionService.class.getClassLoader(),
                new Class<?>[]{BasicActionService.class}, (proxy, method, args) -> {
                    if (method.getName().equals("travelToLocation")) {
                        enqueue("travel", () -> assertFalse("Travel before paper closed", paperOpen));
                        return null;
                    }
                    throw new AssertionError(method.getName());
                }));

        new SanFrancisco10Encounter().executeWhole();
        for (int frame = 0; frame < 50; frame++) queue.tick();
        assertEquals("Queue errors: " + errors, 0, errors.size());
        assertEquals(Arrays.asList(
                "open", "header", "flavor", "info", "buttons:2",
                "spend", "hide", "pay", "hideBg", "selectLocation",
                "showBg", "show", "flavor", "buttons:1", "finish", "travel"), events);
        assertFalse(paperOpen);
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
