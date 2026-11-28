package sk.sivak.eldritchhorror.core.view.components.typewriter;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.rafaskoberg.gdx.typinglabel.TypingAdapter;
import com.rafaskoberg.gdx.typinglabel.TypingLabel;
import rx.Completable;
import rx.CompletableSubscriber;
import rx.Single;
import sk.sivak.eldritchhorror.core.constants.firebase.HallOfFameData;
import sk.sivak.eldritchhorror.core.view.TypewriterView;
import sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager;
import sk.sivak.eldritchhorror.core.view.bigactors.BigActorsManager;
import sk.sivak.eldritchhorror.core.view.components.tutorial.SafeTypingLabel;
import sk.sivak.eldritchhorror.core.view.firebase.FirebaseHallOfFame;
import sk.sivak.eldritchhorror.core.view.game.InfoStage;
import sk.sivak.eldritchhorror.core.view.utils.FastForwardAction;

import java.util.List;

import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.GRAY_BACKGROUND;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.NEW_FONT_SPECIAL_ELITE;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.getBitmapFontNew;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.getSkin;
import static sk.sivak.eldritchhorror.core.view.components.typewriter.TypewriterConstants.BACKGROUND_HEIGHT;
import static sk.sivak.eldritchhorror.core.view.components.typewriter.TypewriterConstants.BACKGROUND_WIDTH;
import static sk.sivak.eldritchhorror.core.view.components.typewriter.TypewriterConstants.BAD_PLACEHOLDER;
import static sk.sivak.eldritchhorror.core.view.components.typewriter.TypewriterConstants.FONT_SCALE;
import static sk.sivak.eldritchhorror.core.view.components.typewriter.TypewriterConstants.GOOD_PLACEHOLDER;
import static sk.sivak.eldritchhorror.core.view.components.typewriter.TypewriterConstants.HEX_BAD;
import static sk.sivak.eldritchhorror.core.view.components.typewriter.TypewriterConstants.HEX_GOOD;
import static sk.sivak.eldritchhorror.core.view.components.typewriter.TypewriterConstants.NEW_LINE_SPEED;
import static sk.sivak.eldritchhorror.core.view.components.typewriter.TypewriterConstants.TABLE_SCALE;
import static sk.sivak.eldritchhorror.core.view.components.typewriter.TypewriterConstants.TEXT_AREA_PAD_TOP;
import static sk.sivak.eldritchhorror.core.view.components.typewriter.TypewriterConstants.TEXT_AREA_WIDTH;
import static sk.sivak.eldritchhorror.core.view.components.typewriter.TypewriterConstants.TEXT_LINE_HEIGHT;
import static sk.sivak.eldritchhorror.core.view.utils.MarkupText.replaceImproveSkillKeywords;
import static sk.sivak.eldritchhorror.core.view.utils.MarkupText.replaceColoredGlyphKeywords;

public class TypewriterViewImpl implements TypewriterView  {
    private TypewriterTableStack typewriterTableStack;
    private final TypewriterHeaderTyper typewriterHeaderTyper;
    private final TypewriterQuestionTyper typewriterQuestionTyper;
    private final TypewriterEffect typewriterEffect;
    private final TypewriterAudio audio = new TypewriterAudio();

    private Color fontColor = Color.BLACK;

    public TypewriterViewImpl() {
        typewriterHeaderTyper = new TypewriterHeaderTyper(this);
        typewriterQuestionTyper = new TypewriterQuestionTyper(this);
        typewriterEffect = new TypewriterEffect(this);
        typewriterTableStack = new TypewriterTableStack();
    }

    private void createTable() {
        Table table = new Table() {
            protected void drawBackground(Batch batch, float parentAlpha, float x, float y) {
                Color color = getColor();
                batch.setColor(color.r, color.g, color.b, color.a * parentAlpha);
                ((TextureRegionDrawable) getBackground()).draw(batch, x + getWidth(), y, 0, 0, getHeight(), getWidth(), 1f, 1f, 90);
            }
        };
        table.setBackground(CustomAssetManager.getTextureRegionDrawable(CustomAssetManager.MYSTERY_BACKGROUND));
        table.setWidth(BACKGROUND_WIDTH * TABLE_SCALE);
        table.setHeight(BACKGROUND_HEIGHT * TABLE_SCALE);

        table.align(Align.top);
        table.padTop(TEXT_AREA_PAD_TOP * TABLE_SCALE);

        table.setTransform(true);

        typewriterTableStack.push(new TypewriterTableStack.TableData(table));
    }

