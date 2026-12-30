package com.tyrianplugins.tyramines.hologram;

import com.tyrianplugins.tyramines.NoSkipping;
import com.tyrianplugins.tyramines.hologram.OldHologram.Row;
import net.kyori.adventure.text.Component;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;

import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** What players on 1.8 see. The hologram itself can't be tested here: display entities aren't simulated. */
@ExtendWith(NoSkipping.class)
class OldClientsTest {

    private ServerMock server;
    private World world;
    private Plugin plugin;

    @BeforeEach
    void start() {
        server = MockBukkit.mock();
        world = server.addSimpleWorld("world");
        plugin = MockBukkit.createMockPlugin();
    }

    @AfterEach
    void stop() {
        MockBukkit.unmock();
    }

    @Test
    void viaVersionOnAProxyTellsTheVersion() {
        int[] told = {0};
        OldClients clients = new OldClients(plugin, () -> told[0]++);
        clients.start();
        PlayerMock player = server.addPlayer();
        assertFalse(clients.isOld(player));
        tell(player, "{\"specVersion\":1,\"version\":47,\"versionName\":\"1.8.x\"}");
        assertTrue(clients.isOld(player));
        assertEquals(1, told[0]);
        tell(player, "garbage");
        assertTrue(clients.isOld(player));
        tell(player, "{\"version\":761}"); // 1.19.3
        assertTrue(clients.isOld(player));
        tell(player, "{\"version\":762}"); // 1.19.4 has displays
        assertFalse(clients.isOld(player));
    }

    private void tell(PlayerMock player, String details) {
        server.getMessenger().dispatchIncomingMessage(player, "vv:proxy_details",
                details.getBytes(StandardCharsets.UTF_8));
    }

    private List<ArmorStand> stands() {
        return world.getEntitiesByClass(ArmorStand.class).stream()
                .sorted(Comparator.comparingDouble(stand -> -stand.getLocation().getY())).toList();
    }

    @Test
    void rowsAreBelowEachOtherAndChangeWithTheText() {
        PlayerMock old = server.addPlayer();
        int[] hidden = {0};
        OldHologram hologram = new OldHologram() {
            @Override
            void hideByDefault(ArmorStand stand) { // not simulated
                hidden[0]++;
            }
        };
        Location at = new Location(world, 1.5, 30, 1.5);
        ItemStack block = new ItemStack(Material.GOLD_BLOCK);
        hologram.show(plugin, at, List.of(new Row(Component.text("pvp"), null, null),
                new Row(Component.text("Resets in 1:44"), null, null)), List.of(old));
        List<ArmorStand> first = stands();
        assertEquals(List.of(Component.text("pvp"), Component.text("Resets in 1:44")),
                first.stream().map(ArmorStand::customName).toList());
        assertEquals(0.28, first.get(0).getLocation().getY() - first.get(1).getLocation().getY(), 1e-6);
        assertTrue(first.stream().allMatch(stand -> stand.isMarker() && !stand.isVisible()
                && stand.isCustomNameVisible() && old.canSee(stand)));
        assertEquals(2, hidden[0]);

        // The countdown changes: the same armor stands
        hologram.show(plugin, at, List.of(new Row(Component.text("pvp"), null, null),
                new Row(Component.text(" "), null, null)), List.of(old));
        assertEquals(first, stands());
        assertFalse(first.get(1).isCustomNameVisible());

        // Another shape: new ones, with the block on a head
        hologram.show(plugin, at, List.of(new Row(null, block, 40), new Row(Component.text("a"), null, null)),
                List.of(old));
        assertEquals(2, stands().size());
        assertEquals(1, stands().stream().filter(stand -> block.equals(stand.getEquipment().getHelmet())).count());
        hologram.spin(10);

        hologram.show(plugin, at, List.of(), List.of());
        assertTrue(stands().isEmpty());
    }
}
