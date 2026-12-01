package sk.sivak.eldritchhorror.core.view.initgame;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.pay.*;
import sk.sivak.eldritchhorror.core.constants.LocalTesting;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorInfo;
import org.junit.Before;
import org.junit.After;
import org.junit.Test;
import org.junit.Rule;
import sk.sivak.eldritchhorror.core.constants.tracker.GoogleServicesHolder;
import java.lang.reflect.Proxy;
import java.util.*;
import static org.junit.Assert.*;

public class InAppPurchaseManagerTest {
    @Rule public final org.junit.rules.Timeout timeout = org.junit.rules.Timeout.seconds(10);

    private final Map<String, Object> values = new HashMap<>();
    private final FakeStore store = new FakeStore();
    private Application oldApp;
    private Net oldNet;
    private PurchaseManager oldStore;
    private int assetCount;
    private int artifactCount;
    private Application.ApplicationType applicationType = Application.ApplicationType.Android;

    @Before public void setup() {
        LocalTesting.setLocalPurchases(false);
        LocalTesting.setAllInvestigatorsUnlocked(false);
        oldApp = Gdx.app;
        oldNet = Gdx.net;
        oldStore = GoogleServicesHolder.getPurchaseManager();
        Preferences preferences = (Preferences) Proxy.newProxyInstance(getClass().getClassLoader(), new Class[]{Preferences.class}, (proxy, method, args) -> {
            if (method.getName().equals("getBoolean")) return values.getOrDefault(args[0], args.length > 1 ? args[1] : false);
            if (method.getName().equals("putBoolean")) { values.put((String) args[0], args[1]); return proxy; }
            if (method.getName().equals("flush")) return null;
            throw new UnsupportedOperationException(method.getName());
        });
        Gdx.app = (Application) Proxy.newProxyInstance(getClass().getClassLoader(), new Class[]{Application.class}, (proxy, method, args) -> {
            if (method.getName().equals("getType")) return applicationType;
            if (method.getName().equals("getPreferences")) return preferences;
            if (method.getName().equals("postRunnable")) ((Runnable) args[0]).run();
            return null;
        });
        Gdx.net = (Net) Proxy.newProxyInstance(getClass().getClassLoader(), new Class[]{Net.class}, (proxy, method, args) -> null);
        GoogleServicesHolder.setPurchaseManager(store);
        GoogleServicesHolder.setOverwriteUnlockedAssetsFunction(ids -> assetCount = ids.size());
        GoogleServicesHolder.setOverwriteUnlockedArtifactsFunction(ids -> artifactCount = ids.size());
    }

    @After public void cleanup() {
        LocalTesting.setLocalPurchases(false);
        LocalTesting.setAllInvestigatorsUnlocked(false);
        Gdx.app = oldApp;
        Gdx.net = oldNet;
        if (oldStore != null) GoogleServicesHolder.setPurchaseManager(oldStore);
        GoogleServicesHolder.setOverwriteUnlockedAssetsFunction(ids -> {});
        GoogleServicesHolder.setOverwriteUnlockedArtifactsFunction(ids -> {});
    }

    @Test public void desktopRestoreWithoutPurchaseCompletesWithoutUnlocking() {
        GoogleServicesHolder.setPurchaseManager(
                new sk.sivak.eldritchhorror.core.constants.tracker.DummyPurchaseManager());
        assertFalse(new InAppPurchaseManager().restoreFullGame().toBlocking().value());
        assertTrue(values.isEmpty());
    }

    @Test public void localAndroidProfileStaysLockedUntilConfirmationWithoutCallingStore() {
        LocalTesting.setLocalPurchases(true);
        store.fail = true;
        Gdx.net = (Net) Proxy.newProxyInstance(getClass().getClassLoader(), new Class[]{Net.class},
                (proxy, method, args) -> { throw new AssertionError("Local purchase must not use network"); });
        assertFalse(new InAppPurchaseManager().restoreFullGame().toBlocking().value());
        assertFalse(InAppPurchaseManager.areBonusInvestigatorsAvailable());
        assertTrue(values.isEmpty());
        assertEquals(0, store.restores);
        assertTrue(new InAppPurchaseManager().purchaseFullGame().toBlocking().value());
        assertNull(store.requested);
        assertUnlocked();
        assertTrue(new InAppPurchaseManager().restoreFullGame().toBlocking().value());
        assertTrue(InAppPurchaseManager.areBonusInvestigatorsAvailable());
        assertEquals(0, store.restores);
    }

