package com.tyrianplugins.tyramines.model;

import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.Optional;

/**
 * When a mine resets. Any condition that is met triggers a reset; with none, the mine only resets manually.
 *
 * @param timer     time between resets
 * @param remaining the mine resets once this many blocks (or this percent of them) or fewer are left
 * @param paused    the mine doesn't reset by itself for now; the conditions stay for later
 */
public record ResetConditions(@Nullable Duration timer, @Nullable BlocksLeft remaining, boolean paused) {

    public ResetConditions(@Nullable Duration timer, @Nullable BlocksLeft remaining) {
        this(timer, remaining, false);
    }

    public static final ResetConditions NONE = new ResetConditions(null, null);

    public ResetConditions withTimer(@Nullable Duration timer) {
        return new ResetConditions(timer, remaining, paused);
    }

    public ResetConditions withRemaining(@Nullable BlocksLeft remaining) {
        return new ResetConditions(timer, remaining, paused);
    }

    public ResetConditions withPaused(boolean paused) {
        return new ResetConditions(timer, remaining, paused);
    }

    public Optional<Duration> timerOptional() {
        return Optional.ofNullable(timer);
    }

    public Optional<BlocksLeft> remainingOptional() {
        return Optional.ofNullable(remaining);
    }
}
