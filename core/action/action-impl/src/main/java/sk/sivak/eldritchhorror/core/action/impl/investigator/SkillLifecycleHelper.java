package sk.sivak.eldritchhorror.core.action.impl.investigator;

import sk.sivak.eldritchhorror.core.action.ServicePlatform;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.skill.SkillId;
import sk.sivak.eldritchhorror.core.constants.skill.SkillTrait;
import sk.sivak.eldritchhorror.core.eventlistener.action.ActionPhaseListener;
import sk.sivak.eldritchhorror.core.eventtype.BeforeAfterEvent;
import sk.sivak.eldritchhorror.core.model.InvestigatorRead;
import sk.sivak.eldritchhorror.core.model.InvestigatorWrite;

/**
 * Centralizes dynamic Skill registration/unregistration so skills can be shuffled across
 * investigators or granted/revoked mid-game (e.g. as encounter rewards).
 */
public final class SkillLifecycleHelper {

    private SkillLifecycleHelper() {
    }

    /** Grants {@code skillId} to {@code investigatorId} and activates its Action or Ability listener. */
    public static void grantSkill(InvestigatorId investigatorId, SkillId skillId) {
        if (investigatorId == null || skillId == null) {
            return;
        }
        InvestigatorWrite investigator = ServicePlatform.get().getInvestigators().getInvestigator(investigatorId);
        if (investigator == null) {
            return;
        }
        investigator.learnSkill(skillId);
        registerSkill(skillId);
    }

    /** Revokes {@code skillId} from {@code investigatorId} and unregisters its listener if no other investigator owns it. */
    public static void revokeSkill(InvestigatorId investigatorId, SkillId skillId) {
        if (investigatorId == null || skillId == null) {
            return;
        }
        InvestigatorWrite investigator = ServicePlatform.get().getInvestigators().getInvestigator(investigatorId);
        if (investigator != null) {
            investigator.forgetSkill(skillId);
        }
        unregisterSkillIfUnshared(skillId, investigatorId);
    }

    /** Idempotently registers the Action or Ability listener for {@code skillId}. */
    public static void registerSkill(SkillId skillId) {
        if (skillId == null) {
            return;
        }
        if (skillId.getTrait() == SkillTrait.ACTION) {
            ActionPhaseListener listener = ServicePlatform.get().getActionListenerProvider().getSkillActionListener(skillId);
            if (listener != null) {
                ServicePlatform.get().getEventQueue().unregisterListener(listener);
                ServicePlatform.get().getEventQueue().addBeforeEventListener(listener, BeforeAfterEvent.FIND_ACTIONS);
            }
        } else if (skillId.getTrait() == SkillTrait.ABILITY) {
            ServicePlatform.get().getEventListenerProvider().registerSkillAbilityListener(skillId);
        }
    }

    /** Unregisters {@code skillId}'s listener if no alive investigator (other than {@code excluding}) owns it. */
    public static void unregisterSkillIfUnshared(SkillId skillId, InvestigatorId excluding) {
        if (skillId == null) {
            return;
        }
        for (InvestigatorRead owner : ServicePlatform.get().getInvestigators().getInvestigatorsWithSkill(skillId)) {
            if (owner != null && owner.getInfo() != null && owner.getInfo().getInvestigatorId() != excluding) {
                return;
            }
        }
        if (skillId.getTrait() == SkillTrait.ACTION) {
            ActionPhaseListener listener = ServicePlatform.get().getActionListenerProvider().getSkillActionListener(skillId);
            if (listener != null) {
                ServicePlatform.get().getEventQueue().unregisterListener(listener);
            }
        } else if (skillId.getTrait() == SkillTrait.ABILITY) {
            ServicePlatform.get().getEventListenerProvider().unregisterSkillAbilityListener(skillId);
        }
    }
}
