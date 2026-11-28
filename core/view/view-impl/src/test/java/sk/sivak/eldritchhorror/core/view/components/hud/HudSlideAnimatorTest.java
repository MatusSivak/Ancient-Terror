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

    @Test public void respectsDynamicScreenEdgeAnchorsAndSyncsOnResize() {
        float[] anchorX = {-120f};
        float[] shownY = {0f};
        float[] hiddenY = {-72f};
        Actor hud = new Actor();
        hud.setPosition(anchorX[0], hiddenY[0]);
        HudSlideAnimator animator = new HudSlideAnimator(hud,
                () -> anchorX[0], () -> shownY[0], () -> hiddenY[0], action -> action);

        animator.slide(true).subscribe();
        step(hud, 1.0f);
        assertEquals(-120f, hud.getX(), 0.01f);
        assertEquals(0f, hud.getY(), 0.01f);
        assertTrue(hud.isVisible());

        // Simulate display cutout inset change / resize while HUD is visible.
        anchorX[0] = -65f;
        shownY[0] = -90f;
        animator.syncLayout();
        assertEquals(-65f, hud.getX(), 0.01f);
        assertEquals(-90f, hud.getY(), 0.01f);

        animator.slide(false).subscribe();
        step(hud, 1.0f);
        assertEquals(-65f, hud.getX(), 0.01f);
        assertEquals(-72f, hud.getY(), 0.01f);
        assertFalse(hud.isVisible());
    }

    private static void step(Actor actor, float totalSeconds) {
        for (float t = 0f; t < totalSeconds; t += 0.05f) {
            actor.act(0.05f);
        }
    }
}
