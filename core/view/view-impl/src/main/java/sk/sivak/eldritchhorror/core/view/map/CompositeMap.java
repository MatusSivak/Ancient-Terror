package sk.sivak.eldritchhorror.core.view.map;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import java8.features.util.IterableUtils;
import rx.Completable;
import sk.sivak.eldritchhorror.core.constants.location.CitySpecialty;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.controller.GameController;
import sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager;
import sk.sivak.eldritchhorror.core.view.game.MapStage;
import sk.sivak.eldritchhorror.core.view.map.helper.DistanceHelper;
import sk.sivak.eldritchhorror.core.view.utils.FastForwardAction;
import sk.sivak.eldritchhorror.core.view.utils.MarkupText;
import sk.sivak.eldritchhorror.core.view.utils.RgbTintAction;

import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static sk.sivak.eldritchhorror.core.constants.ViewProperties.MAP_HEIGHT;
import static sk.sivak.eldritchhorror.core.constants.ViewProperties.MAP_WIDTH;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.*;
import static sk.sivak.eldritchhorror.core.view.utils.UiText.get;

/**
 * @author msivak
 */
public class CompositeMap {

    public static final Color WHITE = new Color(1f, 1f, 1f, 1f);
    private static final float OMEN_TINT_STRENGTH = 0.20f;
    private static final int SPECIAL_RING_TEX_SIZE = 256;
    private static final float SPECIAL_RING_WORLD_SIZE = 136f;
    private static final float RING_FADE_OUT_DURATION = 0.55f;
    private static final float RING_FADE_IN_DURATION = 0.65f;
    private final Color mapTint = new Color(Color.WHITE);
    private final Array<SingleMap> tiles = new Array<>(3);
    private final Map<LocationId, Array<Image>> specialCityRingsByLocation = new EnumMap<>(LocationId.class);
    private Texture specialCityRingTexture;
    private GameController controller;

    public void setController(GameController controller) {
        this.controller = controller;
    }

    public void init() {
        CustomAssetManager.getTextureAsync(CustomAssetManager.MAP).subscribe(texture -> {
            for (int offset = -1; offset <= 1; offset++) {
                SingleMap tile = new SingleMap(texture);
                tile.setSize(MAP_WIDTH, MAP_HEIGHT);
                tile.setX(offset * MAP_WIDTH);
                tile.setColor(mapTint);
                tiles.add(tile);
                MapStage.getMapLayer().addActor(tile);
            }
            initCityInfoLabels();
        });
    }

    public void setOmenTint(Color tint) {
        mapTint.set(Color.WHITE).lerp(tint, OMEN_TINT_STRENGTH);
        for (SingleMap tile : tiles) {
            RgbTintAction.transition(tile, mapTint, RgbTintAction.OMEN_DURATION);
        }
    }

    public void hideCityInfoLabels() {
        MapStage.getCityInfoLayer().setVisible(false);
    }

    public void showCityInfoLabels() {
        MapStage.getCityInfoLayer().setVisible(true);
    }

    /** Rebuilds location labels and special-city golden rings after MapStage cleanup (e.g. restarting or loading). */
    public void refreshCityInfoLabels() {
        for (LocationId location : LocationId.values()) {
            MapStage.removeActor(new CityInfoLabelLayerResolver(location));
        }
        MapStage.getCityInfoLayer().clearChildren();
        clearSpecialCityRings();
        initCityInfoLabels();
        showCityInfoLabels();
    }

    private void clearSpecialCityRings() {
        for (Array<Image> rings : specialCityRingsByLocation.values()) {
            for (Image ring : rings) {
                ring.remove();
            }
        }
        specialCityRingsByLocation.clear();
    }

    /**
     * Smoothly fades out the golden circle and special label at {@code fromCity}, pans the camera
     * to {@code toCity}, and fades in the golden circle and special label at {@code toCity}.
     */
    public Completable animateSpecialCityRelocation(LocationId fromCity, LocationId toCity) {
        if (fromCity == null || toCity == null || fromCity == toCity) {
            return Completable.complete();
        }
        return Completable.create(onSub -> {
            Array<Image> outgoingRings = specialCityRingsByLocation.remove(fromCity);
            if (outgoingRings == null || outgoingRings.size == 0) {
                refreshCityInfoLabels();
                onSub.onCompleted();
                return;
            }

            // 1. Fade out outgoing golden circle and special plaque at fromCity
            fadeOutLabels(fromCity);
            for (int i = 0; i < outgoingRings.size; i++) {
                Image ring = outgoingRings.get(i);
                ring.clearActions();
                Action fadeOut = new FastForwardAction<>(Actions.parallel(
                        Actions.alpha(0f, RING_FADE_OUT_DURATION, Interpolation.sineIn),
                        Actions.scaleTo(0.84f, 0.84f, RING_FADE_OUT_DURATION, Interpolation.sineIn)
                ));
                if (i == 0) {
                    ring.addAction(Actions.sequence(
                            fadeOut,
                            Actions.removeActor(),
                            Actions.run(() -> {
                                rebuildLocationLabels(fromCity, false, false);
                                panAndFadeInSpecialCity(toCity, onSub::onCompleted);
                            })
                    ));
                } else {
                    ring.addAction(Actions.sequence(fadeOut, Actions.removeActor()));
                }
            }
        });
    }

