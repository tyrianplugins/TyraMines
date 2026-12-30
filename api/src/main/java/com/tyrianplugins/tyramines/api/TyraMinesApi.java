package com.tyrianplugins.tyramines.api;

import com.tyrianplugins.tyramines.api.rules.RuleAction;
import com.tyrianplugins.tyramines.api.rules.RuleCondition;
import com.tyrianplugins.tyramines.api.rules.RulePlaceholder;
import com.tyrianplugins.tyramines.api.rules.RuleTargeter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;

/**
 * What other plugins can do with TyraMines. Get it with {@link #get()} once TyraMines is enabled (add
 * {@code depend: [TyraMines]} or {@code softdepend: [TyraMines]} to your plugin.yml).
 * <p>
 * Call it from the main server thread. Events are in {@link com.tyrianplugins.tyramines.api.event}.
 */
public interface TyraMinesApi {

    /**
     * The API.
     *
     * @throws IllegalStateException if TyraMines isn't enabled
     */
    static TyraMinesApi get() {
        RegisteredServiceProvider<TyraMinesApi> provider = Bukkit.getServicesManager()
                .getRegistration(TyraMinesApi.class);
        if (provider == null)
            throw new IllegalStateException("TyraMines isn't enabled");
        return provider.getProvider();
    }

    /** The TyraMines version, like {@code 3.2.0}. */
    String version();

    /** Every mine that's loaded. */
    Collection<TyraMine> mines();

    /** The mine with this name. */
    Optional<TyraMine> mine(String name);

    /** The mine whose regions contain this location (the first one if mines overlap). */
    Optional<TyraMine> mineAt(Location location);

    /**
     * A variable, the same ones rules use ({@code <var.global.booster>}).
     *
     * @param name   with its scope: {@code global.x}, {@code mine.x}, {@code player.x} or {@code mine.player.x}
     * @param mine   the mine, for {@code mine.} variables (else ignored)
     * @param player the player, for {@code player.} variables (else ignored)
     * @return its value, empty if it isn't set
     * @throws IllegalArgumentException if the name is invalid, or the mine or player its scope needs is missing
     */
    Optional<String> variable(String name, @Nullable String mine, @Nullable UUID player);

    /**
     * Sets a variable (see {@link #variable}), like {@code /tmines var set}.
     *
     * @param value   the new value, null to remove it
     * @param lasting how long the value lasts (it's removed after), null for always
     * @throws IllegalArgumentException if the name is invalid, or the mine or player its scope needs is missing
     */
    void setVariable(String name, @Nullable String mine, @Nullable UUID player, @Nullable String value,
            @Nullable Duration lasting);

    /**
     * Adds an action to rules ({@code - name{...} @target}). Removed again when {@code plugin} is disabled. Mines
     * using it are loaded again, so register it in your {@code onEnable}.
     *
     * @param name    a lowercase letter, then lowercase letters, digits, {@code _} and {@code -}
     * @param aliases other names for it
     * @throws IllegalArgumentException if a name is invalid or already taken (by TyraMines or another plugin)
     */
    void registerAction(Plugin plugin, String name, RuleAction action, String... aliases);

    /** A condition for rules ({@code if:} and {@code ?name{...}}), like {@link #registerAction}. */
    void registerCondition(Plugin plugin, String name, RuleCondition condition, String... aliases);

    /** A targeter for rules ({@code @name{...}}), like {@link #registerAction}. */
    void registerTargeter(Plugin plugin, String name, RuleTargeter targeter, String... aliases);

    /**
     * Placeholders {@code <prefix.anything>} for every TyraMines text that has placeholders. Removed again when
     * {@code plugin} is disabled.
     *
     * @param prefix a lowercase letter, then lowercase letters, digits, {@code _} and {@code -}; not one of TyraMines' own ({@code mine},
     *               {@code var}, ...)
     * @throws IllegalArgumentException if the prefix is invalid or taken
     */
    void registerPlaceholder(Plugin plugin, String prefix, RulePlaceholder placeholder);
}
