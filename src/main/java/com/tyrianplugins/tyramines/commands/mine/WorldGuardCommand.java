package com.tyrianplugins.tyramines.commands.mine;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import com.tyrianplugins.tyramines.TyraMines;
import com.tyrianplugins.tyramines.command.SubCommand;
import com.tyrianplugins.tyramines.command.argument.MineTargetArgument.Kind;
import com.tyrianplugins.tyramines.lang.Message;
import com.tyrianplugins.tyramines.blocks.CompiledMine;
import com.tyrianplugins.tyramines.worldguard.MineRegions;

import java.util.List;

/**
 * {@code /tmines worldguard <mine>} creates WorldGuard regions for the mine (flags from config.yml) so players can mine
 * it, or updates their shape; {@code /tmines worldguard <mine> remove} removes them.
 */
public class WorldGuardCommand extends SubCommand {

    public WorldGuardCommand(TyraMines plugin) {
        super(plugin, "worldguard", Message.WORLDGUARD_USAGE, Message.WORLDGUARD_DESCRIPTION, "wg");
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.then(target(Kind.MINE)
                .executes(ctx -> run(ctx, false))
                .then(Commands.literal("remove").executes(ctx -> run(ctx, true))));
    }

    private int run(CommandContext<CommandSourceStack> ctx, boolean remove) throws CommandSyntaxException {
        MineRegions regions = plugin.getMineRegions();
        if (regions == null)
            throw fail(sender(ctx), Message.WORLDGUARD_NOT_INSTALLED);
        return forEachTarget(ctx, (sender, mine, target) -> {
            if (remove) {
                List<String> removed = regions.remove(mine.definition());
                if (removed.isEmpty())
                    Message.WORLDGUARD_NONE.send(sender, mine.name());
                else
                    Message.WORLDGUARD_REMOVED.send(sender, mine.name(), String.join(", ", removed));
                return mine.definition();
            }
            MineRegions.Result result;
            try {
                result = regions.create(mine);
            } catch (CompiledMine.CompileException e) {
                throw fail(sender, Message.WORLDGUARD_FAILED, mine.name(), String.join("; ", e.problems()));
            }
            if (!result.created().isEmpty())
                Message.WORLDGUARD_CREATED.send(sender, mine.name(), String.join(", ", result.created()));
            if (!result.updated().isEmpty())
                Message.WORLDGUARD_UPDATED.send(sender, mine.name(), String.join(", ", result.updated()));
            return mine.definition();
        });
    }
}
