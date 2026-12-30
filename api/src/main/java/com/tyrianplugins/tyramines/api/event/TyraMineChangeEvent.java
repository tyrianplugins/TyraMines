package com.tyrianplugins.tyramines.api.event;

import com.tyrianplugins.tyramines.api.TyraMine;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/** A mine's settings, regions or blocks were changed and saved (by a command, the menu or an undo), main thread. */
public class TyraMineChangeEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final TyraMine mine;

    public TyraMineChangeEvent(TyraMine mine) {
        this.mine = mine;
    }

    /** The mine, as it is now. */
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
