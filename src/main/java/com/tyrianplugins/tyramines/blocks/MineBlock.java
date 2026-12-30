package com.tyrianplugins.tyramines.blocks;

import org.bukkit.block.data.BlockData;
import org.jetbrains.annotations.Nullable;

/**
 * A block a mine places.
 *
 * @param nbt what is inside it (chest items, a head's skin), in WorldEdit's own form; null for a plain block. Only
 *            WorldEdit can make and place these.
 */
public record MineBlock(BlockData data, @Nullable Object nbt) {

    public MineBlock(BlockData data) {
        this(data, null);
    }

    /** {@code minecraft:stone} */
    public String type() {
        return data.getMaterial().getKey().toString();
    }

    public boolean isAir() {
        return data.getMaterial().isAir();
    }
}
