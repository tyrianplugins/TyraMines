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
        } catch (Throwable t) {
            t.printStackTrace(System.out);
            throw t;
        } finally {
            try { MockBukkit.unmock(); } catch (Throwable t) { t.printStackTrace(System.out); }
        }
    }
}
