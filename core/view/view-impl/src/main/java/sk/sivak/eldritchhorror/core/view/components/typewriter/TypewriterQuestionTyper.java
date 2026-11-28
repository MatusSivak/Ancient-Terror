package sk.sivak.eldritchhorror.core.view.components.typewriter;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import rx.Single;
import rx.SingleSubscriber;
import sk.sivak.eldritchhorror.core.view.bigactors.BigActorsManager;
import sk.sivak.eldritchhorror.core.view.utils.FastForwardAction;

import java.util.LinkedList;
import java.util.List;

import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.NEW_FONT_SPECIAL_ELITE;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.getBitmapFontNew;
import static sk.sivak.eldritchhorror.core.view.components.typewriter.TypewriterConstants.BUTTON_BORDER;
import static sk.sivak.eldritchhorror.core.view.components.typewriter.TypewriterConstants.BUTTON_HEIGHT;
import static sk.sivak.eldritchhorror.core.view.components.typewriter.TypewriterConstants.FONT_SCALE;
import static sk.sivak.eldritchhorror.core.view.components.typewriter.TypewriterConstants.NEW_LINE_SPEED;
import static sk.sivak.eldritchhorror.core.view.components.typewriter.TypewriterConstants.TABLE_SCALE;
import static sk.sivak.eldritchhorror.core.view.components.typewriter.TypewriterConstants.TEXT_AREA_WIDTH;
import static sk.sivak.eldritchhorror.core.view.utils.ButtonUtils.addClickListener;
import static sk.sivak.eldritchhorror.core.view.utils.MarkupText.replaceColoredGlyphKeywords;

public class TypewriterQuestionTyper {
    private static final float BUTTON_FONT_SCALE_MULTIPLIER = 1.24f;

    private final TypewriterViewImpl typewriterView;

    public TypewriterQuestionTyper(TypewriterViewImpl typewriterView) {
        this.typewriterView = typewriterView;
    }


    public Single<Integer> typeQuestion(String[] buttonTexts) {
        return Single.create(onSub -> {
            if (FastForwardAction.isOn() && buttonTexts.length == 1) {
                String text = plainText(buttonTexts[0]);
                if (isTestButton(text)) {
                    // Keep the stamped test button on the paper so the performed test stays readable.
                    displayAutoPressedQuestion(buttonTexts, onSub);
                    return;
                }
                if (text.equalsIgnoreCase("OK")) {
                    // The paper stays locked, just as it does after a manual confirmation.
                    onSub.onSuccess(0);
                    return;
                }
            }
            displayQuestion(buttonTexts, onSub);
        });
    }

    private static String plainText(String buttonText) {
        return buttonText.replaceAll("\\[[^\\]]*\\]", "").trim();
    }

    // Test prompts use the skill name, optionally colored and followed by a modifier.
    private static boolean isTestButton(String text) {
        return text.equalsIgnoreCase("Test")
                || text.matches("(Lore|Influence|Observation|Strength|Will)([+-]\\d+)?");
    }

    void displayQuestion(String[] buttonTexts, SingleSubscriber<? super Integer> onSub) {
        displayQuestion(buttonTexts, onSub, false);
    }

    void displayAutoPressedQuestion(String[] buttonTexts, SingleSubscriber<? super Integer> onSub) {
        displayQuestion(buttonTexts, onSub, true);
    }

    private void displayQuestion(String[] buttonTexts, SingleSubscriber<? super Integer> onSub, boolean autoPress) {
        if (typewriterView.getTable() == null) {
            if (com.badlogic.gdx.Gdx.app != null) {
                com.badlogic.gdx.Gdx.app.error("TypewriterQuestionTyper", "displayQuestion called with no active typewriter paper");
            }
            onSub.onSuccess(0);
            return;
        }
        boolean onNewLine = false;
        for (String buttonText : buttonTexts) {
            if (buttonText.length() > 35) {
                onNewLine = true;
                break;
            }
        }

        List<String> answersModified1 = replacePlaceholdersInAnswers(buttonTexts);
        if (onNewLine) {
            List<ButtonData> buttonDatas = createButtonDatas(answersModified1, 350/ FONT_SCALE);
            List<TextButtonWithValue> buttons = createButtons(buttonDatas);
            addButtonsToTableOnNewLine(buttons);
            addClickListenerOnButtons(buttons, onSub);
            if (autoPress) autoPress(buttons, onSub);
        } else {

            BitmapFont bitmapFont = getBitmapFontNew(NEW_FONT_SPECIAL_ELITE);
            float buttonWidth = findButtonWidth(answersModified1, bitmapFont);
            List<ButtonData> buttonDatas = createButtonDatas(answersModified1, buttonWidth);
            List<TextButtonWithValue> buttons = createButtons(buttonDatas);

            addButtonsToTable(buttonWidth * FONT_SCALE, buttons);
            addClickListenerOnButtons(buttons, onSub);
            if (autoPress) autoPress(buttons, onSub);
        }
    }

