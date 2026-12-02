package sk.sivak.eldritchhorror.core.view.map.helper;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager;
import sk.sivak.eldritchhorror.core.view.game.MapStage;
import sk.sivak.eldritchhorror.core.view.map.SingleMap;

import java.util.ArrayList;
import java.util.List;

import static sk.sivak.eldritchhorror.core.constants.ViewProperties.MAP_HEIGHT;
import static sk.sivak.eldritchhorror.core.constants.ViewProperties.MAP_WIDTH;

/**
 * Stamps meteor impact craters from {@link CustomAssetManager#CRATER} permanently into the world
 * map's shared {@link Texture} so every wrapped map tile shows the crater with zero per-frame draw
 * cost. Tracks stamped craters so new games and doom retreats can cleanly restore the map.
 */
public final class MapCraterSurface {

    private static final class StampedCrater {
        final int id;
        final float worldX;
        final float worldY;
        final float worldSize;
        final float rotationDeg;

        StampedCrater(int id, float worldX, float worldY, float worldSize, float rotationDeg) {
            this.id = id;
            this.worldX = worldX;
            this.worldY = worldY;
            this.worldSize = worldSize;
            this.rotationDeg = rotationDeg;
        }
    }

    private static Pixmap baseMapPixmap;
    private static Pixmap workingMapPixmap;
    private static Pixmap craterPixmap;
    private static Texture writableMapTexture;
    private static final List<StampedCrater> stampedCraters = new ArrayList<>();

    private MapCraterSurface() {
    }

    /**
     * Alpha-blends the crater PNG into the working world-map pixmap at the given world position
     * (wrapping seamlessly across the horizontal map seam) and uploads the dirty patch to the GPU
     * texture shared by all {@link SingleMap} tiles.
     */
    public static void stampCrater(int craterId, float worldX, float worldY, float worldSize, float rotationDeg) {
        if (Gdx.app == null) return;
        Texture mapTexture = ensureWritableMapTexture();
        if (mapTexture == null) return;

        float wrappedX = wrapX(worldX);
        StampedCrater crater = new StampedCrater(craterId, wrappedX, worldY, worldSize, rotationDeg);
        stampedCraters.add(crater);
        blendCraterAndUpload(crater, mapTexture);
    }

    /** Returns the world-space centers of all craters currently baked into the map texture. */
    public static List<Vector2> getStampedCenters() {
        List<Vector2> result = new ArrayList<>(stampedCraters.size());
        for (StampedCrater crater : stampedCraters) {
            result.add(new Vector2(crater.worldX, crater.worldY));
        }
        return result;
    }

    /** Removes the most recent {@code count} stamped craters and restores those map regions. */
    public static void removeLatest(int count) {
        if (count <= 0 || stampedCraters.isEmpty() || Gdx.app == null) return;
        int removeCount = Math.min(count, stampedCraters.size());
        for (int i = 0; i < removeCount; i++) {
            stampedCraters.remove(stampedCraters.size() - 1);
        }
        if (writableMapTexture == null || baseMapPixmap == null || workingMapPixmap == null) {
            return;
        }
        rebuildAllAndUpload(writableMapTexture);
    }

    /** Restores the world map texture to its clean unscarred state (e.g. when starting a new game). */
    public static void reset() {
        if (stampedCraters.isEmpty()) return;
        stampedCraters.clear();
        if (Gdx.app == null || baseMapPixmap == null || workingMapPixmap == null) return;
        workingMapPixmap.setBlending(Pixmap.Blending.None);
        workingMapPixmap.drawPixmap(baseMapPixmap, 0, 0);
        if (writableMapTexture != null) {
            writableMapTexture.draw(workingMapPixmap, 0, 0);
        }
    }

