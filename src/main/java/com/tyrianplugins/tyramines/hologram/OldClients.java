package com.tyrianplugins.tyramines.hologram;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.messaging.PluginMessageListener;

import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;

/**
 * Knows who plays with a Minecraft version from before display entities (1.19.4), like 1.8. ViaVersion lets them join:
 * on this server its API tells the version, on a proxy it sends a message with it to this server.
 */
final class OldClients implements PluginMessageListener {

    /** The protocol of 1.19.4, the first version with display entities. */
    private static final int DISPLAYS = 762;

    private static final String PROXY_CHANNEL = "vv:proxy_details";

    private final Plugin plugin;
    /** What a proxy's ViaVersion said. */
    private final Map<UUID, Integer> fromProxy = new ConcurrentHashMap<>();
    private final Runnable changed;
    private Object api;
    private Method playerVersion;

    /** @param changed runs when a proxy told someone's version, which is a moment after they joined */
    OldClients(Plugin plugin, Runnable changed) {
        this.plugin = plugin;
        this.changed = changed;
    }

    void start() {
        Bukkit.getMessenger().registerIncomingPluginChannel(plugin, PROXY_CHANNEL, this);
        Plugin via = Bukkit.getPluginManager().getPlugin("ViaVersion");
        if (via == null)
            return;
        try {
            // By reflection, so ViaVersion isn't needed
            ClassLoader loader = via.getClass().getClassLoader();
            api = Class.forName("com.viaversion.viaversion.api.Via", true, loader).getMethod("getAPI").invoke(null);
            playerVersion = Class.forName("com.viaversion.viaversion.api.ViaAPI", true, loader)
                    .getMethod("getPlayerVersion", UUID.class);
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            failed(e);
        }
    }

    boolean isOld(Player player) {
        Integer version = fromProxy.get(player.getUniqueId());
        if (version == null && playerVersion != null) {
            try {
                version = (Integer) playerVersion.invoke(api, player.getUniqueId());
            } catch (ReflectiveOperationException | RuntimeException e) {
                failed(e);
            }
        }
        return version != null && version > 0 && version < DISPLAYS;
    }

    void forget(Player player) {
        fromProxy.remove(player.getUniqueId());
    }

    private void failed(Throwable e) {
        playerVersion = null;
        plugin.getLogger().log(Level.WARNING, "Can't ask ViaVersion for player versions: holograms may look wrong for "
                + "players older than 1.19.4", e);
    }

    /** A player could send this message too, but it only changes how holograms look to them. */
    @Override
    public void onPluginMessageReceived(String channel, Player player, byte[] message) {
        try {
            JsonObject details = JsonParser.parseString(new String(message, StandardCharsets.UTF_8)).getAsJsonObject();
            fromProxy.put(player.getUniqueId(), details.get("version").getAsInt());
        } catch (RuntimeException e) {
            return; // not what ViaVersion sends
        }
        changed.run();
    }
}
