package com.tyrianplugins.tyramines.blocks;

/**
 * A region cut off below {@code minY} and above {@code maxY}: a sphere on the ground becomes a dome. Its bounding box
 * stops at the cut, so everything that goes by the box (the WorldGuard region, standing on top after a reset) follows
 * it.
 */
public record CutRegion(Region inner, int minY, int maxY) implements Region {

    public CutRegion {
        minY = Math.max(minY, inner.getMinimumPoint().y());
        maxY = Math.min(maxY, inner.getMaximumPoint().y());
    }

    @Override
    public BlockVector3 getMinimumPoint() {
        return inner.getMinimumPoint().withY(minY);
    }

    @Override
    public BlockVector3 getMaximumPoint() {
        return inner.getMaximumPoint().withY(maxY);
    }

    @Override
    public boolean contains(BlockVector3 position) {
        return position.y() >= minY && position.y() <= maxY && inner.contains(position);
    }
}
