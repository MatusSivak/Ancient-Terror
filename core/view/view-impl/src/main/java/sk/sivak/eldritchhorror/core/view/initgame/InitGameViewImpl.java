package sk.sivak.eldritchhorror.core.view.initgame;

import sk.sivak.eldritchhorror.core.view.utils.BackKeyHandler;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import sk.sivak.eldritchhorror.core.view.components.combat.ThunderEffect;
import sk.sivak.eldritchhorror.core.view.utils.AncientTerrorMenuStyles;
import sk.sivak.eldritchhorror.core.view.components.RestartConfirmationDialog;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.RepeatAction;
import com.badlogic.gdx.scenes.scene2d.ui.Dialog;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.Window;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.Viewport;
import java8.features.function.Supplier;
import rx.Completable;
import rx.Observable;
import rx.Single;
import rx.SingleSubscriber;
import sk.sivak.eldritchhorror.core.constants.AdHandler;
import sk.sivak.eldritchhorror.core.constants.ViewProperties;
import sk.sivak.eldritchhorror.core.constants.ancientone.AncientOneId;
import sk.sivak.eldritchhorror.core.constants.ancientone.AncientOneInfo;
import sk.sivak.eldritchhorror.core.constants.difficulty.DifficultyId;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorInfo;
import sk.sivak.eldritchhorror.core.constants.tracker.GoogleServicesHolder;
import sk.sivak.eldritchhorror.core.constants.tutorial.TouchBlockerData;
import sk.sivak.eldritchhorror.core.controller.InitGameController;
import sk.sivak.eldritchhorror.core.view.InitGameView;
import sk.sivak.eldritchhorror.core.view.ScreenType;
import sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager;
import sk.sivak.eldritchhorror.core.view.bigactors.BigActorsManager;
import sk.sivak.eldritchhorror.core.view.components.investigator.SelectMultipleInvestigators;
import sk.sivak.eldritchhorror.core.view.components.sheet.monster.MonsterCard;
import sk.sivak.eldritchhorror.core.view.components.table.ActorFrame;
import sk.sivak.eldritchhorror.core.view.components.tutorial.Chalkboard;
import sk.sivak.eldritchhorror.core.view.components.tutorial.TutorialNarrationPlayer;
import sk.sivak.eldritchhorror.core.view.components.tutorial.AncientOneEndingDialog;
import sk.sivak.eldritchhorror.core.view.components.tutorial.TouchBlocker;
import sk.sivak.eldritchhorror.core.view.components.tutorial.TutorialPointer;
import sk.sivak.eldritchhorror.core.view.game.HudButtons;
import sk.sivak.eldritchhorror.core.view.game.InfoStage;
import sk.sivak.eldritchhorror.core.view.game.MapStage;
import sk.sivak.eldritchhorror.core.view.handler.ChangeScreenHandler;
import sk.sivak.eldritchhorror.core.view.map.helper.MoveCameraToLocationHelper;
import sk.sivak.eldritchhorror.core.view.map.investigator.InvestigatorUtils;
import sk.sivak.eldritchhorror.core.view.map.LocationPositionResolver;
import sk.sivak.eldritchhorror.core.view.music.NewMusicBox;
import sk.sivak.eldritchhorror.core.view.utils.ButtonUtils;
import sk.sivak.eldritchhorror.core.view.utils.MyMoveToAction;
import sk.sivak.eldritchhorror.core.view.utils.UiText;
import sk.sivak.eldritchhorror.core.view.utils.ViewportLayout;

import java.util.List;

import static sk.sivak.eldritchhorror.core.constants.ViewProperties.VIEWPORT_HEIGHT;
import static sk.sivak.eldritchhorror.core.constants.ViewProperties.VIEWPORT_WIDTH;
import static sk.sivak.eldritchhorror.core.constants.tracker.AnalyticsCategory.AD_MOB;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.NEW_FONT_SPECIAL_ELITE;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.NEW_FONT_LIBRE_BASKERVILLE;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.NEW_FONT_SOURCE_SERIF_4;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.SPLASH;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.SPLASH_TITLE;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.getBitmapFontNew;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.loadTextures1;
import static sk.sivak.eldritchhorror.core.view.initgame.NrPlayersDialog.DIALOG_HEIGHT;
import static sk.sivak.eldritchhorror.core.view.initgame.NrPlayersDialog.DIALOG_WIDTH;
import static sk.sivak.eldritchhorror.core.view.utils.ButtonUtils.addClickListener;
import static sk.sivak.eldritchhorror.core.view.utils.RectangleUtils.randomPointInRectangle;
import static sk.sivak.eldritchhorror.core.view.utils.UiText.get;

/**
 * @author msivak
 */
public class InitGameViewImpl implements Screen, InitGameView {

    private NrPlayersDialog nrPlayersDialog;
    private SelectAncientOneDialog selectAncientOneDialog;
    private Stage stage;
    private Skin skin;
    private ChangeScreenHandler changeScreenHandler;
    private InitGameController controller;
    private MonsterCard monsterCard;
    private Image background;
    private Chalkboard chalkboard;
    private AncientOneEndingDialog ancientOneEndingDialog;
    private boolean screenInitialized;
    private static final float STARTUP_OFFER_DELAY = 1.2f;
    // Once per app process, so returning to the menu from a game does not re-trigger it.
    private static boolean startupOfferShown;
    private TextButton collectionButton;
    private TextButton hallOfFameButton;
    private TextButton replayTutorialButton;
    private Runnable continueGameAction;
    private Runnable newGameAction;
    private TextButton newGameButton;
    private TextButton loadGameButton;
    private NoAdsButton noAdsButton;
    private Runnable replayTutorialAction;
    private SingleSubscriber<? super Integer> numberOfPlayersSingleSubscriber;
    private Runnable removeOnRewardedAdLoadedListener = () -> {};
    private Runnable removeOnRewardedAdFailedToLoadListener = () -> {};
    private Runnable removeSafeAreaListener = () -> {};
    private ImageButton selectedLocaleFlag;
    private Table localeOptions;
    private Image splashTitle;
    private boolean menuDecorationsVisible = true;

