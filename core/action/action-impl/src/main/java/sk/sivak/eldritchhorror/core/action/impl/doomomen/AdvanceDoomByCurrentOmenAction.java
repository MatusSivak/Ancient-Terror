package sk.sivak.eldritchhorror.core.action.impl.doomomen;

import rx.SingleSubscriber;
import sk.sivak.eldritchhorror.core.action.AbstractHookableAction;
import sk.sivak.eldritchhorror.core.action.ServicePlatform;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.constants.omen.OmenColor;
import sk.sivak.eldritchhorror.core.constants.omen.OmenInfo;
import sk.sivak.eldritchhorror.core.eventtype.BeforeAfterEvent;

import java.util.List;

public class AdvanceDoomByCurrentOmenAction extends AbstractHookableAction<OmenInfo, Void> {

    public AdvanceDoomByCurrentOmenAction() {
        super(BeforeAfterEvent.ADVANCE_DOOM_BY_CURRENT_OMEN);
    }

    @Override
    protected void onExecute(SingleSubscriber<? super Void> ss) {
        OmenColor omenColor = input.getOmenColor();
        List<LocationId> gatesRepresentingCurrentOmen = ServicePlatform.get().getGateStack()
                .getSpawnedGates(omenColor.toGateColor());
        if (gatesRepresentingCurrentOmen.isEmpty()) {
            ss.onSuccess(null);
            return;
        }
        ServicePlatform.get().getService().hold();
        ServicePlatform.get().getService().addEventCommand(in -> {
            ServicePlatform.get().getDoomOmenController().highlightMatchingGatesOnNextDoom();
        });
        ServicePlatform.get().getDoomOmenService().advanceDoom(gatesRepresentingCurrentOmen.size());
        ServicePlatform.get().getService().convertTo(Void.class, () -> null);
        ServicePlatform.get().getService().release();
        ss.onSuccess(null);
    }
}
