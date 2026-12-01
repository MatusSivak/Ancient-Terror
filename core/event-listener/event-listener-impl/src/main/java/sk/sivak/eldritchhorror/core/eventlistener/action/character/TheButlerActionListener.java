package sk.sivak.eldritchhorror.core.eventlistener.action.character;

import sk.sivak.eldritchhorror.core.constants.action.ActionButtonData;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.constants.location.LocationInfo;
import sk.sivak.eldritchhorror.core.constants.skill.SkillId;
import sk.sivak.eldritchhorror.core.eventlistener.EventListenerImpl;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.action.AbstractActionPhaseAction;
import sk.sivak.eldritchhorror.core.eventlistener.action.AbstractActionPhaseListener;
import sk.sivak.eldritchhorror.core.eventtype.BeforeAfterEvent;
import sk.sivak.eldritchhorror.core.model.InvestigatorRead;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class TheButlerActionListener extends AbstractActionPhaseListener<TheButlerActionListener.CharacterAction> {
    public TheButlerActionListener() { name = "Assist"; }
    @Override protected String getAdditionalInfo() { return null; }
    @Override protected String getGeneralDescription() { return SkillId.THE_BUTLER_ACTION.getDescriptionKey(); }
    @Override protected CharacterAction createAction() { return new CharacterAction(); }
    @Override protected SkillId getSkillId() { return SkillId.THE_BUTLER_ACTION; }
    @Override protected boolean isVisible() { return hasActiveInvestigatorSkill(SkillId.THE_BUTLER_ACTION); }

    private Set<LocationId> tradeableLocations() {
        Set<LocationId> locations = new HashSet<>();
        LocationId current = getActiveInvestigator().getCurrentLocationId();
        if (current == null) {
            return locations;
        }
        locations.add(current);
        LocationInfo info = ServicePlatform.get().getLocationMap().getLocationInfo(current);
        if (info != null && info.getConnections() != null) {
            for (LocationInfo.Connection connection : info.getConnections()) {
                locations.add(connection.getLocationId());
            }
        }
        return locations;
    }

    @Override protected boolean isDisabled() {
        if (hasTraded()) {
            disabledReason = "You already performed a Trade action this round.";
            return true;
        }
        InvestigatorId actorId = getInvestigators().getActiveInvestigatorId();
        Set<LocationId> locations = tradeableLocations();
        for (InvestigatorRead other : getInvestigators().getOnBoardInvestigators()) {
            if (other.getInfo().getInvestigatorId() != actorId
                    && locations.contains(other.getCurrentLocationId())) return false;
        }
        disabledReason = "No other investigator on your space or an adjacent space.";
        return true;
    }
    @Override protected boolean isNotRecommended() { return false; }
    public static boolean hasTraded() {
        InvestigatorId activeId = ServicePlatform.get().getInvestigators().getActiveInvestigatorId();
        for (sk.sivak.eldritchhorror.core.constants.action.ActionPhaseAction performed :
                ServicePlatform.get().getPerformedActions().getPerformedActions(activeId)) {
            if (performed instanceof TheButlerActionListener.CharacterAction
                    || performed.getActionButtonData().getActionButtonId() == ActionButtonData.ActionButtonId.TRADE) return true;
        }
        return false;
    }
    @Override protected ActionButtonData.ActionButtonId getActionButtonId() { return ActionButtonData.ActionButtonId.INVESTIGATOR; }
    @Override protected String getTexturePath() { return "investigator/THE_BUTLER.png"; }
    protected class CharacterAction extends AbstractActionPhaseAction {
        @Override public void execute() {
            InvestigatorId actorId = getInvestigators().getActiveInvestigatorId();
            Set<LocationId> locations = tradeableLocations();
            EventListenerImpl<List> expandPartners = new EventListenerImpl<List>() {
                @Override public Class<List> getDataClass() { return List.class; }
                @Override @SuppressWarnings("unchecked") public void onNotify(List partners) {
                    ServicePlatform.get().getEventQueue().unregisterListener(this);
                    for (InvestigatorRead other : getInvestigators().getOnBoardInvestigators()) {
                        InvestigatorId id = other.getInfo().getInvestigatorId();
                        if (id != actorId && locations.contains(other.getCurrentLocationId()) && !partners.contains(id)) {
                            partners.add(id);
                        }
                    }
                }
            };
            ServicePlatform.get().getEventQueue().addAfterEventListener(expandPartners, BeforeAfterEvent.FIND_INVESTIGATORS_FOR_TRADE);
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getBasicActionService().trade();
            ServicePlatform.get().getBasicActionService().addFreeAction();
            ServicePlatform.get().getGameService().justPerformAction();
            ServicePlatform.get().getService().release();
        }
    }

}

