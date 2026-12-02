package sk.sivak.eldritchhorror.core.view.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.RepeatAction;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Scaling;
import java8.features.function.Consumer;
import java8.features.stream.Stream;
import rx.Completable;
import sk.sivak.eldritchhorror.core.constants.ViewProperties;
import sk.sivak.eldritchhorror.core.constants.investigator.InvestigatorBasics;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.constants.location.LocationType;
import sk.sivak.eldritchhorror.core.controller.GameController;
import sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager;
import sk.sivak.eldritchhorror.core.view.game.MapStage;
import sk.sivak.eldritchhorror.core.view.map.LocationPositionResolver;
import sk.sivak.eldritchhorror.core.view.map.MapUtils;
import sk.sivak.eldritchhorror.core.view.map.helper.MoveCameraToLocationHelper;
import sk.sivak.eldritchhorror.core.view.map.investigator.InvestigatorImage;
import sk.sivak.eldritchhorror.core.view.music.NewMusicBox;
import sk.sivak.eldritchhorror.core.view.shader.LitImage;

import java.util.List;

import static sk.sivak.eldritchhorror.core.constants.ViewProperties.FAST_ACTION_DURATION;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.LOST_IN_TIME_AND_SPACE;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.SPACE;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.getTextureRegion;
import static sk.sivak.eldritchhorror.core.view.map.helper.MoveCameraToLocationHelper.moveCameraToPosition;
import static sk.sivak.eldritchhorror.core.view.utils.RectangleUtils.randomPointInRectangle;

public class BackgroundUtils {
    public static final String PANNING_BACKGROUND_NAME = "panning-background";
    private static final Object FADING_OUT = new Object();

    private static final float COMBAT_BRIGHTNESS = 0.58f;

    private Stage backgroundStage;
    private final GameController gameController;
    private String currentBackgroundName;

    public BackgroundUtils(Stage backgroundStage, GameController gameController) {
        this.backgroundStage = backgroundStage;
        this.gameController = gameController;
    }

    public void toLostInTimeAndSpaceBackground() {
        NewMusicBox.getInstance().changeMusic(NewMusicBox.PREPARE_BOARD_OR_TYPEWRITER);
        Image newBackground = toBackground(LOST_IN_TIME_AND_SPACE);
        newBackground.setName(PANNING_BACKGROUND_NAME);
        newBackground.setScale(1.25f);
        float baseLeft = ViewportLayout.left(backgroundStage.getViewport());
        float baseBottom = ViewportLayout.bottom(backgroundStage.getViewport());
        MyMoveToAction moveToAction = new MyMoveToAction(new Vector2(baseLeft, baseBottom),
                () -> {
                    float left = ViewportLayout.left(backgroundStage.getViewport());
                    float bottom = ViewportLayout.bottom(backgroundStage.getViewport());
                    float panWidth = ViewportLayout.width(backgroundStage.getViewport()) * 0.25f;
                    float panHeight = ViewportLayout.height(backgroundStage.getViewport()) * 0.25f;
                    return randomPointInRectangle(new Vector2(left, bottom), panWidth, panHeight);
                }, 30f, 1.25f);
        newBackground.addAction(Actions.repeat(RepeatAction.FOREVER,
                moveToAction));
    }

    public Completable showLocationBackground(LocationId locationId, List<InvestigatorBasics> investigatorsAtLocation) {
        Consumer<Image> imageConsumer = image -> {
            NewMusicBox.getInstance().changeMusic(NewMusicBox.PREPARE_BOARD_OR_TYPEWRITER);
            image.setOrigin(Align.center);
            scaleDownBackground(image);
        };
        String path = resolveBackgroundPath("encounter/background/" + locationId.lastWordToCamelCase() + ".jpg", locationId);
        return showBackground(
                path,
                imageConsumer,
                investigatorsAtLocation);
    }

    private String resolveBackgroundPath(String path, LocationId fallbackLocation) {
        if (Gdx.files != null && path != null && path.startsWith("encounter/background/") && !Gdx.files.internal(path).exists()) {
            if (fallbackLocation != null) {
                return fallbackLocation.isCity() ? CustomAssetManager.ENCOUNTER_CITY : CustomAssetManager.ENCOUNTER_WILDERNESS;
            }
            return CustomAssetManager.ENCOUNTER_CITY;
        }
        return path;
    }

