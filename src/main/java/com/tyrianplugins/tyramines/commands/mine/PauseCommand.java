package com.tyrianplugins.tyramines.commands.mine;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.tyrianplugins.tyramines.TyraMines;
import com.tyrianplugins.tyramines.command.argument.MineTargetArgument.Kind;
import com.tyrianplugins.tyramines.command.SubCommand;
import com.tyrianplugins.tyramines.lang.Message;
import io.papermc.paper.command.brigadier.CommandSourceStack;

/**
 * {@code /tmines pause <mine>} and {@code /tmines resume <mine>}: a paused mine keeps its timer and blocks-left
 * settings but doesn't reset by itself.
 */
public class PauseCommand extends SubCommand {

    private final boolean pause;

    private PauseCommand(TyraMines plugin, boolean pause) {
        super(plugin, pause ? "pause" : "resume", pause ? Message.PAUSE_USAGE : Message.RESUME_USAGE,
                pause ? Message.PAUSE_DESCRIPTION : Message.RESUME_DESCRIPTION);
        this.pause = pause;
    }

    public static PauseCommand pause(TyraMines plugin) {
        return new PauseCommand(plugin, true);
    }

    public static PauseCommand resume(TyraMines plugin) {
        return new PauseCommand(plugin, false);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.then(target(Kind.MINE).executes(ctx -> forEachTarget(ctx, (sender, mine, target) -> {
            if (mine.definition().reset().paused() == pause) {
                (pause ? Message.PAUSE_ALREADY : Message.RESUME_ALREADY).send(sender, mine.name());
                return mine.definition();
            }
            (pause ? Message.PAUSE_SUCCESS : Message.RESUME_SUCCESS).send(sender, mine.name());
            return mine.definition().withReset(mine.definition().reset().withPaused(pause));
        })));
    }
}
