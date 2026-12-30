package com.tyrianplugins.tyramines.runtime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class MiningStatsTest {

    @TempDir
    Path dir;

    @Test
    void countsAndRanksPlayers() {
        MiningStats stats = new MiningStats(dir.resolve("stats.yml"));
        UUID steve = UUID.randomUUID();
        UUID alex = UUID.randomUUID();
        for (int i = 0; i < 3; i++)
            stats.blockMined(steve, "Steve", "gold");
        stats.blockMined(steve, "Steve", "iron");
        stats.blockMined(alex, "Alex", "iron");
        stats.blockMined(alex, "Alex", "iron");

        assertEquals(4, stats.blocks(steve, null));
        assertEquals(3, stats.blocks(steve, "gold"));
        assertEquals(0, stats.blocks(alex, "gold"));
        assertEquals(6, stats.total(null));
        assertEquals(3, stats.total("iron"));
        assertEquals(List.of("gold", "iron"), List.copyOf(stats.mines(steve).keySet()));

        List<MiningStats.Entry> top = stats.top(null, 10, 0);
        assertEquals(List.of("Steve", "Alex"), top.stream().map(MiningStats.Entry::name).toList());
        assertEquals("Alex", stats.top("iron", 10, 0).getFirst().name());
        assertEquals(1, stats.top("gold", 10, 0).size());

        // Kept for 10 seconds, then sorted again
        for (int i = 0; i < 5; i++)
            stats.blockMined(alex, "Alex", "iron");
        assertEquals("Steve", stats.top(null, 1, 5_000).getFirst().name());
        assertEquals("Alex", stats.top(null, 1, 20_000).getFirst().name());
    }

    @Test
    void keepsStatsInTheFileAndFollowsRenames() throws Exception {
        Path file = dir.resolve("stats.yml");
        MiningStats stats = new MiningStats(file);
        UUID steve = UUID.randomUUID();
        stats.blockMined(steve, "Steve", "gold");
        stats.blockMined(steve, "Steve", "iron");
        stats.renameMine("gold", "gold_mine");
        stats.saveIfChanged();

        MiningStats loaded = new MiningStats(file);
        loaded.load();
        assertEquals(2, loaded.blocks(steve, null));
        assertEquals(1, loaded.blocks(steve, "gold_mine"));
        assertEquals(0, loaded.blocks(steve, "gold"));
        assertEquals("Steve", loaded.top(null, 1, 0).getFirst().name());
    }

    @Test
    void totalsFollowRenamesAndTheFile() throws Exception {
        Path file = dir.resolve("stats.yml");
        MiningStats stats = new MiningStats(file);
        for (String player : List.of("Steve", "Alex")) {
            UUID id = UUID.randomUUID();
            stats.blockMined(id, player, "gold");
            stats.blockMined(id, player, "iron");
        }
        stats.renameMine("gold", "iron"); // both counts end up together
        assertEquals(4, stats.total("iron"));
        assertEquals(0, stats.total("gold"));
        assertEquals(4, stats.total(null));
        stats.saveIfChanged();

        MiningStats loaded = new MiningStats(file);
        loaded.load();
        loaded.load(); // twice doesn't count twice
        assertEquals(4, loaded.total("iron"));
        assertEquals(4, loaded.total(null));
    }

    @Test
    void anUnreadableFileIsReported() throws Exception {
        Path file = dir.resolve("stats.yml");
        Files.writeString(file, "a: [unclosed");
        assertThrows(RuntimeException.class, () -> new MiningStats(file).load());
        Variables variables = new Variables(file);
        assertThrows(RuntimeException.class, variables::load);
        variables.saveIfChanged(); // nothing changed: the file isn't touched
        assertEquals("a: [unclosed", Files.readString(file));
    }
}