    public TypewriterEffect getTypewriterEffect() {
        return typewriterEffect;
    }

    void increaseOffset(float amount) {
        if (typewriterTableStack.isEmpty()) return;
        typewriterTableStack.peek().increaseOffsetY(amount);
    }

    void setFontColor(Color fontColor) {
        this.fontColor = fontColor;
    }

    public Table getTable() {
        return typewriterTableStack.isEmpty() ? null : typewriterTableStack.peek().getTable();
    }

    public Vector2 getTablePosition() {
        return typewriterTableStack.isEmpty() ? null : typewriterTableStack.peek().getTablePosition();
    }

    public void updateTablePosition(Vector2 vector2) {
        if (typewriterTableStack.isEmpty()) return;
        typewriterTableStack.peek().setTablePosition(vector2);
    }


    @Override
    public Completable typeHeader(String header) {
        return typewriterHeaderTyper.typeHeader(header);
    }

    public Completable typeFlavor(String flavor) {
        return typeTextInternal(flavor + "\n ", Color.BLACK);
    }

    public Completable typeInfo(String regular) {
        return typeTextInternal(replaceColoredGlyphKeywords(regular), Color.BLACK);
    }

    public Completable newLine() {
        return typeTextInternal("\n ", Color.BLACK);
    }

    public Single<Integer> displayButtons(String... buttonTexts) {
        return typewriterQuestionTyper.typeQuestion(buttonTexts);
    }

    private Completable typeTextInternal(String flavor, Color fontColor) {
        return Completable.create(onSub -> {
            this.fontColor = fontColor;
            prepareAndRepeatRuns(flavor, onSub);
        });
    }

    void prepareAndRepeatRuns(String text, CompletableSubscriber onSub) {
        if (typewriterTableStack.isEmpty()) {
            logEmptyStack("prepareAndRepeatRuns");
            onSub.onCompleted();
            return;
        }
        repeatRuns(prepareRuns(text), onSub);
    }

    private static void logEmptyStack(String operation) {
        if (com.badlogic.gdx.Gdx.app != null) {
            com.badlogic.gdx.Gdx.app.error("TypewriterViewImpl", operation + " called with no active typewriter paper");
        }
    }

    void playButtonStamp() {
        audio.buttonsDisplayed();
    }

    void playPaperRemoval() {
        audio.removePaper(FastForwardAction.isOn());
    }

    private List<String> prepareRuns(String text) {
        typewriterTableStack.peek().getTable().addAction(new FastForwardAction<>(Actions.sequence(
                Actions.moveBy(0, TEXT_LINE_HEIGHT, NEW_LINE_SPEED),
                Actions.run(() -> typewriterTableStack.peek().increaseOffsetY(TEXT_LINE_HEIGHT))
        )));
        text = replacePlaceholders(text);
        BitmapFont bitmapFont = getBitmapFontNew(NEW_FONT_SPECIAL_ELITE);
        return TypewriterTextLayout.splitLines(bitmapFont, text, fontColor);
    }

    String replacePlaceholders(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        return replaceImproveSkillKeywords(text
                .replaceAll(BAD_PLACEHOLDER, "[#" + HEX_BAD + "]")
                .replaceAll(GOOD_PLACEHOLDER, "[#" + HEX_GOOD + "]"));
    }

