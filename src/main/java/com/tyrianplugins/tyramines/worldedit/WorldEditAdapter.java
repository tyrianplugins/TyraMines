package com.tyrianplugins.tyramines.worldedit;

import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.IncompleteRegionException;
import com.sk89q.worldedit.LocalSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.WorldEditException;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.extension.input.ParserContext;
import com.sk89q.worldedit.extent.Extent;
import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormat;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormats;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardReader;
import com.sk89q.worldedit.extent.transform.BlockTransformExtent;
import com.sk89q.worldedit.function.mask.Mask;
import com.sk89q.worldedit.math.BlockVector2;
import com.sk89q.worldedit.math.Vector2;
import com.sk89q.worldedit.math.Vector3;
import com.sk89q.worldedit.math.transform.AffineTransform;
import com.sk89q.worldedit.regions.ConvexPolyhedralRegion;
import com.sk89q.worldedit.regions.CuboidRegion;
import com.sk89q.worldedit.regions.CylinderRegion;
import com.sk89q.worldedit.regions.EllipsoidRegion;
import com.sk89q.worldedit.regions.Polygonal2DRegion;
import com.sk89q.worldedit.regions.Region;
import com.sk89q.worldedit.regions.RegionSelector;
import com.sk89q.worldedit.regions.selector.ConvexPolyhedralRegionSelector;
import com.sk89q.worldedit.regions.selector.CuboidRegionSelector;
import com.sk89q.worldedit.regions.selector.CylinderRegionSelector;
import com.sk89q.worldedit.regions.selector.EllipsoidRegionSelector;
import com.sk89q.worldedit.regions.selector.Polygonal2DRegionSelector;
import com.sk89q.worldedit.regions.selector.limit.PermissiveSelectorLimits;
import com.sk89q.worldedit.util.concurrency.LazyReference;
import com.sk89q.worldedit.world.block.BaseBlock;
import com.sk89q.worldedit.world.block.BlockState;
import com.tyrianplugins.tyramines.blocks.BlockParser;
import com.tyrianplugins.tyramines.blocks.BlockVector3;
import com.tyrianplugins.tyramines.blocks.BlockWriter;
import com.tyrianplugins.tyramines.blocks.InputParseException;
import com.tyrianplugins.tyramines.blocks.MineBlock;
import com.tyrianplugins.tyramines.blocks.Pattern;
import com.tyrianplugins.tyramines.model.RegionDefinition;
import com.tyrianplugins.tyramines.model.RegionDefinition.Vec2;
import com.tyrianplugins.tyramines.model.RegionDefinition.Vec3;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.enginehub.linbus.format.snbt.LinStringIO;
import org.enginehub.linbus.stream.LinBinaryIO;
import org.enginehub.linbus.tree.LinByteArrayTag;
import org.enginehub.linbus.tree.LinCompoundTag;
import org.enginehub.linbus.tree.LinIntArrayTag;
import org.enginehub.linbus.tree.LinListTag;
import org.enginehub.linbus.tree.LinLongArrayTag;
import org.enginehub.linbus.tree.LinRootEntry;
import org.enginehub.linbus.tree.LinTag;
import org.jetbrains.annotations.Nullable;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import java.util.zip.GZIPInputStream;

/** {@link WorldEditSupport} for WorldEdit and FastAsyncWorldEdit, through the API both have. */
final class WorldEditAdapter extends WorldEditSupport {

    private final boolean fawe;
    /** Plain blocks WorldEdit's patterns and schematics gave, so each state is only converted once. */
    private final Map<BlockState, MineBlock> plain = new ConcurrentHashMap<>();

    WorldEditAdapter(boolean fawe) {
        this.fawe = fawe;
        WorldEdit.getInstance(); // fails here if it can't be used, not in the middle of a reset
    }

    // ---- Conversions ----

    private static com.sk89q.worldedit.math.BlockVector3 we(BlockVector3 v) {
        return com.sk89q.worldedit.math.BlockVector3.at(v.x(), v.y(), v.z());
    }

    private static com.sk89q.worldedit.math.BlockVector3 we(Vec3 v) {
        return com.sk89q.worldedit.math.BlockVector3.at(v.x(), v.y(), v.z());
    }

    private static Vec3 vec(com.sk89q.worldedit.math.BlockVector3 v) {
        return new Vec3(v.x(), v.y(), v.z());
    }