    private static final String FLAGS_TEXTURE = "flags/flags.png";
    private static final int FLAGS_COLUMNS = 15;
    private static final int FLAGS_ROWS = 13;
    private static final String LANGUAGE_ENGLISH = "en";
    private static final String LANGUAGE_SLOVAK = "sk";
    private static final float MENU_BUTTON_BOTTOM = 33f;
    private static final float MENU_BUTTON_STEP = 60f;
    private static final float SPLASH_TITLE_SCALE = 0.6f;

    public void setDefaultSkin(Skin skin) {
        this.skin = skin;
    }

    @Override
    public Single<Integer> getNumberOfPlayers() {
        return Single.<Integer>create(sub -> {
            numberOfPlayersSingleSubscriber = sub;
            loadTextures1();
            restoreNoAdsButton();
            nrPlayersDialog.getColor().a = 1f;
            nrPlayersDialog.show(stage);
            nrPlayersDialog.setSize(DIALOG_WIDTH, DIALOG_HEIGHT);
            nrPlayersDialog.setScale(1f);
            nrPlayersDialog.setPosition(
                    VIEWPORT_WIDTH / 2f - nrPlayersDialog.getWidth() / 2f,
                    VIEWPORT_HEIGHT / 2f - nrPlayersDialog.getHeight() / 2f + 20f
            );
            nrPlayersDialog.setSubscriber(sub);
        }).doOnSuccess(x -> {
            collectionButton.remove();
            hallOfFameButton.remove();
            replayTutorialButton.remove();
            noAdsButton.remove();
        });
    }

    private SelectMultipleInvestigators selectMultipleInvestigators;

    @Override
    public Single<InvestigatorInfo[]> selectInvestigators(Integer input, List<InvestigatorInfo> availableInvestigators, Supplier<List<InvestigatorInfo>> initInvestigatorsAction) {
        return refreshPurchasedInvestigators(availableInvestigators, initInvestigatorsAction)
                .flatMap(roster -> Single.<InvestigatorInfo[]>create(sub -> {
            setMenuDecorationsVisible(false);

            Runnable updateAvailableInvestigatorsAction = () ->
                    selectMultipleInvestigators.refreshAvailableInvestigators(initInvestigatorsAction.get());

            selectMultipleInvestigators = new SelectMultipleInvestigators(roster, sub, input, stage);
            selectMultipleInvestigators.setUpdateAvailableInvestigatorsAction(updateAvailableInvestigatorsAction);
            selectMultipleInvestigators.setBackground(background);
            selectMultipleInvestigators.show();


            CustomAssetManager.getTextureAsync("ancient_one/button_shub_niggurath.jpg").toCompletable()
                    .andThen(CustomAssetManager.getTextureAsync("ancient_one/button_yog_sothoth.jpg").toCompletable())
                    .andThen(CustomAssetManager.getTextureAsync("ancient_one/button_cthulhu.jpg").toCompletable())
                    .andThen(CustomAssetManager.getTextureAsync("ancient_one/button_azathoth.jpg").toCompletable()).subscribe();

        }));
    }

    static Single<List<InvestigatorInfo>> refreshPurchasedInvestigators(
            List<InvestigatorInfo> availableInvestigators, Supplier<List<InvestigatorInfo>> refresh) {
        // Basic setup can predate a purchase on the Ancient One screen or a restored entitlement.
        if (InAppPurchaseManager.areBonusInvestigatorsAvailable()) return Single.just(refresh.get());
        return new InAppPurchaseManager().restoreFullGame()
                .map(purchased -> purchased ? refresh.get() : availableInvestigators);
    }

    @Override
    public Single<AncientOneInfo> selectAncientOne(List<AncientOneInfo> availableAncientOnes) {
        return Single.create(sub -> {
            SelectAncientOneTable selectAncientOneTable = new SelectAncientOneTable(
                    availableAncientOnes, InAppPurchaseManager.isFullGamePurchased(), sub);


            setMenuDecorationsVisible(false);
            selectAncientOneTable.setPosition(10f, 15f);
            stage.addActor(selectAncientOneTable);
        });
    }

    @Override
    public Single<DifficultyId> selectDifficulty() {
        return Single.just(DifficultyId.NORMAL);
    }

