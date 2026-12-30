package com.tyrianplugins.tyramines.api.event;

import com.tyrianplugins.tyramines.api.TyraMine;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/** A mine was created (by a command, the menu, a copy or an undo), main thread. */
public class TyraMineCreateEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final TyraMine mine;

    public TyraMineCreateEvent(TyraMine mine) {
        this.mine = mine;
    }

    /** The new mine. */
    public TyraMine getMine() {
        return mine;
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
