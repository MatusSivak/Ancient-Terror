package sk.sivak.eldritchhorror.core.eventlistener.monster;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import rx.Single;
import sk.sivak.eldritchhorror.core.constants.clue.ClueInfo;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorInfo;
import sk.sivak.eldritchhorror.core.constants.location.FindNearestData;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.constants.monster.AbstractMonsterInfo;
import sk.sivak.eldritchhorror.core.constants.monster.HoundOfTindalosMonster;
import sk.sivak.eldritchhorror.core.constants.monster.MiGoMonster;
import sk.sivak.eldritchhorror.core.constants.monster.NightGauntMonster;
import sk.sivak.eldritchhorror.core.constants.monster.WarlockMonster;
import sk.sivak.eldritchhorror.core.constants.monster.WerewolfMonster;
import sk.sivak.eldritchhorror.core.constants.monster.ColourOutOfSpaceMonster;
import sk.sivak.eldritchhorror.core.constants.monster.CthonianMonster;
import sk.sivak.eldritchhorror.core.constants.monster.DimensionalShamblerMonster;
import sk.sivak.eldritchhorror.core.constants.test.DiceRoll;
import sk.sivak.eldritchhorror.core.constants.monster.ElderThingMonster;
import sk.sivak.eldritchhorror.core.constants.monster.GiantPenguinMonster;
import sk.sivak.eldritchhorror.core.constants.monster.GnophKehMonster;
import sk.sivak.eldritchhorror.core.constants.monster.HonoredDeadMonster;
import sk.sivak.eldritchhorror.core.constants.monster.HuntingByakheeMonster;
import sk.sivak.eldritchhorror.core.constants.monster.MummyMonster;
import sk.sivak.eldritchhorror.core.constants.monster.SerpentPeopleMonster;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventqueue.EventQueueImpl;
import sk.sivak.eldritchhorror.core.eventtype.DirectEvent;
import sk.sivak.eldritchhorror.core.eventtype.BeforeAfterEvent;
import sk.sivak.eldritchhorror.core.eventtype.data.combat.CombatData;
import sk.sivak.eldritchhorror.core.eventtype.data.test.TestData;
import sk.sivak.eldritchhorror.core.eventtype.data.ReckoningFireType;
import sk.sivak.eldritchhorror.core.model.CluePoolRead;
import sk.sivak.eldritchhorror.core.model.InvestigatorRead;
import sk.sivak.eldritchhorror.core.model.InvestigatorsRead;
import sk.sivak.eldritchhorror.core.model.LocationMapRead;
import sk.sivak.eldritchhorror.core.service.DoomOmenService;
import sk.sivak.eldritchhorror.core.service.GameService;
import sk.sivak.eldritchhorror.core.service.InvestigatorService;
import sk.sivak.eldritchhorror.core.service.MonsterService;
import sk.sivak.eldritchhorror.core.service.Service;
import sk.sivak.eldritchhorror.core.service.TestService;
import sk.sivak.eldritchhorror.core.service.TokenService;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.BiFunction;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static sk.sivak.eldritchhorror.core.constants.location.LocationId.NORTH_PACIFIC;
import static sk.sivak.eldritchhorror.core.constants.location.LocationId.YUKON;
import static sk.sivak.eldritchhorror.core.constants.location.LocationId.SAN_FRANCISCO;
import static sk.sivak.eldritchhorror.core.constants.location.LocationId.NEW_YORK;
import static sk.sivak.eldritchhorror.core.constants.location.LocationId.MEXICO_CITY;

/** Monster reckonings dispatched through the real event queue; service calls are recorded. */
public class MonsterListenersTest {
    private EventQueueImpl events;
    private List<String> effects;
    private List<Runnable> pending;
    private List<InvestigatorRead> onBoard;
    private List<ClueInfo> clues;
    private FindNearestData nearest;
    private int dieRoll;

