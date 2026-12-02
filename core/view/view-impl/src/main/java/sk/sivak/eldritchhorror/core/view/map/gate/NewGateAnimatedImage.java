package sk.sivak.eldritchhorror.core.view.map.gate;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import rx.Completable;
import sk.sivak.eldritchhorror.core.constants.gate.GateColor;
import sk.sivak.eldritchhorror.core.constants.omen.OmenColor;
import sk.sivak.eldritchhorror.core.view.animation.AnimatedImage;
import sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager;
import sk.sivak.eldritchhorror.core.view.utils.RgbTintAction;

public class NewGateAnimatedImage extends Group {

    /** Degrees per second: the gate matching the omen spins a full turn in 8 seconds, the others drift slowly. */
    static final float ACTIVE_SPIN = 45f;
    private static final float INACTIVE_SPIN = 9f;
    private static final float ACTIVITY_FADE_TIME = 0.8f;

    private final Image backgroundImage;
    private final AnimatedImage gateAnimatedImage;
    private final GateColor gateColor;
    private final Color tint;
    private Image omenPulse;
    private boolean active;
    private float activity;
    private boolean pulseSoundEnabled;

    /** Only placed map gates emit sound; gate icons and selection previews stay silent. */
    public void setPulseSoundEnabled(boolean enabled) { pulseSoundEnabled = enabled; }

    public boolean isMatchingOmen() { return active; }

    /** A separate halo leaves the idle vortex animation and the gate's map layer intact. */
    private void setOmenPulse(boolean enabled) {
        if (enabled == (omenPulse != null)) return;
        if (!enabled) {
            omenPulse.remove();
            omenPulse = null;
            return;
        }
        omenPulse = new Image(CustomAssetManager.getTexture("gate/gate_border.png")) {
            @Override public void draw(Batch batch, float parentAlpha) {
                int source = batch.getBlendSrcFunc(), destination = batch.getBlendDstFunc();
                batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
                super.draw(batch, parentAlpha);
                batch.setBlendFunction(source, destination);
            }
        };
        omenPulse.setName("matching-omen-halo");
        omenPulse.setTouchable(Touchable.disabled);
        omenPulse.setSize(getWidth(), getHeight());
        omenPulse.setOrigin(getWidth() / 2f, getHeight() / 2f);
        omenPulse.getColor().set(tint).lerp(Color.WHITE, .45f);
        omenPulse.addAction(Actions.forever(Actions.sequence(
                Actions.run(() -> { if (pulseSoundEnabled) GatePulseAudio.play(this); }),
                Actions.scaleTo(1.1f, 1.1f), Actions.alpha(.95f),
                Actions.parallel(Actions.scaleTo(3.2f, 3.2f, 1.15f, Interpolation.pow2Out),
                        Actions.fadeOut(1.15f, Interpolation.sineIn)), Actions.delay(.15f))));
        addActor(omenPulse);
    }

    public NewGateAnimatedImage(GateColor gateColor, OmenColor omenColor) {
        this.gateColor = gateColor;
        tint = toLibgdxColor(gateColor);
        setTouchable(Touchable.disabled);
        backgroundImage = new Image(CustomAssetManager.getTexture("gate/gate_border.png"));
        gateAnimatedImage = new AnimatedImage(new Animation<>(0.04f, CustomAssetManager.getGateAnimation(), Animation.PlayMode.LOOP));

        backgroundImage.setScale(2.1f);
        gateAnimatedImage.setScale(1.375f);

        backgroundImage.setColor(tint.r, tint.g, tint.b, 0.7f);

        addActor(backgroundImage);
        addActor(gateAnimatedImage);
        updateOmen(omenColor);
        activity = active ? 1f : 0f;
    }

    @Override
    public void act(float delta) {
        super.act(delta);
        float step = delta / ACTIVITY_FADE_TIME;
        activity = active ? Math.min(1f, activity + step) : Math.max(0f, activity - step);
        float spin = MathUtils.lerp(INACTIVE_SPIN, ACTIVE_SPIN, getLightLevel()) * delta;
        backgroundImage.setRotation((backgroundImage.getRotation() + spin) % 360f);
        gateAnimatedImage.setRotation((gateAnimatedImage.getRotation() + spin) % 360f);
    }

    public Completable closeGate() {
        return Completable.create(onSub -> {
            setOmenPulse(false);
            if (getStage() == null) {
                onSub.onCompleted();
                return;
            }
            // Keep the closing gate and its mist below monsters, in the same map coordinates.
            Group parent = getParent();
            int layerIndex = getZIndex();
            Vector2 center = localToParentCoordinates(new Vector2(getWidth() / 2f, getHeight() / 2f));
            Group portrait = new Group();
            portrait.setName("closing-gate-portrait");
            // The halo extends beyond the gate's nominal bounds. Include it in the torn snapshots.
            portrait.setSize(getWidth() * 2.4f, getHeight() * 2.4f);
            portrait.setOrigin(portrait.getWidth() / 2f, portrait.getHeight() / 2f);
            portrait.setPosition(center.x - portrait.getWidth() / 2f, center.y - portrait.getHeight() / 2f);
            portrait.setScale(getScaleX(), getScaleY());
            gateAnimatedImage.clearActions();
            backgroundImage.clearActions();
            for (Image layer : new Image[]{backgroundImage, gateAnimatedImage}) {
                layer.setPosition((portrait.getWidth() - getWidth()) / 2f,
                        (portrait.getHeight() - getHeight()) / 2f);
                portrait.addActor(layer);
            }
            clearActions();
            remove();
            parent.addActorAt(layerIndex, portrait);
            GateDissipateAnimation.start(portrait, backgroundImage, gateAnimatedImage,
                    tint, "gate-close", onSub);
        });
    }

    public void updateOmen(OmenColor omenColor) {
        boolean matches = omenColor != null && gateColor.equals(omenColor.toGateColor());
        setOmenPulse(matches);
        setVortexHighlighted(matches);
    }

    public void setVortexHighlighted(boolean highlighted) {
        active = highlighted;
        float brightness = highlighted ? 1f : .6f;
        Color target = new Color(tint.r * brightness, tint.g * brightness, tint.b * brightness, 1f);
        if (getStage() == null) gateAnimatedImage.setColor(target);
        else RgbTintAction.transition(gateAnimatedImage, target, RgbTintAction.OMEN_DURATION);
        gateAnimatedImage.setFrameDuration(highlighted ? .04f : .08f);
    }

    public Color getLightColor() {
        return tint;
    }

    /** 1 while the gate matches the current omen and lights the map around it, 0 for a dormant gate. */
    public float getLightLevel() {
        return Interpolation.smooth.apply(activity);
    }

    public static Color toLibgdxColor(GateColor gateColor) {
        switch (gateColor) {
            case RED:   return new Color(1f, 0.3f, 0.3f, 1f);
            case GREEN: return new Color(0.3f, 1f, 0.3f, 1f);
            case BLUE:  return new Color(0.3f, 0.6f, 1f, 1f);
            default:    return Color.WHITE.cpy();
        }
    }

    @Override
    public void setOrigin(float originX, float originY) {
        super.setOrigin(originX, originY);
        for (Actor child : getChildren()) {
            child.setOrigin(originX, originY);
        }
    }

    @Override
    protected void sizeChanged() {
        super.sizeChanged();
        for (Actor child : getChildren()) {
            child.setSize(getWidth(), getHeight());
        }
        // Selection animates the gate size without resizing its surrounding panel.
        // Keep both rotating layers centered on their current bounds.
        setOrigin(getWidth() / 2f, getHeight() / 2f);
    }
}
