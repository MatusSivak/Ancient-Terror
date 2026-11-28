package sk.sivak.eldritchhorror.core.view.spell;

import org.junit.Test;
import sk.sivak.eldritchhorror.core.constants.asset.AssetId;
import sk.sivak.eldritchhorror.core.constants.spell.SpellBack;
import sk.sivak.eldritchhorror.core.constants.spell.SpellEffect;
import sk.sivak.eldritchhorror.core.constants.spell.SpellId;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class SpellBackFlavorTest {

    @Test
    public void everySpellBackCoversPassAndFailWithOriginalNonEmptyAsciiFlavor() throws Exception {
        Set<String> allFlavors = new HashSet<>();
        int checkedBacks = 0;

        for (SpellId spellId : SpellId.values()) {
            for (int variant = 1; variant <= 4; variant++) {
                String className = spellId.getSpellBackClassName(variant);
                SpellBack spellBack = (SpellBack) Class.forName(className).getDeclaredConstructor().newInstance();
                checkedBacks++;

                // Score 0 (fail) and scores 1..10 (pass) must all resolve to valid flavor text
                Set<Integer> seenEffectIds = new HashSet<>();
                for (int score = 0; score <= 10; score++) {
                    SpellEffect effect = spellBack.getSpellEffect(score);
                    assertNotNull(className + " returned null effect for score " + score, effect);
                    String flavor = effect.getFlavorText();
                    assertNotNull(className + " returned null flavor for score " + score, flavor);
                    assertEquals(className + " has leading/trailing whitespace: " + flavor, flavor.trim(), flavor);
                    assertFalse(className + " has empty flavor for score " + score, flavor.isEmpty());
                    assertTrue(className + " flavor should end with punctuation: " + flavor,
                            flavor.endsWith(".") || flavor.endsWith("!") || flavor.endsWith("?"));

                    if (seenEffectIds.add(effect.getSpellEffectId())) {
                        assertTrue("Duplicate flavor text across spell backs: " + flavor, allFlavors.add(flavor));
                    }
                }
                assertTrue(className + " should have at least 2 outcome tiers", seenEffectIds.size() >= 2);
            }
        }

        assertEquals(80, checkedBacks);
        assertEquals(213, allFlavors.size());
    }

    @Test
    public void everySpellAndAssetHasCardArtworkFile() {
        File assetsDir = findAssetsDir();
        if (assetsDir == null) return;

        for (SpellId spellId : SpellId.values()) {
            File file = new File(assetsDir, "card/spell/" + spellId.name() + ".jpg");
            assertTrue("Missing spell artwork: " + file.getPath(), file.isFile() && file.length() > 0);
        }
        for (AssetId assetId : AssetId.values()) {
            File file = new File(assetsDir, "card/asset/" + assetId.name() + ".jpg");
            assertTrue("Missing asset artwork: " + file.getPath(), file.isFile() && file.length() > 0);
        }
    }

    @Test
    public void spellBackFlavorTextsOnlyUseGlyphsInBundledTypewriterFonts() throws Exception {
        File assetsDir = findAssetsDir();
        if (assetsDir == null) return;

        Set<Integer> specialEliteGlyphs = loadFontGlyphs(new File(assetsDir, "new_font/Special_Elite/hiero.fnt"));
        Set<Integer> serifGlyphs = loadFontGlyphs(new File(assetsDir, "new_font/Source Serif 4/hiero.fnt"));

        for (SpellId spellId : SpellId.values()) {
            for (int variant = 1; variant <= 4; variant++) {
                String className = spellId.getSpellBackClassName(variant);
                SpellBack spellBack = (SpellBack) Class.forName(className).getDeclaredConstructor().newInstance();
                for (int score = 0; score <= 5; score++) {
                    String flavor = spellBack.getSpellEffect(score).getFlavorText();
                    for (int i = 0; i < flavor.length(); i++) {
                        char ch = flavor.charAt(i);
                        assertTrue("Missing Special Elite glyph '" + ch + "' in " + className,
                                specialEliteGlyphs.contains((int) ch));
                        assertTrue("Missing Source Serif glyph '" + ch + "' in " + className,
                                serifGlyphs.contains((int) ch));
                    }
                }
            }
        }
    }

    private static File findAssetsDir() {
        File dir = new File(System.getProperty("user.dir"));
        for (int i = 0; i < 6 && dir != null; i++) {
            File candidate = new File(dir, "assets");
            if (new File(candidate, "new_font/Special_Elite/hiero.fnt").isFile()) {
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
