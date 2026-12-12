package br.com.ovigia;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.command.CommandManager;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public final class OVigia implements ModInitializer {
    public static final EntityType<WatcherEntity> WATCHER = Registry.register(Registries.ENTITY_TYPE,
        Identifier.of("ovigia", "vigia"), EntityType.Builder.create(WatcherEntity::new, SpawnGroup.MONSTER)
            .dimensions(0.6F, 2.7F).maxTrackingRange(8).trackingTickInterval(2)
            .disableSaving().disableSummon().build("ovigia:vigia"));
    private final EncounterDirector director = new EncounterDirector();

    @Override public void onInitialize() {
        net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.playS2C().register(StainPayload.ID, StainPayload.CODEC);
        net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.playS2C().register(SanityPayload.ID, SanityPayload.CODEC);
        net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.playS2C().register(HorrorPayload.ID, HorrorPayload.CODEC);
        net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.playS2C().register(ChaseMusicPayload.ID, ChaseMusicPayload.CODEC);
        net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.playS2C().register(StructureMusicPayload.ID, StructureMusicPayload.CODEC);
        ModItems.initialize();
        MiguelEquipment.initialize();
        if (Boolean.getBoolean("ovigia.validateEquipmentData")) EquipmentDataValidation.validate();
        Totems.initialize();
        CursedStructures.initialize();
        MusicDirector.initialize();
        SanityManager.initialize();
        if (Boolean.getBoolean("ovigia.validateRealmData")) RealmDataValidation.validate();
        if (Boolean.getBoolean("ovigia.validateSanityPersistence")) SanitySaveValidation.validate();
        FabricDefaultAttributeRegistry.register(WATCHER, WatcherEntity.attributes());
        ServerTickEvents.END_SERVER_TICK.register(server -> { MusicDirector.tick(server, director); director.tick(server); RealmObservers.tick(server); SanityManager.tick(server); HorrorEvents.tick(server, director); CursedStructures.flush(server); CursedStructures.tickMusic(server); });
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> { director.clear(); MusicDirector.clear(); RealmObservers.clear(); SanityManager.clear(); HorrorEvents.clear(); CursedStructures.clearPending(); });
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            var root = CommandManager.literal("vigia").requires(source -> source.hasPermissionLevel(2));
            for (String mode : new String[]{"aparicao", "cacada", "parar", "status", "dimensao", "sujeira", "sanidade", "mensagem", "susto", "alucinacao", "voz"}) {
                root.then(CommandManager.literal(mode).executes(context -> {
                    var player = context.getSource().getPlayerOrThrow();
                    String result = director.command(player, mode);
                    context.getSource().sendFeedback(() -> Text.literal(result), false);
                    return 1;
                }));
            }
            var gerarNode = CommandManager.literal("gerar")
                .executes(context -> CursedStructures.generateNearCommand(context.getSource().getPlayerOrThrow(), null));
            for (var variant : CursedStructures.Variant.values()) {
                gerarNode.then(CommandManager.literal(variant.id)
                    .executes(context -> CursedStructures.generateNearCommand(context.getSource().getPlayerOrThrow(), variant)));
            }
            root.then(CommandManager.literal("estrutura")
                .executes(context -> CursedStructures.findNearestCommand(context.getSource().getPlayerOrThrow()))
                .then(CommandManager.literal("achar")
                    .executes(context -> CursedStructures.findNearestCommand(context.getSource().getPlayerOrThrow())))
                .then(CommandManager.literal("listar")
                    .executes(context -> CursedStructures.listNearestCommand(context.getSource().getPlayerOrThrow())))
                .then(CommandManager.literal("tp")
                    .executes(context -> CursedStructures.teleportNearestCommand(context.getSource().getPlayerOrThrow())))
                .then(gerarNode));
            dispatcher.register(root);
            dispatcher.register(CommandManager.literal("miguel").then(CommandManager.literal("voltar")
                .executes(context -> {
                    boolean returned = MiguelRealm.leave(context.getSource().getPlayerOrThrow());
                    context.getSource().sendFeedback(() -> Text.literal(returned
                        ? "Você voltou ao Overworld." : "Você não está no Mundo Miguel."), false);
                    return returned ? 1 : 0;
                })));
        });
    }
}