    public static void dispose() {
        stampedCraters.clear();
        if (writableMapTexture != null) {
            writableMapTexture.dispose();
            writableMapTexture = null;
        }
        if (baseMapPixmap != null) {
            baseMapPixmap.dispose();
            baseMapPixmap = null;
        }
        if (workingMapPixmap != null) {
            workingMapPixmap.dispose();
            workingMapPixmap = null;
        }
        if (craterPixmap != null) {
            craterPixmap.dispose();
            craterPixmap = null;
        }
    }

    private static void rebuildAllAndUpload(Texture mapTexture) {
        workingMapPixmap.setBlending(Pixmap.Blending.None);
        workingMapPixmap.drawPixmap(baseMapPixmap, 0, 0);
        for (StampedCrater crater : stampedCraters) {
            blendCraterIntoWorkingPixmap(crater);
        }
        mapTexture.draw(workingMapPixmap, 0, 0);
    }

    private static void blendCraterAndUpload(StampedCrater crater, Texture mapTexture) {
        int mapW = workingMapPixmap.getWidth();
        int mapH = workingMapPixmap.getHeight();
        int[] bounds = blendCraterIntoWorkingPixmap(crater);
        int minY = bounds[0];
        int maxY = bounds[1];
        int minX = bounds[2];
        int maxX = bounds[3];
        if (minY > maxY || minX > maxX) return;

        int patchH = maxY - minY + 1;
        if (minX >= 0 && maxX < mapW) {
            uploadPatch(mapTexture, minX, minY, maxX - minX + 1, patchH);
        } else {
            // Crater straddles the horizontal wrap seam: upload both wrapped edge strips.
            int leftStart = Math.max(0, minX);
            int leftEnd = Math.min(mapW - 1, maxX);
            if (leftStart <= leftEnd) {
                uploadPatch(mapTexture, leftStart, minY, leftEnd - leftStart + 1, patchH);
            }
            if (minX < 0) {
                int wrapStart = Math.max(0, mapW + minX);
                uploadPatch(mapTexture, wrapStart, minY, mapW - wrapStart, patchH);
            }
            if (maxX >= mapW) {
                int wrapW = Math.min(mapW, maxX - mapW + 1);
                uploadPatch(mapTexture, 0, minY, wrapW, patchH);
            }
        }
    }

    private static void uploadPatch(Texture mapTexture, int x, int y, int width, int height) {
        if (width <= 0 || height <= 0) return;
        Pixmap patch = new Pixmap(width, height, workingMapPixmap.getFormat());
        try {
            patch.setBlending(Pixmap.Blending.None);
            patch.drawPixmap(workingMapPixmap, 0, 0, x, y, width, height);
            mapTexture.draw(patch, x, y);
        } finally {
            patch.dispose();
        }
    }

