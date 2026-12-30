package com.tyrianplugins.tyramines.blocks;

import com.tyrianplugins.tyramines.engine.BlockMatching;
import com.tyrianplugins.tyramines.worldedit.WorldEditSupport;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Tag;
import org.bukkit.World;

import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;

/**
 * {@code match:} of a rule. With WorldEdit any mask it knows; without it the common ones: blocks separated by commas
 * ({@code diamond_ore,oak_log[axis=y]}), {@code ##tag}, {@code #existing} and {@code !} for "not". Spaces mean "and".
 */
public final class BlockMask {

    private BlockMask() {
    }

    public static Predicate<BlockVector3> parse(String mask, World world) throws InputParseException {
        WorldEditSupport worldEdit = WorldEditSupport.get();
        if (worldEdit != null)
            return worldEdit.mask(mask, world);
        Predicate<BlockVector3> all = null;
        for (String part : mask.trim().split("\\s+")) {
            Predicate<BlockVector3> one = part(part, world);
            all = all == null ? one : all.and(one);
        }
        return all;
    }

    private static Predicate<BlockVector3> part(String part, World world) throws InputParseException {
        if (part.startsWith("!"))
            return part(part.substring(1), world).negate();
        if (part.equals("#existing"))
            return at -> !world.getType(at.x(), at.y(), at.z()).isAir();
        if (part.startsWith("##")) {
            NamespacedKey key = NamespacedKey.fromString(part.substring(2).toLowerCase(Locale.ROOT));
            Tag<Material> tag = key == null ? null : Bukkit.getTag(Tag.REGISTRY_BLOCKS, key, Material.class);
            if (tag == null)
                throw new InputParseException("there's no block tag " + part);
            return at -> tag.isTagged(world.getType(at.x(), at.y(), at.z()));
        }
        if (part.isEmpty() || "#%<>=^~$".indexOf(part.charAt(0)) >= 0)
            throw new InputParseException("'" + part + "' works only with WorldEdit installed");
        Predicate<BlockVector3> any = null;
        for (String block : splitBlocks(part)) {
            Material type = BlockParser.parse(block).data().getMaterial();
            Map<String, String> states = BlockMatching.writtenStates(block);
            Predicate<BlockVector3> one = at -> world.getType(at.x(), at.y(), at.z()) == type && (states.isEmpty()
                    || BlockMatching.statesMatch(states,
                            BlockParser.states(world.getBlockData(at.x(), at.y(), at.z()))));
            any = any == null ? one : any.or(one);
        }
        return any;
    }

    /** At the commas outside of [states]. */
    private static String[] splitBlocks(String blocks) {
        return blocks.split(",(?![^\\[]*])");
    }
}
