package com.tyrianplugins.tyramines.commands.mine;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import com.tyrianplugins.tyramines.TyraMines;
import com.tyrianplugins.tyramines.command.SubCommand;
import com.tyrianplugins.tyramines.command.target.CommandTarget;
import com.tyrianplugins.tyramines.command.argument.MineTargetArgument;
import com.tyrianplugins.tyramines.runtime.Mine;
import com.tyrianplugins.tyramines.lang.Message;
import com.tyrianplugins.tyramines.blocks.CompiledMine;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.List;

/** {@code /tmines teleport <mine[:region]> [players]}: to the top center of the mine, or of one of its regions. */
public class TeleportCommand extends SubCommand {

    public TeleportCommand(TyraMines plugin) {
        super(plugin, "teleport", Message.TELEPORT_USAGE, Message.TELEPORT_DESCRIPTION, "tp");
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.then(single(MineTargetArgument.Kind.REGION)
                .executes(ctx -> teleport(ctx, List.of(player(ctx))))
                .then(argument("players", ArgumentTypes.players()).executes(ctx -> teleport(ctx,
                        ctx.getArgument("players", PlayerSelectorArgumentResolver.class).resolve(ctx.getSource())))));
    }

    private int teleport(CommandContext<CommandSourceStack> ctx, List<Player> players)
            throws CommandSyntaxException {
        Mine mine = mine(ctx);
        CommandTarget target = ctx.getArgument(TARGET, CommandTarget.class);
        String region = target.second();
        if (region != null && !mine.definition().regions().containsKey(region))
            throw fail(sender(ctx), Message.INVALID_TARGET, target.raw());
        CompiledMine compiled;
        try {
            compiled = plugin.getResetter().compile(mine);
        } catch (CompiledMine.CompileException e) {
            throw fail(sender(ctx), Message.TELEPORT_FAILED, mine.name(), String.join("; ", e.problems()));
        }
        String where = region == null ? mine.name() : mine.name() + ":" + region;
        for (Player player : players) {
            Location top = compiled.topCenter(region);
            top.setYaw(player.getLocation().getYaw());
            top.setPitch(player.getLocation().getPitch());
            player.teleport(top);
        }
        if (players.size() == 1 && players.getFirst().equals(sender(ctx)))
            Message.TELEPORT_SUCCESS.send(sender(ctx), where);
        else if (!players.isEmpty())
            Message.TELEPORT_SUCCESS_OTHER.send(sender(ctx), players.size() <= 5
                    ? String.join(", ", players.stream().map(Player::getName).toList())
                    : players.size() + " players", where);
        return Command.SINGLE_SUCCESS;
    }
}
