package sk.sivak.eldritchhorror.core.view.components.tutorial;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.utils.BaseDrawable;
import org.junit.Test;

import static org.junit.Assert.*;

public class TouchBlockerTest {
    @Test public void investigatorRemainsClickableAfterMovingAndScaling() {
        Group root = new Group();
        Group investigators = new Group();
        investigators.setPosition(35, 20);
        root.addActor(investigators);
        Actor portrait = new Actor();
        portrait.setBounds(2171, 1574, 100f * 2f / 3f, 100);
        portrait.setOrigin(portrait.getWidth() / 2f, 10);
        investigators.addActor(portrait);
        TouchBlocker blocker = new TouchBlocker(9000, 1800, new BaseDrawable());
        blocker.setX(-3000);
        root.addActor(blocker);
        blocker.followActor(() -> portrait);

        assertPortraitIsClickable(root, portrait);
        Vector2 oldCenter = portrait.localToStageCoordinates(new Vector2(30, 50));
        portrait.moveBy(-600, -250);
        portrait.setScale(1.5f);
        root.act(0);

        assertPortraitIsClickable(root, portrait);
        assertNotSame(portrait, root.hit(oldCenter.x, oldCenter.y, true));
        assertNotNull(root.hit(oldCenter.x, oldCenter.y, true));
    }

    @Test public void switchesWindowToWrappedCopyAndBlocksWhenTargetDisappears() {
        Group root = new Group();
        Actor left = new Actor();
        left.setBounds(100, 400, 70, 100);
        Actor right = new Actor();
        right.setBounds(3100, 400, 70, 100);
        root.addActor(left);
        root.addActor(right);
        TouchBlocker blocker = new TouchBlocker(9000, 1800, new BaseDrawable());
        blocker.setX(-3000);
        root.addActor(blocker);
        Actor[] selected = {left};
        blocker.followActor(() -> selected[0]);
        assertPortraitIsClickable(root, left);
        assertNotSame(right, root.hit(3135, 450, true));

        selected[0] = right;
        root.act(0);
        assertPortraitIsClickable(root, right);
        assertNotSame(left, root.hit(135, 450, true));

        right.remove();
        root.act(0);
        assertNotNull(root.hit(3135, 450, true));
    }

    @Test public void collapsesWindowWhenFollowedActorIsHiddenOrFaded() {
        Group root = new Group();
        Group sheet = new Group();
        Actor card = new Actor();
        card.setBounds(200, 150, 160, 170);
        sheet.addActor(card);
        root.addActor(sheet);
        TouchBlocker blocker = new TouchBlocker(960, 540, new BaseDrawable());
        root.addActor(blocker);
        blocker.followActor(() -> card);

        assertSame(card, root.hit(280, 235, true));
        assertTrue(blocker.getWindowArea().width > 0);

        card.getColor().a = 0f;
        root.act(0);
        assertEquals(0f, blocker.getWindowArea().width, 0.01f);
        assertNotSame(card, root.hit(280, 235, true));

        card.getColor().a = 1f;
        sheet.setVisible(false);
        root.act(0);
        assertEquals(0f, blocker.getWindowArea().width, 0.01f);

        sheet.setVisible(true);
        root.act(0);
        assertSame(card, root.hit(280, 235, true));
    }

    private static void assertPortraitIsClickable(Group root, Actor portrait) {
        for (float x : new float[]{1, portrait.getWidth() / 2f, portrait.getWidth() - 1}) {
            for (float y : new float[]{1, portrait.getHeight() / 2f, portrait.getHeight() - 1}) {
                Vector2 point = portrait.localToStageCoordinates(new Vector2(x, y));
                assertSame(portrait, root.hit(point.x, point.y, true));
            }
        }
        Vector2 outside = portrait.localToStageCoordinates(new Vector2(-2, 50));
        assertNotNull(root.hit(outside.x, outside.y, true));
        assertNotSame(portrait, root.hit(outside.x, outside.y, true));
    }
}
