package com.tyrianplugins.tyramines.commands.mine;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import com.tyrianplugins.tyramines.TyraMines;
import com.tyrianplugins.tyramines.command.SubCommand;
import com.tyrianplugins.tyramines.model.MineDefinition;
import com.tyrianplugins.tyramines.model.MineSettings;
import com.tyrianplugins.tyramines.model.RegionDefinition;
import com.tyrianplugins.tyramines.model.ResetConditions;
import com.tyrianplugins.tyramines.model.RollMode;
import com.tyrianplugins.tyramines.model.Step;
import com.tyrianplugins.tyramines.model.Triggers;
import com.tyrianplugins.tyramines.model.Variant;
import com.tyrianplugins.tyramines.model.yaml.MineReader;
import com.tyrianplugins.tyramines.lang.Message;
import com.tyrianplugins.tyramines.utils.undo.UndoManager;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

/**
 * {@code /tmines create <mine> [schematic]}: a new mine with one region ({@code main}, from the player's
 * selection or a schematic pasted at their position) and one variant filling it with an empty block list.
 */
public class CreateCommand extends SubCommand {

    static final String MAIN = "main";

    public CreateCommand(TyraMines plugin) {
        super(plugin, "create", Message.CREATE_USAGE, Message.CREATE_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.then(argument("name", StringArgumentType.word())
                .executes(ctx -> create(ctx, null))
                .then(argument("schematic", StringArgumentType.string())
                        .suggests((ctx, builder) -> {
                            SchematicArgument.suggest(plugin, ctx.getSource().getSender(), builder);
                            return builder.buildFuture();
                        })
                        .executes(ctx -> create(ctx, StringArgumentType.getString(ctx, "schematic")))));
    }

    private int create(CommandContext<CommandSourceStack> ctx, @Nullable String schematic) throws CommandSyntaxException {
        Player player = player(ctx);
        String name = StringArgumentType.getString(ctx, "name");
        if (!MineReader.NAME.matcher(name).matches())
            throw fail(player, Message.CREATE_INVALID_NAME);
        if (registry().contains(name))
            throw fail(player, Message.CREATE_MINE_EXISTS, name);
        if (!canUse(player, name))
            throw fail(player, Message.NO_PERMISSION);

        RegionDefinition region;
        Step.Content content;
        if (schematic == null) {
            region = selection(player);
            content = new Step.Blocks(List.of());
        } else {
            region = SchematicArgument.region(plugin, player, schematic, name);
            content = new Step.Schematic();
        }

        Variant variant = new Variant(Variant.DEFAULT_WEIGHT,
                List.of(new Step(MAIN, content, Step.DEFAULT_CHANCE, Triggers.NONE)), RollMode.ALL, Triggers.NONE);
        MineDefinition mine = new MineDefinition(name, name, Map.of(MAIN, region), Map.of(MAIN, variant),
                RollMode.WEIGHTED, ResetConditions.NONE, Triggers.NONE, MineSettings.NONE);
        try {
            registry().create(mine);
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Could not save mine " + name, e);
            throw fail(player, Message.SAVE_FAILED, name);
        }
        UndoManager.record(player, Collections.singletonMap(name, null), "/" + ctx.getInput());
        Message.CREATE_SUCCESS.send(player, name);
        return Command.SINGLE_SUCCESS;
    }
}
