package br.com.ovigia;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class ModItems {
    private ModItems() {}

    public static final net.minecraft.registry.RegistryKey<net.minecraft.block.jukebox.JukeboxSong> SONG =
        net.minecraft.registry.RegistryKey.of(net.minecraft.registry.RegistryKeys.JUKEBOX_SONG, Identifier.of("ovigia", "sp_pais_solteiros"));
    public static final net.minecraft.sound.SoundEvent MUSIC = Registry.register(Registries.SOUND_EVENT,
        Identifier.of("ovigia", "sp_pais_solteiros"), net.minecraft.sound.SoundEvent.of(Identifier.of("ovigia", "sp_pais_solteiros")));
    public static final net.minecraft.sound.SoundEvent DISTORTED_MUSIC = Registry.register(Registries.SOUND_EVENT,
        Identifier.of("ovigia", "miguel_distorcido"), net.minecraft.sound.SoundEvent.of(Identifier.of("ovigia", "miguel_distorcido")));
    public static final net.minecraft.sound.SoundEvent ZERO_SANITY = Registry.register(Registries.SOUND_EVENT,
        Identifier.of("ovigia", "sanidade_zero"), net.minecraft.sound.SoundEvent.of(Identifier.of("ovigia", "sanidade_zero")));
    public static final net.minecraft.sound.SoundEvent CHASE_MUSIC = Registry.register(Registries.SOUND_EVENT,
        Identifier.of("ovigia", "perseguicao_trio"), net.minecraft.sound.SoundEvent.of(Identifier.of("ovigia", "perseguicao_trio")));
    public static final net.minecraft.sound.SoundEvent HILL_MUSIC = Registry.register(Registries.SOUND_EVENT,
        Identifier.of("ovigia", "hill_sonic_exe"), net.minecraft.sound.SoundEvent.of(Identifier.of("ovigia", "hill_sonic_exe")));
    public static final net.minecraft.sound.SoundEvent SCREAM = Registry.register(Registries.SOUND_EVENT,
        Identifier.of("ovigia", "grito_fugi"), net.minecraft.sound.SoundEvent.of(Identifier.of("ovigia", "grito_fugi")));
    public static final net.minecraft.sound.SoundEvent LOW_HEALTH_VOICE = Registry.register(Registries.SOUND_EVENT,
        Identifier.of("ovigia", "eu_so_quero_viver"), net.minecraft.sound.SoundEvent.of(Identifier.of("ovigia", "eu_so_quero_viver")));
    public static final net.minecraft.sound.SoundEvent[] HUNT_VOICES = {
        huntVoice("cacada_1"), huntVoice("cacada_2"), huntVoice("cacada_3")
    };
    private static net.minecraft.sound.SoundEvent huntVoice(String name) {
        var id = Identifier.of("ovigia", name);
        return Registry.register(Registries.SOUND_EVENT, id, net.minecraft.sound.SoundEvent.of(id));
    }
    public static final Item DISC = Registry.register(Registries.ITEM, Identifier.of("ovigia", "disco_sp"),
        new Item(new Item.Settings().maxCount(1).jukeboxPlayable(SONG)));
    public static final Item MICROPHONE = Registry.register(Registries.ITEM, Identifier.of("ovigia", "microfone"),
        new net.minecraft.item.SwordItem(net.minecraft.item.ToolMaterials.IRON,
            new Item.Settings().attributeModifiers(net.minecraft.item.SwordItem.createAttributeModifiers(
                net.minecraft.item.ToolMaterials.IRON, 4, -2.6F))));

    public static final Item PEDACO_DE_MERDA = Registry.register(Registries.ITEM,
        Identifier.of("ovigia", "pedaco_de_merda"),
        new PoopFoodItem(new Item.Settings().food(new FoodComponent.Builder()
            .nutrition(1)
            .saturationModifier(0.0F)
            .alwaysEdible()
            .statusEffect(new StatusEffectInstance(StatusEffects.POISON, 200, 0), 1.0F)
            .build())));

    public static void initialize() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.COMBAT).register(entries -> entries.add(MICROPHONE));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> entries.add(DISC));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FOOD_AND_DRINK)
            .register(entries -> entries.add(PEDACO_DE_MERDA));
    }
}