    @Override
    public void show() {
        setMenuDecorationsVisible(true);
        if (screenInitialized) {
            restoreNoAdsButton();
            initLocaleFromPreferences();
            refreshLocalizedTexts();
            refreshLocaleFlagSelection();
            Gdx.input.setInputProcessor(new InputMultiplexer(InfoStage.getStageSafe(), stage, new BackKeyHandler(this::onBackKey)));
            return;
        }
        initLocaleFromPreferences();
        new InAppPurchaseManager().restoreFullGame().subscribe(this::offerFullGameOnLaunch);
        screenInitialized = true;
        stage = new Stage(ViewportLayout.createCenteredViewport());
        removeSafeAreaListener.run();
        removeSafeAreaListener = ViewportLayout.addSafeAreaListener(this::updateCornerLayout);
        CustomAssetManager.getTextureAsync(SPLASH).subscribe(texture -> {
            background = new Image(CustomAssetManager.getTexture(SPLASH));
            ViewportLayout.coverViewport(background, stage.getViewport());

            background.setScale(1.25f);
            float baseLeft = ViewportLayout.left(stage.getViewport());
            float baseBottom = ViewportLayout.bottom(stage.getViewport());
            MyMoveToAction moveToAction = new MyMoveToAction(new Vector2(baseLeft, baseBottom),
                    () -> {
                        float left = ViewportLayout.left(stage.getViewport());
                        float bottom = ViewportLayout.bottom(stage.getViewport());
                        return randomPointInRectangle(new Vector2(left, bottom),
                                ViewportLayout.width(stage.getViewport()) * 0.25f,
                                ViewportLayout.height(stage.getViewport()) * 0.25f);
                    }, 30f, 1.25f);
            background.addAction(Actions.repeat(RepeatAction.FOREVER,
                    moveToAction));
            stage.getRoot().addActorAt(0, background);
            new ThunderEffect(background).execute();
        });
        CustomAssetManager.getTextureAsync(SPLASH_TITLE).subscribe(texture -> {
            splashTitle = new Image(texture);
            splashTitle.setVisible(menuDecorationsVisible);
            splashTitle.setSize(texture.getWidth() * SPLASH_TITLE_SCALE, texture.getHeight() * SPLASH_TITLE_SCALE);
            splashTitle.setPosition(VIEWPORT_WIDTH / 2f, VIEWPORT_HEIGHT - 20f, Align.top);
            stage.addActor(splashTitle);
        });


        rebuildLocalizedDialogs();


        Gdx.input.setInputProcessor(new InputMultiplexer(InfoStage.getStageSafe(), stage, new BackKeyHandler(this::onBackKey)));
        NewMusicBox.getInstance().changeMusic(NewMusicBox.TRACK_HORROR_GAME_INTRO);


        replayTutorialButton = createMainMenuButton(get("init.tutorial"));
        replayTutorialButton.setPosition(ViewProperties.VIEWPORT_WIDTH/2f - replayTutorialButton.getWidth()/2f, MENU_BUTTON_BOTTOM + 2 * MENU_BUTTON_STEP);
        addClickListener(replayTutorialButton, () -> {
            GoogleServicesHolder.setTutorialPassed(false);
            replayTutorialButton.setTouchable(Touchable.disabled);
            replayTutorial();
            replayTutorialButton.setTouchable(Touchable.enabled);
            if (numberOfPlayersSingleSubscriber != null) {
                numberOfPlayersSingleSubscriber.onSuccess(1);
                nrPlayersDialog.hide();
            }

        });

        collectionButton = createMainMenuButton(get("init.cardsCollection"));
        collectionButton.setPosition(ViewProperties.VIEWPORT_WIDTH/2f - collectionButton.getWidth()/2f, MENU_BUTTON_BOTTOM + MENU_BUTTON_STEP);
        addClickListener(collectionButton, () -> {
            changeScreenHandler.changeScreen(ScreenType.CARDS);
        });

        hallOfFameButton = createMainMenuButton(get("init.hallOfFame"));
        hallOfFameButton.setPosition(ViewProperties.VIEWPORT_WIDTH/2f - hallOfFameButton.getWidth()/2f, MENU_BUTTON_BOTTOM);
        addClickListener(hallOfFameButton, () -> {
            changeScreenHandler.changeScreen(ScreenType.HALL_OF_FAME);
        });



        noAdsButton = new NoAdsButton();
        stage.addActor(noAdsButton);
        initLocaleSelector();
        stage.addActor(selectedLocaleFlag);
        stage.addActor(localeOptions);
        updateCornerLayout();

        if (GoogleServicesHolder.isTutorialPassed()) {
            stage.addActor(collectionButton);
            stage.addActor(hallOfFameButton);
            stage.addActor(replayTutorialButton);
        }

        addSavedGameButtons();
    }

    /**
     * Rebuilds the main menu after returning from a game.
     *
     * @return false when there is no save to continue
     */
    public boolean showSavedGameMenu() {
        if (stage == null) {
            return false;
        }
        reset();
        return addSavedGameButtons();
    }

