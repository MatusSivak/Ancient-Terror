package sk.sivak.eldritchhorror.core.action.impl.doomomen;

import rx.Completable;
import rx.SingleSubscriber;
import sk.sivak.eldritchhorror.core.action.AbstractHookableAction;
import sk.sivak.eldritchhorror.core.action.ServicePlatform;
import sk.sivak.eldritchhorror.core.constants.tracker.AnalyticsCategory;
import sk.sivak.eldritchhorror.core.constants.tracker.GoogleServicesHolder;
import sk.sivak.eldritchhorror.core.eventtype.BeforeAfterEvent;
import sk.sivak.eldritchhorror.core.constants.ancientone.AncientOneId;
import sk.sivak.eldritchhorror.core.constants.ancientone.AncientOneInfo;
import sk.sivak.eldritchhorror.core.model.BackgroundModelRead.BackgroundDataRead;

import static sk.sivak.eldritchhorror.core.constants.ViewProperties.VIEWPORT_HEIGHT;
import static sk.sivak.eldritchhorror.core.constants.ViewProperties.VIEWPORT_WIDTH;

public class AdvanceDoomAction extends AbstractHookableAction<Integer, Void> {

    public AdvanceDoomAction() {
        super(BeforeAfterEvent.ADVANCE_DOOM);
    }

    @Override
    protected void onExecute(SingleSubscriber<? super Void> ss) {
        if (input == null || input <= 0) {
            // e.g. "Doom advances for each Orb" with no Orbs: nothing to show.
            ss.onSuccess(null);
            return;
        }
        int previousDoom = ServicePlatform.get().getDoomTrack().getCurrentDoom();
        AncientOneInfo ancient = ServicePlatform.get().getModel().getAncientOne().getAncientOneInfo();
        if (ancient.getAncientOneId() == AncientOneId.YIG && ancient.isAwaken()) {
            // Awakened Yig counts from -8 toward midnight, clamping at zero.
            int steps = Math.min(input, Math.max(0, -previousDoom));
            for (int i = 0; i < steps; i++) ServicePlatform.get().getDoomTrack().retreatDoom();
            int remaining = -ServicePlatform.get().getDoomTrack().getCurrentDoom();
            runOnWorldMap(ServicePlatform.get().getDoomOmenController().advanceDoom(remaining, -steps), ss);
            return;
        }
        int steps = 0;
        for (int i = 0; i < input; i++) {
            int after = ServicePlatform.get().getDoomTrack().advanceDoom();
            steps++;
            if (after <= 0) {
                break;
            }
        }
        int currentDoom = ServicePlatform.get().getDoomTrack().getCurrentDoom();
        int displayDoom = Math.max(0, currentDoom);
        runOnWorldMap(ServicePlatform.get().getDoomOmenController().advanceDoom(displayDoom, -steps), ss);
    }

    /**
     * Ensures the world map is visible before running the doom meteor animation whenever a custom
     * or encounter background (e.g. Mythos phase backdrop) is covering it, restoring it afterward.
     */
    private void runOnWorldMap(Completable advanceAnimation, SingleSubscriber<? super Void> ss) {
        sk.sivak.eldritchhorror.core.model.BackgroundModelWrite backgroundModel =
                ServicePlatform.get().getModel().getBackgroundModel();
        BackgroundDataRead previous = backgroundModel != null ? backgroundModel.getCurrentBackground() : null;
        if (previous == null || previous.getBackgroundType() == null || ServicePlatform.get().getGameController() == null) {
            advanceAnimation.subscribe(() -> ss.onSuccess(null));
            return;
        }
        backgroundModel.setCurrentBackground(null);
        ServicePlatform.get().getDoomOmenController().prepareDoomDarkening();
        ServicePlatform.get().getGameController().showWorldBackground()
                .andThen(advanceAnimation)
                .subscribe(() -> {
                    restoreBackground(previous);
                    ss.onSuccess(null);
                });
    }

    private void restoreBackground(BackgroundDataRead previous) {
        ServicePlatform.get().getModel().getBackgroundModel().setCurrentBackground(previous);
        if (previous.getBackgroundType() == sk.sivak.eldritchhorror.core.model.BackgroundModelRead.BackgroundType.CUSTOM
                && previous.getAdditionalData() instanceof String) {
            ServicePlatform.get().getGameController().showCustomBackground((String) previous.getAdditionalData()).subscribe();
        }
    }
}
