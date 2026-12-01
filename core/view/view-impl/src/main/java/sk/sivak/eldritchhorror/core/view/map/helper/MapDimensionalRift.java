package sk.sivak.eldritchhorror.core.view.map.helper;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.TemporalAction;
import sk.sivak.eldritchhorror.core.view.map.MapLightSource;
import sk.sivak.eldritchhorror.core.view.utils.EffectTextures;
import sk.sivak.eldritchhorror.core.view.utils.FastForwardAction;

import java.util.Random;

import static sk.sivak.eldritchhorror.core.constants.ViewProperties.MAP_WIDTH;
import static sk.sivak.eldritchhorror.core.constants.ViewProperties.NORMAL_ACTION_DURATION;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.GATE_SMOKE;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.getTexture;

/**
 * A dimensional rift that tears open on a map location in the gate's omen color: a jagged fissure
 * pulls in dark mist and arcane arcs before rupturing with a shockwave to reveal the gate.
 * All three wrapped world copies share the same seeded shape.
 */
public final class MapDimensionalRift extends Actor implements MapLightSource {

    /** Times are in units of {@code NORMAL_ACTION_DURATION}. */
    private static final float CHARGE = .68f;
    private static final float AFTERMATH = 1.45f;
    private static final int RIFT_POINTS = 7;
    private static final int WISPS = 10;
    private static final int SPARKS = 20;
    private static final int ARCS = 6;
    private static final int PUFFS = 10;
    private static final Color VOID = new Color(.06f, .04f, .1f, 1f);

    private final Texture smoke = getTexture(GATE_SMOKE);
    private final float cx, cy, scale;
    private final Color riftColor;
    private final Color brightColor;
    private final Color darkSmoke;
    private final Color tmp = new Color();
    private final boolean gentle;

    private final float[] riftX = new float[RIFT_POINTS];
    private final float[] riftY = new float[RIFT_POINTS];
    private final float[] wispAngle = new float[WISPS];
    private final float[] wispDist = new float[WISPS];
    private final float[] wispSpin = new float[WISPS];
    private final float[] sparkAngle = new float[SPARKS];
    private final float[] sparkDist = new float[SPARKS];
    private final float[] sparkLife = new float[SPARKS];
    private final float[] arcAngle = new float[ARCS];
    private final float[] arcLen = new float[ARCS];
    private final float[] arcBend = new float[ARCS];
    private final float[] puffAngle = new float[PUFFS];
    private final float[] puffDist = new float[PUFFS];
    private final float[] puffSize = new float[PUFFS];
    private final float[] puffLife = new float[PUFFS];

    private float clock;

    public MapDimensionalRift(float centerX, float centerY, Color gateTint) {
        cx = centerX;
        cy = centerY;
        scale = Math.max(.001f, NORMAL_ACTION_DURATION);
        riftColor = new Color(gateTint != null ? gateTint : Color.CYAN);
        brightColor = new Color(riftColor).lerp(Color.WHITE, .62f);
        darkSmoke = new Color(VOID).lerp(riftColor, .28f);
        gentle = Gdx.app != null && Gdx.app.getPreferences("AncientTerror.xml").getBoolean("strobe_disabled", false);

        int wrapped = (int) (((centerX % MAP_WIDTH) + MAP_WIDTH) % MAP_WIDTH);
        Random random = new Random(wrapped * 53L + (int) centerY * 17L);

        // Build a jagged tear centered on (cx, cy), tilted slightly off vertical.
        float tilt = 62f + (random.nextFloat() - .5f) * 44f;
        float cos = MathUtils.cosDeg(tilt);
        float sin = MathUtils.sinDeg(tilt);
        float perpX = -sin;
        float perpY = cos;
        float halfLen = 96f;
        for (int i = 0; i < RIFT_POINTS; i++) {
            float u = (float) i / (RIFT_POINTS - 1) * 2f - 1f; // -1 .. 1
            float edgeTaper = 1f - u * u;
            float jag = (i == 0 || i == RIFT_POINTS - 1) ? 0f : (random.nextFloat() - .5f) * 26f * edgeTaper;
            riftX[i] = cos * (u * halfLen) + perpX * jag;
            riftY[i] = sin * (u * halfLen) + perpY * jag;
        }

        for (int i = 0; i < WISPS; i++) {
            wispAngle[i] = i * 360f / WISPS + (random.nextFloat() - .5f) * 22f;
            wispDist[i] = 115f + random.nextFloat() * 75f;
            wispSpin[i] = random.nextFloat() * 360f;
        }
        for (int i = 0; i < SPARKS; i++) {
            sparkAngle[i] = i * 360f / SPARKS + (random.nextFloat() - .5f) * 16f;
            sparkDist[i] = 120f + random.nextFloat() * 190f;
            sparkLife[i] = .36f + random.nextFloat() * .38f;
        }
        for (int i = 0; i < ARCS; i++) {
            arcAngle[i] = i * 360f / ARCS + (random.nextFloat() - .5f) * 30f;
            arcLen[i] = 75f + random.nextFloat() * 65f;
            arcBend[i] = (random.nextBoolean() ? 1f : -1f) * (12f + random.nextFloat() * 18f);
        }
        for (int i = 0; i < PUFFS; i++) {
            puffAngle[i] = i * 360f / PUFFS + (random.nextFloat() - .5f) * 24f;
            puffDist[i] = 85f + random.nextFloat() * 85f;
            puffSize[i] = 72f + random.nextFloat() * 54f;
            puffLife[i] = .85f + random.nextFloat() * .45f;
        }

        setName("map-dimensional-rift");
        setTouchable(Touchable.disabled);
        addAction(new FastForwardAction<>(new TemporalAction((CHARGE + AFTERMATH) * scale) {
            @Override protected void update(float percent) { clock = percent * getDuration(); }
            @Override protected void end() { remove(); }
        }));
    }