    private void repeatRuns(List<String> runs, CompletableSubscriber onSub) {
        String run = runs.remove(0);
        if (containsPrivateUseGlyph(run)) {
            Label label = createGlyphSafeLabel(run);
            typewriterTableStack.peek().getTable().add(label).width(TEXT_AREA_WIDTH * TABLE_SCALE).height(TEXT_LINE_HEIGHT).center().row();
            if (runs.isEmpty()) {
                InfoStage.getFastForwardButton().setTypewriterTyping(false);
                typewriterTableStack.peek().getTable().addAction(Actions.run(onSub::onCompleted));
            } else {
                typewriterTableStack.peek().getTable().addAction(new FastForwardAction(Actions.sequence(
                        Actions.moveBy(0, TEXT_LINE_HEIGHT, NEW_LINE_SPEED),
                        Actions.run(() -> {
                            typewriterTableStack.peek().increaseOffsetY(TEXT_LINE_HEIGHT);
                            repeatRuns(runs, onSub);
                        })
                )));
            }
            return;
        }

        TypingLabel typingLabel = createTypingLabel(run);
        typewriterTableStack.peek().getTable().add(typingLabel).width(TEXT_AREA_WIDTH * TABLE_SCALE).height(TEXT_LINE_HEIGHT).center().row();

        typingLabel.setTypingListener(new TypingAdapter() {

            @Override
            public void onChar(Character ch) {
                audio.onChar(ch, FastForwardAction.isOn());
                InfoStage.getFastForwardButton().setTypewriterTyping(true);
                if (FastForwardAction.isOn()) {
                    typingLabel.skipToTheEnd();
                }
            }

            @Override
            public void end() {
                if (runs.isEmpty()) {
                    InfoStage.getFastForwardButton().setTypewriterTyping(false);
                    typewriterTableStack.peek().getTable().addAction(Actions.run(onSub::onCompleted));
                } else {
                    typewriterTableStack.peek().getTable().addAction(new FastForwardAction(Actions.sequence(
                            Actions.moveBy(0, TEXT_LINE_HEIGHT, NEW_LINE_SPEED),
                            Actions.run(() -> {
                                typewriterTableStack.peek().increaseOffsetY(TEXT_LINE_HEIGHT);
                                repeatRuns(runs, onSub);
                            })
                    )));
                }

            }
        });
    }

