package sk.sivak.eldritchhorror.core.view.map;

import org.junit.Test;
import sk.sivak.eldritchhorror.core.constants.location.CitySpecialty;
import sk.sivak.eldritchhorror.core.view.font.FontGlyphEnricher;
import sk.sivak.eldritchhorror.core.view.utils.MarkupText;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class CompositeMapTest {

    @Test public void fadesLocationLabelsByCameraDistance() {
        assertEquals(1f, CompositeMap.labelAlpha(0f), 0.001f);
        assertEquals(1f, CompositeMap.labelAlpha(50f), 0.001f);
        assertEquals(1f, CompositeMap.labelAlpha(75f), 0.001f);
        assertEquals(0.5f, CompositeMap.labelAlpha(112.5f), 0.001f);
        assertEquals(0f, CompositeMap.labelAlpha(150f), 0.001f);
        assertEquals(0f, CompositeMap.labelAlpha(400f), 0.001f);
        assertEquals(0f, CompositeMap.labelAlpha(400f, false), 0.001f);
        assertEquals(1f, CompositeMap.labelAlpha(0f, true), 0.001f);
        assertEquals(1f, CompositeMap.labelAlpha(400f, true), 0.001f);
        assertEquals(1f, CompositeMap.labelAlpha(1500f, true), 0.001f);
    }

    @Test public void genericCityOmitsSpecialtySubtitleWhileSpecialCitiesShowIt() {
        assertNull(CompositeMap.specialtySubtitleKey(null));
        assertNull(CompositeMap.specialtySubtitleKey(CitySpecialty.GAIN_ASSET));
        for (CitySpecialty specialty : CitySpecialty.values()) {
            if (specialty.isSpecial()) {
                assertEquals(specialty.getI18nKey(), CompositeMap.specialtySubtitleKey(specialty));
            } else {
                assertNull(CompositeMap.specialtySubtitleKey(specialty));
            }
        }
    }

    @Test public void improveAttributeLabelRendersAllFiveAttributeGlyphs() {
        String rendered = MarkupText.replaceColoredGlyphKeywords(CitySpecialty.IMPROVE_ATTRIBUTE.getDefaultLabel());
        assertTrue(rendered.startsWith("Improve "));
        for (String stat : new String[]{"Lore", "Influence", "Observation", "Strength", "Will"}) {
            assertFalse("Unreplaced stat keyword: " + stat, rendered.contains(stat));
            assertTrue("Missing glyph for " + stat, rendered.indexOf(FontGlyphEnricher.getGlyph(stat)) >= 0);
        }
    }
}
