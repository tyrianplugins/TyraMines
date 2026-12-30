package com.tyrianplugins.tyramines;

import com.tyrianplugins.tyramines.model.yaml.TimerChoices;
import java.util.ArrayList;
import java.time.Duration;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import com.tyrianplugins.tyramines.api.TyraMinesApi;
import com.tyrianplugins.tyramines.apiimpl.Api;
import com.tyrianplugins.tyramines.apiimpl.ApiEvents;
import com.tyrianplugins.tyramines.command.TyraCommand;
import com.tyrianplugins.tyramines.gui.MenuListener;
import com.tyrianplugins.tyramines.hologram.Holograms;
import com.tyrianplugins.tyramines.items.DropEffects;
import com.tyrianplugins.tyramines.items.DropTables;
import com.tyrianplugins.tyramines.items.ItemHooks;
import com.tyrianplugins.tyramines.items.ItemLibrary;
import com.tyrianplugins.tyramines.model.yaml.MineFormatException;
import com.tyrianplugins.tyramines.model.yaml.MineReader;
import com.tyrianplugins.tyramines.model.yaml.PresetReader;
import com.tyrianplugins.tyramines.reset.MineListener;
import com.tyrianplugins.tyramines.reset.MineResetter;
import com.tyrianplugins.tyramines.reset.ResetScheduler;
import com.tyrianplugins.tyramines.reset.SuspendedMines;
import com.tyrianplugins.tyramines.rules.BuiltInComponents;
import com.tyrianplugins.tyramines.rules.RuleRegistry;
import com.tyrianplugins.tyramines.runtime.MineRegistry;
import com.tyrianplugins.tyramines.utils.ConfigFiles;
import com.tyrianplugins.tyramines.utils.helper.CompatibilityProvider;
import com.tyrianplugins.tyramines.lang.Lang;
import com.tyrianplugins.tyramines.model.MineDefaults;
import com.tyrianplugins.tyramines.model.MineDefinition;
import com.tyrianplugins.tyramines.reset.BlockHealth;
import com.tyrianplugins.tyramines.reset.GlowingBlocks;
import com.tyrianplugins.tyramines.reset.DeathListener;
import com.tyrianplugins.tyramines.reset.PresenceListener;
import com.tyrianplugins.tyramines.reset.Regenerator;
import com.tyrianplugins.tyramines.rules.Freezing;
import com.tyrianplugins.tyramines.rules.MineMobs;
import com.tyrianplugins.tyramines.rules.Popups;
import com.tyrianplugins.tyramines.rules.RuleLibrary;
import com.tyrianplugins.tyramines.rules.RuleTasks;
import com.tyrianplugins.tyramines.rules.WorldComponents;
import com.tyrianplugins.tyramines.runtime.Mine;
import com.tyrianplugins.tyramines.runtime.MiningStats;
import com.tyrianplugins.tyramines.runtime.PityCounters;
import com.tyrianplugins.tyramines.runtime.Variables;
import com.tyrianplugins.tyramines.skript.SkriptHook;
import com.tyrianplugins.tyramines.utils.Selections;
import com.tyrianplugins.tyramines.utils.UpdateChecker;
import com.tyrianplugins.tyramines.worldedit.WorldEditSupport;
import com.tyrianplugins.tyramines.utils.placeholders.TyraMinePlaceHolders;
import com.tyrianplugins.tyramines.blocks.CompiledMine;
import com.tyrianplugins.tyramines.worldguard.MineRegions;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.Nullable;
import org.yaml.snakeyaml.error.YAMLException;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;
import java.util.stream.Stream;

/** Not final: the startup test runs a subclass of it. */
public class TyraMines extends JavaPlugin {

    private static TyraMines INSTANCE;

    public static TyraMines getInstance() {
        return INSTANCE;
    }

    private final RuleRegistry ruleRegistry = new RuleRegistry();
    private MineRegistry mineRegistry;
    private ItemLibrary itemLibrary;
    private BlockHealth blockHealth;
    private MineMobs mineMobs;
    private Regenerator regenerator;
    private GlowingBlocks glowingBlocks;
    private RuleLibrary ruleLibrary;
    private DropTables dropTables;
    private DropEffects dropEffects;
    private PityCounters pity;
    private MiningStats stats;
    private final RuleTasks ruleTasks = new RuleTasks(this);
    private MineResetter resetter;
    private Variables variables;
    private Holograms holograms;
    private ResetScheduler resetScheduler;
    private @Nullable MineRegions mineRegions;
    private UpdateChecker updateChecker;
    private Selections selections;

