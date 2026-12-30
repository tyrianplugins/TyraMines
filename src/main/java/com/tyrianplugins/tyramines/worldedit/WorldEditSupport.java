package com.tyrianplugins.tyramines.worldedit;

import com.tyrianplugins.tyramines.blocks.BlockVector3;
import com.tyrianplugins.tyramines.blocks.BlockWriter;
import com.tyrianplugins.tyramines.blocks.InputParseException;
import com.tyrianplugins.tyramines.blocks.MineBlock;
import com.tyrianplugins.tyramines.blocks.Pattern;
import com.tyrianplugins.tyramines.model.RegionDefinition;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.logging.Logger;

/**
 * What TyraMines can do on top with WorldEdit or FastAsyncWorldEdit installed: {@code //set} patterns, schematics,
 * its selections, blocks with NBT, and filling mines in the background (FastAsyncWorldEdit). Nothing else in the
 * plugin may touch WorldEdit's classes, so it runs without it; the only one that does is {@link WorldEditAdapter}
 * (and the classes next to it, which are only used with it).
 */
public abstract class WorldEditSupport {

    private static @Nullable WorldEditSupport instance;

    /** Call once on enable, with whether WorldEdit (or FAWE) is enabled. */
    public static void load(boolean installed, boolean fawe, Logger logger) {
        instance = null;
        if (!installed)
            return;
        try {
            instance = new WorldEditAdapter(fawe);
        } catch (LinkageError | RuntimeException e) {
            logger.warning("This WorldEdit version isn't supported, going on without it: " + e);
        }
    }

    /** Null without WorldEdit. */
    public static @Nullable WorldEditSupport get() {
        return instance;
    }

    /** For things that only exist with WorldEdit, like a block with NBT. */
    public static WorldEditSupport require() {
        if (instance == null)
            throw new IllegalStateException("WorldEdit isn't installed");
        return instance;
    }

    /** Like {@link #get()}, but tells why {@code what} can't be used without it. */
    public static WorldEditSupport requireFor(String what) throws InputParseException {
        if (instance == null)
            throw new InputParseException(what + " only with WorldEdit installed");
        return instance;
    }

    /** Whether {@link #writer} may be used off the main thread (FastAsyncWorldEdit). */
    public abstract boolean async();

    public abstract BlockWriter writer(World world);

    /**
     * The player's WorldEdit selection, or null if it isn't complete.
     *
     * @throws IllegalArgumentException if it's a kind of selection mines can't have
     */
    public abstract @Nullable RegionDefinition selection(Player player);

    /** Makes a shape the player's WorldEdit selection. Not for schematics. */
    public abstract void select(Player player, RegionDefinition region);

    /** A pattern like {@code //set} takes. */
    public abstract Pattern pattern(String pattern, @Nullable World world) throws InputParseException;

    public abstract List<String> suggestPatterns(String typed);

    /** A mask like {@code //mask} takes. */
    public abstract Predicate<BlockVector3> mask(String mask, World world) throws InputParseException;

    /** A block with NBT or other extras: {@code chest{Items:[...]}}, {@code player_head|Notch}. */
    public abstract MineBlock blockWithNbt(String input) throws InputParseException;

    /** Places a block with NBT. Main thread. */
    public abstract void place(Block at, MineBlock block);

    /** The block with its NBT. Main thread. */
    public abstract MineBlock read(Block block);

    /** A block's NBT as plain maps, lists, numbers and strings; null if it has none. */
    public abstract @Nullable Map<String, Object> plainNbt(MineBlock block);

    /** A head's profile in {@code /give} syntax, to show its skin; null if it has none. */
    public abstract @Nullable String headProfile(MineBlock head);

    /** The block string of a block in the world, with its NBT. @param states those to write */
    public abstract String describe(Block block, Map<String, String> states);

    /** The block string of what an item places, with what the item carries; just {@code id} if that can't be read. */
    public abstract String describe(ItemStack item, String id);

    /**
     * A schematic as it's placed in the world.
     *
     * @param shape   where it has blocks (not air)
     * @param content its blocks, for every position from {@code min} to {@code max}
     */
    public record Placed(BlockVector3 min, BlockVector3 max, Set<BlockVector3> shape, Pattern content) {
    }

    /** @throws IOException if the file isn't a schematic or can't be read */
    public abstract Placed schematic(File file, BlockVector3 origin, int rotate) throws IOException;
}
