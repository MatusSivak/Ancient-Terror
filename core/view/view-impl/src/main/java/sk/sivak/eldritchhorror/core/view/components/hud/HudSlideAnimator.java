package sk.sivak.eldritchhorror.core.view.components.hud;

import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.actions.MoveToAction;
import java8.features.function.Function;
import java8.features.function.Supplier;
import rx.Completable;
import sk.sivak.eldritchhorror.core.view.utils.FastForwardAction;

import java.util.ArrayList;
import java.util.List;

import static com.badlogic.gdx.scenes.scene2d.actions.Actions.run;
import static com.badlogic.gdx.scenes.scene2d.actions.Actions.sequence;
import static sk.sivak.eldritchhorror.core.constants.ViewProperties.FAST_ACTION_DURATION;

/**
 * Slides a bottom-anchored HUD cleanly into or out of view, reversing smoothly when interrupted
 * mid-transition and hiding the actor completely once off-screen.
 */
final class HudSlideAnimator {
    private final Actor target;
    private final Supplier<Float> anchorXSupplier;
    private final Supplier<Float> shownYSupplier;
    private final Supplier<Float> hiddenYSupplier;
    private final Function<Action, Action> actionWrapper;
    private boolean displayed;
    private boolean moving;
    private boolean targetDisplayed;
    private final List<Runnable> pendingCompletions = new ArrayList<>();

    HudSlideAnimator(Actor target, Supplier<Float> hiddenYSupplier) {
        this(target, target::getX, () -> 0f, hiddenYSupplier, FastForwardAction::new);
    }

    HudSlideAnimator(Actor target, Supplier<Float> anchorXSupplier, Supplier<Float> shownYSupplier,
                     Supplier<Float> hiddenYSupplier) {
        this(target, anchorXSupplier, shownYSupplier, hiddenYSupplier, FastForwardAction::new);
    }

    HudSlideAnimator(Actor target, Supplier<Float> hiddenYSupplier, Function<Action, Action> actionWrapper) {
        this(target, target::getX, () -> 0f, hiddenYSupplier, actionWrapper);
    }

    HudSlideAnimator(Actor target, Supplier<Float> anchorXSupplier, Supplier<Float> shownYSupplier,
                     Supplier<Float> hiddenYSupplier, Function<Action, Action> actionWrapper) {
        this.target = target;
        this.anchorXSupplier = anchorXSupplier;
        this.shownYSupplier = shownYSupplier;
        this.hiddenYSupplier = hiddenYSupplier;
        this.actionWrapper = actionWrapper;
        target.setVisible(false);
    }

    boolean isDisplayed() {
        return displayed;
    }

    boolean isMoving() {
        return moving;
    }

    void syncHiddenPositionIfHidden() {
        if (!displayed && !moving) {
            target.setPosition(anchorXSupplier.get(), hiddenYSupplier.get());
            target.setVisible(false);
        }
    }

    void syncLayout() {
        if (!moving) {
            float anchorX = anchorXSupplier.get();
            target.setPosition(anchorX, displayed ? shownYSupplier.get() : hiddenYSupplier.get());
            target.setVisible(displayed);
        }
    }

    Completable slide(boolean show) {
        if (!moving && displayed == show) {
            float anchorX = anchorXSupplier.get();
            if (show) {
                target.setPosition(anchorX, shownYSupplier.get());
                target.setVisible(true);
            } else {
                target.setPosition(anchorX, hiddenYSupplier.get());
                target.setVisible(false);
            }
            return Completable.complete();
        }
        return Completable.create(onSub -> {
            if (moving && targetDisplayed == show) {
                pendingCompletions.add(onSub::onCompleted);
                return;
            }
            if (moving) {
                target.clearActions();
                moving = false;
                completePending();
            }
            moving = true;
            targetDisplayed = show;
            pendingCompletions.add(onSub::onCompleted);

            float anchorX = anchorXSupplier.get();
            float shownY = shownYSupplier.get();
            float hiddenY = hiddenYSupplier.get();
            float destinationY = show ? shownY : hiddenY;
            if (show) {
                target.setX(anchorX);
                target.setVisible(true);
            }
            float fullTravel = Math.max(1f, Math.abs(shownY - hiddenY));
            float remaining = Math.abs(destinationY - target.getY());
            float duration = FAST_ACTION_DURATION * Math.min(1f, remaining / fullTravel);

            MoveToAction action = new MoveToAction();
            action.setPosition(anchorX, destinationY);
            action.setDuration(duration);
            action.setTarget(target);
            target.addAction(sequence(actionWrapper.apply(action), run(() -> {
                displayed = show;
                moving = false;
                target.setPosition(anchorXSupplier.get(), show ? shownYSupplier.get() : hiddenYSupplier.get());
                if (!show) {
                    target.setVisible(false);
                }
                completePending();
            })));
        });
    }

    private void completePending() {
        if (pendingCompletions.isEmpty()) return;
        List<Runnable> callbacks = new ArrayList<>(pendingCompletions);
        pendingCompletions.clear();
        for (Runnable callback : callbacks) {
            callback.run();
        }
    }
}
