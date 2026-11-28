package sk.sivak.eldritchhorror.core.constants.mythos;

public class GreenMythosCard10 extends GreenMythosCard {

    public GreenMythosCard10() {
        setMythosDifficulty(MythosDifficulty.EASY);
        setTitle("A Stitch in the Breach");
        setFlavor("For a moment, the edges of the open gates become visible as loose threads. " +
                "One can be pulled shut. " +
                "Pulling away a breach attuned to the current omen strains the weave and draws the catastrophe closer; closing any other holds cleanly.");
        addInfo("[#GOOD]Choose one Gate and discard it[]\n" +
                "If the Gate represents the current Omen:\n" +
                "-[#BAD]Doom advances[]");
    }
}
