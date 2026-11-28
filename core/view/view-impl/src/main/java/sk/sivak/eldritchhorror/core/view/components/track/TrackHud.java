package sk.sivak.eldritchhorror.core.view.components.track;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.actions.MoveToAction;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.Viewport;
import rx.Completable;
import sk.sivak.eldritchhorror.core.constants.ViewProperties;
import sk.sivak.eldritchhorror.core.constants.tracker.AnalyticsCategory;
import sk.sivak.eldritchhorror.core.constants.tracker.GoogleServicesHolder;
import sk.sivak.eldritchhorror.core.view.bigactors.BigActorsManager;
import sk.sivak.eldritchhorror.core.view.game.InfoStage;
import sk.sivak.eldritchhorror.core.view.utils.FastForwardAction;
import sk.sivak.eldritchhorror.core.view.utils.ViewportLayout;

import static com.badlogic.gdx.scenes.scene2d.actions.Actions.run;
import static com.badlogic.gdx.scenes.scene2d.actions.Actions.sequence;
import static sk.sivak.eldritchhorror.core.constants.ViewProperties.FAST_ACTION_DURATION;
import static sk.sivak.eldritchhorror.core.constants.ViewProperties.VIEWPORT_WIDTH;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.PURE_WHITE_BACKGROUND;
import static sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager.getTexture;
import static sk.sivak.eldritchhorror.core.view.utils.ButtonUtils.addClickListener;

public class TrackHud extends Group {

    private final OmenTrack omenTrack;
    private final DoomTrackWidget doomTrackWidget;
    private final float minimizedWidth;
    private final float minimizedHeight;
    private Texture background;

    public static final float PADDING = VIEWPORT_WIDTH / 80f;
    private boolean displayed = false;
    private boolean moving = false;

    public TrackHud() {
        setName("tutorial.hud.tracks");
        omenTrack = new OmenTrack();
        omenTrack.setName("tutorial.hud.omenTrack");
        omenTrack.setPosition(5, 5);

        doomTrackWidget = new DoomTrackWidget();
        doomTrackWidget.setName("tutorial.hud.doomTrack");
        doomTrackWidget.setPosition(omenTrack.getX() + omenTrack.getWidth() + 5, 5);

        ClickListener omenTrackClickListener = addClickListener(omenTrack, () -> {
            GoogleServicesHolder.getAnalyticsTracker().trackInteraction(AnalyticsCategory.HUD_BUTTON, "Omen");
            BigActorsManager.displayOrHideOmenTrack();
        });

        omenTrack.setShowHideClickListener(omenTrackClickListener);


        addClickListener(doomTrackWidget, () -> {
            GoogleServicesHolder.getAnalyticsTracker().trackInteraction(AnalyticsCategory.HUD_BUTTON, "Doom");
            BigActorsManager.displayOrHideDoomTrack();
        });


        addActor(doomTrackWidget);
        addActor(omenTrack);

        minimizedWidth = getWidth();
        minimizedHeight = getHeight();
    }

    @Override
    public float getWidth() {
        return doomTrackWidget.getWidth() + omenTrack.getWidth() + 15;
    }

    @Override
    public float getHeight() {
        return 77;
    }

    public OmenTrack getOmenTrack() {
        return omenTrack;
    }

    public DoomTrackWidget getDoomTrackWidget() {
        return doomTrackWidget;
    }

    @Override
    public void draw(Batch batch, float parentAlpha) {
        batch.setColor(new Color(0, 0, 0, 0.5f));
        background = getTexture(PURE_WHITE_BACKGROUND);
        batch.draw(background, getX(), getY(),
                minimizedWidth,
                minimizedHeight);
        super.draw(batch, parentAlpha);
    }

    public Completable show() {
        return hideOrShow(true);
    }

    public Completable hide() {
        return hideOrShow(false);
    }

    private Viewport viewport() {
        return getStage() != null ? getStage().getViewport() : InfoStage.getStageSafe().getViewport();
    }

    private float anchorX() {
        return ViewportLayout.safeLeft(viewport());
    }

    private float shownY() {
        return ViewportLayout.safeTop(viewport()) - getHeight();
    }

    private float hiddenY() {
        return ViewportLayout.top(viewport()) + PADDING;
    }

    public void updateLayout() {
        if (!moving) {
            setPosition(anchorX(), displayed ? shownY() : hiddenY());
        }
    }

    private Completable hideOrShow(boolean show) {
        if (moving) {
            moving = false;
            displayed = show;
            clearActions();
            setPosition(anchorX(), show ? shownY() : hiddenY());
            return Completable.complete();
        }
        if (displayed == show) {
            return Completable.complete();
        }
        return Completable.create(onSub -> {
            moving = true;
            MoveToAction action = new MoveToAction();
            float targetX = anchorX();
            if (show) {
                setX(targetX);
                action.setPosition(targetX, shownY());
            } else {
                action.setPosition(targetX, hiddenY());
            }
            action.setDuration(FAST_ACTION_DURATION);
            action.setTarget(this);
            addAction(sequence(new FastForwardAction(action), run(() -> {
                displayed = show;
                moving = false;
                setPosition(anchorX(), show ? shownY() : hiddenY());
                onSub.onCompleted();
            })));
        });
    }
}
