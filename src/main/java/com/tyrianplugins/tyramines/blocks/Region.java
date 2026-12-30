package com.tyrianplugins.tyramines.blocks;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * A shape of blocks. The shapes cover exactly the same blocks as WorldEdit's selections of the same kind, so mines
 * made from one keep their form. Immutable, so any thread can use them.
 */
public interface Region extends Iterable<BlockVector3> {

    BlockVector3 getMinimumPoint();

    BlockVector3 getMaximumPoint();

    boolean contains(BlockVector3 position);

    /** How many blocks it has. */
    default long getVolume() {
        long count = 0;
        for (BlockVector3 ignored : this)
            count++;
        return count;
    }

    /** The middle, in block coordinates. */
    default Vector3 getCenter() {
        BlockVector3 sum = getMinimumPoint().add(getMaximumPoint());
        return Vector3.at(sum.x() / 2.0, sum.y() / 2.0, sum.z() / 2.0);
    }

    @Override
    default Iterator<BlockVector3> iterator() {
        return within(getMinimumPoint(), getMaximumPoint()).iterator();
    }

    /** Its blocks between two corners (both included), layer by layer. */
    default Iterable<BlockVector3> within(BlockVector3 from, BlockVector3 to) {
        BlockVector3 min = from.getMaximum(getMinimumPoint());
        BlockVector3 max = to.getMinimum(getMaximumPoint());
        boolean box = this instanceof CuboidRegion;
        return () -> new Iterator<>() {
            private int x = min.x();
            private int y = min.y();
            private int z = min.z();
            private BlockVector3 next = min.x() > max.x() || min.y() > max.y() || min.z() > max.z() ? null : find();

            private BlockVector3 find() {
                while (y <= max.y()) {
                    BlockVector3 at = new BlockVector3(x, y, z);
                    if (++x > max.x()) {
                        x = min.x();
                        if (++z > max.z()) {
                            z = min.z();
                            y++;
                        }
                    }
                    if (box || contains(at))
                        return at;
                }
                return null;
            }

            @Override
            public boolean hasNext() {
                return next != null;
            }

            @Override
            public BlockVector3 next() {
                if (next == null)
                    throw new NoSuchElementException();
                BlockVector3 result = next;
                next = find();
                return result;
            }
        };
    }
}
