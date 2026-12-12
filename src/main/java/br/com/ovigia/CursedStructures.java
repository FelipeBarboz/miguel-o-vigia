package br.com.ovigia;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.LanternBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.WallRedstoneTorchBlock;
import net.minecraft.block.enums.BedPart;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.HoverEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.World;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.DefaultFeatureConfig;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.util.FeatureContext;

/**
 * Generates strange Minecraft builds cursed by Miguel in places they do not belong,
 * records their coordinates, and provides lookup/test helpers.
 */
public final class CursedStructures {
    private static final String STATE_KEY = "ovigia_estruturas";

    public enum Variant {
        CASA_INVERTIDA("casa_invertida", "Casa Invertida Flutuante"),
        RUINA_NETHER("ruina_nether", "Ruína do Nether Perdida"),
        CASA_CORTADA("casa_cortada", "Casa Cortada ao Meio"),
        TORRE_IMPOSSIVEL("torre_impossivel", "Torre Impossível"),
        MONUMENTO_PERDIDO("monumento_perdido", "Monumento Fora do Lugar"),
        QUARTO_DO_MIGUEL("quarto_do_miguel", "Quarto do Miguel");

        public final String id;
        public final String displayName;

        Variant(String id, String displayName) {
            this.id = id;
            this.displayName = displayName;
        }

        public static Variant byId(String id) {
            if (id == null) return null;
            String normalized = id.toLowerCase(Locale.ROOT);
            for (Variant v : values()) {
                if (v.id.equals(normalized)) return v;
            }
            return null;
        }
    }

    private record PendingRecord(RegistryKey<World> world, BlockPos pos, String variant) {}

    private static final ConcurrentLinkedQueue<PendingRecord> PENDING = new ConcurrentLinkedQueue<>();
    private static final Map<UUID, Boolean> MUSIC_ACTIVE = new HashMap<>();
    private static int musicTicks;

    private CursedStructures() {}

