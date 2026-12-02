package sk.sivak.eldritchhorror.core.model.encounter;

import sk.sivak.eldritchhorror.core.constants.location.CitySpecialty;
import sk.sivak.eldritchhorror.core.constants.tracker.GoogleServicesHolder;
import sk.sivak.eldritchhorror.core.model.LocationEncounterDeckWrite;

import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class LocationEncounterDeck implements LocationEncounterDeckWrite {

    private static final int TOTAL_CARDS = 16;

    private final Map<CitySpecialty, List<DrawnCard>> specialtyDecks = new EnumMap<>(CitySpecialty.class);
    private final Map<String, List<Integer>> legacyDecks = new HashMap<>();

    @Override
    public void init() {
        specialtyDecks.clear();
        for (CitySpecialty specialty : CitySpecialty.values()) {
            List<DrawnCard> deck = buildSpecialtyDeck(specialty);
            Collections.shuffle(deck);
            specialtyDecks.put(specialty, deck);
        }

        if (!GoogleServicesHolder.isTutorialPassed()) {
            // Ensure Moscow's Improve Attribute encounter during the guided tutorial draws Istanbul #4 (Influence -1 -> improve any skill).
            List<DrawnCard> improveDeck = specialtyDecks.get(CitySpecialty.IMPROVE_ATTRIBUTE);
            improveDeck.add(0, new DrawnCard("ISTANBUL", 4));
        }

        legacyDecks.clear();
        String[] legacyNames = {
                "San Francisco", "Buenos Aires", "Arkham", "London", "Rome",
                "Istanbul", "Shanghai", "Tokyo", "Sydney",
                "Learn Skill", "Gain Artifact", "Gain Asset"
        };
        for (String name : legacyNames) {
            List<Integer> deck = new LinkedList<>();
            for (int i = 1; i <= TOTAL_CARDS; i++) {
                deck.add(i);
            }
            Collections.shuffle(deck);
            legacyDecks.put(name, deck);
        }
        if (!GoogleServicesHolder.isTutorialPassed()) {
            legacyDecks.get("Istanbul").add(0, 4);
        }
    }

    private List<DrawnCard> buildSpecialtyDeck(CitySpecialty specialty) {
        List<DrawnCard> cards = new LinkedList<>();
        switch (specialty) {
            case IMPROVE_ATTRIBUTE:
                addRange(cards, "SAN_FRANCISCO", TOTAL_CARDS);
                addRange(cards, "ISTANBUL", TOTAL_CARDS);
                addRange(cards, "ROME", TOTAL_CARDS);
                addRange(cards, "SHANGHAI", TOTAL_CARDS);
                addRange(cards, "SYDNEY", TOTAL_CARDS);
                break;
            case GAIN_SPELL:
                addRange(cards, "ARKHAM", TOTAL_CARDS);
                addRange(cards, "BUENOS_AIRES", TOTAL_CARDS);
                break;
            case DEFEAT_MONSTER:
                addRange(cards, "TOKYO", TOTAL_CARDS);
                break;
            case GAIN_CLUE:
                addRange(cards, "LONDON", TOTAL_CARDS);
                break;
            case LEARN_SKILL:
                addRange(cards, "LEARN_SKILL", TOTAL_CARDS);
                break;
            case GAIN_ARTIFACT:
                addRange(cards, "GAIN_ARTIFACT", TOTAL_CARDS);
                break;
            case GAIN_ASSET:
            default:
                addRange(cards, "GAIN_ASSET", TOTAL_CARDS);
                break;
        }
        return cards;
    }

    private void addRange(List<DrawnCard> target, String deckKey, int count) {
        for (int i = 1; i <= count; i++) {
            target.add(new DrawnCard(deckKey, i));
        }
    }

    @Override
    public DrawnCard drawSpecialtyCard(CitySpecialty specialty) {
        CitySpecialty key = specialty != null ? specialty : CitySpecialty.GAIN_ASSET;
        List<DrawnCard> deck = specialtyDecks.get(key);
        if (deck == null || deck.isEmpty()) {
            deck = buildSpecialtyDeck(key);
            Collections.shuffle(deck);
            specialtyDecks.put(key, deck);
        }
        return deck.remove(0);
    }

    @Override
    public Integer drawCard(String locationType) {
        List<Integer> deck = legacyDecks.get(locationType);
        if (deck == null) {
            throw new IllegalArgumentException("Unknown location encounter deck: " + locationType);
        }
        if (deck.isEmpty()) {
            for (int i = 1; i <= TOTAL_CARDS; i++) {
                deck.add(i);
            }
            Collections.shuffle(deck);
        }
        return deck.remove(0);
    }
}
