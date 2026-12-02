package sk.sivak.eldritchhorror.core.constants.location;

import java.util.Arrays;
import java.util.List;

/**
 * Per-game specialty assigned to each of the 12 cities on the world map.
 * Each game randomly assigns the 6 special specialties to 6 cities and
 * {@link #GAIN_ASSET} to the remaining 6 cities.
 */
public enum CitySpecialty {
    IMPROVE_ATTRIBUTE("Improve Lore/Influence/Observation/Strength/Will", "map.citySpecialty.IMPROVE_ATTRIBUTE", true),
    LEARN_SKILL("Learn Skill", "map.citySpecialty.LEARN_SKILL", true),
    GAIN_SPELL("Gain Spells", "map.citySpecialty.GAIN_SPELL", true),
    DEFEAT_MONSTER("Defeat Monsters", "map.citySpecialty.DEFEAT_MONSTER", true),
    GAIN_CLUE("Gain Clues", "map.citySpecialty.GAIN_CLUE", true),
    GAIN_ARTIFACT("Gain Artifact", "map.citySpecialty.GAIN_ARTIFACT", true),
    GAIN_ASSET("Gain Assets", "map.citySpecialty.GAIN_ASSET", false);

    private final String defaultLabel;
    private final String i18nKey;
    private final boolean special;

    CitySpecialty(String defaultLabel, String i18nKey, boolean special) {
        this.defaultLabel = defaultLabel;
        this.i18nKey = i18nKey;
        this.special = special;
    }

    public String getDefaultLabel() {
        return defaultLabel;
    }

    public String getI18nKey() {
        return i18nKey;
    }

    public boolean isSpecial() {
        return special;
    }

    public static List<CitySpecialty> getSpecialTypes() {
        return Arrays.asList(
                IMPROVE_ATTRIBUTE,
                LEARN_SKILL,
                GAIN_SPELL,
                DEFEAT_MONSTER,
                GAIN_CLUE,
                GAIN_ARTIFACT
        );
    }
}
