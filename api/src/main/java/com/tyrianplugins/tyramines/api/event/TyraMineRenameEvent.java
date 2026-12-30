package com.tyrianplugins.tyramines.api.event;

import com.tyrianplugins.tyramines.api.TyraMine;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/** A mine was renamed, main thread. */
public class TyraMineRenameEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final TyraMine mine;
    private final String oldName;

    public TyraMineRenameEvent(TyraMine mine, String oldName) {
        this.mine = mine;
        this.oldName = oldName;
    }

    /** The mine under its new name. */
    public TyraMine getMine() {
        return mine;
    }

    /** Its name before. */
    public String getOldName() {
        return oldName;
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
