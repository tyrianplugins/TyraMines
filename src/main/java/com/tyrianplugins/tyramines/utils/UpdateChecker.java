package com.tyrianplugins.tyramines.utils;

import com.google.gson.JsonParser;
import com.tyrianplugins.tyramines.TyraMines;
import com.tyrianplugins.tyramines.lang.Message;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.jetbrains.annotations.Nullable;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Asks GitHub for a newer release on startup and twice a day. The console hears about one once, players with
 * {@link #PERMISSION} when they join. Off with {@code update-check: false} in config.yml.
 */
public final class UpdateChecker implements Listener {

    public static final String PERMISSION = "tyramines.updates";
    private static final String REPOSITORY = "tyrianplugins/TyraMines";
    private static final long TWELVE_HOURS = 20L * 60 * 60 * 12;

    private final TyraMines plugin;
    private final String current;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private volatile @Nullable String newer;

    public UpdateChecker(TyraMines plugin) {
        this.plugin = plugin;
        this.current = plugin.getPluginMeta().getVersion();
    }

    /** The newer version found, or null. */
    public @Nullable String newer() {
        return newer;
    }

    public void start() {
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
        plugin.getServer().getScheduler().runTaskTimer(plugin, this::check, 20L * 5, TWELVE_HOURS);
    }

    /**
     * Main thread. The answer comes in on the HTTP client's own threads, not the server's scheduler, so a slow site
     * never holds up a server stop.
     */
    private void check() {
        if (!plugin.getConfig().getBoolean("update-check", true))
            return;
        HttpRequest request = HttpRequest.newBuilder(
                        URI.create("https://api.github.com/repos/" + REPOSITORY + "/releases/latest"))
                .header("User-Agent", "TyraMines/" + current)
                .header("Accept", "application/vnd.github+json")
                .timeout(Duration.ofSeconds(15))
                .GET().build();
        http.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenAccept(response -> {
                    if (response.statusCode() == 200)
                        found(JsonParser.parseString(response.body()).getAsJsonObject().get("tag_name").getAsString());
                })
                .exceptionally(e -> null); // offline or an odd answer: try again next time
    }

    private synchronized void found(String tag) {
        String version = tag.startsWith("v") ? tag.substring(1) : tag;
        if (Versions.compare(version, current) <= 0 || version.equals(newer))
            return;
        newer = version;
        plugin.getLogger().info("TyraMines " + version + " is out (you have " + current + "): https://github.com/"
                + REPOSITORY + "/releases/latest");
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        String version = newer;
        if (version == null || !player.hasPermission(PERMISSION))
            return;
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (player.isOnline())
                Message.UPDATE_AVAILABLE.send(player, version, current);
        }, 40L);
    }
}
