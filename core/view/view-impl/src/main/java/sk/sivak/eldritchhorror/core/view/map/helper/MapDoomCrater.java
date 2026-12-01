package sk.sivak.eldritchhorror.core.view.map.helper;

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
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import sk.sivak.eldritchhorror.core.view.map.MapLightSource;
import sk.sivak.eldritchhorror.core.view.utils.EffectTextures;
import sk.sivak.eldritchhorror.core.view.utils.FastForwardAction;

import java.util.Random;

import static sk.sivak.eldritchhorror.core.constants.ViewProperties.MAP_WIDTH;
import static sk.sivak.eldritchhorror.core.constants.ViewProperties.NORMAL_ACTION_DURATION;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.GATE_SMOKE;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.getTexture;

/**
 * A persistent scorched crater left on the world map by a doom meteor. Fresh craters glow molten hot
 * and emit faint rising smoke before cooling into a smoldering scar; subsequent impacts briefly flare
 * existing craters across the planet.
 */
public final class MapDoomCrater extends Actor implements MapLightSource {

    private static final float COOL_DURATION = 4.5f;
    private static final float SMOKE_DURATION = 6.0f;
    private static final float PULSE_DURATION = 1.1f;
    private static final int CRACKS = 6;
    private static final int WISPS = 4;

    private static final Color MOLTEN = new Color(1f, .52f, .16f, 1f);
    private static final Color HOT = new Color(1f, .88f, .55f, 1f);
    private static final Color EMBER = new Color(.85f, .22f, .06f, 1f);
    private static final Color ASH_SMOKE = new Color(.18f, .15f, .14f, 1f);

    private final int craterId;
    private final float cx, cy, baseSize, rotation;
    private final Texture smoke = getTexture(GATE_SMOKE);
    private final Color lightColor = new Color(MOLTEN);
    private final Color tmp = new Color();

    private final float[] crackAngle = new float[CRACKS];
    private final float[] crackLen = new float[CRACKS];
    private final float[] crackBend = new float[CRACKS];
    private final float[] wispPhase = new float[WISPS];
    private final float[] wispDrift = new float[WISPS];

    private float age;
    private float pulseRemaining;
    private boolean coolingOut;

    public MapDoomCrater(int craterId, float centerX, float centerY, float size) {
        this.craterId = craterId;
        this.cx = centerX;
        this.cy = centerY;
        this.baseSize = size;

        int wrapped = (int) (((centerX % MAP_WIDTH) + MAP_WIDTH) % MAP_WIDTH);
        Random random = new Random(wrapped * 41L + (int) centerY * 29L + craterId * 13L);
        this.rotation = random.nextFloat() * 360f;

        for (int i = 0; i < CRACKS; i++) {
            crackAngle[i] = i * 360f / CRACKS + (random.nextFloat() - .5f) * 32f;
            crackLen[i] = size * (.24f + random.nextFloat() * .20f);
            crackBend[i] = (random.nextBoolean() ? 1f : -1f) * (size * (.03f + random.nextFloat() * .05f));
        }
        for (int i = 0; i < WISPS; i++) {
            wispPhase[i] = random.nextFloat();
            wispDrift[i] = (random.nextFloat() - .5f) * 28f;
        }

        setName("map-doom-crater-" + craterId);
        setTouchable(Touchable.disabled);
        getColor().a = 0f;
        addAction(new FastForwardAction<>(Actions.alpha(1f, .18f * NORMAL_ACTION_DURATION)));
    }

    public int getCraterId() {
        return craterId;
    }

    /** Briefly flares the crater's embers when another meteor strikes the planet. */
    public void pulse() {
        if (coolingOut) return;
        pulseRemaining = PULSE_DURATION;
    }

    /** Fades and removes this crater when doom retreats. */
    public void coolAndRemove() {
        if (coolingOut) return;
        coolingOut = true;
        clearActions();
        addAction(new FastForwardAction<>(Actions.sequence(
                Actions.alpha(0f, .85f * NORMAL_ACTION_DURATION, Interpolation.pow2Out),
                Actions.removeActor()
        )));
    }

    @Override public void act(float delta) {
        super.act(delta);
        age += delta;
        if (pulseRemaining > 0f) {
            pulseRemaining = Math.max(0f, pulseRemaining - delta);
        }
    }

    @Override protected void setStage(Stage stage) {
        super.setStage(stage);
        if (stage == null) clearActions();
    }

