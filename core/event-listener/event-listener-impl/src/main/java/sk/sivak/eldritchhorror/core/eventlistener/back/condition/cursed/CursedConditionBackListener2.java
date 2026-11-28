package sk.sivak.eldritchhorror.core.eventlistener.back.condition.cursed;

import java8.features.function.Predicate;
import sk.sivak.eldritchhorror.core.constants.condition.ConditionInfo;
import sk.sivak.eldritchhorror.core.constants.location.FindNearestData;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.constants.location.LocationInfo;
import sk.sivak.eldritchhorror.core.constants.monster.epic.EpicMonsterId;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.typewriter.TypewriterUtils;
import sk.sivak.eldritchhorror.core.eventtype.data.SpawnMonsterData;

public class CursedConditionBackListener2 extends AbstractCursedConditionBackListener {

    public CursedConditionBackListener2(ConditionInfo conditionInfo) {
        super(conditionInfo);
    }

    @Override
    protected void execute() {

        TypewriterUtils.confirmInfos("[#BAD]Spawn the Doppelganger Epic Monster\non the nearest Gate[]").subscribe(() -> {
            if (ServicePlatform.get().getGateStackRead().getSpawnedGatesLocations().isEmpty()) {
                ServicePlatform.get().getService().hold();
                ServicePlatform.get().getEncounterService().typeFlavor("The glass fractures into a web of frost, yet no breach in the world stands open for the thing behind the pane. Its mocking grin fades back into the rain.");
                TypewriterUtils.confirmInfos("There are no spawned Gates.").subscribe(() -> {
                    ServicePlatform.get().getEncounterService().finishTypewriterPaper();
                });
                ServicePlatform.get().getService().release();
                return;
            }

            if (!ServicePlatform.get().getMonsterCup().isEpicMonsterPresent(EpicMonsterId.DOPPELGANGER)) {
                ServicePlatform.get().getService().hold();
                ServicePlatform.get().getEncounterService().typeFlavor("The dark pane stares back empty; your double already walks the waking streets somewhere out beyond the fog.");
                TypewriterUtils.confirmInfos("Doppelganger already spawned.").subscribe(() -> {
                    ServicePlatform.get().getEncounterService().finishTypewriterPaper();
                });
                ServicePlatform.get().getService().release();
                return;
            }

            LocationId currentLocationId = ServicePlatform.get().getInvestigators().getActiveInvestigator().getCurrentLocationId();
            Predicate<LocationInfo> isGateAtThisLocationPredicate = locationInfo -> ServicePlatform.get().getGateStackRead().isGateAtLocation(locationInfo.getLocationId());
            FindNearestData nearestGate = ServicePlatform.get().getLocationMap().findNearest(currentLocationId, isGateAtThisLocationPredicate);


            if (nearestGate.getLocationId() == currentLocationId) {
                ServicePlatform.get().getService().hold();
                ServicePlatform.get().getEncounterService().hideTypewriterPaper();
                spawnDoppelganger(nearestGate);
                ServicePlatform.get().getEncounterService().showTypewriterPaper(false);
                ServicePlatform.get().getEncounterService().typeFlavor("Your double steps straight out of the threshold at your heels, seizing your collar with ice-cold hands. In a flash of silvered light, it claims your coat, your name, and your place in the world.");
                TypewriterUtils.confirmInfos("[#BAD]You are Devoured[]").subscribe(() -> {
                    ServicePlatform.get().getService().hold();
                    ServicePlatform.get().getEncounterService().finishTypewriterPaper();
                    ServicePlatform.get().getInvestigatorService().devourInvestigator(getActiveInvestigatorId());
                    ServicePlatform.get().getService().release();
                });
                ServicePlatform.get().getService().release();
            } else {
                ServicePlatform.get().getService().hold();
                ServicePlatform.get().getEncounterService().finishTypewriterPaper();
                spawnDoppelganger(nearestGate);
                ServicePlatform.get().getService().moveCameraToLocation(currentLocationId);
                ServicePlatform.get().getService().release();
            }
        });
    }

    private void spawnDoppelganger(FindNearestData nearestGate) {
        SpawnMonsterData spawnMonsterData = new SpawnMonsterData();
        spawnMonsterData.setLocationId(nearestGate.getLocationId());
        spawnMonsterData.setMonsterId(EpicMonsterId.DOPPELGANGER);
        ServicePlatform.get().getGameService().spawnMonster(spawnMonsterData);
    }
}
