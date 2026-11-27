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
        assertEquals(48, mappedCount);
    }

    @Test
    public void ignoresNonTutorialKeys() {
        assertNull(TutorialProgress.forKey(null));
        assertNull(TutorialProgress.forKey("azathoth.ending"));
        assertNull(TutorialProgress.forKey("dialog.ok"));
    }
}
