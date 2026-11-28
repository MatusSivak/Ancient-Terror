package sk.sivak.eldritchhorror.core.eventlistener;

import org.junit.Test;
import sk.sivak.eldritchhorror.core.constants.MysteryCardId;
import sk.sivak.eldritchhorror.core.constants.asset.SilverTwilightRitualAsset;
import sk.sivak.eldritchhorror.core.constants.condition.ConditionBack;
import sk.sivak.eldritchhorror.core.constants.condition.ConditionId;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class IpContentIntegrityTest {

    private static final Pattern COLOR_TAG = Pattern.compile("\\[(#[A-Za-z0-9_]+)?\\]");
    private static final List<String> FORBIDDEN_TERMS = Arrays.asList(
            "silver twilight",
            "silver tiwilight",
            "carl sanford"
    );

    private static final List<String> ENCOUNTER_FILES = Arrays.asList(
            "encounter/research_CTHULHU.properties",
            "encounter/research_SHUB_NIGGURATH.properties",
            "encounter/research_YOG_SOTHOTH.properties",
            "encounter/research_AZATHOTH.properties",
            "encounter/rlyeh_risen.properties",
            "encounter/the_key_and_the_gate.properties",
            "encounter/void_between_worlds.properties"
    );

    @Test
    public void allConditionBacksHaveOriginalUniqueAsciiTextAndBalancedMarkup() throws Exception {
        Set<String> titles = new HashSet<>();
        Set<String> flavors = new HashSet<>();
        int count = 0;

        for (ConditionId id : ConditionId.values()) {
            for (int index = 1; ; index++) {
                Class<?> backClass;
                try {
                    backClass = Class.forName(id.getBackConditionClassName(index));
                } catch (ClassNotFoundException endOfDeck) {
                    break;
                }
                ConditionBack back = (ConditionBack) backClass.newInstance();
                String label = backClass.getSimpleName();

                assertNonBlankAsciiClean(label + ".title", back.getTitle());
                assertNonBlankAsciiClean(label + ".flavorText", back.getFlavorText());
                assertNonBlankAsciiClean(label + ".effectText", back.getEffectText());
                assertBalancedColorTags(label + ".title", back.getTitle());
                assertBalancedColorTags(label + ".flavorText", back.getFlavorText());
                assertBalancedColorTags(label + ".effectText", back.getEffectText());

                assertTrue("Duplicate condition back title in " + label + ": " + back.getTitle(),
                        titles.add(back.getTitle().trim().toLowerCase(Locale.ROOT)));
                assertTrue("Duplicate condition back flavor in " + label,
                        flavors.add(back.getFlavorText().trim().toLowerCase(Locale.ROOT)));
                count++;
            }
        }
        assertEquals(71, count);
    }

    @Test
    public void silverCircleRitualAssetHasCleanDisplayName() {
        String name = new SilverTwilightRitualAsset().getName();
        assertNonBlankAsciiClean("SilverTwilightRitualAsset.getName()", name);
    }

    @Test
    public void rewrittenEncountersAreValidAsciiWithBalancedMarkupAndNoProprietaryNames() throws IOException {
        for (String resource : ENCOUNTER_FILES) {
            Properties props = loadProperties(resource);
            assertFalse("Empty encounter file: " + resource, props.isEmpty());
            for (String key : props.stringPropertyNames()) {
                String value = props.getProperty(key);
                String label = resource + "#" + key;
                assertAsciiAndClean(label, value);
                assertBalancedColorTags(label, value);
                if (key.contains(".flavor")) {
                    assertFalse("Blank flavor value at " + label, value.trim().isEmpty());
                }
            }
        }
    }

    @Test
    public void epiloguesCoverAllMysteriesAndAreCleanAscii() throws IOException {
        Properties props = loadProperties("epilogue.properties");
        List<MysteryCardId[]> mysteryGroups = Arrays.asList(
                MysteryCardId.Yig.values(),
                MysteryCardId.Azathoth.values(),
                MysteryCardId.Cthulhu.values(),
                MysteryCardId.ShubNiggurath.values(),
                MysteryCardId.YogSothoth.values()
        );
        int mysteryCount = 0;
        for (MysteryCardId[] group : mysteryGroups) {
            for (MysteryCardId id : group) {
                String key = id.toString();
                String value = props.getProperty(key);
                assertNotNull("Missing epilogue for " + key, value);
                assertNonBlankAsciiClean("epilogue.properties#" + key, value);
                assertBalancedColorTags("epilogue.properties#" + key, value);
                mysteryCount++;
            }
        }
        assertEquals(34, mysteryCount);
        for (String key : props.stringPropertyNames()) {
            String value = props.getProperty(key);
            assertAsciiAndClean("epilogue.properties#" + key, value);
            assertBalancedColorTags("epilogue.properties#" + key, value);
        }
    }

    private static Properties loadProperties(String resourcePath) throws IOException {
        InputStream stream = Thread.currentThread().getContextClassLoader().getResourceAsStream(resourcePath);
        assertNotNull("Missing resource: " + resourcePath, stream);
        Properties props = new Properties();
        try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
            props.load(reader);
        }
        return props;
    }

    private static void assertNonBlankAsciiClean(String label, String text) {
        assertNotNull("Null text at " + label, text);
        assertFalse("Blank text at " + label, text.trim().isEmpty());
        assertAsciiAndClean(label, text);
    }

    private static void assertAsciiAndClean(String label, String text) {
        assertNotNull("Null text at " + label, text);
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            boolean valid = c == '\n' || c == '\r' || c == '\t' || (c >= 32 && c <= 126);
            assertTrue("Non-ASCII char (U+" + Integer.toHexString(c) + ") at " + label + " index " + i + ": " + text, valid);
        }
        String lower = text.toLowerCase(Locale.ROOT);
        for (String forbidden : FORBIDDEN_TERMS) {
            assertFalse("Forbidden proprietary term '" + forbidden + "' found at " + label, lower.contains(forbidden));
        }
    }

    private static void assertBalancedColorTags(String label, String text) {
        int depth = 0;
        Matcher matcher = COLOR_TAG.matcher(text);
        while (matcher.find()) {
            String color = matcher.group(1);
            if (color == null) {
                depth--;
                assertTrue("Unmatched closing [] tag at " + label + ": " + text, depth >= 0);
            } else {
                assertEquals("Non-uppercase color tag " + color + " at " + label,
                        color.toUpperCase(Locale.ROOT), color);
                depth++;
            }
        }
        assertEquals("Unclosed color tag at " + label + ": " + text, 0, depth);
    }
}
