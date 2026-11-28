package sk.sivak.eldritchhorror.core.action.impl.doomomen;

import rx.SingleSubscriber;
import sk.sivak.eldritchhorror.core.action.AbstractHookableAction;
import sk.sivak.eldritchhorror.core.action.ServicePlatform;
import sk.sivak.eldritchhorror.core.constants.tracker.AnalyticsCategory;
import sk.sivak.eldritchhorror.core.constants.tracker.GoogleServicesHolder;
import sk.sivak.eldritchhorror.core.eventtype.BeforeAfterEvent;
import sk.sivak.eldritchhorror.core.constants.ancientone.AncientOneId;
import sk.sivak.eldritchhorror.core.constants.ancientone.AncientOneInfo;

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
            ServicePlatform.get().getDoomOmenController().advanceDoom(remaining, -steps)
                    .subscribe(() -> ss.onSuccess(null));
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

        if (currentDoom <= 0) {
            ServicePlatform.get().getDoomOmenController().advanceDoom(0, -steps)
                    .subscribe(() -> ss.onSuccess(null));
        } else {
            ServicePlatform.get().getDoomOmenController().advanceDoom(currentDoom, -steps)
                    .subscribe(() -> ss.onSuccess(null));
        }
    }
}
