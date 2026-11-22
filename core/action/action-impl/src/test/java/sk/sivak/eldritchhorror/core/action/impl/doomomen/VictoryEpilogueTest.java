package sk.sivak.eldritchhorror.core.action.impl.doomomen;

import java.util.Properties;
import org.junit.Test;
import static org.junit.Assert.*;

public class VictoryEpilogueTest {
    @Test public void allYigMysteriesHaveVictoryFlavorInBothLanguages() {
        String previous = System.getProperty("ui.language");
        try {
            for (String language : new String[]{"en", "sk"}) {
                System.setProperty("ui.language", language);
                Properties epilogue = DisplayVictoryPaperAction.loadEpilogue();
                for (sk.sivak.eldritchhorror.core.constants.MysteryCardId.Yig mystery :
                        sk.sivak.eldritchhorror.core.constants.MysteryCardId.Yig.values()) {
                    assertNotNull(language + " " + mystery, epilogue.getProperty(mystery.toString()));
                    assertFalse(epilogue.getProperty(mystery.toString()).trim().isEmpty());
                }
            }
        } finally {
            if (previous == null) System.clearProperty("ui.language");
            else System.setProperty("ui.language", previous);
        }
    }
}
