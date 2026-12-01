package sk.sivak.eldritchhorror.core.eventlistener.action.character;

import sk.sivak.eldritchhorror.core.constants.action.ActionButtonData;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.constants.location.LocationInfo;
import sk.sivak.eldritchhorror.core.constants.location.LocationType;
import sk.sivak.eldritchhorror.core.constants.skill.SkillId;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.action.AbstractActionPhaseAction;
import sk.sivak.eldritchhorror.core.eventlistener.action.AbstractActionPhaseListener;
import sk.sivak.eldritchhorror.core.eventtype.data.basic.SelectLocationData;
import sk.sivak.eldritchhorror.core.model.InvestigatorRead;
import sk.sivak.eldritchhorror.core.model.LocationMapRead;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;

public class TheAviatorActionListener extends AbstractActionPhaseListener<TheAviatorActionListener.CharacterAction> {

    public TheAviatorActionListener() {
        name = "Fly Charter";
    }

    @Override
    protected String getAdditionalInfo() {
        return null;
    }

    @Override
    protected String getGeneralDescription() {
        return SkillId.THE_AVIATOR_ACTION.getDescriptionKey();
    }

    @Override
    protected CharacterAction createAction() {
        return new CharacterAction();
    }

    @Override
    protected SkillId getSkillId() {
        return SkillId.THE_AVIATOR_ACTION;
    }

    @Override
    protected boolean isVisible() {
        return hasActiveInvestigatorSkill(SkillId.THE_AVIATOR_ACTION);
    }

    @Override
    protected boolean isDisabled() {
        disabledReason = "No City or Sea space within 2 spaces.";
        return reachableCities().isEmpty();
    }

    @Override
    protected boolean isNotRecommended() {
        return false;
    }

    @Override
    protected ActionButtonData.ActionButtonId getActionButtonId() {
        return ActionButtonData.ActionButtonId.INVESTIGATOR;
    }

    @Override
    protected String getTexturePath() {
        return SkillId.THE_AVIATOR_ACTION.getPicturePath();
    }

    private List<LocationId> reachableCities() {
        List<LocationId> cities = new ArrayList<>();
        InvestigatorRead active = getActiveInvestigator();
        if (active == null || active.getCurrentLocationId() == null) {
            return cities;
        }
        LocationMapRead map = ServicePlatform.get().getLocationMap();
        LocationId start = active.getCurrentLocationId();
        Map<LocationId, Integer> distance = new HashMap<>();
        Queue<LocationId> queue = new ArrayDeque<>();
        distance.put(start, 0);
        queue.add(start);
        while (!queue.isEmpty()) {
            LocationId current = queue.poll();
            int depth = distance.get(current);
            if (depth >= 2) {
                continue;
            }
            LocationInfo info = map.getLocationInfo(current);
            if (info == null || info.getConnections() == null) {
                continue;
            }
            for (LocationInfo.Connection connection : info.getConnections()) {
                LocationId neighbor = connection.getLocationId();
                if (!distance.containsKey(neighbor)) {
                    distance.put(neighbor, depth + 1);
                    queue.add(neighbor);
                    LocationInfo neighborInfo = map.getLocationInfo(neighbor);
                    if (neighborInfo != null && (neighborInfo.getLocationType() == LocationType.CITY
                            || neighborInfo.getLocationType() == LocationType.SEA)) {
                        cities.add(neighbor);
                    }
                }
            }
        }
        return cities;
    }

    protected class CharacterAction extends AbstractActionPhaseAction {
        @Override
        public void execute() {
            List<LocationId> cities = reachableCities();
            if (cities.isEmpty()) {
                ServicePlatform.get().getService().convertToNull();
                return;
            }
            InvestigatorId activeId = getInvestigators().getActiveInvestigatorId();
            SelectLocationData selectLocationData = new SelectLocationData(cities);
            ServicePlatform.get().getGameService().selectLocation(selectLocationData).subscribe(destination -> {
                ServicePlatform.get().getService().hold();
                ServicePlatform.get().getInvestigatorService().removeInvestigatorFromPlace(activeId);
                ServicePlatform.get().getInvestigatorService().spawnInvestigator(activeId, destination);
                ServicePlatform.get().getService().convertToNull();
                ServicePlatform.get().getService().release();
            });
        }
    }
}