    /** Real seconds from rift start until the tear snaps open and the gate emerges. */
    public static float openTime() {
        return CHARGE * NORMAL_ACTION_DURATION;
    }

    @Override protected void setStage(Stage stage) {
        super.setStage(stage);
        if (stage == null) clearActions();
    }

    private float time() {
        return clock / scale;
    }

    public boolean hasOpened() {
        return time() >= CHARGE;
    }

    @Override public float getMapLightStrength() {
        float t = time();
        float alpha = getColor().a;
        if (t < CHARGE) {
            float k = t / CHARGE;
            float flicker = .88f + .12f * MathUtils.sin(t * 47f);
            return alpha * (.15f + .55f * k * k) * flicker * (gentle ? .6f : 1f);
        }
        float k = (t - CHARGE) / .65f;
        if (k >= 1f) return 0f;
        return alpha * (gentle ? .5f : 1f) * (1f - k) * (1f - k);
    }

    @Override public float getMapLightRadius() {
        float t = time();
        if (t < CHARGE) {
            return 165f + 75f * (t / CHARGE);
        }
        return 240f + 135f * Interpolation.pow2Out.apply(Math.min(1f, (t - CHARGE) / .24f));
    }

    @Override public Color getMapLightColor() {
        float t = time();
        if (t >= CHARGE) {
            float k = MathUtils.clamp((t - CHARGE) / .35f, 0f, 1f);
            return tmp.set(riftColor).lerp(Color.WHITE, .45f * (1f - k));
        }
        return riftColor;
    }

    @Override public Vector2 getMapLightCenter(Vector2 out) {
        return out.set(cx, cy);
    }

    @Override public void draw(Batch batch, float parentAlpha) {
        float alpha = parentAlpha * getColor().a;
        if (alpha <= 0f) return;
        float previous = batch.getPackedColor();
        int src = batch.getBlendSrcFunc(), dst = batch.getBlendDstFunc();
        int srcAlpha = batch.getBlendSrcFuncAlpha(), dstAlpha = batch.getBlendDstFuncAlpha();
        float t = time();

        if (t < CHARGE) {
            float k = t / CHARGE;
            batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
            drawInwardWisps(batch, k, alpha);
            batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
            drawRiftHalo(batch, k, 1f, t, alpha);
            batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
            drawRiftVoid(batch, k, 1f, alpha);
            batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
            drawRiftCore(batch, k, 1f, t, alpha);
            drawArcaneArcs(batch, k, t, alpha);
        } else {
            float rt = t - CHARGE;
            batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
            drawOutwardSmoke(batch, rt, alpha);
            float seamFade = Math.max(0f, 1f - rt / .42f);
            if (seamFade > 0f) {
                batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
                drawRiftHalo(batch, 1f, seamFade, t, alpha);
                batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
                drawRiftVoid(batch, 1f, seamFade, alpha);
            }
            batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
            if (seamFade > 0f) drawRiftCore(batch, 1f, seamFade, t, alpha);
            drawRupture(batch, rt, alpha);
        }

        batch.setBlendFunctionSeparate(src, dst, srcAlpha, dstAlpha);
        batch.setColor(previous);
    }

    /** Dark smoke wisps spiral inward as reality is pulled into the forming tear. */
    private void drawInwardWisps(Batch batch, float k, float alpha) {
        float pull = Interpolation.pow2In.apply(k);
        float fadeIn = Math.min(1f, k / .2f);
        for (int i = 0; i < WISPS; i++) {
            float angle = wispAngle[i] + k * 70f;
            float dist = wispDist[i] * (1f - pull * .88f);
            float x = cx + MathUtils.cosDeg(angle) * dist;
            float y = cy + MathUtils.sinDeg(angle) * dist * .82f;
            float size = 86f * (1f - .5f * pull);
            batch.setColor(darkSmoke.r, darkSmoke.g, darkSmoke.b, .38f * fadeIn * (1f - .3f * pull) * alpha);
            draw(batch, smoke, x, y, size, size, wispSpin[i] - k * 140f);
        }
    }

