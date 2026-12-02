package sk.sivak.eldritchhorror.core.model;

import sk.sivak.eldritchhorror.core.constants.location.CitySpecialty;

public interface LocationEncounterDeckWrite {

    void init();

    Integer drawCard(String locationType);

    DrawnCard drawSpecialtyCard(CitySpecialty specialty);

    final class DrawnCard {
        private final String deckKey;
        private final int page;

        public DrawnCard(String deckKey, int page) {
            this.deckKey = deckKey;
            this.page = page;
        }

        public String getDeckKey() {
            return deckKey;
        }

        public int getPage() {
            return page;
        }
    }
}
