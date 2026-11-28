package sk.sivak.eldritchhorror.core.eventlistener;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import rx.Single;
import sk.sivak.eldritchhorror.core.constants.asset.*;
import sk.sivak.eldritchhorror.core.constants.displayasset.ShowCardRequest;
import sk.sivak.eldritchhorror.core.constants.displayasset.ShowCardResponse;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.investigator.Stat;
import sk.sivak.eldritchhorror.core.constants.spell.*;
import sk.sivak.eldritchhorror.core.constants.spell.astraltravel.AstralTravelSpell;
import sk.sivak.eldritchhorror.core.constants.spell.azureflame.AzureFlameSpell;
import sk.sivak.eldritchhorror.core.constants.spell.markingsofisis.MarkingsOfIsisSpell;
import sk.sivak.eldritchhorror.core.constants.test.DiceRoll;
import sk.sivak.eldritchhorror.core.constants.test.TestFlavorType;
import sk.sivak.eldritchhorror.core.constants.test.UsableAsset;
import sk.sivak.eldritchhorror.core.eventlistener.asset.*;
import sk.sivak.eldritchhorror.core.eventlistener.back.spell.AbstractSpellBackListener;
import sk.sivak.eldritchhorror.core.eventlistener.spell.*;
import sk.sivak.eldritchhorror.core.eventqueue.EventQueueImpl;
import sk.sivak.eldritchhorror.core.eventtype.BeforeAfterEvent;
import sk.sivak.eldritchhorror.core.eventtype.DirectEvent;
import sk.sivak.eldritchhorror.core.eventtype.data.combat.CombatData;
import sk.sivak.eldritchhorror.core.eventtype.data.test.TestData;
import sk.sivak.eldritchhorror.core.eventtype.data.token.SpendData;
import sk.sivak.eldritchhorror.core.model.*;
import sk.sivak.eldritchhorror.core.service.*;

import java.lang.reflect.Proxy;
import java.util.*;
import java.util.function.BiFunction;

import static org.junit.Assert.*;

public class GlamourAndCost4AssetsTest {

    private EventQueueImpl events;
    private TestFlavorType flavor = TestFlavorType.COMBAT;
    private final List<Runnable> pending = new ArrayList<>();
    private final List<String> calls = new ArrayList<>();
    private ShowCardResponse cardResponse = ShowCardResponse.YES;
    private Object currentInput;

    @Before
    @SuppressWarnings("unchecked")
    public void setup() {
        ServicePlatform.nullifyInstance();
        ServicePlatform platform = ServicePlatform.get();
        events = new EventQueueImpl();
        platform.setEventQueue(events);
        platform.setTestFlavor(mock(TestFlavorRead.class, (m, a) -> flavor));
        InvestigatorRead investigator = mock(InvestigatorRead.class, (m, a) -> false);
        platform.setInvestigators(mock(InvestigatorsRead.class, (m, a) ->
                m.equals("getInvestigator") ? investigator : InvestigatorId.THE_SPY));
        platform.setAssetDeck(mock(AssetDeckRead.class, (m, a) -> Collections.emptyList()));
        platform.setService(mock(Service.class, (m, a) -> {
            if (m.equals("addEventCommand")) {
                pending.add(() -> ((java8.features.function.Consumer<Object>) a[0]).accept(currentInput));
            } else if (m.equals("disableCard")) {
                calls.add("disableCard:" + ((sk.sivak.eldritchhorror.core.constants.card.CardInfo) a[0]).getId());
                if (a[0] instanceof AbstractSpellInfo) ((AbstractSpellInfo) a[0]).disable();
                if (a[0] instanceof AbstractAssetInfo) ((AbstractAssetInfo) a[0]).disable();
            } else if (m.equals("discardAssetFromInvestigator")) {
                calls.add("discardAsset:" + ((AssetInfo) a[1]).getId());
            } else if (m.equals("convertTo") || m.equals("convertFromTo") || m.equals("convertToNull")
                    || m.equals("hold") || m.equals("release")) {
                // no-op in unit test
            }
            return null;
        }));
        platform.setGameService(mock(GameService.class, (m, a) -> {
            if (m.equals("showCard")) {
                ShowCardRequest req = (ShowCardRequest) a[0];
                calls.add("showCard:" + req.getTitle());
                return Single.just(cardResponse);
            }
            if (m.equals("gainArtifact")) {
                calls.add("gainArtifact");
                return null;
            }
            return null;
        }));
        platform.setTestService(mock(TestService.class, (m, a) -> {
            calls.add("testService:" + m);
            return null;
        }));
        platform.setTokenService(mock(TokenService.class, (m, a) -> {
            if (m.equals("canSpend") || m.equals("spend")) {
                SpendData data = new SpendData();
                data.setHasEnough(true);
                data.setPayAction(() -> calls.add("paySanity"));
                return Single.just(data);
            }
            return null;
        }));
        platform.setBasicActionService(mock(BasicActionService.class, (m, a) -> {
            calls.add("basicAction:" + m);
            return null;
        }));
    }

