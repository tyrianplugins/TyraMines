package com.tyrianplugins.tyramines.blocks;

/** A block position. */
public record BlockVector3(int x, int y, int z) {

    public static final BlockVector3 ZERO = new BlockVector3(0, 0, 0);

    public static BlockVector3 at(int x, int y, int z) {
        return new BlockVector3(x, y, z);
    }

    public BlockVector3 withY(int y) {
        return new BlockVector3(x, y, z);
    }

    public BlockVector3 add(int dx, int dy, int dz) {
        return new BlockVector3(x + dx, y + dy, z + dz);
    }

    public BlockVector3 add(BlockVector3 other) {
        return add(other.x, other.y, other.z);
    }

    public BlockVector3 subtract(BlockVector3 other) {
        return new BlockVector3(x - other.x, y - other.y, z - other.z);
    }

    /** The lowest of both on every axis. */
    public BlockVector3 getMinimum(BlockVector3 other) {
        return new BlockVector3(Math.min(x, other.x), Math.min(y, other.y), Math.min(z, other.z));
    }

    /** The highest of both on every axis. */
    public BlockVector3 getMaximum(BlockVector3 other) {
        return new BlockVector3(Math.max(x, other.x), Math.max(y, other.y), Math.max(z, other.z));
    }

    public boolean containedWithin(BlockVector3 min, BlockVector3 max) {
        return x >= min.x && x <= max.x && y >= min.y && y <= max.y && z >= min.z && z <= max.z;
    }

    /** Mine positions are close together: spread them over the hash table instead of into a few buckets. */
    @Override
    public int hashCode() {
        return (x * 73856093) ^ (y * 19349663) ^ (z * 83492791);
    }
}
