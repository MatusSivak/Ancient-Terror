package sk.sivak.eldritchhorror.core.view.doomomen;

import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import rx.Completable;
import rx.Single;
import rx.SingleSubscriber;
import sk.sivak.eldritchhorror.core.constants.ViewProperties;
import sk.sivak.eldritchhorror.core.constants.location.LocationId;
import sk.sivak.eldritchhorror.core.constants.omen.OmenId;
import sk.sivak.eldritchhorror.core.constants.omen.OmenInfo;
import sk.sivak.eldritchhorror.core.constants.tracker.GoogleServicesHolder;
import sk.sivak.eldritchhorror.core.controller.DoomOmenController;
import sk.sivak.eldritchhorror.core.view.DoomOmenView;
import sk.sivak.eldritchhorror.core.view.bigactors.BigActorsManager;
import sk.sivak.eldritchhorror.core.view.components.effect.NoiseEffect;
import sk.sivak.eldritchhorror.core.view.components.track.ClickZoomListener;
import sk.sivak.eldritchhorror.core.view.components.track.DoomTrackWidget;
import sk.sivak.eldritchhorror.core.view.components.track.OmenTrack;
import sk.sivak.eldritchhorror.core.view.game.HudButtons;
import sk.sivak.eldritchhorror.core.view.game.InfoStage;
import sk.sivak.eldritchhorror.core.view.game.MapStage;
import sk.sivak.eldritchhorror.core.view.map.MapUtils;
import sk.sivak.eldritchhorror.core.view.map.helper.DoomMeteorService;
import sk.sivak.eldritchhorror.core.view.utils.FastForwardAction;

import java.util.List;

import static sk.sivak.eldritchhorror.core.constants.tracker.AnalyticsCategory.DOOM_CHANGED;
import static sk.sivak.eldritchhorror.core.constants.tracker.AnalyticsCategory.HUD_BUTTON;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.TRACK_ZOOM_IN_SOUND;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.TRACK_ZOOM_OUT_SOUND;
import static sk.sivak.eldritchhorror.core.view.utils.UiText.get;

public class DoomOmenViewImpl implements DoomOmenView {

    private DoomOmenController controller;
    private boolean highlightMatchingGatesNext;

    public void setController(DoomOmenController controller) {
        this.controller = controller;
    }

    @Override
    public void highlightMatchingGatesOnNextDoom() {
        this.highlightMatchingGatesNext = true;
    }

    @Override
    public void prepareDoomDarkening() {
        boolean highlightGates = highlightMatchingGatesNext;
        highlightMatchingGatesNext = false;
        MapStage.focusMatchingGates(true, highlightGates, true);
    }

    @Override
    public Completable retreatDoom(int positiveAmount) {
        DoomMeteorService.retreatCraters(positiveAmount);
        return advanceOrRetreatDoom(get("doom.retreating"), positiveAmount);
    }

    @Override
    public Completable advanceDoom(int negativeAmount) {
        String text = get("doom.advancing");
        int steps = Math.abs(negativeAmount);
        if (steps <= 0) {
            return advanceOrRetreatDoom(text, negativeAmount);
        }
        return Completable.create(onSub -> {
            InfoStage.displayTextDontHide(text);
            boolean highlightGates = highlightMatchingGatesNext;
            highlightMatchingGatesNext = false;
            MapStage.focusMatchingGates(true, highlightGates);
            if (MapStage.getCamera().zoom < MapUtils.maxZoom(MapStage.getCamera()) - 0.05f) {
                MapUtils.showWholeWorld().subscribe();
            }
            DoomTrackWidget doomTrackWidget = HudButtons.getDoomTrack();
            int remainingDoom = Math.max(0, doomTrackWidget.getCurrentDoom() + negativeAmount);
            GoogleServicesHolder.getAnalyticsTracker().trackNonInteraction(DOOM_CHANGED, "" + remainingDoom);
            DoomMeteorService.playMeteorStrike(steps, remainingDoom, () -> advanceOneDoomStepInPlace(doomTrackWidget))
                    .subscribe(() -> {
                        MapStage.focusMatchingGates(false);
                        InfoStage.hideLabel(text);
                        onSub.onCompleted();
                    }, error -> {
                        MapStage.focusMatchingGates(false);
                        InfoStage.hideLabel(text);
                        onSub.onError(error);
                    });
        });
    }

    /** Advances the HUD doomsday clock by 1 step (hands + gong) in sync with each meteor impact. */
    private void advanceOneDoomStepInPlace(DoomTrackWidget doomTrackWidget) {
        doomTrackWidget.addOnCompletedListener(null);
        doomTrackWidget.changeDoom(Math.max(0, doomTrackWidget.getCurrentDoom() - 1));
    }

