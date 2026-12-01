package sk.sivak.eldritchhorror.core.view.components.table;

import sk.sivak.eldritchhorror.core.constants.skill.SkillId;
import sk.sivak.eldritchhorror.core.constants.skill.SkillTrait;
import sk.sivak.eldritchhorror.core.view.components.skill.SkillInfo;
import sk.sivak.eldritchhorror.core.view.initgame.InAppPurchaseManager;

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

import static sk.sivak.eldritchhorror.core.view.utils.UiText.get;

public class SkillsCollectionTable extends CardsCollectionTable<SkillId, SkillInfo, SkillTrait> {

    public SkillsCollectionTable() {
        setEnumValuesSupplier(SkillId::values);
        setFilterOutFunction(skillId -> false);
        setEnumToCardInfoFunction(SkillInfo::new);
        setCardsComparator((s1, s2) -> {
            if (s1.getTrait() != s2.getTrait()) {
                return s1.getTrait().compareTo(s2.getTrait());
            }
            boolean unlocked1 = getUnlocked().contains(s1.getId());
            boolean unlocked2 = getUnlocked().contains(s2.getId());
            if (unlocked1 != unlocked2) {
                return unlocked1 ? -1 : 1;
            }
            boolean discovered1 = getDiscovered().contains(s1.getId());
            boolean discovered2 = getDiscovered().contains(s2.getId());
            if (discovered1 != discovered2) {
                return discovered1 ? -1 : 1;
            }
            String name1 = s1.getName() != null ? s1.getName() : "";
            String name2 = s2.getName() != null ? s2.getName() : "";
            return String.CASE_INSENSITIVE_ORDER.compare(name1, name2);
        });
        setPreviousInitValue(null);
        setValueProvider(SkillInfo::getTrait);
        setLabelNameFunction(trait -> get("cardsCollection.skills." + trait.name().toLowerCase()));
        setCardInfoToIdFunction(SkillInfo::getId);

        // Skills of unlocked investigators (and standalone reward skills) are unlocked.
        setUnlocked(unlockedSkills());
        setDiscovered(Arrays.asList(SkillId.values()));
    }

    private static List<SkillId> unlockedSkills() {
        boolean premiumUnlocked = InAppPurchaseManager.areBonusInvestigatorsAvailable();
        List<SkillId> unlocked = new LinkedList<>();
        for (SkillId skillId : SkillId.values()) {
            if (premiumUnlocked || !skillId.isInvestigatorSkill() || !skillId.getInvestigatorId().isPremium()) {
                unlocked.add(skillId);
            }
        }
        return unlocked;
    }
}