    @Test public void desktopPurchaseUnlocksAndPersistsFullGame() {
        applicationType = Application.ApplicationType.Desktop;
        GoogleServicesHolder.setPurchaseManager(
                new sk.sivak.eldritchhorror.core.constants.tracker.DummyPurchaseManager());
        assertTrue(new InAppPurchaseManager().purchaseFullGame().toBlocking().value());
        assertUnlocked();
        GoogleServicesHolder.setPurchaseManager(
                new sk.sivak.eldritchhorror.core.constants.tracker.DummyPurchaseManager());
        assertTrue(new InAppPurchaseManager().restoreFullGame().toBlocking().value());
        assertUnlocked();
    }

    @Test public void desktopFullGamePurchaseBypassesStoreAndNetwork() {
        applicationType = Application.ApplicationType.Desktop;
        store.fail = true;
        Gdx.net = (Net) Proxy.newProxyInstance(getClass().getClassLoader(), new Class[]{Net.class},
                (proxy, method, args) -> { throw new AssertionError("Desktop purchase must not use the network"); });
        assertTrue(new InAppPurchaseManager().purchaseFullGame().toBlocking().value());
        assertNull(store.requested);
        assertUnlocked();
    }

    @Test public void purchaseBeforeSelectionRefreshesStaleRoster() {
        GoogleServicesHolder.setPurchaseManager(
                new sk.sivak.eldritchhorror.core.constants.tracker.DummyPurchaseManager());
        List<InvestigatorInfo> stale = Collections.emptyList();
        new InAppPurchaseManager().purchaseFullGame().toBlocking().value();
        List<InvestigatorInfo> refreshed = bonusRoster();
        assertSame(refreshed, InitGameViewImpl.refreshPurchasedInvestigators(stale, () -> refreshed)
                .toBlocking().value());
    }

    @Test public void restoreBeforeSelectionRefreshesStaleRoster() {
        store.restored = new Transaction[]{transaction("full_game")};
        List<InvestigatorInfo> refreshed = bonusRoster();
        assertSame(refreshed, InitGameViewImpl.refreshPurchasedInvestigators(
                Collections.emptyList(), () -> refreshed).toBlocking().value());
        assertUnlocked();
    }

    @Test public void freeSelectionKeepsOriginalRoster() {
        List<InvestigatorInfo> original = Collections.emptyList();
        assertSame(original, InitGameViewImpl.refreshPurchasedInvestigators(original, () -> {
            fail("Free selection must not unlock investigators");
            return bonusRoster();
        }).toBlocking().value());
    }

    @Test public void localTestingUnlocksInvestigatorsWithoutPersistingOrRestoringPurchases() {
        LocalTesting.setAllInvestigatorsUnlocked(true);
        assertTrue(InAppPurchaseManager.areBonusInvestigatorsAvailable());
        List<InvestigatorInfo> roster = bonusRoster();
        assertSame(roster, InitGameViewImpl.refreshPurchasedInvestigators(
                Collections.emptyList(), () -> roster).toBlocking().value());
        assertEquals(0, store.restores);
        assertTrue(values.isEmpty());
        assertEquals(0, assetCount);
        assertEquals(0, artifactCount);

        LocalTesting.setAllInvestigatorsUnlocked(false);
        assertFalse(InAppPurchaseManager.areBonusInvestigatorsAvailable());
        assertFalse(InAppPurchaseManager.isFullGamePurchased());
    }

    @Test public void localInvestigatorOverrideDoesNotUnlockFullGame() {
        LocalTesting.setAllInvestigatorsUnlocked(true);
        assertFalse(InAppPurchaseManager.isFullGamePurchased());
        assertTrue(values.isEmpty());
    }

    private List<InvestigatorInfo> bonusRoster() {
        List<InvestigatorInfo> roster = new ArrayList<>();
        for (InvestigatorId id : new InvestigatorId[]{InvestigatorId.THE_HANDYMAN,
                InvestigatorId.THE_BOOTLEGGER, InvestigatorId.THE_VIOLINIST, InvestigatorId.THE_WAITRESS,
                InvestigatorId.THE_BUTLER, InvestigatorId.THE_PRIEST, InvestigatorId.THE_NUN, InvestigatorId.THE_EXPLORER,
                InvestigatorId.THE_REPORTER, InvestigatorId.THE_PROFESSOR, InvestigatorId.THE_DILETTANTE, InvestigatorId.THE_SALESMAN,
                InvestigatorId.THE_DOCTOR, InvestigatorId.THE_AVIATOR}) {
            roster.add((InvestigatorInfo) Proxy.newProxyInstance(getClass().getClassLoader(),
                    new Class[]{InvestigatorInfo.class}, (proxy, method, args) -> id));
        }
        return roster;
    }

    @Test public void purchaseUnlocksEveryFeature() {
        assertTrue(new InAppPurchaseManager().purchaseFullGame().toBlocking().value());
        assertEquals("full_game", store.requested);
        assertUnlocked();
    }

