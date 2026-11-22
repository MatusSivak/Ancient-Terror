package sk.sivak.eldritchhorror.core.model;

import java8.features.function.Supplier;

/** Real elapsed play time; neither animation speed nor time between sessions affects it. */
final class GamePlayTime {
    private final Supplier<Long> clock;
    private long elapsedNanos;
    private long startedAt;
    private boolean running;
    private boolean finished;

    GamePlayTime() { this(System::nanoTime); }
    GamePlayTime(Supplier<Long> clock) { this.clock = clock; }

    void restore(long millis) {
        elapsedNanos = Math.max(0L, millis) * 1_000_000L;
        running = false;
        finished = false;
    }

    long millis() {
        return (elapsedNanos + (running ? Math.max(0L, clock.get() - startedAt) : 0L)) / 1_000_000L;
    }

    void setRunning(boolean value) {
        if (finished || running == value) return;
        long now = clock.get();
        if (running) elapsedNanos += Math.max(0L, now - startedAt);
        startedAt = now;
        running = value;
    }

    void finish() {
        setRunning(false);
        finished = true;
    }
}
