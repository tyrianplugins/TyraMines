package com.tyrianplugins.tyramines.model.yaml;

import com.tyrianplugins.tyramines.model.BlockEntry;
import com.tyrianplugins.tyramines.model.BlocksLeft;
import com.tyrianplugins.tyramines.model.Preset;
import com.tyrianplugins.tyramines.model.ResetConditions;
import com.tyrianplugins.tyramines.model.Triggers;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.error.YAMLException;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Reads {@code presets.yml}. No Bukkit, so it can be unit tested. */
public final class PresetReader {

    public static final String FILE = "presets.yml";
    private static final Set<String> KEYS = Set.of("blocks", "timer", "remaining");

    private PresetReader() {
    }

    /**
     * The presets by name, in the file's order.
     *
     * @throws MineFormatException with every problem in the file
     */
    public static Map<String, Preset> read(String yaml) throws MineFormatException {
        Object root;
        try {
            root = new Yaml(new SafeConstructor(new LoaderOptions())).load(yaml);
        } catch (YAMLException e) {
            throw new MineFormatException(FILE, List.of("isn't valid YAML: " + e.getMessage()));
        }
        Map<String, Preset> presets = new LinkedHashMap<>();
        if (root == null)
            return presets;
        if (!(root instanceof Map<?, ?> all))
            throw new MineFormatException(FILE, List.of("must be a list of presets by name"));
        List<String> problems = new ArrayList<>();
        all.forEach((key, value) -> {
            String name = String.valueOf(key);
            if (!MineReader.NAME.matcher(name).matches())
                problems.add(name + ": a preset's name can only have letters, numbers, - and _");
            else if (!(value instanceof Map<?, ?> preset))
                problems.add(name + ": needs blocks");
            else
                presets.put(name, preset(name, preset, problems));
        });
        if (!problems.isEmpty())
            throw new MineFormatException(FILE, problems);
        return presets;
    }

    private static Preset preset(String name, Map<?, ?> preset, List<String> problems) {
        for (Object key : preset.keySet()) {
            if (!KEYS.contains(String.valueOf(key)))
                problems.add(name + ": unknown setting '" + key + "' (there are blocks, timer and remaining)");
        }
        List<BlockEntry> blocks = new ArrayList<>();
        if (preset.get("blocks") instanceof Map<?, ?> map && !map.isEmpty()) {
            map.forEach((block, weight) -> {
                if (weight instanceof Number n && n.doubleValue() > 0 && Double.isFinite(n.doubleValue()))
                    blocks.add(new BlockEntry(String.valueOf(block), n.doubleValue(), Triggers.NONE));
                else
                    problems.add(name + ".blocks." + block + ": needs a number above 0");
            });
        } else {
            problems.add(name + ".blocks: needs blocks, like { stone: 70, coal_ore: 30 }");
        }
        Duration timer = null;
        if (preset.get("timer") != null) {
            Optional<Duration> parsed = Durations.parse(String.valueOf(preset.get("timer")));
            if (parsed.isEmpty() || parsed.get().isZero())
                problems.add(name + ".timer: must be a time like 10m or 1h30m");
            else
                timer = parsed.get();
        }
        BlocksLeft remaining = null;
        if (preset.get("remaining") != null) {
            remaining = BlocksLeft.parse(preset.get("remaining"));
            if (remaining == null)
                problems.add(name + ".remaining: must be a percent like 20% or a number of blocks");
        }
        return new Preset(name, blocks, new ResetConditions(timer, remaining));
    }
}