    @Test public void restoreUnlocksFullGame() {
        store.restored = new Transaction[]{transaction("full_game")};
        assertTrue(new InAppPurchaseManager().restoreFullGame().toBlocking().value());
        assertTrue(InAppPurchaseManager.areBonusInvestigatorsAvailable());
        assertUnlocked();
    }

    @Test public void restoreIgnoresOtherProducts() {
        store.restored = new Transaction[]{transaction("other_product")};
        assertFalse(new InAppPurchaseManager().restoreFullGame().toBlocking().value());
        assertTrue(values.isEmpty());
    }

    @Test public void cancellationDoesNotUnlock() {
        store.cancel = true;
        assertFalse(new InAppPurchaseManager().purchaseFullGame().toBlocking().value());
        assertTrue(values.isEmpty());
    }

    @Test public void failureCanBeRetried() {
        store.fail = true;
        List<Throwable> errors = new ArrayList<>();
        new InAppPurchaseManager().purchaseFullGame().subscribe(result -> fail("Unexpected result"), errors::add);
        assertEquals(1, errors.size());
        assertTrue(values.isEmpty());
        store.fail = false;
        assertTrue(new InAppPurchaseManager().purchaseFullGame().toBlocking().value());
        assertUnlocked();
    }

    @Test public void unrelatedTransactionCannotGrantFullGame() {
        store.unrelated = true;
        List<Boolean> results = new ArrayList<>();
        new InAppPurchaseManager().purchaseFullGame().subscribe(results::add);
        assertTrue(values.isEmpty());
        assertTrue(results.isEmpty());
        store.observer.handlePurchaseCanceled();
        assertEquals(Collections.singletonList(false), results);
    }

    @Test public void reversedRestoreDoesNotUnlock() {
        Transaction refunded = transaction("full_game");
        refunded.setReversalTime(new Date());
        store.restored = new Transaction[]{refunded};
        assertFalse(new InAppPurchaseManager().restoreFullGame().toBlocking().value());
        assertTrue(values.isEmpty());
    }

    @Test public void pendingPurchaseErrorDoesNotUnlockAndMapsToPendingStatus() {
        store.errorMessage = "PENDING_PURCHASE";
        List<Throwable> errors = new ArrayList<>();
        new InAppPurchaseManager().purchaseFullGame().subscribe(result -> fail("Pending purchase must not unlock"), errors::add);
        assertEquals(1, errors.size());
        assertEquals("purchase.fullGame.pendingPayment", FullGamePurchaseDialog.errorStatusKey(errors.get(0)));
        assertEquals("purchase.fullGame.failed", FullGamePurchaseDialog.errorStatusKey(new IllegalStateException("offline")));
        assertEquals("purchase.fullGame.failed", FullGamePurchaseDialog.errorStatusKey(null));
        assertTrue(values.isEmpty());
    }

    @Test public void reversedPurchaseDoesNotUnlockOrRecordPurchase() {
        store.reversedPurchase = true;
        Gdx.net = (Net) Proxy.newProxyInstance(getClass().getClassLoader(), new Class[]{Net.class},
                (proxy, method, args) -> { throw new AssertionError("Unpurchased transaction must not record purchase"); });
        assertFalse(new InAppPurchaseManager().purchaseFullGame().toBlocking().value());
        assertTrue(values.isEmpty());
    }

    private void assertUnlocked() {
        assertEquals(Collections.singletonMap("full_game", true), values);
        assertEquals(sk.sivak.eldritchhorror.core.constants.asset.AssetId.values().length, assetCount);
        assertEquals(sk.sivak.eldritchhorror.core.constants.artifact.ArtifactId.values().length, artifactCount);
    }

    private static Transaction transaction(String id) {
        Transaction t = new Transaction();
        t.setIdentifier(id);
        t.setPurchaseTime(new Date());
        return t;
    }

    private static class FakeStore implements PurchaseManager {
        PurchaseObserver observer;
        Transaction[] restored = new Transaction[0];
        boolean cancel, fail, unrelated, reversedPurchase;
        String errorMessage;
        String requested;
        int restores;
        public String storeName() { return "test"; }
        public void install(PurchaseObserver observer, PurchaseManagerConfig config, boolean fetch) { this.observer = observer; }
        public boolean installed() { return true; }
        public void dispose() { }
        public Information getInformation(String id) { return null; }
        public void purchaseRestore() { restores++; observer.handleRestore(restored); }
        public void purchase(String id) {
            requested = id;
            if (cancel) observer.handlePurchaseCanceled();
            else if (errorMessage != null) observer.handlePurchaseError(new IllegalStateException(errorMessage));
            else if (fail) observer.handlePurchaseError(new IllegalStateException("offline"));
            else {
                Transaction transaction = transaction(unrelated ? "other_product" : id);
                if (reversedPurchase) transaction.setReversalTime(new Date());
                observer.handlePurchase(transaction);
            }
        }
    }
}