    @After
    public void cleanup() {
        ServicePlatform.nullifyInstance();
    }

    @Test
    public void allNewGlamourSpellsInstantiateBacksAndListeners() throws Exception {
        SpellId[] glamours = {SpellId.ASTRAL_TRAVEL, SpellId.AZURE_FLAME, SpellId.MARKINGS_OF_ISIS};
        AbstractSpellListener<?>[] listeners = {
                new AstralTravelListener(), new AzureFlameListener(), new MarkingsOfIsisListener()
        };
        for (int i = 0; i < glamours.length; i++) {
            SpellId id = glamours[i];
            AbstractSpellInfo spell = (AbstractSpellInfo) Class.forName(id.getSpellClassName()).getDeclaredConstructor().newInstance();
            assertEquals(id, spell.getId());
            assertTrue(spell.getTraits().contains(SpellTrait.GLAMOUR));
            assertTrue(spell.hasReckoning());
            assertFalse(spell.getDescription().trim().isEmpty());

            for (int backIdx = 1; backIdx <= 4; backIdx++) {
                SpellBack back = (SpellBack) Class.forName(id.getSpellBackClassName(backIdx)).getDeclaredConstructor().newInstance();
                spell.setSpellBack(back);
                listeners[i].register(spell, InvestigatorId.THE_SPY);
                AbstractSpellBackListener backListener = listeners[i].findSpellBackListener();
                assertNotNull(backListener);
                listeners[i].unregister();
            }
        }
    }

    @Test
    public void allNewCost4AssetsInstantiateWithCost4AndListeners() throws Exception {
        AssetId[] newAssets = {
                AssetId.CURIOSITY_SHOPPE,
                AssetId.FLAMETHROWER,
                AssetId.GATLING_GUN,
                AssetId.GROTESQUE_COMPENDIUM,
                AssetId.SILVER_CIRCLE_DISCIPLE,
                AssetId.SILVER_CIRCLE_HUNTER,
                AssetId.MUSEUM_DIRECTOR,
                AssetId.TREASURE_HUNTER,
                AssetId.WILLFUL_ARISTOCRAT
        };
        for (AssetId id : newAssets) {
            AssetInfo asset = (AssetInfo) Class.forName(id.getAssetClassName()).getDeclaredConstructor().newInstance();
            assertEquals(id, asset.getId());
            assertEquals(4, asset.getCost());
            assertFalse(asset.getName().toLowerCase(Locale.ROOT).contains("lodge"));
            assertFalse(asset.getDescription().trim().isEmpty());

            AbstractAssetListener<?> listener = (AbstractAssetListener<?>) Class.forName(id.getAssetListenerClassName())
                    .getDeclaredConstructor().newInstance();
            assertNotNull(listener);
        }
    }

    @Test
    public void markingsOfIsisGivesPlus1ToAllStatsEvenAfterOncePerRoundReroll() {
        MarkingsOfIsisSpell spell = new MarkingsOfIsisSpell();
        MarkingsOfIsisListener listener = new MarkingsOfIsisListener();
        listener.register(spell, InvestigatorId.THE_SPY);

        for (Stat stat : Stat.values()) {
            TestData test = registerUsable(stat);
            assertEquals(1, test.getUsableAssets().size());
            assertEquals(1, test.getUsableAssets().get(0).getStatBonus());
        }

        TestData rerollTest = testWithDice(Stat.LORE, 2, 3);
        currentInput = rerollTest;
        events.fireDirectEvent(DirectEvent.REROLL_USING_ASSETS_2, rerollTest);
        drainPending();
        assertTrue(calls.contains("disableCard:MARKINGS_OF_ISIS"));
        assertTrue(calls.contains("testService:rerollDie"));
        assertTrue(spell.isDisabled());

        // Passive +1 to all skills must survive removeDisabledUsableAssets() even while the once-per-round reroll is spent.
        TestData afterReroll = registerUsable(Stat.STRENGTH);
        afterReroll.removeDisabledUsableAssets();
        assertEquals(1, afterReroll.getUsableAssets().size());
        assertEquals(1, afterReroll.getUsableAssets().get(0).getStatBonus());
    }

