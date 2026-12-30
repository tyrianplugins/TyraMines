package com.tyrianplugins.tyramines;

import com.tyrianplugins.tyramines.command.TyraCommand;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;

import static org.junit.jupiter.api.Assertions.*;

/** Starts the plugin on a simulated Paper server without any other plugin: WorldEdit's classes aren't there either. */
@ExtendWith(NoSkipping.class)
class StartupTest {

    private ServerMock server;

    @BeforeEach
    void start() {
        server = MockBukkit.mock();
        server.addSimpleWorld("world");
    }

    @AfterEach
    void stop() {
        MockBukkit.unmock();
    }

    @Test
    void startsAndBuildsEveryCommand() {
        assertThrows(ClassNotFoundException.class, () -> Class.forName("com.sk89q.worldedit.WorldEdit"));
        TyraMines plugin = MockBukkit.load(TyraMines.class);
        server.getScheduler().performTicks(60);
        assertTrue(plugin.isEnabled());
        TyraCommand command = new TyraCommand(plugin);
        assertTrue(command.getSubCommands().size() > 30);
        command.getSubCommands().forEach(sub -> assertFalse(sub.createNodes().isEmpty(), sub.getName()));
    }
}
