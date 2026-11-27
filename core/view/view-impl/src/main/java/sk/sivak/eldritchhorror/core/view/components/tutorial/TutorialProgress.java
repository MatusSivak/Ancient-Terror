package sk.sivak.eldritchhorror.core.view.components.tutorial;

/**
 * Maps tutorial text keys to their chapter index (1..8) and localized title key
 * so the briefing dossier can render a clear progress bar and chapter header.
 */
public final class TutorialProgress {

    public static final int TOTAL_CHAPTERS = 8;

    public static final class Step {
        public final int chapter;
        public final int total;
        public final String titleKey;

        Step(int chapter, String titleKey) {
            this.chapter = chapter;
            this.total = TOTAL_CHAPTERS;
            this.titleKey = titleKey;
        }

        public float fraction() {
            return (float) chapter / (float) total;
        }
    }

    private TutorialProgress() {
    }

    public static Step forKey(String key) {
        if (key == null || !key.startsWith("tutorial.")) {
            return null;
        }
        if (key.startsWith("tutorial.intro.")
                || key.startsWith("tutorial.ancientOne.")
                || key.startsWith("tutorial.mystery.")) {
            return new Step(1, "tutorial.chapter.1");
        }
        if (key.startsWith("tutorial.investigator.")) {
            return new Step(2, "tutorial.chapter.2");
        }
        if (key.startsWith("tutorial.actionPhase.")) {
            return new Step(3, "tutorial.chapter.3");
        }
        if (key.startsWith("tutorial.encounterPhase.")) {
            return new Step(4, "tutorial.chapter.4");
        }
        if (key.startsWith("tutorial.mythosPhase.")) {
            return new Step(5, "tutorial.chapter.5");
        }
        if (key.startsWith("tutorial.actionPhase2.")
                || key.startsWith("tutorial.encounterPhase2.")
                || key.startsWith("tutorial.research.")) {
            return new Step(6, "tutorial.chapter.6");
        }
        if (key.startsWith("tutorial.actionPhase3.")) {
            return new Step(7, "tutorial.chapter.7");
        }
        if (key.startsWith("tutorial.encounterPhase3.")
                || key.startsWith("tutorial.mysteryEncounter.")
                || key.startsWith("tutorial.outro.")) {
            return new Step(8, "tutorial.chapter.8");
        }
        return null;
    }
}
