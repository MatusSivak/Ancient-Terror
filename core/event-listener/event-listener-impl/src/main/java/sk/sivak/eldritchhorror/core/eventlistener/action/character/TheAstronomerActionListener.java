package sk.sivak.eldritchhorror.core.eventlistener.action.character;

import sk.sivak.eldritchhorror.core.constants.action.ActionButtonData;
import sk.sivak.eldritchhorror.core.constants.investigator.Stat;
import sk.sivak.eldritchhorror.core.constants.skill.SkillId;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.action.AbstractActionPhaseAction;
import sk.sivak.eldritchhorror.core.eventlistener.action.AbstractActionPhaseListener;
import sk.sivak.eldritchhorror.core.eventtype.data.test.TestData;

/**
 * @author msivak
 */
public class TheAstronomerActionListener extends AbstractActionPhaseListener<TheAstronomerActionListener.TheAstronomerAction> {

    public TheAstronomerActionListener() {
        name = "Chart\nHeavens";
    }

    @Override
    protected String getAdditionalInfo() {
        return null;
    }

    @Override
    protected String getGeneralDescription() {
        return SkillId.THE_ASTRONOMER_ACTION.getDescriptionKey();
    }

    @Override
    protected TheAstronomerAction createAction() {
        return new TheAstronomerAction();
    }

    @Override
    protected SkillId getSkillId() {
        return SkillId.THE_ASTRONOMER_ACTION;
    }

    @Override
    protected boolean isVisible() {
        return hasActiveInvestigatorSkill(SkillId.THE_ASTRONOMER_ACTION);
    }

    @Override
    protected boolean isDisabled() {
        return false;
    }

    @Override
    protected ActionButtonData.ActionButtonId getActionButtonId() {
        return ActionButtonData.ActionButtonId.INVESTIGATOR;
    }

    @Override
    protected String getTexturePath() {
        return "investigator/THE_ASTRONOMER.png";
    }

    @Override
    protected float getScaleDownPercentage() {
        return 0.75f;
    }

    @Override
    protected boolean isNotRecommended() {
        return false;
    }

    protected class TheAstronomerAction extends AbstractActionPhaseAction {

        @Override
        public void execute() {
            ServicePlatform.get().getTestService().test(Stat.OBSERVATION, 0, TestData.JUST_ONE).subscribe(testData -> {
                if (testData.isSuccessful()) {
                    ServicePlatform.get().getService().hold();
                    ServicePlatform.get().getDoomOmenService().selectNewOmen();
                    if (getActiveInvestigator().getFocusTokens() < 2) {
                        ServicePlatform.get().getTokenService().gainFocus();
                    }
                    if (ServicePlatform.get().getPerformedActions().canPerformAction(getInvestigators().getActiveInvestigatorId())) {
                        ServicePlatform.get().getInvestigatorService().showActiveInvestigator(true);
                    }
                    ServicePlatform.get().getService().convertToNull();
                    ServicePlatform.get().getService().release();
                } else {
                    ServicePlatform.get().getService().convertToNull();
                }
            });
        }
    }
}
