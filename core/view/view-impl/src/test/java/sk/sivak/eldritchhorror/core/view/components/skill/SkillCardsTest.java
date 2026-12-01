package sk.sivak.eldritchhorror.core.view.components.skill;

import org.junit.Test;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;
import sk.sivak.eldritchhorror.core.constants.skill.SkillId;
import sk.sivak.eldritchhorror.core.constants.skill.SkillTrait;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class SkillCardsTest {

    @Test
    public void everySkillHasItsOwnCompactCardArtwork() throws Exception {
        File assetsDir = findAssetsDir();
        assertNotNull("Project assets directory must be available", assetsDir);
        Set<String> paths = new HashSet<>();
        for (SkillId skillId : SkillId.values()) {
            String path = skillId.getPicturePath();
            assertTrue("Shared artwork path for " + skillId, paths.add(path));
            assertFalse("Placeholder for " + skillId, SkillId.PLACEHOLDER_PICTURE.equals(path));
            File file = new File(assetsDir, path);
            assertTrue("Missing artwork for " + skillId, file.isFile());
            assertTrue("Oversized artwork for " + skillId, file.length() <= 150_000);
            BufferedImage image = ImageIO.read(file);
            assertNotNull("Unreadable artwork for " + skillId, image);
            assertEquals("Width for " + skillId, 700, image.getWidth());
            assertEquals("Height for " + skillId, 340, image.getHeight());
        }
    }

    @Test
    public void everyInvestigatorHasExactlyOneActionAndOneAbility() {
        Map<InvestigatorId, Set<SkillTrait>> traits = new EnumMap<>(InvestigatorId.class);
        for (SkillId skillId : SkillId.values()) {
            Set<SkillTrait> investigatorTraits = traits.get(skillId.getInvestigatorId());
            if (investigatorTraits == null) {
                investigatorTraits = new HashSet<>();
                traits.put(skillId.getInvestigatorId(), investigatorTraits);
            }
            assertTrue("Duplicate skill " + skillId, investigatorTraits.add(skillId.getTrait()));
            assertEquals(skillId.getInvestigatorId().name() + "_" + skillId.getTrait().name(), skillId.name());
        }
        assertEquals(InvestigatorId.values().length, traits.size());
        for (Set<SkillTrait> investigatorTraits : traits.values()) {
            assertEquals(2, investigatorTraits.size());
        }
    }

    @Test
    public void premiumInvestigatorsAreTheInAppPurchaseOnes() {
        int premium = 0;
        for (InvestigatorId id : InvestigatorId.values()) {
            if (id.isPremium()) {
                premium++;
            }
        }
        assertEquals(14, premium);
        assertFalse(InvestigatorId.THE_ROOKIE_COP.isPremium());
        assertTrue(InvestigatorId.THE_BOOTLEGGER.isPremium());
        assertTrue(InvestigatorId.THE_SALESMAN.isPremium());
        assertTrue(InvestigatorId.THE_DOCTOR.isPremium());
        assertTrue(InvestigatorId.THE_AVIATOR.isPremium());
    }

    @Test
    public void skillTextsAreLocalizedAndRenderable() throws Exception {
        File assetsDir = findAssetsDir();
        Set<Integer> titleGlyphs = assetsDir == null ? null : loadFontGlyphs(new File(assetsDir, "new_font/Libre Baskerville/hiero.fnt"));
        Set<Integer> traitGlyphs = assetsDir == null ? null : loadFontGlyphs(new File(assetsDir, "new_font/Cinzel/hiero.fnt"));
        Set<Integer> headerGlyphs = assetsDir == null ? null : loadFontGlyphs(new File(assetsDir, "new_font/Special_Elite/hiero.fnt"));

        for (String bundle : new String[]{"i18n/ui.properties", "i18n/ui_sk.properties"}) {
            Properties props = loadBundle(bundle);
            assertPresent(props, bundle, "combat.skills", null);
            for (SkillTrait trait : SkillTrait.values()) {
                String suffix = trait.name().toLowerCase();
                assertPresent(props, bundle, "card.skillTrait." + suffix, traitGlyphs);
                assertPresent(props, bundle, "cardsCollection.skills." + suffix, headerGlyphs);
            }
            for (SkillId skillId : SkillId.values()) {
                assertPresent(props, bundle, "skill." + skillId.getKeySuffix() + ".name", titleGlyphs);
                assertPresent(props, bundle, "investigator.special." + skillId.getKeySuffix(), null);
            }
        }
    }

    private static void assertPresent(Properties props, String bundle, String key, Set<Integer> glyphs) {
        String value = props.getProperty(key, "").trim();
        assertFalse("Missing " + key + " in " + bundle, value.isEmpty());
        if (glyphs == null) {
            return;
        }
        for (char ch : value.toCharArray()) {
            assertTrue("Missing glyph '" + ch + "' for " + key + " in " + bundle, glyphs.contains((int) ch));
        }
    }

    private static Properties loadBundle(String resource) throws Exception {
        Properties props = new Properties();
        try (InputStream in = SkillCardsTest.class.getClassLoader().getResourceAsStream(resource)) {
            assertNotNull("Missing resource " + resource, in);
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                props.load(reader);
            }
        }
        return props;
    }

    private static File findAssetsDir() {
        File dir = new File(System.getProperty("user.dir"));
        for (int i = 0; i < 6 && dir != null; i++) {
            File candidate = new File(dir, "assets");
            if (new File(candidate, "new_font/Libre Baskerville/hiero.fnt").isFile()) {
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