    @Before
    @SuppressWarnings("unchecked")
    public void setup() {
        ServicePlatform.nullifyInstance();
        ServicePlatform platform = ServicePlatform.get();
        events = new EventQueueImpl();
        platform.setEventQueue(events);
        effects = new ArrayList<>();
        pending = new ArrayList<>();
        onBoard = new ArrayList<>();
        clues = new ArrayList<>();
        dieRoll = 6;

        platform.setService(mock(Service.class, (name, a) -> {
            if (name.equals("addEventCommand")) {
                pending.add(() -> ((java8.features.function.Consumer<Object>) a[0]).accept(null));
            } else if (!name.equals("hold") && !name.equals("release") && !name.startsWith("convert")) {
                effects.add(name);
            }
            return null;
        }));
        platform.setGameService(mock(GameService.class, (name, a) -> {
            if (!name.equals("checkIfSomeoneIsDefeated")) effects.add(name + (a == null ? "" : ":" + a[0]));
            return null;
        }));
        platform.setDoomOmenService(mock(DoomOmenService.class, (name, a) -> {
            effects.add(name);
            return null;
        }));
        platform.setTokenService(mock(TokenService.class, (name, a) -> {
            effects.add(name + (a == null ? "" : ":" + a[0]));
            return null;
        }));
        platform.setMonsterService(mock(MonsterService.class, (name, a) -> {
            effects.add(name + (name.equals("moveMonster") ? ":" + a[1] : ""));
            if (name.equals("moveMonster")) ((AbstractMonsterInfo) a[0]).setCurrentLocation((LocationId) a[1]);
            return null;
        }));
        platform.setInvestigatorService(mock(InvestigatorService.class, (name, a) -> {
            effects.add(name + (name.equals("changeActiveInvestigator") ? ":" + a[0] : ""));
            return null;
        }));
        platform.setTestService(mock(TestService.class, (name, a) -> {
            effects.add(name);
            return name.equals("rollDie") ? Single.just(dieRoll) : null;
        }));
        platform.setInvestigators(mock(InvestigatorsRead.class, (name, a) -> {
            if (name.equals("getOnBoardInvestigators")) return onBoard;
            if (name.equals("getActiveInvestigatorId")) return null;
            throw new AssertionError(name);
        }));
        platform.setLocationMap(mock(LocationMapRead.class, (name, a) -> {
            if (name.equals("findNearest")) return nearest;
            throw new AssertionError(name);
        }));
        platform.setCluePoolRead(mock(CluePoolRead.class, (name, a) -> {
            if (name.equals("getSpawnedClues")) return clues;
            throw new AssertionError(name);
        }));
    }

    @After
    public void tearDown() {
        ServicePlatform.nullifyInstance();
    }

    @Test
    public void dimensionalShamblerOnlyChecksTheObservationRoll() {
        InvestigatorRead investigator = mock(InvestigatorRead.class, (name, args) -> 5);
        ServicePlatform.get().setInvestigators(mock(InvestigatorsRead.class, (name, args) -> investigator));
        DimensionalShamblerMonster monster = new DimensionalShamblerMonster();
        new DimensionalShamblerMonsterListener().justRegisterListeners(monster);
        CombatData combat = new CombatData();
        combat.setMonsterInfo(monster);
        TestData success = new TestData();
        success.setDiceRolls(Collections.singletonList(new DiceRoll(DiceRoll.Score.GOOD)));
        TestData failure = new TestData();
        failure.setDiceRolls(Collections.singletonList(new DiceRoll(DiceRoll.Score.BAD)));
        combat.setHorrorTestResult(failure);
        combat.setDamageTestResult(success);
        events.fireAfterEvent(BeforeAfterEvent.END_OF_COMBAT_EVENT, combat);
        assertTrue(effects.isEmpty());

        combat.setHorrorTestResult(success);
        combat.setDamageTestResult(failure);
        events.fireAfterEvent(BeforeAfterEvent.END_OF_COMBAT_EVENT, combat);
        assertTrue(effects.contains("gainCondition:LOST_IN_TIME_AND_SPACE"));
    }

