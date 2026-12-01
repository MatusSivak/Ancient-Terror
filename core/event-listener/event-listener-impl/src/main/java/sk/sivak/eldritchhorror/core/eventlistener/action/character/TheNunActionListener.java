package sk.sivak.eldritchhorror.core.eventlistener.action.character;

import sk.sivak.eldritchhorror.core.constants.action.ActionButtonData;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.skill.SkillId;
import sk.sivak.eldritchhorror.core.constants.investigator.Stat;
import sk.sivak.eldritchhorror.core.constants.condition.ConditionInfo;
import sk.sivak.eldritchhorror.core.constants.condition.ConditionTrait;
import sk.sivak.eldritchhorror.core.constants.displayasset.HideType;
import sk.sivak.eldritchhorror.core.constants.displayasset.ShowCardRequest;
import sk.sivak.eldritchhorror.core.constants.question.Question;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.action.AbstractActionPhaseAction;
import sk.sivak.eldritchhorror.core.eventlistener.action.AbstractActionPhaseListener;
import sk.sivak.eldritchhorror.core.eventtype.SelectCardData;
import sk.sivak.eldritchhorror.core.model.InvestigatorRead;
import java.util.ArrayList;
import java.util.List;

public class TheNunActionListener extends AbstractActionPhaseListener<TheNunActionListener.CharacterAction> {
    public TheNunActionListener() { name = "Comfort"; }
    @Override protected String getAdditionalInfo() { return null; }
    @Override protected String getGeneralDescription() { return SkillId.THE_NUN_ACTION.getDescriptionKey(); }
    @Override protected CharacterAction createAction() { return new CharacterAction(); }
    @Override protected SkillId getSkillId() { return SkillId.THE_NUN_ACTION; }
    @Override protected boolean isVisible() { return hasActiveInvestigatorSkill(SkillId.THE_NUN_ACTION); }
    @Override protected boolean isDisabled() {
        disabledReason = "No investigator has a Madness Condition or needs Sanity.";
        return eligibleTargets().isEmpty();
    }
    @Override protected boolean isNotRecommended() { return false; }
    @Override protected ActionButtonData.ActionButtonId getActionButtonId() { return ActionButtonData.ActionButtonId.INVESTIGATOR; }
    @Override protected String getTexturePath() { return "investigator/THE_NUN.png"; }
    protected class CharacterAction extends AbstractActionPhaseAction {
        @Override public void execute() {
            InvestigatorId actorId = getInvestigators().getActiveInvestigatorId();
            ServicePlatform.get().getTestService().test(Stat.WILL, 0, Integer.MAX_VALUE)
                    .subscribe(result -> resolveSuccesses(actorId, result.getScore()));
        }
    }
    private boolean hasMadness(InvestigatorId id) {
        return ServicePlatform.get().getConditionsDeck().hasTrait(id, ConditionTrait.MADNESS);
    }
    private boolean canRecoverSanity(InvestigatorRead investigator) {
        return investigator.getCurrentSanity() < investigator.getInfo().getMaxSanity();
    }
    private List<InvestigatorRead> eligibleTargets() {
        List<InvestigatorRead> result = new ArrayList<>();
        for (InvestigatorRead investigator : getInvestigators().getOnBoardInvestigators()) {
            if (hasMadness(investigator.getInfo().getInvestigatorId()) || canRecoverSanity(investigator)) {
                result.add(investigator);
            }
        }
        return result;
    }
    private void resolveSuccesses(InvestigatorId actorId, int remaining) {
        List<InvestigatorRead> targets = eligibleTargets();
        if (remaining <= 0 || targets.isEmpty()) {
            ServicePlatform.get().getService().convertToNull();
            return;
        }
        Question<InvestigatorId> question = new Question<>();
        question.setTitle("Discard Madness or recover 1 Sanity (" + remaining + " remaining)");
        List<Question.Option<InvestigatorId>> options = new ArrayList<>();
        for (InvestigatorRead investigator : targets) {
            options.add(new Question.Option<>(investigator.getInfo().getInvestigatorName(), investigator.getInfo().getInvestigatorId()));
        }
        options.add(new Question.Option<>("Done", null));
        question.setOptions(options);
        ServicePlatform.get().getGameService().ask(question).subscribe(answer -> {
            InvestigatorId owner = answer.getResponseData();
            if (owner == null) { ServicePlatform.get().getService().convertToNull(); return; }
            InvestigatorRead target = getInvestigators().getInvestigator(owner);
            boolean madness = hasMadness(owner);
            boolean sanity = canRecoverSanity(target);
            if (madness && sanity) {
                Question<Boolean> choice = new Question<>();
                choice.setTitle(target.getInfo().getInvestigatorName() + ": Discard Madness or recover 1 Sanity?");
                choice.setPortraitBeforeTitle(actorId);
                choice.setOptions(java.util.Arrays.asList(
                        new Question.Option<>("Discard Madness", true, 0x008000ff),
                        new Question.Option<>("Recover 1 Sanity", false, 0x004080ff)
                ));
                ServicePlatform.get().getGameService().ask(choice).subscribe(c -> {
                    if (Boolean.TRUE.equals(c.getResponseData())) {
                        discardOneMadness(actorId, owner, remaining);
                    } else {
                        recoverOneSanity(actorId, owner, remaining);
                    }
                });
            } else if (madness) {
                discardOneMadness(actorId, owner, remaining);
            } else {
                recoverOneSanity(actorId, owner, remaining);
            }
        });
    }
    private void recoverOneSanity(InvestigatorId actorId, InvestigatorId targetId, int remaining) {
        ServicePlatform.get().getService().hold();
        if (targetId != actorId) {
            ServicePlatform.get().getInvestigatorService().changeActiveInvestigator(targetId);
            ServicePlatform.get().getInvestigatorService().showActiveInvestigator(false);
        }
        ServicePlatform.get().getTokenService().gainSanity(1);
        if (targetId != actorId) {
            ServicePlatform.get().getInvestigatorService().changeActiveInvestigator(actorId);
            ServicePlatform.get().getInvestigatorService().showActiveInvestigator(false);
        }
        ServicePlatform.get().getService().addEventCommand(in -> { resolveSuccesses(actorId, remaining - 1); });
        ServicePlatform.get().getService().convertToNull();
        ServicePlatform.get().getService().release();
    }
    private void discardOneMadness(InvestigatorId actorId, InvestigatorId owner, int remaining) {
        SelectCardData select = new SelectCardData();
        String ownerName = getInvestigators().getInvestigator(owner).getInfo().getInvestigatorName();
        select.setTitleText(ownerName + ": Choose a Madness Condition to discard");
        select.setHideText("Show Madness Conditions");
        select.setAvailableCards(ServicePlatform.get().getConditionsDeck().getCondition(owner, ConditionTrait.MADNESS));
        ServicePlatform.get().getCardService().selectSingleCard(select).subscribe(card -> {
            if (card == null) { ServicePlatform.get().getService().convertToNull(); return; }
            ShowCardRequest request = new ShowCardRequest();
            request.setConditionInfo((ConditionInfo) card);
            request.setTitle(ownerName + ": Discard " + card.getName());
            request.setPortraitBeforeTitle(owner);
            request.setHideType(HideType.DISCARD_ALWAYS);
            ServicePlatform.get().getGameService().showCard(request).subscribe(response -> {
                ServicePlatform.get().getService().hold();
                ServicePlatform.get().getService().discardConditionFromInvestigator(owner, (ConditionInfo) card);
                ServicePlatform.get().getService().addEventCommand(in -> { resolveSuccesses(actorId, remaining - 1); });
                ServicePlatform.get().getService().convertToNull();
                ServicePlatform.get().getService().release();
            });
        });
    }
}

