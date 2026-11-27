package sk.sivak.eldritchhorror.core.view.components.hud;

import com.badlogic.gdx.scenes.scene2d.Actor;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

public class HudSlideAnimatorTest {

    @Test public void startsHiddenAndSlidesCompletelyOffScreenWhenHiddenMidShow() {
        Actor hud = new Actor();
        hud.setPosition(0f, -72f);
        HudSlideAnimator animator = new HudSlideAnimator(hud, () -> -72f, action -> action);

        assertFalse(hud.isVisible());

        AtomicBoolean showDone = new AtomicBoolean();
        animator.slide(true).subscribe(() -> showDone.set(true));
        assertTrue(hud.isVisible());
        assertTrue(animator.isMoving());

        // Advance halfway through the upward slide.
        hud.act(0.25f);
        assertTrue("HUD should be partway on screen", hud.getY() > -70f && hud.getY() < 0f);

        // Interrupt with hide(): must NOT freeze halfway; must slide all the way to -72 and turn invisible.
        AtomicBoolean hideDone = new AtomicBoolean();
        animator.slide(false).subscribe(() -> hideDone.set(true));
        assertTrue("Previous subscriber should complete on interruption", showDone.get());
        assertTrue(animator.isMoving());

        step(hud, 1.0f);
        assertTrue(hideDone.get());
        assertFalse(animator.isMoving());
        assertFalse(animator.isDisplayed());
        assertEquals(-72f, hud.getY(), 0.01f);
        assertFalse(hud.isVisible());
    }

    @Test public void reversesFromMidHideBackToFullyShown() {
        Actor hud = new Actor();
        hud.setPosition(0f, -70f);
        HudSlideAnimator animator = new HudSlideAnimator(hud, () -> -70f, action -> action);

        animator.slide(true).subscribe();
        step(hud, 1.0f);
        assertEquals(0f, hud.getY(), 0.01f);
        assertTrue(hud.isVisible());

        animator.slide(false).subscribe();
        hud.act(0.2f);
        assertTrue(hud.getY() < 0f && hud.getY() > -70f);

        AtomicBoolean reShown = new AtomicBoolean();
        animator.slide(true).subscribe(() -> reShown.set(true));
        step(hud, 1.0f);

        assertTrue(reShown.get());
        assertTrue(animator.isDisplayed());
        assertEquals(0f, hud.getY(), 0.01f);
        assertTrue(hud.isVisible());
    }

    private static void step(Actor actor, float totalSeconds) {
        for (float t = 0f; t < totalSeconds; t += 0.05f) {
            actor.act(0.05f);
        }
    }
}