    @Test
    public void fixedSpawnMonstersDeclareSpawnLocationAndDoNotMoveAfterSpawning() {
        AbstractMonsterListener[] listeners = {new CthonianMonsterListener(), new ElderThingMonsterListener(),
                new MummyMonsterListener(), new ColourOutOfSpaceMonsterListener(), new GnophKehMonsterListener(),
                new SerpentPeopleMonsterListener(), new GiantPenguinMonsterListener(), new HonoredDeadMonsterListener()};
        AbstractMonsterInfo[] monsters = {new CthonianMonster(), new ElderThingMonster(), new MummyMonster(),
                new ColourOutOfSpaceMonster(), new GnophKehMonster(), new SerpentPeopleMonster(),
                new GiantPenguinMonster(), new HonoredDeadMonster()};
        LocationId[] targets = {LocationId.THE_HEART_OF_AFRICA, LocationId.ANTARCTICA, LocationId.THE_PYRAMIDS,
                LocationId.TUNGUSKA, LocationId.THE_HIMALAYAS, LocationId.THE_AMAZON,
                LocationId.ANTARCTICA, LocationId.THE_PYRAMIDS};
        for (int i = 0; i < listeners.length; i++) {
            effects.clear();
            assertEquals(targets[i], monsters[i].getSpawnLocation());
            assertTrue(monsters[i].getSpawnText(), monsters[i].getSpawnText().startsWith("Spawns in "));
            listeners[i].register(monster(monsters[i], targets[i]));
            drain();
            assertEquals(targets[i], monsters[i].getCurrentLocation());
            assertTrue(effects.isEmpty());
        }
    }

    @Test
    public void ghastSkipsSpawnDisplayWhenNoInvestigatorIsOnItsSpace() {
        ghastFlavor(sk.sivak.eldritchhorror.core.constants.test.TestFlavorType.EMPTY);
        investigator(InvestigatorId.THE_SAILOR, YUKON);
        new GhastMonsterListener().register(monster(new sk.sivak.eldritchhorror.core.constants.monster.GhastMonster(), NORTH_PACIFIC));
        drain();
        assertTrue(effects.isEmpty());
    }

    @Test
    public void ghastChecksInvestigatorPresenceWhenSpawnResolves() {
        ghastFlavor(sk.sivak.eldritchhorror.core.constants.test.TestFlavorType.EMPTY);
        new GhastMonsterListener().register(monster(new sk.sivak.eldritchhorror.core.constants.monster.GhastMonster(), NORTH_PACIFIC));
        investigator(InvestigatorId.THE_SAILOR, NORTH_PACIFIC);
        drain();
        assertTrue(effects.contains("highlightSpawnText"));
        assertTrue(effects.contains("changeActiveInvestigator:" + InvestigatorId.THE_SAILOR));
        assertTrue(effects.indexOf("highlightSpawnText") < effects.indexOf("combat"));

        effects.clear();
        new GhastMonsterListener().register(monster(new sk.sivak.eldritchhorror.core.constants.monster.GhastMonster(), NORTH_PACIFIC));
        onBoard.clear();
        drain();
        assertTrue(effects.isEmpty());
    }

    @Test
    public void ghastStillAvoidsNestedCombat() {
        ghastFlavor(sk.sivak.eldritchhorror.core.constants.test.TestFlavorType.COMBAT);
        investigator(InvestigatorId.THE_SAILOR, NORTH_PACIFIC);
        new GhastMonsterListener().register(monster(new sk.sivak.eldritchhorror.core.constants.monster.GhastMonster(), NORTH_PACIFIC));
        drain();
        assertTrue(effects.isEmpty());
    }

    private void ghastFlavor(sk.sivak.eldritchhorror.core.constants.test.TestFlavorType flavor) {
        ServicePlatform.get().setTestFlavor(mock(sk.sivak.eldritchhorror.core.model.TestFlavorRead.class,
                (name, args) -> flavor));
    }

    @Test
    public void huntingByakheeExplainsSpawnBeforeMovingAndDelaying() {
        InvestigatorId target = InvestigatorId.values()[0];
        investigator(target, YUKON);
        nearest = new FindNearestData(YUKON, 1, Arrays.asList(NORTH_PACIFIC, YUKON));
        HuntingByakheeMonster monster = monster(new HuntingByakheeMonster(), NORTH_PACIFIC);
        new HuntingByakheeMonsterListener().register(monster);
        drain();
        assertEquals(YUKON, monster.getCurrentLocation());
        assertTrue(effects.contains("becomeDelayed"));
        assertTrue(effects.contains("highlightSpawnText"));
        assertTrue(effects.indexOf("highlightSpawnText") < effects.indexOf("moveMonster:" + YUKON));
        assertTrue(effects.indexOf("moveMonster:" + YUKON) < effects.indexOf("becomeDelayed"));
    }

