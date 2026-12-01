package sk.sivak.eldritchhorror.core.eventlistener.action.character;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
import sk.sivak.eldritchhorror.core.constants.action.ActionButtonData;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.skill.SkillId;
import sk.sivak.eldritchhorror.core.constants.investigator.Stat;
import sk.sivak.eldritchhorror.core.constants.question.Question;
import sk.sivak.eldritchhorror.core.eventlistener.EventListenerImpl;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.action.AbstractActionPhaseAction;
import sk.sivak.eldritchhorror.core.eventlistener.action.AbstractActionPhaseListener;
import sk.sivak.eldritchhorror.core.eventtype.DirectEvent;

/**
 * @author msivak
 */
public class TheViolinistActionListener extends AbstractActionPhaseListener<TheViolinistActionListener.TheViolinistAction> {

    private static final Logger logger = LogManager.getLogger(TheViolinistActionListener.class);

    private boolean enoughClueAndFocus = false;
    private boolean enoughTwoFocus = false;

    public void registerInitActionButtonListener() {
        ServicePlatform.get().getEventQueue().addDirectEventListener(
                new InitActionButtonListener(), DirectEvent.INIT_ACTION_BUTTON);
    }

    private class InitActionButtonListener extends EventListenerImpl<Void> {
        @Override
        public void onNotify(Void eventData) {
            init();
        }

        @Override
        public Class<Void> getDataClass() {
            return Void.class;
        }

        @Override
        public String toString() {
            return "TheViolinist - InitActionButton";
        }
    }

    private void init() {
        if (!isVisible()) {
            return;
        }
        ServicePlatform.get().getTokenService().canSpend(1, 1, 0, 0).subscribe(spendData -> {
            enoughClueAndFocus = spendData.hasEnough();
        });
        ServicePlatform.get().getTokenService().canSpend(0, 2, 0, 0).subscribe(spendData -> {
            enoughTwoFocus = spendData.hasEnough();
        });
    }

    public TheViolinistActionListener() {
        name = "Improve\nSkill";
    }

    @Override
    protected String getAdditionalInfo() {
        return null;
    }

    @Override
    protected String getGeneralDescription() {
        return SkillId.THE_VIOLINIST_ACTION.getDescriptionKey();
    }

    @Override
    protected TheViolinistAction createAction() {
        return new TheViolinistAction();
    }

    @Override
    protected SkillId getSkillId() { return SkillId.THE_VIOLINIST_ACTION; }
    @Override protected boolean isVisible() {
        return hasActiveInvestigatorSkill(SkillId.THE_VIOLINIST_ACTION);
    }

    @Override
    protected boolean isDisabled() {
        if (!enoughClueAndFocus && !enoughTwoFocus) {
            disabledReason = "You need 1 Clue + 1 Focus, or 2 Focus.";
            return true;
        }
        return false;
    }

    @Override
    protected ActionButtonData.ActionButtonId getActionButtonId() {
        return ActionButtonData.ActionButtonId.INVESTIGATOR;
    }

    @Override
    protected String getTexturePath() {
        return "investigator/THE_VIOLINIST.png";
    }

    @Override
    protected float getScaleDownPercentage() {
        return 0.75f;
    }

    @Override
    protected boolean isNotRecommended() {
        int sum = 0;
        for (Integer value : getActiveInvestigator().getStatBonusMap().values()) {
            sum += value == null ? 0 : value;
        }
        if (sum == 10) {
            notRecommendedReason = "All Skills maxed.";
            return true;
        }
        return false;
    }

    protected class TheViolinistAction extends AbstractActionPhaseAction {

        @Override
        public void execute() {
            if (enoughClueAndFocus && enoughTwoFocus) {
                Question<Boolean> question = new Question<>();
                question.setTitle("Spend 1 Clue + 1 Focus, or 2 Focus?");
                question.setPortraitBeforeTitle(getInvestigators().getActiveInvestigatorId());
                question.setOptions(java.util.Arrays.asList(
                        new Question.Option<>("1 Clue + 1 Focus", true, 0x008000ff),
                        new Question.Option<>("2 Focus", false, 0x004080ff)
                ));
                ServicePlatform.get().getGameService().ask(question).subscribe(answer -> {
                    if (Boolean.TRUE.equals(answer.getResponseData())) {
                        spendAndImprove(1, 1);
                    } else {
                        spendAndImprove(0, 2);
                    }
                });
            } else if (enoughClueAndFocus) {
                spendAndImprove(1, 1);
            } else {
                spendAndImprove(0, 2);
            }
        }

        private void spendAndImprove(int clues, int focus) {
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getTokenService().spend(clues, focus, 0, 0).subscribe(spendData -> {
                if (!spendData.hasEnough()) {
                    ServicePlatform.get().getService().hold();
                    ServicePlatform.get().getBasicActionService().addFreeAction();
                    ServicePlatform.get().getBasicActionService().removePerformedAction(TheViolinistAction.this);
                    ServicePlatform.get().getService().convertToNull();
                    ServicePlatform.get().getService().release();
                    return;
                }
                ServicePlatform.get().getService().hold();
                spendData.pay();
                ServicePlatform.get().getService().convertTo(Stat.class, () -> null);
                ServicePlatform.get().getInvestigatorService().improveSkill(null);
                ServicePlatform.get().getTokenService().convertToNull();
                ServicePlatform.get().getService().release();
            });
            ServicePlatform.get().getService().release();
        }
    }
}
