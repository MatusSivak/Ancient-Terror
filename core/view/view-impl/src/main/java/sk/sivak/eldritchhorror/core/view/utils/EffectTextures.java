package sk.sivak.eldritchhorror.core.view.utils;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.PixmapTextureData;
import com.badlogic.gdx.math.MathUtils;

/** Soft white sprites for additive effects, generated once and reloaded after a GL context loss. */
public final class EffectTextures {

    private static Texture glow, ring, vignette, crater;

    private EffectTextures() {
    }

    /** A round glow fading smoothly from the center to the edge. */
    public static Texture glow() {
        if (glow == null) glow = radial(false);
        return glow;
    }

    /** A thin soft ring near the edge, for shockwaves. */
    public static Texture ring() {
        if (ring == null) ring = radial(true);
        return ring;
    }

    /** Clear in the middle, darkening toward the edges with a firmer rim along the border; stretch it over the screen. */
    public static Texture vignette() {
        if (vignette == null) {
            int size = 128;
            Pixmap pixmap = new Pixmap(size, size, Pixmap.Format.RGBA8888);
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    float dx = Math.abs((x + .5f) / size * 2f - 1f), dy = Math.abs((y + .5f) / size * 2f - 1f);
                    float soft = smoothstep(.55f, 1.42f, (float) Math.sqrt(dx * dx + dy * dy));
                    float rim = smoothstep(.82f, 1f, Math.max(dx, dy));
                    pixmap.setColor(1f, 1f, 1f, Math.min(1f, soft * soft * .75f + rim * rim * .7f));
                    pixmap.drawPixel(x, y);
                }
            }
            vignette = managed(pixmap);
        }
        return vignette;
    }

    /** A jagged scorched impact crater with a dark basin, raised rocky rim, and charred fallout halo. */
    public static Texture crater() {
        if (crater == null) {
            int size = 128;
            Pixmap pixmap = new Pixmap(size, size, Pixmap.Format.RGBA8888);
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    float dx = (x + .5f) / size * 2f - 1f;
                    float dy = (y + .5f) / size * 2f - 1f;
                    float angle = MathUtils.atan2(dy, dx);
                    // Organic irregular rim using harmonics of the angle.
                    float wobble = 1f
                            + .07f * MathUtils.sin(angle * 3f + .4f)
                            + .05f * MathUtils.cos(angle * 5f - 1.1f)
                            + .03f * MathUtils.sin(angle * 9f + 2.2f);
                    float r = (float) Math.sqrt(dx * dx + dy * dy) / wobble;
                    if (r >= 1f) continue;

                    // Scorched outer fallout halo.
                    float scorch = 1f - smoothstep(.38f, 1f, r);
                    // Raised rocky rim around r ~= 0.56.
                    float rimDist = (r - .56f) / .11f;
                    float rim = (float) Math.exp(-rimDist * rimDist);
                    // Deep charred depression inside r < 0.52.
                    float basin = 1f - smoothstep(.34f, .54f, r);
                    // Subtle directional shading (light from top-left) so the rim reads with depth.
                    float lightDir = MathUtils.clamp((-dx - dy) * .65f, -1f, 1f);
                    float shade = .22f + .16f * rim * (lightDir * .65f + .5f) - .15f * basin;
                    float cr = MathUtils.clamp(shade * 1.05f, .04f, .46f);
                    float cg = MathUtils.clamp(shade * .90f, .03f, .38f);
                    float cb = MathUtils.clamp(shade * .82f, .03f, .34f);
                    float alpha = MathUtils.clamp(basin * .92f + rim * .78f + scorch * .58f, 0f, .96f);
                    pixmap.setColor(cr, cg, cb, alpha);
                    pixmap.drawPixel(x, y);
                }
            }
            crater = managed(pixmap);
        }
        return crater;
    }

    public static void dispose() {
        for (Texture texture : new Texture[]{glow, ring, vignette, crater}) {
            if (texture == null) continue;
            texture.getTextureData().consumePixmap().dispose();
            texture.dispose();
        }
        glow = ring = vignette = crater = null;
    }

    private static float smoothstep(float from, float to, float value) {
        float f = MathUtils.clamp((value - from) / (to - from), 0f, 1f);
        return f * f * (3f - 2f * f);
    }

    private static Texture radial(boolean hollow) {
        int size = 128;
        Pixmap pixmap = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                float dx = (x + .5f) / size * 2f - 1f, dy = (y + .5f) / size * 2f - 1f;
                float r = (float) Math.sqrt(dx * dx + dy * dy);
                float a;
                if (hollow) {
                    float d = (r - .86f) / .09f;
                    a = r >= 1f ? 0f : (float) Math.exp(-d * d);
                } else {
                    float f = MathUtils.clamp(1f - r, 0f, 1f);
                    a = f * f * (3f - 2f * f);
                }
                pixmap.setColor(1f, 1f, 1f, a);
                pixmap.drawPixel(x, y);
            }
        }
        return managed(pixmap);
    }

    private static Texture managed(Pixmap pixmap) {
        // Managed data keeps the pixmap so the texture can be rebuilt when the GL context is lost.
        Texture texture = new Texture(new PixmapTextureData(pixmap, null, false, false, true));
        texture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        return texture;
    }
}
