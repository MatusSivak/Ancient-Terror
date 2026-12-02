package sk.sivak.eldritchhorror.core.view.components.investigator;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager;

public class LabeledStatChart extends Group {

    private static final Color HEALTH_TEXT = new Color(0xf0a39fff);
    private static final Color SANITY_TEXT = new Color(0x9ec2f0ff);
    private static final Color SKILL_TEXT = new Color(0xf2e3baff);
    private static final Color PEAK_TEXT = new Color(0xffe699ff);
    private static final Color LOW_TEXT = new Color(0xa69e88ff);

    // Same counterclockwise sector order as StatChart, starting above the left side.
    private final Image[] statIcons = new Image[7];
    private final Label[] statValues = new Label[7];
    private final StatChart statChart;

    public LabeledStatChart() {
        this.statChart = new StatChart();
        addActor(statChart);
        String[] iconPaths = {
                CustomAssetManager.SANITY_ICON,
                "glyphs/will.png",
                "glyphs/lore.png",
                "glyphs/influence.png",
                "glyphs/observation.png",
                "glyphs/strength.png",
                CustomAssetManager.HEALTH_ICON
        };
        for (int i = 0; i < statIcons.length; i++) {
            Image icon = new Image(CustomAssetManager.getTexture(iconPaths[i]));
            icon.setScaling(Scaling.fit);
            statIcons[i] = icon;
            addActor(icon);
            Label value = new Label("", new Label.LabelStyle(
                    CustomAssetManager.getBitmapFontNew(CustomAssetManager.NEW_FONT_SOURCE_SERIF_4),
                    Color.WHITE));
            value.setAlignment(Align.left | Align.center);
            statValues[i] = value;
            addActor(value);
        }
    }

    public void init(StatChartData statChartData) {
        statChart.init(statChartData);
        int[] values = statChartData == null ? null : new int[]{
                statChartData.getSanity(), statChartData.getWill(), statChartData.getLore(),
                statChartData.getInfluence(), statChartData.getObservation(),
                statChartData.getStrength(), statChartData.getHealth()};
        for (int i = 0; i < statValues.length; i++) {
            if (values == null) {
                statValues[i].setText("");
            } else {
                statValues[i].setText(Integer.toString(values[i]));
                statValues[i].setColor(valueColor(i, values[i]));
            }
        }
    }

    private static Color valueColor(int sector, int value) {
        if (sector == 0) {
            return value >= 9 ? PEAK_TEXT : SANITY_TEXT;
        }
        if (sector == 6) {
            return value >= 9 ? PEAK_TEXT : HEALTH_TEXT;
        }
        if (value >= 5) {
            return PEAK_TEXT;
        }
        if (value <= 1) {
            return LOW_TEXT;
        }
        return SKILL_TEXT;
    }

    @Override
    protected void sizeChanged() {
        super.sizeChanged();
        float unit = Math.min(getWidth(), getHeight());
        float dialSize = unit * 0.64f;
        statChart.setSize(dialSize, dialSize);
        statChart.setPosition((getWidth() - dialSize) / 2f, (getHeight() - dialSize) / 2f);

        float iconSize = unit * 0.115f;
        float gap = unit * 0.022f;
        float valueWidth = unit * 0.11f;
        float badgeWidth = iconSize + gap + valueWidth;
        float labelRadius = unit * 0.43f;
        float centerX0 = getWidth() / 2f;
        float centerY0 = getHeight() / 2f;

        for (int i = 0; i < statIcons.length; i++) {
            float angle = 90f + (i + 0.5f) * 360f / statIcons.length;
            float cx = centerX0 + labelRadius * MathUtils.cosDeg(angle);
            float cy = centerY0 + labelRadius * MathUtils.sinDeg(angle);
            float left = cx - badgeWidth / 2f;

            Image icon = statIcons[i];
            icon.setSize(iconSize, iconSize);
            icon.setPosition(left, cy - iconSize / 2f);

            Label value = statValues[i];
            value.setFontScale(unit / 720f);
            value.setBounds(left + iconSize + gap, cy - iconSize / 2f, valueWidth, iconSize);
        }
    }

}
