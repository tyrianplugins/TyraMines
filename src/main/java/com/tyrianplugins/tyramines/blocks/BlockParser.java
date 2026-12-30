package com.tyrianplugins.tyramines.blocks;

import com.tyrianplugins.tyramines.items.ItemHooks;
import com.tyrianplugins.tyramines.worldedit.WorldEditSupport;
import org.bukkit.Bukkit;
import org.bukkit.block.data.BlockData;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Reads and writes block strings like {@code stone} and {@code oak_stairs[facing=north]}. Blocks with NBT
 * ({@code chest{...}}, {@code player_head|Notch}) need WorldEdit.
 */
public final class BlockParser {

    private BlockParser() {
    }

    /**
     * The vanilla block a block string stands for: a block of another plugin ({@code oraxen:ruby_ore}, see
     * {@link ItemHooks#blockState}) as the block state it is placed as, anything else as it is.
     *
     * @throws IllegalArgumentException if it's a plugin block that isn't there
     */
    public static String resolve(String input) {
        String state = ItemHooks.blockState(input);
        return state != null ? state : input;
    }

    /** Whether a block string is a block of another plugin, like {@code oraxen:ruby_ore}. */
    public static boolean isPluginBlock(String input) {
        return ItemHooks.hookOf(input) != null;
    }

    public static MineBlock parse(String input) throws InputParseException {
        String block;
        try {
            block = resolve(input).trim();
        } catch (IllegalArgumentException e) {
            throw new InputParseException(e.getMessage());
        }
        if (findNbtOrExtra(block) >= 0)
            return WorldEditSupport.requireFor("Blocks with extra data work").blockWithNbt(block);
        try {
            return new MineBlock(Bukkit.createBlockData(block.toLowerCase(Locale.ROOT)));
        } catch (IllegalArgumentException e) {
            throw new InputParseException("unknown block or state '" + block + "'");
        }
    }

    /** Index of the first '{' or '|' outside of [block states], or -1. */
    public static int findNbtOrExtra(String input) {
        int depth = 0;
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c == '[')
                depth++;
            else if (c == ']')
                depth--;
            else if (depth == 0 && (c == '{' || c == '|') && i > 0)
                return i;
        }
        return -1;
    }

    /** The block type of a block string: {@code oak_stairs} for {@code minecraft:oak_stairs[facing=north]{...}}. */
    public static String typeOf(String block) {
        return minimal(block.split("[\\[{|]", 2)[0].trim().toLowerCase(Locale.ROOT));
    }

    /** Without {@code minecraft:}. */
    public static String minimal(String id) {
        return id.startsWith("minecraft:") ? id.substring("minecraft:".length()) : id;
    }

    /** All block states: {@code {facing=north, half=bottom, ...}}. */
    public static Map<String, String> states(BlockData data) {
        return states(data.getAsString());
    }

    /** The states written in a block string like {@code minecraft:oak_log[axis=y]}. */
    static Map<String, String> states(String block) {
        int open = block.indexOf('[');
        if (open < 0)
            return Map.of();
        Map<String, String> states = new LinkedHashMap<>();
        for (String state : block.substring(open + 1, block.indexOf(']', open)).split(",")) {
            int equals = state.indexOf('=');
            if (equals > 0)
                states.put(state.substring(0, equals), state.substring(equals + 1));
        }
        return states;
    }

    /** {@code oak_stairs[facing=north]}; just the block without states. */
    public static String write(String id, Map<String, String> states) {
        if (states.isEmpty())
            return minimal(id);
        StringBuilder written = new StringBuilder(minimal(id)).append('[');
        states.forEach((state, value) -> written.append(state).append('=').append(value).append(','));
        written.setCharAt(written.length() - 1, ']');
        return written.toString();
    }
}