    private void panAndFadeInSpecialCity(LocationId toCity, Runnable onComplete) {
        MapUtils.moveCameraToLocation(toCity).subscribe(() -> {
            // Remove any stale rings at toCity (defensive)
            Array<Image> existing = specialCityRingsByLocation.remove(toCity);
            if (existing != null) {
                for (Image ring : existing) {
                    ring.remove();
                }
            }
            rebuildLocationLabels(toCity, true, true);
            Vector2[] positions = LocationPositionResolver.resolveAll(toCity);
            Array<Image> incomingRings = new Array<>(positions.length);
            for (int i = 0; i < positions.length; i++) {
                Image ring = createSpecialCityRingActor(positions[i]);
                ring.getColor().a = 0f;
                ring.setScale(1.20f);
                incomingRings.add(ring);
                MapStage.getMapLayer().addActor(ring);

                Action fadeIn = new FastForwardAction<>(Actions.parallel(
                        Actions.alpha(1f, RING_FADE_IN_DURATION, Interpolation.sineOut),
                        Actions.scaleTo(1.0f, 1.0f, RING_FADE_IN_DURATION, Interpolation.sineOut)
                ));
                if (i == 0) {
                    ring.addAction(Actions.sequence(
                            fadeIn,
                            Actions.run(() -> {
                                startRingPulse(ring);
                                onComplete.run();
                            })
                    ));
                } else {
                    ring.addAction(Actions.sequence(
                            fadeIn,
                            Actions.run(() -> startRingPulse(ring))
                    ));
                }
            }
            specialCityRingsByLocation.put(toCity, incomingRings);
        });
    }

    private void fadeOutLabels(LocationId location) {
        List<Actor> labels = MapStage.getActor(new CityInfoLabelLayerResolver(location));
        for (Actor label : labels) {
            label.clearActions();
            label.addAction(new FastForwardAction<>(Actions.alpha(0f, RING_FADE_OUT_DURATION * 0.75f, Interpolation.sineIn)));
        }
    }

    private void rebuildLocationLabels(LocationId location, boolean isSpecialCity, boolean fadeIn) {
        CityInfoLabelLayerResolver resolver = new CityInfoLabelLayerResolver(location);
        MapStage.removeActor(resolver);
        Map<LocationId, CitySpecialty> specialties = controller != null
                ? controller.getCitySpecialties()
                : Collections.emptyMap();
        String subtitleKey = location.isCity() ? specialtySubtitleKey(specialties.get(location)) : null;
        String effect = subtitleKey != null ? get(subtitleKey) : "";
        String text = get("map.locationName." + location.name());
        Vector2[] labelPositions = LocationPositionResolver.resolveAll(location);
        float labelYOffset = isSpecialCity ? 56f : (location.isCity() ? 45f : 41f);
        for (Vector2 labelPosition : labelPositions) {
            Table label = createCityInfoLabel(text, effect, labelPosition, isSpecialCity);
            label.setPosition(labelPosition.x - label.getWidth() / 2, labelPosition.y - labelYOffset - label.getHeight());
            if (fadeIn) {
                label.getColor().a = 0f;
                label.addAction(new FastForwardAction<>(Actions.alpha(1f, RING_FADE_IN_DURATION * 0.8f, Interpolation.sineOut)));
            }
            MapStage.addToLayer(label, resolver);
        }
    }

    static String specialtySubtitleKey(CitySpecialty specialty) {
        return specialty != null && specialty.isSpecial() ? specialty.getI18nKey() : null;
    }

    private Map<LocationId, String> buildLocationLabelMap() {
        Map<LocationId, CitySpecialty> specialties = controller != null
                ? controller.getCitySpecialties()
                : Collections.emptyMap();
        Map<LocationId, String> locationLabelMap = new LinkedHashMap<>();
        for (LocationId location : LocationId.values()) {
            String subtitleKey = location.isCity() ? specialtySubtitleKey(specialties.get(location)) : null;
            locationLabelMap.put(location, subtitleKey != null ? get(subtitleKey) : "");
        }
        return locationLabelMap;
    }

