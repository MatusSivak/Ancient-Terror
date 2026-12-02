package sk.sivak.eldritchhorror.core.view.components.card;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class BalancedTextWrapperTest {

    // Simple deterministic width model: 10px per character.
    private static final BalancedTextWrapper.WidthMeasurer MONO = text -> text.length() * 10f;

    @Test
    public void eliminatesOrphanWordOnDilettanteCard() {
        String text = "Once per round: an investigator gains a Debt Condition → they may discard it.";
        // Greedy width of 380px puts "it." alone on line 3 (37 + 36 + 3 chars).
        String wrapped = BalancedTextWrapper.wrap(text, MONO, 380f);
        String[] lines = wrapped.split("\n");
        assertEquals(3, lines.length);
        for (String line : lines) {
            assertTrue("Line exceeded maxWidth: " + line, MONO.measure(line) <= 380f);
            assertTrue("Orphan single-word line: " + line, line.split("\\s+").length >= 2);
        }
        assertFalse("Should not end with orphan 'it.'", lines[2].equals("it."));
    }

    @Test
    public void leavesShortSingleLineUnchanged() {
        String text = "Travel action → gain 1 Focus.";
        assertEquals(text, BalancedTextWrapper.wrap(text, MONO, 500f));
    }

    @Test
    public void preservesExplicitParagraphBreaks() {
        String text = "Test Lore.\nEach success → you or an investigator on your space recovers 1 Health.";
        String wrapped = BalancedTextWrapper.wrap(text, MONO, 380f);
        assertTrue(wrapped.startsWith("Test Lore.\n"));
        String[] lines = wrapped.split("\n");
        assertEquals(3, lines.length);
        for (String line : lines) {
            assertTrue("Line exceeded maxWidth: " + line, MONO.measure(line) <= 380f);
        }
    }
}
