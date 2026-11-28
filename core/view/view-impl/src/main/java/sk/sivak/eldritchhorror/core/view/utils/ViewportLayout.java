package sk.sivak.eldritchhorror.core.view.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static sk.sivak.eldritchhorror.core.constants.ViewProperties.VIEWPORT_HEIGHT;
import static sk.sivak.eldritchhorror.core.constants.ViewProperties.VIEWPORT_WIDTH;

/**
 * Shared helpers for filling arbitrary screen aspect ratios without letterbox bars while keeping
 * the logical 960x540 layout centered and edge-anchored HUD elements clear of display cutouts.
 */
public final class ViewportLayout {

    private static volatile int cutoutLeftPx;
    private static volatile int cutoutTopPx;
    private static volatile int cutoutRightPx;
    private static volatile int cutoutBottomPx;
    private static final List<Runnable> SAFE_AREA_LISTENERS = new CopyOnWriteArrayList<>();

    private ViewportLayout() {
    }

    /** Creates an {@link ExtendViewport} sized to the current graphics backbuffer, anchored at the 960x540 center. */
    public static ExtendViewport createCenteredViewport() {
        ExtendViewport viewport = new ExtendViewport(VIEWPORT_WIDTH, VIEWPORT_HEIGHT);
        if (Gdx.graphics != null && Gdx.graphics.getWidth() > 0 && Gdx.graphics.getHeight() > 0) {
            updateCentered(viewport, Gdx.graphics.getWidth(), Gdx.graphics.getHeight());
        } else {
            viewport.setWorldSize(VIEWPORT_WIDTH, VIEWPORT_HEIGHT);
            viewport.getCamera().position.set(VIEWPORT_WIDTH / 2f, VIEWPORT_HEIGHT / 2f, 0f);
            viewport.getCamera().update();
        }
        return viewport;
    }