    public static void initialize() {
        Registry.register(Registries.FEATURE, Identifier.of("ovigia", "estrutura_amaldicoada"),
            new CursedStructureFeature());
        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Feature.SURFACE_STRUCTURES,
            RegistryKey.of(RegistryKeys.PLACED_FEATURE, Identifier.of("ovigia", "estrutura_amaldicoada")));
    }

    public static void flush(MinecraftServer server) {
        PendingRecord record;
        while ((record = PENDING.poll()) != null) {
            ServerWorld world = server.getWorld(record.world());
            if (world != null) {
                state(world).add(record.pos(), record.variant());
            }
        }
    }

    public static void clearPending() {
        PENDING.clear();
        MUSIC_ACTIVE.clear();
        musicTicks = 0;
    }

    public static void tickMusic(MinecraftServer server) {
        if (++musicTicks % 10 != 0) return;
        flush(server);
        Set<UUID> online = new HashSet<>();
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            UUID id = player.getUuid();
            online.add(id);
            boolean shouldPlay = false;
            if (player.isAlive() && !player.isSpectator()) {
                CursedStructureIndex.Entry nearest = state(player.getServerWorld()).nearest(player.getBlockPos());
                shouldPlay = nearest != null && nearest.isInsideOrVeryNear(
                    player.getBlockX(), player.getBlockY(), player.getBlockZ());
            }
            boolean wasPlaying = MUSIC_ACTIVE.getOrDefault(id, false);
            if (shouldPlay != wasPlaying) {
                MUSIC_ACTIVE.put(id, shouldPlay);
                if (ServerPlayNetworking.canSend(player, StructureMusicPayload.ID)) {
                    ServerPlayNetworking.send(player, new StructureMusicPayload(shouldPlay));
                }
            }
        }
        MUSIC_ACTIVE.keySet().retainAll(online);
    }

    public static CursedStructureState state(ServerWorld world) {
        return world.getPersistentStateManager().getOrCreate(CursedStructureState.TYPE, STATE_KEY);
    }

    public static int findNearestCommand(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        flush(world.getServer());
        CursedStructureIndex.Entry entry = state(world).nearest(player.getBlockPos());
        if (entry == null) {
            player.sendMessage(Text.literal("Nenhuma estrutura amaldiçoada registrada neste mundo ainda. "
                + "Explore chunks novos ou use /vigia estrutura gerar.").formatted(Formatting.YELLOW), false);
            return 0;
        }
        player.sendMessage(formatEntry("Estrutura mais próxima", entry, player.getBlockPos()), false);
        return 1;
    }

    public static int listNearestCommand(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        flush(world.getServer());
        List<CursedStructureIndex.Entry> list = state(world).nearest(player.getBlockPos(), 5);
        if (list.isEmpty()) {
            player.sendMessage(Text.literal("Nenhuma estrutura amaldiçoada registrada ainda. "
                + "Use /vigia estrutura gerar para criar uma agora.").formatted(Formatting.YELLOW), false);
            return 0;
        }
        player.sendMessage(Text.literal("=== Estruturas Amaldiçoadas Próximas ===").formatted(Formatting.DARK_RED), false);
        for (int i = 0; i < list.size(); i++) {
            player.sendMessage(formatEntry("#" + (i + 1), list.get(i), player.getBlockPos()), false);
        }
        return list.size();
    }

    public static int teleportNearestCommand(ServerPlayerEntity player) {
        ServerWorld world = player.getServerWorld();
        flush(world.getServer());
        CursedStructureIndex.Entry entry = state(world).nearest(player.getBlockPos());
        if (entry == null) {
            player.sendMessage(Text.literal("Nenhuma estrutura amaldiçoada encontrada para teleportar. "
                + "Use /vigia estrutura gerar.").formatted(Formatting.RED), false);
            return 0;
        }
        BlockPos target = new BlockPos(entry.x() + 4, entry.y() + 1, entry.z() + 4);
        player.stopRiding();
        player.teleport(world, target.getX() + 0.5, target.getY(), target.getZ() + 0.5, player.getYaw(), player.getPitch());
        player.setVelocity(0, 0, 0);
        player.fallDistance = 0;
        Variant variant = Variant.byId(entry.variant());
        String name = variant != null ? variant.displayName : entry.variant();
        player.sendMessage(Text.literal("Teleportado para " + name + " em "
            + entry.x() + ", " + entry.y() + ", " + entry.z()).formatted(Formatting.LIGHT_PURPLE), false);
        return 1;
    }

    public static int generateNearCommand(ServerPlayerEntity player, Variant requested) {
        ServerWorld world = player.getServerWorld();
        Direction facing = player.getHorizontalFacing();
        BlockPos target = player.getBlockPos().offset(facing, 14);
        int surfaceY = world.getTopY(Heightmap.Type.WORLD_SURFACE, target.getX(), target.getZ());
        BlockPos origin = new BlockPos(target.getX(), surfaceY, target.getZ());
        Variant variant = requested != null ? requested : Variant.values()[world.getRandom().nextInt(Variant.values().length)];
        BlockPos placed = placeVariant(world, origin, world.getRandom(), variant);
        if (placed == null) {
            player.sendMessage(Text.literal("Não foi possível gerar a estrutura nessa altura.").formatted(Formatting.RED), false);
            return 0;
        }
        state(world).add(placed, variant.id);
        player.sendMessage(formatEntry("Estrutura gerada",
            new CursedStructureIndex.Entry(placed.getX(), placed.getY(), placed.getZ(), variant.id),
            player.getBlockPos()), false);
        return 1;
    }

    private static Text formatEntry(String prefix, CursedStructureIndex.Entry entry, BlockPos from) {
        Variant variant = Variant.byId(entry.variant());
        String name = variant != null ? variant.displayName : entry.variant();
        int dist = (int) Math.round(Math.sqrt(entry.squaredDistanceTo(from.getX(), from.getY(), from.getZ())));
        int tx = entry.x() + 4;
        int ty = entry.y() + 1;
        int tz = entry.z() + 4;
        String tpCmd = "/tp @s " + tx + " " + ty + " " + tz;

        MutableText line = Text.literal(prefix + ": ").formatted(Formatting.GRAY)
            .append(Text.literal(name).formatted(Formatting.DARK_RED))
            .append(Text.literal(" (" + entry.x() + ", " + entry.y() + ", " + entry.z()
                + ", ~" + dist + "m) ").formatted(Formatting.WHITE));

        MutableText tpButton = Text.literal("[Teleportar]").styled(style -> style
            .withColor(Formatting.AQUA)
            .withBold(true)
            .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, tpCmd))
            .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Text.literal("Clique para ir até a estrutura"))));

        return line.append(tpButton);
    }

    private static final class CursedStructureFeature extends Feature<DefaultFeatureConfig> {
        CursedStructureFeature() {
            super(DefaultFeatureConfig.CODEC);
        }

        @Override
        public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
            StructureWorldAccess world = context.getWorld();
            Random random = context.getRandom();
            BlockPos origin = context.getOrigin();
            Variant variant = Variant.values()[random.nextInt(Variant.values().length)];
            BlockPos placed = placeVariant(world, origin, random, variant);
            if (placed == null) return false;
            ServerWorld serverWorld = world.toServerWorld();
            if (serverWorld != null) {
                PENDING.add(new PendingRecord(serverWorld.getRegistryKey(), placed.toImmutable(), variant.id));
            }
            return true;
        }
    }

    private static BlockPos placeVariant(StructureWorldAccess world, BlockPos surfaceOrigin, Random random, Variant variant) {
        if (surfaceOrigin.getY() <= world.getBottomY() + 10 || surfaceOrigin.getY() + 34 >= world.getTopY()) {
            return null;
        }
        return switch (variant) {
            case CASA_INVERTIDA -> buildUpsideDownHouse(world, surfaceOrigin.up(16 + random.nextInt(10)));
            case RUINA_NETHER -> buildNetherRuin(world, surfaceOrigin, random);
            case CASA_CORTADA -> buildSlicedHouse(world, surfaceOrigin.down(1));
            case TORRE_IMPOSSIVEL -> buildImpossibleTower(world, surfaceOrigin, 12 + random.nextInt(7));
            case MONUMENTO_PERDIDO -> buildMisplacedMonument(world, surfaceOrigin.up(random.nextBoolean() ? 0 : 5 + random.nextInt(5)));
            case QUARTO_DO_MIGUEL -> buildMiguelRoom(world, surfaceOrigin.up(2 + random.nextInt(5)));
        };
    }

    /** Floating upside-down villager-style house in the sky with dangling chains and Miguel's mark. */
    private static BlockPos buildUpsideDownHouse(StructureWorldAccess world, BlockPos base) {
        // Inverted gable roof pointing downward at y = 0..1
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                if (Math.abs(x) == 3 || Math.abs(z) == 3) {
                    set(world, base.add(x, 1, z), stair(Blocks.OAK_STAIRS, x, z, BlockHalf.TOP));
                }
            }
        }
        fill(world, base, -2, 1, -2, 2, 1, 2, Blocks.OAK_PLANKS.getDefaultState());
        // Walls (y = 2..4) and ceiling/floor at y = 5
        hollowBox(world, base, -2, 2, -2, 2, 5, 2, Blocks.COBBLESTONE.getDefaultState(), Blocks.AIR.getDefaultState());
        fill(world, base, -2, 5, -2, 2, 5, 2, Blocks.OAK_PLANKS.getDefaultState());
        // Windows & upside-down cursed core
        set(world, base.add(0, 3, -2), Blocks.GLASS_PANE.getDefaultState());
        set(world, base.add(0, 3, 2), Blocks.GLASS_PANE.getDefaultState());
        set(world, base.add(-2, 3, 0), Blocks.GLASS_PANE.getDefaultState());
        set(world, base.add(2, 3, 0), Blocks.AIR.getDefaultState());
        set(world, base.add(2, 4, 0), Blocks.AIR.getDefaultState());
        set(world, base.add(0, 4, 0), Totems.POOP_BLOCK.getDefaultState());
        set(world, base.add(0, 2, 0), MiguelEquipment.BLOCK.getDefaultState());
        set(world, base.add(-1, 2, -1), Blocks.COBWEB.getDefaultState());
        set(world, base.add(1, 4, 1), Blocks.REDSTONE_TORCH.getDefaultState());
        // Dangling chains underneath
        for (int i = 0; i < 3; i++) {
            set(world, base.add(-2, -i, -2), Blocks.CHAIN.getDefaultState());
            set(world, base.add(2, -i, 2), Blocks.CHAIN.getDefaultState());
        }
        return base;
    }

    /** Chunk of Nether fortress/shrine ripped into the Overworld. */
    private static BlockPos buildNetherRuin(StructureWorldAccess world, BlockPos base, Random random) {
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                if (x * x + z * z <= 11) {
                    Block floor = random.nextInt(4) == 0 ? Blocks.SOUL_SAND
                        : (random.nextInt(5) == 0 ? Blocks.MAGMA_BLOCK : Blocks.NETHERRACK);
                    set(world, base.add(x, -1, z), floor.getDefaultState());
                }
            }
        }
        // Broken Nether brick pillars + crying obsidian frame
        for (int y = 0; y < 4; y++) {
            set(world, base.add(-2, y, -2), Blocks.NETHER_BRICKS.getDefaultState());
            set(world, base.add(2, y, -2), Blocks.NETHER_BRICKS.getDefaultState());
            if (y < 3) {
                set(world, base.add(-2, y, 2), Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.getDefaultState());
                set(world, base.add(2, y, 2), Blocks.CRYING_OBSIDIAN.getDefaultState());
            }
        }
        for (int x = -2; x <= 2; x++) {
            set(world, base.add(x, 4, -2), Blocks.NETHER_BRICK_SLAB.getDefaultState());
        }
        set(world, base.add(0, 0, 0), Totems.POOP_BLOCK.getDefaultState());
        set(world, base.add(0, 1, 0), MiguelEquipment.BLOCK.getDefaultState());
        set(world, base.add(0, 2, 0), Blocks.SOUL_LANTERN.getDefaultState());
        set(world, base.add(-1, 0, 1), Blocks.REDSTONE_TORCH.getDefaultState());
        set(world, base.add(1, 0, -1), Blocks.REDSTONE_TORCH.getDefaultState());
        return base;
    }

    /** Half of a normal Minecraft house jutting out of the ground, cleanly sheared in half. */
    private static BlockPos buildSlicedHouse(StructureWorldAccess world, BlockPos base) {
        // Only x in [-3..0] exists; x > 0 is abruptly sheared away!
        fill(world, base, -3, 0, -3, 0, 0, 3, Blocks.COBBLESTONE.getDefaultState());
        for (int y = 1; y <= 3; y++) {
            for (int z = -3; z <= 3; z++) {
                set(world, base.add(-3, y, z), Blocks.OAK_PLANKS.getDefaultState());
            }
            for (int x = -2; x <= 0; x++) {
                set(world, base.add(x, y, -3), Blocks.OAK_PLANKS.getDefaultState());
                set(world, base.add(x, y, 3), Blocks.OAK_PLANKS.getDefaultState());
                for (int z = -2; z <= 2; z++) {
                    set(world, base.add(x, y, z), Blocks.AIR.getDefaultState());
                }
            }
        }
        // Half roof
        fill(world, base, -3, 4, -3, 0, 4, 3, Blocks.SPRUCE_PLANKS.getDefaultState());
        fill(world, base, -2, 5, -2, 0, 5, 2, Blocks.SPRUCE_PLANKS.getDefaultState());
        // Exposed interior details
        set(world, base.add(-3, 2, 0), Blocks.GLASS_PANE.getDefaultState());
        set(world, base.add(-2, 1, -2), Blocks.CRAFTING_TABLE.getDefaultState());
        set(world, base.add(-2, 1, -1), Blocks.FURNACE.getDefaultState());
        set(world, base.add(-1, 1, 2), Blocks.RED_BED.getDefaultState().with(BedBlock.FACING, Direction.WEST).with(BedBlock.PART, BedPart.FOOT));
        set(world, base.add(-2, 1, 2), Blocks.RED_BED.getDefaultState().with(BedBlock.FACING, Direction.WEST).with(BedBlock.PART, BedPart.HEAD));
        set(world, base.add(-1, 1, 0), Totems.POOP_BLOCK.getDefaultState());
        set(world, base.add(-1, 2, 0), Blocks.REDSTONE_TORCH.getDefaultState());
        set(world, base.add(0, 3, 1), Blocks.COBWEB.getDefaultState());
        return base;
    }

    /** Tall narrow pillar with an impossible doorway at the top opening to nothing. */
    private static BlockPos buildImpossibleTower(StructureWorldAccess world, BlockPos base, int height) {
        fill(world, base, -1, 0, -1, 1, 0, 1, Blocks.POLISHED_BLACKSTONE.getDefaultState());
        for (int y = 1; y < height; y++) {
            BlockState block = (y % 4 == 0) ? Totems.POOP_BLOCK.getDefaultState()
                : (y % 2 == 0 ? Blocks.COBBLESTONE.getDefaultState() : Blocks.POLISHED_BLACKSTONE.getDefaultState());
            set(world, base.add(0, y, 0), block);
        }
        // Top platform with lone door opening into the void
        fill(world, base, -1, height, -1, 1, height, 1, Blocks.POLISHED_BLACKSTONE.getDefaultState());
        set(world, base.add(0, height, 0), MiguelEquipment.BLOCK.getDefaultState());
        set(world, base.add(0, height + 1, 0), Blocks.IRON_DOOR.getDefaultState().with(DoorBlock.FACING, Direction.SOUTH).with(DoorBlock.HALF, DoubleBlockHalf.LOWER));
        set(world, base.add(0, height + 2, 0), Blocks.IRON_DOOR.getDefaultState().with(DoorBlock.FACING, Direction.SOUTH).with(DoorBlock.HALF, DoubleBlockHalf.UPPER));
        set(world, base.add(0, height + 3, 0), Blocks.SOUL_LANTERN.getDefaultState().with(LanternBlock.HANGING, false));
        for (Direction dir : Direction.Type.HORIZONTAL) {
            set(world, base.add(0, height - 1, 0).offset(dir),
                Blocks.REDSTONE_WALL_TORCH.getDefaultState().with(WallRedstoneTorchBlock.FACING, dir));
        }
        return base;
    }

    /** Ocean monument prismarine cube stranded on dry land or hovering awkwardly. */
    private static BlockPos buildMisplacedMonument(StructureWorldAccess world, BlockPos base) {
        hollowBox(world, base, -2, 0, -2, 2, 4, 2, Blocks.PRISMARINE_BRICKS.getDefaultState(), Blocks.AIR.getDefaultState());
        // Corner dark prismarine pillars & sea lanterns
        for (int y = 0; y <= 4; y++) {
            set(world, base.add(-2, y, -2), Blocks.DARK_PRISMARINE.getDefaultState());
            set(world, base.add(2, y, -2), Blocks.DARK_PRISMARINE.getDefaultState());
            set(world, base.add(-2, y, 2), Blocks.DARK_PRISMARINE.getDefaultState());
            set(world, base.add(2, y, 2), Blocks.DARK_PRISMARINE.getDefaultState());
        }
        set(world, base.add(0, 4, 0), Blocks.SEA_LANTERN.getDefaultState());
        set(world, base.add(0, 2, -2), Blocks.AIR.getDefaultState());
        set(world, base.add(0, 1, -2), Blocks.AIR.getDefaultState());
        set(world, base.add(0, 1, 0), MiguelEquipment.BLOCK.getDefaultState());
        set(world, base.add(0, 2, 0), Totems.POOP_BLOCK.getDefaultState());
        set(world, base.add(0, 3, 0), Blocks.REDSTONE_TORCH.getDefaultState());
        return base;
    }

    /** Eerie enclosed room ("Quarto do Miguel") with bed, jukebox, cobwebs, and redstone torches. */
    private static BlockPos buildMiguelRoom(StructureWorldAccess world, BlockPos base) {
        hollowBox(world, base, -2, 0, -2, 2, 3, 2, Blocks.CRYING_OBSIDIAN.getDefaultState(), Blocks.AIR.getDefaultState());
        fill(world, base, -1, 0, -1, 1, 0, 1, Blocks.OAK_PLANKS.getDefaultState());
        // Single doorway
        set(world, base.add(0, 1, -2), Blocks.AIR.getDefaultState());
        set(world, base.add(0, 2, -2), Blocks.AIR.getDefaultState());
        // Interior
        set(world, base.add(-1, 1, 1), Blocks.JUKEBOX.getDefaultState());
        set(world, base.add(1, 1, 0), Blocks.RED_BED.getDefaultState().with(BedBlock.FACING, Direction.SOUTH).with(BedBlock.PART, BedPart.FOOT));
        set(world, base.add(1, 1, 1), Blocks.RED_BED.getDefaultState().with(BedBlock.FACING, Direction.SOUTH).with(BedBlock.PART, BedPart.HEAD));
        set(world, base.add(-1, 1, -1), Totems.POOP_BLOCK.getDefaultState());
        set(world, base.add(0, 1, 1), MiguelEquipment.BLOCK.getDefaultState());
        set(world, base.add(-1, 2, 1), Blocks.REDSTONE_TORCH.getDefaultState());
        set(world, base.add(1, 2, -1), Blocks.COBWEB.getDefaultState());
        return base;
    }

    private static BlockState stair(Block stairBlock, int x, int z, BlockHalf half) {
        Direction facing = Math.abs(x) >= Math.abs(z)
            ? (x < 0 ? Direction.EAST : Direction.WEST)
            : (z < 0 ? Direction.SOUTH : Direction.NORTH);
        return stairBlock.getDefaultState().with(StairsBlock.FACING, facing).with(StairsBlock.HALF, half);
    }

    private static void hollowBox(StructureWorldAccess world, BlockPos origin,
                                  int x1, int y1, int z1, int x2, int y2, int z2,
                                  BlockState wall, BlockState inside) {
        for (int x = x1; x <= x2; x++) {
            for (int y = y1; y <= y2; y++) {
                for (int z = z1; z <= z2; z++) {
                    boolean border = x == x1 || x == x2 || y == y1 || y == y2 || z == z1 || z == z2;
                    set(world, origin.add(x, y, z), border ? wall : inside);
                }
            }
        }
    }

    private static void fill(StructureWorldAccess world, BlockPos origin,
                             int x1, int y1, int z1, int x2, int y2, int z2, BlockState state) {
        for (int x = x1; x <= x2; x++) {
            for (int y = y1; y <= y2; y++) {
                for (int z = z1; z <= z2; z++) {
                    set(world, origin.add(x, y, z), state);
                }
            }
        }
    }

    private static void set(StructureWorldAccess world, BlockPos pos, BlockState state) {
        if (pos.getY() <= world.getBottomY() || pos.getY() >= world.getTopY()) return;
        BlockState existing = world.getBlockState(pos);
        if (existing.isOf(Blocks.BEDROCK) || existing.getHardness(world, pos) < 0) return;
        if (state.isAir() && existing.isAir()) return;
        world.setBlockState(pos, state, Block.NOTIFY_LISTENERS);
    }
}
