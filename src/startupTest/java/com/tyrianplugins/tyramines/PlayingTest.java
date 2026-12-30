package com.tyrianplugins.tyramines;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.tyrianplugins.tyramines.command.TyraCommand;
import com.tyrianplugins.tyramines.gui.Menu;
import com.tyrianplugins.tyramines.gui.MineListMenu;
import com.tyrianplugins.tyramines.gui.MineMenu;
import com.tyrianplugins.tyramines.gui.ResetConditionsMenu;
import com.tyrianplugins.tyramines.gui.WarpMenu;
import com.tyrianplugins.tyramines.model.Hologram;
import com.tyrianplugins.tyramines.model.MineSettings;
import com.tyrianplugins.tyramines.model.RegionDefinition;
import com.tyrianplugins.tyramines.runtime.Mine;
import com.tyrianplugins.tyramines.utils.Presets;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.TextDisplay;
import org.bukkit.event.inventory.ClickType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.junit.jupiter.api.extension.TestExecutionExceptionHandler;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;
import org.opentest4j.TestAbortedException;

import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Commands and menus as an operator and as a player, on a simulated server. */
class PlayingTest {

    /** The simulation skips a test that needs something it lacks. A skipped test proves nothing, so it fails here. */
    @RegisterExtension
    static final TestExecutionExceptionHandler NO_SKIPPING = (context, thrown) -> {
        throw thrown instanceof TestAbortedException ? new AssertionError("Not simulated", thrown) : thrown;
    };

    private ServerMock server;
    private TyraMines plugin;
    private final CommandDispatcher<CommandSourceStack> commands = new CommandDispatcher<>();
    private Mine mine;

    @BeforeEach
    void start() throws Exception {
        server = MockBukkit.mock();
        server.addSimpleWorld("world");
        plugin = MockBukkit.load(TyraMines.class);
        server.getScheduler().performTicks(5);
        mine = plugin.getMineRegistry().create(Presets.load(plugin).get("starter").toMine("gold",
                new RegionDefinition.Cuboid("world", new RegionDefinition.Vec3(0, 10, 0),
                        new RegionDefinition.Vec3(3, 12, 3))));
        new TyraCommand(plugin).getSubCommands()
                .forEach(sub -> sub.createNodes().forEach(commands.getRoot()::addChild));
    }

    @AfterEach
    void stop() {
        MockBukkit.unmock();
    }

    /** On a real server, a player always has an inventory view open: their own. */
    private PlayerMock join() {
        PlayerMock player = server.addPlayer();
        player.openInventory(player.getInventory());
        return player;
    }

    private void run(CommandSender sender, String command) throws CommandSyntaxException {
        commands.execute(command, (CommandSourceStack) Proxy.newProxyInstance(getClass().getClassLoader(),
                new Class<?>[]{CommandSourceStack.class}, (proxy, method, args) -> switch (method.getName()) {
                    case "getSender" -> sender;
                    default -> null;
                }));
    }

    private static Object menu(PlayerMock player) {
        return player.getOpenInventory().getTopInventory().getHolder();
    }

    @Test
    void pausedMinesDontResetByThemselves() throws Exception {
        PlayerMock admin = join();
        admin.setOp(true);
        long now = System.currentTimeMillis();
        assertTrue(plugin.getResetScheduler().nextReset(mine, now).isPresent());
        run(admin, "pause gold");
        admin.disconnect(); // ticks look at the open menus of online players in a way that isn't simulated
        assertTrue(mine.definition().reset().paused());
        assertTrue(plugin.getResetScheduler().nextReset(mine, now).isEmpty());
        mine.state().skipReset(1); // long overdue
        server.getScheduler().performTicks(3);
        assertEquals(1, mine.state().lastReset());
        run(server.getConsoleSender(), "resume gold");
        server.getScheduler().performTicks(3);
        assertFalse(mine.definition().reset().paused());
        assertTrue(plugin.getResetScheduler().secondsUntilReset(mine, System.currentTimeMillis() + 2000)
                .orElseThrow() > 500, "the timer starts over");
    }

