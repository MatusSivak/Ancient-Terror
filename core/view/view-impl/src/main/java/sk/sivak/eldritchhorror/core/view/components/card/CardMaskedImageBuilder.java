package sk.sivak.eldritchhorror.core.view.components.card;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.PixmapTextureData;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.BufferUtils;
import com.badlogic.gdx.utils.ScreenUtils;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;

import java.nio.IntBuffer;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.*;

public class CardMaskedImageBuilder {

    private static final Map<CacheKey, Texture> MASKED_TEXTURE_CACHE = new HashMap<>();

    public static TextureRegion buildMaskedTextureRegion(Texture cardTexture) {
        return buildMaskedTextureRegion(cardTexture, false, false);
    }

    public static TextureRegion buildMaskedInvestigatorTextureRegion(Texture portraitTexture) {
        return buildMaskedTextureRegion(portraitTexture, true, false);
    }

    public static TextureRegion buildMaskedInvestigatorTextureRegion(Texture portraitTexture, boolean circular) {
        return buildMaskedTextureRegion(portraitTexture, true, circular);
    }

    public static TextureRegion buildMaskedInvestigatorTextureRegion(String texturePath, boolean circular) {
        for (InvestigatorId id : InvestigatorId.values()) {
            if (texturePath.equals("investigator/" + id.name() + ".png")) {
                return buildMaskedTextureRegion(getTexture(texturePath), true, circular, id);
            }
        }
        return buildMaskedInvestigatorTextureRegion(getTexture(texturePath), circular);
    }

    public static TextureRegion buildCircularMaskedTextureRegion(Texture cardTexture) {
        return buildMaskedTextureRegion(cardTexture, false, true);
    }

    private static TextureRegion buildMaskedTextureRegion(Texture cardTexture, boolean investigatorPortrait, boolean circular) {
        return buildMaskedTextureRegion(cardTexture, investigatorPortrait, circular, null);
    }

    private static TextureRegion buildMaskedTextureRegion(Texture cardTexture, boolean investigatorPortrait, boolean circular, InvestigatorId id) {
        CacheKey key = new CacheKey(cardTexture, investigatorPortrait, circular, id);
        Texture cached = MASKED_TEXTURE_CACHE.get(key);
        if (cached == null) {
            Pixmap pixmap = buildMaskedPixmap(cardTexture, investigatorPortrait, circular, id);
            cached = new Texture(new PixmapTextureData(pixmap, null, false, false, true));
            cached.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
            MASKED_TEXTURE_CACHE.put(key, cached);
        }
        TextureRegion textureRegion = new TextureRegion(cached);
        textureRegion.flip(false, true);
        return textureRegion;
    }

    /** Disposes all cached masked textures and their backing pixmaps (called on asset reset). */
    public static void disposeCache() {
        for (Texture texture : MASKED_TEXTURE_CACHE.values()) {
            try {
                texture.getTextureData().consumePixmap().dispose();
            } catch (RuntimeException ignored) {
                // Pixmap may already be disposed during teardown.
            }
            texture.dispose();
        }
        MASKED_TEXTURE_CACHE.clear();
    }

    /** Retain pixels for a managed texture that can reload after Android GL context loss. */
    public static Pixmap buildInvestigatorPortraitPixmap(Texture portraitTexture, InvestigatorId id) {
        return buildMaskedPixmap(portraitTexture, true, false, id);
    }

    private static Pixmap buildMaskedPixmap(Texture cardTexture, boolean investigatorPortrait, boolean circular, InvestigatorId id) {
        IntBuffer viewport = BufferUtils.newIntBuffer(16);
        IntBuffer binding = BufferUtils.newIntBuffer(16);
        Gdx.gl.glGetIntegerv(GL20.GL_VIEWPORT, viewport);
        Gdx.gl.glGetIntegerv(GL20.GL_FRAMEBUFFER_BINDING, binding);
        FrameBuffer buffer = null;
        try {
            buffer = buildMaskedFrameBuffer(cardTexture, investigatorPortrait, circular, id);
            buffer.begin();
            return ScreenUtils.getFrameBufferPixmap(0, 0, buffer.getWidth(), buffer.getHeight());
        } finally {
            if (buffer != null) {
                buffer.end();
                buffer.dispose();
            }
            // FrameBuffer.end() resets to the full screen, which breaks scissor coordinates
            // on letterboxed screens until the next resize.
            Gdx.gl.glBindFramebuffer(GL20.GL_FRAMEBUFFER, binding.get(0));
            Gdx.gl.glViewport(viewport.get(0), viewport.get(1), viewport.get(2), viewport.get(3));
        }
    }

