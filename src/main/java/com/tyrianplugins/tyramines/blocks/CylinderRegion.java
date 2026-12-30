package com.tyrianplugins.tyramines.blocks;

/** An upright cylinder. The radius counts from the middle of the center block. */
public record CylinderRegion(BlockVector2 center, Vector2 radius, int minY, int maxY) implements Region {

    @Override
    public Vector3 getCenter() {
        return Vector3.at(center.x(), (minY + maxY) / 2.0, center.z());
    }

    @Override
    public BlockVector3 getMinimumPoint() {
        return BlockVector3.at((int) Math.floor(center.x() - radius.x()), minY,
                (int) Math.floor(center.z() - radius.z()));
    }

    @Override
    public BlockVector3 getMaximumPoint() {
        return BlockVector3.at((int) Math.floor(center.x() + radius.x()), maxY,
                (int) Math.floor(center.z() + radius.z()));
    }

    @Override
    public boolean contains(BlockVector3 position) {
        if (position.y() < minY || position.y() > maxY)
            return false;
        double dx = (position.x() - center.x()) / (radius.x() + 0.5);
        double dz = (position.z() - center.z()) / (radius.z() + 0.5);
        return dx * dx + dz * dz <= 1;
    }
}
