package sk.sivak.eldritchhorror.core.action.impl.doomomen;

import java.util.Properties;
import org.junit.Test;
import sk.sivak.eldritchhorror.core.constants.MysteryCardId;
import static org.junit.Assert.*;

public class VictoryEpilogueTest {
    @Test public void allYigMysteriesHaveVictoryFlavorInBothLanguages() {
        String previous = System.getProperty("ui.language");
        try {
            for (String language : new String[]{"en", "sk"}) {
                System.setProperty("ui.language", language);
                Properties epilogue = DisplayVictoryPaperAction.loadEpilogue();
                for (MysteryCardId.Yig mystery : MysteryCardId.Yig.values()) {
                    assertNotNull(language + " " + mystery, epilogue.getProperty(mystery.toString()));
                    assertFalse(epilogue.getProperty(mystery.toString()).trim().isEmpty());
                }
            }
        } finally {
            if (previous == null) System.clearProperty("ui.language");
            else System.setProperty("ui.language", previous);
        }
    }

    @Test public void allAncientOneMysteriesHaveVictoryEpiloguesInBothLanguages() {
        String previous = System.getProperty("ui.language");
        try {
            MysteryCardId[][] groups = {
                    MysteryCardId.Azathoth.values(),
                    MysteryCardId.Cthulhu.values(),
                    MysteryCardId.ShubNiggurath.values(),
                    MysteryCardId.YogSothoth.values(),
                    MysteryCardId.Yig.values()
            };
            for (String language : new String[]{"en", "sk"}) {
                System.setProperty("ui.language", language);
                Properties epilogue = DisplayVictoryPaperAction.loadEpilogue();
                for (MysteryCardId[] group : groups) {
                    for (MysteryCardId mystery : group) {
                        assertNotNull("Missing " + language + " victory epilogue for " + mystery, epilogue.getProperty(mystery.toString()));
                        assertFalse("Blank " + language + " victory epilogue for " + mystery, epilogue.getProperty(mystery.toString()).trim().isEmpty());
                    }
                }
            }
        } finally {
            if (previous == null) System.clearProperty("ui.language");
            else System.setProperty("ui.language", previous);
        }
    }
}