    private void scaleDownBackground(Image image) {
        if (!Gdx.app.getPreferences("AncientTerror.xml").getBoolean("strobe_disabled")) {
            image.setScale(1.5f);
            image.addAction(Actions.scaleTo(1f, 1f, 5f, Interpolation.sineOut));
        }
    }

    public Completable showLocationTypeBackground(LocationType locationType, List<InvestigatorBasics> investigatorsAtLocation) {
        return showBackground("encounter/background/" + locationType.getValue() + ".jpg", image -> {
            NewMusicBox.getInstance().changeMusic(NewMusicBox.PREPARE_BOARD_OR_TYPEWRITER);
            scaleDownBackground(image);
        }, investigatorsAtLocation);
    }

    public Completable showResearchBackground(LocationType locationType, List<InvestigatorBasics> investigatorsAtLocation) {
        return showBackground("encounter/background/Research_" + locationType.getValue() + ".jpg", image -> {
            NewMusicBox.getInstance().changeMusic(NewMusicBox.PREPARE_BOARD_OR_TYPEWRITER);
            scaleDownBackground(image);
        }, investigatorsAtLocation);
    }

    public Completable showCustomBackground(String backgroundId, List<InvestigatorBasics> investigatorsAtLocation) {
        return showBackground("encounter/background/" + backgroundId + ".jpg", image -> {
            NewMusicBox.getInstance().changeMusic(NewMusicBox.PREPARE_BOARD_OR_TYPEWRITER);
            scaleDownBackground(image);
        }, investigatorsAtLocation);
    }

    public Completable showWorldBackground() {
        return Completable.create(onSub -> {
            MapStage.setWorldVisibility(true);
            for (Actor investigatorImage : MapStage.getAllActors(MapStage.getInvestigatorLayer())) {
                investigatorImage.addAction(Actions.alpha(1f, FAST_ACTION_DURATION));
            }
            NewMusicBox.getInstance().changeMusic(NewMusicBox.TRACK_HORROR_GAME_INTRO);
            MapStage.addDragAndZoomListeners();
            MapUtils.enableCameraPositionFix();
            toBackground(SPACE);
            backgroundStage.addAction(Actions.delay(1f, Actions.run(onSub::onCompleted)));
        });
    }

    public Completable showCombatBackground(String backgroundName, List<InvestigatorBasics> investigatorsAtLocation) {
        return showBackground(backgroundName, image -> {
            NewMusicBox.getInstance().changeMusic(NewMusicBox.TRACK_COMBAT);
            scaleDownBackground(image);
        }, investigatorsAtLocation);
    }

    private Completable showBackground(String textureName,
                                       Consumer<Image> withBackgroundImage,
                                       List<InvestigatorBasics> investigatorsAtLocation) {
        return Completable.create(onSub -> {
            hideInvestigatorsNotOnThisLocation(investigatorsAtLocation);

            backgroundStage.addAction(new FastForwardAction<>(Actions.sequence(
                    Actions.run(() -> {
                        if (!investigatorsAtLocation.isEmpty()) {
                            Vector2 centerPosition = LocationPositionResolver.resolve(investigatorsAtLocation.get(0).getLocationId());
                            Vector2 newCameraPosition = new Vector2(
                                    centerPosition.x + 310,
                                    centerPosition.y + 150);
                            moveCameraToPosition(newCameraPosition, onSub, 1.0f);
                        }
                        MapUtils.disableCameraPositionFix();
                        MapStage.setWorldVisibility(false);
                        MapStage.removeDragAndZoomListeners();
                        CustomAssetManager.getTextureAsync(textureName).subscribe(texture -> {
                            withBackgroundImage.accept(toBackground(textureName));
                        });
                        MapStage.getInvestigatorLayer().clearActions();
                    })
            )));
        });
    }

