package sk.sivak.eldritchhorror.core.eventlistener.action;

import org.apache.log4j.LogManager;
import org.apache.log4j.Logger;
import sk.sivak.eldritchhorror.core.constants.action.ActionButtonData;
import sk.sivak.eldritchhorror.core.constants.skill.SkillId;
import sk.sivak.eldritchhorror.core.eventlistener.EventListenerImpl;
import sk.sivak.eldritchhorror.core.eventlistener.ServicePlatform;
import sk.sivak.eldritchhorror.core.eventtype.DirectEvent;
import sk.sivak.eldritchhorror.core.eventtype.data.CollectAvailableActionsData;
import sk.sivak.eldritchhorror.core.model.InvestigatorRead;
import sk.sivak.eldritchhorror.core.model.InvestigatorsRead;
import sk.sivak.eldritchhorror.core.model.LocationMapRead;
import sk.sivak.eldritchhorror.core.service.BasicActionService;
import sk.sivak.eldritchhorror.core.service.InvestigatorService;
import sk.sivak.eldritchhorror.core.service.Service;

/**
 * @author msivak
 */
public abstract class AbstractActionPhaseListener<T extends AbstractActionPhaseAction> implements ActionPhaseListener {

    private static final Logger logger = LogManager.getLogger(AbstractActionPhaseListener.class);
    protected String disabledReason = "You already performed this action.";
    protected String notRecommendedReason = "This action will have no effect.";
    protected String name;
    protected T action;
    protected CollectAvailableActionsData eventData;

    protected AbstractActionPhaseListener() {
        action = createAction();
        name = action.getClass().getSimpleName();;
    }

    @Override
    public void onNotify(CollectAvailableActionsData eventData) {
        this.eventData = eventData;
        if (!isVisible()) {
            return;
        }
        SkillId skillId = getSkillId();
        boolean investigatorAction = getActionButtonId() == ActionButtonData.ActionButtonId.INVESTIGATOR;
        if (skillId != null) {
            action.setName(skillId.getNameKey());
            action.setGeneralDescription(skillId.getDescriptionKey());
            action.setActionButtonId(getActionButtonId());
            action.setTexturePath(investigatorAction
                    ? "investigator/" + getInvestigators().getActiveInvestigatorId().name() + ".png"
                    : skillId.getPicturePath());
            action.setScaleDownPercentage(1.0f);
            action.setNeedsMask(true);
        } else {
            action.setName(getName());
            action.setGeneralDescription(getGeneralDescription());
            action.setActionButtonId(getActionButtonId());
            action.setTexturePath(investigatorAction
                    ? "investigator/" + getInvestigators().getActiveInvestigatorId().name() + ".png"
                    : getTexturePath());
            action.setScaleDownPercentage(investigatorAction ? 1.0f : getScaleDownPercentage());
            action.setNeedsMask(investigatorAction || getNeedsMask());
        }

        if (isDisabled()) {
            action.setDisabled(true);
            action.setDisabledReason(getDisabledReason());
        } else {
            action.setDisabled(false);
            action.setDisabledReason(null);
        }

        if (isNotRecommended()) {
            action.setNotRecommended(true);
            action.setNotRecommendedReason(getNotRecommendedReason());
        } else {
            action.setNotRecommended(false);
            action.setNotRecommendedReason(null);
        }
        action.setAdditionalInfo(getAdditionalInfo());
        eventData.addActionPhaseAction(action);
    }

    protected String getName() {
        return name;
    }

    protected SkillId getSkillId() {
        return null;
    }

    protected abstract String getAdditionalInfo();

    protected abstract String getGeneralDescription();

    /**
     * Returns the ACTION ability of a card description so the action panel shows the same text as the card.
     * Card line breaks inside a sentence are joined because the panel wraps text itself.
     */
    public static String cardActionText(String cardDescription) {
        if (cardDescription == null) {
            return null;
        }
        String marker = "ACTION:";
        int markerIndex = cardDescription.indexOf(marker);
        String text = markerIndex >= 0 ? cardDescription.substring(markerIndex + marker.length()) : cardDescription;
        int paragraphEnd = text.indexOf("\n\n");
        if (paragraphEnd >= 0) {
            text = text.substring(0, paragraphEnd);
        }
        return text.trim().replaceAll("(?<![.:])[ \\t]*\\n[ \\t]*", " ");
    }

    //
    protected ActionButtonData.ActionButtonId getActionButtonId() {
        return null;
    }

    protected abstract String getTexturePath();

    protected float getScaleDownPercentage() {
        return 1.0f;
    }

    protected boolean getNeedsMask() {
        return false;
    }

    //

    protected String getDisabledReason() {
        return disabledReason;
    }

    protected String getNotRecommendedReason() {
        return notRecommendedReason;
    }

    protected abstract T createAction();

    protected abstract boolean isVisible();

    protected abstract boolean isDisabled();

    protected abstract boolean isNotRecommended();

    @Override
    public Class<CollectAvailableActionsData> getDataClass() {
        return CollectAvailableActionsData.class;
    }

    protected InvestigatorsRead getInvestigators() {
        return ServicePlatform.get().getInvestigators();
    }

    protected LocationMapRead getLocationMap() {
        return ServicePlatform.get().getLocationMap();
    }

    protected Service getService() {
        return ServicePlatform.get().getService();
    }

    protected InvestigatorService getInvestigatorActionService() {
        return ServicePlatform.get().getInvestigatorService();
    }

    protected BasicActionService getBasicActionService() {
        return ServicePlatform.get().getBasicActionService();
    }

    protected InvestigatorRead getActiveInvestigator() {
        return getInvestigators().getActiveInvestigator();
    }

    protected boolean hasActiveInvestigatorSkill(SkillId skillId) {
        if (skillId == null) {
            return false;
        }
        InvestigatorRead active = null;
        try {
            active = getActiveInvestigator();
        } catch (ClassCastException ignored) {
            // Broad Proxy mocks in unit tests may only stub getActiveInvestigatorId().
        }
        if (active != null && active.getSkills() != null && !active.getSkills().isEmpty()) {
            return active.hasSkill(skillId);
        }
        return getInvestigators().getActiveInvestigatorId() == skillId.getInvestigatorId();
    }

    @Override
    public String toString() {
        return getClass().getCanonicalName();
    }


}
