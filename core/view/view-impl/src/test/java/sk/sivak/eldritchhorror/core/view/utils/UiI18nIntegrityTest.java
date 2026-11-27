package sk.sivak.eldritchhorror.core.view.utils;

import org.junit.Test;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class UiI18nIntegrityTest {

    // Detects '?' embedded inside a word or replacing an arrow (e.g. "s?kromia", "Pass ? gain")
    private static final Pattern CORRUPTED_QUESTION_MARK =
            Pattern.compile("(\\p{L}\\?\\p{L}|\\p{L}\\?\\s+\\p{Ll}|\\s\\?\\s)");

    @Test
    public void englishAndSlovakUiBundlesHaveMatchingKeysAndNoCorruptedDiacritics() throws Exception {
        Properties en = loadBundle("i18n/ui.properties");
        Properties sk = loadBundle("i18n/ui_sk.properties");

        Set<String> enKeys = en.stringPropertyNames();
        Set<String> skKeys = sk.stringPropertyNames();
        assertEquals("ui.properties and ui_sk.properties must have identical keys", enKeys, skKeys);

        for (String key : enKeys) {
            String enValue = en.getProperty(key, "");
            String skValue = sk.getProperty(key, "");
            assertFalse("Corrupted '?' in ui.properties [" + key + "]: " + enValue,
                    CORRUPTED_QUESTION_MARK.matcher(enValue).find());
            assertFalse("Corrupted '?' in ui_sk.properties [" + key + "]: " + skValue,
                    CORRUPTED_QUESTION_MARK.matcher(skValue).find());
        }
    }

    private static Properties loadBundle(String resource) throws Exception {
        Properties props = new Properties();
        try (InputStream in = UiI18nIntegrityTest.class.getClassLoader().getResourceAsStream(resource)) {
            assertNotNull("Missing resource " + resource, in);
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                props.load(reader);
            }
        }
        return props;
    }
}