    @Override
    public void onLoad() {
        INSTANCE = this;
        if (isPaper()) {
            importCataMines();
            prepareConfig();
        }
    }

    /**
     * The first start on a server that had CataMines: takes over a copy of its folder (mines, settings, data). The
     * original stays as it is.
     */
    private void importCataMines() {
        Path folder = getDataFolder().toPath();
        Path old = folder.resolveSibling("CataMines");
        if (Files.exists(folder) || !Files.isDirectory(old))
            return;
        // Under another name until it's complete, so a copy that failed halfway is tried again
        Path copy = folder.resolveSibling("TyraMines.importing");
        try (Stream<Path> files = Files.walk(old)) {
            for (Path file : files.toList()) {
                Path to = copy.resolve(old.relativize(file).toString());
                if (Files.isDirectory(file))
                    Files.createDirectories(to);
                else
                    Files.copy(file, to, StandardCopyOption.REPLACE_EXISTING);
            }
            Files.move(copy, folder);
            getLogger().info("Copied the mines and settings of plugins/CataMines. Remove the CataMines jar, or both "
                    + "plugins reset the same mines.");
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Could not copy plugins/CataMines", e);
        }
    }

    @Override
    public void onEnable() {
        if (!isPaper()) {
            getLogger().severe("TyraMines needs Paper 1.21 or newer (or a fork of it, like Purpur). "
                    + "For Spigot, use CataMines 2: https://www.spigotmc.org/resources/96457");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        CompatibilityProvider.checkCompatibility();
        WorldEditSupport.load(getServer().getPluginManager().isPluginEnabled("WorldEdit")
                || CompatibilityProvider.isFaweEnabled(), CompatibilityProvider.isFaweEnabled(), getLogger());
        new Lang(this).load();

        // Before the mines: converted CataMines 2 mines save their custom items in it
        itemLibrary = new ItemLibrary(new File(getDataFolder(), "items.yml"), getLogger());
        itemLibrary.load();
        if (!new File(getDataFolder(), DropTables.FILE).exists())
            saveResource(DropTables.FILE, false);
        dropTables = new DropTables(
                getDataFolder().toPath().resolve(DropTables.FILE), getLogger());
        dropTables.load();
        if (!new File(getDataFolder(), PresetReader.FILE).exists())
            saveResource(PresetReader.FILE, false);
        moveOldDataFiles();
        mineRegistry = new MineRegistry(getDataFolder().toPath().resolve("mines"),
                getDataFolder().toPath().resolve("data").resolve("mines"), getLogger());
        mineRegistry.setV2Items(itemLibrary::importV2);
        mineRegistry.setV2Worlds(key -> {
            NamespacedKey parsed = NamespacedKey.fromString(key);
            World world = parsed == null ? null : Bukkit.getWorld(parsed);
            return world == null ? null : world.getName();
        });
        try {
            MineRegistry.LoadResult result = mineRegistry.loadAll();
            getLogger().info("Loaded " + result.loaded() + " mines"
                    + (result.failed().isEmpty() ? "" : ", " + result.failed().size() + " failed (see above)"));
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Could not load mines", e);
        }

        Path data = getDataFolder().toPath().resolve("data");
        variables = new Variables(data.resolve("variables.yml"));
        loadData(data.resolve("variables.yml"), variables::load);
        mineRegistry.setVariables(variables);
        stats = new MiningStats(data.resolve("stats.yml"));
        loadData(data.resolve("stats.yml"), stats::load);
        mineRegistry.addListener(new MineRegistry.ChangeListener() {
            @Override
            public void renamed(Mine mine,
                    MineDefinition before) {
                stats.renameMine(before.name(), mine.name());
            }
        });
        pity = new PityCounters(data.resolve("pity.yml"));
        loadData(data.resolve("pity.yml"), pity::load);
        // Rules change variables often (every block): save them every minute instead
        getServer().getScheduler().runTaskTimerAsynchronously(this, this::saveVariables, 1200, 1200);

        BuiltInComponents.register(ruleRegistry);
        if (!new File(getDataFolder(), "rules.yml").exists())
            saveResource("rules.yml", false);
        ruleLibrary = new RuleLibrary(getDataFolder().toPath().resolve("rules.yml"),
                ruleRegistry, getLogger());
        ruleLibrary.load();
        resetter = new MineResetter(this, mineRegistry, new File(getDataFolder(), "schematics"),
                WorldEditSupport.get() != null && WorldEditSupport.get().async(), ruleRegistry);
        loadMineDefaults();
        // One tick later, when all worlds are loaded and other plugins had a chance to register rule components:
        // prepare every mine so the first reset doesn't lag
        getServer().getScheduler().runTask(this, () -> {
            ruleLibrary.compileAll();
            resetter.warmUp(mineRegistry.all());
        });
        ItemHooks.refreshBlockIds();
        // ItemsAdder, Oraxen and Nexo load their items later: mines using them get another try then
        ItemHooks.whenItemsLoad(this, () -> {
            ItemHooks.refreshBlockIds();
            resetter.clearCache();
            resetter.warmUp(mineRegistry.all());
        });
        if (CompatibilityProvider.isWorldGuardEnabled()) {
            mineRegions = new MineRegions(this);
            mineRegistry.addListener(mineRegions);
        }
        selections = new Selections(this);
        getServer().getPluginManager().registerEvents(selections, this);
        resetScheduler = new ResetScheduler(this, mineRegistry, resetter);
        resetScheduler.start();
        holograms = new Holograms(this, mineRegistry, resetter);
        holograms.start();
        getServer().getPluginManager().registerEvents(holograms, this);
        // The API for other plugins (TyraMinesApi.get())
        mineRegistry.addListener(new ApiEvents(this));
        Api api = new Api(this);
        getServer().getServicesManager().register(TyraMinesApi.class, api, this,
                ServicePriority.Normal);
        getServer().getPluginManager().registerEvents(api, this); // removes what plugins added when they stop
        // Holograms and open menus show the new second on the tick it changes, like the boss bar
        resetScheduler.onSecondsChanged(mines -> {
            holograms.update(mines);
            MenuListener.refreshLive();
        });
        dropEffects = new DropEffects(this);
        dropEffects.start();
        blockHealth = new BlockHealth(this);
        glowingBlocks = new GlowingBlocks(this);
        getServer().getPluginManager().registerEvents(glowingBlocks, this);
        mineRegistry.addListener(new MineRegistry.ChangeListener() {
            @Override
            public void changed(Mine mine,
                    MineDefinition before) {
                refreshGlow(mine);
            }

            @Override
            public void renamed(Mine mine,
                    MineDefinition before) {
                glowingBlocks.remove(before.name());
                refreshGlow(mine);
            }

            @Override
            public void deleted(MineDefinition definition) {
                glowingBlocks.remove(definition.name());
            }
        });
        // Once the worlds are there
        getServer().getScheduler().runTask(this, () -> mineRegistry.all().forEach(this::refreshGlow));
        regenerator = new Regenerator(this, mineRegistry);
        getServer().getPluginManager().registerEvents(regenerator, this);
        getServer().getPluginManager().registerEvents(new MineListener(this, mineRegistry, resetter, blockHealth,
                regenerator), this);
        getServer().getPluginManager().registerEvents(
                new PresenceListener(mineRegistry, resetter), this);
        getServer().getPluginManager().registerEvents(new SuspendedMines(mineRegistry, resetter,
                new File(getDataFolder(), "schematics")), this);
        getServer().getPluginManager().registerEvents(new DeathListener(mineRegistry, resetter), this);
        mineMobs = new MineMobs(this, mineRegistry);
        getServer().getPluginManager().registerEvents(mineMobs, this);
        getServer().getScheduler().runTask(this, mineMobs::start);
        getServer().getPluginManager().registerEvents(new MenuListener(this), this);

        if (CompatibilityProvider.isSkriptEnabled()) {
            boolean on;
            try {
                on = SkriptHook.enable(this);
            } catch (LinkageError e) {
                getLogger().warning("Skript support is off: this Skript version isn't supported: " + e);
                on = false;
            }
            if (!on)
                CompatibilityProvider.skriptFailed();
        }

        TyraCommand tyraCommand = new TyraCommand(this);
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            tyraCommand.register(event.registrar());
            commandsRegistered = true;
        });
        getServer().getScheduler().runTaskLater(this, this::ensureCommands, 20);

