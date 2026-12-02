package sk.sivak.eldritchhorror.core.eventlistener.back.condition.debt;

import org.junit.After;
import org.junit.Test;
import rx.Single;
import sk.sivak.eldritchhorror.core.commandqueue.AbstractCommand;
import sk.sivak.eldritchhorror.core.commandqueue.CommandQueueFacadeImpl;
import sk.sivak.eldritchhorror.core.commandqueue.CommandQueueImpl;
import sk.sivak.eldritchhorror.core.constants.asset.AssetInfo;
import sk.sivak.eldritchhorror.core.constants.asset.AxeAsset;
import sk.sivak.eldritchhorror.core.constants.asset.HiredMuscleAsset;
import sk.sivak.eldritchhorror.core.constants.condition.ConditionInfo;
import sk.sivak.eldritchhorror.core.constants.condition.debt.DebtCondition;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.constants.location.LocationInfo;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.back.condition.AbstractConditionBackListener;
import sk.sivak.eldritchhorror.core.eventtype.SelectCardData;
import sk.sivak.eldritchhorror.core.eventtype.data.test.TestData;
import sk.sivak.eldritchhorror.core.eventtype.data.token.SpendData;
import sk.sivak.eldritchhorror.core.model.*;
import sk.sivak.eldritchhorror.core.service.*;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class DebtConditionBackFlavorTest {
    private final CommandQueueFacadeImpl facade = new CommandQueueFacadeImpl();
    private final List<String> flavors = new ArrayList<>();
    private final List<Throwable> errors = new ArrayList<>();
    private boolean paperOpen;
    private boolean testPassed;
    private boolean hasEnough;
    private int choice;
    private boolean hasAlly;
    private boolean hasDarkPact;

    @After public void cleanup() {
        CommandQueueImpl.nullifyInstance();
        ServicePlatform.nullifyInstance();
    }

    @Test public void debt1BothOutcomesHaveFlavorText() {
        hasEnough = true; choice = 1;
        run(new DebtConditionBackListener1(new DebtCondition()));
        assertEquals("Spend Clue flavor missing", 1, flavors.size());

        hasEnough = true; choice = 0;
        run(new DebtConditionBackListener1(new DebtCondition()));
        assertEquals("Refuse Clue flavor missing", 1, flavors.size());

        hasEnough = false;
        run(new DebtConditionBackListener1(new DebtCondition()));
        assertEquals("No Clue flavor missing", 1, flavors.size());
    }

    @Test public void debt3BothOutcomesHaveFlavorText() {
        testPassed = true;
        run(new DebtConditionBackListener3(new DebtCondition()));
        assertEquals(1, flavors.size());

        testPassed = false;
        run(new DebtConditionBackListener3(new DebtCondition()));
        assertEquals(1, flavors.size());
    }

    @Test public void debt4BothOutcomesHaveFlavorText() {
        testPassed = true;
        run(new DebtConditionBackListener4(new DebtCondition()));
        assertEquals(1, flavors.size());

        testPassed = false;
        run(new DebtConditionBackListener4(new DebtCondition()));
        assertEquals(1, flavors.size());
    }

    @Test public void debt5AllThreeOutcomesHaveFlavorText() {
        testPassed = true;
        run(new DebtConditionBackListener5(new DebtCondition()));
        assertEquals(1, flavors.size());

        testPassed = false; hasAlly = true; choice = 1;
        run(new DebtConditionBackListener5(new DebtCondition()));
        assertEquals(1, flavors.size());

        testPassed = false; hasAlly = false;
        run(new DebtConditionBackListener5(new DebtCondition()));
        assertEquals(1, flavors.size());
    }

    @Test public void debt6BothOutcomesHaveFlavorText() {
        testPassed = true;
        run(new DebtConditionBackListener6(new DebtCondition()));
        assertEquals(1, flavors.size());

        testPassed = false;
        run(new DebtConditionBackListener6(new DebtCondition()));
        assertEquals(1, flavors.size());
    }

    @Test public void debt7BothOutcomesHaveFlavorText() {
        testPassed = true;
        run(new DebtConditionBackListener7(new DebtCondition()));
        assertEquals(1, flavors.size());

        testPassed = false;
        run(new DebtConditionBackListener7(new DebtCondition()));
        assertEquals(1, flavors.size());
    }

    @Test public void debt8BothOutcomesHaveFlavorText() {
        hasDarkPact = false; choice = 1;
        run(new DebtConditionBackListener8(new DebtCondition()));
        assertEquals("Accept Dark Pact flavor missing", 1, flavors.size());

        hasDarkPact = false; choice = 0;
        run(new DebtConditionBackListener8(new DebtCondition()));
        assertEquals("Refuse Dark Pact flavor missing", 1, flavors.size());

        hasDarkPact = true;
        run(new DebtConditionBackListener8(new DebtCondition()));
        assertEquals("Already has Dark Pact flavor missing", 1, flavors.size());
    }

    private void run(AbstractConditionBackListener listener) {
        flavors.clear();
        errors.clear();
        paperOpen = true;
        CommandQueueImpl.nullifyInstance();
        CommandQueueImpl queue = CommandQueueImpl.get();
        queue.setThrowableConsumer(errors::add);

        ServicePlatform p = ServicePlatform.get();
        p.setService(stub(Service.class));
        p.setEncounterService(stub(EncounterService.class));
        p.setGameService(stub(GameService.class));
        p.setTokenService(stub(TokenService.class));
        p.setTestService(stub(TestService.class));
        p.setBasicActionService(stub(BasicActionService.class));
        p.setInvestigatorService(stub(InvestigatorService.class));
        p.setCardService(stub(CardService.class));
        p.setDoomOmenService(stub(DoomOmenService.class));
        p.setInvestigators(stub(InvestigatorsRead.class));
        p.setAssetDeck(stub(AssetDeckRead.class));
        p.setArtifactsDeck(stub(ArtifactsDeckRead.class));
        p.setConditionsDeck(stub(ConditionsDeckRead.class));
        p.setLocationMap(stub(LocationMapRead.class));

        facade.hold();
        try {
            java.lang.reflect.Method execute = AbstractConditionBackListener.class.getDeclaredMethod("execute");
            execute.setAccessible(true);
            execute.invoke(listener);
        } catch (Exception e) {
            throw new AssertionError(e);
        } finally {
            facade.release();
        }
        for (int frame = 0; frame < 60; frame++) queue.tick();
        assertEquals("Queue errors: " + errors, 0, errors.size());
        assertFalse("Paper was left open", paperOpen);
        for (String f : flavors) {
            assertNotNull(f);
            assertFalse("Flavor was blank", f.trim().isEmpty());
        }
    }

    private <T> T stub(Class<T> type) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, (proxy, method, args) -> {
            switch (method.getName()) {
                case "hold": facade.hold(); return null;
                case "release": facade.release(); return null;
                case "typeFlavor":
                    String text = (String) args[0];
                    enqueue("flavor", () -> {
                        assertTrue("Flavor typed after paper closed: " + text, paperOpen);
                        flavors.add(text);
                    });
                    return null;
                case "typeInfo":
                    enqueue("info", () -> assertTrue("Info typed after paper closed", paperOpen));
                    return null;
                case "hideTypewriterPaper":
                    enqueue("hide", () -> paperOpen = false);
                    return null;
                case "showTypewriterPaper":
                    enqueue("show", () -> paperOpen = true);
                    return null;
                case "finishTypewriterPaper":
                    enqueue("finish", () -> paperOpen = false);
                    return null;
                case "displayButtons": {
                    String[] btns = (String[]) args[0];
                    int out = btns.length == 2 ? choice : 0;
                    return Single.<Integer>create(sub -> {
                        AbstractCommand<Object, Integer> cmd = command("buttons", () -> assertTrue(paperOpen), out);
                        cmd.addOnCompletedListener(sub);
                        facade.execute(cmd);
                    });
                }
                case "canSpend":
                case "spend": {
                    SpendData sd = new SpendData();
                    sd.setHasEnough(hasEnough);
                    sd.setPayAction(() -> enqueue("pay", () -> {}));
                    return Single.<SpendData>create(sub -> {
                        AbstractCommand<Object, SpendData> cmd = command(method.getName(), () -> {}, sd);
                        cmd.addOnCompletedListener(sub);
                        facade.execute(cmd);
                    });
                }
                case "test": {
                    TestData td = new TestData();
                    td.setDiceRolls(Collections.emptyList());
                    td.setMinScoreToBeSuccessful(1);
                    td.setScoreBonus(testPassed ? 1 : 0);
                    return Single.<TestData>create(sub -> {
                        AbstractCommand<Object, TestData> cmd = command("test", () -> {}, td);
                        cmd.addOnCompletedListener(sub);
                        facade.execute(cmd);
                    });
                }
                case "showCard":
                    return Single.create(sub -> {
                        AbstractCommand<Object, Object> cmd = command("showCard", () -> {}, null);
                        cmd.addOnCompletedListener(sub);
                        facade.execute(cmd);
                    });
                case "selectSingleCard": {
                    SelectCardData scd = (SelectCardData) args[0];
                    return Single.create(sub -> {
                        AbstractCommand<Object, Object> cmd = command("selectCard", () -> {}, scd.getAvailableCards().get(0));
                        cmd.addOnCompletedListener(sub);
                        facade.execute(cmd);
                    });
                }
                case "addEventCommand": {
                    java8.features.function.Consumer<Object> c = (java8.features.function.Consumer<Object>) args[0];
                    enqueue("event", () -> c.accept(null));
                    return null;
                }
                case "getActiveInvestigatorId": return InvestigatorId.THE_SPY;
                case "getActiveInvestigator": return stub(InvestigatorRead.class);
                case "getCurrentLocationId": return LocationId.NEW_YORK;
                case "findNearest": return new sk.sivak.eldritchhorror.core.constants.location.FindNearestData(
                        LocationId.NEW_YORK, 1, Collections.emptyList());
                case "getLocationId": return LocationId.NEW_YORK;
                case "getAssets": {
                    List<AssetInfo> assets = new ArrayList<>();
                    assets.add(new AxeAsset());
                    if (hasAlly) assets.add(new HiredMuscleAsset());
                    return assets;
                }
                case "getArtifacts": return Collections.emptyList();
                case "hasCondition": return hasDarkPact;
                default:
                    if (method.getReturnType() == void.class) return null;
                    throw new AssertionError(type.getSimpleName() + "." + method.getName());
            }
        }));
    }

    private void enqueue(String name, Runnable action) {
        facade.execute(command(name, action, 0));
    }

    private <T> AbstractCommand<Object, T> command(String name, Runnable action, T result) {
        return new AbstractCommand<Object, T>() {
            @Override public String getName() { return name; }
            @Override public Single<T> execute() {
                return Single.fromCallable(() -> {
                    action.run();
                    return result;
                });
            }
        };
    }
}
