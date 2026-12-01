package sk.sivak.eldritchhorror.core.eventlistener.action.character;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
import sk.sivak.eldritchhorror.core.constants.action.ActionButtonData;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.question.Question;
import sk.sivak.eldritchhorror.core.constants.skill.SkillId;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.action.AbstractActionPhaseAction;
import sk.sivak.eldritchhorror.core.eventlistener.action.AbstractActionPhaseListener;
import sk.sivak.eldritchhorror.core.eventtype.data.investigator.InvestigatorRestriction;
import sk.sivak.eldritchhorror.core.model.InvestigatorRead;

/**
 * @author msivak
 */
public class ThePoliticianActionListener extends AbstractActionPhaseListener<ThePoliticianActionListener.ThePoliticianAction> {

    private static final Logger logger = LogManager.getLogger(ThePoliticianActionListener.class);

    public ThePoliticianActionListener() {
        name = "Transfer\nAction";
    }

    @Override
    protected String getAdditionalInfo() {
        return null;
    }

    @Override
    protected String getGeneralDescription() {
        return SkillId.THE_POLITICIAN_ACTION.getDescriptionKey();
    }

    @Override
    protected ThePoliticianActionListener.ThePoliticianAction createAction() {
        return new ThePoliticianActionListener.ThePoliticianAction();
    }

    @Override
    protected ActionButtonData.ActionButtonId getActionButtonId() {
        return ActionButtonData.ActionButtonId.INVESTIGATOR;
    }

    @Override
    protected String getTexturePath() {
        return "investigator/THE_POLITICIAN.png";
    }

    @Override
    protected float getScaleDownPercentage() {
        return 0.75f;
    }

    @Override
    protected SkillId getSkillId() { return SkillId.THE_POLITICIAN_ACTION; }
    @Override protected boolean isVisible() {
        return hasActiveInvestigatorSkill(SkillId.THE_POLITICIAN_ACTION);
    }

    @Override
    protected boolean isDisabled() {
        InvestigatorId actorId = getInvestigators().getActiveInvestigatorId();
        int delayedCount = 0;
        for (InvestigatorRead investigator : ServicePlatform.get().getInvestigators().getOnBoardInvestigators()) {
            if (investigator.getInfo().getInvestigatorId() == actorId) {
                continue;
            }
            if (investigator.isDelayed()) {
                delayedCount++;
            }
        }
        if (delayedCount == ServicePlatform.get().getInvestigators().getOnBoardInvestigators().size()-1) {
            disabledReason = "Can't select anyone.";
            return true;
        }
        if (ServicePlatform.get().getInvestigators().getOnBoardInvestigators().size() == 1) {
            disabledReason = "There are no other investigators.";
            return true;
        } else {
            return false;
        }
    }

    @Override
    protected boolean isNotRecommended() {
        return false;
    }

    protected class ThePoliticianAction extends AbstractActionPhaseAction {

        @Override
        public void execute() {
            logger.info("Executing politician action...");
            InvestigatorId actorId = getInvestigators().getActiveInvestigatorId();
            InvestigatorRestriction investigatorRestriction = new InvestigatorRestriction(false);
            investigatorRestriction.addDisabledInvestigator(actorId);
            ServicePlatform.get().getInvestigatorService().selectInvestigator(investigatorRestriction)
                    .subscribe(targetId -> onSelect(targetId, actorId));

        }

        private void onSelect(InvestigatorId investigatorId, InvestigatorId actorId) {
            InvestigatorRead target = ServicePlatform.get().getInvestigators().getInvestigator(investigatorId);
            boolean canRecoverSanity = target != null && target.getCurrentSanity() < target.getInfo().getMaxSanity();
            if (!canRecoverSanity) {
                grantExtraAction(investigatorId, actorId);
                return;
            }
            Question<Boolean> question = new Question<>();
            question.setTitle("Grant 1 extra action or recover 1 Sanity?");
            question.setPortraitBeforeTitle(actorId);
            question.setOptions(java.util.Arrays.asList(
                    new Question.Option<>("Extra Action", true, 0x008000ff),
                    new Question.Option<>("Recover 1 Sanity", false, 0x004080ff)
            ));
            ServicePlatform.get().getGameService().ask(question).subscribe(answer -> {
                if (Boolean.TRUE.equals(answer.getResponseData())) {
                    grantExtraAction(investigatorId, actorId);
                } else {
                    grantRecoverSanity(investigatorId, actorId);
                }
            });
        }

        private void grantExtraAction(InvestigatorId investigatorId, InvestigatorId actorId) {
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getInvestigatorService().changeActiveInvestigator(investigatorId);
            ServicePlatform.get().getBasicActionService().addFreeAction();
            ServicePlatform.get().getInvestigatorService().showActiveInvestigator(true);
            ServicePlatform.get().getGameService().justPerformAction();
            ServicePlatform.get().getInvestigatorService().changeActiveInvestigator(actorId);
            if (ServicePlatform.get().getPerformedActions().canPerformAction(actorId)) {
                ServicePlatform.get().getInvestigatorService().showActiveInvestigator(true);
            }
            ServicePlatform.get().getInvestigatorService().convertTo(Void.class, () -> null);
            ServicePlatform.get().getService().release();
        }

        private void grantRecoverSanity(InvestigatorId investigatorId, InvestigatorId actorId) {
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getInvestigatorService().changeActiveInvestigator(investigatorId);
            ServicePlatform.get().getInvestigatorService().showActiveInvestigator(false);
            ServicePlatform.get().getTokenService().gainSanity(1);
            ServicePlatform.get().getInvestigatorService().changeActiveInvestigator(actorId);
            if (ServicePlatform.get().getPerformedActions().canPerformAction(actorId)) {
                ServicePlatform.get().getInvestigatorService().showActiveInvestigator(true);
            }
            ServicePlatform.get().getInvestigatorService().convertTo(Void.class, () -> null);
            ServicePlatform.get().getService().release();
        }
    }
}
