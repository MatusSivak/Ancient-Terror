package sk.sivak.eldritchhorror.core.view.components.card;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.math.Vector2;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorId;

import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.*;

public class CardMaskedImageBuilder {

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
        FrameBuffer frameBuffer = buildMaskedFrameBuffer(cardTexture, investigatorPortrait, circular, id);
        TextureRegion textureRegion = new TextureRegion(frameBuffer.getColorBufferTexture());
        textureRegion.flip(false, true);
        return textureRegion;
    }

    /** Retain pixels for a managed texture that can reload after Android GL context loss. */
    public static Pixmap buildInvestigatorPortraitPixmap(Texture portraitTexture, InvestigatorId id) {
        java.nio.IntBuffer viewport = com.badlogic.gdx.utils.BufferUtils.newIntBuffer(16);
        java.nio.IntBuffer binding = com.badlogic.gdx.utils.BufferUtils.newIntBuffer(16);
        Gdx.gl.glGetIntegerv(GL20.GL_VIEWPORT, viewport);
        Gdx.gl.glGetIntegerv(GL20.GL_FRAMEBUFFER_BINDING, binding);
        FrameBuffer buffer = null;
        try {
            buffer = buildMaskedFrameBuffer(portraitTexture, true, false, id);
            buffer.begin();
            return com.badlogic.gdx.utils.ScreenUtils.getFrameBufferPixmap(0, 0, buffer.getWidth(), buffer.getHeight());
        } finally {
            if (buffer != null) {
                buffer.end();
                buffer.dispose();
            }
            // FrameBuffer.end() resets to the full screen, which breaks the selection
            // pane's scissor coordinates on letterboxed phones until the next resize.
            Gdx.gl.glBindFramebuffer(GL20.GL_FRAMEBUFFER, binding.get(0));
            Gdx.gl.glViewport(viewport.get(0), viewport.get(1), viewport.get(2), viewport.get(3));
        }
    }

    private static FrameBuffer buildMaskedFrameBuffer(Texture cardTexture, boolean investigatorPortrait, boolean circular, InvestigatorId id) {
        Texture shadowTexture = getTexture(ACTION_BUTTON_CARD_MASK_SHADOW);

        int imageWidth = 320;
        int imageHeight = circular ? imageWidth : 340;
        SpriteBatch spriteBatch = new SpriteBatch();
        OrthographicCamera camera = new OrthographicCamera(imageWidth, imageHeight);
        camera.position.x = imageWidth / 2;
        camera.position.y = imageHeight / 2;
        camera.update();
        spriteBatch.setProjectionMatrix(camera.combined);
        FrameBuffer frameBuffer = new FrameBuffer(Pixmap.Format.RGBA8888, imageWidth, imageHeight, false);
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
            spriteBatch.draw(cardTexture,offsetX, 0,cardTexture.getWidth(),cardTexture.getHeight());
        }

        spriteBatch.setColor(Color.WHITE);
        spriteBatch.setBlendFunction(GL20.GL_ZERO, GL20.GL_SRC_COLOR);
        Texture maskTexture = circular ? createCircleMask(imageWidth) : getTexture(ACTION_BUTTON_CARD_MASK);
        spriteBatch.draw(maskTexture, 0, 0, maskTexture.getWidth(), maskTexture.getHeight());

        spriteBatch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        if (!circular) {
            spriteBatch.draw(shadowTexture,0,0,imageWidth,imageHeight);
        }

        spriteBatch.end();
        frameBuffer.end();
        spriteBatch.dispose();
        if (circular) maskTexture.dispose();
        return frameBuffer;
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
}
