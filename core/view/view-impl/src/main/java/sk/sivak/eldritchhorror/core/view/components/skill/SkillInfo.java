package sk.sivak.eldritchhorror.core.view.components.skill;

import sk.sivak.eldritchhorror.core.constants.card.CardInfo;
import sk.sivak.eldritchhorror.core.constants.card.Trait;

import java.util.LinkedHashSet;
import java.util.Set;

import static sk.sivak.eldritchhorror.core.view.utils.UiText.get;

/** Card representation of an investigator's Action or Ability. */
public class SkillInfo implements CardInfo {

    private final SkillId id;

    public SkillInfo(SkillId id) {
        this.id = id;
    }

    @Override
    public SkillId getId() {
        return id;
    }

    public SkillTrait getTrait() {
        return id.getTrait();
    }

    @Override
    public String getName() {
        return get("skill." + id.getKeySuffix() + ".name");
    }

    @Override
    public Set<Trait> getTraits() {
        Set<Trait> traits = new LinkedHashSet<>();
        traits.add(id.getTrait());
        String professionKey = "investigator.profession." + id.getInvestigatorId().name().toLowerCase();
        traits.add(() -> get(professionKey));
        return traits;
    }

    @Override
    public String getDescription() {
        return get("investigator.special." + id.getKeySuffix());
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