    private void hideInvestigatorsNotOnThisLocation(List<InvestigatorBasics> investigatorsAtLocation) {
        for (Actor actor : MapStage.getAllActors(MapStage.getInvestigatorLayer())) {
            InvestigatorImage investigatorImage = (InvestigatorImage) actor;
            boolean isOnCurrentSpace = Stream.anyMatch(investigatorsAtLocation,
                    ib -> ib.getInvestigatorId() == investigatorImage.getInvestigatorId());
            if (isOnCurrentSpace) {
                continue;
            }
            investigatorImage.addAction(Actions.alpha(0, FAST_ACTION_DURATION));
        }
    }

    public Completable hideBackground() {
        return Completable.create(onSub -> {
            currentBackgroundName = currentBackgroundName == null ? SPACE : currentBackgroundName;
            if (currentBackgroundName.equals(SPACE)) {
                // The map is already visible; switching back to a stale encounter background
                // would disable camera movement (e.g. the second of several spawned clues).
                onSub.onCompleted();
                return;
            }
            String backgroundName = gameController.getPreviousBackgroundName() == null ? SPACE : gameController.getPreviousBackgroundName();
            backgroundName = resolveBackgroundPath(backgroundName, null);
            if (currentBackgroundName.equals(backgroundName)) {
                backgroundName = SPACE; // investigator1: CITY -> investigator1: CITY
            }
            NewMusicBox.getInstance().backToPreviousTrack();
            MoveCameraToLocationHelper.setEnabled(true);
            backgroundStage.addAction(new FastForwardAction<>(Actions.sequence(
                    Actions.run(new ChangeBackgroundAction(backgroundName)),
                    new FastForwardAction<>(Actions.delay(1f, Actions.run(onSub::onCompleted)))
            )));
        });
    }

    private class ChangeBackgroundAction implements Runnable {

        private String backgroundName;

        public ChangeBackgroundAction(String backgroundName) {
            this.backgroundName = backgroundName;
        }

        @Override
        public void run() {
            if (SPACE.equals(backgroundName)) {
                MapStage.setWorldVisibility(true);
                for (Actor investigatorImage : MapStage.getAllActors(MapStage.getInvestigatorLayer())) {
                    investigatorImage.addAction(Actions.alpha(1f, FAST_ACTION_DURATION));
                }
                MapStage.addDragAndZoomListeners();
                MapUtils.enableCameraPositionFix();
                }

            CustomAssetManager.getTextureAsync(backgroundName).subscribe(ok -> {
                toBackground(backgroundName);
            });

        }
    }


    public Image toBackground(String backgroundName) {
        currentBackgroundName = backgroundName;
        float duration = 1f;
        // Fade out every previous background, not just the oldest one. Background changes often
        // overlap the 1s fade; otherwise the older full-screen images were never removed and piled up.
        Array<Actor> backgrounds = backgroundStage.getActors();
        for (int i = 0; i < backgrounds.size; i++) {
            Actor background = backgrounds.get(i);
            if (background.getUserObject() == FADING_OUT) {
                continue;
            }
            background.setUserObject(FADING_OUT);
            background.addAction(Actions.sequence(
                    Actions.alpha(0f, duration),
                    Actions.removeActor()
            ));
        }
        MoveCameraToLocationHelper.setEnabled(backgroundName.equals(SPACE));
        TextureRegion region = getTextureRegion(backgroundName);
        if (backgroundName.startsWith("encounter/background/other_")) {
            region.flip(true, false);
        }
        // Fireballs and gunshots light up the background around them.
        Image newBackground = new LitImage(region);
        if (backgroundName.equals(CustomAssetManager.ENCOUNTER_COMBAT) || backgroundName.startsWith("encounter/background/combat_")) {
            newBackground.setColor(COMBAT_BRIGHTNESS, COMBAT_BRIGHTNESS, COMBAT_BRIGHTNESS, 1f);
        }
        ViewportLayout.coverViewport(newBackground, backgroundStage.getViewport());
        newBackground.getColor().a = 0f;
        newBackground.addAction(Actions.alpha(1f, duration));
        backgroundStage.addActor(newBackground);
        return newBackground;
    }
}
