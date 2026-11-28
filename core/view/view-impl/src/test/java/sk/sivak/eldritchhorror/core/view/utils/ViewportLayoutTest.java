package sk.sivak.eldritchhorror.core.view.utils;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.BaseDrawable;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;
import static sk.sivak.eldritchhorror.core.constants.ViewProperties.VIEWPORT_HEIGHT;
import static sk.sivak.eldritchhorror.core.constants.ViewProperties.VIEWPORT_WIDTH;

public class ViewportLayoutTest {

    @Before
    @After
    public void resetCutoutInsets() {
        ViewportLayout.setSystemCutoutInsetsPx(0, 0, 0, 0);
    }

    private static ExtendViewport headlessViewport() {
        OrthographicCamera camera = new OrthographicCamera() {
            @Override public void update() {}
            @Override public void update(boolean updateFrustum) {}
        };
        return new ExtendViewport(VIEWPORT_WIDTH, VIEWPORT_HEIGHT, camera) {
            @Override
            public void apply(boolean centerCamera) {
                getCamera().viewportWidth = getWorldWidth();
                getCamera().viewportHeight = getWorldHeight();
                if (centerCamera) {
                    getCamera().position.set(getWorldWidth() / 2f, getWorldHeight() / 2f, 0f);
                }
            }
        };
    }

    @Test
    public void sixteenByNineMatchesLegacyLogicalBoundsWithNoGutters() {
        ExtendViewport viewport = headlessViewport();
        ViewportLayout.updateCentered(viewport, 1920, 1080);

        assertEquals(0, viewport.getLeftGutterWidth());
        assertEquals(0, viewport.getBottomGutterHeight());
        assertEquals(1920, viewport.getScreenWidth());
        assertEquals(1080, viewport.getScreenHeight());
        assertEquals(0f, ViewportLayout.left(viewport), 0.01f);
        assertEquals(960f, ViewportLayout.right(viewport), 0.01f);
        assertEquals(0f, ViewportLayout.bottom(viewport), 0.01f);
        assertEquals(540f, ViewportLayout.top(viewport), 0.01f);
    }

    @Test
    public void ultrawideAndroidPhoneFillsEntireScreenAndKeepsLogicalCenter() {
        ExtendViewport viewport = headlessViewport();
        ViewportLayout.updateCentered(viewport, 2400, 1080);

        assertEquals(0, viewport.getLeftGutterWidth());
        assertEquals(0, viewport.getBottomGutterHeight());
        assertEquals(2400, viewport.getScreenWidth());
        assertEquals(1080, viewport.getScreenHeight());
        assertEquals(1200f, viewport.getWorldWidth(), 0.01f);
        assertEquals(540f, viewport.getWorldHeight(), 0.01f);
        assertEquals(480f, viewport.getCamera().position.x, 0.01f);
        assertEquals(270f, viewport.getCamera().position.y, 0.01f);
        assertEquals(-120f, ViewportLayout.left(viewport), 0.01f);
        assertEquals(1080f, ViewportLayout.right(viewport), 0.01f);
        assertEquals(0f, ViewportLayout.bottom(viewport), 0.01f);
        assertEquals(540f, ViewportLayout.top(viewport), 0.01f);
    }

    @Test
    public void tabletAspectRatioFillsEntireScreenVerticallyAndKeepsLogicalCenter() {
        ExtendViewport viewport = headlessViewport();
        ViewportLayout.updateCentered(viewport, 2048, 1536);

        assertEquals(0, viewport.getLeftGutterWidth());
        assertEquals(0, viewport.getBottomGutterHeight());
        assertEquals(2048, viewport.getScreenWidth());
        assertEquals(1536, viewport.getScreenHeight());
        assertEquals(960f, viewport.getWorldWidth(), 0.01f);
        assertEquals(720f, viewport.getWorldHeight(), 0.01f);
        assertEquals(0f, ViewportLayout.left(viewport), 0.01f);
        assertEquals(960f, ViewportLayout.right(viewport), 0.01f);
        assertEquals(-90f, ViewportLayout.bottom(viewport), 0.01f);
        assertEquals(630f, ViewportLayout.top(viewport), 0.01f);
    }

    @Test
    public void displayCutoutInsetsShiftOnlyAffectedSafeEdges() {
        ExtendViewport viewport = headlessViewport();
        ViewportLayout.updateCentered(viewport, 2400, 1080);
        // 110px camera punch-hole on the left edge => 55 world units (1200 / 2400 = 0.5).
        ViewportLayout.setSystemCutoutInsetsPx(110, 0, 0, 0);

        assertEquals(-120f, ViewportLayout.left(viewport), 0.01f);
        assertEquals(-65f, ViewportLayout.safeLeft(viewport), 0.01f);
        assertEquals(1080f, ViewportLayout.safeRight(viewport), 0.01f);
        assertEquals(0f, ViewportLayout.safeBottom(viewport), 0.01f);
        assertEquals(540f, ViewportLayout.safeTop(viewport), 0.01f);

        // Rotate 180 degrees: cutout moves to the right edge.
        ViewportLayout.setSystemCutoutInsetsPx(0, 0, 110, 0);
        assertEquals(-120f, ViewportLayout.safeLeft(viewport), 0.01f);
        assertEquals(1025f, ViewportLayout.safeRight(viewport), 0.01f);
    }

    @Test
    public void fillAndCoverViewportSpanExtendedMargins() {
        ExtendViewport viewport = headlessViewport();
        ViewportLayout.updateCentered(viewport, 2400, 1080);

        Actor curtain = new Actor();
        ViewportLayout.fillViewport(curtain, viewport);
        assertEquals(-120f, curtain.getX(), 0.01f);
        assertEquals(0f, curtain.getY(), 0.01f);
        assertEquals(1200f, curtain.getWidth(), 0.01f);
        assertEquals(540f, curtain.getHeight(), 0.01f);

        BaseDrawable drawable = new BaseDrawable();
        drawable.setMinWidth(1600f);
        drawable.setMinHeight(900f);
        Image background = new Image(drawable);
        ViewportLayout.coverViewport(background, viewport);
        background.layout();
        assertTrue("Cover scaling must span full ultrawide width", background.getImageWidth() >= 1200f - 0.01f);
        assertTrue("Cover scaling must span full height", background.getImageHeight() >= 540f - 0.01f);
        assertEquals(-120f, background.getX(), 0.01f);
        assertEquals(1200f, background.getWidth(), 0.01f);
        assertEquals(600f, background.getOriginX(), 0.01f);
        assertEquals(270f, background.getOriginY(), 0.01f);
    }
}
