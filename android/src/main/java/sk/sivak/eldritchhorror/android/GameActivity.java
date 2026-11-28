package sk.sivak.eldritchhorror.android;

import android.os.Build;
import android.os.Bundle;
import android.os.Process;
import android.view.View;
import android.view.WindowManager;
import androidx.core.view.DisplayCutoutCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;
import main.java.sk.sivak.eldritchhorror.android.JustRateThisGame;
import sk.sivak.eldritchhorror.core.Game;
import sk.sivak.eldritchhorror.core.constants.LocalTesting;
import sk.sivak.eldritchhorror.core.constants.tracker.AnalyticsTracker;
import sk.sivak.eldritchhorror.core.constants.tracker.GoogleServicesHolder;
import sk.sivak.eldritchhorror.core.view.utils.ViewportLayout;

public class GameActivity extends AndroidApplication {

    /**
     * libGDX keeps a lot of state in static singletons bound to the GL context of the first
     * activity. A second activity instance in the same process (activity re-created by the
     * system, or reopened after back) would render a black screen, so we restart the process.
     */
    private static boolean gameCreatedInProcess;

    private boolean restarting;
    private Game game;
    private AnalyticsTracker analyticsTracker;
    private AndroidBillingPurchaseManager billingPurchaseManager;
    private AndroidAdHandler adHandler;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        // Prevent Log4j auto-property configuration on Android (requires java.beans).
        System.setProperty("log4j.defaultInitOverride", "true");
        super.onCreate(savedInstanceState);
        System.setProperty("ancientterror.appVersion", BuildConfig.VERSION_NAME);
        System.setProperty("ancientterror.appVersionCode", Integer.toString(BuildConfig.VERSION_CODE));
        System.setProperty("ancientterror.buildType", BuildConfig.BUILD_TYPE);

        if (gameCreatedInProcess) {
            restarting = true;
            ProcessRestartActivity.restart(this);
            return;
        }
        gameCreatedInProcess = true;

        LocalTesting.setAllInvestigatorsUnlocked(false);
        LocalTesting.setLocalPurchases(BuildConfig.LOCAL_PURCHASES);
        game = new Game();
        analyticsTracker = new AndroidFirebaseAnalyticsTracker(this);
        game.setAnalyticsTracker(analyticsTracker);

        JustRateThisGame justRateThisGame = new JustRateThisGame(this);
        GoogleServicesHolder.setOpenStoreAction(justRateThisGame::openStore);
        GoogleServicesHolder.setAskLaterAction(justRateThisGame::askLater);
        GoogleServicesHolder.setShouldShowRateDialogSupplier(justRateThisGame::shouldShowRateDialog);

        adHandler = new AndroidAdHandler(this);
        game.setAdHandler(adHandler);
        if (LocalTesting.useLocalPurchases()) {
            game.setPurchaseManager(new sk.sivak.eldritchhorror.core.constants.tracker.DummyPurchaseManager());
        } else {
            billingPurchaseManager = new AndroidBillingPurchaseManager(this);
            game.setPurchaseManager(billingPurchaseManager);
        }

        configureDisplayCutout();

        AndroidApplicationConfiguration config = new AndroidApplicationConfiguration();
        // Volleys of long gunshots overlap; the default 16 streams would cut some of them off.
        config.maxSimultaneousSounds = 32;
        config.useImmersiveMode = true;
        initialize(game, config);
        configureEdgeToEdgeFullscreen();
        adHandler.initialize();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            hideSystemBars();
        }
    }

    private void configureDisplayCutout() {
        WindowManager.LayoutParams attributes = getWindow().getAttributes();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            attributes.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            attributes.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        }
        getWindow().setAttributes(attributes);
    }

    private void configureEdgeToEdgeFullscreen() {
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        hideSystemBars();
        View contentView = findViewById(android.R.id.content);
        View insetsTarget = contentView != null ? contentView : getWindow().getDecorView();
        ViewCompat.setOnApplyWindowInsetsListener(insetsTarget, (view, insets) -> {
            DisplayCutoutCompat cutout = insets.getDisplayCutout();
            if (cutout != null) {
                ViewportLayout.setSystemCutoutInsetsPx(
                        cutout.getSafeInsetLeft(),
                        cutout.getSafeInsetTop(),
                        cutout.getSafeInsetRight(),
                        cutout.getSafeInsetBottom());
            } else {
                ViewportLayout.setSystemCutoutInsetsPx(0, 0, 0, 0);
            }
            return ViewCompat.onApplyWindowInsets(view, insets);
        });
        ViewCompat.requestApplyInsets(insetsTarget);
    }

    private void hideSystemBars() {
        View decorView = getWindow().getDecorView();
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(getWindow(), decorView);
        if (controller != null) {
            controller.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            controller.hide(WindowInsetsCompat.Type.systemBars());
        }
    }

    @Override
    protected void onDestroy() {
        if (adHandler != null) {
            adHandler.dispose();
            adHandler = null;
        }
        if (billingPurchaseManager != null) {
            billingPurchaseManager.dispose();
        }
        super.onDestroy();
        if (!restarting && isFinishing() && !isChangingConfigurations()) {
            // Game.dispose() already ran; end the process so the next launch starts clean.
            Process.killProcess(Process.myPid());
        }
    }
}