    /** Creates an {@link ExtendViewport} for movable-camera stages (such as the world map). */
    public static ExtendViewport createWorldViewport() {
        ExtendViewport viewport = new ExtendViewport(VIEWPORT_WIDTH, VIEWPORT_HEIGHT);
        if (Gdx.graphics != null && Gdx.graphics.getWidth() > 0 && Gdx.graphics.getHeight() > 0) {
            viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), false);
        } else {
            viewport.setWorldSize(VIEWPORT_WIDTH, VIEWPORT_HEIGHT);
        }
        return viewport;
    }

    /** Updates a centered UI viewport so the logical [0..960] x [0..540] region stays centered on screen. */
    public static void updateCentered(Viewport viewport, int width, int height) {
        if (viewport == null || width <= 0 || height <= 0) return;
        viewport.update(width, height, false);
        Camera camera = viewport.getCamera();
        camera.position.set(VIEWPORT_WIDTH / 2f, VIEWPORT_HEIGHT / 2f, 0f);
        camera.update();
    }

    /** Updates a screen-origin viewport (e.g. {@code setFillParent(true)} layouts) whose visible region starts at (0, 0). */
    public static void updateOrigin(Viewport viewport, int width, int height) {
        if (viewport == null || width <= 0 || height <= 0) return;
        viewport.update(width, height, true);
    }

    /** Records physical display-cutout insets reported by Android and notifies listeners on the GL thread. */
    public static void setSystemCutoutInsetsPx(int leftPx, int topPx, int rightPx, int bottomPx) {
        int clampedLeft = Math.max(0, leftPx);
        int clampedTop = Math.max(0, topPx);
        int clampedRight = Math.max(0, rightPx);
        int clampedBottom = Math.max(0, bottomPx);
        if (clampedLeft == cutoutLeftPx && clampedTop == cutoutTopPx
                && clampedRight == cutoutRightPx && clampedBottom == cutoutBottomPx) {
            return;
        }
        cutoutLeftPx = clampedLeft;
        cutoutTopPx = clampedTop;
        cutoutRightPx = clampedRight;
        cutoutBottomPx = clampedBottom;
        Runnable notify = () -> {
            for (Runnable listener : SAFE_AREA_LISTENERS) {
                listener.run();
            }
        };
        if (Gdx.app != null) {
            Gdx.app.postRunnable(notify);
        } else {
            notify.run();
        }
    }

    public static Runnable addSafeAreaListener(Runnable listener) {
        SAFE_AREA_LISTENERS.add(listener);
        return () -> SAFE_AREA_LISTENERS.remove(listener);
    }

    public static float left(Viewport viewport) {
        if (viewport == null) return 0f;
        return VIEWPORT_WIDTH / 2f - viewport.getWorldWidth() / 2f;
    }

    public static float right(Viewport viewport) {
        if (viewport == null) return VIEWPORT_WIDTH;
        return VIEWPORT_WIDTH / 2f + viewport.getWorldWidth() / 2f;
    }

    public static float bottom(Viewport viewport) {
        if (viewport == null) return 0f;
        return VIEWPORT_HEIGHT / 2f - viewport.getWorldHeight() / 2f;
    }

    public static float top(Viewport viewport) {
        if (viewport == null) return VIEWPORT_HEIGHT;
        return VIEWPORT_HEIGHT / 2f + viewport.getWorldHeight() / 2f;
    }

    public static float width(Viewport viewport) {
        return viewport == null ? VIEWPORT_WIDTH : viewport.getWorldWidth();
    }

    public static float height(Viewport viewport) {
        return viewport == null ? VIEWPORT_HEIGHT : viewport.getWorldHeight();
    }

    public static float insetLeft(Viewport viewport) {
        return horizontalInsetWorld(viewport, cutoutLeftPx);
    }

    public static float insetRight(Viewport viewport) {
        return horizontalInsetWorld(viewport, cutoutRightPx);
    }

    public static float insetTop(Viewport viewport) {
        return verticalInsetWorld(viewport, cutoutTopPx);
    }

    public static float insetBottom(Viewport viewport) {
        return verticalInsetWorld(viewport, cutoutBottomPx);
    }

    public static float safeLeft(Viewport viewport) {
        return left(viewport) + insetLeft(viewport);
    }

    public static float safeRight(Viewport viewport) {
        return right(viewport) - insetRight(viewport);
    }

    public static float safeBottom(Viewport viewport) {
        return bottom(viewport) + insetBottom(viewport);
    }

    public static float safeTop(Viewport viewport) {
        return top(viewport) - insetTop(viewport);
    }

    public static boolean isOnScreen(Viewport viewport, float x, float y) {
        return x >= left(viewport) && x <= right(viewport)
                && y >= bottom(viewport) && y <= top(viewport);
    }

    /** Stretches a solid color curtain or full-screen effect across the entire visible viewport. */
    public static void fillViewport(Actor actor, Viewport viewport) {
        if (actor == null) return;
        actor.setBounds(left(viewport), bottom(viewport), width(viewport), height(viewport));
    }

    /** Scales an artwork {@link Image} aspect-preservingly so it covers the entire visible viewport without bars. */
    public static void coverViewport(Image image, Viewport viewport) {
        if (image == null) return;
        image.setScaling(Scaling.fill);
        image.setBounds(left(viewport), bottom(viewport), width(viewport), height(viewport));
        image.setOrigin(Align.center);
    }

    /** Updates an artwork {@link Image}'s size while preserving its current position (e.g. panning backgrounds). */
    public static void coverViewportSize(Image image, Viewport viewport) {
        if (image == null) return;
        image.setScaling(Scaling.fill);
        image.setSize(width(viewport), height(viewport));
        image.setOrigin(Align.center);
    }

    /** Centers a dialog or overlay inside the logical centered stage viewport. */
    public static void centerOnStage(Actor actor, Stage stage) {
        if (actor == null || stage == null) return;
        Viewport viewport = stage.getViewport();
        float centerX = viewport instanceof ExtendViewport
                ? VIEWPORT_WIDTH / 2f
                : stage.getWidth() / 2f;
        float centerY = viewport instanceof ExtendViewport
                ? VIEWPORT_HEIGHT / 2f
                : stage.getHeight() / 2f;
        actor.setPosition(
                Math.round(centerX - actor.getWidth() * actor.getScaleX() / 2f),
                Math.round(centerY - actor.getHeight() * actor.getScaleY() / 2f));
    }

    private static float horizontalInsetWorld(Viewport viewport, int insetPx) {
        if (viewport == null || insetPx <= 0 || viewport.getScreenWidth() <= 0) return 0f;
        float worldInset = insetPx * (viewport.getWorldWidth() / viewport.getScreenWidth());
        float maxInset = Math.max(0f, (viewport.getWorldWidth() - VIEWPORT_WIDTH * 0.7f) / 2f);
        return Math.min(worldInset, Math.max(maxInset, viewport.getWorldWidth() * 0.15f));
    }

    private static float verticalInsetWorld(Viewport viewport, int insetPx) {
        if (viewport == null || insetPx <= 0 || viewport.getScreenHeight() <= 0) return 0f;
        float worldInset = insetPx * (viewport.getWorldHeight() / viewport.getScreenHeight());
        float maxInset = Math.max(0f, (viewport.getWorldHeight() - VIEWPORT_HEIGHT * 0.7f) / 2f);
        return Math.min(worldInset, Math.max(maxInset, viewport.getWorldHeight() * 0.15f));
    }
}