    /** Dark core seam of the tear in reality. */
    private void drawRiftVoid(Batch batch, float openProgress, float fade, float alpha) {
        float grow = Interpolation.pow2Out.apply(Math.min(1f, openProgress / .65f));
        float widen = 18f + 30f * Interpolation.pow2In.apply(openProgress);
        batch.setColor(VOID.r, VOID.g, VOID.b, .92f * fade * alpha);
        for (int i = 0; i < RIFT_POINTS - 1; i++) {
            float x1 = cx + riftX[i] * grow;
            float y1 = cy + riftY[i] * grow;
            float x2 = cx + riftX[i + 1] * grow;
            float y2 = cy + riftY[i + 1] * grow;
            float segScale = 1f - Math.abs(((i + .5f) / (RIFT_POINTS - 1)) * 2f - 1f) * .45f;
            drawSegment(batch, EffectTextures.glow(), x1, y1, x2, y2, widen * segScale);
        }
    }

    /** Soft omen-colored outer aura around the forming tear. */
    private void drawRiftHalo(Batch batch, float openProgress, float fade, float t, float alpha) {
        float grow = Interpolation.pow2Out.apply(Math.min(1f, openProgress / .65f));
        float flicker = .85f + .15f * MathUtils.sin(t * 53f) * MathUtils.cos(t * 31f);
        float haloWidth = (36f + 44f * openProgress) * flicker;

        float haloSize = 155f + 115f * openProgress;
        batch.setColor(riftColor.r, riftColor.g, riftColor.b, .55f * fade * flicker * alpha);
        draw(batch, EffectTextures.glow(), cx, cy, haloSize, haloSize, 0f);

        for (int i = 0; i < RIFT_POINTS - 1; i++) {
            float x1 = cx + riftX[i] * grow;
            float y1 = cy + riftY[i] * grow;
            float x2 = cx + riftX[i + 1] * grow;
            float y2 = cy + riftY[i + 1] * grow;
            float taper = 1f - Math.abs(((i + .5f) / (RIFT_POINTS - 1)) * 2f - 1f) * .35f;

            batch.setColor(riftColor.r, riftColor.g, riftColor.b, .82f * fade * alpha);
            drawSegment(batch, EffectTextures.glow(), x1, y1, x2, y2, haloWidth * taper);
        }
    }

    /** White-hot glowing fissure core running through the dark tear. */
    private void drawRiftCore(Batch batch, float openProgress, float fade, float t, float alpha) {
        float grow = Interpolation.pow2Out.apply(Math.min(1f, openProgress / .65f));
        float flicker = .88f + .12f * MathUtils.sin(t * 53f) * MathUtils.cos(t * 31f);
        float coreWidth = (10f + 14f * openProgress) * flicker;
        for (int i = 0; i < RIFT_POINTS - 1; i++) {
            float x1 = cx + riftX[i] * grow;
            float y1 = cy + riftY[i] * grow;
            float x2 = cx + riftX[i + 1] * grow;
            float y2 = cy + riftY[i + 1] * grow;
            float taper = 1f - Math.abs(((i + .5f) / (RIFT_POINTS - 1)) * 2f - 1f) * .35f;

            batch.setColor(brightColor.r, brightColor.g, brightColor.b, .95f * fade * alpha);
            drawSegment(batch, EffectTextures.glow(), x1, y1, x2, y2, coreWidth * taper);
        }
    }

    /** Flickering arcane lightning tendrils crackling around the fissure as it charges. */
    private void drawArcaneArcs(Batch batch, float k, float t, float alpha) {
        if (k < .18f) return;
        float intensity = MathUtils.clamp((k - .18f) / .82f, 0f, 1f);
        float strobe = gentle ? .5f : 1f;
        for (int i = 0; i < ARCS; i++) {
            float phase = (t * 9f + i * 1.37f) % 1f;
            if (phase > .55f) continue;
            float pulse = (1f - phase / .55f) * intensity * strobe;
            float angle = arcAngle[i] + MathUtils.sin(t * 17f + i) * 14f;
            float len = arcLen[i] * (.45f + .65f * intensity);
            float midX = cx + MathUtils.cosDeg(angle) * len * .5f - MathUtils.sinDeg(angle) * arcBend[i];
            float midY = cy + MathUtils.sinDeg(angle) * len * .5f + MathUtils.cosDeg(angle) * arcBend[i];
            float endX = cx + MathUtils.cosDeg(angle) * len;
            float endY = cy + MathUtils.sinDeg(angle) * len;

            batch.setColor(brightColor.r, brightColor.g, brightColor.b, .8f * pulse * alpha);
            drawSegment(batch, EffectTextures.glow(), cx, cy, midX, midY, 8f);
            drawSegment(batch, EffectTextures.glow(), midX, midY, endX, endY, 6f);
        }
    }

