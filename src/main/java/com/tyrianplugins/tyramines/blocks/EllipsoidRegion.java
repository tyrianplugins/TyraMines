package com.tyrianplugins.tyramines.blocks;

/** A sphere, or one squeezed on some axes. The radius counts from the middle of the center block. */
public record EllipsoidRegion(BlockVector3 center, Vector3 radius) implements Region {

    @Override
    public Vector3 getCenter() {
        return Vector3.at(center.x(), center.y(), center.z());
    }

    @Override
    public BlockVector3 getMinimumPoint() {
        return BlockVector3.at((int) Math.floor(center.x() - radius.x()), (int) Math.floor(center.y() - radius.y()),
                (int) Math.floor(center.z() - radius.z()));
    }

    @Override
    public BlockVector3 getMaximumPoint() {
        return BlockVector3.at((int) Math.floor(center.x() + radius.x()), (int) Math.floor(center.y() + radius.y()),
                (int) Math.floor(center.z() + radius.z()));
    }

    @Override
    public boolean contains(BlockVector3 position) {
        double dx = (position.x() - center.x()) / (radius.x() + 0.5);
        double dy = (position.y() - center.y()) / (radius.y() + 0.5);
        double dz = (position.z() - center.z()) / (radius.z() + 0.5);
        return dx * dx + dy * dy + dz * dz <= 1;
    }
}
