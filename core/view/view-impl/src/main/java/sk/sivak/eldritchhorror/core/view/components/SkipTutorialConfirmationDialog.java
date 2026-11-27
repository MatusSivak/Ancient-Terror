package sk.sivak.eldritchhorror.core.view.components;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Dialog;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.Window;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.utils.Align;
import rx.Single;
import sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager;
import sk.sivak.eldritchhorror.core.view.utils.AncientTerrorMenuStyles;

import static sk.sivak.eldritchhorror.core.view.utils.UiText.get;

/** Confirmation prompt shown before skipping the interactive tutorial. */
public final class SkipTutorialConfirmationDialog {
    private SkipTutorialConfirmationDialog() { }

    public static Single<Boolean> show(Stage stage) {
        return Single.create(subscriber -> {
            NinePatch background = CustomAssetManager.createMenuDialogPatch();
            background.scale(0.5f, 0.5f);
            Window.WindowStyle style = new Window.WindowStyle();
            style.background = new NinePatchDrawable(background);
            style.titleFont = CustomAssetManager.getBitmapFontNew(CustomAssetManager.NEW_FONT_SOURCE_SERIF_4);
            style.titleFontColor = Color.valueOf("E8D9B0");
            Dialog dialog = new SoundDialog(get("game.skipTutorialTitle"), style) {
                private boolean answered;

                @Override
                protected void result(Object answer) {
                    if (answered) return;
                    answered = true;
                    if (!subscriber.isUnsubscribed()) subscriber.onSuccess(Boolean.TRUE.equals(answer));
                }
            };
            dialog.setMovable(false);
            dialog.getTitleLabel().setAlignment(Align.center);
            dialog.getTitleLabel().setFontScale(0.5f);
            Label question = new Label(get("game.skipTutorialQuestion"),
                    new Label.LabelStyle(style.titleFont, Color.valueOf("F2E8CE")));
            question.setFontScale(0.38f);
            question.setWrap(true);
            question.setAlignment(Align.center);
            dialog.getContentTable().pad(20f, 16f, 22f, 16f);
            dialog.getContentTable().add(question).width(380f);
            dialog.getButtonTable().defaults().width(180f).height(50f).pad(6f);
            dialog.button(button(get("dialog.no")), false);
            dialog.button(button(get("dialog.yes")), true);
            dialog.key(Input.Keys.ESCAPE, false);
            dialog.key(Input.Keys.BACK, false);
            dialog.show(stage);
        });
    }

    private static TextButton button(String text) {
        TextButton button = new TextButton(text, AncientTerrorMenuStyles.button());
        button.getLabel().setFontScale(0.4f);
        button.getStyle().checked = null;
        button.getStyle().checkedFontColor = null;
        AncientTerrorMenuStyles.addFocusHighlight(button);
        return button;
    }
}
