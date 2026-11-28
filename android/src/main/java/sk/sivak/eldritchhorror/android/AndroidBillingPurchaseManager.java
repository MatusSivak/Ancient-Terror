package sk.sivak.eldritchhorror.android;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import com.android.billingclient.api.AcknowledgePurchaseParams;
import com.android.billingclient.api.AcknowledgePurchaseResponseListener;
import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingClientStateListener;
import com.android.billingclient.api.BillingFlowParams;
import com.android.billingclient.api.BillingResult;
import com.android.billingclient.api.PendingPurchasesParams;
import com.android.billingclient.api.ProductDetails;
import com.android.billingclient.api.Purchase;
import com.android.billingclient.api.PurchasesResponseListener;
import com.android.billingclient.api.PurchasesUpdatedListener;
import com.android.billingclient.api.QueryProductDetailsParams;
import com.android.billingclient.api.QueryPurchasesParams;
import com.badlogic.gdx.pay.Information;
import com.badlogic.gdx.pay.Offer;
import com.badlogic.gdx.pay.PurchaseManager;
import com.badlogic.gdx.pay.PurchaseManagerConfig;
import com.badlogic.gdx.pay.PurchaseObserver;
import com.badlogic.gdx.pay.Transaction;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class AndroidBillingPurchaseManager implements PurchaseManager, PurchasesUpdatedListener, BillingClientStateListener {

    private static final String TAG = "AndroidBilling";
    private static final String PLAY_STORE_NAME = "GooglePlay";
    static final String PENDING_PURCHASE_ERROR = "PENDING_PURCHASE";
    static final int MAX_RECONNECT_ATTEMPTS = 5;
    static final long INITIAL_RECONNECT_DELAY_MS = 1_000L;
    static final long MAX_RECONNECT_DELAY_MS = 30_000L;

    private final Activity activity;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Map<String, ProductDetails> productDetailsById = new ConcurrentHashMap<>();

    private BillingClient billingClient;
    private PurchaseObserver observer;
    private PurchaseManagerConfig managerConfig;
    private boolean autoFetchInformation;
    private volatile boolean installed;
    private volatile boolean disposed;
    private int reconnectAttempts;

    public AndroidBillingPurchaseManager(Activity activity) {
        this.activity = activity;
    }

    @Override
    public String storeName() {
        return PLAY_STORE_NAME;
    }

    @Override
    public void install(PurchaseObserver observer, PurchaseManagerConfig config, boolean autoFetchInformation) {
        this.observer = observer;
        this.managerConfig = config;
        this.autoFetchInformation = autoFetchInformation;
        this.disposed = false;
        this.reconnectAttempts = 0;
        this.billingClient = BillingClient.newBuilder(activity)
                .setListener(this)
                .enablePendingPurchases(
                        PendingPurchasesParams.newBuilder()
                                .enableOneTimeProducts()
                                .build()
                )
                .build();
        billingClient.startConnection(this);
    }

    @Override
    public boolean installed() {
        return installed;
    }

    @Override
    public void dispose() {
        disposed = true;
        installed = false;
        mainHandler.removeCallbacksAndMessages(null);
        if (billingClient != null) {
            billingClient.endConnection();
        }
    }

    @Override
    public void purchase(final String identifier) {
        if (disposed || !installed || billingClient == null) {
            notifyPurchaseError(new IllegalStateException("Billing client is not connected"));
            return;
        }

        List<QueryProductDetailsParams.Product> products = new ArrayList<>();
        products.add(
                QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(identifier)
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build()
        );

        QueryProductDetailsParams params = QueryProductDetailsParams.newBuilder()
                .setProductList(products)
                .build();

        billingClient.queryProductDetailsAsync(params, (billingResult, queryResult) -> {
            if (disposed) {
                return;
            }
            List<ProductDetails> productDetailsList = queryResult != null ? queryResult.getProductDetailsList() : null;
            if (billingResult.getResponseCode() != BillingClient.BillingResponseCode.OK || productDetailsList == null || productDetailsList.isEmpty()) {
                notifyPurchaseError(new IllegalStateException("Unable to load product details for " + identifier));
                return;
            }

            ProductDetails details = productDetailsList.get(0);
            productDetailsById.put(details.getProductId(), details);

            BillingFlowParams.ProductDetailsParams productDetailsParams =
                    BillingFlowParams.ProductDetailsParams.newBuilder()
                            .setProductDetails(details)
                            .build();

            List<BillingFlowParams.ProductDetailsParams> productDetailsParamsList = new ArrayList<>();
            productDetailsParamsList.add(productDetailsParams);
            final BillingFlowParams flowParams = BillingFlowParams.newBuilder()
                    .setProductDetailsParamsList(productDetailsParamsList)
                    .build();

            activity.runOnUiThread(() -> {
                if (disposed || billingClient == null || activity.isFinishing() || activity.isDestroyed()) {
                    notifyPurchaseError(new IllegalStateException("Activity unavailable for billing flow"));
                    return;
                }
                BillingResult flowResult = billingClient.launchBillingFlow(activity, flowParams);
                if (flowResult.getResponseCode() != BillingClient.BillingResponseCode.OK) {
                    notifyPurchaseError(new IllegalStateException("Billing flow failed with code " + flowResult.getResponseCode()));
                }
            });
        });
    }

    @Override
    public void purchaseRestore() {
        if (disposed || !installed || billingClient == null) {
            notifyRestoreError(new IllegalStateException("Billing client is not connected"));
            return;
        }

        QueryPurchasesParams params = QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.INAPP)
                .build();

        billingClient.queryPurchasesAsync(params, new PurchasesResponseListener() {
            @Override
            public void onQueryPurchasesResponse(BillingResult billingResult, List<Purchase> purchases) {
                if (disposed || observer == null) {
                    return;
                }
                if (billingResult.getResponseCode() != BillingClient.BillingResponseCode.OK) {
                    notifyRestoreError(new IllegalStateException("Restore query failed with code " + billingResult.getResponseCode()));
                    return;
                }

                List<Transaction> transactions = new ArrayList<>();
                if (purchases != null) {
                    for (Purchase purchase : purchases) {
                        if (!shouldGrantEntitlement(purchase.getPurchaseState())) {
                            continue;
                        }
                        acknowledgeIfNeeded(purchase);
                        for (String productId : purchase.getProducts()) {
                            transactions.add(toTransaction(productId, purchase));
                        }
                    }
                }
                observer.handleRestore(transactions.toArray(new Transaction[0]));
            }
        });
    }

    @Override
    public Information getInformation(String identifier) {
        ProductDetails details = productDetailsById.get(identifier);
        if (details == null || details.getOneTimePurchaseOfferDetails() == null) {
            return Information.UNAVAILABLE;
        }
        return new Information(
                details.getTitle(),
                details.getDescription(),
                details.getOneTimePurchaseOfferDetails().getFormattedPrice()
        );
    }

    @Override
    public void onBillingServiceDisconnected() {
        installed = false;
        if (!canScheduleReconnect(disposed, reconnectAttempts) || billingClient == null) {
            Log.w(TAG, "Billing service disconnected; not reconnecting (disposed=" + disposed + ", attempts=" + reconnectAttempts + ")");
            return;
        }
        long delayMs = computeReconnectDelayMs(reconnectAttempts);
        reconnectAttempts++;
        Log.w(TAG, "Billing service disconnected; scheduling reconnect attempt " + reconnectAttempts + " in " + delayMs + "ms");
        mainHandler.postDelayed(() -> {
            if (!disposed && billingClient != null) {
                billingClient.startConnection(AndroidBillingPurchaseManager.this);
            }
        }, delayMs);
    }

    @Override
    public void onBillingSetupFinished(BillingResult billingResult) {
        if (disposed) {
            return;
        }
        if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
            installed = true;
            reconnectAttempts = 0;
            if (autoFetchInformation) {
                prefetchProductDetails();
            }
            if (observer != null) {
                observer.handleInstall();
            }
            return;
        }

        installed = false;
        if (observer != null) {
            observer.handleInstallError(new IllegalStateException("Billing setup failed with code " + billingResult.getResponseCode()));
        }
    }

    @Override
    public void onPurchasesUpdated(BillingResult billingResult, List<Purchase> purchases) {
        if (disposed || observer == null) {
            return;
        }

        int responseCode = billingResult.getResponseCode();
        if (responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
            boolean grantedAny = false;
            boolean sawPending = false;
            for (Purchase purchase : purchases) {
                int state = purchase.getPurchaseState();
                if (shouldGrantEntitlement(state)) {
                    acknowledgeIfNeeded(purchase);
                    for (String productId : purchase.getProducts()) {
                        observer.handlePurchase(toTransaction(productId, purchase));
                        grantedAny = true;
                    }
                } else if (isPendingPurchase(state)) {
                    sawPending = true;
                    Log.i(TAG, "Purchase is pending payment confirmation; withholding entitlement until PURCHASED");
                }
            }
            if (!grantedAny && sawPending) {
                observer.handlePurchaseError(new IllegalStateException(PENDING_PURCHASE_ERROR));
            }
            return;
        }

        if (responseCode == BillingClient.BillingResponseCode.USER_CANCELED) {
            observer.handlePurchaseCanceled();
            return;
        }

        observer.handlePurchaseError(new IllegalStateException("Purchase failed with code " + responseCode));
    }

    private void prefetchProductDetails() {
        if (managerConfig == null || billingClient == null || disposed) {
            return;
        }
        int offerCount = managerConfig.getOfferCount();
        if (offerCount <= 0) {
            return;
        }
        List<QueryProductDetailsParams.Product> products = new ArrayList<>();
        for (int i = 0; i < offerCount; i++) {
            Offer offer = managerConfig.getOffer(i);
            if (offer != null && offer.getIdentifier() != null && !offer.getIdentifier().trim().isEmpty()) {
                products.add(QueryProductDetailsParams.Product.newBuilder()
                        .setProductId(offer.getIdentifier())
                        .setProductType(BillingClient.ProductType.INAPP)
                        .build());
            }
        }
        if (products.isEmpty()) {
            return;
        }
        QueryProductDetailsParams params = QueryProductDetailsParams.newBuilder()
                .setProductList(products)
                .build();
        billingClient.queryProductDetailsAsync(params, (billingResult, queryResult) -> {
            if (disposed || billingResult.getResponseCode() != BillingClient.BillingResponseCode.OK || queryResult == null) {
                return;
            }
            List<ProductDetails> detailsList = queryResult.getProductDetailsList();
            if (detailsList == null) {
                return;
            }
            for (ProductDetails details : detailsList) {
                productDetailsById.put(details.getProductId(), details);
            }
        });
    }

    private Transaction toTransaction(String productId, Purchase purchase) {
        Transaction transaction = new Transaction();
        transaction.setIdentifier(productId);
        transaction.setStoreName(PLAY_STORE_NAME);
        transaction.setOrderId(purchase.getOrderId());
        transaction.setTransactionData(purchase.getOriginalJson());
        transaction.setTransactionDataSignature(purchase.getSignature());
        transaction.setPurchaseTime(new Date(purchase.getPurchaseTime()));
        return transaction;
    }

    private void acknowledgeIfNeeded(Purchase purchase) {
        if (purchase == null || disposed || billingClient == null) {
            return;
        }
        if (!shouldAcknowledge(purchase.getPurchaseState(), purchase.isAcknowledged())) {
            return;
        }
        AcknowledgePurchaseParams acknowledgeParams = AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(purchase.getPurchaseToken())
                .build();
        billingClient.acknowledgePurchase(acknowledgeParams, new AcknowledgePurchaseResponseListener() {
            @Override
            public void onAcknowledgePurchaseResponse(BillingResult billingResult) {
                if (billingResult.getResponseCode() != BillingClient.BillingResponseCode.OK) {
                    Log.w(TAG, "Acknowledge purchase failed with code " + billingResult.getResponseCode()
                            + ": " + billingResult.getDebugMessage());
                }
            }
        });
    }

    static boolean shouldGrantEntitlement(int purchaseState) {
        return purchaseState == Purchase.PurchaseState.PURCHASED;
    }

    static boolean isPendingPurchase(int purchaseState) {
        return purchaseState == Purchase.PurchaseState.PENDING;
    }

    static boolean shouldAcknowledge(int purchaseState, boolean alreadyAcknowledged) {
        return purchaseState == Purchase.PurchaseState.PURCHASED && !alreadyAcknowledged;
    }

    static boolean canScheduleReconnect(boolean isDisposed, int attemptsSoFar) {
        return !isDisposed && attemptsSoFar < MAX_RECONNECT_ATTEMPTS;
    }

    static long computeReconnectDelayMs(int attemptIndex) {
        int clampedAttempt = Math.max(0, Math.min(attemptIndex, 10));
        long delay = INITIAL_RECONNECT_DELAY_MS << clampedAttempt;
        return Math.min(MAX_RECONNECT_DELAY_MS, delay);
    }

    private void notifyPurchaseError(Throwable throwable) {
        if (observer != null) {
            observer.handlePurchaseError(throwable);
        }
    }

    private void notifyRestoreError(Throwable throwable) {
        if (observer != null) {
            observer.handleRestoreError(throwable);
        }
    }
}
