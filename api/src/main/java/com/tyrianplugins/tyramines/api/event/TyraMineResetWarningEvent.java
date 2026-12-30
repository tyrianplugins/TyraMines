package com.tyrianplugins.tyramines.api.event;

import com.tyrianplugins.tyramines.api.TyraMine;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/** A warning time of a mine's reset timer passed ({@code warning-times} or an {@code on-warning} rule), main thread. Once per warning time. */
public class TyraMineResetWarningEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final TyraMine mine;
    private final long secondsLeft;

    public TyraMineResetWarningEvent(TyraMine mine, long secondsLeft) {
        this.mine = mine;
        this.secondsLeft = secondsLeft;
    }

    /** The mine (a view of it, see {@link TyraMine}). */
    public TyraMine getMine() {
        return mine;
    }

    /** Seconds until the reset. */
    public long getSecondsLeft() {
        return secondsLeft;
    }

    public String getMineName() {
        return mine.name();
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