    @Test
    public void werewolfStepsTowardDistantInvestigatorWithoutDamage() {
        new WerewolfMonsterListener().register(monster(new WerewolfMonster(), NORTH_PACIFIC));
        investigator(InvestigatorId.values()[0], SAN_FRANCISCO);
        nearest = new FindNearestData(SAN_FRANCISCO, 2, Arrays.asList(NORTH_PACIFIC, YUKON, SAN_FRANCISCO));

        fireReckoning();

        assertEquals(Arrays.asList("onTriggeredReckoning", "moveCameraToLocation", "highlightReckoningText",
                "moveMonster:" + YUKON), effects);
    }

    @Test
    public void werewolfDamagesEveryInvestigatorOnTheSpaceItEnters() {
        new WerewolfMonsterListener().register(monster(new WerewolfMonster(), NORTH_PACIFIC));
        InvestigatorId first = InvestigatorId.values()[0];
        InvestigatorId second = InvestigatorId.values()[1];
        investigator(first, YUKON);
        investigator(second, YUKON);
        nearest = new FindNearestData(YUKON, 1, Arrays.asList(NORTH_PACIFIC, YUKON));

        fireReckoning();

        assertTrue(effects.contains("moveMonster:" + YUKON));
        assertEquals(2, Collections.frequency(effects, "loseHealth:1"));
        assertTrue(effects.contains("changeActiveInvestigator:" + first));
        assertTrue(effects.contains("changeActiveInvestigator:" + second));
    }

    @Test
    public void werewolfReckoningNeedsChargeAndStopsAfterUnregister() {
        WerewolfMonsterListener listener = new WerewolfMonsterListener();
        listener.register(monster(new WerewolfMonster(), NORTH_PACIFIC));
        investigator(InvestigatorId.values()[0], YUKON);
        nearest = new FindNearestData(YUKON, 1, Arrays.asList(NORTH_PACIFIC, YUKON));

        events.fireDirectEvent(DirectEvent.RECKONING_MONSTER, ReckoningFireType.FIRE);
        drain();
        assertTrue(effects.isEmpty());

        listener.unregister();
        fireReckoning();
        assertTrue(effects.isEmpty());
    }

    @Test
    public void werewolfWithoutInvestigatorsDoesNothing() {
        new WerewolfMonsterListener().register(monster(new WerewolfMonster(), NORTH_PACIFIC));
        fireReckoning();
        assertTrue(effects.isEmpty());
    }

    @Test
    public void houndAttacksNearestInvestigator() {
        new HoundOfTindalosMonsterListener().register(monster(new HoundOfTindalosMonster(), NORTH_PACIFIC));
        InvestigatorId target = InvestigatorId.values()[0];
        investigator(target, SAN_FRANCISCO);
        nearest = new FindNearestData(SAN_FRANCISCO, 2, Arrays.asList(NORTH_PACIFIC, YUKON, SAN_FRANCISCO));

        fireReckoning();

        assertEquals(Arrays.asList("onTriggeredReckoning", "moveCameraToLocation", "highlightReckoningText",
                "moveMonster:" + SAN_FRANCISCO, "changeActiveInvestigator:" + target,
                "showActiveInvestigator", "combat"), effects);
    }

    @Test
    public void houndIgnoresUnreachableInvestigators() {
        new HoundOfTindalosMonsterListener().register(monster(new HoundOfTindalosMonster(), NORTH_PACIFIC));
        investigator(InvestigatorId.values()[0], SAN_FRANCISCO);
        nearest = null;
        fireReckoning();
        assertTrue(effects.isEmpty());
    }