    private MineBlock block(BaseBlock block) {
        LinCompoundTag nbt = block.getNbt();
        BlockState state = block.toImmutableState();
        return nbt == null ? plain.computeIfAbsent(state, s -> new MineBlock(BukkitAdapter.adapt(s)))
                : new MineBlock(BukkitAdapter.adapt(state), nbt);
    }

    private static BaseBlock we(MineBlock block) {
        BlockState state = BukkitAdapter.adapt(block.data());
        return block.nbt() instanceof LinCompoundTag nbt ? state.toBaseBlock(LazyReference.computed(nbt))
                : state.toBaseBlock();
    }

    private static InputParseException problem(Exception e) {
        return new InputParseException(e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage());
    }

    // ---- Filling ----

    @Override
    public boolean async() {
        return fawe;
    }

    private static EditSession session(World world) {
        return WorldEdit.getInstance().newEditSessionBuilder().world(BukkitAdapter.adapt(world)).maxBlocks(-1).build();
    }

    @Override
    public BlockWriter writer(World world) {
        EditSession session = session(world);
        // Mines use the same few blocks over and over
        Map<MineBlock, BaseBlock> converted = new IdentityHashMap<>();
        return new BlockWriter() {
            @Override
            public boolean isAir(BlockVector3 position) {
                return session.getBlock(we(position)).getBlockType().getMaterial().isAir();
            }

            @Override
            public void set(BlockVector3 position, MineBlock block) {
                try {
                    session.setBlock(we(position), block.nbt() != null ? we(block)
                            : converted.computeIfAbsent(block, WorldEditAdapter::we));
                } catch (WorldEditException e) {
                    throw new IllegalStateException(e);
                }
            }

            @Override
            public void close() {
                session.close();
            }
        };
    }

    @Override
    public void place(Block at, MineBlock block) {
        try (EditSession session = session(at.getWorld())) {
            session.setBlock(com.sk89q.worldedit.math.BlockVector3.at(at.getX(), at.getY(), at.getZ()), we(block));
        } catch (WorldEditException e) {
            throw new IllegalStateException(e);
        }
    }

    // ---- Selections ----

    @Override
    public @Nullable RegionDefinition selection(Player player) {
        Region region;
        try {
            region = WorldEdit.getInstance().getSessionManager().get(BukkitAdapter.adapt(player))
                    .getRegionSelector(BukkitAdapter.adapt(player.getWorld())).getRegion();
        } catch (IncompleteRegionException e) {
            return null;
        }
        String world = region.getWorld() == null ? player.getWorld().getName() : region.getWorld().getName();
        return switch (region) {
            case CuboidRegion c -> new RegionDefinition.Cuboid(world, vec(c.getMinimumPoint()), vec(c.getMaximumPoint()));
            case Polygonal2DRegion p -> new RegionDefinition.Poly2d(world,
                    p.getPoints().stream().map(v -> new Vec2(v.x(), v.z())).toList(), p.getMinimumY(), p.getMaximumY());
            case EllipsoidRegion e -> new RegionDefinition.Ellipsoid(world, vec(e.getCenter().toBlockPoint()),
                    new RegionDefinition.Radius3(e.getRadius().x(), e.getRadius().y(), e.getRadius().z()));
            case CylinderRegion c -> new RegionDefinition.Cylinder(world, vec(c.getCenter().toBlockPoint()),
                    new RegionDefinition.Radius2(c.getRadius().x(), c.getRadius().z()), c.getMinimumY(), c.getMaximumY());
            case ConvexPolyhedralRegion c -> new RegionDefinition.Convex(world,
                    c.getVertices().stream().map(WorldEditAdapter::vec).toList());
            default -> throw new IllegalArgumentException("unsupported selection");
        };
    }

