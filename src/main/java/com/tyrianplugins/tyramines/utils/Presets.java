package com.tyrianplugins.tyramines.utils;

import com.tyrianplugins.tyramines.TyraMines;
import com.tyrianplugins.tyramines.model.Preset;
import com.tyrianplugins.tyramines.model.yaml.MineFormatException;
import com.tyrianplugins.tyramines.model.yaml.PresetReader;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Map;

/** The server's {@code presets.yml}. */
public final class Presets {

    private Presets() {
    }

    /** Read anew every time, so edits to the file work without a reload. */
    public static Map<String, Preset> load(TyraMines plugin) throws IOException, MineFormatException {
        File file = new File(plugin.getDataFolder(), PresetReader.FILE);
        if (!file.exists())
            plugin.saveResource(PresetReader.FILE, false);
        return PresetReader.read(Files.readString(file.toPath(), StandardCharsets.UTF_8));
    }
}
