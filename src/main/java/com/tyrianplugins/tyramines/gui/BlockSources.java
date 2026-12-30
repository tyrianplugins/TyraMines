package com.tyrianplugins.tyramines.gui;

import com.tyrianplugins.tyramines.blocks.BlockParser;
import com.tyrianplugins.tyramines.items.ItemHooks;
import com.tyrianplugins.tyramines.worldedit.WorldEditSupport;
import org.bukkit.block.Block;
import org.bukkit.inventory.ItemStack;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Block strings for the block list menu: from an item in the inventory, or from a block in the world. A head's skin,
 * a chest's items and the like only come along with WorldEdit, which places them later.
 */
final class BlockSources {

    private BlockSources() {
    }

    /** The block the item places. A block of another plugin by its id ({@code oraxen:ruby_ore}). */
    static String fromItem(ItemStack item) {
        String pluginBlock = ItemHooks.blockIdOf(item);
        if (pluginBlock != null)
            return pluginBlock;
        String id = item.getType().getKey().asMinimalString();
        WorldEditSupport worldEdit = WorldEditSupport.get();
        return worldEdit == null ? id : worldEdit.describe(item, id);
    }

    /**
     * The block exactly as it is: its states (those that aren't the default) and its NBT. A block of another plugin
     * by its id. Main thread only.
     */
    static String fromWorld(Block block) {
        String pluginBlock = ItemHooks.blockIdAt(block);
        if (pluginBlock != null)
            return pluginBlock;
        Map<String, String> defaults = BlockParser.states(block.getType().createBlockData());
        Map<String, String> states = new LinkedHashMap<>();
        BlockParser.states(block.getBlockData()).forEach((state, value) -> {
            if (!value.equals(defaults.get(state)))
                states.put(state, value);
        });
        WorldEditSupport worldEdit = WorldEditSupport.get();
        return worldEdit == null ? BlockParser.write(block.getType().getKey().toString(), states)
                : worldEdit.describe(block, states);
    }
}
