package com.tyrianplugins.tyramines.blocks;

import com.tyrianplugins.tyramines.model.BlockEntry;
import com.tyrianplugins.tyramines.model.Step;
import com.tyrianplugins.tyramines.model.Triggers;
import com.tyrianplugins.tyramines.model.yaml.PercentPattern;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Tag;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * What a typed pattern becomes in a step: a block list when a block list places the same thing, so its blocks can
 * get drops, rules, hits and XP; otherwise the pattern.
 * <ul>
 *   <li>{@code 65%stone,35%andesite}: those blocks with those weights</li>
 *   <li>{@code ##oak_logs}: every block of the tag, weight 1 each (WorldEdit picks them evenly too)</li>
 * </ul>
 */
public final class PatternContent {

    /** {@code ##name} or {@code ##namespace:name}; not {@code ##*name} (random states). */
    private static final Pattern TAG = Pattern.compile("##([a-z0-9_.-]+:)?[a-z0-9_./-]+");

    /** A block, maybe with [states], and nothing of WorldEdit's pattern syntax. */
    private static final Pattern BLOCK = Pattern.compile("[A-Za-z][A-Za-z0-9_:\\-]*(\\[[^\\]]*])?");

    private PatternContent() {
    }

    public static Step.Content of(String pattern) {
        return blocks(pattern).<Step.Content>map(Step.Blocks::new).orElse(new Step.Pattern(pattern));
    }

    /** The block list that places the same as the pattern, if there is one. */
    public static Optional<List<BlockEntry>> blocks(String pattern) {
        return PercentPattern.toBlocks(pattern).or(() -> plain(pattern)).or(() -> tag(pattern.trim().toLowerCase(Locale.ROOT)));
    }

    private static Optional<List<BlockEntry>> tag(String pattern) {
        if (!TAG.matcher(pattern).matches())
            return Optional.empty();
        NamespacedKey key = NamespacedKey.fromString(pattern.substring(2));
        Tag<Material> tag = key == null ? null : Bukkit.getTag(Tag.REGISTRY_BLOCKS, key, Material.class);
        if (tag == null || tag.getValues().isEmpty())
            return Optional.empty();
        return Optional.of(tag.getValues().stream()
                .map(type -> BlockParser.minimal(type.getKey().toString()))
                .sorted(Comparator.naturalOrder())
                .map(type -> new BlockEntry(type, 1, Triggers.NONE))
                .toList());
    }

    /** {@code stone,50%dirt}: blocks without a percent count as 1, like in WorldEdit. */
    private static Optional<List<BlockEntry>> plain(String pattern) {
        List<BlockEntry> entries = new ArrayList<>();
        for (String part : PercentPattern.splitTopLevel(pattern)) {
            Optional<List<BlockEntry>> percent = PercentPattern.toBlocks(part);
            if (percent.isPresent()) {
                entries.addAll(percent.get());
                continue;
            }
            String block = part.trim();
            if (!BLOCK.matcher(block).matches())
                return Optional.empty();
            try {
                BlockParser.parse(block);
            } catch (InputParseException e) {
                return Optional.empty();
            }
            entries.add(new BlockEntry(block, 1, Triggers.NONE));
        }
        return Optional.of(entries);
    }
}
