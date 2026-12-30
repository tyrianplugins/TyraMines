package com.tyrianplugins.tyramines.api.event;

import com.tyrianplugins.tyramines.api.TyraMine;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.HandlerList;
import org.bukkit.event.player.PlayerEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Items of a mine block a player broke are about to drop or go into their inventory (main thread). For autopickup,
 * sell-on-mine or backpack plugins: change {@link #getItems()} (take items out, change them, add more), or let
 * TyraMines put them into the player's inventory with {@link #setToInventory(boolean)}. Cancelling it drops nothing.
 * <p>
 * It comes once per {@link Kind}: first for the block's own drops, the tick after for the custom drops (if any).
 * The block is already gone.
 */
public class TyraMineDropEvent extends PlayerEvent implements Cancellable {

    /** Which drops these are. */
    public enum Kind {
        /** The block's own (vanilla) drops, with Fortune, Silk Touch and the mine's {@code drop-multiplier}. */
        BLOCK,
        /** The {@code drops:} of the block, the mine and {@code mine-defaults}, multiplied too. */
        CUSTOM
    }

    private static final HandlerList HANDLERS = new HandlerList();

    private final TyraMine mine;
    private final Block block;
    private final List<ItemStack> items;
    private final Kind kind;
    private boolean toInventory;
    private boolean cancelled;

    public TyraMineDropEvent(Player player, TyraMine mine, Block block, List<ItemStack> items, Kind kind,
            boolean toInventory) {
        super(player);
        this.mine = mine;
        this.block = block;
        this.items = items;
        this.kind = kind;
        this.toInventory = toInventory;
    }

    /** The mine (a view of it, see {@link TyraMine}). */
    public TyraMine getMine() {
        return mine;
    }

    public String getMineName() {
        return mine.name();
    }

    /** Where the block was. */
    public Block getBlock() {
        return block;
    }

    /** The items, changeable: what's in it when the event is done drops (or goes into the inventory). */
    public List<ItemStack> getItems() {
        return items;
    }

    public Kind getKind() {
        return kind;
    }

    /**
     * Whether the items go into the player's inventory (what doesn't fit drops). Starts as the mine's
     * {@code drops-to: inventory}.
     */
    public boolean isToInventory() {
        return toInventory;
    }

    public void setToInventory(boolean toInventory) {
        this.toInventory = toInventory;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