    /** Subtle omen-tinted mist billowing out as the gate emerges. */
    private void drawOutwardSmoke(Batch batch, float rt, float alpha) {
        for (int i = 0; i < PUFFS; i++) {
            float k = rt / puffLife[i];
            if (k >= 1f) continue;
            float dist = puffDist[i] * Interpolation.pow3Out.apply(k);
            float x = cx + MathUtils.cosDeg(puffAngle[i]) * dist;
            float y = cy + MathUtils.sinDeg(puffAngle[i]) * dist * .82f;
            float size = puffSize[i] * (.55f + .85f * Interpolation.pow2Out.apply(k));
            float a = .55f * (float) Math.pow(1f - k, 1.6f) * Math.min(1f, rt / .04f);
            batch.setColor(darkSmoke.r, darkSmoke.g, darkSmoke.b, a * alpha);
            draw(batch, smoke, x, y, size, size, puffAngle[i] + k * 70f);
        }
    }

    /** Flash, twin harmonic shockwave rings, and outward arcane sparks when the rift snaps open. */
    private void drawRupture(Batch batch, float rt, float alpha) {
        float strobe = gentle ? .45f : 1f;

        float flash = rt / .45f;
        if (flash < 1f) {
            float radius = 65f + 195f * Interpolation.pow2Out.apply(Math.min(1f, rt / .22f));
            float a = (1f - flash) * (1f - flash) * strobe * alpha;
            batch.setColor(riftColor.r, riftColor.g, riftColor.b, a);
            draw(batch, EffectTextures.glow(), cx, cy, radius * 2f, radius * 2f, 0f);
            batch.setColor(1f, 1f, 1f, a * .9f);
            draw(batch, EffectTextures.glow(), cx, cy, radius * .68f, radius * .68f, 0f);
        }

        // Primary shockwave ring.
        float wave1 = rt / .58f;
        if (wave1 < 1f) {
            float radius = 38f + 310f * Interpolation.pow3Out.apply(wave1);
            tmp.set(brightColor).lerp(riftColor, .45f);
            batch.setColor(tmp.r, tmp.g, tmp.b, .88f * (float) Math.pow(1f - wave1, 1.5f) * strobe * alpha);
            draw(batch, EffectTextures.ring(), cx, cy, radius * 2f, radius * 2f, 0f);
        }

        // Secondary harmonic ring slightly behind the first.
        float wave2 = (rt - .1f) / .52f;
        if (wave2 > 0f && wave2 < 1f) {
            float radius = 26f + 220f * Interpolation.pow3Out.apply(wave2);
            batch.setColor(riftColor.r, riftColor.g, riftColor.b, .6f * (float) Math.pow(1f - wave2, 1.6f) * strobe * alpha);
            draw(batch, EffectTextures.ring(), cx, cy, radius * 2f, radius * 2f, 0f);
        }

        // Outward arcane sparks.
        for (int i = 0; i < SPARKS; i++) {
            float k = rt / sparkLife[i];
            if (k >= 1f) continue;
            float dist = sparkDist[i] * Interpolation.pow2Out.apply(k);
            float x = cx + MathUtils.cosDeg(sparkAngle[i]) * dist;
            float y = cy + MathUtils.sinDeg(sparkAngle[i]) * dist;
            tmp.set(brightColor).lerp(riftColor, k);
            batch.setColor(tmp.r, tmp.g, tmp.b, (1f - k) * alpha);
            draw(batch, EffectTextures.glow(), x, y, 36f * (1f - k) + 8f, 8f, sparkAngle[i]);
        }
    }

    private static void drawSegment(Batch batch, Texture texture, float x1, float y1, float x2, float y2, float thickness) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float length = (float) Math.sqrt(dx * dx + dy * dy);
        if (length < .5f) return;
        float angle = MathUtils.atan2(dy, dx) * MathUtils.radiansToDegrees;
        draw(batch, texture, (x1 + x2) * .5f, (y1 + y2) * .5f, length * 1.45f + thickness * .8f, thickness, angle);
    }

    private static void draw(Batch batch, Texture texture, float cx, float cy, float w, float h, float rotation) {
        batch.draw(texture, cx - w / 2f, cy - h / 2f, w / 2f, h / 2f, w, h, 1f, 1f, rotation,
                0, 0, texture.getWidth(), texture.getHeight(), false, false);
    }
}