    private boolean addSavedGameButtons() {
        if (Gdx.files.local("save.json").exists()) {

            loadGameButton = createMainMenuButton(get("init.continue"));
            loadGameButton.setPosition(ViewProperties.VIEWPORT_WIDTH/2f - loadGameButton.getWidth()/2f, MENU_BUTTON_BOTTOM + 4 * MENU_BUTTON_STEP);
            stage.addActor(loadGameButton);
            ButtonUtils.addClickListener(loadGameButton, continueGameAction);

            newGameButton = createMainMenuButton(get("init.newGame"));
            newGameButton.setPosition(ViewProperties.VIEWPORT_WIDTH/2f - newGameButton.getWidth()/2f, MENU_BUTTON_BOTTOM + 3 * MENU_BUTTON_STEP);
            stage.addActor(newGameButton);

            if (!InAppPurchaseManager.isFullGamePurchased()) {
                removeOnRewardedAdLoadedListener.run();
                removeOnRewardedAdFailedToLoadListener.run();
                removeOnRewardedAdLoadedListener = GoogleServicesHolder.getAdHandler().addOnRewardedAdLoadedAction(() -> {
                    GoogleServicesHolder.getAnalyticsTracker().trackInteraction(AD_MOB, "rewarded_ad", "loaded");
                });
                removeOnRewardedAdFailedToLoadListener = GoogleServicesHolder.getAdHandler().addOnRewardedAdFailedToLoadAction(errorCode -> {
                    GoogleServicesHolder.getAnalyticsTracker().trackInteraction(AD_MOB, "rewarded_ad", "load_failed_" + errorCode);
                });
            }


            ButtonUtils.addClickListener(newGameButton, () -> {
                Runnable adRewardedAction = () -> {
                    Gdx.files.local("save.json").delete();
                    newGameButton.remove();
                    loadGameButton.remove();
                    newGameAction.run();
                };

                if (InAppPurchaseManager.isFullGamePurchased()) {
                    adRewardedAction.run();
                    return;
                }
                GoogleServicesHolder.getAdHandler().isRewardedVideoAdLoaded().subscribe(isLoaded -> {
                    Gdx.app.postRunnable(() -> {
                        if (isLoaded) {
                            RestartConfirmationDialog.show(stage).subscribe(answerIsTrue -> {
                                if (!answerIsTrue) {
                                    return;
                                }
                                newGameButton.setDisabled(true);
                                newGameButton.setTouchable(Touchable.disabled);
                                loadGameButton.setDisabled(true);
                                loadGameButton.setTouchable(Touchable.disabled);
                                final boolean[] rewarded = {false};
                                GoogleServicesHolder.getAdHandler().showRewardedAd(new AdHandler.AdCallbacks()
                                        .setOnAdStartedAction(() -> {
                                            GoogleServicesHolder.getAnalyticsTracker().trackInteraction(AD_MOB, "rewarded_ad", "show_started");
                                        })
                                        .setOnAdRewardedAction(() -> {
                                            rewarded[0] = true;
                                            GoogleServicesHolder.getAnalyticsTracker().trackInteraction(AD_MOB, "rewarded_ad", "reward_granted");
                                            adRewardedAction.run();
                                        })
                                        .setOnAdClosedAction(() -> {
                                            if (!rewarded[0]) {
                                                newGameButton.setDisabled(false);
                                                newGameButton.setTouchable(Touchable.enabled);
                                                loadGameButton.setDisabled(false);
                                                loadGameButton.setTouchable(Touchable.enabled);
                                            }
                                        })
                                        .setOnAdFailedToLoadAction(errorCode -> {
                                            GoogleServicesHolder.getAnalyticsTracker().trackInteraction(AD_MOB, "rewarded_ad", "show_failed_" + errorCode);
                                            newGameButton.setDisabled(false);
                                            newGameButton.setTouchable(Touchable.enabled);
                                            loadGameButton.setDisabled(false);
                                            loadGameButton.setTouchable(Touchable.enabled);
                                        }));
                            });
                        } else {
                            adRewardedAction.run();
                        }
                    });
                });
            });
            return true;
        }
        return false;
    }

    private void onBackKey() {
        if (localeOptions != null && localeOptions.isVisible()) {
            closeLocaleOptions();
            return;
        }
        if (Gdx.app.getType() == com.badlogic.gdx.Application.ApplicationType.Android) {
            Gdx.app.exit();
        }
    }

    private void rebuildLocalizedDialogs() {
        Window.WindowStyle windowStyle = new Window.WindowStyle();
        NinePatch background = CustomAssetManager.createMenuDialogPatch();
        background.scale(0.5f, 0.5f);
        windowStyle.background = new NinePatchDrawable(background);
        windowStyle.titleFont = getBitmapFontNew(NEW_FONT_SOURCE_SERIF_4);
        windowStyle.titleFontColor = Color.valueOf("E8D9B0");
        nrPlayersDialog = new NrPlayersDialog(get("init.numberOfInvestigators"), windowStyle);
        selectAncientOneDialog = new SelectAncientOneDialog(get("init.selectAncientOne"), skin);
    }

    private void initLocaleFromPreferences() {
        Preferences preferences = Gdx.app.getPreferences("AncientTerror.xml");
        String preferredLanguage = preferences.getString("ui.language", LANGUAGE_ENGLISH);
        UiText.setLanguage(preferredLanguage);
    }

    private void setMenuDecorationsVisible(boolean visible) {
        menuDecorationsVisible = visible;
        if (splashTitle != null) splashTitle.setVisible(visible);
        if (selectedLocaleFlag != null) selectedLocaleFlag.setVisible(visible);
        closeLocaleOptions();
    }

    private void initLocaleSelector() {
        selectedLocaleFlag = createLocaleFlag(13, 5, null);
        selectedLocaleFlag.setPosition(8f, 8f);
        Label arrow = new Label("v", new Label.LabelStyle(
                getBitmapFontNew(NEW_FONT_SOURCE_SERIF_4), Color.valueOf("E8D9B0")));
        arrow.setFontScale(0.2f);
        selectedLocaleFlag.add(arrow).padLeft(5f);
        selectedLocaleFlag.setWidth(68f);
        localeOptions = new Table();
        localeOptions.add(createLocaleFlag(13, 5, LANGUAGE_ENGLISH)).size(68f, 32f).row();
        localeOptions.add(createLocaleFlag(11, 8, LANGUAGE_SLOVAK)).size(68f, 32f);
        localeOptions.pack();
        localeOptions.setPosition(8f, 44f);
        ButtonUtils.addClickListener(selectedLocaleFlag, () -> {
            localeOptions.setVisible(!localeOptions.isVisible());
            localeOptions.toFront();
            selectedLocaleFlag.setChecked(localeOptions.isVisible());
        });
        stage.addCaptureListener(new InputListener() {
            @Override
            public boolean touchDown(InputEvent event,
                                     float x, float y, int pointer, int button) {
                Actor target = event.getTarget();
                if (!target.isDescendantOf(selectedLocaleFlag) && !target.isDescendantOf(localeOptions)) {
                    closeLocaleOptions();
                }
                return false;
            }

            @Override
            public boolean keyDown(InputEvent event, int keycode) {
                if (keycode == com.badlogic.gdx.Input.Keys.ESCAPE && localeOptions.isVisible()) {
                    closeLocaleOptions();
                    return true;
                }
                return false;
            }
        });
        setMenuDecorationsVisible(menuDecorationsVisible);
        refreshLocaleFlagSelection();
    }

