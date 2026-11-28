package sk.sivak.eldritchhorror.android;

import com.android.billingclient.api.Purchase;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class AndroidBillingPurchaseManagerTest {

    @Test
    public void onlyPurchasedStateGrantsEntitlement() {
        assertTrue(AndroidBillingPurchaseManager.shouldGrantEntitlement(Purchase.PurchaseState.PURCHASED));
        assertFalse(AndroidBillingPurchaseManager.shouldGrantEntitlement(Purchase.PurchaseState.PENDING));
        assertFalse(AndroidBillingPurchaseManager.shouldGrantEntitlement(Purchase.PurchaseState.UNSPECIFIED_STATE));
    }

    @Test
    public void pendingStateIsDetectedWithoutGrantingOrAcknowledging() {
        assertTrue(AndroidBillingPurchaseManager.isPendingPurchase(Purchase.PurchaseState.PENDING));
        assertFalse(AndroidBillingPurchaseManager.isPendingPurchase(Purchase.PurchaseState.PURCHASED));
        assertFalse(AndroidBillingPurchaseManager.isPendingPurchase(Purchase.PurchaseState.UNSPECIFIED_STATE));
        assertFalse(AndroidBillingPurchaseManager.shouldAcknowledge(Purchase.PurchaseState.PENDING, false));
        assertFalse(AndroidBillingPurchaseManager.shouldAcknowledge(Purchase.PurchaseState.UNSPECIFIED_STATE, false));
    }

    @Test
    public void acknowledgesOnlyUnacknowledgedPurchasedItems() {
        assertTrue(AndroidBillingPurchaseManager.shouldAcknowledge(Purchase.PurchaseState.PURCHASED, false));
        assertFalse(AndroidBillingPurchaseManager.shouldAcknowledge(Purchase.PurchaseState.PURCHASED, true));
    }

    @Test
    public void reconnectIsCappedAndDisabledAfterDispose() {
        assertTrue(AndroidBillingPurchaseManager.canScheduleReconnect(false, 0));
        assertTrue(AndroidBillingPurchaseManager.canScheduleReconnect(false, AndroidBillingPurchaseManager.MAX_RECONNECT_ATTEMPTS - 1));
        assertFalse(AndroidBillingPurchaseManager.canScheduleReconnect(false, AndroidBillingPurchaseManager.MAX_RECONNECT_ATTEMPTS));
        assertFalse(AndroidBillingPurchaseManager.canScheduleReconnect(false, AndroidBillingPurchaseManager.MAX_RECONNECT_ATTEMPTS + 1));
        assertFalse(AndroidBillingPurchaseManager.canScheduleReconnect(true, 0));
    }

    @Test
    public void reconnectDelayUsesCappedExponentialBackoff() {
        assertEquals(1_000L, AndroidBillingPurchaseManager.computeReconnectDelayMs(-1));
        assertEquals(1_000L, AndroidBillingPurchaseManager.computeReconnectDelayMs(0));
        assertEquals(2_000L, AndroidBillingPurchaseManager.computeReconnectDelayMs(1));
        assertEquals(4_000L, AndroidBillingPurchaseManager.computeReconnectDelayMs(2));
        assertEquals(8_000L, AndroidBillingPurchaseManager.computeReconnectDelayMs(3));
        assertEquals(16_000L, AndroidBillingPurchaseManager.computeReconnectDelayMs(4));
        assertEquals(30_000L, AndroidBillingPurchaseManager.computeReconnectDelayMs(5));
        assertEquals(30_000L, AndroidBillingPurchaseManager.computeReconnectDelayMs(20));
    }
}
