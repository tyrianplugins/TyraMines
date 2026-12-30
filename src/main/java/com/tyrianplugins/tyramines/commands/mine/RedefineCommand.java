package com.tyrianplugins.tyramines.commands.mine;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import com.tyrianplugins.tyramines.TyraMines;
import com.tyrianplugins.tyramines.command.SubCommand;
import com.tyrianplugins.tyramines.command.argument.MineTargetArgument;
import com.tyrianplugins.tyramines.model.MineDefinition;
import com.tyrianplugins.tyramines.model.RegionDefinition;
import com.tyrianplugins.tyramines.lang.Message;
import org.bukkit.Location;
import org.bukkit.entity.Player;

/**
 * {@code /tmines redefine <mine[:region]>}: sets a region to the player's WorldEdit selection. Without a region, the
 * mine's first region. Schematic regions move their origin to the player's position instead.
 */
public class RedefineCommand extends SubCommand {

    public RedefineCommand(TyraMines plugin) {
        super(plugin, "redefine", Message.REDEFINE_USAGE, Message.REDEFINE_DESCRIPTION);
    }

    @Override
    protected void build(LiteralArgumentBuilder<CommandSourceStack> node) {
        node.then(argument(TARGET, new MineTargetArgument(registry(), this, MineTargetArgument.Kind.REGION, false))
                .executes(ctx -> {
                    Player player = player(ctx);
                    return forEachTarget(ctx, (sender, mine, target) -> {
                        MineDefinition definition = mine.definition();
                        String regionName = target.second() != null ? target.second()
                                : definition.regions().keySet().iterator().next();
                        RegionDefinition current = definition.regions().get(regionName);

                        RegionDefinition redefined;
                        if (current instanceof RegionDefinition.Schematic schematic) {
                            Location at = player.getLocation();
                            redefined = new RegionDefinition.Schematic(at.getWorld().getName(), schematic.file(),
                                    new RegionDefinition.Vec3(at.getBlockX(), at.getBlockY(), at.getBlockZ()),
                                    schematic.rotate());
                        } else {
                            redefined = selection(player);
                            // A cut sphere stays cut, moved up or down with it
                            if (current instanceof RegionDefinition.Ellipsoid old && old.cut()
                                    && redefined instanceof RegionDefinition.Ellipsoid sphere) {
                                int dy = sphere.center().y() - old.center().y();
                                redefined = sphere.withCut(old.minY() == null ? null : old.minY() + dy,
                                        old.maxY() == null ? null : old.maxY() + dy);
                            }
                        }
                        Message.REDEFINE_SUCCESS.send(sender, mine.name() + ":" + regionName);
                        return definition.withRegion(regionName, redefined);
                    });
                }));
    }
}
