package sk.sivak.eldritchhorror.core.view.map;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector2;
import rx.Completable;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.view.game.MapStage;
import sk.sivak.eldritchhorror.core.view.map.helper.MoveCameraToLocationHelper;

import java.util.List;

import static sk.sivak.eldritchhorror.core.constants.ViewProperties.*;

/**
 * @author msivak
 */
public class MapUtils {

    private static boolean cameraPositionFixEnabled = true;

    public static void disableCameraPositionFix() {
        MapUtils.cameraPositionFixEnabled = false;
    }

    public static void enableCameraPositionFix() {
        MapUtils.cameraPositionFixEnabled = true;
    }

    public static float maxZoom(OrthographicCamera camera) {
        float maxZoomX = MAP_WIDTH / camera.viewportWidth;
        float maxZoomY = (MAP_HEIGHT + MAP_ALLOWED_OFFSET) / camera.viewportHeight;
        return Math.min(maxZoomX, maxZoomY);
    }

    public static float clampCameraY(OrthographicCamera camera, float y) {
        float halfHeight = camera.zoom * camera.viewportHeight / 2f;
        float minY = halfHeight - MAP_ALLOWED_OFFSET;
        float maxY = MAP_HEIGHT + MAP_ALLOWED_OFFSET - halfHeight;
        if (minY > maxY) {
            return MAP_HEIGHT / 2f;
        }
        return Math.max(minY, Math.min(maxY, y));
    }

    public static void fixInvalidCameraPosition() {
        if (!cameraPositionFixEnabled) {
            return;
        }
        OrthographicCamera camera = MapStage.getCamera();
        camera.zoom = Math.min(camera.zoom, maxZoom(camera));
        camera.position.y = clampCameraY(camera, camera.position.y);
    }

    public static void resetCamera() {
        OrthographicCamera camera = MapStage.getCamera();
        camera.zoom = maxZoom(camera);
        camera.position.y = MAP_HEIGHT / 2f;
        camera.position.x = MAP_WIDTH / 2f;
    }

    public static Completable showWholeWorld() {
        return Completable.create(onSub -> {
            MoveCameraToLocationHelper.moveCameraToPosition(new Vector2(MAP_WIDTH / 2f, MAP_HEIGHT / 2f),
                    onSub,
                    maxZoom(MapStage.getCamera()), NORMAL_ACTION_DURATION);
        });
    }

    public static Completable moveCameraToLocation(LocationId locationId) {
        return Completable.create(onSub -> {
            MoveCameraToLocationHelper.moveCameraToPosition(LocationPositionResolver.resolve(locationId), onSub);
        });
    }

    public static Completable tourLocations(List<LocationId> locations) {
        return Completable.create(onSub -> {
            MoveCameraToLocationHelper.tourLocations(locations, onSub);
        });
    }

}
