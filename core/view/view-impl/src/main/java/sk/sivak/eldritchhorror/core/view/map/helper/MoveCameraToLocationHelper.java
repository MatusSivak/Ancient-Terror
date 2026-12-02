package sk.sivak.eldritchhorror.core.view.map.helper;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.FloatAction;
import com.badlogic.gdx.scenes.scene2d.actions.MoveToAction;
import com.badlogic.gdx.scenes.scene2d.actions.TemporalAction;
import rx.CompletableSubscriber;
import sk.sivak.eldritchhorror.core.constants.ViewProperties;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.view.game.MapStage;
import sk.sivak.eldritchhorror.core.view.map.CameraActor;
import sk.sivak.eldritchhorror.core.view.map.LocationPositionResolver;
import sk.sivak.eldritchhorror.core.view.utils.FastForwardAction;

import java.util.ArrayList;
import java.util.List;

import static sk.sivak.eldritchhorror.core.constants.ViewProperties.*;
import static sk.sivak.eldritchhorror.core.view.map.helper.DistanceHelper.getDistance;

/**
 * @author msivak
 */
public class MoveCameraToLocationHelper {

    private static final float COMPLETION_LEAD_TIME = 0.5f;

    private static boolean enabled = true;

    public static void moveCameraToPosition(Vector2 position,
                                            CompletableSubscriber subscriber) {
        moveCameraToPosition(position, subscriber, ZOOMED_MIN_VIEWPORT_HEIGHT / MapStage.getCamera().viewportHeight);
    }

    public static void moveCameraToPosition(Vector2 position,
                                            CompletableSubscriber subscriber,
                                            float targetZoom) {
        moveCameraToPosition(position, subscriber, targetZoom, null);
    }

    public static void moveCameraToPosition(Vector2 position,
                                            CompletableSubscriber subscriber,
                                            float targetZoom, Float duration) {

        if (!enabled) {
            subscriber.onCompleted();
            return;
        }
        for (Actor actor : MapStage.getStage().getActors()) {
            if (actor instanceof CameraActor) {
                Vector2 destination = new Vector2(position);
                ((CameraActor) actor).afterMovement(() ->
                        moveCameraToPosition(destination, subscriber, targetZoom, duration));
                return;
            }
        }
        OrthographicCamera camera = MapStage.getCamera();
        Vector2 locationPositionLeft = new Vector2(position.x - MAP_WIDTH, position.y);
        Vector2 locationPositionRight = new Vector2(position.x + MAP_WIDTH, position.y);

        float distanceCenter = (float) getDistance(position, camera.position);
        float distanceLeft = (float) getDistance(locationPositionLeft, camera.position);
        float distanceRight = (float) getDistance(locationPositionRight, camera.position);

        MoveToAction moveToAction;
        if (distanceLeft < distanceCenter) {
            moveToAction = createMoveToAction(locationPositionLeft, distanceLeft / CAMERA_MOVE_SPEED);
        } else if (distanceRight < distanceCenter) {
            moveToAction = createMoveToAction(locationPositionRight, distanceRight / CAMERA_MOVE_SPEED);
        } else {
            moveToAction = createMoveToAction(position, distanceCenter / CAMERA_MOVE_SPEED);
        }

        float zoomDifference = Math.abs(camera.zoom - targetZoom);
        zoomDifference /= VIEWPORT_HEIGHT / camera.viewportHeight;
        float zoomDuration = zoomDifference / CAMERA_ZOOM_SPEED;

        CameraActor cameraActor = new CameraActor(camera);
        cameraActor.setPosition(camera.position.x, camera.position.y);
        MapStage.getStage().addActor(cameraActor);

        if (duration != null) {
            zoomDuration = duration;
            moveToAction.setDuration(duration);
        }
        if (zoomDuration > moveToAction.getDuration()) {
            moveToAction.setDuration(zoomDuration);
            ZoomAction zoomAction = new ZoomAction(cameraActor, camera.zoom, targetZoom, zoomDuration);

            cameraActor.addAction(new FastForwardAction(Actions.parallel(zoomAction, moveToAction)));
        } else {
            float zoomOutDuration = (moveToAction.getDuration() - zoomDuration) / 2;
            float zoomInDuration = moveToAction.getDuration() - zoomOutDuration;
            float zoomOutEnd = Math.min(camera.zoom + zoomOutDuration * CAMERA_ZOOM_SPEED,
                    sk.sivak.eldritchhorror.core.view.map.MapUtils.maxZoom(camera));
            ZoomAction zoomOutAction = new ZoomAction(cameraActor, camera.zoom, zoomOutEnd, zoomOutDuration);
            ZoomAction zoomInAction = new ZoomAction(cameraActor, zoomOutEnd, targetZoom, zoomInDuration);
            cameraActor.addAction(new FastForwardAction(
                    Actions.parallel(Actions.sequence(zoomOutAction, zoomInAction), moveToAction)));
        }
        cameraActor.beforeArrival(moveToAction, COMPLETION_LEAD_TIME, subscriber::onCompleted);
    }