    /**
     * Rotated, scaled alpha-blend of {@link #craterPixmap} into {@link #workingMapPixmap}.
     * Returns {@code {minY, maxY, minX, maxX}} in unwrapped pixel coordinates.
     */
    private static int[] blendCraterIntoWorkingPixmap(StampedCrater crater) {
        int mapW = workingMapPixmap.getWidth();
        int mapH = workingMapPixmap.getHeight();
        int srcW = craterPixmap.getWidth();
        int srcH = craterPixmap.getHeight();

        float centerPx = (crater.worldX / MAP_WIDTH) * mapW;
        float centerPy = (1f - crater.worldY / MAP_HEIGHT) * mapH;
        float radiusPx = ((crater.worldSize / MAP_WIDTH) * mapW) * 0.5f;
        if (radiusPx < 1f) return new int[]{1, 0, 1, 0};

        int boundRadius = MathUtils.ceil(radiusPx * 1.42f);
        int minX = MathUtils.floor(centerPx - boundRadius);
        int maxX = MathUtils.ceil(centerPx + boundRadius);
        int minY = Math.max(0, MathUtils.floor(centerPy - boundRadius));
        int maxY = Math.min(mapH - 1, MathUtils.ceil(centerPy + boundRadius));

        float rad = -crater.rotationDeg * MathUtils.degreesToRadians;
        float cos = MathUtils.cos(rad);
        float sin = MathUtils.sin(rad);
        float invRadius = 1f / radiusPx;
        float halfSrcW = srcW * 0.5f;
        float halfSrcH = srcH * 0.5f;

        workingMapPixmap.setBlending(Pixmap.Blending.None);

        for (int py = minY; py <= maxY; py++) {
            float dy = (py + 0.5f - centerPy) * invRadius;
            for (int px = minX; px <= maxX; px++) {
                float dx = (px + 0.5f - centerPx) * invRadius;
                float u = dx * cos - dy * sin;
                float v = dx * sin + dy * cos;
                if (u < -1f || u > 1f || v < -1f || v > 1f) continue;

                float sx = (u * 0.5f + 0.5f) * (srcW - 1);
                float sy = (v * 0.5f + 0.5f) * (srcH - 1);
                int srcRgba = sampleBilinear(craterPixmap, sx, sy, srcW, srcH);
                int srcA = srcRgba & 0xFF;
                if (srcA == 0) continue;

                int wx = px % mapW;
                if (wx < 0) wx += mapW;

                int dstRgba = workingMapPixmap.getPixel(wx, py);
                int blended = blendSourceOver(srcRgba, dstRgba);
                workingMapPixmap.drawPixel(wx, py, blended);
            }
        }
        return new int[]{minY, maxY, minX, maxX};
    }

    private static int sampleBilinear(Pixmap pixmap, float x, float y, int w, int h) {
        int x0 = MathUtils.clamp((int) x, 0, w - 1);
        int y0 = MathUtils.clamp((int) y, 0, h - 1);
        int x1 = Math.min(w - 1, x0 + 1);
        int y1 = Math.min(h - 1, y0 + 1);
        float fx = x - x0;
        float fy = y - y0;

        int c00 = pixmap.getPixel(x0, y0);
        int c10 = pixmap.getPixel(x1, y0);
        int c01 = pixmap.getPixel(x0, y1);
        int c11 = pixmap.getPixel(x1, y1);

        int r = bilerp((c00 >>> 24) & 0xFF, (c10 >>> 24) & 0xFF, (c01 >>> 24) & 0xFF, (c11 >>> 24) & 0xFF, fx, fy);
        int g = bilerp((c00 >>> 16) & 0xFF, (c10 >>> 16) & 0xFF, (c01 >>> 16) & 0xFF, (c11 >>> 16) & 0xFF, fx, fy);
        int b = bilerp((c00 >>> 8) & 0xFF, (c10 >>> 8) & 0xFF, (c01 >>> 8) & 0xFF, (c11 >>> 8) & 0xFF, fx, fy);
        int a = bilerp(c00 & 0xFF, c10 & 0xFF, c01 & 0xFF, c11 & 0xFF, fx, fy);
        return (r << 24) | (g << 16) | (b << 8) | a;
    }

    private static int bilerp(int c00, int c10, int c01, int c11, float fx, float fy) {
        float top = c00 + (c10 - c00) * fx;
        float bot = c01 + (c11 - c01) * fx;
        return MathUtils.clamp(Math.round(top + (bot - top) * fy), 0, 255);
    }