    @Override
    public void select(Player player, RegionDefinition region) {
        com.sk89q.worldedit.entity.Player actor = BukkitAdapter.adapt(player);
        LocalSession session = WorldEdit.getInstance().getSessionManager().get(actor);
        com.sk89q.worldedit.world.World world = BukkitAdapter.adapt(player.getServer().getWorld(region.world()));
        RegionSelector selector = switch (region) {
            case RegionDefinition.Cuboid c -> new CuboidRegionSelector(world, we(c.min()), we(c.max()));
            case RegionDefinition.Ellipsoid e -> new EllipsoidRegionSelector(world, we(e.center()),
                    Vector3.at(e.radius().x(), e.radius().y(), e.radius().z()));
            case RegionDefinition.Cylinder c -> new CylinderRegionSelector(world,
                    BlockVector2.at(c.center().x(), c.center().z()), Vector2.at(c.radius().x(), c.radius().z()),
                    c.minY(), c.maxY());
            case RegionDefinition.Poly2d p -> new Polygonal2DRegionSelector(world,
                    p.points().stream().map(v -> BlockVector2.at(v.x(), v.z())).toList(), p.minY(), p.maxY());
            case RegionDefinition.Convex c -> {
                var convex = new ConvexPolyhedralRegionSelector(world);
                var limits = PermissiveSelectorLimits.getInstance();
                convex.selectPrimary(we(c.points().getFirst()), limits);
                c.points().stream().skip(1).forEach(point -> convex.selectSecondary(we(point), limits));
                yield convex;
            }
            case RegionDefinition.Schematic s ->
                    throw new IllegalArgumentException("Schematic regions have no shape to select");
        };
        session.setRegionSelector(world, selector);
        session.dispatchCUISelection(actor);
    }

    // ---- Patterns and masks ----

    private static ParserContext context(@Nullable World world) {
        ParserContext context = new ParserContext();
        if (world != null) {
            context.setWorld(BukkitAdapter.adapt(world));
            context.setExtent(BukkitAdapter.adapt(world));
        }
        context.setRestricted(false);
        context.setPreferringWildcard(false);
        return context;
    }

    @Override
    public Pattern pattern(String pattern, @Nullable World world) throws InputParseException {
        try {
            com.sk89q.worldedit.function.pattern.Pattern parsed = WorldEdit.getInstance().getPatternFactory()
                    .parseFromInput(pattern, context(world));
            return position -> block(parsed.applyBlock(we(position)));
        } catch (com.sk89q.worldedit.extension.input.InputParseException | RuntimeException e) {
            throw problem(e);
        }
    }

    @Override
    public List<String> suggestPatterns(String typed) {
        return WorldEdit.getInstance().getPatternFactory().getSuggestions(typed);
    }

    @Override
    public Predicate<BlockVector3> mask(String mask, World world) throws InputParseException {
        try {
            Mask parsed = WorldEdit.getInstance().getMaskFactory().parseFromInput(mask, context(world));
            return position -> parsed.test(we(position));
        } catch (com.sk89q.worldedit.extension.input.InputParseException | RuntimeException e) {
            throw problem(e);
        }
    }

    // ---- NBT ----

    /**
     * NBT is accepted in vanilla form ({@code player_head{profile:{name:"Notch"}}}) and FAWE form
     * ({@code player_head|{...}}). WorldEdit only parses the block and its states; the NBT is parsed here with
     * lin-bus, because FAWE's own NBT parser can't read typed arrays ({@code [I;1,2,3,4]}, used by head profile ids)
     * and would drop everything after a comma if given list input.
     * <p>
     * {@code player_head|Notch} is rewritten to the 1.20.5+ {@code profile} format, since FAWE still writes the old
     * {@code SkullOwner} tag that current versions ignore.
     */
    @Override
    public MineBlock blockWithNbt(String input) throws InputParseException {
        int split = BlockParser.findNbtOrExtra(input);
        String blockPart = input;
        String snbt = null;
        if (split >= 0) {
            String extra = input.charAt(split) == '|' ? input.substring(split + 1) : input.substring(split);
            String before = input.substring(0, split);
            String type = BlockParser.typeOf(before);
            if (extra.startsWith("{")) {
                blockPart = before;
                snbt = extra;
            } else if ((type.equals("player_head") || type.equals("player_wall_head"))
                    && extra.matches("[A-Za-z0-9_]{1,16}")) {
                blockPart = before;
                snbt = "{profile:{name:\"" + extra + "\"}}";
            }
            // Any other "|extra" (spawner mobs, sign text, ...) is left to WorldEdit as is
        }
        try {
            ParserContext context = context(null);
            context.setTryLegacy(true);
            BaseBlock block = WorldEdit.getInstance().getBlockFactory().parseFromInput(blockPart, context);
            if (snbt != null)
                block = block.toImmutableState().toBaseBlock(LazyReference.computed(
                        LinStringIO.readFromStringUsing(snbt, LinCompoundTag::readFrom)));
            return block(block);
        } catch (com.sk89q.worldedit.extension.input.InputParseException | RuntimeException e) {
            throw problem(e);
        }
    }

    @Override
    public MineBlock read(Block block) {
        return block(BukkitAdapter.adapt(block.getWorld()).getFullBlock(
                com.sk89q.worldedit.math.BlockVector3.at(block.getX(), block.getY(), block.getZ())));
    }

