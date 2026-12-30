package com.tyrianplugins.tyramines.blocks;

import com.tyrianplugins.tyramines.engine.VeinPlanner;
import com.tyrianplugins.tyramines.model.BlockEntry;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Set;

/**
 * A block list with {@code vein:} blocks. As compiled it picks every block on its own by the weights (what a block
 * that grows back uses); {@link #planned} makes the pattern for one reset, with the veins in place.
 */
final class VeinPattern implements Pattern {

    private final List<BlockEntry> entries;
    private final List<MineBlock> blocks;
    private final RandomPattern all;
    private final RandomPattern between;
    /** The area of this reset; null if it isn't for one. */
    private final VeinPlanner.@Nullable Area area;
    private final long seed;
    private volatile VeinPlanner.@Nullable Layout layout;

    /** @param blocks the parsed blocks of {@code entries}, in the same order */
    VeinPattern(List<BlockEntry> entries, List<MineBlock> blocks) {
        this.entries = entries;
        this.blocks = blocks;
        this.all = new RandomPattern();
        this.between = new RandomPattern();
        Set<Integer> rest = VeinPlanner.between(entries);
        for (int i = 0; i < entries.size(); i++) {
            all.add(blocks.get(i), entries.get(i).weight());
            if (rest.contains(i))
                between.add(blocks.get(i), entries.get(i).weight());
        }
        this.area = null;
        this.seed = 0;
    }

    private VeinPattern(VeinPattern compiled, VeinPlanner.Area area, long seed) {
        this.entries = compiled.entries;
        this.blocks = compiled.blocks;
        this.all = compiled.all;
        this.between = compiled.between;
        this.area = area;
        this.seed = seed;
    }

    /**
     * The pattern for one reset of a region. The veins are planned when the first block is asked for, so on the
     * thread that fills.
     *
     * @param shape the positions to fill if not all of {@code region} (schematics)
     */
    VeinPattern planned(Region region, @Nullable Set<BlockVector3> shape, long seed) {
        return new VeinPattern(this, new RegionArea(region, shape), seed);
    }

    @Override
    public MineBlock applyBlock(BlockVector3 position) {
        if (area == null)
            return all.applyBlock(position);
        int vein = layout().at(position.x(), position.y(), position.z());
        return vein < 0 ? between.applyBlock(position) : blocks.get(vein);
    }

    private VeinPlanner.Layout layout() {
        VeinPlanner.Layout planned = layout;
        if (planned == null) {
            synchronized (this) {
                planned = layout;
                if (planned == null)
                    layout = planned = VeinPlanner.plan(entries, area, seed);
            }
        }
        return planned;
    }

    private static final class RegionArea implements VeinPlanner.Area {

        private final Region region;
        private final @Nullable Set<BlockVector3> shape;
        private final boolean box;
        private final BlockVector3 min;
        private final BlockVector3 max;
        private long size = -1;

        RegionArea(Region region, @Nullable Set<BlockVector3> shape) {
            this.region = region;
            this.shape = shape;
            this.box = shape == null && region instanceof CuboidRegion;
            this.min = region.getMinimumPoint();
            this.max = region.getMaximumPoint();
        }

        @Override
        public int minX() {
            return min.x();
        }

        @Override
        public int minY() {
            return min.y();
        }

        @Override
        public int minZ() {
            return min.z();
        }

        @Override
        public int maxX() {
            return max.x();
        }

        @Override
        public int maxY() {
            return max.y();
        }

        @Override
        public int maxZ() {
            return max.z();
        }

        @Override
        public boolean contains(int x, int y, int z) {
            if (box)
                return true;
            BlockVector3 position = BlockVector3.at(x, y, z);
            return shape != null ? shape.contains(position) : region.contains(position);
        }

        /** Counted once. */
        @Override
        public long size() {
            if (size < 0) {
                if (shape != null) {
                    size = shape.size();
                } else {
                    size = region.getVolume();
                }
            }
            return size;
        }
    }
}
