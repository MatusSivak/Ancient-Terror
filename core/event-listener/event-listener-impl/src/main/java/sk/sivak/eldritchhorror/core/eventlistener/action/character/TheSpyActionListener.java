package sk.sivak.eldritchhorror.core.eventlistener.action.character;

import java8.features.stream.Stream;
import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
import sk.sivak.eldritchhorror.core.constants.action.ActionButtonData;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.constants.location.LocationInfo;
import sk.sivak.eldritchhorror.core.constants.location.LocationType;
import sk.sivak.eldritchhorror.core.constants.skill.SkillId;
import sk.sivak.eldritchhorror.core.constants.monster.MonsterInfo;
import sk.sivak.eldritchhorror.core.constants.monster.NonEpicMonsterId;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventlistener.action.AbstractActionPhaseAction;
import sk.sivak.eldritchhorror.core.eventlistener.action.AbstractActionPhaseListener;
import sk.sivak.eldritchhorror.core.model.CluePoolRead;

/**
 * @author msivak
 */
public class TheSpyActionListener extends AbstractActionPhaseListener<TheSpyActionListener.TheSpyAction> {

    private static final Logger logger = LogManager.getLogger(TheSpyActionListener.class);

    public TheSpyActionListener() {
        name = "Gain\nClue";
    }

    @Override
    protected String getAdditionalInfo() {
        if (!isDisabled()) {
            return "+1 Clue";
        }
        return null;
    }

    @Override
    protected String getGeneralDescription() {
        return SkillId.THE_SPY_ACTION.getDescriptionKey();
    }

    @Override
    protected TheSpyActionListener.TheSpyAction createAction() {
        return new TheSpyActionListener.TheSpyAction();
    }

    @Override
    protected SkillId getSkillId() { return SkillId.THE_SPY_ACTION; }
    @Override protected boolean isVisible() {
        return hasActiveInvestigatorSkill(SkillId.THE_SPY_ACTION);
    }

    @Override
    protected boolean isDisabled() {
        CluePoolRead cluePool = ServicePlatform.get().getCluePool();
        int clueCount = cluePool.getClueCount(getActiveInvestigator().getInfo().getInvestigatorId());
        if (clueCount > 0) {
            disabledReason = "You have at least 1 Clue.";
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
        return "investigator/THE_SPY.png";
    }

    @Override
    protected float getScaleDownPercentage() {
        return 0.75f;
    }

    @Override
    protected boolean isNotRecommended() {
        return false;
    }

    protected class TheSpyAction extends AbstractActionPhaseAction {

        @Override
        public void execute() {
            logger.info("Executing spy action...");
            ServicePlatform.get().getService().hold();
            ServicePlatform.get().getTokenService().gainClueFromPool();
            LocationId currentLocationId = getActiveInvestigator().getCurrentLocationId();
            LocationInfo locationInfo = currentLocationId != null
                    ? ServicePlatform.get().getLocationMap().getLocationInfo(currentLocationId)
                    : null;
            if (locationInfo != null && locationInfo.getLocationType() == LocationType.CITY
                    && getActiveInvestigator().getFocusTokens() < 2) {
                ServicePlatform.get().getTokenService().gainFocus();
            }
            ServicePlatform.get().getTokenService().convertToNull();
            ServicePlatform.get().getService().release();

        }
    }
}
