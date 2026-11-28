package sk.sivak.eldritchhorror.core.eventtype.data.test;

import java8.features.stream.Stream;
import java8.features.util.IterableUtils;
import sk.sivak.eldritchhorror.core.constants.artifact.ArtifactInfo;
import sk.sivak.eldritchhorror.core.constants.asset.AssetInfo;
import sk.sivak.eldritchhorror.core.constants.asset.AssetTrait;
import sk.sivak.eldritchhorror.core.constants.investigator.Stat;
import sk.sivak.eldritchhorror.core.constants.spell.SpellInfo;
import sk.sivak.eldritchhorror.core.constants.test.DiceRoll;
import sk.sivak.eldritchhorror.core.constants.test.UsableAsset;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import static java8.features.stream.Stream.anyMatch;
import static java8.features.stream.Stream.count;

/**
 * @author msivak
 */
public class TestData {

    public static final int JUST_ONE = 1;
    private boolean isCombat;
    private Stat stat;
    private int modifier;
    private int minScoreToEndTest;

    private int baseStatValue;
    private int bonusStatValue;
    private int minimumRolledDice = 1;

    private List<UsableAsset> usableAssets = new LinkedList<>();
    private List<UsableAsset> selectedUsableAssets = new LinkedList<>();
    private List<DiceRoll> diceRolls;
    private int additionalDicesCount = 0;
    private int scoreBonus = 0;
    private int minScoreToBeSuccessful = 1;
    private int calculatedDicePool;
    private boolean pendingSixesDoubleOnesCancel;

    private int minSuccessDiceValue;

    public int getMinSuccessDiceValue() {
        return minSuccessDiceValue;
    }

    public void setMinSuccessDiceValue(int minSuccessDiceValue) {
        this.minSuccessDiceValue = minSuccessDiceValue;
    }

    public List<DiceRoll> getDiceRolls() {
        return diceRolls;
    }

    public int getMinimumRolledDice() {
        return minimumRolledDice;
    }

    public void setMinimumRolledDice(int minimumRolledDice) {
        this.minimumRolledDice = minimumRolledDice;
    }

    public void setDiceRolls(List<DiceRoll> diceRolls) {
        this.diceRolls = diceRolls;
    }

    public int getCalculatedDicePool() {
        return calculatedDicePool;
    }

    public void setCalculatedDicePool(int calculatedDicePool) {
        this.calculatedDicePool = calculatedDicePool;
    }

    public List<UsableAsset> getSelectedUsableAssets() {
        return selectedUsableAssets;
    }

    public void setSelectedUsableAssets(List<UsableAsset> selectedUsableAssets) {
        this.selectedUsableAssets = selectedUsableAssets;
    }

    public void addUsableAsset(UsableAsset usableAsset) {
        usableAssets.add(usableAsset);
    }

    public List<UsableAsset> getUsableAssets() {
        return new ArrayList<>(usableAssets);
    }

    public void removeDisabledUsableAssets() {
        IterableUtils.removeIf(usableAssets, usableAsset -> !usableAsset.isIgnoreDisabled() && usableAsset.getCardInfo().isDisabled());
    }

    public void removeAllNonMagicalUsableAssets() {
        IterableUtils.removeIf(usableAssets, usableAsset ->
                usableAsset.getCardInfo() instanceof AssetInfo &&
                !((AssetInfo) usableAsset.getCardInfo()).getTraits().contains(AssetTrait.MAGICAL));
        IterableUtils.removeIf(usableAssets, usableAsset ->
                usableAsset.getCardInfo() instanceof ArtifactInfo &&
                        !((ArtifactInfo) usableAsset.getCardInfo()).getTraits().contains(AssetTrait.MAGICAL));
    }

    /** Magical Resistance: no bonuses from Spells or possessions with the Magical trait. */
    public void removeAllMagicalUsableAssets() {
        IterableUtils.removeIf(usableAssets, usableAsset -> {
            Object cardInfo = usableAsset.getCardInfo();
            if (cardInfo instanceof SpellInfo) {
                return true;
            }
            if (cardInfo instanceof AssetInfo) {
                return ((AssetInfo) cardInfo).getTraits().contains(AssetTrait.MAGICAL);
            }
            return cardInfo instanceof ArtifactInfo
                    && ((ArtifactInfo) cardInfo).getTraits().contains(AssetTrait.MAGICAL);
        });
    }

    public Stat getStat() {
        return stat;
    }

    public void setStat(Stat stat) {
        this.stat = stat;
    }

    public int getModifier() {
        return modifier;
    }

    public void setModifier(int modifier) {
        this.modifier = modifier;
    }


    public int getMinScoreToEndTest() {
        return minScoreToEndTest;
    }

    public void setMinScoreToEndTest(int minScoreToEndTest) {
        this.minScoreToEndTest = minScoreToEndTest;
    }

    public int getBaseStatValue() {
        return baseStatValue;
    }

