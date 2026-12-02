package sk.sivak.eldritchhorror.core.action.impl.action.investigator;

import rx.Single;
import sk.sivak.eldritchhorror.core.action.Action;
import sk.sivak.eldritchhorror.core.action.ServicePlatform;
import sk.sivak.eldritchhorror.core.constants.card.CardInfo;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.skill.SkillCardInfo;
import sk.sivak.eldritchhorror.core.constants.skill.SkillId;
import sk.sivak.eldritchhorror.core.eventtype.SelectCardData;
import sk.sivak.eldritchhorror.core.action.impl.investigator.SkillLifecycleHelper;
import sk.sivak.eldritchhorror.core.model.InvestigatorWrite;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Lets the active investigator pick 1 of up to 3 random unowned {@link SkillId} cards to learn,
 * activating its Action or Ability listener immediately via {@link SkillLifecycleHelper}.
 */
public class LearnNewSkillAction implements Action<Object, SkillId> {

    private static final int OFFER_COUNT = 3;

    @Override
    public Single<SkillId> execute() {
        return Single.create(onSub -> {
            InvestigatorWrite active = ServicePlatform.get().getInvestigators().getActiveInvestigator();
            if (active == null || active.getInfo() == null) {
                onSub.onSuccess(null);
                return;
            }
            InvestigatorId investigatorId = active.getInfo().getInvestigatorId();
            List<SkillId> owned = active.getSkills();
            List<SkillId> candidates = new ArrayList<>();
            for (SkillId skillId : SkillId.values()) {
                if (!owned.contains(skillId)) {
                    candidates.add(skillId);
                }
            }
            if (candidates.isEmpty()) {
                ServicePlatform.get().getInvestigatorService().improveSkill(null);
                onSub.onSuccess(null);
                return;
            }

            Collections.shuffle(candidates);
            int count = Math.min(OFFER_COUNT, candidates.size());
            List<CardInfo> offerCards = new ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                offerCards.add(new SkillCardInfo(candidates.get(i)));
            }

            if (offerCards.size() == 1) {
                SkillId learned = (SkillId) offerCards.get(0).getId();
                SkillLifecycleHelper.grantSkill(investigatorId, learned);
                onSub.onSuccess(learned);
                return;
            }

            ServicePlatform.get().getCardController().selectSingleCard(
                    offerCards,
                    "Learn a New Skill",
                    "Display Skills?"
            ).subscribe(chosen -> {
                SkillId learned = null;
                if (chosen != null && chosen.getId() instanceof SkillId) {
                    learned = (SkillId) chosen.getId();
                    SkillLifecycleHelper.grantSkill(investigatorId, learned);
                }
                onSub.onSuccess(learned);
            });
        });
    }

    @Override
    public void setInput(Object input) {
    }
}