    private static FrameBuffer buildMaskedFrameBuffer(Texture cardTexture, boolean investigatorPortrait, boolean circular, InvestigatorId id) {
        Texture shadowTexture = getTexture(ACTION_BUTTON_CARD_MASK_SHADOW);

        int imageWidth = 320;
        int imageHeight = circular ? imageWidth : 340;
        SpriteBatch spriteBatch = new SpriteBatch();
        Texture maskTexture = circular ? createCircleMask(imageWidth) : getTexture(ACTION_BUTTON_CARD_MASK);
        FrameBuffer frameBuffer = new FrameBuffer(Pixmap.Format.RGBA8888, imageWidth, imageHeight, false);
        try {
            OrthographicCamera camera = new OrthographicCamera(imageWidth, imageHeight);
            camera.position.x = imageWidth / 2f;
            camera.position.y = imageHeight / 2f;
            camera.update();
            spriteBatch.setProjectionMatrix(camera.combined);
            frameBuffer.begin();
            Gdx.gl.glClearColor(0f, 0f, 0f, 0f);
            Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

            spriteBatch.begin();
            if (investigatorPortrait) {
                // Keep the output size, but frame the face and shoulders more closely.
                int sourceWidth = Math.round(cardTexture.getWidth() * 0.5f);
                int cropHeight = Math.min(cardTexture.getHeight(), sourceWidth * imageHeight / imageWidth);
                int cropWidth = cropHeight * imageWidth / imageHeight;
                // Move the crop, never resize it. Face positions differ between the source paintings.
                Vector2 center = portraitCenter(id);
                int cropX = Math.max(0, Math.min(cardTexture.getWidth() - cropWidth,
                        Math.round(center.x * cardTexture.getWidth() / 512f - cropWidth / 2f)));
                int cropY = Math.max(0, Math.min(cardTexture.getHeight() - cropHeight,
                        Math.round(center.y * cardTexture.getHeight() / 768f - cropHeight / 2f)));
                TextureRegion portrait = new TextureRegion(cardTexture, cropX, cropY, cropWidth, cropHeight);
                spriteBatch.draw(portrait, 0, 0, imageWidth, imageHeight);
            } else {
                float offsetX = -(cardTexture.getWidth() - imageWidth) / 2f;
                spriteBatch.draw(cardTexture, offsetX, 0, cardTexture.getWidth(), cardTexture.getHeight());
            }

            spriteBatch.setColor(Color.WHITE);
            spriteBatch.setBlendFunction(GL20.GL_ZERO, GL20.GL_SRC_COLOR);
            spriteBatch.draw(maskTexture, 0, 0, maskTexture.getWidth(), maskTexture.getHeight());

            spriteBatch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
            if (!circular) {
                spriteBatch.draw(shadowTexture, 0, 0, imageWidth, imageHeight);
            }

            spriteBatch.end();
            frameBuffer.end();
            return frameBuffer;
        } catch (RuntimeException failure) {
            frameBuffer.dispose();
            throw failure;
        } finally {
            spriteBatch.dispose();
            if (circular) {
                maskTexture.dispose();
            }
        }
    }

    /** Face centers in the 512x768 source artwork, scaled with the source resolution above. */
    private static Vector2 portraitCenter(InvestigatorId id) {
        if (id == null) return new Vector2(256, 0);
        switch (id) {
            case THE_PROFESSOR: return new Vector2(242, 207);
            case THE_ASTRONOMER: return new Vector2(287, 201);
            case THE_REPORTER: return new Vector2(312, 153);
            case THE_POLITICIAN: return new Vector2(247, 171);
            case THE_BOUNTY_HUNTER: return new Vector2(266, 128);
            case THE_SPY: return new Vector2(264, 143);
            case THE_SAILOR: return new Vector2(255, 143);
            case THE_ENTERTAINER: return new Vector2(288, 136);
            case THE_SOLDIER: return new Vector2(218, 106);
            case THE_REDEEMED_CULTIST: return new Vector2(254, 140);
            case THE_EX_CONVICT: return new Vector2(221, 135);
            case THE_EXPEDITION_LEADER: return new Vector2(210, 132);
            case THE_MUSICIAN: return new Vector2(267, 136);
            case THE_PSYCHIC: return new Vector2(237, 141);
            case THE_MARTIAL_ARTIST: return new Vector2(226, 134);
            case THE_SHAMAN: return new Vector2(250, 156);
            case THE_ROOKIE_COP: return new Vector2(250, 125);
            case THE_ACTRESS: return new Vector2(260, 120);
            case THE_BOOTLEGGER: return new Vector2(222, 139);
            case THE_HANDYMAN: return new Vector2(246, 145);
            case THE_VIOLINIST: return new Vector2(246, 145);
            case THE_WAITRESS: return new Vector2(253, 133);
            case THE_BUTLER: return new Vector2(242, 136);
            case THE_PRIEST: return new Vector2(253, 145);
            case THE_NUN: return new Vector2(273, 144);
            case THE_EXPLORER: return new Vector2(252, 139);
            case THE_DILETTANTE: return new Vector2(256, 166);
            case THE_SALESMAN: return new Vector2(239, 136);
            case THE_DOCTOR: return new Vector2(257, 128);
            case THE_AVIATOR: return new Vector2(254, 174);
            default: return new Vector2(256, 136);
        }
    }

    private static Texture createCircleMask(int size) {
        Pixmap mask = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        mask.setBlending(Pixmap.Blending.None);
        float radius = size / 2f;
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                float dx = x + 0.5f - radius, dy = y + 0.5f - radius;
                float coverage = Math.max(0f, Math.min(1f, radius - (float) Math.sqrt(dx * dx + dy * dy)));
                mask.setColor(coverage, coverage, coverage, coverage);
                mask.drawPixel(x, y);
            }
        }
        Texture texture = new Texture(mask);
        mask.dispose();
        return texture;
    }

    private static final class CacheKey {
        private final int textureIdentity;
        private final boolean investigatorPortrait;
        private final boolean circular;
        private final InvestigatorId id;

        private CacheKey(Texture cardTexture, boolean investigatorPortrait, boolean circular, InvestigatorId id) {
            this.textureIdentity = System.identityHashCode(cardTexture);
            this.investigatorPortrait = investigatorPortrait;
            this.circular = circular;
            this.id = id;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof CacheKey)) return false;
            CacheKey other = (CacheKey) o;
            return textureIdentity == other.textureIdentity
                    && investigatorPortrait == other.investigatorPortrait
                    && circular == other.circular
                    && id == other.id;
        }

        @Override
        public int hashCode() {
            return Objects.hash(textureIdentity, investigatorPortrait, circular, id);
        }
    }
}
