package sk.sivak.eldritchhorror.core.eventlistener.action.character;

import sk.sivak.eldritchhorror.core.constants.action.ActionButtonData;
import sk.sivak.eldritchhorror.core.constants.condition.ConditionInfo;
import sk.sivak.eldritchhorror.core.constants.condition.ConditionTrait;
import sk.sivak.eldritchhorror.core.constants.displayasset.HideType;
import sk.sivak.eldritchhorror.core.constants.displayasset.ShowCardRequest;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.investigator.Stat;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.constants.location.LocationInfo;
import sk.sivak.eldritchhorror.core.constants.question.Question;
import sk.sivak.eldritchhorror.core.constants.skill.SkillId;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.action.AbstractActionPhaseAction;
import sk.sivak.eldritchhorror.core.eventlistener.action.AbstractActionPhaseListener;
import sk.sivak.eldritchhorror.core.eventtype.SelectCardData;
import sk.sivak.eldritchhorror.core.model.InvestigatorRead;

import java.util.ArrayList;
import java.util.List;

public class TheDoctorActionListener extends AbstractActionPhaseListener<TheDoctorActionListener.CharacterAction> {

    public TheDoctorActionListener() {
        name = "Surgery";
    }

    @Override
    protected String getAdditionalInfo() {
        return null;
    }

    @Override
    protected String getGeneralDescription() {
        return SkillId.THE_DOCTOR_ACTION.getDescriptionKey();
    }

    @Override
    protected CharacterAction createAction() {
        return new CharacterAction();
    }

    @Override
    protected SkillId getSkillId() {
        return SkillId.THE_DOCTOR_ACTION;
    }

    @Override
    protected boolean isVisible() {
        return hasActiveInvestigatorSkill(SkillId.THE_DOCTOR_ACTION);
    }

    @Override
    protected boolean isDisabled() {
        disabledReason = "No investigator on your space or an adjacent space needs treatment.";
        return buildTreatmentOptions().isEmpty();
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
        return SkillId.THE_DOCTOR_ACTION.getPicturePath();
    }

    protected class CharacterAction extends AbstractActionPhaseAction {
        @Override
        public void execute() {
            InvestigatorId actorId = getInvestigators().getActiveInvestigatorId();
            ServicePlatform.get().getTestService().test(Stat.LORE, 0, Integer.MAX_VALUE)
                    .subscribe(result -> treat(actorId, result.getScore()));
        }
    }

    private List<Question.Option<TreatmentChoice>> buildTreatmentOptions() {
        List<Question.Option<TreatmentChoice>> options = new ArrayList<>();
        InvestigatorRead active = getActiveInvestigator();
        if (active == null || active.getCurrentLocationId() == null) {
            return options;
        }
        LocationId locationId = active.getCurrentLocationId();
        java.util.Set<LocationId> reachable = new java.util.HashSet<>();
        reachable.add(locationId);
        LocationInfo locationInfo = ServicePlatform.get().getLocationMap().getLocationInfo(locationId);
        if (locationInfo != null && locationInfo.getConnections() != null) {
            for (LocationInfo.Connection connection : locationInfo.getConnections()) {
                reachable.add(connection.getLocationId());
            }
        }
        for (InvestigatorRead investigator : getInvestigators().getOnBoardInvestigators()) {
            if (!reachable.contains(investigator.getCurrentLocationId())) {
                continue;
            }
            InvestigatorId id = investigator.getInfo().getInvestigatorId();
            String invName = investigator.getInfo().getInvestigatorName();
            if (investigator.getCurrentHealth() < investigator.getInfo().getMaxHealth()) {
                options.add(new Question.Option<>(invName + " (+1 Health)", new TreatmentChoice(id, false)));
            }
            if (ServicePlatform.get().getConditionsDeck().hasTrait(id, ConditionTrait.INJURY)) {
                options.add(new Question.Option<>(invName + " (Discard Injury)", new TreatmentChoice(id, true)));
            }
        }
        return options;
    }

    private void treat(InvestigatorId actorId, int remaining) {
        List<Question.Option<TreatmentChoice>> options = buildTreatmentOptions();
        if (remaining <= 0 || options.isEmpty()) {
            ServicePlatform.get().getService().convertToNull();
            return;
        }
        Question<TreatmentChoice> question = new Question<>();
        question.setTitle("Treat an investigator (" + remaining + " remaining)");
        question.setPortraitBeforeTitle(actorId);
        options.add(new Question.Option<>("Done", null));
        question.setOptions(options);
        ServicePlatform.get().getGameService().ask(question).subscribe(answer -> {
            TreatmentChoice choice = answer.getResponseData();
            if (choice == null) {
                ServicePlatform.get().getService().convertToNull();
                return;
            }
            if (choice.discardInjury) {
                discardInjury(actorId, choice.targetId, remaining);
            } else {
                healHealth(actorId, choice.targetId, remaining);
            }
        });
    }

    private void healHealth(InvestigatorId actorId, InvestigatorId targetId, int remaining) {
        ServicePlatform.get().getService().hold();
        if (targetId != actorId) {
            ServicePlatform.get().getInvestigatorService().changeActiveInvestigator(targetId);
            ServicePlatform.get().getInvestigatorService().showActiveInvestigator(false);
        }
        ServicePlatform.get().getTokenService().gainHealth(1);
        if (targetId != actorId) {
            ServicePlatform.get().getInvestigatorService().changeActiveInvestigator(actorId);
            ServicePlatform.get().getInvestigatorService().showActiveInvestigator(false);
        }
        ServicePlatform.get().getService().addEventCommand(in -> { treat(actorId, remaining - 1); });
        ServicePlatform.get().getService().convertToNull();
        ServicePlatform.get().getService().release();
    }

    private void discardInjury(InvestigatorId actorId, InvestigatorId targetId, int remaining) {
        SelectCardData select = new SelectCardData();
        String targetName = getInvestigators().getInvestigator(targetId).getInfo().getInvestigatorName();
        select.setTitleText(targetName + ": Choose an Injury Condition to discard");
        select.setHideText("Show Injury Conditions");
        select.setAvailableCards(ServicePlatform.get().getConditionsDeck().getCondition(targetId, ConditionTrait.INJURY));
        ServicePlatform.get().getCardService().selectSingleCard(select).subscribe(card -> {
            if (card == null) {
                ServicePlatform.get().getService().convertToNull();
                return;
            }
            ShowCardRequest request = new ShowCardRequest();
            request.setConditionInfo((ConditionInfo) card);
            request.setTitle(targetName + ": Discard " + card.getName());
            request.setPortraitBeforeTitle(targetId);
            request.setHideType(HideType.DISCARD_ALWAYS);
            ServicePlatform.get().getGameService().showCard(request).subscribe(response -> {
                ServicePlatform.get().getService().hold();
                ServicePlatform.get().getService().discardConditionFromInvestigator(targetId, (ConditionInfo) card);
                ServicePlatform.get().getService().addEventCommand(in -> { treat(actorId, remaining - 1); });
                ServicePlatform.get().getService().convertToNull();
                ServicePlatform.get().getService().release();
            });
        });
    }

    private static final class TreatmentChoice {
        private final InvestigatorId targetId;
        private final boolean discardInjury;

        private TreatmentChoice(InvestigatorId targetId, boolean discardInjury) {
            this.targetId = targetId;
            this.discardInjury = discardInjury;
        }
    }
}