    private void closeLocaleOptions() {
        if (localeOptions != null) localeOptions.setVisible(false);
        if (selectedLocaleFlag != null) selectedLocaleFlag.setChecked(false);
    }

    private ImageButton createLocaleFlag(int row, int column, String languageTag) {
        Texture flagsTexture = CustomAssetManager.getTexture(FLAGS_TEXTURE);
        int regionWidth = flagsTexture.getWidth() / FLAGS_COLUMNS;
        int regionHeight = flagsTexture.getHeight() / FLAGS_ROWS;
        TextureRegion region = new TextureRegion(flagsTexture, (column - 1) * regionWidth, (row - 1) * regionHeight, regionWidth, regionHeight);
        TextButton.TextButtonStyle frame = AncientTerrorMenuStyles.investigatorButton();
        ImageButton.ImageButtonStyle style = new ImageButton.ImageButtonStyle();
        style.up = frame.up;
        style.down = frame.down;
        style.over = frame.over;

        style.checked = AncientTerrorMenuStyles.highlight(frame.up);
        style.checkedOver = style.checked;
        style.imageUp = new TextureRegionDrawable(region);
        ImageButton button = new ImageButton(style);
        AncientTerrorMenuStyles.addFocusHighlight(button);
        button.getImageCell().size(40f, 20f);
        button.setSize(52f, 32f);
        if (languageTag != null) {
            ButtonUtils.addClickListener(button, () -> {
                applyLanguage(languageTag);
                closeLocaleOptions();
            });
        }
        return button;
    }

    private void applyLanguage(String languageTag) {
        if (languageTag.equals(UiText.getLanguage())) {
            return;
        }
        UiText.setLanguage(languageTag);
        rebuildLocalizedDialogs();
        refreshLocalizedTexts();
        refreshLocaleFlagSelection();
    }

    private void refreshLocaleFlagSelection() {
        if (selectedLocaleFlag == null) return;
        boolean englishSelected = LANGUAGE_ENGLISH.equals(UiText.getLanguage());
        Texture texture = CustomAssetManager.getTexture(FLAGS_TEXTURE);
        int width = texture.getWidth() / FLAGS_COLUMNS;
        int height = texture.getHeight() / FLAGS_ROWS;
        TextureRegion region = new TextureRegion(texture,
                (englishSelected ? 4 : 7) * width,
                (englishSelected ? 12 : 10) * height, width, height);
        ImageButton.ImageButtonStyle style = new ImageButton.ImageButtonStyle(selectedLocaleFlag.getStyle());
        style.imageUp = new TextureRegionDrawable(region);
        selectedLocaleFlag.setStyle(style);
        closeLocaleOptions();
    }

    private void refreshLocalizedTexts() {
        if (nrPlayersDialog != null) {
            nrPlayersDialog.getTitleLabel().setText(get("init.numberOfInvestigators"));
        }
        if (selectAncientOneDialog != null) {
            selectAncientOneDialog.getTitleLabel().setText(get("init.selectAncientOne"));
        }
        if (collectionButton != null) {
            collectionButton.setText(get("init.cardsCollection"));
        }
        if (hallOfFameButton != null) {
            hallOfFameButton.setText(get("init.hallOfFame"));
        }
        if (replayTutorialButton != null) {
            replayTutorialButton.setText(get("init.tutorial"));
        }
        if (loadGameButton != null) {
            loadGameButton.setText(get("init.continue"));
        }
        if (newGameButton != null) {
            newGameButton.setText(get("init.newGame"));
        }
    }

    private void replayTutorial() {
        if (replayTutorialAction != null) {
            replayTutorialAction.run();
        }
    }

    public void setReplayTutorialAction(Runnable replayTutorialAction) {
        this.replayTutorialAction = replayTutorialAction;
    }

    private TextButton createMainMenuButton(String text) {
        TextButton button = new TextButton(text, AncientTerrorMenuStyles.button());
        AncientTerrorMenuStyles.makeMomentary(button);
        AncientTerrorMenuStyles.addFocusHighlight(button);
        button.getLabel().setFontScale(0.4f);
        button.setSize(280f, 50f);
        return button;
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        InfoStage.getStageSafe().act();
        stage.act();
        CustomAssetManager.loadAssets();
        stage.draw();
        InfoStage.getStageSafe().draw();

    }

    public void setChangeScreenHandler(ChangeScreenHandler changeScreenHandler) {
        this.changeScreenHandler = changeScreenHandler;
    }

    @Override
    public void toGameScreen() {
        if (changeScreenHandler == null) {
            return;
        }
        changeScreenHandler.changeScreen(ScreenType.GAME);
    }

    @Override
    public void resize(int width, int height) {
        ViewportLayout.updateCentered(stage.getViewport(), width, height);
        InfoStage.resize(width, height);
        if (background != null) {
            ViewportLayout.coverViewportSize(background, stage.getViewport());
        }
        updateCornerLayout();
    }

    private void updateCornerLayout() {
        if (stage == null) return;
        Viewport viewport = stage.getViewport();
        float safeLeft = ViewportLayout.safeLeft(viewport);
        float safeRight = ViewportLayout.safeRight(viewport);
        float safeBottom = ViewportLayout.safeBottom(viewport);
        if (selectedLocaleFlag != null) {
            selectedLocaleFlag.setPosition(safeLeft + 8f, safeBottom + 8f);
        }
        if (localeOptions != null) {
            localeOptions.setPosition(safeLeft + 8f, safeBottom + 44f);
        }
        if (noAdsButton != null) {
            noAdsButton.setPosition(safeRight - noAdsButton.getWidth() - 12f, safeBottom + 12f);
        }
    }

