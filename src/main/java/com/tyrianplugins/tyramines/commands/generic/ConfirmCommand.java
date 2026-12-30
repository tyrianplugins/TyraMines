package com.tyrianplugins.tyramines.commands.generic;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import com.tyrianplugins.tyramines.TyraMines;
import com.tyrianplugins.tyramines.command.SubCommand;
import com.tyrianplugins.tyramines.command.ConfirmationManager;
import com.tyrianplugins.tyramines.lang.Message;

public class ConfirmCommand extends SubCommand {

    public ConfirmCommand(TyraMines plugin) {
        super(plugin, "confirm", Message.CONFIRM_USAGE, Message.CONFIRM_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.executes(ctx -> {
            if (!ConfirmationManager.confirm(sender(ctx)))
                throw fail(sender(ctx), Message.NO_PENDING_CONFIRMATION);
            return Command.SINGLE_SUCCESS;
        });
    }
}