    private void autoPress(List<TextButtonWithValue> buttons, SingleSubscriber<? super Integer> onSub) {
        press(buttons.get(0), buttons, onSub);
    }

    private void addButtonsToTableOnNewLine(List<TextButtonWithValue> buttons) {
        Table miniTable = new Table();
        for (TextButtonWithValue button : buttons) {
            miniTable.add(button.textButton).width(350).height(BUTTON_HEIGHT).padBottom(5).row();
        }
        typewriterView.getTable().add(miniTable).padTop(0).padBottom(10).row();
        if (!buttons.isEmpty()) typewriterView.playButtonStamp();
        typewriterView.getTable().addAction(Actions.moveBy(0,
                5 + (BUTTON_HEIGHT / 2f) * buttons.size(), NEW_LINE_SPEED));
        typewriterView.increaseOffset(10 + (BUTTON_HEIGHT / 2f) * buttons.size());
        BigActorsManager.unlock(BigActorsManager.BigActorKey.PAPER);
    }

    private void addButtonsToTable(float maxWidth, List<TextButtonWithValue> buttons) {
        Table miniTable = new Table();
        boolean first = true;
        for (TextButtonWithValue button : buttons) {
            if (!first) {
                miniTable.add().width(12f).height(BUTTON_HEIGHT);
            }
            miniTable.add(button.textButton).width(maxWidth).height(BUTTON_HEIGHT);
            first = false;
        }
        miniTable.center();
        typewriterView.getTable().add(miniTable).padTop(10).padBottom(10).row();
        if (!buttons.isEmpty()) typewriterView.playButtonStamp();
        typewriterView.getTable().addAction(Actions.moveBy(0,
                15 + BUTTON_HEIGHT / 2f, NEW_LINE_SPEED));
        typewriterView.increaseOffset(20 + BUTTON_HEIGHT / 2f);
        BigActorsManager.unlock(BigActorsManager.BigActorKey.PAPER);
    }

    private LinkedList<TextButtonWithValue> createButtons(List<ButtonData> buttonDatas) {
        LinkedList<TextButtonWithValue> buttons = new LinkedList<>();
        for (int i = 0; i < buttonDatas.size(); i++) {
            ButtonData buttonData = buttonDatas.get(i);
            TextButton button = typewriterView.createTextButton(buttonData.buttonText);
            button.getStyle().fontColor = Color.WHITE;
            button.getLabel().setColor(Color.WHITE);
            button.getLabel().setFontScale(FONT_SCALE);
            button.getLabel().setAlignment(Align.center, Align.center);
            button.getLabelCell().growX();

            TextButtonWithValue textButtonWithValue = new TextButtonWithValue(button);
            textButtonWithValue.setButtonId(i);
            buttons.add(textButtonWithValue);
        }
        return buttons;
    }