    private boolean containsPrivateUseGlyph(String text) {
        if (text == null) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            if (ch >= '\uE000' && ch <= '\uF8FF') {
                return true;
            }
        }
        return false;
    }

    private Label createGlyphSafeLabel(String text) {
        Label.LabelStyle labelStyle = new Label.LabelStyle(getBitmapFontNew(NEW_FONT_SPECIAL_ELITE), Color.WHITE);
        Label label = new Label(text, labelStyle);
        label.setAlignment(Align.center, Align.center);
        TypewriterTextLayout.configureLine(label);
        return label;
    }

    private TypingLabel createTypingLabel(String text) {
        Label.LabelStyle labelStyle = new Label.LabelStyle(getBitmapFontNew(NEW_FONT_SPECIAL_ELITE), Color.WHITE);
        TypingLabel typingLabel = new SafeTypingLabel(text, labelStyle);
        typingLabel.setAlignment(Align.left, Align.center);
        TypewriterTextLayout.configureLine(typingLabel);
        return typingLabel;
    }

    TextButton createTextButton(String text) {
        TextButton.TextButtonStyle textButtonStyle = new TextButton.TextButtonStyle();
        textButtonStyle.up = new TextureRegionDrawable(CustomAssetManager.getTextureRegionDrawable(GRAY_BACKGROUND)) {

            @Override
            public void draw(Batch batch, float x, float y, float width, float height) {
                float r = batch.getColor().r;
                float g = batch.getColor().g;
                float b = batch.getColor().b;
                float a = batch.getColor().a;
                batch.setColor(r, g, b, a * 0.92f);
                super.draw(batch, x, y, width, height);
                batch.setColor(r, g, b, a);
            }
        };

        textButtonStyle.down = new TextureRegionDrawable(CustomAssetManager.getTextureRegionDrawable(GRAY_BACKGROUND)) {

            @Override
            public void draw(Batch batch, float x, float y, float width, float height) {
                float r = batch.getColor().r;
                float g = batch.getColor().g;
                float b = batch.getColor().b;
                float a = batch.getColor().a;
                batch.setColor(r, g, b, a);
                super.draw(batch, x, y, width, height);
                batch.setColor(r, g, b, a);
            }
        };

        textButtonStyle.checked = textButtonStyle.down;
        textButtonStyle.font = getBitmapFontNew(NEW_FONT_SPECIAL_ELITE);
        TextButton textButton = new TextButton(text, textButtonStyle);
        textButton.getLabel().setColor(Color.WHITE);
        textButton.getLabel().setFontScale(FONT_SCALE);
        return textButton;
    }

    @Override
    public Completable showPaper(boolean newPaper) {
        audio.prepare(CustomAssetManager.getSoundGeneration());
        BigActorsManager.setTypewriterView(this);
        if (newPaper || typewriterTableStack.isEmpty()) {
            createTable();
        }
        CardResolutionArtwork.clearSuspended();
        if (typewriterTableStack.peek().getCardBackground() != null) {
            CardResolutionArtwork.show(InfoStage.getCardResolutionBackgrounds(), typewriterTableStack.peek().getCardBackground());
        }
        return getTypewriterEffect().showPaper();
    }

    @Override
    public Completable showCardResolutionPaper(sk.sivak.eldritchhorror.core.constants.card.CardInfo card) {
        return showArtworkPaper(CardResolutionArtwork.textureName(card));
    }

    @Override
    public Completable showVictoryPaper(sk.sivak.eldritchhorror.core.constants.ancientone.AncientOneId ancientOne) {
        return showArtworkPaper(CardResolutionArtwork.victoryTextureName(ancientOne));
    }

    private Completable showArtworkPaper(String textureName) {
        return Completable.defer(() -> CustomAssetManager.getTextureAsync(textureName)
                .flatMapCompletable(texture -> {
                    com.badlogic.gdx.scenes.scene2d.ui.Image background = CardResolutionArtwork.create(texture);
                    Completable show = showPaper(true);
                    typewriterTableStack.peek().setCardBackground(background);
                    CardResolutionArtwork.show(InfoStage.getCardResolutionBackgrounds(), background);
                    return show;
                }));
    }

    private void removeCardBackground() {
        if (!typewriterTableStack.isEmpty() && typewriterTableStack.peek().getCardBackground() != null) {
            CardResolutionArtwork.hide(typewriterTableStack.peek().getCardBackground());
        }
    }

    @Override
    public Completable finishPaper() {
        if (typewriterTableStack.isEmpty()) {
            logEmptyStack("finishPaper");
            return Completable.complete();
        }
        return getTypewriterEffect().finishPaper().andThen(Completable.create(onSub -> {
            removeCardBackground();
            CardResolutionArtwork.clearSuspended();
            if (!typewriterTableStack.isEmpty()) {
                typewriterTableStack.pop();
            }
            onSub.onCompleted();
        }));
    }

    @Override
    public Completable hidePaper() {
        return hidePaper(false);
    }

    @Override
    public Completable hidePaper(boolean forDiceCheck) {
        return Completable.defer(() -> {
            if (typewriterTableStack.isEmpty()) {
                logEmptyStack("hidePaper");
                return Completable.complete();
            }
            if (forDiceCheck) CardResolutionArtwork.retainDuringDiceCheck(InfoStage.getCardResolutionBackgrounds());
            return getTypewriterEffect().hidePaper().doOnCompleted(() -> {
                if (!typewriterTableStack.isEmpty()) {
                    CardResolutionArtwork.suspend(
                            InfoStage.getCardResolutionBackgrounds(), typewriterTableStack.peek().getCardBackground());
                }
            });
        });
    }

    public void displayOrHide() {
    }

    @Override
    public Single<String> readInput(String label) {
        return Single.create(onSub -> {
            if (typewriterTableStack.isEmpty()) {
                logEmptyStack("readInput");
                onSub.onSuccess("");
                return;
            }
            TypingLabel typingLabel = createTypingLabel(label);
            typingLabel.setWrap(true);
            typingLabel.setTypingListener(new TypingAdapter() {
                @Override public void onChar(Character ch) {
                    audio.onChar(ch, FastForwardAction.isOn());
                }
            });
            typingLabel.setAlignment(Align.left, Align.center);
            typingLabel.setColor(Color.BLACK);

            TextField nameTextField = new TextField("", getSkin());
            nameTextField.setMaxLength(24);

            Table miniTable = new Table();
            miniTable.add(typingLabel).align(Align.right).width(125);
            miniTable.add(nameTextField).align(Align.left).width(200);
            miniTable.padBottom(5);

            typewriterTableStack.peek().getTable().add(miniTable);
            typewriterTableStack.peek().getTable().row();


            typewriterTableStack.peek().getTable().addAction(new FastForwardAction<>(Actions.sequence(
                    Actions.moveBy(0, TEXT_LINE_HEIGHT * 2, NEW_LINE_SPEED),
                    Actions.run(() -> typewriterTableStack.peek().increaseOffsetY(TEXT_LINE_HEIGHT))
            )));

            nameTextField.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    if (nameTextField.getText().length() >= 3) {
                        typewriterQuestionTyper.typeQuestion(new String[]{"Submit"}).subscribe(ok -> {
                            onSub.onSuccess(nameTextField.getText());
                        });
                        nameTextField.removeListener(this);
                    }
                }
            });

        });
    }

    @Override
    public void recordHallOfFame(HallOfFameData hallOfFameData) {
        new FirebaseHallOfFame().recordHallOfFame(hallOfFameData);
    }
}
