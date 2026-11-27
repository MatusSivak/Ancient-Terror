package sk.sivak.eldritchhorror.core.view.components.tutorial;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import java8.features.function.Supplier;

import sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager;
import sk.sivak.eldritchhorror.core.view.components.card.CardTemplate;

public class TouchBlocker extends Group {

    private final Image[] images;
    private Supplier<Actor> windowActor;
    private Supplier<Rectangle> windowRectSupplier;
    private final Vector2 corner = new Vector2();
    private final Rectangle actorWindow = new Rectangle();
    private final Rectangle windowArea = new Rectangle();

    public TouchBlocker(int width, int height) {
        this(width, height, new TextureRegionDrawable(new TextureRegion(
                CustomAssetManager.getTexture(CustomAssetManager.PURE_WHITE_BACKGROUND))));
    }

    TouchBlocker(int width, int height, Drawable drawable) {
        setSize(width, height);
        images = new Image[8];
        for (int i = 0; i < 8; i++) {
            images[i] = new Image(drawable);
            images[i].getColor().a = 0f;
            images[i].setSize(width, height);
            addActor(images[i]);
        }
        setTouchable(Touchable.childrenOnly);
    }

    /** Resolve on every frame so token movement, scaling and wrapped map copies stay aligned. */
    public void followActor(Supplier<Actor> windowActor) {
        this.windowActor = windowActor;
        this.windowRectSupplier = null;
        updateActorWindow();
    }

    /** Resolve a dynamic local window every frame (e.g. nearest wrapped copy of a map location). */
    public void followWindow(Supplier<Rectangle> windowRectSupplier) {
        this.windowRectSupplier = windowRectSupplier;
        this.windowActor = null;
        updateActorWindow();
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        updateActorWindow();
    }

    private void updateActorWindow() {
        if (windowRectSupplier != null) {
            Rectangle rect = windowRectSupplier.get();
            enableWindow(rect == null ? actorWindow.set(0, 0, 0, 0) : rect);
            return;
        }
        if (windowActor == null) return;
        Actor actor = windowActor.get();
        if (actor == null || actor.getParent() == null || !isActorVisible(actor)) {
            enableWindow(actorWindow.set(0, 0, 0, 0));
            return;
        }
        float actorWidth = actor instanceof CardTemplate ? CardTemplate.CARD_WIDTH : actor.getWidth();
        float actorHeight = actor instanceof CardTemplate ? CardTemplate.CARD_HEIGHT : actor.getHeight();
        float minX = Float.POSITIVE_INFINITY, minY = Float.POSITIVE_INFINITY;
        float maxX = Float.NEGATIVE_INFINITY, maxY = Float.NEGATIVE_INFINITY;
        for (int i = 0; i < 4; i++) {
            corner.set((i & 1) == 0 ? 0 : actorWidth, (i & 2) == 0 ? 0 : actorHeight);
            stageToLocalCoordinates(actor.localToStageCoordinates(corner));
            minX = Math.min(minX, corner.x);
            minY = Math.min(minY, corner.y);
            maxX = Math.max(maxX, corner.x);
            maxY = Math.max(maxY, corner.y);
        }
        enableWindow(actorWindow.set(minX, minY, maxX - minX, maxY - minY));
    }

    private static boolean isActorVisible(Actor actor) {
        for (Actor current = actor; current != null; current = current.getParent()) {
            if (!current.isVisible() || current.getColor().a < 0.1f) {
                return false;
            }
        }
        return true;
    }

    public void enableWindow(Rectangle visibleArea) {
        windowArea.set(visibleArea);
        for (Image image : images) {
            image.setSize(0,0);
        }
        images[0].setPosition(0,0);
        images[0].setSize(visibleArea.getX(), visibleArea.getY());

        images[1].setPosition(visibleArea.getX(), 0);
        images[1].setSize(visibleArea.getWidth(), visibleArea.getY());

        images[2].setPosition(visibleArea.getX() + visibleArea.getWidth(), 0);
        images[2].setSize(getWidth() - visibleArea.getWidth() - visibleArea.getX(), visibleArea.getY());

        images[3].setPosition(0, visibleArea.getY());
        images[3].setSize(visibleArea.getX(), visibleArea.getHeight());

        images[4].setPosition(visibleArea.getX() + visibleArea.getWidth(), visibleArea.getY());
        images[4].setSize(getWidth()- visibleArea.getWidth() - visibleArea.getX(), visibleArea.getHeight());

        images[5].setPosition(0, 0 + visibleArea.getY() + visibleArea.getHeight());
        images[5].setSize(visibleArea.getX(), getHeight() - visibleArea.getY() - visibleArea.getHeight());

        images[6].setPosition(visibleArea.getX(), visibleArea.getY() + visibleArea.getHeight());
        images[6].setSize(visibleArea.getWidth(), getHeight() - visibleArea.getY() - visibleArea.getHeight());

        images[7].setPosition(visibleArea.getX() + visibleArea.getWidth(), visibleArea.getY() + visibleArea.getHeight());
        images[7].setSize(getWidth() - visibleArea.getWidth() - visibleArea.getX(), getHeight() - visibleArea.getY() - visibleArea.getHeight());
    }

    public Rectangle getWindowArea() {
        return windowArea;
    }

    public void setSemiTransparent() {
        for (Image image : images) {
            image.setColor(0,0,0,0.66f);
        }
    }

    public void setClickable() {
        setTouchable(Touchable.disabled);
    }
}