    @Test
    public void azureFlameDoublesSixesInCombatStrengthOnly() {
        AzureFlameSpell spell = new AzureFlameSpell();
        new AzureFlameListener().register(spell, InvestigatorId.THE_SPY);

        flavor = TestFlavorType.COMBAT;
        TestData combatStrength = testWithDice(Stat.STRENGTH, 6, 2);
        currentInput = combatStrength;
        events.fireDirectEvent(DirectEvent.UPDATE_SCORE_USING_ASSETS, combatStrength);
        drainPending();
        assertEquals(DiceRoll.Score.VERY_GOOD, combatStrength.getDiceRolls().get(0).getScore());

        calls.clear();
        flavor = TestFlavorType.OTHER_WORLD;
        TestData nonCombat = testWithDice(Stat.STRENGTH, 6, 2);
        currentInput = nonCombat;
        events.fireDirectEvent(DirectEvent.UPDATE_SCORE_USING_ASSETS, nonCombat);
        drainPending();
        assertEquals(DiceRoll.Score.GOOD, nonCombat.getDiceRolls().get(0).getScore());
    }

    @Test
    public void astralTravelPromptsOncePerTravelAction() {
        AstralTravelSpell spell = new AstralTravelSpell();
        new AstralTravelListener().register(spell, InvestigatorId.THE_SPY);

        currentInput = null;
        events.fireAfterEvent(BeforeAfterEvent.SELECT_TRAVEL_TICKET_LOCATION, null);
        drainPending();
        assertTrue(calls.contains("paySanity"));
        assertTrue(calls.contains("basicAction:moveSpaces"));

        // Second termination within the same travel action does not re-prompt.
        calls.clear();
        events.fireAfterEvent(BeforeAfterEvent.SELECT_TRAVEL_TICKET_LOCATION, null);
        drainPending();
        assertTrue(calls.isEmpty());
    }

    @Test
    public void flamethrowerGivesCombatBonusAndReducesDamageToMinOne() {
        new FlamethrowerListener().registerWithOwner(InvestigatorId.THE_SPY, new FlamethrowerAsset());
        flavor = TestFlavorType.COMBAT;
        TestData test = registerUsable(Stat.STRENGTH);
        assertEquals(1, test.getUsableAssets().size());
        assertEquals(5, test.getUsableAssets().get(0).getStatBonus());

        CombatData combat = new CombatData();
        combat.setActualDamage(3);
        currentInput = combat;
        events.fireBeforeEvent(BeforeAfterEvent.UPDATE_MONSTER_DAMAGE, combat);
        drainPending();
        assertEquals(Integer.valueOf(2), combat.getActualDamage());

        calls.clear();
        combat.setActualDamage(1);
        events.fireBeforeEvent(BeforeAfterEvent.UPDATE_MONSTER_DAMAGE, combat);
        drainPending();
        assertEquals(Integer.valueOf(1), combat.getActualDamage());
        assertTrue(calls.isEmpty());
    }

    @Test
    public void gatlingGunGivesCombatBonusAndRerollsMatchingFailuresWithoutDisabling() {
        GatlingGunAsset asset = new GatlingGunAsset();
        new GatlingGunListener().registerWithOwner(InvestigatorId.THE_SPY, asset);
        flavor = TestFlavorType.COMBAT;

        TestData test = registerUsable(Stat.STRENGTH);
        assertEquals(1, test.getUsableAssets().size());
        assertEquals(5, test.getUsableAssets().get(0).getStatBonus());

        TestData roll = testWithDice(Stat.STRENGTH, 2, 2, 5);
        currentInput = roll;
        events.fireDirectEvent(DirectEvent.REROLL_USING_ASSETS_2, roll);
        drainPending();
        assertTrue(calls.contains("testService:rerollDice"));
        assertFalse(asset.isDisabled());
    }

    @Test
    public void grotesqueCompendiumBoostsSpellLoreAndDoublesSpellSixes() {
        new GrotesqueCompendiumListener().registerWithOwner(InvestigatorId.THE_SPY, new GrotesqueCompendiumAsset());
        flavor = TestFlavorType.SPELL;

        TestData test = registerUsable(Stat.LORE);
        assertEquals(1, test.getUsableAssets().size());
        assertEquals(4, test.getUsableAssets().get(0).getStatBonus());

        TestData spellRoll = testWithDice(Stat.LORE, 6, 1);
        currentInput = spellRoll;
        events.fireDirectEvent(DirectEvent.UPDATE_SCORE_USING_ASSETS, spellRoll);
        drainPending();
        assertEquals(DiceRoll.Score.VERY_GOOD, spellRoll.getDiceRolls().get(0).getScore());
    }

