package com.tyrianplugins.tyramines.blocks;

/** Decides which block goes where. May be asked from any thread. */
@FunctionalInterface
public interface Pattern {

    MineBlock applyBlock(BlockVector3 position);
}
