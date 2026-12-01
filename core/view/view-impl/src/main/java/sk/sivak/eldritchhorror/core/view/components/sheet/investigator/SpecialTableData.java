package sk.sivak.eldritchhorror.core.view.components.sheet.investigator;

import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorBasics;
import sk.sivak.eldritchhorror.core.constants.skill.SkillId;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SpecialTableData {
    private String action;
    private String ability;
    private List<SkillId> skills = Collections.emptyList();

    private SpecialTableData() {
    }

    public String getAction() {
        return action;
    }

    public String getAbility() {
        return ability;
    }

    public List<SkillId> getSkills() {
        return skills;
    }

    public static class Builder {
        private SpecialTableData data;

        public Builder() {
            this.data = new SpecialTableData();
        }

        public Builder action(String action) {
            data.action = action;
            return this;
        }

        public Builder ability(String ability) {
            data.ability = ability;
            return this;
        }

        public Builder skills(List<SkillId> skills) {
            data.skills = skills == null ? Collections.emptyList() : new ArrayList<>(skills);
            return this;
        }

        public SpecialTableData build() {
            return data;
        }

        public Builder fromInvestigatorBasics(InvestigatorBasics investigatorBasics) {
            data.action = investigatorBasics.getActionText();
            data.ability = investigatorBasics.getAbilityText();
            List<SkillId> ownedSkills = investigatorBasics.getSkills();
            if (ownedSkills != null && !ownedSkills.isEmpty()) {
                data.skills = new ArrayList<>(ownedSkills);
            } else {
                data.skills = SkillId.startingSkills(investigatorBasics.getInvestigatorId());
            }
            return this;
        }
    }
}