    /**
     * Smoothly zooms in on the first location and then glides without stopping through every
     * subsequent location along the shortest wrapped horizontal path, completing on arrival at the
     * last location.
     */
    public static void tourLocations(List<LocationId> locations, CompletableSubscriber subscriber) {
        if (!enabled || locations == null || locations.isEmpty()) {
            subscriber.onCompleted();
            return;
        }
        for (Actor actor : MapStage.getStage().getActors()) {
            if (actor instanceof CameraActor) {
                List<LocationId> copy = new ArrayList<>(locations);
                ((CameraActor) actor).afterMovement(() -> tourLocations(copy, subscriber));
                return;
            }
        }

        final OrthographicCamera camera = MapStage.getCamera();
        final float startZoom = camera.zoom;
        final float targetZoom = ZOOMED_MIN_VIEWPORT_HEIGHT / camera.viewportHeight;
        final float maxZoom = sk.sivak.eldritchhorror.core.view.map.MapUtils.maxZoom(camera);

        // Build unwrapped waypoints so crossing the world seam is completely continuous.
        final List<Vector2> waypoints = new ArrayList<>(locations.size() + 1);
        waypoints.add(new Vector2(camera.position.x, camera.position.y));
        for (LocationId locationId : locations) {
            Vector2 raw = LocationPositionResolver.resolve(locationId);
            Vector2 prev = waypoints.get(waypoints.size() - 1);
            float bestX = nearestWrappedX(raw.x, prev.x);
            waypoints.add(new Vector2(bestX, raw.y));
        }

        final int legs = waypoints.size() - 1;
        final float[] legDurations = new float[legs];
        final float[] legStarts = new float[legs];
        float totalDuration = 0f;
        for (int i = 0; i < legs; i++) {
            Vector2 a = waypoints.get(i);
            Vector2 b = waypoints.get(i + 1);
            float dist = a.dst(b);
            float moveDur = (float) Math.sqrt(dist / Math.max(1f, CAMERA_MOVE_SPEED));
            if (i == 0) {
                float zoomDiff = Math.abs(startZoom - targetZoom) / (VIEWPORT_HEIGHT / camera.viewportHeight);
                float zoomDur = zoomDiff / Math.max(0.01f, CAMERA_ZOOM_SPEED);
                moveDur = Math.max(Math.max(moveDur, zoomDur), 0.65f * NORMAL_ACTION_DURATION);
            } else {
                moveDur = MathUtils.clamp(moveDur, 0.70f * NORMAL_ACTION_DURATION, 1.75f * NORMAL_ACTION_DURATION);
            }
            legStarts[i] = totalDuration;
            legDurations[i] = moveDur;
            totalDuration += moveDur;
        }

        final CameraActor cameraActor = new CameraActor(camera);
        cameraActor.setPosition(camera.position.x, camera.position.y);
        MapStage.getStage().addActor(cameraActor);

        final float tourDuration = Math.max(0.01f, totalDuration);
        TemporalAction tourAction = new TemporalAction(tourDuration) {
            @Override
            protected void update(float percent) {
                float elapsed = percent * tourDuration;
                int leg = legs - 1;
                for (int i = 0; i < legs; i++) {
                    if (elapsed <= legStarts[i] + legDurations[i] || i == legs - 1) {
                        leg = i;
                        break;
                    }
                }
                float u = legDurations[leg] <= 0f ? 1f
                        : MathUtils.clamp((elapsed - legStarts[leg]) / legDurations[leg], 0f, 1f);
                Vector2 from = waypoints.get(leg);
                Vector2 to = waypoints.get(leg + 1);

                float posT;
                if (legs == 1) {
                    posT = Interpolation.sine.apply(u);
                } else if (leg == 0) {
                    // Ease in from rest, glide smoothly over the first gate without stopping.
                    posT = Interpolation.sineIn.apply(u);
                } else if (leg == legs - 1) {
                    // Arrive cleanly on the last gate.
                    posT = Interpolation.sineOut.apply(u);
                } else {
                    // Continuous motion between intermediate gates: gently slows over each gate, never stops.
                    posT = u - 0.30f * MathUtils.sin(MathUtils.PI2 * u) / MathUtils.PI2;
                }

                float x = MathUtils.lerp(from.x, to.x, posT);
                float y = MathUtils.lerp(from.y, to.y, posT);
                cameraActor.setPosition(x, y);

                if (leg == 0) {
                    camera.zoom = MathUtils.lerp(startZoom, targetZoom, Interpolation.sineOut.apply(u));
                } else {
                    // Stay zoomed in on each gate, with a subtle gentle lift on long cross-world legs.
                    float hopLift = Math.min(0.18f, from.dst(to) / MAP_WIDTH * 0.28f);
                    float z = targetZoom + hopLift * MathUtils.sin(MathUtils.PI * u);
                    camera.zoom = Math.min(maxZoom, z);
                }
            }
        };

        cameraActor.addAction(new FastForwardAction<>(tourAction));
        cameraActor.afterMovement(subscriber::onCompleted);
    }

