package sk.sivak.eldritchhorror.core.eventlistener.action.character;

import sk.sivak.eldritchhorror.core.constants.action.ActionButtonData;
import sk.sivak.eldritchhorror.core.constants.skill.SkillId;
import sk.sivak.eldritchhorror.core.eventlistener.action.AbstractActionPhaseAction;
import sk.sivak.eldritchhorror.core.eventlistener.action.AbstractActionPhaseListener;

/**
 * Base class for investigator action skills. Visibility and description are driven by
 * {@link SkillId} so any investigator who learns the skill can use it.
 */
public abstract class AbstractSkillActionListener<T extends AbstractActionPhaseAction> extends AbstractActionPhaseListener<T> {

    public abstract SkillId getSkillId();

    @Override
    protected boolean isVisible() {
        return hasActiveInvestigatorSkill(getSkillId());
    }

    @Override
    protected String getGeneralDescription() {
        return getSkillId().getDescriptionKey();
    }

    @Override
    protected ActionButtonData.ActionButtonId getActionButtonId() {
        return ActionButtonData.ActionButtonId.INVESTIGATOR;
    }

    @Override
    protected String getTexturePath() {
        return "investigator/" + getSkillId().getInvestigatorId().name() + ".png";
    }
}
