package sk.sivak.eldritchhorror.core.view.test;

import org.junit.Test;
import sk.sivak.eldritchhorror.core.view.components.card.CardTemplate;

import static org.junit.Assert.*;

public class CombatCardLayoutTest {

    @Test
    public void combatDragAndDropShowsAtLeastThreeCardsAtOnce() {
        float infoColumnWidth = 180f;
        float columnGap = 12f;
        float panelPadding = 12f;
        float maxInnerWidth = (TestViewImpl.COMBAT_CONTROLS_RIGHT - TestViewImpl.COMBAT_CONTROLS_LEFT)
                - infoColumnWidth - columnGap - panelPadding;
        float maxGroupHeight = 420f;

        // 3 cards should all fit simultaneously without scrolling
        float scale3 = TestViewImpl.computeCardScale(3, maxInnerWidth, maxGroupHeight, true);
        float width3 = 3 * CardTemplate.CARD_WIDTH * scale3;
        assertTrue("Expected all 3 combat cards to fit inside " + maxInnerWidth + "px, got " + width3,
                width3 <= maxInnerWidth + 0.5f);

        // 5 cards should clamp at a readable scale and still show at least 3 full cards
        float scale5 = TestViewImpl.computeCardScale(5, maxInnerWidth, maxGroupHeight, true);
        float visibleInViewport = maxInnerWidth / (CardTemplate.CARD_WIDTH * scale5);
        assertTrue("Expected at least 3 cards visible in combat viewport, got " + visibleInViewport,
                visibleInViewport >= 3.0f);
    }
}
