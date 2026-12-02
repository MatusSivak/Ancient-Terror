package sk.sivak.eldritchhorror.core.view.components.investigator;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.scenes.scene2d.Group;

public class StatChart extends Group {
    public static final int RING_COUNT = 5;
    public static final float MAX_VITALITY = 10f;
    public static final float MAX_SKILL = 5f;
    private static final float ANIMATION_SPEED = 11f;

    private static final Color HEALTH = new Color(0xc55e59ff);
    private static final Color HEALTH_RIM = new Color(0xf08c87ff);
    private static final Color SANITY = new Color(0x658fcaff);
    private static final Color SANITY_RIM = new Color(0x9bc0f5ff);
    private static final Color SKILL = new Color(0x5d9c80ff);
    private static final Color SKILL_RIM = new Color(0x98d9baff);
    private static final Color PEAK_RIM = new Color(0xf5dc93ff);
    private static final Color GRID = new Color(0xd1bf8fff);

    private final ShapeRenderer renderer = new ShapeRenderer();
    private final Matrix4 transform = new Matrix4();
    private final float[] displayedRatios = new float[7];
    private final float[] targetRatios = new float[7];
    private final int[] targetValues = new int[7];
    private boolean hasData;
    private boolean initialized;

    public void init(StatChartData data) {
        if (data == null) {
            hasData = false;
            initialized = false;
            for (int i = 0; i < 7; i++) {
                displayedRatios[i] = 0f;
                targetRatios[i] = 0f;
                targetValues[i] = 0;
            }
            return;
        }
        int[] values = {data.getSanity(), data.getWill(), data.getLore(), data.getInfluence(),
                data.getObservation(), data.getStrength(), data.getHealth()};
        for (int i = 0; i < 7; i++) {
            targetValues[i] = values[i];
            float maximum = isVitalitySector(i) ? MAX_VITALITY : MAX_SKILL;
            targetRatios[i] = MathUtils.clamp(values[i] / maximum, 0f, 1f);
            if (!initialized) {
                displayedRatios[i] = targetRatios[i];
            }
        }
        hasData = true;
        initialized = true;
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        if (!hasData) {
            return;
        }
        float step = Math.min(1f, delta * ANIMATION_SPEED);
        for (int i = 0; i < 7; i++) {
            displayedRatios[i] = MathUtils.lerp(displayedRatios[i], targetRatios[i], step);
            if (Math.abs(displayedRatios[i] - targetRatios[i]) < 0.002f) {
                displayedRatios[i] = targetRatios[i];
            }
        }
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        float alpha = parentAlpha * getColor().a;
        batch.end();
        renderer.setProjectionMatrix(batch.getProjectionMatrix());
        renderer.setTransformMatrix(transform.set(batch.getTransformMatrix()).translate(getX(), getY(), 0));
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float radius = Math.min(getWidth(), getHeight()) * 0.49f;

        renderer.begin(ShapeRenderer.ShapeType.Filled);
        // Alternating subtle ring shading for readability across all 5 tiers.
        renderer.setColor(0.06f, 0.09f, 0.08f, alpha);
        for (int i = 0; i < 7; i++) triangle(cx, cy, radius, i);
        renderer.setColor(0.09f, 0.13f, 0.11f, alpha * 0.55f);
        for (int i = 0; i < 7; i++) triangle(cx, cy, radius * 4f / RING_COUNT, i);
        renderer.setColor(0.06f, 0.09f, 0.08f, alpha);
        for (int i = 0; i < 7; i++) triangle(cx, cy, radius * 3f / RING_COUNT, i);
        renderer.setColor(0.09f, 0.13f, 0.11f, alpha * 0.55f);
        for (int i = 0; i < 7; i++) triangle(cx, cy, radius * 2f / RING_COUNT, i);
        renderer.setColor(0.06f, 0.09f, 0.08f, alpha);
        for (int i = 0; i < 7; i++) triangle(cx, cy, radius * 1f / RING_COUNT, i);

        if (hasData) {
            for (int i = 0; i < 7; i++) {
                Color color = sectorColor(i);
                float sectorRadius = radius * displayedRatios[i];
                if (sectorRadius > 0.5f) {
                    renderer.setColor(color.r, color.g, color.b, alpha * 0.78f);
                    triangle(cx, cy, sectorRadius, i);
                }
            }
        }
        // Small center hub medallion.
        renderer.setColor(0.07f, 0.11f, 0.10f, alpha);
        for (int i = 0; i < 7; i++) triangle(cx, cy, radius * 0.08f, i);
        renderer.end();

        renderer.begin(ShapeRenderer.ShapeType.Line);
        // Five rings: one skill point or two health/sanity points per ring.
        for (int ring = 1; ring <= RING_COUNT; ring++) {
            float ringAlpha = ring == RING_COUNT ? 0.72f : ring == 2 ? 0.34f : 0.22f;
            renderer.setColor(GRID.r, GRID.g, GRID.b, alpha * ringAlpha);
            float r = radius * ring / RING_COUNT;
            for (int i = 0; i < 7; i++) {
                renderer.line(cx + dx(i) * r, cy + dy(i) * r,
                        cx + dx(i + 1) * r, cy + dy(i + 1) * r);
            }
        }
        renderer.setColor(GRID.r, GRID.g, GRID.b, alpha * 0.32f);
        for (int i = 0; i < 7; i++) {
            renderer.line(cx, cy, cx + dx(i) * radius, cy + dy(i) * radius);
        }
        // Highlighted rim along each filled wedge's outer edge.
        if (hasData) {
            for (int i = 0; i < 7; i++) {
                float sectorRadius = radius * displayedRatios[i];
                if (sectorRadius > 0.5f) {
                    Color rim = isPeakValue(i, targetValues[i]) ? PEAK_RIM : sectorRimColor(i);
                    renderer.setColor(rim.r, rim.g, rim.b, alpha * 0.95f);
                    renderer.line(cx + dx(i) * sectorRadius, cy + dy(i) * sectorRadius,
                            cx + dx(i + 1) * sectorRadius, cy + dy(i + 1) * sectorRadius);
                }
            }
        }
        renderer.setColor(GRID.r, GRID.g, GRID.b, alpha * 0.5f);
        float hubR = radius * 0.08f;
        for (int i = 0; i < 7; i++) {
            renderer.line(cx + dx(i) * hubR, cy + dy(i) * hubR,
                    cx + dx(i + 1) * hubR, cy + dy(i + 1) * hubR);
        }
        renderer.end();
        batch.begin();
    }

    private static boolean isVitalitySector(int sector) {
        return sector == 0 || sector == 6;
    }

    private static boolean isPeakValue(int sector, int value) {
        return isVitalitySector(sector) ? value >= 9 : value >= 5;
    }

    private static Color sectorColor(int sector) {
        return sector == 0 ? SANITY : sector == 6 ? HEALTH : SKILL;
    }

    private static Color sectorRimColor(int sector) {
        return sector == 0 ? SANITY_RIM : sector == 6 ? HEALTH_RIM : SKILL_RIM;
    }

    private void triangle(float cx, float cy, float radius, int sector) {
        renderer.triangle(cx, cy, cx + dx(sector) * radius, cy + dy(sector) * radius,
                cx + dx(sector + 1) * radius, cy + dy(sector + 1) * radius);
    }

    private static float dx(int sector) {
        return MathUtils.cosDeg(90f + sector * 360f / 7f);
    }

    private static float dy(int sector) {
        return MathUtils.sinDeg(90f + sector * 360f / 7f);
    }
}