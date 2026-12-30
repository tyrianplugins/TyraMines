package com.tyrianplugins.tyramines.blocks;

import com.tyrianplugins.tyramines.worldedit.WorldEditSupport;
import org.bukkit.World;
import org.bukkit.block.Block;

/** Puts blocks into a world. Close it once done. */
public interface BlockWriter extends AutoCloseable {

    boolean isAir(BlockVector3 position);

    void set(BlockVector3 position, MineBlock block);

    @Override
    void close();

    /** Straight into the world, without updating neighbors (sand stays up, torches stay on). Main thread only. */
    static BlockWriter direct(World world) {
        int bottom = world.getMinHeight();
        int top = world.getMaxHeight();
        return new BlockWriter() {
            @Override
            public boolean isAir(BlockVector3 at) {
                return world.getType(at.x(), at.y(), at.z()).isAir();
            }

            @Override
            public void set(BlockVector3 at, MineBlock block) {
                if (at.y() < bottom || at.y() >= top)
                    return; // a region reaching out of the world
                Block there = world.getBlockAt(at.x(), at.y(), at.z());
                if (block.nbt() == null)
                    there.setBlockData(block.data(), false);
                else
                    WorldEditSupport.require().place(there, block);
            }

            @Override
            public void close() {
            }
        };
    }
}
