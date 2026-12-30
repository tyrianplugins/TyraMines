package com.tyrianplugins.tyramines.model.yaml;

import com.tyrianplugins.tyramines.model.BlocksLeft;
import com.tyrianplugins.tyramines.model.MineDefinition;
import com.tyrianplugins.tyramines.model.Preset;
import com.tyrianplugins.tyramines.model.RegionDefinition;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PresetReaderTest {

    @Test
    void bundledPresetsMakeMinesThatSurviveTheirFile() throws Exception {
        Map<String, Preset> presets;
        try (InputStream in = PresetReaderTest.class.getResourceAsStream("/" + PresetReader.FILE)) {
            assertNotNull(in);
            presets = PresetReader.read(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
        assertEquals("starter", presets.keySet().iterator().next());
        RegionDefinition region = new RegionDefinition.Cuboid("world", new RegionDefinition.Vec3(0, 0, 0),
                new RegionDefinition.Vec3(9, 9, 9));
        for (Preset preset : presets.values()) {
            MineDefinition mine = preset.toMine("test", region);
            assertEquals(mine, MineReader.read(MineWriter.write(mine), "test"), preset.name());
            assertNotNull(mine.reset().timer(), preset.name());
        }
        assertEquals(Duration.ofMinutes(10), presets.get("starter").reset().timer());
        assertEquals(BlocksLeft.percent(20), presets.get("starter").reset().remaining());
    }

    @Test
    void resetConditionsAreOptional() throws Exception {
        Preset preset = PresetReader.read("plain:\n  blocks: { stone: 1 }\n").get("plain");
        assertNull(preset.reset().timer());
        assertNull(preset.reset().remaining());
        assertTrue(PresetReader.read("# nothing\n").isEmpty());
    }

    @Test
    void reportsEveryProblem() {
        MineFormatException e = assertThrows(MineFormatException.class, () -> PresetReader.read("""
                a:
                  blocks: { stone: 0 }
                  timer: soon
                  remaining: 200%
                  tiemr: 10m
                b: {}
                """));
        assertEquals(5, e.getProblems().size(), e.getMessage());
        assertThrows(MineFormatException.class, () -> PresetReader.read("a: [unclosed"));
        assertThrows(MineFormatException.class, () -> PresetReader.read("just text"));
        assertEquals(List.of("a: needs blocks"),
                assertThrows(MineFormatException.class, () -> PresetReader.read("a: 5")).getProblems());
    }

    @Test
    void pausedSurvivesTheFile() throws Exception {
        MineDefinition mine = PresetReader.read("a: { blocks: { stone: 1 }, timer: 5m }").get("a").toMine("test",
                new RegionDefinition.Cuboid("world", new RegionDefinition.Vec3(0, 0, 0),
                        new RegionDefinition.Vec3(1, 1, 1)));
        assertFalse(MineWriter.write(mine).contains("paused"));
        MineDefinition paused = mine.withReset(mine.reset().withPaused(true));
        assertEquals(paused, MineReader.read(MineWriter.write(paused), "test"));
        // Changing the timer doesn't end the pause
        assertTrue(paused.reset().withTimer(null).withRemaining(BlocksLeft.percent(5)).paused());
        assertThrows(MineFormatException.class, () -> MineReader.read(
                MineWriter.write(paused).replace("paused: true", "paused: maybe"), "test"));
    }

    @Test
    void timerChoices() {
        List<String> problems = new ArrayList<>();
        assertEquals(List.of(Duration.ofSeconds(30), Duration.ofMinutes(5), Duration.ofMinutes(90)),
                TimerChoices.read(List.of("30s", 5, "5m", "1h30m"), problems));
        assertEquals(List.of(), problems);
        assertEquals(List.of(Duration.ofMinutes(1)), TimerChoices.read(List.of("soon", 0, "1m"), problems));
        assertEquals(2, problems.size());
        assertEquals(TimerChoices.MAX, TimerChoices.read(List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10), problems).size());
        assertEquals(3, problems.size());
    }

    @Test
    void timesTooBigToCountArentTimes() {
        assertTrue(Durations.parse("99999999999999999999s").isEmpty());
        assertTrue(Durations.parse("9223372036854775807d").isEmpty());
        assertTrue(Durations.parse("9223372036854775807s9223372036854775807s").isEmpty());
        assertTrue(Durations.parse("40000d").isEmpty());
        assertEquals(Duration.ofDays(365), Durations.parse("365d").orElseThrow());
    }
}