    @Test
    void oldClientsGetHologramsWithoutDisplays() {
        World world = server.getWorld("world");
        world.loadChunk(0, 0);
        PlayerMock modern = join();
        PlayerMock old = join();
        // What ViaVersion on a proxy sends for a 1.8 player
        server.getMessenger().dispatchIncomingMessage(old, "vv:proxy_details",
                "{\"specVersion\":1,\"version\":47}".getBytes(StandardCharsets.UTF_8));
        try {
            plugin.getMineRegistry().update(mine, mine.definition().withHolograms(
                    List.of(Hologram.at("world", 1.5, 30, 1.5, "title"))));
        } catch (IOException e) {
            throw new AssertionError(e);
        }
        plugin.getHolograms().update();
        List<ArmorStand> stands = world.getEntitiesByClass(ArmorStand.class).stream()
                .sorted(Comparator.comparingDouble(stand -> -stand.getLocation().getY())).toList();
        assertEquals(2, stands.size());
        assertEquals("gold", PlainTextComponentSerializer.plainText().serialize(stands.get(0).customName()));
        assertTrue(PlainTextComponentSerializer.plainText().serialize(stands.get(1).customName())
                .matches("Resets in .*|.*% left"));
        assertEquals(0.28, stands.get(0).getLocation().getY() - stands.get(1).getLocation().getY(), 1e-6);
        assertTrue(stands.stream().allMatch(stand -> old.canSee(stand) && !modern.canSee(stand)));
        Collection<TextDisplay> displays = world.getEntitiesByClass(TextDisplay.class);
        assertFalse(displays.isEmpty());
        assertTrue(displays.stream().allMatch(display -> !old.canSee(display) && modern.canSee(display)));
        // Nobody with an old version left: the armor stands go
        old.disconnect();
        plugin.getHolograms().update(List.of(mine));
        assertTrue(world.getEntitiesByClass(ArmorStand.class).isEmpty());
    }

    @Test
    void adminMenus() throws Exception {
        PlayerMock admin = join();
        admin.setOp(true);
        assertEquals(6, plugin.getTimerChoices().size());
        new MineListMenu(plugin, admin).open();
        assertEquals(Material.REDSTONE, admin.getOpenInventory().getTopInventory().getItem(52).getType());
        MineMenu mineMenu = new MineMenu(plugin, admin, null, "gold");
        mineMenu.open();
        assertEquals(Material.LIME_DYE, admin.getOpenInventory().getTopInventory().getItem(53).getType());
        run(admin, "pause gold");
        mineMenu.refresh();
        assertEquals(Material.ORANGE_DYE, admin.getOpenInventory().getTopInventory().getItem(53).getType());
        Menu reset = new ResetConditionsMenu(plugin, admin, mineMenu, "gold");
        reset.open();
        for (int slot = 19; slot <= 24; slot++)
            assertEquals(Material.CLOCK, admin.getOpenInventory().getTopInventory().getItem(slot).getType());
        run(admin, "timer gold 7m");
        assertEquals(Duration.ofMinutes(7), mine.definition().reset().timer());
        assertTrue(mine.definition().reset().paused());
    }

    @Test
    void playersOnlySeeTheirMines() throws Exception {
        PlayerMock player = join();
        assertThrows(CommandSyntaxException.class, () -> run(player, "warp"));
        plugin.getMineRegistry().create(Presets.load(plugin).get("iron").toMine("vip",
                new RegionDefinition.Cuboid("world", new RegionDefinition.Vec3(20, 10, 0),
                        new RegionDefinition.Vec3(23, 12, 3))));
        player.addAttachment(plugin, "tyramines.warp.gold", true);
        run(player, "warp");
        assertInstanceOf(WarpMenu.class, menu(player));
        assertNotNull(player.getOpenInventory().getTopInventory().getItem(0));
        assertNull(player.getOpenInventory().getTopInventory().getItem(1), "not the vip mine");
        assertThrows(CommandSyntaxException.class, () -> run(player, "warp vip"));
        // Its own spot: looking for room above the mine isn't simulated
        plugin.getMineRegistry().update(mine, mine.definition().withSettings(mine.definition().settings()
                .withResetTeleport(MineSettings.ResetTeleport.LOCATION,
                        new MineSettings.Position("world", 50.5, 20, 60.5, 90, 0))));
        // What the click listener calls; the listener itself isn't simulated
        Method click = Menu.class.getDeclaredMethod("click", int.class, ClickType.class);
        click.setAccessible(true);
        click.invoke(menu(player), 0, ClickType.LEFT);
        assertEquals(50.5, player.getLocation().getX());
        assertEquals(20, player.getLocation().getY());
    }
}