    private static float nearestWrappedX(float x, float referenceX) {
        float best = x;
        float bestDist = Math.abs(x - referenceX);
        for (float candidate : new float[]{x - MAP_WIDTH, x + MAP_WIDTH}) {
            float d = Math.abs(candidate - referenceX);
            if (d < bestDist) {
                bestDist = d;
                best = candidate;
            }
        }
        return best;
    }

    private static MoveToAction createMoveToAction(Vector2 locationPosition, float distance) {
        MoveToAction moveToAction = new MoveToAction();
        moveToAction.setPosition(locationPosition.x, locationPosition.y);
        moveToAction.setDuration((float) Math.sqrt(distance));
        moveToAction.setInterpolation(Interpolation.sine);
        return moveToAction;
    }

    private static class ZoomAction extends FloatAction {

        private final float start;
        private final float end;
        private CameraActor cameraActor;

        public ZoomAction(CameraActor cameraActor, float start, float end, float duration) {
            super(start, end);
            this.start = start;
            this.end = end;
            setDuration(duration);
            this.cameraActor = cameraActor;
            setInterpolation(Interpolation.sine);
        }

        @Override
        protected void end() {
            cameraActor.setActive(this, false);
            MapStage.getCamera().zoom = end;
        }

        @Override
        protected void begin() {
            cameraActor.setActive(this, true);
            MapStage.getCamera().zoom = start;
        }
    }

    public static void setEnabled(boolean enabled) {
        MoveCameraToLocationHelper.enabled = enabled;
    }
}
