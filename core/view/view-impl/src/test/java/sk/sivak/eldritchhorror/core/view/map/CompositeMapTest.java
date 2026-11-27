package sk.sivak.eldritchhorror.core.view.map;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class CompositeMapTest {

    @Test public void fadesLocationLabelsByCameraDistance() {
        assertEquals(1f, CompositeMap.labelAlpha(0f), 0.001f);
        assertEquals(1f, CompositeMap.labelAlpha(50f), 0.001f);
        assertEquals(1f, CompositeMap.labelAlpha(75f), 0.001f);
        assertEquals(0.5f, CompositeMap.labelAlpha(112.5f), 0.001f);
        assertEquals(0f, CompositeMap.labelAlpha(150f), 0.001f);
        assertEquals(0f, CompositeMap.labelAlpha(400f), 0.001f);
    }
}
