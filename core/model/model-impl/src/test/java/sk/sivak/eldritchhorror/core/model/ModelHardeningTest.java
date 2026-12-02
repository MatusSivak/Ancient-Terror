package sk.sivak.eldritchhorror.core.model;

import org.junit.Test;
import sk.sivak.eldritchhorror.core.constants.MysteryCardId;
import sk.sivak.eldritchhorror.core.constants.ancientone.AncientOneId;
import sk.sivak.eldritchhorror.core.constants.asset.AssetId;
import sk.sivak.eldritchhorror.core.constants.asset.AssetInfo;
import sk.sivak.eldritchhorror.core.constants.clue.ClueInfo;
import sk.sivak.eldritchhorror.core.constants.condition.poisoned.PoisonedCondition;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorInfo;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.constants.monster.epic.TulzschaMonster;
import sk.sivak.eldritchhorror.core.model.save.AssetsDeckSaveData;
import sk.sivak.eldritchhorror.core.model.save.InvestigatorsSaveData;
import sk.sivak.eldritchhorror.core.model.save.ModelSaveData;
import sk.sivak.eldritchhorror.core.model.save.MysteryDeckSaveData;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class ModelHardeningTest {

    @Test
    public void cluePoolResetsMovedLocationOnDiscardAndLoseAndGuardsEmptyPool() {
        CluePool pool = new CluePool();
        pool.initCluePool();
        ClueInfo spawned = pool.spawnClue(LocationId.NEW_YORK);
        assertNotNull(spawned);
        LocationId printed = spawned.getSpawnLocationId();
        assertEquals(LocationId.NEW_YORK, spawned.getCurrentLocationId());

        pool.discardClue(LocationId.NEW_YORK);
        assertFalse(pool.isClueAt(LocationId.NEW_YORK));

        // Drain pool to verify printed location was restored on the returned clue.
        boolean foundRestored = false;
        while (!pool.isCluePoolEmpty()) {
            ClueInfo next = pool.spawnClue();
            if (next.getSpawnLocationId() == printed && next.getCurrentLocationId() == printed) {
                foundRestored = true;
            }
        }
        assertTrue(foundRestored);

        // Empty pool operations must not throw.
        assertNull(pool.spawnClue());
        assertNull(pool.spawnClue(LocationId.PARIS));
        pool.gainClueFromPool(InvestigatorId.THE_SPY);
        pool.loseClue(InvestigatorId.THE_SPY);
    }

    @Test
    public void assetsDeckReshufflesDiscardIntoReserveAndLoadsLockedOwnedAssets() {
        boolean previousTutorialPassed = sk.sivak.eldritchhorror.core.constants.tracker.GoogleServicesHolder.isTutorialPassed();
        sk.sivak.eldritchhorror.core.constants.tracker.GoogleServicesHolder.setTutorialPassed(true);
        try {
            AssetsDeck deck = new AssetsDeck();
            deck.setUnlockedAssetsSupplier(() -> Arrays.asList(
                    AssetId.AXE, AssetId.WHISKEY, AssetId.BANDAGES, AssetId.KEROSENE));
            deck.createDeck();
            // Drain any cards in deck so deck is guaranteed empty before discarding into discard pile.
            List<AssetInfo> drained = new LinkedList<>();
            AssetInfo remaining;
            while ((remaining = deck.findFirst()) != null) {
                deck.removeFromDeck(remaining.getId());
                deck.addToInvestigator(InvestigatorId.THE_SPY, remaining);
                drained.add(remaining);
            }
            if (drained.isEmpty()) {
                for (AssetInfo asset : Arrays.<AssetInfo>asList(
                        new sk.sivak.eldritchhorror.core.constants.asset.AxeAsset(),
                        new sk.sivak.eldritchhorror.core.constants.asset.WhiskeyAsset(),
                        new sk.sivak.eldritchhorror.core.constants.asset.BandagesAsset(),
                        new sk.sivak.eldritchhorror.core.constants.asset.KeroseneAsset())) {
                    deck.addToInvestigator(InvestigatorId.THE_SPY, asset);
                    drained.add(asset);
                }
            }
            for (AssetInfo asset : drained) {
                deck.discard(InvestigatorId.THE_SPY, asset);
            }
            assertTrue(deck.getReserve().isEmpty());

            // Refilling reserve when deck is empty must reshuffle discard back into deck.
            deck.initReserve();
            assertEquals(4, deck.getReserve().size());

            // Loading a save with a currently locked owned asset must not throw.
            AssetsDeckSaveData saveData = deck.save();
            AssetsDeckSaveData.OwnedAssetSaveData lockedOwned = new AssetsDeckSaveData.OwnedAssetSaveData();
            lockedOwned.setAssetId(AssetId.DYNAMITE);
            lockedOwned.setDisabled(false);
            saveData.getInvestigatorAssetsMap().put(InvestigatorId.THE_SPY.name(), Collections.singletonList(lockedOwned));

            AssetsDeck restored = new AssetsDeck();
            restored.setUnlockedAssetsSupplier(() -> Arrays.asList(AssetId.AXE, AssetId.WHISKEY));
            restored.load(saveData);
            assertTrue(restored.hasAsset(InvestigatorId.THE_SPY, AssetId.DYNAMITE));
        } finally {
            sk.sivak.eldritchhorror.core.constants.tracker.GoogleServicesHolder.setTutorialPassed(previousTutorialPassed);
        }
    }

    @Test
    public void mysteryDeckLoadPreservesTemplatePinsWhenSaveOmitsPinLocations() {
        MysteryDeck deck = new MysteryDeck();
        deck.initMysteryDeck(AncientOneId.YIG, 4);
        sk.sivak.eldritchhorror.core.constants.MysteryCardInfo card;
        do {
            card = deck.drawNewMystery();
        } while (card.getMysteryCardId() != MysteryCardId.Yig.RISE_OF_THE_SERPENT_PEOPLE);
        card.setProgressSupplier(() -> 0);
        int defaultPinCount = card.getPinLocations().size();
        assertTrue(defaultPinCount > 0);
        MysteryDeckSaveData saveData = deck.save();
        // Simulate an older save where pinLocations was absent (null).
        saveData.setPinLocations(null);

        MysteryDeck restored = new MysteryDeck();
        restored.initMysteryDeck(AncientOneId.YIG, 4);
        restored.load(saveData);
        assertEquals(defaultPinCount, restored.drawNewMystery().getPinLocations().size());
    }

    @Test
    public void modelInitAndLoadResetTransientFlags() {
        Model model = new Model();
        model.init();
        model.setReckoningTriggered(true);
        model.setMythosCardTextEffect(true);

        ModelSaveData saveData = new ModelSaveData();
        saveData.setCurrentRound(3);
        saveData.setInvestigatorCount(2);
        model.load(saveData);
        assertFalse(model.isReckoningTriggered());
        assertFalse(model.isMythosCardTextEffect());

        model.setMythosCardTextEffect(true);
        model.init();
        assertFalse(model.isMythosCardTextEffect());
    }

    @Test
    public void investigatorsLoadRestoresBonusInvestigatorEvenWhenLocked() {
        Investigators full = new Investigators();
        full.initAvailableInvestigators(true);
        full.initWithPlayers(1);
        InvestigatorInfo bonus = full.getAvailableInvestigators().stream()
                .filter(i -> i.getInvestigatorId() == InvestigatorId.THE_BOOTLEGGER)
                .findFirst().get();
        full.initSelectedInvestigators(new InvestigatorInfo[]{bonus});
        InvestigatorsSaveData saveData = full.save();

        Investigators restored = new Investigators();
        restored.load(saveData, false);
        assertEquals(1, restored.getSelectedInvestigators().size());
        assertEquals(InvestigatorId.THE_BOOTLEGGER, restored.getSelectedInvestigators().get(0).getInfo().getInvestigatorId());
    }

    @Test
    public void poisonedHasReckoningAndTulzschaUsesOrbTerminology() {
        assertTrue(new PoisonedCondition().hasReckoning());
        assertFalse(new TulzschaMonster().getReckoningText().contains("Eldritch"));
        assertTrue(new TulzschaMonster().getReckoningText().contains("Orb"));
    }
}
