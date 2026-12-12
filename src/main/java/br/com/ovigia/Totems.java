package br.com.ovigia;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.*;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.feature.*;
import net.minecraft.world.gen.feature.util.FeatureContext;

public final class Totems {
    public static final Block POOP_BLOCK = Registry.register(Registries.BLOCK,
        Identifier.of("ovigia", "bloco_de_merda"),
        new Block(AbstractBlock.Settings.copy(Blocks.PACKED_MUD).strength(1.0F)));
    private static final Block FRAME = Blocks.POLISHED_BLACKSTONE;
    private Totems() {}

    public static void initialize() {
        Item blockItem = Registry.register(Registries.ITEM, Identifier.of("ovigia", "bloco_de_merda"),
            new BlockItem(POOP_BLOCK, new Item.Settings()));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.BUILDING_BLOCKS).register(entries -> entries.add(blockItem));
        Registry.register(Registries.FEATURE, Identifier.of("ovigia", "totem"), new TotemFeature());
        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Feature.SURFACE_STRUCTURES,
            RegistryKey.of(RegistryKeys.PLACED_FEATURE, Identifier.of("ovigia", "totem")));
    }

    /** Core at the low crossbar: one block below, three above, and one on each side. */
    public static boolean isTotem(WorldAccess world, BlockPos core) {
        if (!world.getBlockState(core).isOf(POOP_BLOCK)) return false;
        if (!world.getBlockState(core.down()).isOf(FRAME)) return false;
        for (int y = 1; y <= 3; y++) if (!world.getBlockState(core.up(y)).isOf(FRAME)) return false;
        return (world.getBlockState(core.east()).isOf(FRAME) && world.getBlockState(core.west()).isOf(FRAME))
            || (world.getBlockState(core.north()).isOf(FRAME) && world.getBlockState(core.south()).isOf(FRAME));
    }

    private static final class TotemFeature extends Feature<DefaultFeatureConfig> {
        TotemFeature() { super(DefaultFeatureConfig.CODEC); }
        @Override public boolean generate(FeatureContext<DefaultFeatureConfig> context) {
            var world = context.getWorld();
            BlockPos bottom = context.getOrigin();
            Direction side = context.getRandom().nextBoolean() ? Direction.EAST : Direction.SOUTH;
            if (bottom.getY() + 5 >= world.getTopY()) return false;
            var ground = world.getBlockState(bottom.down());
            if (!ground.isSideSolidFullSquare(world, bottom.down(), Direction.UP)
                || ground.isIn(BlockTags.LEAVES) || ground.isIn(BlockTags.LOGS)
                || !ground.getFluidState().isEmpty()) return false;
            // Validate the entire small footprint before writing anything. Never replace terrain/buildings.
            for (int y = 0; y < 5; y++) for (int d = -1; d <= 1; d++) {
                BlockPos p = bottom.up(y).offset(side, d);
                if (!world.getBlockState(p).isAir()) return false;
            }
            for (int y = 0; y < 5; y++)
                world.setBlockState(bottom.up(y), (y == 1 ? POOP_BLOCK : FRAME).getDefaultState(), Block.NOTIFY_LISTENERS);
            world.setBlockState(bottom.up().offset(side), FRAME.getDefaultState(), Block.NOTIFY_LISTENERS);
            world.setBlockState(bottom.up().offset(side.getOpposite()), FRAME.getDefaultState(), Block.NOTIFY_LISTENERS);
            return true;
        }
    }
}
