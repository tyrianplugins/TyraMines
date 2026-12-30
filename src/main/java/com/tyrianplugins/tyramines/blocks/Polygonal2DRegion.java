package com.tyrianplugins.tyramines.blocks;

import java.util.List;

/** A polygon seen from above, with straight sides. Its corners and edges belong to it. */
public record Polygonal2DRegion(List<BlockVector2> points, int minY, int maxY) implements Region {

    public Polygonal2DRegion {
        points = List.copyOf(points);
        if (points.isEmpty())
            throw new IllegalArgumentException("a polygon needs points");
    }

    @Override
    public BlockVector3 getMinimumPoint() {
        return BlockVector3.at(points.stream().mapToInt(BlockVector2::x).min().orElseThrow(), minY,
                points.stream().mapToInt(BlockVector2::z).min().orElseThrow());
    }

    @Override
    public BlockVector3 getMaximumPoint() {
        return BlockVector3.at(points.stream().mapToInt(BlockVector2::x).max().orElseThrow(), maxY,
                points.stream().mapToInt(BlockVector2::z).max().orElseThrow());
    }

    @Override
    public boolean contains(BlockVector3 position) {
        if (points.size() < 3 || position.y() < minY || position.y() > maxY)
            return false;
        int x = position.x();
        int z = position.z();
        boolean inside = false;
        BlockVector2 previous = points.getLast();
        for (BlockVector2 point : points) {
            if (point.x() == x && point.z() == z)
                return true;
            BlockVector2 left = point.x() > previous.x() ? previous : point;
            BlockVector2 right = left == point ? previous : point;
            if (left.x() <= x && x <= right.x()) {
                // Which side of the edge it is on
                long side = ((long) z - left.z()) * ((long) right.x() - left.x())
                        - ((long) right.z() - left.z()) * ((long) x - left.x());
                if (side == 0) {
                    if ((left.z() <= z) == (z <= right.z()))
                        return true; // on the edge
                } else if (side < 0 && left.x() != x) {
                    inside = !inside;
                }
            }
            previous = point;
        }
        return inside;
    }
}