    /**
     * Blends the crater into the vintage map using pure Multiply with a softened alpha curve so
     * the crater inherits the exact hue of the underlying ocean or parchment land (zero opaque
     * brown dirt floating on water) while keeping a deep charred center pit.
     */
    private static int blendSourceOver(int srcRgba, int dstRgba) {
        float rawA = (srcRgba & 0xFF) / 255f;
        float sa = (float) Math.pow(rawA, 1.25) * 0.86f;
        int sr = (srcRgba >>> 24) & 0xFF;
        int sg = (srcRgba >>> 16) & 0xFF;
        int sb = (srcRgba >>> 8) & 0xFF;

        // Convert crater pixel to neutral luminance so Multiply preserves the exact map hue (teal sea vs warm land).
        float craterLum = (sr * 0.299f + sg * 0.587f + sb * 0.114f) / 255f;
        // Slight contrast curve: deep center pit stays very dark, outer blast streaks fade gently.
        float shade = MathUtils.clamp((float) Math.pow(craterLum, 1.15), 0f, 1f);

        int dr = (dstRgba >>> 24) & 0xFF;
        int dg = (dstRgba >>> 16) & 0xFF;
        int db = (dstRgba >>> 8) & 0xFF;
        int da = dstRgba & 0xFF;

        float factor = (1f - sa) + sa * shade;
        int outR = MathUtils.clamp(Math.round(dr * factor), 0, 255);
        int outG = MathUtils.clamp(Math.round(dg * factor), 0, 255);
        int outB = MathUtils.clamp(Math.round(db * factor), 0, 255);
        return (outR << 24) | (outG << 16) | (outB << 8) | da;
    }

    private static boolean ensurePixmapsLoaded(Texture mapTexture) {
        if (craterPixmap == null) {
            if (!Gdx.files.internal(CustomAssetManager.CRATER).exists()) return false;
            craterPixmap = new Pixmap(Gdx.files.internal(CustomAssetManager.CRATER));
        }
        if (baseMapPixmap == null || baseMapPixmap.getWidth() != mapTexture.getWidth()
                || baseMapPixmap.getHeight() != mapTexture.getHeight()) {
            if (baseMapPixmap != null) baseMapPixmap.dispose();
            if (workingMapPixmap != null) workingMapPixmap.dispose();
            Pixmap loaded = new Pixmap(Gdx.files.internal(CustomAssetManager.MAP));
            if (loaded.getFormat() != Pixmap.Format.RGBA8888
                    || loaded.getWidth() != mapTexture.getWidth()
                    || loaded.getHeight() != mapTexture.getHeight()) {
                baseMapPixmap = new Pixmap(mapTexture.getWidth(), mapTexture.getHeight(), Pixmap.Format.RGBA8888);
                baseMapPixmap.setBlending(Pixmap.Blending.None);
                baseMapPixmap.drawPixmap(loaded, 0, 0, loaded.getWidth(), loaded.getHeight(),
                        0, 0, baseMapPixmap.getWidth(), baseMapPixmap.getHeight());
                loaded.dispose();
            } else {
                baseMapPixmap = loaded;
            }
            workingMapPixmap = new Pixmap(baseMapPixmap.getWidth(), baseMapPixmap.getHeight(), Pixmap.Format.RGBA8888);
            workingMapPixmap.setBlending(Pixmap.Blending.None);
            workingMapPixmap.drawPixmap(baseMapPixmap, 0, 0);
        }
        return true;
    }

    private static Texture ensureWritableMapTexture() {
        Texture existing = findMapTexture();
        if (existing == null || !ensurePixmapsLoaded(existing)) return null;
        if (writableMapTexture == null
                || writableMapTexture.getWidth() != workingMapPixmap.getWidth()
                || writableMapTexture.getHeight() != workingMapPixmap.getHeight()) {
            if (writableMapTexture != null) {
                writableMapTexture.dispose();
            }
            writableMapTexture = new Texture(workingMapPixmap);
            writableMapTexture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        }
        for (Actor actor : MapStage.getMapLayer().getChildren()) {
            if (actor instanceof SingleMap && ((SingleMap) actor).getMapTexture() != writableMapTexture) {
                ((SingleMap) actor).setMapTexture(writableMapTexture);
            }
        }
        return writableMapTexture;
    }

    private static Texture findMapTexture() {
        for (Actor actor : MapStage.getMapLayer().getChildren()) {
            if (actor instanceof SingleMap) {
                return ((SingleMap) actor).getMapTexture();
            }
        }
        return null;
    }

    private static float wrapX(float x) {
        float m = x % MAP_WIDTH;
        return m < 0f ? m + MAP_WIDTH : m;
    }
}
