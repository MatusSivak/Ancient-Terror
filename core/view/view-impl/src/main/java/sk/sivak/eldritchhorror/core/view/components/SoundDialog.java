package sk.sivak.eldritchhorror.core.view.components;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Dialog;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import sk.sivak.eldritchhorror.core.view.utils.UiSounds;
import sk.sivak.eldritchhorror.core.view.utils.ViewportLayout;

/** Menu/setup dialogs share short open/close cues, including keyboard and Back dismissal. */
public class SoundDialog extends Dialog {
    private boolean announced;
    private final Vector2 backdropBottomLeft = new Vector2();
    private final Vector2 backdropTopRight = new Vector2();

    public SoundDialog(String title, Skin skin) { super(title, skin); }
    public SoundDialog(String title, WindowStyle style) { super(title, style); }

    @Override public Dialog show(Stage stage, Action action) {
        UiSounds.attachButtons(this);
        super.show(stage, action);
        ViewportLayout.centerOnStage(this, stage);
        if (!announced) {
            announced = true;
            UiSounds.play(UiSounds.Cue.POPUP_OPEN);
        }
        return this;
    }

    @Override
    protected void drawStageBackground(Batch batch, float parentAlpha, float x, float y, float width, float height) {
        Stage stage = getStage();
        if (stage != null && stage.getViewport() instanceof ExtendViewport) {
            Viewport viewport = stage.getViewport();
            float left = ViewportLayout.left(viewport);
            float bottom = ViewportLayout.bottom(viewport);
            float right = ViewportLayout.right(viewport);
            float top = ViewportLayout.top(viewport);
            if (isTransform()) {
                stageToLocalCoordinates(backdropBottomLeft.set(left, bottom));
                stageToLocalCoordinates(backdropTopRight.set(right, top));
                super.drawStageBackground(batch, parentAlpha,
                        backdropBottomLeft.x, backdropBottomLeft.y,
                        backdropTopRight.x - backdropBottomLeft.x,
                        backdropTopRight.y - backdropBottomLeft.y);
            } else {
                super.drawStageBackground(batch, parentAlpha, left, bottom, right - left, top - bottom);
            }
            return;
        }
        super.drawStageBackground(batch, parentAlpha, x, y, width, height);
    }

    @Override public void hide(Action action) {
        if (announced) {
            announced = false;
            UiSounds.play(UiSounds.Cue.POPUP_CLOSE);
        }
        super.hide(action);
    }
}
