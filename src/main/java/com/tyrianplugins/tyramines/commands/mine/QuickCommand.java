package com.tyrianplugins.tyramines.commands.mine;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import com.tyrianplugins.tyramines.TyraMines;
import com.tyrianplugins.tyramines.api.ResetCause;
import com.tyrianplugins.tyramines.command.SubCommand;
import com.tyrianplugins.tyramines.lang.Message;
import com.tyrianplugins.tyramines.model.MineDefinition;
import com.tyrianplugins.tyramines.model.Preset;
import com.tyrianplugins.tyramines.model.yaml.MineFormatException;
import com.tyrianplugins.tyramines.model.yaml.MineReader;
import com.tyrianplugins.tyramines.model.yaml.PresetReader;
import com.tyrianplugins.tyramines.runtime.Mine;
import com.tyrianplugins.tyramines.utils.undo.UndoManager;
import com.tyrianplugins.tyramines.blocks.CompiledMine;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;

/**
 * {@code /tmines quick <mine> [preset]}: a finished mine from the player's selection in one step. Blocks and
 * reset conditions come from {@code presets.yml}, players may mine it (WorldGuard, if installed), and it is filled
 * right away. One {@code /tmines undo} takes the mine back.
 */
public class QuickCommand extends SubCommand {

    public QuickCommand(TyraMines plugin) {
        super(plugin, "quick", Message.QUICK_USAGE, Message.QUICK_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.then(argument("name", StringArgumentType.word())
                .executes(ctx -> create(ctx, null))
                .then(argument("preset", StringArgumentType.word())
                        .suggests((ctx, builder) -> {
                            try {
                                presets().keySet().stream().filter(name -> name.toLowerCase(Locale.ROOT)
                                        .startsWith(builder.getRemainingLowerCase())).forEach(builder::suggest);
                            } catch (IOException | MineFormatException ignored) {
                                // running the command tells what's wrong with the file
                            }
                            return builder.buildFuture();
                        })
                        .executes(ctx -> create(ctx, StringArgumentType.getString(ctx, "preset")))));
    }

    /** Read anew every time, so edits to the file work without a reload. */
    private Map<String, Preset> presets() throws IOException, MineFormatException {
        File file = new File(plugin.getDataFolder(), PresetReader.FILE);
        if (!file.exists())
            plugin.saveResource(PresetReader.FILE, false);
        return PresetReader.read(Files.readString(file.toPath(), StandardCharsets.UTF_8));
    }

    private Preset preset(Player player, @Nullable String name) throws CommandSyntaxException {
        Map<String, Preset> presets;
        try {
            presets = presets();
        } catch (MineFormatException e) {
            throw fail(player, Message.QUICK_PRESETS_BROKEN, String.join("; ", e.getProblems()));
        } catch (IOException e) {
            plugin.getLogger().log(Level.WARNING, "Could not read " + PresetReader.FILE, e);
            throw fail(player, Message.QUICK_PRESETS_BROKEN, String.valueOf(e.getMessage()));
        }
        return presets.values().stream().filter(preset -> name == null || preset.name().equalsIgnoreCase(name))
                .findFirst().orElseThrow(() -> fail(player, Message.QUICK_UNKNOWN_PRESET,
                        name == null ? "-" : name, String.join(", ", presets.keySet())));
    }

    private int create(CommandContext<CommandSourceStack> ctx, @Nullable String presetName)
            throws CommandSyntaxException {
        Player player = player(ctx);
        String name = StringArgumentType.getString(ctx, "name");
        if (!MineReader.NAME.matcher(name).matches())
            throw fail(player, Message.CREATE_INVALID_NAME);
        if (registry().contains(name))
            throw fail(player, Message.CREATE_MINE_EXISTS, name);
        if (!canUse(player, name))
            throw fail(player, Message.NO_PERMISSION);
        Preset preset = preset(player, presetName);
        MineDefinition definition = preset.toMine(name, selection(player));
        // Before anything is saved: a typo in a preset's block shouldn't leave a broken mine behind
        List<String> problems = plugin.getResetter().check(definition);
        if (!problems.isEmpty())
            throw fail(player, Message.QUICK_PRESETS_BROKEN, String.join("; ", problems));
        Mine mine;
        try {
            mine = registry().create(definition);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Could not save mine " + name, e);
            throw fail(player, Message.SAVE_FAILED, name);
        }
        UndoManager.record(player, Collections.singletonMap(name, null), "/" + ctx.getInput());
        openInWorldGuard(player, mine);
        plugin.getResetter().reset(mine, ResetCause.COMMAND).whenComplete((result, error) -> {
            if (error != null)
                Message.COMMAND_ERROR.send(player, name); // the resetter logged why
            else
                Message.QUICK_SUCCESS.send(player, name, preset.name());
        });
        return Command.SINGLE_SUCCESS;
    }

    /** Lets players mine there, like {@code /tmines worldguard <mine>}; only for those who may run that themselves. */
    private void openInWorldGuard(Player player, Mine mine) {
        if (plugin.getMineRegions() == null || !player.hasPermission("tyramines.worldguard")
                && !player.hasPermission("tyramines.worldguard." + mine.name()))
            return;
        try {
            List<String> created = plugin.getMineRegions().create(mine).created();
            if (!created.isEmpty())
                Message.WORLDGUARD_CREATED.send(player, mine.name(), String.join(", ", created));
        } catch (CompiledMine.CompileException e) {
            Message.WORLDGUARD_FAILED.send(player, mine.name(), String.join("; ", e.problems()));
        }
    }
}
