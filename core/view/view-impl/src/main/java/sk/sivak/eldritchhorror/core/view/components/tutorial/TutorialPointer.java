package sk.sivak.eldritchhorror.core.view.components.tutorial;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import java8.features.function.Supplier;
import sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager;
import sk.sivak.eldritchhorror.core.view.components.card.CardTemplate;
import sk.sivak.eldritchhorror.core.view.game.InfoStage;
import sk.sivak.eldritchhorror.core.view.utils.ViewportLayout;

/** Screen-sized guidance, even when the highlighted target lives on the zooming map. */
public final class TutorialPointer extends Actor {
    private final Actor owner;
    private final Supplier<Actor> target;
    private final TouchBlocker blocker;
    private final Rectangle bounds = new Rectangle();
    private final Vector2 point = new Vector2();
    private final Color savedColor = new Color();
    private final boolean arrow;
    private float time;

    private TutorialPointer(Actor owner, Supplier<Actor> target, TouchBlocker blocker, boolean arrow) {
        this.owner = owner;
        this.target = target;
        this.blocker = blocker;
        this.arrow = arrow;
        setTouchable(Touchable.disabled);
    }

    public static TutorialPointer follow(Actor owner, Supplier<Actor> target) {
        TutorialPointer pointer = new TutorialPointer(owner, target, null, true);
        InfoStage.getTutorialGuideLayer().addActor(pointer);
        return pointer;
    }

    public static void highlight(TouchBlocker blocker, boolean arrow) {
        InfoStage.getTutorialGuideLayer().addActor(new TutorialPointer(blocker, () -> blocker, blocker, arrow));
    }

    @Override public void act(float delta) {
        super.act(delta);
        time += Math.min(delta, .1f);
        if (owner.getStage() == null) remove();
    }

    @Override public void draw(Batch batch, float parentAlpha) {
        Actor actor = target.get();
        if (actor == null || actor.getStage() == null || getStage() == null) return;
        if (actor.getStage() != getStage() && InfoStage.hasVisibleBigActor()) return;
        for (Actor parent = actor; parent != null; parent = parent.getParent()) {
            if (!parent.isVisible() || parent.getColor().a < .1f) return;
        }
        Rectangle area = blocker == null ? null : blocker.getWindowArea();
        if (blocker != null && (area == null || area.width <= 0 || area.height <= 0)) return;
        float x = area == null ? 0 : area.x;
        float y = area == null ? 0 : area.y;
        float actorWidth = actor instanceof CardTemplate ? CardTemplate.CARD_WIDTH : actor.getWidth();
        float actorHeight = actor instanceof CardTemplate ? CardTemplate.CARD_HEIGHT : actor.getHeight();
        float width = area == null ? actorWidth : area.width;
        float height = area == null ? actorHeight : area.height;
        float minX = Float.POSITIVE_INFINITY, minY = Float.POSITIVE_INFINITY;
        float maxX = Float.NEGATIVE_INFINITY, maxY = Float.NEGATIVE_INFINITY;
        for (int i = 0; i < 4; i++) {
            point.set(x + ((i & 1) == 0 ? 0 : width), y + ((i & 2) == 0 ? 0 : height));
            actor.getStage().stageToScreenCoordinates(actor.localToStageCoordinates(point));
            getStage().screenToStageCoordinates(point);
            minX = Math.min(minX, point.x);
            minY = Math.min(minY, point.y);
            maxX = Math.max(maxX, point.x);
            maxY = Math.max(maxY, point.y);
        }
        Viewport viewport = getStage().getViewport();
        boolean centered = viewport instanceof ExtendViewport;
        float screenLeft = centered ? ViewportLayout.left(viewport) : 0f;
        float screenRight = centered ? ViewportLayout.right(viewport) : getStage().getWidth();
        float screenBottom = centered ? ViewportLayout.bottom(viewport) : 0f;
        float screenTop = centered ? ViewportLayout.top(viewport) : getStage().getHeight();
        float screenWidth = screenRight - screenLeft, screenHeight = screenTop - screenBottom;
        if (maxX < screenLeft || maxY < screenBottom || minX > screenRight || minY > screenTop) return;
        // Full-stage openings are permissions, not a specific next click.
        if (maxX - minX > screenWidth * .8f || maxY - minY > screenHeight * .8f) return;
        bounds.set(minX, minY, maxX - minX, maxY - minY);
        savedColor.set(batch.getColor());
        float pulse = .5f + .5f * MathUtils.sin(time * 3.5f);
        batch.setColor(.03f, .06f, .05f, .85f * parentAlpha);
        frame(batch, bounds, 5, 2);
        batch.setColor(1f, .79f, .29f, (.72f + .28f * pulse) * parentAlpha);
        frame(batch, bounds, 2, 2);
        if (arrow) drawArrow(batch, screenLeft, screenRight, screenTop, pulse, parentAlpha);
        batch.setColor(savedColor);
    }

    private void drawArrow(Batch batch, float screenLeft, float screenRight, float screenTop, float pulse, float alpha) {
        float tipX, tipY, dx, dy;
        if (bounds.x < screenLeft + 110) {
            tipX = bounds.x + bounds.width + 9; tipY = bounds.y + bounds.height / 2; dx = 1; dy = 0;
        } else if (bounds.x + bounds.width > screenRight - 110) {
            tipX = bounds.x - 9; tipY = bounds.y + bounds.height / 2; dx = -1; dy = 0;
        } else if (bounds.y + bounds.height < screenTop - 85) {
            tipX = bounds.x + bounds.width / 2; tipY = bounds.y + bounds.height + 9; dx = 0; dy = 1;
        } else {
            tipX = bounds.x + bounds.width / 2; tipY = bounds.y - 9; dx = 0; dy = -1;
        }
        tipX += dx * pulse * 5;
        tipY += dy * pulse * 5;
        for (int pass = 0; pass < 2; pass++) {
            if (pass == 0) batch.setColor(.03f, .06f, .05f, .95f * alpha);
            else batch.setColor(1f, .85f, .42f, alpha);
            float thickness = pass == 0 ? 9 : 4;
            line(batch, tipX, tipY, tipX + dx * 43, tipY + dy * 43, thickness);
            line(batch, tipX, tipY, tipX + dx * 15 - dy * 13, tipY + dy * 15 + dx * 13, thickness);
            line(batch, tipX, tipY, tipX + dx * 15 + dy * 13, tipY + dy * 15 - dx * 13, thickness);
        }
    }

    private void frame(Batch batch, Rectangle r, float thickness, float padding) {
        float x = r.x - padding, y = r.y - padding, w = r.width + padding * 2, h = r.height + padding * 2;
        line(batch, x, y, x + w, y, thickness);
        line(batch, x + w, y, x + w, y + h, thickness);
        line(batch, x + w, y + h, x, y + h, thickness);
        line(batch, x, y + h, x, y, thickness);
    }

    private void line(Batch batch, float x, float y, float endX, float endY, float thickness) {
        Texture texture = CustomAssetManager.getTexture(CustomAssetManager.PURE_WHITE_BACKGROUND);
        float dx = endX - x, dy = endY - y;
        batch.draw(texture, x, y - thickness / 2, 0, thickness / 2,
                (float) Math.sqrt(dx * dx + dy * dy), thickness, 1, 1,
                MathUtils.atan2(dy, dx) * MathUtils.radiansToDegrees,
                0, 0, texture.getWidth(), texture.getHeight(), false, false);
    }
}
