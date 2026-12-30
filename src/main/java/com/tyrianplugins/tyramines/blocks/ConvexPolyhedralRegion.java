package com.tyrianplugins.tyramines.blocks;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Everything between a set of corners, like a film stretched around them. Stored as the planes of its sides: a block
 * belongs to it if it's on the inner side of all of them. Whole numbers only, so nothing is lost to rounding.
 */
public final class ConvexPolyhedralRegion implements Region {

    /** {@code a*x + b*y + c*z <= d}, relative to the first corner. */
    private record Plane(long a, long b, long c, long d) {
    }

    private final List<BlockVector3> vertices;
    private final BlockVector3 min;
    private final BlockVector3 max;
    private final Set<Plane> planes = new LinkedHashSet<>();

    public ConvexPolyhedralRegion(List<BlockVector3> corners) {
        if (corners.isEmpty())
            throw new IllegalArgumentException("a convex region needs points");
        this.vertices = List.copyOf(new LinkedHashSet<>(corners));
        BlockVector3 low = vertices.getFirst();
        BlockVector3 high = low;
        List<BlockVector3> points = new ArrayList<>();
        for (BlockVector3 vertex : vertices) {
            low = low.getMinimum(vertex);
            high = high.getMaximum(vertex);
            points.add(vertex.subtract(vertices.getFirst()));
        }
        this.min = low;
        this.max = high;
        int n = points.size();
        for (int i = 0; i < n; i++)
            for (int j = i + 1; j < n; j++)
                for (int k = j + 1; k < n; k++)
                    side(points, points.get(i), points.get(j), points.get(k));
    }

    /** Adds the plane through three corners if all others are on one side of it (both ways round if it's flat). */
    private void side(List<BlockVector3> points, BlockVector3 p, BlockVector3 q, BlockVector3 r) {
        BlockVector3 u = q.subtract(p);
        BlockVector3 v = r.subtract(p);
        long a = (long) u.y() * v.z() - (long) u.z() * v.y();
        long b = (long) u.z() * v.x() - (long) u.x() * v.z();
        long c = (long) u.x() * v.y() - (long) u.y() * v.x();
        long divisor = gcd(gcd(Math.abs(a), Math.abs(b)), Math.abs(c));
        if (divisor == 0)
            return; // three corners in a line
        a /= divisor;
        b /= divisor;
        c /= divisor;
        long d = a * p.x() + b * p.y() + c * p.z();
        boolean above = false;
        boolean below = false;
        for (BlockVector3 point : points) {
            long distance = a * point.x() + b * point.y() + c * point.z() - d;
            above |= distance > 0;
            below |= distance < 0;
        }
        if (!above)
            planes.add(new Plane(a, b, c, d));
        if (!below)
            planes.add(new Plane(-a, -b, -c, -d));
    }

    private static long gcd(long a, long b) {
        return b == 0 ? a : gcd(b, a % b);
    }

    public List<BlockVector3> getVertices() {
        return vertices;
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
        if (planes.isEmpty() || !position.containedWithin(min, max))
            return false;
        BlockVector3 at = position.subtract(vertices.getFirst());
        for (Plane plane : planes) {
            if (plane.a * at.x() + plane.b * at.y() + plane.c * at.z() > plane.d)
                return false;
        }
        return true;
    }
}
