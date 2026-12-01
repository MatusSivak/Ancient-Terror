package sk.sivak.eldritchhorror.core.view.map.helper;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import rx.Completable;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager;
import sk.sivak.eldritchhorror.core.view.components.combat.FireballService;
import sk.sivak.eldritchhorror.core.view.game.MapStage;
import sk.sivak.eldritchhorror.core.view.map.LocationPositionResolver;
import sk.sivak.eldritchhorror.core.view.utils.FastForwardAction;
import sk.sivak.eldritchhorror.core.view.utils.SoundPlayer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static sk.sivak.eldritchhorror.core.constants.ViewProperties.MAP_HEIGHT;
import static sk.sivak.eldritchhorror.core.constants.ViewProperties.MAP_WIDTH;
import static sk.sivak.eldritchhorror.core.constants.ViewProperties.NORMAL_ACTION_DURATION;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.FIREBALL_IMPACT_SOUND;

/**
 * Orchestrates atmospheric doom meteor impacts on random non-location spots on the world map,
 * leaving persistent smoldering {@link MapDoomCrater} scars before the doomsday clock advances.
 */
public final class DoomMeteorService {

    private static final int MAX_METEORS_PER_ADVANCE = 4;
    private static final float EDGE_MARGIN_Y = 220f;
    private static final float MIN_LOCATION_CLEARANCE = 155f;
    private static final float MIN_CRATER_CLEARANCE = 140f;
    private static final float CLUSTER_RADIUS = 380f;
    private static final float STAGGER_SECONDS = .24f;
    private static final float POST_IMPACT_HOLD = .48f;

    private static final Color HIGH_DOOM_TINT = new Color(1f, .44f, .14f, 1f);
    private static final Color MIDNIGHT_TINT = new Color(.95f, .16f, .08f, 1f);

    private static final AtomicInteger NEXT_CRATER_ID = new AtomicInteger(1);

    private DoomMeteorService() {
    }

    /**
     * Strikes random unoccupied spots on Earth with one or more staggered meteors, leaving
     * persistent glowing craters without moving the camera, then completes once the impact registers.
     */
    public static Completable playMeteorStrike(int steps, int remainingDoom) {
        int meteorCount = Math.max(1, Math.min(steps, MAX_METEORS_PER_ADVANCE));
        return Completable.create(onSub -> {
            if (Gdx.app == null) {
                onSub.onCompleted();
                return;
            }
            Gdx.app.postRunnable(() -> {
                List<Vector2> targets = pickTargets(meteorCount);
                launchShower(targets, remainingDoom, onSub::onCompleted);
            });
        });
    }

    /**
     * Throws several fireballs across random locations on the map as soon as the camera begins
     * panning toward a gate whose omen is advancing doom.
     */
    public static void launchOmenGateFireballs(LocationId gateLocation) {
        if (Gdx.app == null) return;
        Gdx.app.postRunnable(() -> {
            Vector2 gatePos = gateLocation != null
                    ? LocationPositionResolver.resolve(gateLocation)
                    : new Vector2(MAP_WIDTH * .5f, MAP_HEIGHT * .5f);
            float cameraX = MapStage.getCamera().position.x;

            List<LocationId> nearGate = new ArrayList<>();
            List<LocationId> anywhere = new ArrayList<>();
            for (LocationId id : LocationId.values()) {
                Vector2 pos = LocationPositionResolver.resolve(id);
                float dx = Math.abs(pos.x - gatePos.x);
                if (dx > MAP_WIDTH * .5f) dx = MAP_WIDTH - dx;
                float dy = pos.y - gatePos.y;
                float dist = (float) Math.sqrt(dx * dx + dy * dy);
                if (dist <= 650f) {
                    nearGate.add(id);
                } else {
                    anywhere.add(id);
                }
            }
            Collections.shuffle(nearGate);
            Collections.shuffle(anywhere);

            List<Vector2> targets = new ArrayList<>();
            int nearCount = Math.min(3, nearGate.size());
            for (int i = 0; i < nearCount; i++) {
                targets.add(jitteredLocationForCamera(nearGate.get(i), cameraX));
            }
            int globalCount = Math.min(4, anywhere.size());
            for (int i = 0; i < globalCount; i++) {
                targets.add(jitteredLocationForCamera(anywhere.get(i), cameraX));
            }
            if (targets.isEmpty()) return;

            List<Vector2> sources = new ArrayList<>();
            float skyY = MAP_HEIGHT + 200f;
            float baseSkyX = nearestWrappedX(gatePos.x, cameraX);
            for (int i = 0; i < targets.size(); i++) {
                float offsetX = MathUtils.random(-550f, 550f);
                sources.add(new Vector2(baseSkyX + offsetX, skyY + MathUtils.random(0f, 120f)));
            }

            FireballService fireballService = new FireballService(MapStage.getStage());
            fireballService.setTargetHealth(1);
            fireballService.setStaggerDelay(.08f, .18f);
            fireballService.setOnLandLastAction(fireballService::dispose);
            fireballService.launchFireballs(sources, targets);
        });
    }

