package sk.sivak.eldritchhorror.core.view.components.tutorial;

import org.junit.Test;
import sk.sivak.eldritchhorror.core.constants.ancientone.AncientOneId;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

import static org.junit.Assert.*;

public class AncientOneEndingDialogTest {

    private static final String[] ANCIENT_ONE_KEYS = {
            "azathoth", "yig", "cthulhu", "shubNiggurath", "yogSothoth"
    };

    private static final String[] DEFEAT_ART_FILES = {
            "azathoth-ending-art.jpg",
            "yig-ending-art-v2.jpg",
            "cthulhu-ending-art.jpg",
            "shub-niggurath-ending-art.jpg",
            "yog-sothoth-ending-art.jpg"
    };

    @Test
    public void allAncientOnesRouteToIllustratedEndingDialog() {
        for (String key : ANCIENT_ONE_KEYS) {
            assertTrue("Missing ending dialog routing for " + key,
                    AncientOneEndingDialog.isEndingTextKey("ancientOne." + key + ".endGame"));
        }
        assertFalse(AncientOneEndingDialog.isEndingTextKey("tutorial.intro.welcome"));
        assertFalse(AncientOneEndingDialog.isEndingTextKey(null));
    }

    @Test
    public void allAncientOnesHaveLocalizedEndingCopyWithoutChalkboardMarkup() throws Exception {
        for (String bundle : new String[]{"i18n/ui.properties", "i18n/ui_sk.properties"}) {
            Properties props = loadBundle(bundle);
            for (String key : ANCIENT_ONE_KEYS) {
                String prefix = "ancientOne." + key;
                String endGame = props.getProperty(prefix + ".endGame");
                assertNotNull(bundle + " missing " + prefix + ".endGame", endGame);
                assertFalse(bundle + " blank " + prefix + ".endGame", endGame.trim().isEmpty());
                assertFalse(bundle + " still contains chalkboard [RED] markup for " + key, endGame.contains("[RED]"));
                for (String suffix : new String[]{".ending.subtitle", ".ending.title", ".ending.defeat", ".ending.continue"}) {
                    String val = props.getProperty(prefix + suffix);
                    assertNotNull(bundle + " missing " + prefix + suffix, val);
                    assertFalse(bundle + " blank " + prefix + suffix, val.trim().isEmpty());
                }
            }
        }
    }

    @Test
    public void allAncientOnesHaveDefeatAndVictoryArtwork() {
        File assetsDir = resolveAssetsDir();
        for (String artFile : DEFEAT_ART_FILES) {
            File file = new File(assetsDir, "ancient_one/" + artFile);
            assertTrue("Missing defeat artwork: " + file.getPath(), file.isFile() && file.length() > 0);
        }
        for (AncientOneId id : AncientOneId.values()) {
            File file = new File(assetsDir, "ancient_one/victory/" + id.name() + ".jpg");
            assertTrue("Missing victory artwork: " + file.getPath(), file.isFile() && file.length() > 0);
        }
    }

    private static File resolveAssetsDir() {
        File dir = new File("assets");
        if (dir.isDirectory()) return dir;
        File current = new File(System.getProperty("user.dir"));
        while (current != null) {
            File candidate = new File(current, "assets");
            if (candidate.isDirectory()) return candidate;
            current = current.getParentFile();
        }
        throw new AssertionError("Could not locate assets directory from " + System.getProperty("user.dir"));
    }

    private static Properties loadBundle(String resource) throws Exception {
        Properties props = new Properties();
        try (InputStream in = AncientOneEndingDialogTest.class.getClassLoader().getResourceAsStream(resource)) {
            assertNotNull("Missing resource " + resource, in);
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                props.load(reader);
            }
        }
        return props;
    }
}
