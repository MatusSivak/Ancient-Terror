package sk.sivak.eldritchhorror.core.view.utils;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import org.junit.Test;
import static org.junit.Assert.*;

public class RgbTintActionTest {
    @Test public void passesThroughIntermediateColorAndKeepsOpacityAnimation() {
        Actor actor = new Actor();
        actor.setColor(1, 0, 0, .2f);
        actor.addAction(Actions.alpha(.6f, .8f));
        RgbTintAction.transition(actor, Color.BLUE, .8f);
        assertEquals(1f, actor.getColor().r, 0f);
        actor.act(.4f);
        assertEquals(.5f, actor.getColor().r, .001f);
        assertEquals(.5f, actor.getColor().b, .001f);
        assertEquals(.4f, actor.getColor().a, .001f);
        actor.act(.4f);
        assertEquals(0f, actor.getColor().r, .001f);
        assertEquals(1f, actor.getColor().b, .001f);
        assertEquals(.6f, actor.getColor().a, .001f);
    }

    @Test public void newOmenContinuesFromCurrentColorWithoutAccumulatingActions() {
        Actor actor = new Actor();
        actor.setColor(Color.RED);
        RgbTintAction.transition(actor, Color.BLUE, .8f);
        actor.act(.4f);
        Color halfway = new Color(actor.getColor());
        Color target = new Color(Color.GREEN);
        RgbTintAction.transition(actor, target, .8f);
        target.set(Color.BLACK); // Caller-owned color must not change an in-flight transition.
        assertEquals(halfway, actor.getColor());
        assertEquals(1, actor.getActions().size);
        actor.act(.8f);
        assertEquals(Color.GREEN, actor.getColor());
        assertEquals(0, actor.getActions().size);
    }
}
