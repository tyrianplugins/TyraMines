package com.tyrianplugins.tyramines.api.event;

import com.tyrianplugins.tyramines.api.TyraMine;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

/** A mine's blocks left went down because a block was mined (main thread), after counting and before a {@code remaining} reset it may cause. */
public class TyraMineBlocksLeftChangeEvent extends Event {

    private static final HandlerList HANDLERS = new HandlerList();

    private final TyraMine mine;
    private final long before;
    private final long after;

    public TyraMineBlocksLeftChangeEvent(TyraMine mine, long before, long after) {
        this.mine = mine;
        this.before = before;
        this.after = after;
    }

    /** The mine (a view of it, see {@link TyraMine}). */
    public TyraMine getMine() {
        return mine;
    }

    /** Blocks left before. */
    public long getBefore() {
        return before;
    }

    /** Blocks left now. */
    public long getAfter() {
        return after;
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
