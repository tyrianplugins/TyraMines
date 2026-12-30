package com.tyrianplugins.tyramines.model;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * A ready-made mine for {@code /tmines quick}, from {@code presets.yml}.
 *
 * @param blocks what the mine is filled with
 * @param reset  when it resets
 */
public record Preset(String name, List<BlockEntry> blocks, ResetConditions reset) {

    public Preset {
        Objects.requireNonNull(name);
        Objects.requireNonNull(reset);
        blocks = List.copyOf(blocks);
    }

    /** A new mine named {@code mine}: this preset's blocks in one region. */
    public MineDefinition toMine(String mine, RegionDefinition region) {
        String main = "main";
        Variant variant = new Variant(Variant.DEFAULT_WEIGHT,
                List.of(new Step(main, new Step.Blocks(blocks), Step.DEFAULT_CHANCE, Triggers.NONE)),
                RollMode.ALL, Triggers.NONE);
        return new MineDefinition(mine, mine, Map.of(main, region), Map.of(main, variant),
                RollMode.WEIGHTED, reset, Triggers.NONE, MineSettings.NONE);
    }
}
