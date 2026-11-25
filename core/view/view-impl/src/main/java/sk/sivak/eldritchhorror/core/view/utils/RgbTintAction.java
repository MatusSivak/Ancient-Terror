package sk.sivak.eldritchhorror.core.view.utils;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.actions.TemporalAction;

/** Smooth RGB changes without taking ownership of the actor's independently animated opacity. */
public final class RgbTintAction extends TemporalAction {
    public static final float OMEN_DURATION = .8f;
    private final Color from = new Color();
    private final Color to;

    private RgbTintAction(Color to, float duration) {
        super(duration, Interpolation.smooth);
        this.to = new Color(to);
    }

    public static void transition(Actor actor, Color color, float duration) {
        for (int i = actor.getActions().size - 1; i >= 0; i--) {
            Action previous = actor.getActions().get(i);
            if (previous instanceof RgbTintAction) actor.removeAction(previous);
        }
        actor.addAction(new RgbTintAction(color, duration));
    }

    @Override protected void begin() { from.set(getTarget().getColor()); }

    @Override protected void update(float percent) {
        Color current = getTarget().getColor();
        current.r = from.r + (to.r - from.r) * percent;
        current.g = from.g + (to.g - from.g) * percent;
        current.b = from.b + (to.b - from.b) * percent;
    }
}
