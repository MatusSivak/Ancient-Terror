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
    private final Supplier<Float> hiddenYSupplier;
    private final Function<Action, Action> actionWrapper;
    private boolean displayed;
    private boolean moving;
    private boolean targetDisplayed;
    private final List<Runnable> pendingCompletions = new ArrayList<>();

    HudSlideAnimator(Actor target, Supplier<Float> hiddenYSupplier) {
        this(target, hiddenYSupplier, FastForwardAction::new);
    }

    HudSlideAnimator(Actor target, Supplier<Float> hiddenYSupplier, Function<Action, Action> actionWrapper) {
        this.target = target;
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
            target.setY(hiddenYSupplier.get());
            target.setVisible(false);
        }
    }

    Completable slide(boolean show) {
        if (!moving && displayed == show) {
            if (show) {
                target.setY(0f);
                target.setVisible(true);
            } else {
                target.setY(hiddenYSupplier.get());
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

            float hiddenY = hiddenYSupplier.get();
            float destinationY = show ? 0f : hiddenY;
            if (show) {
                target.setVisible(true);
            }
            float fullTravel = Math.max(1f, Math.abs(hiddenY));
            float remaining = Math.abs(destinationY - target.getY());
            float duration = FAST_ACTION_DURATION * Math.min(1f, remaining / fullTravel);

            MoveToAction action = new MoveToAction();
            action.setPosition(0f, destinationY);
            action.setDuration(duration);
            action.setTarget(target);
            target.addAction(sequence(actionWrapper.apply(action), run(() -> {
                displayed = show;
                moving = false;
                target.setY(destinationY);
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