    public void setBaseStatValue(int baseStatValue) {
        this.baseStatValue = baseStatValue;
    }

    public int getBonusStatValue() {
        return bonusStatValue;
    }

    public void setBonusStatValue(int bonusStatValue) {
        this.bonusStatValue = bonusStatValue;
    }

    public int getAdditionalDicesCount() {
        return additionalDicesCount;
    }

    public void setAdditionalDicesCount(int additionalDicesCount) {
        this.additionalDicesCount = additionalDicesCount;
    }

    public boolean isSuccessful() {
        return getScore() >= minScoreToBeSuccessful;
    }

    public boolean hasFailedDice() {
        for (DiceRoll diceRoll : diceRolls) {
            if (diceRoll.getScore() == DiceRoll.Score.BAD) {
                return true;
            }
        }
        return false;
    }

    public int getScore() {
        int returnValue = 0;
        for (DiceRoll diceRoll : diceRolls) {
            returnValue += diceRoll.getScore().getValue();
        }
        return returnValue + scoreBonus;
    }

    public int calculateDicePool() {
        int baseStatValue = getBaseStatValue();
        int bonusStatValue = getBonusStatValue();
        int modifier = getModifier();
        int additionalDicesCount = getAdditionalDicesCount();
        int assetStatBonus = 0;
        int assetDicePoolBonus = 0;
        for (UsableAsset usableAsset : getSelectedUsableAssets()) {
            if (usableAsset.getStatBonus() > assetStatBonus) {
                assetStatBonus = usableAsset.getStatBonus();
            }
            assetDicePoolBonus += usableAsset.getDicePoolBonus();
        }
        // Official FAQ, Core Mechanics: include additional dice BEFORE applying the minimum.
        // Strength 1, modifier -2, and +1 additional die still roll only one die.
        // A card such as Gambler's Dice can explicitly replace the normal minimum.
        return Math.max(minimumRolledDice, baseStatValue + bonusStatValue + modifier + assetStatBonus + assetDicePoolBonus + additionalDicesCount);
    }

    /** Matches the numeric ordering used by RerollDiceAction, without changing the original dice. */
    public boolean areLowestDiceFailures(int count) {
        if (diceRolls == null || count <= 0 || count > diceRolls.size()) return false;
        List<DiceRoll> ordered = new ArrayList<>(diceRolls);
        java.util.Collections.sort(ordered, (a, b) -> Integer.compare(a.getDiceValue(), b.getDiceValue()));
        for (int i = 0; i < count; i++) {
            if (ordered.get(i).getScore() != DiceRoll.Score.BAD) return false;
        }
        return true;
    }

    public int getSuccessRolls() {
        return count(diceRolls, diceRoll -> diceRoll.getScore() != DiceRoll.Score.BAD);
    }

    public boolean hasRolledAny4() {
        return Stream.anyMatch(getDiceRolls(), diceRoll -> diceRoll.getDiceValue() == 4);
    }

    public boolean hasRolledAny1() {
        return Stream.anyMatch(getDiceRolls(), diceRoll -> diceRoll.getDiceValue() == 1);
    }

    public boolean hasReachedMinScoreToEndTest() {
        return getProjectedScore() >= minScoreToEndTest;
    }

    /**
     * Blunderbuss: each 6 counts as 2 successes and each 1 cancels a success, applied only after rerolls.
     * Rerolls must judge the test by that outcome, otherwise a 1 is never offered for a reroll.
     */
    public void setPendingSixesDoubleOnesCancel(boolean pendingSixesDoubleOnesCancel) {
        this.pendingSixesDoubleOnesCancel = pendingSixesDoubleOnesCancel;
    }

    public boolean isPendingSixesDoubleOnesCancel() {
        return pendingSixesDoubleOnesCancel;
    }

    private int getProjectedScore() {
        if (!pendingSixesDoubleOnesCancel || diceRolls == null) {
            return getScore();
        }
        int diceScore = 0;
        int ones = 0;
        for (DiceRoll diceRoll : diceRolls) {
            int value = diceRoll.getScore().getValue();
            if (diceRoll.getDiceValue() == 6 && diceRoll.getScore() != DiceRoll.Score.BAD) {
                value = Math.max(value, DiceRoll.Score.VERY_GOOD.getValue());
            }
            if (diceRoll.getDiceValue() == 1) {
                ones++;
            }
            diceScore += value;
        }
        return diceScore - Math.min(ones, diceScore) + scoreBonus;
    }

    public boolean isCombat() {
        return isCombat;
    }

    public void setCombat(boolean combat) {
        isCombat = combat;
    }

    public void setScoreBonus(int scoreBonus) {
        this.scoreBonus = scoreBonus;
    }

    public int getScoreBonus() {
        return scoreBonus;
    }

    public void setMinScoreToBeSuccessful(int minScoreToBeSuccessful) {
        this.minScoreToBeSuccessful = minScoreToBeSuccessful;
    }
}
