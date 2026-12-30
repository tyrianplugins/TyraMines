package com.tyrianplugins.tyramines.blocks;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/** Picks blocks at random, each as often as its weight says. Add all blocks before using it. */
public final class RandomPattern implements Pattern {

    private final List<MineBlock> blocks = new ArrayList<>();
    /** The weights added up: block {@code i} has the numbers from {@code sums[i - 1]} up to {@code sums[i]}. */
    private double[] sums = {};

    public void add(MineBlock block, double weight) {
        double[] more = Arrays.copyOf(sums, sums.length + 1);
        more[sums.length] = (sums.length == 0 ? 0 : sums[sums.length - 1]) + weight;
        sums = more;
        blocks.add(block);
    }

    @Override
    public MineBlock applyBlock(BlockVector3 position) {
        if (blocks.isEmpty())
            throw new IllegalStateException("no blocks to pick from");
        return blocks.get(pick(ThreadLocalRandom.current().nextDouble()));
    }

    /** @param roll from 0 to below 1 */
    int pick(double roll) {
        double at = roll * sums[sums.length - 1];
        for (int i = 0; i < sums.length - 1; i++) {
            if (at < sums[i])
                return i;
        }
        return sums.length - 1;
    }
}