    private Completable advanceOrRetreatDoom(String text, int amount) {
        return Completable.create(onSub -> {
            InfoStage.displayTextDontHide(text);
            DoomTrackWidget doomTrackWidget = HudButtons.getDoomTrack();
            ClickZoomListener clickZoomListener = new ClickZoomListener(doomTrackWidget)
                    .withSounds(TRACK_ZOOM_IN_SOUND, TRACK_ZOOM_OUT_SOUND);
            clickZoomListener.setOnCompletedListener(() -> {
                doomTrackWidget.addOnCompletedListener(() -> {
                    // A later refresh (including Yig's awakening) must not complete this action again.
                    doomTrackWidget.addOnCompletedListener(null);
                    clickZoomListener.setOnCompletedListener(() -> {
                        onSub.onCompleted();
                        InfoStage.hideLabel(text);
                    });
                    clickZoomListener.minimize();
                });
                GoogleServicesHolder.getAnalyticsTracker().trackNonInteraction(DOOM_CHANGED, "" + (doomTrackWidget.getCurrentDoom() + amount));
                doomTrackWidget.changeDoom(doomTrackWidget.getCurrentDoom() + amount);
            });
            clickZoomListener.maximize();
        });
    }

    @Override
    public Completable addTokenToOmenTrack(OmenId omenId) {
        return Completable.create(onSub -> {
            String label = get("omen.addingToken");
            InfoStage.displayTextDontHide(label);
            OmenTrack omenTrack = HudButtons.getOmenTrack();
            ClickZoomListener clickZoomListener = omenZoomListener(omenTrack);
            clickZoomListener.setOnCompletedListener(() -> {
                boolean hasTokens = omenTrack.getTokens(omenId) > 0;
                omenTrack.addAction(Actions.sequence(
                        new FastForwardAction(Actions.delay(0.25f)),
                        Actions.run(() -> {
                            omenTrack.addTokenToOmen(omenId);
                        }),
                        new FastForwardAction(Actions.delay(hasTokens ? 2.0f : 1.5f)),
                        Actions.run(() -> {
                            clickZoomListener.setOnCompletedListener(() -> {
                                InfoStage.hideLabel(label);
                                onSub.onCompleted();
                            });
                            clickZoomListener.minimize();
                        })
                ));

            });
            clickZoomListener.maximize();
        });
    }

    @Override
    public Completable removeTokenFromOmenTrack(OmenId omenId) {
        return Completable.create(onSub -> {
            String label = get("omen.removingToken");
            InfoStage.displayTextDontHide(label);
            OmenTrack omenTrack = HudButtons.getOmenTrack();
            ClickZoomListener clickZoomListener = omenZoomListener(omenTrack);
            clickZoomListener.setOnCompletedListener(() -> {
                omenTrack.addAction(Actions.sequence(
                        new FastForwardAction<>(Actions.delay(0.25f)),
                        Actions.run(() -> {
                            omenTrack.removeTokenFromOmen(omenId);
                        }),
                        new FastForwardAction<>(Actions.delay(1.5f)),
                        Actions.run(() -> {
                            clickZoomListener.setOnCompletedListener(() -> {
                                InfoStage.hideLabel(label);
                                onSub.onCompleted();
                            });
                            clickZoomListener.minimize();
                        })
                ));

            });
            clickZoomListener.maximize();
        });
    }

    @Override
    public Completable advanceOmen(OmenId omenId) {
        return Completable.create(onSub -> {
            String label = get("omen.advancing");
            InfoStage.displayTextDontHide(label);
            OmenTrack omenTrack = HudButtons.getOmenTrack();
            ClickZoomListener clickZoomListener = omenZoomListener(omenTrack);
            clickZoomListener.setOnCompletedListener(() -> {
                omenTrack.addAction(Actions.sequence(
                        new FastForwardAction<>(Actions.delay(0.25f)),
                        Actions.run(() -> {
                            omenTrack.changeOmen(omenId);
                        }),
                        new FastForwardAction<>(Actions.delay(1)),
                        Actions.run(() -> {
                            clickZoomListener.setOnCompletedListener(() -> {
                                InfoStage.hideLabel(label);
                                onSub.onCompleted();
                            });
                            clickZoomListener.minimize();
                        })
                ));

            });
            clickZoomListener.maximize();
        });
    }

    @Override
    public Single<OmenId> selectNewOmen() {
        return Single.create(onSub -> {
            InfoStage.displayTextDontHide(get("omen.selectNew"));
            OmenTrack omenTrack = HudButtons.getOmenTrack();
            ClickZoomListener clickZoomListener = omenZoomListener(omenTrack);
            clickZoomListener.setOnCompletedListener(() -> selectNewOmen(onSub, omenTrack, clickZoomListener));
            clickZoomListener.maximize();
        });
    }

    private static ClickZoomListener omenZoomListener(OmenTrack omenTrack) {
        return new ClickZoomListener(omenTrack).withSounds(TRACK_ZOOM_IN_SOUND, TRACK_ZOOM_OUT_SOUND);
    }

    private void selectNewOmen(SingleSubscriber<? super OmenId> onSub, OmenTrack omenTrack, ClickZoomListener clickZoomListener) {
        omenTrack.initSelectNewOmenListeners(onSub, clickZoomListener);
    }

    @Override
    public void justAddTokensToOmenTrack(OmenId omenId, int tokensCount) {
        for (int i = 0; i < tokensCount; i++) {
            HudButtons.getOmenTrack().justAddTokensToOmen(omenId, tokensCount);
        }
    }

    @Override
    public void launchDoomGateFireballs(LocationId gateLocation) {
        DoomMeteorService.launchOmenGateFireballs(gateLocation);
    }

    @Override
    public Completable tourGatesForDoom(List<LocationId> gates) {
        return MapUtils.tourLocations(gates);
    }
}