    /** Normalized heat level: 1 immediately after impact, cooling to ~0.18 smoldering embers, boosted on pulse. */
    private float heat() {
        float fresh = 1f - MathUtils.clamp(age / COOL_DURATION, 0f, 1f);
        float breathe = .16f + .06f * MathUtils.sin(age * 2.1f + rotation);
        float pulse = pulseRemaining > 0f ? .65f * (pulseRemaining / PULSE_DURATION) : 0f;
        return MathUtils.clamp(Math.max(breathe, fresh * fresh) + pulse, 0f, 1f);
    }

    @Override public float getMapLightStrength() {
        float alpha = getColor().a;
        if (alpha <= 0f) return 0f;
        return alpha * (.12f + .52f * heat());
    }

    @Override public float getMapLightRadius() {
        return baseSize * (.95f + .55f * heat());
    }

    @Override public Color getMapLightColor() {
        return lightColor.set(EMBER).lerp(MOLTEN, heat());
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

        float h = heat();

        // 1. Charred crater basin and rocky rim.
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        batch.setColor(1f, 1f, 1f, .92f * alpha);
        draw(batch, EffectTextures.crater(), cx, cy, baseSize, baseSize, rotation);

        // 2. Molten core and radiating glowing fissures.
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
        tmp.set(EMBER).lerp(MOLTEN, h);
        batch.setColor(tmp.r, tmp.g, tmp.b, (.32f + .58f * h) * alpha);
        float coreSize = baseSize * (.46f + .22f * h);
        draw(batch, EffectTextures.glow(), cx, cy, coreSize, coreSize, 0f);

        if (h > .25f) {
            float hotAlpha = MathUtils.clamp((h - .25f) / .75f, 0f, 1f);
            batch.setColor(HOT.r, HOT.g, HOT.b, .55f * hotAlpha * alpha);
            draw(batch, EffectTextures.glow(), cx, cy, coreSize * .45f, coreSize * .45f, 0f);
        }

        for (int i = 0; i < CRACKS; i++) {
            float angle = crackAngle[i];
            float len = crackLen[i];
            float midX = cx + MathUtils.cosDeg(angle) * len * .52f - MathUtils.sinDeg(angle) * crackBend[i];
            float midY = cy + MathUtils.sinDeg(angle) * len * .52f + MathUtils.cosDeg(angle) * crackBend[i];
            float endX = cx + MathUtils.cosDeg(angle) * len;
            float endY = cy + MathUtils.sinDeg(angle) * len;

            tmp.set(EMBER).lerp(HOT, h * .75f);
            batch.setColor(tmp.r, tmp.g, tmp.b, (.25f + .65f * h) * alpha);
            drawSegment(batch, EffectTextures.glow(), cx, cy, midX, midY, 5.5f + 4f * h);
            drawSegment(batch, EffectTextures.glow(), midX, midY, endX, endY, 3.5f + 2.5f * h);
        }

        // 3. Soft drifting smoke wisps while the impact is still fresh.
        if (age < SMOKE_DURATION && !coolingOut) {
            float smokeFade = 1f - MathUtils.clamp((age - SMOKE_DURATION * .55f) / (SMOKE_DURATION * .45f), 0f, 1f);
            batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
            for (int i = 0; i < WISPS; i++) {
                float cycle = (age * .45f + wispPhase[i]) % 1f;
                float x = cx + wispDrift[i] * cycle;
                float y = cy + cycle * (baseSize * .55f);
                float size = baseSize * (.26f + .48f * cycle);
                float a = .34f * MathUtils.sin(cycle * MathUtils.PI) * smokeFade * alpha;
                batch.setColor(ASH_SMOKE.r, ASH_SMOKE.g, ASH_SMOKE.b, a);
                draw(batch, smoke, x, y, size, size, rotation + cycle * 90f);
            }
        }

        batch.setBlendFunctionSeparate(src, dst, srcAlpha, dstAlpha);
        batch.setColor(previous);
    }

    private static void drawSegment(Batch batch, Texture texture, float x1, float y1, float x2, float y2, float thickness) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float length = (float) Math.sqrt(dx * dx + dy * dy);
        if (length < .5f) return;
        float angle = MathUtils.atan2(dy, dx) * MathUtils.radiansToDegrees;
        draw(batch, texture, (x1 + x2) * .5f, (y1 + y2) * .5f, length + thickness * .35f, thickness, angle);
    }

    private static void draw(Batch batch, Texture texture, float cx, float cy, float w, float h, float rotation) {
        batch.draw(texture, cx - w / 2f, cy - h / 2f, w / 2f, h / 2f, w, h, 1f, 1f, rotation,
                0, 0, texture.getWidth(), texture.getHeight(), false, false);
    }
}
