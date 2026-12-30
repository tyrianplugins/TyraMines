package com.tyrianplugins.tyramines.blocks;

/** A box. */
public record CuboidRegion(BlockVector3 min, BlockVector3 max) implements Region {

    /** The box between any two corners. */
    public CuboidRegion {
        BlockVector3 low = min.getMinimum(max);
        max = min.getMaximum(max);
        min = low;
    }

    @Override
    public BlockVector3 getMinimumPoint() {
        return min;
    }

    @Override
    public BlockVector3 getMaximumPoint() {
        return max;
    }

    @Override
    public boolean contains(BlockVector3 position) {
        return position.containedWithin(min, max);
    }

    @Override
    public long getVolume() {
        return (max.x() - min.x() + 1L) * (max.y() - min.y() + 1L) * (max.z() - min.z() + 1L);
    }
}
