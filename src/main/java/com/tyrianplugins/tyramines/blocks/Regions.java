package com.tyrianplugins.tyramines.blocks;

import com.tyrianplugins.tyramines.model.RegionDefinition;
import com.tyrianplugins.tyramines.model.RegionDefinition.Vec3;

/** Makes the shapes of {@link RegionDefinition}s. */
public final class Regions {

    private Regions() {
    }

    /** The shape of a region. Not for schematics, whose shape is in their file. */
    public static Region of(RegionDefinition definition) {
        return switch (definition) {
            case RegionDefinition.Cuboid c -> new CuboidRegion(vec(c.min()), vec(c.max()));
            case RegionDefinition.Poly2d p -> new Polygonal2DRegion(
                    p.points().stream().map(v -> BlockVector2.at(v.x(), v.z())).toList(), p.minY(), p.maxY());
            case RegionDefinition.Ellipsoid e -> {
                Region sphere = new EllipsoidRegion(vec(e.center()),
                        Vector3.at(e.radius().x(), e.radius().y(), e.radius().z()));
                yield e.cut() ? new CutRegion(sphere, e.minY() == null ? Integer.MIN_VALUE : e.minY(),
                        e.maxY() == null ? Integer.MAX_VALUE : e.maxY()) : sphere;
            }
            case RegionDefinition.Cylinder c -> new CylinderRegion(BlockVector2.at(c.center().x(), c.center().z()),
                    Vector2.at(c.radius().x(), c.radius().z()), c.minY(), c.maxY());
            case RegionDefinition.Convex c -> new ConvexPolyhedralRegion(c.points().stream().map(Regions::vec).toList());
            case RegionDefinition.Schematic s ->
                    throw new IllegalArgumentException("Schematic regions are pasted, not converted");
        };
    }

    static BlockVector3 vec(Vec3 v) {
        return BlockVector3.at(v.x(), v.y(), v.z());
    }
}
