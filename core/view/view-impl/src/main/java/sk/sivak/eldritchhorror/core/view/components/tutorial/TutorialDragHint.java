package sk.sivak.eldritchhorror.core.view.components.tutorial;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import java8.features.function.Supplier;
import sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager;
import sk.sivak.eldritchhorror.core.view.components.card.CardTemplate;
import sk.sivak.eldritchhorror.core.view.game.InfoStage;

/**
 * Animated downward drag cue used during the tutorial's Acquire Assets step
 * to visually teach dragging a Reserve card into the investigator drop zone.
 */
public final class TutorialDragHint extends Actor {
    private static final float CYCLE_SECONDS = 1.45f;

    private final Actor owner;
    private final Supplier<Actor> source;
    private final Supplier<Actor> target;
    private final Supplier<Boolean> active;
    private final Vector2 startPoint = new Vector2();
    private final Vector2 endPoint = new Vector2();
    private final Vector2 corner = new Vector2();
    private final Color savedColor = new Color();
    private float time;

    private TutorialDragHint(Actor owner, Supplier<Actor> source, Supplier<Actor> target, Supplier<Boolean> active) {
        this.owner = owner;
        this.source = source;
        this.target = target;
        this.active = active;
        setTouchable(Touchable.disabled);
    }

    public static TutorialDragHint show(Actor owner, Supplier<Actor> source, Supplier<Actor> target, Supplier<Boolean> active) {
        TutorialDragHint hint = new TutorialDragHint(owner, source, target, active);
        InfoStage.getTutorialGuideLayer().addActor(hint);
        return hint;
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        time += Math.min(delta, 0.1f);
        if (owner.getStage() == null) {
            remove();
        }
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        if (active != null && !Boolean.TRUE.equals(active.get())) return;
        Actor src = source.get();
        Actor dst = target.get();
        if (src == null || dst == null || src.getStage() == null || dst.getStage() == null || getStage() == null) return;
        if (!isVisibleChain(src) || !isVisibleChain(dst)) return;

        float[] srcBounds = stageBounds(src);
        float[] dstBounds = stageBounds(dst);
        if (srcBounds == null || dstBounds == null) return;

        float x = (srcBounds[0] + srcBounds[2]) * 0.5f;
        float startY = srcBounds[1] + (srcBounds[3] - srcBounds[1]) * 0.25f;
        float endY = dstBounds[1] + (dstBounds[3] - dstBounds[1]) * 0.52f;
        if (startY - endY < 24f) return;

        float phase = (time % CYCLE_SECONDS) / CYCLE_SECONDS;
        float t = Interpolation.pow2Out.apply(Math.min(1f, phase / 0.78f));
        float fade = phase < 0.14f ? phase / 0.14f
                : phase > 0.78f ? Math.max(0f, (1f - phase) / 0.22f) : 1f;
        float curY = MathUtils.lerp(startY, endY, t);
        float alpha = parentAlpha * fade;

        savedColor.set(batch.getColor());
        Texture white = CustomAssetManager.getTexture(CustomAssetManager.PURE_WHITE_BACKGROUND);

        // Subtle dashed drop-zone highlight along target top/bottom edges
        float pulse = 0.5f + 0.5f * MathUtils.sin(time * 3.5f);
        batch.setColor(1f, 0.79f, 0.29f, (0.38f + 0.28f * pulse) * parentAlpha);
        drawDashedFrame(batch, white, dstBounds[0] + 4f, dstBounds[1] + 4f,
                (dstBounds[2] - dstBounds[0]) - 8f, (dstBounds[3] - dstBounds[1]) - 8f);

        // Animated drag trail from source down to current marker position
        if (startY - curY > 6f) {
            batch.setColor(0.03f, 0.06f, 0.05f, 0.75f * alpha);
            line(batch, white, x, startY, x, curY, 7f);
            batch.setColor(1f, 0.82f, 0.36f, 0.75f * alpha);
            line(batch, white, x, startY, x, curY, 3f);
        }

        // Gliding double chevron pointing downward
        for (int pass = 0; pass < 2; pass++) {
            if (pass == 0) batch.setColor(0.03f, 0.06f, 0.05f, 0.92f * alpha);
            else batch.setColor(1f, 0.86f, 0.44f, alpha);
            float thickness = pass == 0 ? 8f : 3.5f;
            drawChevronDown(batch, white, x, curY, 16f, 13f, thickness);
            drawChevronDown(batch, white, x, curY + 14f, 12f, 10f, thickness * 0.85f);
        }

        batch.setColor(savedColor);
    }

    private boolean isVisibleChain(Actor actor) {
        for (Actor cur = actor; cur != null; cur = cur.getParent()) {
            if (!cur.isVisible() || cur.getColor().a < 0.1f) return false;
        }
        return true;
    }

    private float[] stageBounds(Actor actor) {
        float w = actor instanceof CardTemplate ? CardTemplate.CARD_WIDTH : actor.getWidth();
        float h = actor instanceof CardTemplate ? CardTemplate.CARD_HEIGHT : actor.getHeight();
        if (w <= 0 || h <= 0) return null;
        float minX = Float.POSITIVE_INFINITY, minY = Float.POSITIVE_INFINITY;
        float maxX = Float.NEGATIVE_INFINITY, maxY = Float.NEGATIVE_INFINITY;
        for (int i = 0; i < 4; i++) {
            corner.set((i & 1) == 0 ? 0 : w, (i & 2) == 0 ? 0 : h);
            actor.getStage().stageToScreenCoordinates(actor.localToStageCoordinates(corner));
            getStage().screenToStageCoordinates(corner);
            minX = Math.min(minX, corner.x);
            minY = Math.min(minY, corner.y);
            maxX = Math.max(maxX, corner.x);
            maxY = Math.max(maxY, corner.y);
        }
        return new float[]{minX, minY, maxX, maxY};
    }

    private void drawChevronDown(Batch batch, Texture white, float tipX, float tipY, float halfW, float h, float thickness) {
        line(batch, white, tipX, tipY, tipX - halfW, tipY + h, thickness);
        line(batch, white, tipX, tipY, tipX + halfW, tipY + h, thickness);
    }

    private void drawDashedFrame(Batch batch, Texture white, float x, float y, float w, float h) {
        if (w <= 0 || h <= 0) return;
        float dash = 14f, gap = 10f, t = 2.2f;
        for (float px = x; px < x + w; px += dash + gap) {
            float seg = Math.min(dash, x + w - px);
            batch.draw(white, px, y, seg, t);
            batch.draw(white, px, y + h - t, seg, t);
        }
        for (float py = y; py < y + h; py += dash + gap) {
            float seg = Math.min(dash, y + h - py);
            batch.draw(white, x, py, t, seg);
            batch.draw(white, x + w - t, py, t, seg);
        }
    }

    private void line(Batch batch, Texture white, float x, float y, float endX, float endY, float thickness) {
        float dx = endX - x, dy = endY - y;
        batch.draw(white, x, y - thickness / 2f, 0f, thickness / 2f,
                (float) Math.sqrt(dx * dx + dy * dy), thickness, 1f, 1f,
                MathUtils.atan2(dy, dx) * MathUtils.radiansToDegrees,
                0, 0, white.getWidth(), white.getHeight(), false, false);
    }
}
