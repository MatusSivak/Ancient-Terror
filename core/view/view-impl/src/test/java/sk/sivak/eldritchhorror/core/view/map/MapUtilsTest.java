package sk.sivak.eldritchhorror.core.view.map;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import org.junit.Test;

import static org.junit.Assert.*;
import static sk.sivak.eldritchhorror.core.constants.ViewProperties.MAP_ALLOWED_OFFSET;
import static sk.sivak.eldritchhorror.core.constants.ViewProperties.MAP_HEIGHT;
import static sk.sivak.eldritchhorror.core.constants.ViewProperties.MAP_WIDTH;
import static sk.sivak.eldritchhorror.core.constants.ViewProperties.VIEWPORT_HEIGHT;
import static sk.sivak.eldritchhorror.core.constants.ViewProperties.VIEWPORT_WIDTH;

public class MapUtilsTest {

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
    public void maxZoomNeverExposesVoidAcrossPhoneAndTabletAspectRatios() {
        int[][] resolutions = {
                {1920, 1080}, // 16:9
                {2340, 1080}, // 19.5:9
                {2400, 1080}, // 20:9
                {2520, 1080}, // 21:9
                {2560, 1600}, // 16:10 tablet
                {2048, 1536}  // 4:3 tablet
        };

        for (int[] res : resolutions) {
            ExtendViewport viewport = headlessViewport();
            viewport.update(res[0], res[1], false);
            OrthographicCamera camera = (OrthographicCamera) viewport.getCamera();
            float zoom = MapUtils.maxZoom(camera);

            float visibleWidth = zoom * camera.viewportWidth;
            float visibleHeight = zoom * camera.viewportHeight;
            assertTrue("Visible width exceeded map width for " + res[0] + "x" + res[1],
                    visibleWidth <= MAP_WIDTH + 0.01f);
            assertTrue("Visible height exceeded map height for " + res[0] + "x" + res[1],
                    visibleHeight <= MAP_HEIGHT + MAP_ALLOWED_OFFSET + 0.01f);
            assertTrue("At least one axis should reach the map extent for " + res[0] + "x" + res[1],
                    Math.abs(visibleWidth - MAP_WIDTH) < 0.05f
                            || Math.abs(visibleHeight - (MAP_HEIGHT + MAP_ALLOWED_OFFSET)) < 0.05f);
        }
    }

    @Test
    public void clampCameraYKeepsVisibleMapWithinVerticalBounds() {
        ExtendViewport viewport = headlessViewport();
        viewport.update(2400, 1080, false);
        OrthographicCamera camera = (OrthographicCamera) viewport.getCamera();
        camera.zoom = MapUtils.maxZoom(camera);

        float topClamped = MapUtils.clampCameraY(camera, MAP_HEIGHT + 500f);
        float bottomClamped = MapUtils.clampCameraY(camera, -500f);
        float halfHeight = camera.zoom * camera.viewportHeight / 2f;

        assertEquals(MAP_HEIGHT + MAP_ALLOWED_OFFSET - halfHeight, topClamped, 0.01f);
        assertEquals(halfHeight - MAP_ALLOWED_OFFSET, bottomClamped, 0.01f);

        // On a 4:3 tablet at max zoom, the full map height fills the screen so Y locks to center.
        viewport.update(2048, 1536, false);
        camera.zoom = MapUtils.maxZoom(camera);
        assertEquals(MAP_HEIGHT / 2f, MapUtils.clampCameraY(camera, 0f), 0.01f);
        assertEquals(MAP_HEIGHT / 2f, MapUtils.clampCameraY(camera, MAP_HEIGHT), 0.01f);
    }
}
