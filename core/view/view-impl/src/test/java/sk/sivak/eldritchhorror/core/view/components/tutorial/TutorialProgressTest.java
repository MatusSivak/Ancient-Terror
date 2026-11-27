package sk.sivak.eldritchhorror.core.view.components.tutorial;

import org.junit.Test;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

import static org.junit.Assert.*;

public class TutorialProgressTest {

    @Test
    public void everyNarratedTutorialKeyMapsToValidChapter() throws IOException {
        Properties props = new Properties();
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("i18n/ui.properties")) {
            assertNotNull(in);
            props.load(new InputStreamReader(in, StandardCharsets.UTF_8));
        }

        int mappedCount = 0;
        for (String key : props.stringPropertyNames()) {
            if (!key.startsWith("tutorial.")) continue;
            if (key.startsWith("tutorial.hint.") || key.startsWith("tutorial.chapter.")
                    || "tutorial.disabled.notAvailable".equals(key)) {
                assertNull("Non-narrated UI key should not map to a chapter: " + key,
                        TutorialProgress.forKey(key));
                continue;
            }
            TutorialProgress.Step step = TutorialProgress.forKey(key);
            assertNotNull("Missing chapter mapping for " + key, step);
            assertTrue(step.chapter >= 1 && step.chapter <= TutorialProgress.TOTAL_CHAPTERS);
            assertTrue("Missing title property " + step.titleKey, props.containsKey(step.titleKey));
            mappedCount++;
        }
        assertEquals(49, mappedCount);
    }

    @Test
    public void chalkboardPreferredHeightClampsShortAndLongBodies() {
        assertEquals(Chalkboard.MIN_CARD_HEIGHT, Chalkboard.computePreferredHeight(20f, true), 0.001f);
        assertEquals(Chalkboard.MAX_CARD_HEIGHT, Chalkboard.computePreferredHeight(400f, true), 0.001f);
        float mid = Chalkboard.computePreferredHeight(120f, true);
        assertTrue("Expected mid height between min and max, got " + mid,
                mid > Chalkboard.MIN_CARD_HEIGHT && mid < Chalkboard.MAX_CARD_HEIGHT);
    }

    @Test
    public void ignoresNonTutorialKeys() {
        assertNull(TutorialProgress.forKey(null));
        assertNull(TutorialProgress.forKey("azathoth.ending"));
        assertNull(TutorialProgress.forKey("dialog.ok"));
    }
}