    private List<ButtonData> createButtonDatas(List<String> answersModified1, float maxWidth) {
        List<ButtonData> buttonDatas = new LinkedList<>();
        GlyphLayout glyphLayout = new GlyphLayout();
        BitmapFont buttonFont = getBitmapFontNew(NEW_FONT_SPECIAL_ELITE);
        buttonFont.getData().markupEnabled = true;
        for (String answerModified : answersModified1) {
            ButtonData buttonData = new ButtonData();

            glyphLayout.reset();
            glyphLayout.setText(buttonFont, answerModified, Color.valueOf("F4E8C9"), maxWidth, Align.center, true);

            StringBuilder stringBuilder = new StringBuilder();
            for (int i = 0; i < glyphLayout.runs.size; i++) {
                GlyphLayout.GlyphRun run = glyphLayout.runs.get(i);
                // Color changes create runs too; only a baseline change starts a new line.
                if (i > 0 && glyphLayout.runs.get(i - 1).y != run.y) stringBuilder.append('\n');
                stringBuilder.append("[#").append(run.color).append(']');
                int count = run.glyphs.size;
                if (i + 1 == glyphLayout.runs.size || glyphLayout.runs.get(i + 1).y != run.y) {
                    while (count > 0 && buttonFont.getData().isWhitespace((char)run.glyphs.get(count - 1).id)) count--;
                }
                for (int j = 0; j < count; j++) {
                    char glyph = (char)run.glyphs.get(j).id;
                    if (glyph == '[') stringBuilder.append('[');
                    stringBuilder.append(glyph);
                }
                stringBuilder.append("[]");
            }
            buttonData.buttonText = stringBuilder.toString();
            buttonDatas.add(buttonData);
        }

        return buttonDatas;
    }

    private float findButtonWidth(List<String> answers, BitmapFont font) {
        GlyphLayout layout = new GlyphLayout();
        font.getData().markupEnabled = true;
        float width = 0f;

        for (String answer : answers) {
            String[] lines = answer.split("\n");
            for (String line : lines) {
                layout.setText(font, line);
                width = Math.max(width, layout.width);
            }
        }

        System.out.println(answers + ", findButtonWidth: " + width);
        return Math.max(width + 15, TypewriterConstants.MIN_BUTTON_WIDTH);
        /* TODO clamp
        return MathUtils.clamp(
                ,
                TypewriterConstants.MIN_BUTTON_WIDTH / FONT_SCALE,
                TypewriterConstants.MAX_BUTTON_WIDTH / FONT_SCALE
        );

         */
    }

    private List<String> replacePlaceholdersInAnswers(String[] answers) {
        List<String> answersModified1 = new LinkedList<>();
        for (String answer : answers) {
            // Choices sit on dark wood, unlike the surrounding parchment prose.
            String formattedAnswer = typewriterView.replacePlaceholders(answer)
                    .replace("[#" + TypewriterConstants.HEX_GOOD + "]", "[#B9E6A2]")
                    .replace("[#" + TypewriterConstants.HEX_BAD + "]", "[#FFB4A8]");
            answersModified1.add(replaceColoredGlyphKeywords(formattedAnswer));
        }
        return answersModified1;
    }

    private void addClickListenerOnButtons(List<TextButtonWithValue> buttons, SingleSubscriber<? super Integer> onSub) {
        for (TextButtonWithValue button : buttons) {
            addClickListener(button.getTextButton(), () -> press(button, buttons, onSub));
        }
    }

    private void press(TextButtonWithValue button, List<TextButtonWithValue> buttons, SingleSubscriber<? super Integer> onSub) {
        BigActorsManager.lock(BigActorsManager.BigActorKey.PAPER);
        TextButton textButton = button.getTextButton();
        // Auto-press can run before layout, so use the cell's width rather than the button's raw preferred size.
        float width = textButton.getParent() instanceof Table
                ? ((Table) textButton.getParent()).getCell(textButton).getPrefWidthValue().get(textButton)
                : textButton.getWidth();
        Array<Cell> cells = typewriterView.getTable().getCells();
        cells.get(cells.size - 1).setActor(textButton).height(BUTTON_HEIGHT).width(width);
        for (TextButtonWithValue textButtonWithValue : buttons) {
            textButtonWithValue.getTextButton().clearListeners();
        }

        typewriterView.getTable().addAction(
                Actions.sequence(
                        Actions.moveBy(0,5 + BUTTON_HEIGHT / 2f, NEW_LINE_SPEED),
                        Actions.run( () -> {
                            typewriterView.increaseOffset(5 + BUTTON_HEIGHT / 2f);
                            onSub.onSuccess(button.getButtonId());
                        })
                ));
    }

    private class ButtonData {
        private String buttonText;
    }

    private class TextButtonWithValue{

        private TextButton textButton;
        private int buttonId;

        TextButtonWithValue(TextButton textButton) {
            this.textButton = textButton;
        }

        TextButton getTextButton() {
            return textButton;
        }

        int getButtonId() {
            return buttonId;
        }

        void setButtonId(int buttonId) {
            this.buttonId = buttonId;
        }
    }
}
