package sk.sivak.eldritchhorror.core.view.components.skill;

import sk.sivak.eldritchhorror.core.constants.card.Trait;

import static sk.sivak.eldritchhorror.core.view.utils.UiText.get;

public enum SkillTrait implements Trait {

    ACTION, ABILITY;

    @Override
    public String asString() {
        return get("card.skillTrait." + name().toLowerCase());
    }
}