    private static Vector2 jitteredLocationForCamera(LocationId id, float cameraX) {
        Vector2 pos = LocationPositionResolver.resolve(id);
        float x = nearestWrappedX(pos.x, cameraX) + MathUtils.random(-35f, 35f);
        float y = MathUtils.clamp(pos.y + MathUtils.random(-35f, 35f), 80f, MAP_HEIGHT - 80f);
        return new Vector2(x, y);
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

    /** Cools and fades out the most recent crater(s) when doom retreats. */
    public static void retreatCraters(int count) {
        if (count <= 0 || Gdx.app == null) return;
        Gdx.app.postRunnable(() -> {
            Group craterLayer = MapStage.getCraterLayer();
            Set<Integer> ids = new HashSet<>();
            for (Actor actor : craterLayer.getChildren()) {
                if (actor instanceof MapDoomCrater) {
                    ids.add(((MapDoomCrater) actor).getCraterId());
                }
            }
            if (ids.isEmpty()) return;
            List<Integer> sorted = new ArrayList<>(ids);
            Collections.sort(sorted, Collections.reverseOrder());
            Set<Integer> toRemove = new HashSet<>(sorted.subList(0, Math.min(count, sorted.size())));
            for (Actor actor : craterLayer.getChildren()) {
                if (actor instanceof MapDoomCrater && toRemove.contains(((MapDoomCrater) actor).getCraterId())) {
                    ((MapDoomCrater) actor).coolAndRemove();
                }
            }
        });
    }

    private static void launchShower(List<Vector2> targets, int remainingDoom, Runnable onDone) {
        float severity = 1f - MathUtils.clamp(remainingDoom / 12f, 0f, 1f);
        float craterSize = MathUtils.lerp(112f, 168f, severity);
        float shakeAmplitude = MathUtils.lerp(8.5f, 14.5f, severity);
        Color tint = new Color(HIGH_DOOM_TINT).lerp(MIDNIGHT_TINT, severity);
        float flight = MapImpactComet.flightTime();
        float stagger = STAGGER_SECONDS * NORMAL_ACTION_DURATION;

        Actor driver = new Actor();
        driver.setName("doom-meteor-driver");
        MapStage.getSkyEffectLayer().addActor(driver);

        for (int i = 0; i < targets.size(); i++) {
            final Vector2 target = targets.get(i);
            final float delay = i * stagger;
            final float size = craterSize * MathUtils.random(.92f, 1.08f);
            driver.addAction(new FastForwardAction<>(Actions.sequence(
                    Actions.delay(delay),
                    Actions.run(() -> spawnWrappedComet(target, tint)),
                    Actions.delay(flight),
                    Actions.run(() -> onMeteorImpact(target, size, shakeAmplitude))
            )));
        }

        float totalDuration = (targets.size() - 1) * stagger + flight + POST_IMPACT_HOLD * NORMAL_ACTION_DURATION;
        driver.addAction(new FastForwardAction<>(Actions.sequence(
                Actions.delay(totalDuration),
                Actions.run(() -> {
                    driver.remove();
                    onDone.run();
                })
        )));
    }

    private static void spawnWrappedComet(Vector2 target, Color tint) {
        Group sky = MapStage.getSkyEffectLayer();
        sky.addActor(new MapImpactComet(target.x - MAP_WIDTH, target.y, tint));
        sky.addActor(new MapImpactComet(target.x, target.y, tint));
        sky.addActor(new MapImpactComet(target.x + MAP_WIDTH, target.y, tint));
    }

    private static void onMeteorImpact(Vector2 target, float craterSize, float shakeAmplitude) {
        MapCameraShake.impact(shakeAmplitude);
        if (!FastForwardAction.isOn()) {
            SoundPlayer.play(CustomAssetManager.getLoadedSound(FIREBALL_IMPACT_SOUND), .9f, MathUtils.random(.88f, 1.02f), 0f);
        }
        // Pulse all existing craters so the whole planet feels like it's fracturing.
        Group craterLayer = MapStage.getCraterLayer();
        for (Actor actor : craterLayer.getChildren()) {
            if (actor instanceof MapDoomCrater) {
                ((MapDoomCrater) actor).pulse();
            }
        }
        int id = NEXT_CRATER_ID.getAndIncrement();
        craterLayer.addActor(new MapDoomCrater(id, target.x - MAP_WIDTH, target.y, craterSize));
        craterLayer.addActor(new MapDoomCrater(id, target.x, target.y, craterSize));
        craterLayer.addActor(new MapDoomCrater(id, target.x + MAP_WIDTH, target.y, craterSize));
    }

    /** Picks {@code count} random non-location spots on the map, clustering multi-meteor showers near the first spot. */
    private static List<Vector2> pickTargets(int count) {
        List<Vector2> locations = new ArrayList<>();
        for (LocationId id : LocationId.values()) {
            locations.add(LocationPositionResolver.resolve(id));
        }
        List<Vector2> existingCraters = collectExistingCraterCenters();
        List<Vector2> chosen = new ArrayList<>(count);

        Vector2 primary = pickSingleTarget(null, locations, existingCraters, chosen);
        chosen.add(primary);
        for (int i = 1; i < count; i++) {
            chosen.add(pickSingleTarget(primary, locations, existingCraters, chosen));
        }
        return chosen;
    }

    private static Vector2 pickSingleTarget(Vector2 anchor, List<Vector2> locations,
                                            List<Vector2> existingCraters, List<Vector2> chosen) {
        OrthographicCamera camera = MapStage.getCamera();
        float halfW = camera.viewportWidth * camera.zoom * .42f;
        float halfH = camera.viewportHeight * camera.zoom * .42f;
        Vector2 best = null;
        float bestScore = -1f;
        for (int attempt = 0; attempt < 90; attempt++) {
            float x;
            float y;
            if (anchor == null) {
                if (attempt < 45) {
                    // Prefer a random non-location spot within the current camera view so the impact is visible without moving the camera.
                    x = wrapX(camera.position.x + MathUtils.random(-halfW, halfW));
                    y = MathUtils.clamp(camera.position.y + MathUtils.random(-halfH, halfH), EDGE_MARGIN_Y, MAP_HEIGHT - EDGE_MARGIN_Y);
                } else {
                    x = MathUtils.random(0f, MAP_WIDTH);
                    y = MathUtils.random(EDGE_MARGIN_Y, MAP_HEIGHT - EDGE_MARGIN_Y);
                }
            } else {
                float angle = MathUtils.random(0f, 360f);
                float dist = MathUtils.random(MIN_CRATER_CLEARANCE, CLUSTER_RADIUS);
                x = wrapX(anchor.x + MathUtils.cosDeg(angle) * dist);
                y = MathUtils.clamp(anchor.y + MathUtils.sinDeg(angle) * dist, EDGE_MARGIN_Y, MAP_HEIGHT - EDGE_MARGIN_Y);
            }

            float minLocDist = minWrappedDistance(x, y, locations);
            float minCraterDist = Math.min(
                    minWrappedDistance(x, y, existingCraters),
                    minWrappedDistance(x, y, chosen));

            if (minLocDist >= MIN_LOCATION_CLEARANCE && minCraterDist >= MIN_CRATER_CLEARANCE) {
                return new Vector2(x, y);
            }
            float score = Math.min(minLocDist, minCraterDist);
            if (score > bestScore) {
                bestScore = score;
                best = new Vector2(x, y);
            }
        }
        return best != null ? best : new Vector2(MAP_WIDTH * .5f, MAP_HEIGHT * .5f);
    }

    private static List<Vector2> collectExistingCraterCenters() {
        List<Vector2> centers = new ArrayList<>();
        Vector2 tmp = new Vector2();
        for (Actor actor : MapStage.getCraterLayer().getChildren()) {
            if (!(actor instanceof MapDoomCrater)) continue;
            ((MapDoomCrater) actor).getMapLightCenter(tmp);
            if (tmp.x >= 0f && tmp.x < MAP_WIDTH) {
                centers.add(new Vector2(tmp));
            }
        }
        return centers;
    }

    private static float minWrappedDistance(float x, float y, List<Vector2> points) {
        float min = Float.MAX_VALUE;
        for (Vector2 p : points) {
            float dx = Math.abs(x - p.x);
            if (dx > MAP_WIDTH * .5f) dx = MAP_WIDTH - dx;
            float dy = y - p.y;
            float dist = (float) Math.sqrt(dx * dx + dy * dy);
            if (dist < min) min = dist;
        }
        return min;
    }

    private static float wrapX(float x) {
        float m = x % MAP_WIDTH;
        return m < 0f ? m + MAP_WIDTH : m;
    }
}
