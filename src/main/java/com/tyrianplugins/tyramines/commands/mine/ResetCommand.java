package com.tyrianplugins.tyramines.commands.mine;

import com.tyrianplugins.tyramines.api.ResetCause;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import com.tyrianplugins.tyramines.TyraMines;
import com.tyrianplugins.tyramines.command.SubCommand;
import com.tyrianplugins.tyramines.command.argument.MineTargetArgument.Kind;
import com.tyrianplugins.tyramines.reset.MineResetter;
import com.tyrianplugins.tyramines.lang.Message;
import com.tyrianplugins.tyramines.blocks.CompiledMine;

import java.util.concurrent.CompletionException;

/** {@code /tmines reset <mine[:variant]>}: with a variant, fills that one instead of the one rolled. */
public class ResetCommand extends SubCommand {

    public ResetCommand(TyraMines plugin) {
        super(plugin, "reset", Message.RESET_USAGE, Message.RESET_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.then(target(Kind.VARIANT).executes(ctx -> forEachTarget(ctx, (sender, mine, target) -> {
            String variant = target.second();
            if (variant != null && !mine.definition().variants().containsKey(variant))
                throw fail(sender, Message.VARIANT_NOT_FOUND, mine.name(), variant);
            plugin.getResetter().reset(mine, ResetCause.COMMAND, variant).whenComplete((result, error) -> {
                Throwable cause = error instanceof CompletionException ? error.getCause() : error;
                if (cause instanceof CompiledMine.CompileException compile)
                    Message.RESET_FAILED.send(sender, mine.name(), String.join("; ", compile.problems()));
                else if (cause != null)
                    Message.COMMAND_ERROR.send(sender, mine.name());
                else if (result == MineResetter.Result.CANCELLED)
                    Message.RESET_CANCELLED.send(sender, mine.name());
                else if (result == MineResetter.Result.ALREADY_RESETTING)
                    Message.RESET_ALREADY.send(sender, mine.name());
                else
                    Message.RESET_SUCCESS.send(sender, variant == null ? mine.name() : mine.name() + ":" + variant);
            });
            return mine.definition();
        })));
    }
}