    @Test
    public void nightGauntMovesTwoSpacesAndToleratesUnreachableInvestigators() {
        new NightGauntMonsterListener().register(monster(new NightGauntMonster(), NORTH_PACIFIC));
        investigator(InvestigatorId.values()[0], NEW_YORK);
        nearest = new FindNearestData(NEW_YORK, 3, Arrays.asList(NORTH_PACIFIC, YUKON, SAN_FRANCISCO, NEW_YORK));
        fireReckoning();
        assertTrue(effects.contains("moveMonster:" + SAN_FRANCISCO));

        effects.clear();
        nearest = null;
        fireReckoning();
        assertFalse(effects.stream().anyMatch(effect -> effect.startsWith("moveMonster")));
    }

    @Test
    public void miGoWithUnreachableClueDoesNothing() {
        new MiGoMonsterListener().register(monster(new MiGoMonster(), NORTH_PACIFIC));
        clues.add(mock(ClueInfo.class, (name, a) -> MEXICO_CITY));
        nearest = null;
        fireReckoning();
        assertTrue(effects.isEmpty());
    }

    @Test
    public void miGoMovesToNearestClueAndDiscardsIt() {
        new MiGoMonsterListener().register(monster(new MiGoMonster(), NORTH_PACIFIC));
        clues.add(mock(ClueInfo.class, (name, a) -> MEXICO_CITY));
        nearest = new FindNearestData(MEXICO_CITY, 1, Arrays.asList(NORTH_PACIFIC, MEXICO_CITY));
        fireReckoning();
        assertTrue(effects.contains("moveMonster:" + MEXICO_CITY));
        assertTrue(effects.contains("discardClue:" + MEXICO_CITY));
    }

    @Test
    public void warlockCursesNearestInvestigatorOnLowRollAndToleratesUnreachable() {
        new WarlockMonsterListener().register(monster(new WarlockMonster(), NORTH_PACIFIC));
        InvestigatorId target = InvestigatorId.values()[0];
        investigator(target, YUKON);
        dieRoll = 1;
        nearest = new FindNearestData(YUKON, 1, Arrays.asList(NORTH_PACIFIC, YUKON));
        fireReckoning();
        assertTrue(effects.contains("changeActiveInvestigator:" + target));
        assertTrue(effects.contains("gainCondition:CURSED"));

        effects.clear();
        nearest = null;
        fireReckoning();
        assertTrue(effects.contains("rollDie"));
        assertFalse(effects.contains("gainCondition:CURSED"));
    }

    private void fireReckoning() {
        events.fireDirectEvent(DirectEvent.RECKONING_MONSTER, ReckoningFireType.CHARGE);
        events.fireDirectEvent(DirectEvent.RECKONING_MONSTER, ReckoningFireType.FIRE);
        drain();
    }

    @Test public void youngCthonianSkipsEmptyAreaAndChecksTargetsAtResolution() {
        ServicePlatform.get().setLocationMap(mock(LocationMapRead.class, (name, a) ->
                new sk.sivak.eldritchhorror.core.constants.location.Location(NORTH_PACIFIC, null,
                        new sk.sivak.eldritchhorror.core.constants.location.LocationInfo.Connection() {
                            public LocationId getLocationId() { return YUKON; }
                            public sk.sivak.eldritchhorror.core.constants.location.PathType getPathType() {
                                return sk.sivak.eldritchhorror.core.constants.location.PathType.SHIP;
                            }
                        })));
        AbstractMonsterInfo monster = monster(new sk.sivak.eldritchhorror.core.constants.monster.YoungCthonianMonster(), NORTH_PACIFIC);
        investigator(InvestigatorId.THE_SAILOR, MEXICO_CITY);
        new YoungCthonianMonsterListener().register(monster);
        drain();
        assertTrue(effects.isEmpty());

        new YoungCthonianMonsterListener().register(monster);
        investigator(InvestigatorId.THE_MUSICIAN, YUKON);
        drain();
        assertEquals(1, Collections.frequency(effects, "highlightSpawnText"));
        assertEquals(1, Collections.frequency(effects, "loseHealth:1"));
        assertEquals(1, Collections.frequency(effects, "loseSanity:1"));
        assertTrue(effects.contains("changeActiveInvestigator:" + InvestigatorId.THE_MUSICIAN));
        assertFalse(effects.contains("changeActiveInvestigator:" + InvestigatorId.THE_SAILOR));

        effects.clear();
        new YoungCthonianMonsterListener().register(monster);
        onBoard.clear();
        drain();
        assertTrue(effects.isEmpty());
    }

