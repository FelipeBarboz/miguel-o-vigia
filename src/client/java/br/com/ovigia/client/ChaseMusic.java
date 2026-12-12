package br.com.ovigia.client;

import br.com.ovigia.ChaseMusicPayload;
import br.com.ovigia.ModItems;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.random.Random;

/** Plays looping chase music when Miguel follows and spots the player. */
public final class ChaseMusic {
    private static PositionedSoundInstance sound;
    private static Object lastWorld;
    private static Object lastPlayer;

    private ChaseMusic() {}

    public static void initialize() {
        ClientPlayNetworking.registerGlobalReceiver(ChaseMusicPayload.ID, (payload, context) ->
            context.client().execute(() -> {
                var client = context.client();
                if (!payload.playing()) {
                    stop(client);
                    return;
                }
                if (client.player == null || !client.player.isAlive()) return;
                if (sound != null && client.getSoundManager().isPlaying(sound)) {
                    lastWorld = client.world;
                    lastPlayer = client.player;
                    return;
                }
                stop(client);
                lastWorld = client.world;
                lastPlayer = client.player;
                sound = new PositionedSoundInstance(
                    ModItems.CHASE_MUSIC.getId(), SoundCategory.RECORDS, 0.75F, 1.0F,
                    Random.create(), true, 0, SoundInstance.AttenuationType.NONE, 0, 0, 0, true);
                client.getSoundManager().play(sound);
            }));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (sound == null) return;
            if (client.player == null || client.world == null || !client.player.isAlive()
                || client.player.isSpectator() || client.world != lastWorld || client.player != lastPlayer) {
                stop(client);
            }
        });

        ResourceManagerHelper.get(ResourceType.CLIENT_RESOURCES).registerReloadListener(new SimpleSynchronousResourceReloadListener() {
            @Override public Identifier getFabricId() { return Identifier.of("ovigia", "chase_music_reload"); }
            @Override public void reload(ResourceManager manager) {
                MinecraftClient.getInstance().execute(() -> stop(MinecraftClient.getInstance()));
            }
        });
    }

    private static void stop(MinecraftClient client) {
        if (sound != null) {
            client.getSoundManager().stop(sound);
            sound = null;
        }
        lastWorld = null;
        lastPlayer = null;
    }
}
