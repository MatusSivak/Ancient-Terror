package sk.sivak.eldritchhorror.core.view.map.gate;

import org.junit.Test;
import static org.junit.Assert.*;

public class GatePulseAudioTest {
    @Test public void fadesWithBothMapAxesAndCameraHeight() {
        float near = GatePulseAudio.volume(0, 0, 0, 1);
        assertTrue(near > GatePulseAudio.volume(400, 0, 0, 1));
        assertTrue(near > GatePulseAudio.volume(0, 400, 0, 1));
        assertTrue(near > GatePulseAudio.volume(0, 0, 400, 1));
        assertEquals(GatePulseAudio.volume(400, 0, 0, 1), GatePulseAudio.volume(0, -400, 0, 1), .0001f);
    }

    @Test public void zoomingOutQuietsThePulseEvenAtTheCenter() {
        assertTrue(GatePulseAudio.volume(0, 0, 0, .5f) > GatePulseAudio.volume(0, 0, 0, 1));
        assertTrue(GatePulseAudio.volume(0, 0, 0, 1) > GatePulseAudio.volume(0, 0, 0, 2));
    }

    @Test public void distantAndWrappedCopiesAreSilentAndCloseRangeIsBounded() {
        assertEquals(0f, GatePulseAudio.volume(1200, 0, 0, .1f), 0f);
        assertEquals(0f, GatePulseAudio.volume(2955, 0, 0, .1f), 0f);
        float close = GatePulseAudio.volume(0, 0, 0, 0);
        assertTrue(close > .9f && close <= 1f);
    }
}