        if (CompatibilityProvider.isPapiEnabled()) {
            new TyraMinePlaceHolders(this, "tyramines").register();
            // Scoreboards made for CataMines keep working
            if (!getServer().getPluginManager().isPluginEnabled("CataMines"))
                new TyraMinePlaceHolders(this, "catamines").register();
        }

        updateChecker = new UpdateChecker(this);
        updateChecker.start();
    }

    @Override
    public void onDisable() {
        if (holograms != null)
            holograms.stop();
        if (dropEffects != null)
            dropEffects.stop();
        if (regenerator != null)
            regenerator.growAll(); // before the glow stops: regenerated blocks still get theirs
        WorldComponents.restoreBlocks();
        Freezing.stop();
        Popups.stop();
        if (blockHealth != null)
            blockHealth.clear();
        if (glowingBlocks != null)
            glowingBlocks.stop();
        if (resetScheduler != null)
            resetScheduler.stop();
        if (resetter != null)
            resetter.shutdown();
        if (mineRegistry != null)
            mineRegistry.saveAllStates();
        if (variables != null)
            saveVariables();
        INSTANCE = null;
    }

    private volatile boolean commandsRegistered;

    /**
     * Paper asks for commands while the server starts and when its data is reloaded. A plugin loaded later (by a
     * plugin manager) would have none, so then the data is reloaded once, like with {@code /minecraft:reload}.
     */
    private void ensureCommands() {
        if (commandsRegistered)
            return;
        getLogger().warning("Loaded while the server was running: reloading the server's data to add /tyramines. "
                + "Restart the server instead when you can.");
        try {
            getServer().reloadData();
        } catch (RuntimeException e) {
            getLogger().log(Level.WARNING, "That didn't work. Restart the server to get the commands", e);
            return;
        }
        getServer().getScheduler().runTaskLater(this, () -> {
            if (commandsRegistered)
                getServer().getOnlinePlayers().forEach(Player::updateCommands);
            else
                getLogger().warning("/tyramines still isn't there. Restart the server to get the commands");
        }, 40);
    }

    @FunctionalInterface
    private interface Loader {
        void load() throws IOException;
    }

    /**
     * Loads a data file. One that can't be read is copied to {@code <name>.broken} first: the plugin starts with
     * empty data then, and the next save would overwrite what could still be rescued by hand.
     */
    private void loadData(Path file, Loader loader) {
        try {
            loader.load();
        } catch (IOException | RuntimeException e) {
            getLogger().log(Level.SEVERE, "Could not load " + file.getFileName(), e);
            Path copy = file.resolveSibling(file.getFileName() + ".broken");
            try {
                Files.copy(file, copy, StandardCopyOption.REPLACE_EXISTING);
                getLogger().severe("Starting with empty data. The unreadable file is kept as data/" + copy.getFileName());
            } catch (IOException copyFailed) {
                getLogger().log(Level.SEVERE, "Could not keep a copy of " + file.getFileName(), copyFailed);
            }
        }
    }

    /** Paper, not Spigot: commands and texts use Paper-only APIs. */
    private static boolean isPaper() {
        try {
            Class.forName("io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    public @Nullable UpdateChecker getUpdateChecker() {
        return updateChecker;
    }

    /** The areas players selected with the wand. */
    public Selections getSelections() {
        return selections;
    }

    public MineRegistry getMineRegistry() {
        return mineRegistry;
    }

    /** Variables set by rules. */
    public Variables getVariables() {
        return variables;
    }

    private void saveVariables() {
        try {
            variables.saveIfChanged();
        } catch (IOException e) {
            getLogger().log(Level.WARNING, "Could not save variables.yml", e);
        }
        try {
            if (stats != null)
                stats.saveIfChanged();
        } catch (IOException e) {
            getLogger().log(Level.WARNING, "Could not save stats.yml", e);
        }
        try {
            if (pity != null)
                pity.saveIfChanged();
        } catch (IOException e) {
            getLogger().log(Level.WARNING, "Could not save pity.yml", e);
        }
    }

    /** Register custom actions, targeters and conditions here (in your plugin's onEnable). */
    public RuleRegistry getRuleRegistry() {
        return ruleRegistry;
    }

    /**
     * Creates config.yml if it doesn't exist (also after it was deleted), or adds the settings a newer version
     * brought to it. Call before {@link #reloadConfig()}.
     */
    public void prepareConfig() {
        File file = new File(getDataFolder(), "config.yml");
        if (!file.exists()) {
            saveDefaultConfig();
            return;
        }
        try (InputStream in = getResource("config.yml")) {
            if (in == null)
                return;
            String bundled = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            String own = Files.readString(file.toPath(), StandardCharsets.UTF_8);
            if (ConfigFiles.isV2Config(own)) {
                moveV2Files();
                saveDefaultConfig();
                return;
            }
            String renamed = ConfigFiles.replaceBroadcastDistance(own);
            ConfigFiles.Update update = ConfigFiles.addMissing(bundled, renamed, Set.of("worldguard.flags"));
            if (!update.changed() && renamed.equals(own))
                return;
            Files.copy(file.toPath(), new File(getDataFolder(), "config.yml.old").toPath(),
                    StandardCopyOption.REPLACE_EXISTING);
            Files.writeString(file.toPath(), update.yaml(), StandardCharsets.UTF_8);
            if (!renamed.equals(own))
                getLogger().info("config.yml: broadcast-distance is now messages-to and countdown-to");
            if (update.changed())
                getLogger().info("config.yml: added new settings " + String.join(", ", update.added()));
        } catch (YAMLException e) {
            // reported when the config is read
        } catch (IOException e) {
            getLogger().log(Level.WARNING, "Could not update config.yml", e);
        }
    }

    /**
     * Moves the files of CataMines 2 that nothing reads anymore (config.yml, default_properties.yml, languages/) to
     * {@code v2-backup/}, so the new config.yml starts clean. The mine files are converted on their own.
     */
    private void moveV2Files() throws IOException {
        Path folder = getDataFolder().toPath();
        Path backup = folder.resolve("v2-backup");
        Files.createDirectories(backup);
        for (String name : List.of("config.yml", "default_properties.yml", "languages")) {
            Path from = folder.resolve(name);
            if (Files.exists(from))
                Files.move(from, backup.resolve(name), StandardCopyOption.REPLACE_EXISTING);
        }
        getLogger().info("Moved the config and language files of CataMines 2 to v2-backup/. Set the prefix, texts and "
                + "language again in the new config.yml and lang/ files.");
    }

    /**
     * Betas before 3.0.0 kept the mine states in {@code data/<mine>.yml} and stats.yml, pity.yml, variables.yml in the
     * top folder. Moves them to where they are now ({@code data/mines/}, {@code data/}), once.
     */
    private void moveOldDataFiles() {
        Path folder = getDataFolder().toPath();
        Path data = folder.resolve("data");
        Path states = data.resolve("mines");
        List<String> managed = List.of("stats.yml", "pity.yml", "variables.yml");
        int moved = 0;
        try {
            if (Files.isDirectory(data) && !Files.exists(states)) {
                Files.createDirectories(states);
                try (Stream<Path> files = Files.list(data)) {
                    for (Path file : files.toList()) {
                        String name = file.getFileName().toString();
                        if (Files.isRegularFile(file) && name.endsWith(".yml") && !managed.contains(name)) {
                            Files.move(file, states.resolve(name));
                            moved++;
                        }
                    }
                }
            }
            for (String name : managed) {
                Path old = folder.resolve(name);
                if (Files.isRegularFile(old) && !Files.exists(data.resolve(name))) {
                    Files.createDirectories(data);
                    Files.move(old, data.resolve(name));
                    moved++;
                }
            }
        } catch (IOException e) {
            getLogger().log(Level.WARNING, "Could not move the data files of an older version to data/", e);
        }
        if (moved > 0)
            getLogger().info("Moved " + moved + " data files of an older version to data/ (stats, pity, variables, "
                    + "mine states).");
    }

    /**
     * (Re)reads {@code mine-defaults} from {@code config.yml}. On problems the previous defaults stay in use.
     *
     * @return the problems, empty if it was read fine
     */
    public List<String> loadMineDefaults() {
        List<String> problems = new ArrayList<>();
        List<?> choices = getConfig().getList("timer-choices"); // null only if it isn't a list
        timerChoices = TimerChoices.read(choices == null ? List.of() : choices, problems);
        problems.replaceAll(problem -> "config.yml: " + problem);
        problems.forEach(getLogger()::warning);
        problems.addAll(readMineDefaults());
        return problems;
    }

    private volatile List<Duration> timerChoices = List.of();

    /** The reset times to pick from, {@code timer-choices} in {@code config.yml}. */
    public List<Duration> getTimerChoices() {
        return timerChoices;
    }

    private List<String> readMineDefaults() {
        File file = new File(getDataFolder(), "config.yml");
        MineDefaults defaults;
        try {
            String yaml = file.exists() ? Files.readString(file.toPath(), StandardCharsets.UTF_8) : "";
            resetter.setMsPerTick(getConfig().getInt("reset-ms-per-tick", 10));
            defaults = MineReader.readDefaults(yaml);
        } catch (MineFormatException e) {
            getLogger().warning(e.getMessage());
            return e.getProblems().stream().map(p -> "config.yml: " + p).toList();
        } catch (IOException e) {
            getLogger().log(Level.WARNING, "Could not read config.yml", e);
            return List.of("config.yml: can't read file: " + e.getMessage());
        }
        // Hologram defaults and presets: holograms.yml
        File holograms = new File(getDataFolder(), "holograms.yml");
        try {
            if (!holograms.exists())
                saveResource("holograms.yml", false);
            defaults = MineReader.readHolograms(Files.readString(holograms.toPath(), StandardCharsets.UTF_8),
                    defaults);
            resetter.setDefaults(defaults);
            return List.of();
        } catch (MineFormatException e) {
            // The rest of the defaults still apply; holograms keep their previous looks
            getLogger().warning(e.getMessage());
            resetter.setDefaults(defaults.withHolograms(resetter.defaults().hologram(),
                    resetter.defaults().hologramPresets()));
            return e.getProblems().stream().map(p -> "holograms.yml: " + p).toList();
        } catch (IOException e) {
            getLogger().log(Level.WARNING, "Could not read holograms.yml", e);
            resetter.setDefaults(defaults.withHolograms(resetter.defaults().hologram(),
                    resetter.defaults().hologramPresets()));
            return List.of("holograms.yml: can't read file: " + e.getMessage());
        }
    }

    /** Puts the glow on every mine again, after {@code /tmines reload}. */
    public void refreshAllGlow() {
        if (glowingBlocks == null)
            return;
        glowingBlocks.clear();
        mineRegistry.all().forEach(this::refreshGlow);
    }

    /** Puts the glow on the mine's blocks with {@code glow} again (after a reset or a change). */
    public void refreshGlow(Mine mine) {
        if (glowingBlocks == null)
            return;
        try {
            glowingBlocks.refresh(mine, resetter.compile(mine));
        } catch (CompiledMine.CompileException e) {
            glowingBlocks.remove(mine.name());
        }
    }

    public @Nullable GlowingBlocks getGlowingBlocks() {
        return glowingBlocks;
    }

    public BlockHealth getBlockHealth() {
        return blockHealth;
    }

    public MineMobs getMineMobs() {
        return mineMobs;
    }

    public ItemLibrary getItemLibrary() {
        return itemLibrary;
    }

    /** Blocks mined per player. */
    public MiningStats getStats() {
        return stats;
    }

    /** Tries without a drop, for drops with pity. */
    public PityCounters getPity() {
        return pity;
    }

    /** Glows, beams and names of dropped items. */
    public DropEffects getDropEffects() {
        return dropEffects;
    }

    /** The named drop lists of drop-tables.yml. */
    public DropTables getDropTables() {
        return dropTables;
    }

    /** The named rules of rules.yml. */
    public RuleLibrary getRuleLibrary() {
        return ruleLibrary;
    }

    public RuleTasks getRuleTasks() {
        return ruleTasks;
    }

    /** The WorldGuard regions of mines, or null without WorldGuard. */
    public @Nullable MineRegions getMineRegions() {
        return mineRegions;
    }

    public Holograms getHolograms() {
        return holograms;
    }

    public MineResetter getResetter() {
        return resetter;
    }

    public ResetScheduler getResetScheduler() {
        return resetScheduler;
    }
}