    private void initCityInfoLabels() {
        clearSpecialCityRings();
        Map<LocationId, String> locationLabelMap = buildLocationLabelMap();
        Map<LocationId, CitySpecialty> specialties = controller != null
                ? controller.getCitySpecialties()
                : Collections.emptyMap();
        IterableUtils.forEach(locationLabelMap.entrySet(), entry -> {
            LocationId location = entry.getKey();
            String text = get("map.locationName." + location.name());
            CitySpecialty specialty = specialties.get(location);
            boolean isSpecialCity = specialty != null && specialty.isSpecial();
            Vector2[] labelPositions = LocationPositionResolver.resolveAll(location);
            CityInfoLabelLayerResolver cityInfoLabelLayerResolver = new CityInfoLabelLayerResolver(location);
            float labelYOffset = isSpecialCity ? 56f : (location.isCity() ? 45f : 41f);
            Array<Image> rings = isSpecialCity ? new Array<>(labelPositions.length) : null;
            for (Vector2 labelPosition : labelPositions) {
                if (isSpecialCity) {
                    Image ring = createSpecialCityRing(labelPosition);
                    rings.add(ring);
                    MapStage.getMapLayer().addActor(ring);
                }
                Table label = createCityInfoLabel(text, entry.getValue(), labelPosition, isSpecialCity);
                label.setPosition(labelPosition.x - label.getWidth() / 2, labelPosition.y - labelYOffset - label.getHeight());
                MapStage.addToLayer(label, cityInfoLabelLayerResolver);
            }
            if (rings != null) {
                specialCityRingsByLocation.put(location, rings);
            }
        });
    }

    private Image createSpecialCityRingActor(Vector2 center) {
        Image ring = new Image(getSpecialCityRingTexture());
        ring.setSize(SPECIAL_RING_WORLD_SIZE, SPECIAL_RING_WORLD_SIZE);
        ring.setOrigin(Align.center);
        ring.setPosition(center.x - SPECIAL_RING_WORLD_SIZE / 2f, center.y - SPECIAL_RING_WORLD_SIZE / 2f);
        ring.setTouchable(Touchable.disabled);
        return ring;
    }

    private Image createSpecialCityRing(Vector2 center) {
        Image ring = createSpecialCityRingActor(center);
        startRingPulse(ring);
        return ring;
    }

    private void startRingPulse(Image ring) {
        ring.addAction(Actions.forever(Actions.sequence(
                Actions.parallel(
                        Actions.scaleTo(1.035f, 1.035f, 1.35f, Interpolation.sine),
                        Actions.alpha(1f, 1.35f, Interpolation.sine)
                ),
                Actions.parallel(
                        Actions.scaleTo(0.99f, 0.99f, 1.35f, Interpolation.sine),
                        Actions.alpha(0.84f, 1.35f, Interpolation.sine)
                )
        )));
    }

