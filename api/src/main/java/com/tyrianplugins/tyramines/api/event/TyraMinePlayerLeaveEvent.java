package com.tyrianplugins.tyramines.api.event;

import com.tyrianplugins.tyramines.api.TyraMine;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.jetbrains.annotations.NotNull;

/** A player left a mine's regions (by walking, teleporting or respawning; not by leaving the server), main thread. */
public class TyraMinePlayerLeaveEvent extends PlayerEvent {

    private static final HandlerList HANDLERS = new HandlerList();

    private final TyraMine mine;
    private final Location location;

    public TyraMinePlayerLeaveEvent(Player player, TyraMine mine, Location location) {
        super(player);
        this.mine = mine;
        this.location = location;
    }

    /** The mine (a view of it, see {@link TyraMine}). */
    public TyraMine getMine() {
        return mine;
    }

    /** Where the player is now. */
    public Location getLocation() {
        return location;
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
