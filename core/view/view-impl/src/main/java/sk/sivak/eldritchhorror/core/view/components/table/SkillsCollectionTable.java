package sk.sivak.eldritchhorror.core.view.components.table;

import sk.sivak.eldritchhorror.core.view.components.skill.SkillId;
import sk.sivak.eldritchhorror.core.view.components.skill.SkillInfo;
import sk.sivak.eldritchhorror.core.view.components.skill.SkillTrait;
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
            if (getUnlocked().contains(s1.getId()) && !getUnlocked().contains(s2.getId())) {
                return -1;
            }
            if (!getUnlocked().contains(s1.getId()) && getUnlocked().contains(s2.getId())) {
                return 1;
            }
            return 0;
        });
        setPreviousInitValue(null);
        setValueProvider(SkillInfo::getTrait);
        setLabelNameFunction(trait -> get("cardsCollection.skills." + trait.name().toLowerCase()));
        setCardInfoToIdFunction(SkillInfo::getId);

        // Skills of unlocked investigators are always revealed.
        setUnlocked(unlockedSkills());
        setDiscovered(Arrays.asList(SkillId.values()));
    }

    private static List<SkillId> unlockedSkills() {
        boolean premiumUnlocked = InAppPurchaseManager.areBonusInvestigatorsAvailable();
        List<SkillId> unlocked = new LinkedList<>();
        for (SkillId skillId : SkillId.values()) {
            if (premiumUnlocked || !skillId.getInvestigatorId().isPremium()) {
                unlocked.add(skillId);
            }
        }
        return unlocked;
    }
}