    private Texture getSpecialCityRingTexture() {
        if (specialCityRingTexture != null) {
            return specialCityRingTexture;
        }
        // Build a bold, unmistakable antique-gold double ring with cardinal diamond points and warm halo.
        Pixmap pixmap = new Pixmap(SPECIAL_RING_TEX_SIZE, SPECIAL_RING_TEX_SIZE, Pixmap.Format.RGBA8888);
        float half = SPECIAL_RING_TEX_SIZE / 2f;
        float pxPerWorld = SPECIAL_RING_TEX_SIZE / SPECIAL_RING_WORLD_SIZE;
        float ringCenter = 46.8f * pxPerWorld;     // hugs right outside the 43.3u city medallion rim
        float ringHalfWidth = 3.5f * pxPerWorld;   // bold 7u metallic gold bezel
        float outerFiligree = 54.0f * pxPerWorld;  // secondary gilded hairline ring
        float outerFiligreeHalf = 1.05f * pxPerWorld;
        float haloOuter = 66.5f * pxPerWorld;
        float diamondRadius = 52.8f * pxPerWorld;

        Color pixel = new Color();
        for (int y = 0; y < SPECIAL_RING_TEX_SIZE; y++) {
            for (int x = 0; x < SPECIAL_RING_TEX_SIZE; x++) {
                float dx = (x + 0.5f) - half;
                float dy = (y + 0.5f) - half;
                float dist = (float) Math.sqrt(dx * dx + dy * dy);
                float angle = (float) Math.atan2(dy, dx);
                float angleShade = 0.88f + 0.16f * (float) Math.cos(angle + 2.35f);

                float alpha = 0f;
                float r = 1f, g = 0.84f, b = 0.38f;

                // 1. Rich warm-gold aura halo so special cities stand out even when fully zoomed out
                if (dist > ringCenter - ringHalfWidth && dist < haloOuter) {
                    float t = Math.max(0f, (dist - ringCenter) / (haloOuter - ringCenter));
                    float glow = (float) Math.exp(-t * t * 3.1f) * 0.62f;
                    alpha = glow;
                    r = 1.00f;
                    g = 0.83f;
                    b = 0.34f;
                }

                // 2. Outer gilded filigree ring
                float filDelta = Math.abs(dist - outerFiligree);
                float filEdge = outerFiligreeHalf + 1.1f;
                if (filDelta < filEdge) {
                    float cov = Math.max(0f, Math.min(1f, (filEdge - filDelta) / 1.2f));
                    float fa = cov * 0.90f;
                    float fr = Math.min(1f, 0.98f * angleShade);
                    float fg = Math.min(1f, 0.84f * angleShade);
                    float fb = Math.min(1f, 0.42f * angleShade);
                    float outA = fa + alpha * (1f - fa);
                    if (outA > 0.001f) {
                        r = (fr * fa + r * alpha * (1f - fa)) / outA;
                        g = (fg * fa + g * alpha * (1f - fa)) / outA;
                        b = (fb * fa + b * alpha * (1f - fa)) / outA;
                        alpha = outA;
                    }
                }

                // 3. Bold main antique-gold bezel ring with bright champagne core and dark-bronze rims
                float delta = Math.abs(dist - ringCenter);
                float edgeWidth = ringHalfWidth + 1.3f;
                if (delta < edgeWidth) {
                    float strokeCov = Math.max(0f, Math.min(1f, (edgeWidth - delta) / 1.4f));
                    float norm = Math.min(1f, delta / ringHalfWidth);
                    float sr, sg, sb;
                    if (norm < 0.74f) {
                        float core = 1f - (norm / 0.74f);
                        sr = Math.min(1f, (0.93f + 0.07f * core) * angleShade);
                        sg = Math.min(1f, (0.74f + 0.23f * core) * angleShade);
                        sb = Math.min(1f, (0.24f + 0.54f * core) * angleShade);
                    } else {
                        float rimT = (norm - 0.74f) / 0.26f;
                        sr = 0.90f * (1f - 0.62f * rimT);
                        sg = 0.72f * (1f - 0.66f * rimT);
                        sb = 0.24f * (1f - 0.70f * rimT);
                    }
                    float strokeAlpha = strokeCov * 0.98f;
                    float outA = strokeAlpha + alpha * (1f - strokeAlpha);
                    if (outA > 0.001f) {
                        r = (sr * strokeAlpha + r * alpha * (1f - strokeAlpha)) / outA;
                        g = (sg * strokeAlpha + g * alpha * (1f - strokeAlpha)) / outA;
                        b = (sb * strokeAlpha + b * alpha * (1f - strokeAlpha)) / outA;
                        alpha = outA;
                    }
                }

                // 4. Eight compass-point gilded diamond studs (4 larger cardinal + 4 smaller diagonal)
                for (int i = 0; i < 8; i++) {
                    double theta = i * (Math.PI / 4.0);
                    float cx = (float) (Math.cos(theta) * diamondRadius);
                    float cy = (float) (Math.sin(theta) * diamondRadius);
                    // Local radial/tangential coordinates for crisp diamond star points
                    float lx = dx - cx;
                    float ly = dy - cy;
                    float cosT = (float) Math.cos(theta);
                    float sinT = (float) Math.sin(theta);
                    float radial = Math.abs(lx * cosT + ly * sinT);
                    float tangent = Math.abs(-lx * sinT + ly * cosT);
                    boolean cardinal = (i % 2 == 0);
                    float rLen = (cardinal ? 5.6f : 3.4f) * pxPerWorld;
                    float tLen = (cardinal ? 3.5f : 2.3f) * pxPerWorld;
                    float dMetric = (radial / rLen) + (tangent / tLen);
                    if (dMetric < 1.15f) {
                        float cov = Math.max(0f, Math.min(1f, (1.15f - dMetric) / 0.22f));
                        float dr, dg, db;
                        if (dMetric < 0.76f) {
                            float core = 1f - (dMetric / 0.76f);
                            dr = Math.min(1f, 0.96f + 0.04f * core);
                            dg = Math.min(1f, 0.82f + 0.16f * core);
                            db = Math.min(1f, 0.36f + 0.48f * core);
                        } else {
                            dr = 0.34f;
                            dg = 0.23f;
                            db = 0.07f;
                        }
                        float da = cov * 0.98f;
                        float outA = da + alpha * (1f - da);
                        if (outA > 0.001f) {
                            r = (dr * da + r * alpha * (1f - da)) / outA;
                            g = (dg * da + g * alpha * (1f - da)) / outA;
                            b = (db * da + b * alpha * (1f - da)) / outA;
                            alpha = outA;
                        }
                    }
                }

                if (alpha > 0.002f) {
                    pixel.set(r, g, b, Math.min(1f, alpha));
                    pixmap.drawPixel(x, y, Color.rgba8888(pixel));
                }
            }
        }
        specialCityRingTexture = new Texture(pixmap);
        specialCityRingTexture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        pixmap.dispose();
        return specialCityRingTexture;
    }

