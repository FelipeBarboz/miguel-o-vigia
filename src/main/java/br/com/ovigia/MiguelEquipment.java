package br.com.ovigia;

import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.*;
import net.minecraft.item.*;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.*;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.world.gen.GenerationStep;

public final class MiguelEquipment {
    public static final Item INGOT = item("barra_de_miguel", new Item(new Item.Settings()));
    public static final Block BLOCK = block("bloco_de_miguel", Blocks.IRON_BLOCK);
    public static final Block ORE = block("minerio_de_miguel", Blocks.IRON_ORE);
    public static final Block DEEPSLATE_ORE = block("minerio_de_miguel_de_ardosia", Blocks.DEEPSLATE_IRON_ORE);
    public static final RegistryEntry<ArmorMaterial> MATERIAL = Registry.registerReference(Registries.ARMOR_MATERIAL,
        id("miguel"), new ArmorMaterial(Map.of(ArmorItem.Type.HELMET, 3, ArmorItem.Type.CHESTPLATE, 8,
            ArmorItem.Type.LEGGINGS, 6, ArmorItem.Type.BOOTS, 3, ArmorItem.Type.BODY, 11), 15,
            SoundEvents.ITEM_ARMOR_EQUIP_IRON, () -> Ingredient.ofItems(INGOT),
            List.of(new ArmorMaterial.Layer(Identifier.ofVanilla("iron"))), 2.0F, 0.0F));
    public static final Item HELMET = armor("capacete_de_miguel", ArmorItem.Type.HELMET);
    public static final Item CHESTPLATE = armor("peitoral_de_miguel", ArmorItem.Type.CHESTPLATE);
    public static final Item LEGGINGS = armor("calcas_de_miguel", ArmorItem.Type.LEGGINGS);
    public static final Item BOOTS = armor("botas_de_miguel", ArmorItem.Type.BOOTS);
    private MiguelEquipment() {}
    private static Identifier id(String name) { return Identifier.of("ovigia", name); }
    private static Item item(String name, Item value) { return Registry.register(Registries.ITEM, id(name), value); }
    private static Item armor(String name, ArmorItem.Type type) {
        return item(name, new ArmorItem(MATERIAL, type, new Item.Settings().maxDamage(type.getMaxDamage(33))));
    }
    private static Block block(String name, Block template) {
        Block block = Registry.register(Registries.BLOCK, id(name), new Block(AbstractBlock.Settings.copy(template)));
        item(name, new BlockItem(block, new Item.Settings()));
        return block;
    }
    public static void initialize() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(e -> e.add(INGOT));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.BUILDING_BLOCKS).register(e -> e.add(BLOCK));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.NATURAL).register(e -> { e.add(ORE); e.add(DEEPSLATE_ORE); });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(e -> {
            e.add(HELMET); e.add(CHESTPLATE); e.add(LEGGINGS); e.add(BOOTS);
        });
        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Feature.UNDERGROUND_ORES,
            RegistryKey.of(RegistryKeys.PLACED_FEATURE, id("minerio_de_miguel")));
    }
}