    @Test
    public void museumDirectorGainsArtifactOnAcquireOnlyAndAddsCombatWillDie() {
        MuseumDirectorListener listener = new MuseumDirectorListener();
        listener.registerWithOwner(InvestigatorId.THE_SPY, new MuseumDirectorAsset());
        drainPending();
        assertTrue(calls.contains("gainArtifact"));

        flavor = TestFlavorType.COMBAT;
        TestData combatWill = registerUsable(Stat.WILL);
        assertEquals(1, combatWill.getUsableAssets().size());
        assertEquals(0, combatWill.getUsableAssets().get(0).getStatBonus());
        assertEquals(1, combatWill.getUsableAssets().get(0).getDicePoolBonus());
        assertTrue(registerUsable(Stat.STRENGTH).getUsableAssets().isEmpty());

        calls.clear();
        MuseumDirectorListener reloaded = new MuseumDirectorListener();
        reloaded.justLoadWithOwner(InvestigatorId.THE_SPY, new MuseumDirectorAsset());
        drainPending();
        assertFalse(calls.contains("gainArtifact"));
    }

    @Test
    public void curiosityShoppeIsServiceThatGrantsArtifactAndDiscards() {
        CuriosityShoppeListener listener = new CuriosityShoppeListener();
        assertFalse(listener.gainCard());
        listener.registerWithOwner(InvestigatorId.THE_SPY, new CuriosityShoppeAsset());
        drainPending();
        assertTrue(calls.contains("discardAsset:CURIOSITY_SHOPPE"));
        assertTrue(calls.contains("gainArtifact"));
    }

    @Test
    public void dualStatAlliesBoostOnlyTheirExactStatPairs() {
        new SilverCircleDiscipleListener().registerWithOwner(InvestigatorId.THE_SPY, new SilverCircleDiscipleAsset());
        new SilverCircleHunterListener().registerWithOwner(InvestigatorId.THE_SPY, new SilverCircleHunterAsset());
        new TreasureHunterListener().registerWithOwner(InvestigatorId.THE_SPY, new TreasureHunterAsset());
        new WillfulAristocratListener().registerWithOwner(InvestigatorId.THE_SPY, new WillfulAristocratAsset());

        assertEquals(setOf(AssetId.SILVER_CIRCLE_DISCIPLE), registeredAssetIds(Stat.LORE));
        assertEquals(setOf(AssetId.SILVER_CIRCLE_DISCIPLE, AssetId.WILLFUL_ARISTOCRAT), registeredAssetIds(Stat.INFLUENCE));
        assertEquals(setOf(AssetId.TREASURE_HUNTER), registeredAssetIds(Stat.OBSERVATION));
        assertEquals(setOf(AssetId.SILVER_CIRCLE_HUNTER, AssetId.TREASURE_HUNTER), registeredAssetIds(Stat.STRENGTH));
        assertEquals(setOf(AssetId.SILVER_CIRCLE_HUNTER, AssetId.WILLFUL_ARISTOCRAT), registeredAssetIds(Stat.WILL));
    }

    private Set<AssetId> registeredAssetIds(Stat stat) {
        Set<AssetId> ids = new HashSet<>();
        for (UsableAsset ua : registerUsable(stat).getUsableAssets()) {
            ids.add(((AssetInfo) ua.getCardInfo()).getId());
        }
        return ids;
    }

    private Set<AssetId> setOf(AssetId... ids) {
        return new HashSet<>(Arrays.asList(ids));
    }

    private TestData registerUsable(Stat stat) {
        TestData test = new TestData();
        test.setStat(stat);
        currentInput = test;
        events.fireDirectEvent(DirectEvent.REGISTER_USABLE_ASSETS, test);
        drainPending();
        return test;
    }

    private TestData testWithDice(Stat stat, int... values) {
        TestData test = new TestData();
        test.setStat(stat);
        test.setMinScoreToEndTest(10);
        test.setMinSuccessDiceValue(5);
        test.setCalculatedDicePool(values.length);
        List<DiceRoll> rolls = new ArrayList<>();
        for (int i = 0; i < values.length; i++) {
            DiceRoll dr = new DiceRoll();
            dr.setDiceNr(i);
            dr.setDiceValue(values[i]);
            dr.setScore(values[i] >= 5 ? DiceRoll.Score.GOOD : DiceRoll.Score.BAD);
            rolls.add(dr);
        }
        test.setDiceRolls(rolls);
        return test;
    }

    private void drainPending() {
        while (!pending.isEmpty()) {
            pending.remove(0).run();
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> T mock(Class<T> type, BiFunction<String, Object[], Object> handler) {
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class[]{type},
                (p, method, args) -> handler.apply(method.getName(), args));
    }
}