    static float labelAlpha(float distance) {
        return Math.max(0, Math.min(1, (-2 / 150f) * distance + 2));
    }

    static float labelAlpha(float distance, boolean isSpecialCity) {
        return isSpecialCity ? 1f : labelAlpha(distance);
    }

    private Table createCityInfoLabel(String text, String effect, Vector2 location, boolean isSpecialCity) {
        Table label = new Table() {
            @Override
            public void act(float delta) {
                super.act(delta);
                if (getStage() == null) return;
                if (isSpecialCity) {
                    if (getActions().size == 0) {
                        getColor().a = 1f;
                    }
                    return;
                }
                // Keep camera proximity independent of the label's height and typography.
                float distance = (float) DistanceHelper.getDistance(
                        new Vector2(location.x, location.y - 32.5f), getStage().getCamera().position);
                getColor().a = labelAlpha(distance, false);
            }
        };
        TextureRegionDrawable background = new TextureRegionDrawable(CustomAssetManager.getTextureRegionDrawable(GRAY_BACKGROUND)) {
            @Override
            public void draw(Batch batch, float x, float y, float width, float height) {
                float previous = batch.getPackedColor();
                float a = batch.getColor().a;
                if (isSpecialCity) {
                    // Subtle antique-gold frame around a rich dark plaque so Special Cities pop at any zoom
                    batch.setColor(0.92f, 0.76f, 0.34f, a * 0.95f);
                    super.draw(batch, x - 2f, y - 2f, width + 4f, height + 4f);
                    batch.setColor(0.11f, 0.09f, 0.07f, a * 0.88f);
                    super.draw(batch, x, y, width, height);
                } else {
                    batch.setColor(1f, 1f, 1f, a * 0.75f);
                    super.draw(batch, x, y, width, height);
                }
                batch.setColor(previous);
            }
        };
        background.setMinWidth(0);
        background.setMinHeight(0);
        label.setBackground(background);
        Color titleColor = isSpecialCity ? Color.valueOf("FFE494") : Color.valueOf("EAD6A6");
        Label title = new Label(text, new Label.LabelStyle(
                getBitmapFontNew(NEW_FONT_SPECIAL_ELITE, 42), titleColor));
        title.setAlignment(Align.center);
        title.setFontScale(isSpecialCity ? .43f : .40f);
        label.pad(isSpecialCity ? 6 : 5, isSpecialCity ? 11 : 9, isSpecialCity ? 6 : 5, isSpecialCity ? 11 : 9);
        label.add(title);
        if (!effect.isEmpty()) {
            Color effectColor = isSpecialCity ? Color.valueOf("F2EBD0") : Color.LIGHT_GRAY;
            Label description = new Label(MarkupText.replaceColoredGlyphKeywords(effect.replace('\n', ' ')),
                    new Label.LabelStyle(getBitmapFontNew(NEW_FONT_SOURCE_SERIF_4, 42), effectColor));
            description.getStyle().font.getData().markupEnabled = true;
            description.setFontScale(isSpecialCity ? .37f : .34f);
            description.setAlignment(Align.center);
            label.row();
            label.add(description).padTop(3);
        }
        label.setTouchable(Touchable.disabled);
        label.pack();
        return label;
    }

    private class CityInfoLabelLayerResolver implements MapStage.IdLayerResolver<LocationId> {

        private LocationId locationId;

        public CityInfoLabelLayerResolver(LocationId locationId) {
            this.locationId = locationId;
        }

        @Override
        public LocationId getId() {
            return locationId;
        }

        @Override
        public Group getLayer() {
            return MapStage.getCityInfoLayer();
        }
    }
}
