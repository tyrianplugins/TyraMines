package com.tyrianplugins.tyramines.commands.mine;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.tyrianplugins.tyramines.TyraMines;
import com.tyrianplugins.tyramines.command.SubCommand;
import com.tyrianplugins.tyramines.gui.WarpMenu;
import com.tyrianplugins.tyramines.lang.Message;
import io.papermc.paper.command.brigadier.CommandSourceStack;

/**
 * {@code /mines [mine]} (also {@code /tmines warp [mine]}), for players: a menu of the mines they may go to, or
 * straight to one. {@code tyramines.warp} is for every mine, {@code tyramines.warp.<mine>} for one.
 */
public class WarpCommand extends SubCommand {

    public WarpCommand(TyraMines plugin) {
        super(plugin, "warp", Message.WARP_USAGE, Message.WARP_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.executes(ctx -> {
            WarpMenu.open(plugin, player(ctx));
            return Command.SINGLE_SUCCESS;
        }).then(singleMine().executes(ctx -> {
            WarpMenu.warp(plugin, player(ctx), mine(ctx));
            return Command.SINGLE_SUCCESS;
        }));
    }
}
