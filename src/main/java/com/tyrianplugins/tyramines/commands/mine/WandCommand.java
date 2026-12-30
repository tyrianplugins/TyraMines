package com.tyrianplugins.tyramines.commands.mine;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.tyrianplugins.tyramines.TyraMines;
import com.tyrianplugins.tyramines.command.SubCommand;
import com.tyrianplugins.tyramines.lang.Message;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import org.bukkit.entity.Player;

/**
 * {@code /tmines wand}: gives the selection wand. {@code first} and {@code second} set a corner where the player stands,
 * for places that can't be clicked; {@code clear} forgets the selection.
 */
public class WandCommand extends SubCommand {

    public WandCommand(TyraMines plugin) {
        super(plugin, "wand", Message.WAND_USAGE, Message.WAND_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.executes(ctx -> {
                    Player player = player(ctx);
                    if (!plugin.getSelections().give(player))
                        throw fail(player, Message.WAND_NO_ROOM);
                    Message.WAND_GIVEN.send(player);
                    return Command.SINGLE_SUCCESS;
                })
                .then(Commands.literal("first").executes(ctx -> corner(ctx, true)))
                .then(Commands.literal("second").executes(ctx -> corner(ctx, false)))
                .then(Commands.literal("clear").executes(ctx -> {
                    Player player = player(ctx);
                    plugin.getSelections().clear(player);
                    Message.WAND_CLEARED.send(player);
                    return Command.SINGLE_SUCCESS;
                }));
    }

    private int corner(CommandContext<CommandSourceStack> ctx, boolean first) throws CommandSyntaxException {
        Player player = player(ctx);
        plugin.getSelections().corner(player, first, player.getLocation().getBlock());
        return Command.SINGLE_SUCCESS;
    }
}