    @Override
    public void pause() {
        TutorialNarrationPlayer.pause();
    }

    @Override
    public void resume() {
        TutorialNarrationPlayer.resume();
    }

    @Override
    public void hide() {
        TutorialNarrationPlayer.stopAndClear();
        closeLocaleOptions();
        removeOnRewardedAdLoadedListener.run();
        removeOnRewardedAdLoadedListener = () -> {};
        removeOnRewardedAdFailedToLoadListener.run();
        removeOnRewardedAdFailedToLoadListener = () -> {};
    }

    @Override
    public void dispose() {
        TutorialNarrationPlayer.stopAndClear();
        removeOnRewardedAdLoadedListener.run();
        removeOnRewardedAdLoadedListener = () -> {};
        removeOnRewardedAdFailedToLoadListener.run();
        removeOnRewardedAdFailedToLoadListener = () -> {};
        removeSafeAreaListener.run();
        removeSafeAreaListener = () -> {};
    }

    public void setController(InitGameController controller) {
        this.controller = controller;
    }

    @Override
    public Completable displayChalkboard(String text, int positionX, int positionY) {
        return displayChalkboard(text, positionX, positionY, true);
    }

    @Override
    public Completable displayChalkboard(String text, int positionX, int positionY, boolean waitOnClick) {
        if (AncientOneEndingDialog.isEndingTextKey(text)) {
            if (chalkboard != null) {
                chalkboard.remove();
            }
            if (ancientOneEndingDialog != null) {
                ancientOneEndingDialog.remove();
            }
            ancientOneEndingDialog = AncientOneEndingDialog.createForTextKey(text);
            InfoStage.getChalkboardLayer().addActor(ancientOneEndingDialog);
            return ancientOneEndingDialog.awaitDismissal();
        }
        if (chalkboard == null) {
            chalkboard = new Chalkboard(skin);
        }
        InfoStage.getChalkboardLayer().addActor(chalkboard);
        TutorialNarrationPlayer.play(text);
        Completable result = chalkboard.display(resolveLocalizedText(text), waitOnClick, text)
                .doOnCompleted(TutorialNarrationPlayer::stop);
        Vector2 pos = clampChalkboardPosition(positionX, positionY,
                chalkboard.getWidth(), chalkboard.getHeight(), !GoogleServicesHolder.isTutorialPassed());
        chalkboard.setPosition(pos.x, pos.y);
        return result;
    }

    static Vector2 clampChalkboardPosition(float centerX, float centerY,
                                           float width, float height, boolean skipButtonVisible) {
        float margin = 10f;
        float x = Math.max(margin, Math.min(centerX - width / 2f, VIEWPORT_WIDTH - width - margin));
        float y = Math.max(margin, Math.min(centerY - height / 2f, VIEWPORT_HEIGHT - height - margin));
        if (skipButtonVisible) {
            float skipReserveLeft = VIEWPORT_WIDTH - 122f;
            float skipReserveBottom = VIEWPORT_HEIGHT - 64f;
            boolean overlapsSkipX = x + width > skipReserveLeft;
            boolean overlapsSkipY = y + height > skipReserveBottom;
            if (overlapsSkipX && overlapsSkipY) {
                y = Math.max(margin, skipReserveBottom - height);
            }
        }
        return new Vector2(x, y);
    }

    public Single<Boolean> displayChalkboardWithNoYesButtons(String text, int positionX, int positionY) {
        if (chalkboard == null) {
            chalkboard = new Chalkboard(skin);
        }
        chalkboard.setPosition(positionX - chalkboard.getWidth()/2f, positionY - chalkboard.getHeight()/2f);
        InfoStage.getChalkboardLayer().addActor(chalkboard);
        return chalkboard.displayWithNoYesButtons(resolveLocalizedText(text));
    }

    private String resolveLocalizedText(String text) {
        if (text == null || text.trim().isEmpty()) {
            return text;
        }
        String localized = UiText.get(text);
        String missingKey = "!" + text + "!";
        if (missingKey.equals(localized)) {
            return text;
        }
        return localized;
    }

    @Override
    public void hideChalkboard() {
        TutorialNarrationPlayer.stopAndClear();
        if (ancientOneEndingDialog != null) {
            ancientOneEndingDialog.remove();
            ancientOneEndingDialog = null;
        }
        if (chalkboard != null) {
            chalkboard.hide();
        }
    }

