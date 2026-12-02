package sk.sivak.eldritchhorror.core.constants.skill;

import sk.sivak.eldritchhorror.core.constants.card.CardInfo;
import sk.sivak.eldritchhorror.core.constants.card.Trait;

import java.util.Collections;
import java.util.Set;

/** Lightweight {@link CardInfo} wrapper around {@link SkillId} for card-selection UIs. */
public final class SkillCardInfo implements CardInfo {

    private final SkillId skillId;

    public SkillCardInfo(SkillId skillId) {
        this.skillId = skillId;
    }

    @Override
    public SkillId getId() {
        return skillId;
    }

    @Override
    public String getName() {
        return skillId.getNameKey();
    }

    @Override
    public Set<Trait> getTraits() {
        return Collections.singleton(skillId.getTrait());
    }

    @Override
    public String getDescription() {
        return skillId.getDescriptionKey();
    }

    @Override
    public boolean hasReckoning() {
        return false;
    }

    @Override
    public boolean isDisabled() {
        return false;
    }
}
