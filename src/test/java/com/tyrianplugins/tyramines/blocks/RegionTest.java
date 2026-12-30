package com.tyrianplugins.tyramines.blocks;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class RegionTest {

    /** Walking through a region gives each block it contains once, also in pieces. */
    private static long check(Region region) {
        Set<BlockVector3> walked = new HashSet<>();
        for (BlockVector3 at : region)
            assertTrue(walked.add(at), "twice: " + at);
        BlockVector3 min = region.getMinimumPoint();
        BlockVector3 max = region.getMaximumPoint();
        long inside = 0;
        for (int x = min.x(); x <= max.x(); x++)
            for (int y = min.y(); y <= max.y(); y++)
                for (int z = min.z(); z <= max.z(); z++)
                    if (region.contains(BlockVector3.at(x, y, z))) {
                        inside++;
                        assertTrue(walked.contains(BlockVector3.at(x, y, z)));
                    }
        assertEquals(inside, walked.size());
        assertEquals(inside, region.getVolume());
        BlockVector3 middle = BlockVector3.at((min.x() + max.x()) / 2, max.y(), max.z());
        Set<BlockVector3> halves = new HashSet<>();
        region.within(min, middle).forEach(halves::add);
        region.within(BlockVector3.at(middle.x() + 1, min.y(), min.z()), max).forEach(halves::add);
        assertEquals(walked, halves);
        return inside;
    }

    @Test
    void boxesTakeAnyTwoCorners() {
        CuboidRegion box = new CuboidRegion(BlockVector3.at(5, 10, -3), BlockVector3.at(3, 12, 0));
        assertEquals(BlockVector3.at(3, 10, -3), box.getMinimumPoint());
        assertEquals(BlockVector3.at(5, 12, 0), box.getMaximumPoint());
        assertEquals(3 * 3 * 4, check(box));
        assertFalse(box.within(BlockVector3.at(9, 9, 9), BlockVector3.at(10, 10, 10)).iterator().hasNext());
    }

    @Test
    void roundShapes() {
        // The numbers WorldEdit's own selections give
        assertEquals(1, check(new EllipsoidRegion(BlockVector3.ZERO, Vector3.at(0, 0, 0))));
        EllipsoidRegion sphere = new EllipsoidRegion(BlockVector3.at(-4, 70, 8), Vector3.at(5, 5, 5));
        assertTrue(sphere.contains(BlockVector3.at(-4, 75, 8)));
        assertFalse(sphere.contains(BlockVector3.at(1, 75, 8)));
        long whole = check(sphere);
        long dome = check(new CutRegion(sphere, 70, Integer.MAX_VALUE));
        long bowl = check(new CutRegion(sphere, Integer.MIN_VALUE, 69));
        assertEquals(whole, dome + bowl);
        // A disc of radius 1 is a 3x3 square: its corners are within 1.5 blocks of the middle
        assertEquals(9 * 3, check(new CylinderRegion(BlockVector2.at(0, 0), Vector2.at(1, 1), 1, 3)));
    }

    @Test
    void polygonsHaveTheirEdges() {
        Polygonal2DRegion triangle = new Polygonal2DRegion(List.of(BlockVector2.at(0, 0), BlockVector2.at(4, 0),
                BlockVector2.at(0, 4)), 0, 1);
        assertEquals(15 * 2, check(triangle));
        assertTrue(triangle.contains(BlockVector3.at(2, 0, 2)));
        assertFalse(triangle.contains(BlockVector3.at(3, 0, 2)));
    }

    @Test
    void convexShapesHaveTheirSurface() {
        List<BlockVector3> corners = List.of(BlockVector3.at(0, 0, 0), BlockVector3.at(6, 0, 0),
                BlockVector3.at(0, 6, 0), BlockVector3.at(0, 0, 6), BlockVector3.at(1, 1, 1));
        ConvexPolyhedralRegion tetrahedron = new ConvexPolyhedralRegion(corners);
        // Whole x, y, z from 0 with a sum up to 6
        assertEquals(84, check(tetrahedron));
        assertTrue(tetrahedron.contains(BlockVector3.at(2, 2, 2)));
        // A flat one is its surface, a line is nothing
        assertEquals(25, check(new ConvexPolyhedralRegion(List.of(BlockVector3.at(0, 5, 0), BlockVector3.at(4, 5, 0),
                BlockVector3.at(4, 5, 4), BlockVector3.at(0, 5, 4)))));
        assertEquals(0, check(new ConvexPolyhedralRegion(List.of(BlockVector3.ZERO, BlockVector3.at(3, 3, 3)))));
    }

    @Test
    void weightsDecideHowOften() {
        RandomPattern pattern = new RandomPattern();
        pattern.add(new MineBlock(null, "stone"), 70);
        pattern.add(new MineBlock(null, "coal"), 25);
        pattern.add(new MineBlock(null, "iron"), 5);
        assertEquals(0, pattern.pick(0));
        assertEquals(0, pattern.pick(0.6999));
        assertEquals(1, pattern.pick(0.7001));
        assertEquals(1, pattern.pick(0.9499));
        assertEquals(2, pattern.pick(0.9501));
        assertEquals(2, pattern.pick(Math.nextDown(1.0)));
    }

    @Test
    void blockStringsKeepTheirStates() {
        assertEquals(Map.of("facing", "north", "half", "top"),
                BlockParser.states("minecraft:oak_stairs[facing=north,half=top]"));
        assertEquals(Map.of(), BlockParser.states("minecraft:stone"));
        assertEquals("oak_log[axis=y]", BlockParser.write("minecraft:oak_log", Map.of("axis", "y")));
        assertEquals("stone", BlockParser.write("minecraft:stone", Map.of()));
        assertEquals(5, BlockParser.findNbtOrExtra("chest{Items:[]}"));
        assertEquals(-1, BlockParser.findNbtOrExtra("oak_log[axis=y]"));
    }
}
