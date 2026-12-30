package com.tyrianplugins.tyramines.api.event;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/** A mine was deleted, main thread. */
public class TyraMineDeleteEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final String mineName;

    public TyraMineDeleteEvent(String mineName) {
        this.mineName = mineName;
    }

    /** The deleted mine's name. */
    public String getMineName() {
        return mineName;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
