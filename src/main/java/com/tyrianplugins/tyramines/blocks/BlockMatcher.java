package com.tyrianplugins.tyramines.blocks;

import com.tyrianplugins.tyramines.engine.BlockMatching;
import com.tyrianplugins.tyramines.model.BlockEntry;
import com.tyrianplugins.tyramines.worldedit.WorldEditSupport;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

/** Recognizes broken blocks as a block entry, per its {@code match-by}. */
public final class BlockMatcher {

    private final String type;
    private final BlockEntry.MatchBy mode;
    private final Map<String, String> states;
    private final @Nullable Map<String, Object> nbt;

    private BlockMatcher(String type, BlockEntry.MatchBy mode, Map<String, String> states,
            @Nullable Map<String, Object> nbt) {
        this.type = type;
        this.mode = mode;
        this.states = states;
        this.nbt = nbt;
    }

    public static BlockMatcher of(BlockEntry entry) throws InputParseException {
        // Blocks of other plugins are vanilla block states, so they're always told apart by all their states
        String block = BlockParser.resolve(entry.block());
        boolean byType = entry.matchBy() == BlockEntry.MatchBy.TYPE;
        BlockEntry.MatchBy mode = byType && BlockParser.isPluginBlock(entry.block()) ? BlockEntry.MatchBy.STATES
                : entry.matchBy();
        MineBlock parsed = BlockParser.parse(block);
        Map<String, String> states = new HashMap<>();
        if (mode != BlockEntry.MatchBy.TYPE) {
            // The written states, with the values as the game understood them
            Map<String, String> all = BlockParser.states(parsed.data());
            for (String name : BlockMatching.writtenStates(block).keySet()) {
                if (all.containsKey(name))
                    states.put(name, all.get(name));
            }
        }
        Map<String, Object> nbt = mode == BlockEntry.MatchBy.NBT && parsed.nbt() != null
                ? WorldEditSupport.require().plainNbt(parsed) : null;
        if (nbt != null && nbt.isEmpty())
            nbt = null;
        return new BlockMatcher(parsed.type(), mode, Map.copyOf(states), nbt);
    }

    public String type() {
        return type;
    }

    public BlockEntry.MatchBy mode() {
        return mode;
    }

    /** How much must match: written states plus written NBT values. Higher is checked first. */
    public int specificity() {
        return states.size() + leaves(nbt);
    }

    private static int leaves(@Nullable Object value) {
        if (value instanceof Map<?, ?> map)
            return map.values().stream().mapToInt(BlockMatcher::leaves).sum();
        if (value instanceof List<?> list)
            return list.stream().mapToInt(BlockMatcher::leaves).sum();
        return value == null ? 0 : 1;
    }

    public boolean matches(Seen seen) {
        if (!type.equals(seen.type()))
            return false;
        if (!BlockMatching.statesMatch(states, seen.states()))
            return false;
        return nbt == null || BlockMatching.nbtContains(seen.nbt().get(), nbt);
    }

    /**
     * A block as it was broken: its type id ({@code minecraft:stone}), all its states, and its NBT, read only if an
     * entry needs it.
     */
    public record Seen(String type, Map<String, String> states, Supplier<@Nullable Map<String, Object>> nbt) {

        public static Seen of(Block block) {
            BlockData data = block.getBlockData();
            Supplier<@Nullable Map<String, Object>> nbt = new Supplier<>() {
                private boolean read;
                private @Nullable Map<String, Object> value;

                @Override
                public @Nullable Map<String, Object> get() {
                    if (!read) {
                        read = true;
                        WorldEditSupport worldEdit = WorldEditSupport.get();
                        value = worldEdit == null ? null : worldEdit.plainNbt(worldEdit.read(block));
                    }
                    return value;
                }
            };
            return new Seen(data.getMaterial().getKey().toString(), BlockParser.states(data), nbt);
        }

        /** A block that is already gone: its NBT can't be read anymore. */
        public static Seen of(org.bukkit.block.BlockState snapshot) {
            BlockData data = snapshot.getBlockData();
            return new Seen(data.getMaterial().getKey().toString(), BlockParser.states(data), () -> null);
        }
    }
}
