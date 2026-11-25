package sk.sivak.eldritchhorror.core.view.utils;

import sk.sivak.eldritchhorror.core.view.components.card.CardKeywords;
import sk.sivak.eldritchhorror.core.view.font.FontGlyphEnricher;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MarkupText {
    private static final String DICE_LIST = "[1-6](?:(?:,\\s*(?:(?:and|or)\\s+)?|\\s+(?:or|and)\\s+)[1-6])*";
    // Die results such as "5 or 6 →", "4, 5 or 6 →", "1 →", "On a 1 or 2:", "each 6 counts as" or "succeed on 4, 5 or 6".
    private static final Pattern DICE_RESULTS = Pattern.compile(
            "(?<![\\w+\\-])" + DICE_LIST + "(?= →)"
                    + "|(?<=\\b[Oo]n an? )" + DICE_LIST + "(?=[,:.])"
                    + "|(?<=\\bsucceed on |\\bsucceed only on )" + DICE_LIST + "(?![\\w])"
                    + "|(?<=\\b[Ee]ach )[1-6](?![\\w]| [A-Z])"
                    + "|(?<![\\w+\\-#])" + DICE_LIST + "(?:['’]s)?(?=\\s+counts? as (?:a )?success(?:es)?\\b)"
                    + "|(?<!\\[)\\[[1-6]\\]");
    private static final Pattern DICE_VALUE = Pattern.compile("[1-6]");
    private static final Pattern TRAIN_TICKETS = Pattern.compile("(?iu)(?<![\\p{L}\\p{N}_])(?:train\\s+tickets?|vlakov(?:ý\\s+lístok|é\\s+lístky|ých\\s+lístkov|ého\\s+lístka|ému\\s+lístku|ým\\s+lístkom))(?![\\p{L}\\p{N}_])");
    private static final Pattern SHIP_TICKETS = Pattern.compile("(?iu)(?<![\\p{L}\\p{N}_])(?:ship\\s+tickets?|lodn(?:ý\\s+lístok|é\\s+lístky|ých\\s+lístkov|ého\\s+lístka|ému\\s+lístku|ým\\s+lístkom))(?![\\p{L}\\p{N}_])");

    private static String replaceTicketKeywords(String text, String prefix, String suffix) {
        text = TRAIN_TICKETS.matcher(text).replaceAll(Matcher.quoteReplacement(prefix + FontGlyphEnricher.getGlyph("Train Ticket") + suffix));
        return SHIP_TICKETS.matcher(text).replaceAll(Matcher.quoteReplacement(prefix + FontGlyphEnricher.getGlyph("Ship Ticket") + suffix));
    }

    public static String replaceColoredTicketKeywords(String text) {
        return text == null ? null : replaceTicketKeywords(text, "[#FFFFFFFF]", "[]");
    }

    public static String replaceDiceResults(String text) {
        return replaceDiceResults(text, "", "");
    }

    private static String replaceDiceResults(String text, String glyphPrefix, String glyphSuffix) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        Matcher results = DICE_RESULTS.matcher(text);
        StringBuffer out = new StringBuffer();
        while (results.find()) {
            String result = results.group().replaceAll("['’]s$", "");
            if (result.startsWith("[")) result = result.substring(1, result.length() - 1);
            Matcher values = DICE_VALUE.matcher(result);
            StringBuffer list = new StringBuffer();
            while (values.find()) {
                char glyph = FontGlyphEnricher.getDiceGlyph(Integer.parseInt(values.group()));
                values.appendReplacement(list, Matcher.quoteReplacement(glyphPrefix + glyph + glyphSuffix));
            }
            values.appendTail(list);
            results.appendReplacement(out, Matcher.quoteReplacement(list.toString()));
        }
        results.appendTail(out);
        return out.toString();
    }

    public static String replaceGlyphKeywords(String text) {
        return replaceGlyphKeywords(text, "", "");
    }

    /** Preserve the icon artwork's colors when the surrounding text is tinted. */
    public static String replaceColoredGlyphKeywords(String text) {
        return replaceGlyphKeywords(text, "[#FFFFFFFF]", "[]");
    }

    private static String replaceGlyphKeywords(String text, String glyphPrefix, String glyphSuffix) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        text = replaceDiceResults(text, glyphPrefix, glyphSuffix);
        text = replaceTicketKeywords(text, glyphPrefix, glyphSuffix);
        for (CardKeywords cardKeywords : CardKeywords.values()) {
            String word = cardKeywords.getWord();
            if (FontGlyphEnricher.containsGlyph(word)) {
                // Match keywords, not fragments of names such as William or Focused.
                text = text.replaceAll(glyphKeywordPattern(cardKeywords), Matcher.quoteReplacement(
                        glyphPrefix + FontGlyphEnricher.getGlyph(word) + glyphSuffix));
            }
        }
        return text;
    }

    private static String glyphKeywordPattern(CardKeywords keyword) {
        String word = keyword.getWord();
        String pattern = "→".equals(word) ? Pattern.quote(word)
                : "(?<![\\p{L}\\p{N}_])" + Pattern.quote(word) + "(?![\\p{L}\\p{N}_])";
        // Sentence-opening modal verbs are prose, not the Will skill.
        if (keyword == CardKeywords.WILL) {
            pattern += "(?!\\s+(?i:you|we|they|he|she|it|I|there)\\b)";
        }
        return keyword == CardKeywords.RECKONING ? "(?i)" + pattern : pattern;
    }

    public static String replaceImproveSkillKeywords(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        for (CardKeywords cardKeywords : CardKeywords.values()) {
            String word = cardKeywords.getWord();
            if (FontGlyphEnricher.containsGlyph(word) && !"→".equals(word)) {
                text = text.replace("Improve " + word, "Improve [#FFFFFFFF]" + FontGlyphEnricher.getGlyph(word) + "[]");
            }
        }
        return text;
    }

    public static String markupWithKeywords(String description, String defaultColor) {
        return markupWithKeywords(description, defaultColor, null);
    }

    public static String markupWithKeywords(String description, String defaultColor, String markupColor) {
        description = "[#" + defaultColor + "]" + replaceDiceResults(description, "[#FFFFFFFF]", "[]");
        description = replaceTicketKeywords(description, "[#FFFFFFFF]", "[]");
        for (CardKeywords cardKeywords : CardKeywords.values()) {
            String word = cardKeywords.getWord();

            if (FontGlyphEnricher.containsGlyph(word)) {
                description = description.replaceAll(glyphKeywordPattern(cardKeywords),
                        Matcher.quoteReplacement("[#FFFFFFFF]" + FontGlyphEnricher.getGlyph(word) + "[]"));
                continue;
            }
            int fromIndex = 0;
            while (description.indexOf(word, fromIndex) != -1) {
                int index = description.indexOf(word, fromIndex);
                fromIndex = index + 12;
                description = description.substring(0, index) +
                        "[#" + (markupColor != null ? markupColor : cardKeywords.getColor()) + "]" +
                        cardKeywords.getWordReplacement() +
                        "[]" +
                        description.substring(index + word.length(), description.length());
            }
        }
        return description;
    }
}
