package sk.sivak.eldritchhorror.core.view.components.card;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.utils.Align;

import static sk.sivak.eldritchhorror.core.view.utils.MarkupText.markupWithKeywords;

/**
 * Balances centered multi-line card descriptions so lines have even visual widths
 * and avoid single-word orphans (such as a trailing "it." on its own line).
 */
public final class BalancedTextWrapper {

    public interface WidthMeasurer {
        float measure(String text);
    }

    private BalancedTextWrapper() {
    }

    public static String wrap(String description, BitmapFont font, float fontScale, float maxWidth, String defaultHexColor) {
        if (description == null || description.isEmpty() || font == null || maxWidth <= 0f) {
            return description;
        }
        GlyphLayout layout = new GlyphLayout();
        boolean prevMarkup = font.getData().markupEnabled;
        float prevScaleX = font.getData().scaleX;
        float prevScaleY = font.getData().scaleY;
        font.getData().markupEnabled = true;
        font.getData().setScale(fontScale);
        try {
            WidthMeasurer measurer = line -> {
                layout.setText(font, markupWithKeywords(line, defaultHexColor), Color.WHITE, 0f, Align.left, false);
                return layout.width;
            };
            return wrap(description, measurer, maxWidth);
        } finally {
            font.getData().setScale(prevScaleX, prevScaleY);
            font.getData().markupEnabled = prevMarkup;
        }
    }

    public static String wrap(String description, WidthMeasurer measurer, float maxWidth) {
        if (description == null || description.isEmpty() || measurer == null || maxWidth <= 0f) {
            return description;
        }
        String[] paragraphs = description.split("\n", -1);
        StringBuilder result = new StringBuilder(description.length() + 8);
        for (int p = 0; p < paragraphs.length; p++) {
            if (p > 0) {
                result.append('\n');
            }
            result.append(wrapParagraph(paragraphs[p], measurer, maxWidth));
        }
        return result.toString();
    }

    private static String wrapParagraph(String paragraph, WidthMeasurer measurer, float maxWidth) {
        String trimmed = paragraph.trim();
        if (trimmed.isEmpty()) {
            return paragraph;
        }
        if (measurer.measure(trimmed) <= maxWidth) {
            return trimmed;
        }
        String[] words = trimmed.split("\\s+");
        int n = words.length;
        if (n <= 1) {
            return trimmed;
        }

        // Precompute exact measured width for every contiguous line [i..j).
        float[][] widths = new float[n][n + 1];
        for (int i = 0; i < n; i++) {
            StringBuilder sb = new StringBuilder();
            for (int j = i + 1; j <= n; j++) {
                if (j > i + 1) {
                    sb.append(' ');
                }
                sb.append(words[j - 1]);
                widths[i][j] = measurer.measure(sb.toString());
            }
        }

        // Compute minimum line count needed by greedy packing so we never add extra lines.
        int targetLines = countGreedyLines(widths, n, maxWidth);
        if (targetLines <= 1) {
            return trimmed;
        }

        // DP: dp[line][i] = min cost to place words [0..i) across exactly `line` lines.
        double[][] dp = new double[targetLines + 1][n + 1];
        int[][] prev = new int[targetLines + 1][n + 1];
        for (int l = 0; l <= targetLines; l++) {
            for (int i = 0; i <= n; i++) {
                dp[l][i] = Double.POSITIVE_INFINITY;
                prev[l][i] = -1;
            }
        }
        dp[0][0] = 0.0;

        // Ideal width is the total unwrapped width divided evenly across targetLines.
        float idealWidth = Math.min(maxWidth, widths[0][n] / targetLines);

        for (int l = 1; l <= targetLines; l++) {
            for (int j = l; j <= n; j++) {
                for (int i = l - 1; i < j; i++) {
                    if (Double.isInfinite(dp[l - 1][i])) {
                        continue;
                    }
                    float w = widths[i][j];
                    if (w > maxWidth && j - i > 1) {
                        continue;
                    }
                    double lineCost = computeLineCost(words, i, j, w, idealWidth, maxWidth, l == targetLines);
                    double total = dp[l - 1][i] + lineCost;
                    if (total < dp[l][j]) {
                        dp[l][j] = total;
                        prev[l][j] = i;
                    }
                }
            }
        }

        if (Double.isInfinite(dp[targetLines][n])) {
            return trimmed;
        }

        // Reconstruct optimal line breaks.
        String[] lines = new String[targetLines];
        int end = n;
        for (int l = targetLines; l >= 1; l--) {
            int start = prev[l][end];
            StringBuilder line = new StringBuilder();
            for (int k = start; k < end; k++) {
                if (k > start) {
                    line.append(' ');
                }
                line.append(words[k]);
            }
            lines[l - 1] = line.toString();
            end = start;
        }

        StringBuilder out = new StringBuilder(trimmed.length() + targetLines);
        for (int l = 0; l < targetLines; l++) {
            if (l > 0) {
                out.append('\n');
            }
            out.append(lines[l]);
        }
        return out.toString();
    }

    private static int countGreedyLines(float[][] widths, int n, float maxWidth) {
        int lines = 0;
        int i = 0;
        while (i < n) {
            int j = i + 1;
            while (j < n && widths[i][j + 1] <= maxWidth) {
                j++;
            }
            lines++;
            i = j;
        }
        return lines;
    }

    private static double computeLineCost(String[] words, int start, int end, float width,
                                          float idealWidth, float maxWidth, boolean isLastLine) {
        // Squared deviation from ideal even width keeps all centered lines visually balanced.
        double diff = (width - idealWidth) / maxWidth;
        double cost = diff * diff * 100.0;

        int wordCount = end - start;
        // Strongly penalize single-word orphans (especially short trailing words like "it.").
        if (wordCount == 1) {
            cost += isLastLine ? 80.0 : 25.0;
        }
        // Avoid dangling arrow at the very end of a non-final line.
        if (!isLastLine && "→".equals(words[end - 1])) {
            cost += 18.0;
        }
        // Slight typographic bonus for natural clause breaks (after ':' or before '→').
        if (!isLastLine && words[end - 1].endsWith(":")) {
            cost -= 4.0;
        }
        if (start > 0 && "→".equals(words[start])) {
            cost -= 4.0;
        }
        return cost;
    }
}
