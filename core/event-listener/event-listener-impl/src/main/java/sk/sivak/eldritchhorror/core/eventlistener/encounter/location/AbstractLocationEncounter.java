package sk.sivak.eldritchhorror.core.eventlistener.encounter.location;

import sk.sivak.eldritchhorror.core.constants.location.LocationType;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.encounter.builder.GeneralEncounterTextBuilder;
import sk.sivak.eldritchhorror.core.eventlistener.encounter.builder.LocationEncounterTextBuilder;
import sk.sivak.eldritchhorror.core.eventtype.data.encounter.LocationEncounter;

public abstract class AbstractLocationEncounter {

    private final LocationEncounterTextBuilder locationEncounterTextBuilder;
    private LocationEncounter.LocationEncounterType locationType;

    protected AbstractLocationEncounter(int page, LocationEncounter.LocationEncounterType locationType) {
        locationEncounterTextBuilder = new LocationEncounterTextBuilder(page, locationType);
        this.locationType = locationType;
    }

    protected LocationEncounterTextBuilder getTextBuilder() {
        return locationEncounterTextBuilder;
    }

    public void executeWhole() {
        executeWhole(locationType.getLocationName());
    }

    public void executeWhole(String headerName) {
        String title = (headerName != null && !headerName.isEmpty()) ? headerName : locationType.getLocationName();
        ServicePlatform.get().getService().hold();
        ServicePlatform.get().getEncounterService().showTypewriterPaper(true);
        ServicePlatform.get().getEncounterService().typeHeader(title);
        ServicePlatform.get().getEncounterService().typeFlavor(locationEncounterTextBuilder.withFlavor().build());
        execute();
        ServicePlatform.get().getService().convertToNull();
        ServicePlatform.get().getService().release();
    }

    protected abstract void execute();

    protected void finishAfterFlavor(String flavor) {
        finishAfterFlavor(flavor, () -> {});
    }

    protected void finishAfterFlavor(String flavor, Runnable action) {
        // A selection callback inserts each batch at the queue head. Keep the
        // narration and its acknowledgement together so OK cannot close it first.
        ServicePlatform.get().getService().hold();
        ServicePlatform.get().getEncounterService().typeFlavor(flavor);
        ServicePlatform.get().getEncounterService().displayButtons("OK").subscribe(button -> {
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getEncounterService().finishTypewriterPaper();
            action.run();
            ServicePlatform.get().getService().release();
        });
        ServicePlatform.get().getService().release();
    }


}