    @SuppressWarnings("unchecked")
    @Override
    public @Nullable Map<String, Object> plainNbt(MineBlock block) {
        return block.nbt() instanceof LinCompoundTag nbt ? (Map<String, Object>) plainValue(nbt) : null;
    }

    private static Object plainValue(LinTag<?> tag) {
        List<Object> values = new ArrayList<>();
        switch (tag) {
            case LinCompoundTag compound -> {
                Map<String, Object> map = new LinkedHashMap<>();
                compound.value().forEach((key, value) -> map.put(key, plainValue(value)));
                return map;
            }
            case LinListTag<?> list -> {
                for (LinTag<?> element : list.value())
                    values.add(plainValue(element));
            }
            case LinByteArrayTag bytes -> {
                for (byte b : bytes.value())
                    values.add(b);
            }
            case LinIntArrayTag ints -> {
                for (int i : ints.value())
                    values.add(i);
            }
            case LinLongArrayTag longs -> {
                for (long l : longs.value())
                    values.add(l);
            }
            default -> {
                return tag.value();
            }
        }
        return values;
    }

    @Override
    public @Nullable String headProfile(MineBlock head) {
        LinTag<?> profile = head.nbt() instanceof LinCompoundTag nbt ? nbt.value().get("profile") : null;
        return profile == null ? null : Snbt.write(profile);
    }

    @Override
    public String describe(Block block, Map<String, String> states) {
        return BlockStrings.fromWorld(block.getType().getKey().toString(), states,
                read(block).nbt() instanceof LinCompoundTag nbt ? nbt : null);
    }

    @Override
    public String describe(ItemStack item, String id) {
        try (DataInputStream in = new DataInputStream(new GZIPInputStream(
                new ByteArrayInputStream(item.serializeAsBytes())))) {
            return BlockStrings.fromItem(LinBinaryIO.readUsing(in, LinRootEntry::readFrom).value(), id);
        } catch (IOException | RuntimeException e) {
            return id;
        }
    }

    // ---- Schematics ----

    @Override
    public Placed schematic(File file, BlockVector3 origin, int rotate) throws IOException {
        ClipboardFormat format = file.isFile() ? ClipboardFormats.findByFile(file) : null;
        if (format == null)
            throw new IOException("isn't a schematic");
        Clipboard clipboard;
        try (ClipboardReader reader = format.getReader(new FileInputStream(file))) {
            clipboard = reader.read();
        } catch (RuntimeException e) {
            throw new IOException(e.getMessage(), e);
        }
        com.sk89q.worldedit.math.BlockVector3 from = clipboard.getOrigin();
        BlockVector3 a = rotate(minus(clipboard.getMinimumPoint(), from), rotate).add(origin);
        BlockVector3 b = rotate(minus(clipboard.getMaximumPoint(), from), rotate).add(origin);
        Set<BlockVector3> shape = new HashSet<>();
        for (com.sk89q.worldedit.math.BlockVector3 position : clipboard.getRegion()) {
            if (!clipboard.getBlock(position).getBlockType().getMaterial().isAir())
                shape.add(rotate(minus(position, from), rotate).add(origin));
        }
        // Turns the blocks too: stairs and logs face the other way
        Extent turned = rotate == 0 ? clipboard
                : new BlockTransformExtent(clipboard, new AffineTransform().rotateY(-rotate));
        Pattern content = position -> {
            BlockVector3 at = rotate(position.subtract(origin), 360 - rotate);
            return block(turned.getFullBlock(from.add(at.x(), at.y(), at.z())));
        };
        return new Placed(a.getMinimum(b), a.getMaximum(b), Set.copyOf(shape), content);
    }

    private static BlockVector3 minus(com.sk89q.worldedit.math.BlockVector3 a,
            com.sk89q.worldedit.math.BlockVector3 b) {
        return BlockVector3.at(a.x() - b.x(), a.y() - b.y(), a.z() - b.z());
    }

    /** Around the vertical axis, clockwise seen from above like {@code //rotate}. */
    static BlockVector3 rotate(BlockVector3 v, int degrees) {
        return switch (Math.floorMod(degrees, 360)) {
            case 90 -> BlockVector3.at(-v.z(), v.y(), v.x());
            case 180 -> BlockVector3.at(-v.x(), v.y(), -v.z());
            case 270 -> BlockVector3.at(v.z(), v.y(), -v.x());
            default -> v;
        };
    }
}
