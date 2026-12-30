package com.tyrianplugins.tyramines;

import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;

import static org.junit.jupiter.api.Assertions.assertTrue;

class StartupTest {

    @Test
    void startsWithoutWorldEdit() {
        ServerMock server = MockBukkit.mock();
        try {
            server.addSimpleWorld("world");
            TyraMines plugin = MockBukkit.load(TyraMines.class);
            assertTrue(plugin.isEnabled());
            server.getScheduler().performTicks(40);
            System.out.println("STARTED OK");
            for (var sub : new com.tyrianplugins.tyramines.command.TyraCommand(plugin).getSubCommands()) {
                try {
                    System.out.println("command " + sub.getName() + " " + sub.createNodes().size());
                } catch (Throwable t) {
                    System.out.println("BROKEN " + sub.getName());
                    t.printStackTrace(System.out);
                }
            }
        } catch (Throwable t) {
            t.printStackTrace(System.out);
            throw t;
        } finally {
            try { MockBukkit.unmock(); } catch (Throwable t) { t.printStackTrace(System.out); }
        }
    }
}
