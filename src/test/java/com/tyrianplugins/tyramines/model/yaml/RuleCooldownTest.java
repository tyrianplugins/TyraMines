package com.tyrianplugins.tyramines.model.yaml;

import com.tyrianplugins.tyramines.model.MineDefinition;
import com.tyrianplugins.tyramines.model.Triggers;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.List;

import static com.tyrianplugins.tyramines.model.yaml.MineReaderTest.assertProblem;
import static com.tyrianplugins.tyramines.model.yaml.MineReaderTest.mine;
import static com.tyrianplugins.tyramines.model.yaml.MineReaderTest.problems;
import static org.junit.jupiter.api.Assertions.*;

class RuleCooldownTest {

    @Test
    void readsAndWritesCooldowns() throws Exception {
        MineDefinition mine = MineReader.read(mine("""
                variants:
                  v:
                    steps:
                      - fill: cube
                        blocks: [ { block: stone, weight: 1 } ]
                on-break:
                  - cooldown: 30s
                    if: [ "<var.mine.player.blocks> % 100 == 0" ]
                    do: [ "money{amount=<var.mine.jackpot> * 0.1}" ]
                """), "test");
        Triggers.Rule rule = mine.triggers().get("break").getFirst();
        assertEquals(Duration.ofSeconds(30), rule.cooldown());
        assertEquals(List.of("<var.mine.player.blocks> % 100 == 0"), rule.conditions());
        assertEquals(rule, MineReader.read(MineWriter.write(mine), "test").triggers().get("break").getFirst());

        List<String> problems = problems("""
                variants:
                  v:
                    steps:
                      - fill: cube
                        blocks: [ { block: stone, weight: 1 } ]
                on-break:
                  - cooldown: [ 5s, 10s ]
                    do: [ "canceldrops" ]
                """);
        assertProblem(problems, "on-break[0].cooldown: must be one duration like 30s or 5m");
    }
}
