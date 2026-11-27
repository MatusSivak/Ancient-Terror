package sk.sivak.eldritchhorror.core.view.components.tutorial;

import org.junit.Test;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class TutorialI18nTest {

    private static final int MAX_CHALKBOARD_CHARS = 140;

    @Test public void englishAndSlovakTutorialKeysMatchAndFitChalkboard() throws Exception {
        Properties en = loadBundle("i18n/ui.properties");
        Properties sk = loadBundle("i18n/ui_sk.properties");

        Set<String> enKeys = tutorialKeys(en);
        Set<String> skKeys = tutorialKeys(sk);
        assertFalse("Expected tutorial keys in ui.properties", enKeys.isEmpty());
        assertEquals("English and Slovak tutorial keys must match", enKeys, skKeys);

        for (String key : enKeys) {
            String enValue = en.getProperty(key, "").trim();
            String skValue = sk.getProperty(key, "").trim();
            assertFalse("Blank EN value for " + key, enValue.isEmpty());
            assertFalse("Blank SK value for " + key, skValue.isEmpty());
            assertTrue("EN text too long for chalkboard (" + enValue.length() + "): " + key,
                    enValue.length() <= MAX_CHALKBOARD_CHARS);
            assertTrue("SK text too long for chalkboard (" + skValue.length() + "): " + key,
                    skValue.length() <= MAX_CHALKBOARD_CHARS);
        }
    }

    @Test public void tutorialTextsOnlyUseGlyphsPresentInBundledFonts() throws Exception {
        File assetsDir = findAssetsDir();
        if (assetsDir == null) return;

        Set<Integer> bodyGlyphs = loadFontGlyphs(new File(assetsDir, "new_font/Source Serif 4/hiero.fnt"));
        Set<Integer> hintGlyphs = loadFontGlyphs(new File(assetsDir, "new_font/Special_Elite/hiero.fnt"));

        for (String bundle : new String[]{"i18n/ui.properties", "i18n/ui_sk.properties"}) {
            Properties props = loadBundle(bundle);
            for (String key : tutorialKeys(props)) {
                String text = props.getProperty(key);
                Set<Integer> glyphs = key.startsWith("tutorial.hint.") ? hintGlyphs : bodyGlyphs;
                for (int i = 0; i < text.length(); i++) {
                    char ch = text.charAt(i);
                    if (ch == '\n' || ch == '\r') continue;
                    assertTrue("Missing glyph '" + ch + "' (U+" + Integer.toHexString(ch).toUpperCase()
                            + ") for " + key + " in " + bundle, glyphs.contains((int) ch));
                }
            }
        }
    }

    private static Properties loadBundle(String resource) throws Exception {
        Properties props = new Properties();
        try (InputStream in = TutorialI18nTest.class.getClassLoader().getResourceAsStream(resource)) {
            assertNotNull("Missing resource " + resource, in);
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                props.load(reader);
            }
        }
        return props;
    }

    private static Set<String> tutorialKeys(Properties props) {
        Set<String> keys = new HashSet<>();
        for (String name : props.stringPropertyNames()) {
            if (name.startsWith("tutorial.")) {
                keys.add(name);
            }
        }
        return keys;
    }

    private static File findAssetsDir() {
        File dir = new File(System.getProperty("user.dir"));
        for (int i = 0; i < 6 && dir != null; i++) {
            File candidate = new File(dir, "assets");
            if (new File(candidate, "new_font/Source Serif 4/hiero.fnt").isFile()) {
                return candidate;
            }
            dir = dir.getParentFile();
        }
        return null;
    }

    private static Set<Integer> loadFontGlyphs(File fontFile) throws Exception {
        Set<Integer> glyphs = new HashSet<>();
        Pattern charId = Pattern.compile("^char\\s+id=(\\d+)\\b");
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new FileInputStream(fontFile), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                Matcher m = charId.matcher(line);
                if (m.find()) {
                    glyphs.add(Integer.parseInt(m.group(1)));
                }
            }
        }
        return glyphs;
    }
}