    private void drain() {
        while (!pending.isEmpty()) {
            pending.remove(0).run();
        }
    }

    @Test public void zoogReadsTheTargetInventoryAfterTheQueuedInvestigatorSwitch() {
        for (boolean hasItem : new boolean[]{true, false}) {
            setup();
            InvestigatorId target = InvestigatorId.THE_SAILOR;
            InvestigatorId[] active = {InvestigatorId.THE_MUSICIAN};
            investigator(target, YUKON);
            nearest = new FindNearestData(YUKON, 1, Arrays.asList(NORTH_PACIFIC, YUKON));
            ServicePlatform platform = ServicePlatform.get();
            platform.setInvestigators(mock(InvestigatorsRead.class, (name, args) ->
                    name.equals("getOnBoardInvestigators") ? onBoard : active[0]));
            platform.setInvestigatorService(mock(InvestigatorService.class, (name, args) -> {
                if (name.equals("changeActiveInvestigator")) pending.add(() -> active[0] = (InvestigatorId) args[0]);
                return null;
            }));
            sk.sivak.eldritchhorror.core.constants.asset.AssetInfo item = new sk.sivak.eldritchhorror.core.constants.asset.AxeAsset();
            platform.setAssetDeck(mock(sk.sivak.eldritchhorror.core.model.AssetDeckRead.class, (name, args) -> {
                assertEquals("Inventory read before queued switch", target, args[0]);
                return hasItem ? Collections.singletonList(item) : Collections.emptyList();
            }));
            platform.setArtifactsDeck(mock(sk.sivak.eldritchhorror.core.model.ArtifactsDeckRead.class,
                    (name, args) -> Collections.emptyList()));
            platform.setCardService(mock(sk.sivak.eldritchhorror.core.service.CardService.class, (name, args) -> {
                sk.sivak.eldritchhorror.core.eventtype.SelectCardData selection =
                        (sk.sivak.eldritchhorror.core.eventtype.SelectCardData) args[0];
                assertEquals(Collections.singletonList(item), selection.getAvailableCards());
                effects.add("chooseItem");
                return Single.just(item);
            }));
            platform.setGameService(mock(GameService.class, (name, args) -> {
                if (name.equals("showCard")) return Single.just(sk.sivak.eldritchhorror.core.constants.displayasset.ShowCardResponse.OK);
                return null;
            }));
            new ZoogMonsterListener().register(monster(new sk.sivak.eldritchhorror.core.constants.monster.ZoogMonster(), NORTH_PACIFIC));
            events.fireDirectEvent(DirectEvent.RECKONING_MONSTER, ReckoningFireType.CHARGE);
            events.fireDirectEvent(DirectEvent.RECKONING_MONSTER, ReckoningFireType.FIRE);
            assertEquals(InvestigatorId.THE_MUSICIAN, active[0]);
            drain();
            assertEquals(target, active[0]);
            assertEquals(hasItem, effects.contains("chooseItem"));
            assertEquals(hasItem, effects.contains("discardAssetFromInvestigator"));
        }
    }

    private <M extends AbstractMonsterInfo> M monster(M monster, LocationId location) {
        monster.setCurrentLocation(location);
        return monster;
    }

    private void investigator(InvestigatorId id, LocationId location) {
        InvestigatorInfo info = mock(InvestigatorInfo.class, (name, a) -> {
            if (name.equals("getInvestigatorId")) return id;
            throw new AssertionError(name);
        });
        onBoard.add(mock(InvestigatorRead.class, (name, a) -> {
            if (name.equals("getCurrentLocationId")) return location;
            if (name.equals("getInfo")) return info;
            throw new AssertionError(name);
        }));
    }

    private static <T> T mock(Class<T> type, BiFunction<String, Object[], Object> handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class[]{type},
                (proxy, method, args) -> {
                    if (method.getDeclaringClass() == Object.class) {
                        if (method.getName().equals("equals")) return proxy == args[0];
                        if (method.getName().equals("hashCode")) return System.identityHashCode(proxy);
                        return type.getSimpleName();
                    }
                    return handler.apply(method.getName(), args);
                }));
    }
}
