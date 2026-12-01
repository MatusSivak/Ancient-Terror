package sk.sivak.eldritchhorror.core.constants.skill;

import sk.sivak.eldritchhorror.core.constants.card.CardId;
import sk.sivak.eldritchhorror.core.constants.card.CardIdUtils;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public enum SkillId implements CardId {
    THE_BOUNTY_HUNTER_ACTION(InvestigatorId.THE_BOUNTY_HUNTER, SkillTrait.ACTION),
    THE_BOUNTY_HUNTER_ABILITY(InvestigatorId.THE_BOUNTY_HUNTER, SkillTrait.ABILITY),
    THE_SPY_ACTION(InvestigatorId.THE_SPY, SkillTrait.ACTION),
    THE_SPY_ABILITY(InvestigatorId.THE_SPY, SkillTrait.ABILITY),
    THE_SAILOR_ACTION(InvestigatorId.THE_SAILOR, SkillTrait.ACTION),
    THE_SAILOR_ABILITY(InvestigatorId.THE_SAILOR, SkillTrait.ABILITY),
    THE_ASTRONOMER_ACTION(InvestigatorId.THE_ASTRONOMER, SkillTrait.ACTION),
    THE_ASTRONOMER_ABILITY(InvestigatorId.THE_ASTRONOMER, SkillTrait.ABILITY),
    THE_ENTERTAINER_ACTION(InvestigatorId.THE_ENTERTAINER, SkillTrait.ACTION),
    THE_ENTERTAINER_ABILITY(InvestigatorId.THE_ENTERTAINER, SkillTrait.ABILITY),
    THE_SOLDIER_ACTION(InvestigatorId.THE_SOLDIER, SkillTrait.ACTION),
    THE_SOLDIER_ABILITY(InvestigatorId.THE_SOLDIER, SkillTrait.ABILITY),
    THE_REDEEMED_CULTIST_ACTION(InvestigatorId.THE_REDEEMED_CULTIST, SkillTrait.ACTION),
    THE_REDEEMED_CULTIST_ABILITY(InvestigatorId.THE_REDEEMED_CULTIST, SkillTrait.ABILITY),
    THE_EX_CONVICT_ACTION(InvestigatorId.THE_EX_CONVICT, SkillTrait.ACTION),
    THE_EX_CONVICT_ABILITY(InvestigatorId.THE_EX_CONVICT, SkillTrait.ABILITY),
    THE_EXPEDITION_LEADER_ACTION(InvestigatorId.THE_EXPEDITION_LEADER, SkillTrait.ACTION),
    THE_EXPEDITION_LEADER_ABILITY(InvestigatorId.THE_EXPEDITION_LEADER, SkillTrait.ABILITY),
    THE_MUSICIAN_ACTION(InvestigatorId.THE_MUSICIAN, SkillTrait.ACTION),
    THE_MUSICIAN_ABILITY(InvestigatorId.THE_MUSICIAN, SkillTrait.ABILITY),
    THE_POLITICIAN_ACTION(InvestigatorId.THE_POLITICIAN, SkillTrait.ACTION),
    THE_POLITICIAN_ABILITY(InvestigatorId.THE_POLITICIAN, SkillTrait.ABILITY),
    THE_PSYCHIC_ACTION(InvestigatorId.THE_PSYCHIC, SkillTrait.ACTION),
    THE_PSYCHIC_ABILITY(InvestigatorId.THE_PSYCHIC, SkillTrait.ABILITY),
    THE_MARTIAL_ARTIST_ACTION(InvestigatorId.THE_MARTIAL_ARTIST, SkillTrait.ACTION),
    THE_MARTIAL_ARTIST_ABILITY(InvestigatorId.THE_MARTIAL_ARTIST, SkillTrait.ABILITY),
    THE_SHAMAN_ACTION(InvestigatorId.THE_SHAMAN, SkillTrait.ACTION),
    THE_SHAMAN_ABILITY(InvestigatorId.THE_SHAMAN, SkillTrait.ABILITY),
    THE_ROOKIE_COP_ACTION(InvestigatorId.THE_ROOKIE_COP, SkillTrait.ACTION),
    THE_ROOKIE_COP_ABILITY(InvestigatorId.THE_ROOKIE_COP, SkillTrait.ABILITY),
    THE_ACTRESS_ACTION(InvestigatorId.THE_ACTRESS, SkillTrait.ACTION),
    THE_ACTRESS_ABILITY(InvestigatorId.THE_ACTRESS, SkillTrait.ABILITY),
    THE_BOOTLEGGER_ACTION(InvestigatorId.THE_BOOTLEGGER, SkillTrait.ACTION),
    THE_BOOTLEGGER_ABILITY(InvestigatorId.THE_BOOTLEGGER, SkillTrait.ABILITY),
    THE_HANDYMAN_ACTION(InvestigatorId.THE_HANDYMAN, SkillTrait.ACTION),
    THE_HANDYMAN_ABILITY(InvestigatorId.THE_HANDYMAN, SkillTrait.ABILITY),
    THE_VIOLINIST_ACTION(InvestigatorId.THE_VIOLINIST, SkillTrait.ACTION),
    THE_VIOLINIST_ABILITY(InvestigatorId.THE_VIOLINIST, SkillTrait.ABILITY),
    THE_WAITRESS_ACTION(InvestigatorId.THE_WAITRESS, SkillTrait.ACTION),
    THE_WAITRESS_ABILITY(InvestigatorId.THE_WAITRESS, SkillTrait.ABILITY),
    THE_BUTLER_ACTION(InvestigatorId.THE_BUTLER, SkillTrait.ACTION),
    THE_BUTLER_ABILITY(InvestigatorId.THE_BUTLER, SkillTrait.ABILITY),
    THE_PRIEST_ACTION(InvestigatorId.THE_PRIEST, SkillTrait.ACTION),
    THE_PRIEST_ABILITY(InvestigatorId.THE_PRIEST, SkillTrait.ABILITY),
    THE_NUN_ACTION(InvestigatorId.THE_NUN, SkillTrait.ACTION),
    THE_NUN_ABILITY(InvestigatorId.THE_NUN, SkillTrait.ABILITY),
    THE_EXPLORER_ACTION(InvestigatorId.THE_EXPLORER, SkillTrait.ACTION),
    THE_EXPLORER_ABILITY(InvestigatorId.THE_EXPLORER, SkillTrait.ABILITY),
    THE_REPORTER_ACTION(InvestigatorId.THE_REPORTER, SkillTrait.ACTION),
    THE_REPORTER_ABILITY(InvestigatorId.THE_REPORTER, SkillTrait.ABILITY),
    THE_PROFESSOR_ACTION(InvestigatorId.THE_PROFESSOR, SkillTrait.ACTION),
    THE_PROFESSOR_ABILITY(InvestigatorId.THE_PROFESSOR, SkillTrait.ABILITY),
    THE_DILETTANTE_ACTION(InvestigatorId.THE_DILETTANTE, SkillTrait.ACTION),
    THE_DILETTANTE_ABILITY(InvestigatorId.THE_DILETTANTE, SkillTrait.ABILITY),
    THE_SALESMAN_ACTION(InvestigatorId.THE_SALESMAN, SkillTrait.ACTION),
    THE_SALESMAN_ABILITY(InvestigatorId.THE_SALESMAN, SkillTrait.ABILITY),
    THE_DOCTOR_ACTION(InvestigatorId.THE_DOCTOR, SkillTrait.ACTION),
    THE_DOCTOR_ABILITY(InvestigatorId.THE_DOCTOR, SkillTrait.ABILITY),
    THE_AVIATOR_ACTION(InvestigatorId.THE_AVIATOR, SkillTrait.ACTION),
    THE_AVIATOR_ABILITY(InvestigatorId.THE_AVIATOR, SkillTrait.ABILITY);

    private final InvestigatorId investigatorId;
    private final String keySuffix;
    private final SkillTrait trait;

    SkillId(InvestigatorId investigatorId, SkillTrait trait) {
        this.investigatorId = investigatorId;
        this.keySuffix = investigatorId.name().toLowerCase() + "." + trait.name().toLowerCase();
        this.trait = trait;
    }

    /** Constructor for standalone/neutral skills (e.g. encounter rewards) not tied to an investigator. */
    SkillId(String keySuffix, SkillTrait trait) {
        this.investigatorId = null;
        this.keySuffix = keySuffix;
        this.trait = trait;
    }

    public InvestigatorId getInvestigatorId() {
        return investigatorId;
    }

    public boolean isInvestigatorSkill() {
        return investigatorId != null;
    }

    public SkillTrait getTrait() {
        return trait;
    }

    /** Key part shared with i18n keys, e.g. {@code the_bounty_hunter.action}. */
    public String getKeySuffix() {
        return keySuffix;
    }

    public static final String PLACEHOLDER_PICTURE = "card/skill/placeholder.jpg";

    public String getNameKey() {
        return "skill." + keySuffix + ".name";
    }

    public String getDescriptionKey() {
        return investigatorId != null
                ? "investigator.special." + keySuffix
                : "skill." + keySuffix + ".description";
    }

    public String getPicturePath() {
        return "card/skill/" + name() + ".jpg";
    }

    public static List<SkillId> startingSkills(InvestigatorId investigatorId) {
        if (investigatorId == null) {
            return Collections.emptyList();
        }
        List<SkillId> skills = new ArrayList<>(2);
        for (SkillId skillId : values()) {
            if (skillId.investigatorId == investigatorId) {
                skills.add(skillId);
            }
        }
        return skills;
    }

    public static SkillId forInvestigator(InvestigatorId investigatorId, SkillTrait trait) {
        if (investigatorId == null || trait == null) {
            return null;
        }
        for (SkillId skillId : values()) {
            if (skillId.investigatorId == investigatorId && skillId.trait == trait) {
                return skillId;
            }
        }
        return null;
    }

    @Override
    public String asString() {
        return CardIdUtils.asString(this);
    }
}
