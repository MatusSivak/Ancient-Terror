package sk.sivak.eldritchhorror.core.view.initgame;

import com.badlogic.gdx.math.Vector2;
import org.junit.Test;

import static org.junit.Assert.*;
import static sk.sivak.eldritchhorror.core.constants.ViewProperties.VIEWPORT_HEIGHT;
import static sk.sivak.eldritchhorror.core.constants.ViewProperties.VIEWPORT_WIDTH;

public class InitGameChalkboardLayoutTest {

    @Test
    public void shiftsUpperRightChalkboardBelowSkipButtonDuringTutorial() {
        float w = 440f;
        float h = 240f;
        Vector2 pos = InitGameViewImpl.clampChalkboardPosition(
                VIEWPORT_WIDTH / 2f + 270f, VIEWPORT_HEIGHT / 2f + 130f, w, h, true);

        assertTrue("Expected card top below Skip Tutorial button area, got " + (pos.y + h),
                pos.y + h <= VIEWPORT_HEIGHT - 64f + 0.01f);
    }

    @Test
    public void leavesCenteredChalkboardUntouched() {
        float w = 440f;
        float h = 220f;
        Vector2 withSkip = InitGameViewImpl.clampChalkboardPosition(
                VIEWPORT_WIDTH / 2f, VIEWPORT_HEIGHT / 2f, w, h, true);
        Vector2 withoutSkip = InitGameViewImpl.clampChalkboardPosition(
                VIEWPORT_WIDTH / 2f, VIEWPORT_HEIGHT / 2f, w, h, false);

        assertEquals(withoutSkip.x, withSkip.x, 0.001f);
        assertEquals(withoutSkip.y, withSkip.y, 0.001f);
    }
}
