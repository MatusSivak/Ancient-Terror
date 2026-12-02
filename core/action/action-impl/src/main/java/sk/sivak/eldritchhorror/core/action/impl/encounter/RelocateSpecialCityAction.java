package sk.sivak.eldritchhorror.core.action.impl.encounter;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
import rx.Single;
import sk.sivak.eldritchhorror.core.action.Action;
import sk.sivak.eldritchhorror.core.action.ServicePlatform;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;

/**
 * Relocates a resolved Special City's golden circle to a random city that does not currently
 * have one, playing the fade-out / camera-pan / fade-in map animation.
 */
public class RelocateSpecialCityAction implements Action<Object, Void> {

    private static final Logger logger = LogManager.getLogger(RelocateSpecialCityAction.class);

    private final LocationId fromCity;

    public RelocateSpecialCityAction(LocationId fromCity) {
        this.fromCity = fromCity;
    }

    @Override
    public Single<Void> execute() {
        return Single.create(onSub -> {
            LocationId relocatedTo = ServicePlatform.get().getLocationMap().relocateCitySpecialty(fromCity);
            if (relocatedTo == null) {
                onSub.onSuccess(null);
                return;
            }
            logger.info("Relocated special city circle from " + fromCity + " to " + relocatedTo);
            if (ServicePlatform.get().getGameController() == null) {
                onSub.onSuccess(null);
                return;
            }
            ServicePlatform.get().getGameController()
                    .animateSpecialCityRelocation(fromCity, relocatedTo)
                    .subscribe(() -> onSub.onSuccess(null));
        });
    }

    @Override
    public void setInput(Object input) {
    }
}