    @Override
    public void clearTouchBlockers(TouchBlockerData.BlockerTarget blockerTarget) {
        if (blockerTarget == TouchBlockerData.BlockerTarget.INFO_STAGE) {
            InfoStage.getTouchBlockerLayer().clear();
        } else if (blockerTarget == TouchBlockerData.BlockerTarget.MAP) {
            MapStage.getTouchBlockerLayer().clear();
        }
    }
    @Override
    public void displayTouchBlocker(TouchBlockerData data) {
        boolean fullInfoStageBlocker = data.getBlockerTarget() == TouchBlockerData.BlockerTarget.INFO_STAGE
                && data.getBlockerArea().getX() == 0
                && data.getBlockerArea().getY() == 0
                && data.getBlockerArea().getWidth() == VIEWPORT_WIDTH
                && data.getBlockerArea().getHeight() == VIEWPORT_HEIGHT;
        float blockerX = data.getBlockerArea().getX();
        float blockerY = data.getBlockerArea().getY();
        int blockerWidth = data.getBlockerArea().getWidth();
        int blockerHeight = data.getBlockerArea().getHeight();
        if (fullInfoStageBlocker) {
            Viewport infoViewport = InfoStage.getStageSafe().getViewport();
            blockerX = ViewportLayout.left(infoViewport);
            blockerY = ViewportLayout.bottom(infoViewport);
            blockerWidth = Math.round(ViewportLayout.width(infoViewport));
            blockerHeight = Math.round(ViewportLayout.height(infoViewport));
        }
        TouchBlocker touchBlocker = new TouchBlocker(blockerWidth, blockerHeight);
        touchBlocker.setPosition(blockerX, blockerY);
        if (data.getWindowLocation() != null) {
            float windowWidth = Math.max(104f, data.getWindowArea() == null ? 0f : data.getWindowArea().getWidth());
            float windowHeight = Math.max(104f, data.getWindowArea() == null ? 0f : data.getWindowArea().getHeight());
            Rectangle locationWindow = new Rectangle();
            touchBlocker.followWindow(() -> {
                Vector2[] copies = LocationPositionResolver.resolveAll(data.getWindowLocation());
                Vector2 nearest = copies[1];
                float cameraX = MapStage.getCamera().position.x;
                float nearestDistance = Float.POSITIVE_INFINITY;
                for (Vector2 copy : copies) {
                    float distance = Math.abs(copy.x - cameraX);
                    if (distance < nearestDistance) {
                        nearest = copy;
                        nearestDistance = distance;
                    }
                }
                return locationWindow.set(
                        nearest.x - touchBlocker.getX() - windowWidth / 2f,
                        nearest.y - touchBlocker.getY() - windowHeight / 2f,
                        windowWidth, windowHeight);
            });
        } else if (data.getWindowArea() != null) {
            TouchBlockerData.Rectangle area = data.getWindowArea();
            if (fullInfoStageBlocker && area.getX() == 0 && area.getY() == 0
                    && area.getWidth() == VIEWPORT_WIDTH && area.getHeight() == VIEWPORT_HEIGHT) {
                touchBlocker.enableWindow(new Rectangle(0, 0, blockerWidth, blockerHeight));
            } else if (fullInfoStageBlocker) {
                float winX = area.getX() - blockerX;
                float winY = area.getY() - blockerY;
                float winW = area.getX() + area.getWidth() >= VIEWPORT_WIDTH
                        ? blockerWidth - winX : area.getWidth();
                float winH = area.getY() + area.getHeight() >= VIEWPORT_HEIGHT
                        ? blockerHeight - winY : area.getHeight();
                touchBlocker.enableWindow(new Rectangle(winX, winY, winW, winH));
            } else {
                touchBlocker.enableWindow(new Rectangle(area.getX(), area.getY(),
                        area.getWidth(), area.getHeight()));
            }
        }
        if (data.isSemiTransparent()) {
            touchBlocker.setSemiTransparent();
        }
        if (data.isClickthrough()) {
            touchBlocker.setClickable();
        }

        if (data.getBlockerTarget() == TouchBlockerData.BlockerTarget.INFO_STAGE) {
            InfoStage.getTouchBlockerLayer().addActor(touchBlocker);
            if (data.getWindowActorName() != null) {
                touchBlocker.followActor(() -> InfoStage.getStageSafe().getRoot().findActor(data.getWindowActorName()));
            }
        } else if (data.getBlockerTarget() == TouchBlockerData.BlockerTarget.MAP) {
            MapStage.getTouchBlockerLayer().addActor(touchBlocker);
            if (data.getWindowInvestigator() != null) {
                touchBlocker.followActor(() -> {
                    List<Actor> portraits = MapStage.getActor(
                            InvestigatorUtils.getIdLayerResolver(data.getWindowInvestigator(), false));
                    Actor nearest = null;
                    float nearestDistance = Float.POSITIVE_INFINITY;
                    for (Actor portrait : portraits) {
                        float distance = Math.abs(portrait.getX() + portrait.getWidth() / 2f
                                - MapStage.getCamera().position.x);
                        if (distance < nearestDistance) {
                            nearest = portrait;
                            nearestDistance = distance;
                        }
                    }
                    return nearest;
                });
            }
        }
        if (data.getWindowArea() != null || data.getWindowInvestigator() != null || data.getWindowActorName() != null) {
            TutorialPointer.highlight(touchBlocker, !data.isClickthrough());
        }
    }

    @Override
    public Completable showHudButtons() {
        return HudButtons.getInstance().show();
    }

    @Override
    public Completable waitForAncientOneClick() {
        return Completable.create(onSub -> {
            BigActorsManager.createAncientOneCard(AncientOneId.AZATHOTH, false);
            BigActorsManager.getAncientOneCard().setBeforeDisplayAction(() -> {
                BigActorsManager.getAncientOneCard().setBeforeDisplayAction(null);
                onSub.onCompleted();
            });
        });
    }

    @Override
    public Completable waitForReserveClick() {
        return Completable.create(onSub -> {
            BigActorsManager.getReserveSheet().setBeforeDisplayAction(() -> {
                BigActorsManager.getReserveSheet().setBeforeDisplayAction(null);
                onSub.onCompleted();
            });
        });
    }

    @Override
    public Completable waitForMysteryClick() {
        return Completable.create(onSub -> {
            MoveCameraToLocationHelper.setEnabled(true);
            BigActorsManager.getMysteryCard().setBeforeDisplayAction(() -> {
                BigActorsManager.getMysteryCard().setBeforeDisplayAction(null);
                onSub.onCompleted();
            });
        });
    }

