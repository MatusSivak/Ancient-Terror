package sk.sivak.eldritchhorror.core.constants.skill;

import sk.sivak.eldritchhorror.core.constants.card.Trait;

public enum SkillTrait implements Trait {

    ACTION, ABILITY;

    public String getLocalizationKey() {
        return "card.skillTrait." + name().toLowerCase();
    }

    @Override
    public String asString() {
        return name().substring(0, 1) + name().substring(1).toLowerCase();
    }
}