    @Override
    public Completable waitForInvestigatorClick() {
        return Completable.create(onSub -> {
            BigActorsManager.getInvestigatorsSheet().setBeforeDisplayAction(() -> {
                BigActorsManager.getInvestigatorsSheet().setBeforeDisplayAction(null);
                hideChalkboard();
                clearTouchBlockers(TouchBlockerData.BlockerTarget.INFO_STAGE);
                TouchBlockerData data = new TouchBlockerData(
                        new TouchBlockerData.Rectangle(0, 0, VIEWPORT_WIDTH, VIEWPORT_HEIGHT),
                        TouchBlockerData.BlockerTarget.INFO_STAGE);
                data.setWindowActorName("tutorial.investigators.portrait");
                data.setSemiTransparent(true);
                displayTouchBlocker(data);
            });
            BigActorsManager.getPassportTable().setBeforeDisplayAction(() -> {
                BigActorsManager.getInvestigatorsSheet().setBeforeDisplayAction(null);
                BigActorsManager.getPassportTable().setBeforeDisplayAction(null);
                onSub.onCompleted();
            });
        });
    }

    @Override
    public Completable waitForAncientOneHide() {
        return Completable.create(onSub -> {
            BigActorsManager.getAncientOneCard().setAfterHideAction(() -> {
                BigActorsManager.getAncientOneCard().setAfterHideAction(null);
                onSub.onCompleted();
            });
        });
    }

    @Override
    public Completable waitForMysteryHide() {
        return Completable.create(onSub -> {
            BigActorsManager.getMysteryCard().setAfterHideAction(() -> {
                BigActorsManager.getMysteryCard().setAfterHideAction(() -> {});
                onSub.onCompleted();
            });
        });
    }

    @Override
    public Completable waitForInvestigatorHide() {
        return Completable.create(onSub -> {
            BigActorsManager.getPassportTable().setBeforeHideAction(() -> {
                BigActorsManager.getPassportTable().setBeforeHideAction(null);
                onSub.onCompleted();
            });
        });
    }

    @Override
    public Completable waitForCharterFlightInspected() {
        return Completable.create(onSub -> {
            BigActorsManager.getReserveSheet().setScaledDownConsumer(in -> {
                BigActorsManager.getReserveSheet().setScaledDownConsumer(cardTemplate -> {});
                BigActorsManager.displayOrHideReserve();
                onSub.onCompleted();
            });
        });
    }

    @Override
    public void save(Object saveData) {
        new SaveLoadGameHelper().save(saveData);
    }

    @Override
    public <T> T load(Class<T> saveDataClazz) {
        return new SaveLoadGameHelper().load(saveDataClazz);
    }

    public void reset() {
        stage.addActor(collectionButton);
        stage.addActor(hallOfFameButton);
        stage.addActor(replayTutorialButton);
        restoreNoAdsButton();
        if (newGameButton != null) {
            newGameButton.remove();
        }
        if (loadGameButton != null) {
            loadGameButton.remove();
        }
    }

    private void offerFullGameOnLaunch(boolean purchased) {
        boolean tutorialPassed = Gdx.app.getPreferences("AncientTerror.xml").getBoolean("TUTORIAL_PASSED", false);
        if (!shouldOfferFullGameOnLaunch(purchased, tutorialPassed, startupOfferShown)) return;
        startupOfferShown = true;
        Gdx.app.postRunnable(() -> {
            if (stage == null) return;
            stage.addAction(Actions.sequence(Actions.delay(STARTUP_OFFER_DELAY), Actions.run(() -> {
                if (!InAppPurchaseManager.isFullGamePurchased()) {
                    FullGamePurchaseDialog.show(stage, this::restoreNoAdsButton);
                }
            })));
        });
    }

    static boolean shouldOfferFullGameOnLaunch(boolean purchased, boolean tutorialPassed, boolean alreadyShown) {
        return !purchased && tutorialPassed && !alreadyShown;
    }

    private void restoreNoAdsButton() {
        if (noAdsButton == null || stage == null) return;
        updateCornerLayout();
        stage.addActor(noAdsButton);
    }

    public void setContinueGameAction(Runnable continueGameAction) {
        this.continueGameAction = continueGameAction;
    }

    public void setNewGameAction(Runnable newGameAction) {
        this.newGameAction = newGameAction;
    }

    @Override
    public String getUnlockedAssets() {
        return Gdx.app.getPreferences("AncientTerror.xml").getString("unlockedAssets");
    }

    @Override
    public String getUnlockedArtifacts() {
        return Gdx.app.getPreferences("AncientTerror.xml").getString("unlockedArtifacts");
    }

    @Override
    public void rewriteUnlockedAssets(String unlockedAssets) {
        Gdx.app.getPreferences("AncientTerror.xml")
                .putString("unlockedAssets", unlockedAssets);
        Gdx.app.getPreferences("AncientTerror.xml").flush();
    }

    @Override
    public void rewriteUnlockedArtifacts(String unlockedArtifacts) {
        Gdx.app.getPreferences("AncientTerror.xml")
                .putString("unlockedArtifacts", unlockedArtifacts);
        Gdx.app.getPreferences("AncientTerror.xml").flush();
    }

    @Override
    public boolean hasPurchasedNoAds() {
        Preferences preferences = Gdx.app.getPreferences("AncientTerror.xml");
        if (preferences.getBoolean("TUTORIAL_PASSED", false)) {
            return InAppPurchaseManager.isFullGamePurchased();
        } else {
            return true;
        }
    }

    @Override
    public boolean hasPurchasedBonusInvestigators() {
        return InAppPurchaseManager.areBonusInvestigatorsAvailable();
    }
}
