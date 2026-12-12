package br.com.ovigia;
import java.util.*;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;

public final class HorrorEvents {
    private static final class State {
        final ChatSequence chat = new ChatSequence();
        int message = 45, scare = 100, hallucination = 25, voice = -1;
    }
    private static final Map<UUID, State> STATES = new HashMap<>();
    private static int ticks;
    private HorrorEvents() {}
    public static void tick(MinecraftServer server, EncounterDirector director) {
        if (++ticks % 20 != 0) return;
        var online = new HashSet<UUID>();
        for (var player : server.getPlayerManager().getPlayerList()) {
            online.add(player.getUuid());
            if (!player.isAlive() || player.isCreative() || player.isSpectator() || player.isSleeping()) continue;
            var state = STATES.computeIfAbsent(player.getUuid(), id -> new State());
            if (--state.message <= 0) { message(player); state.message = 45 + player.getRandom().nextInt(31); }
            boolean calm = MusicDirector.nearby(player.getServerWorld(), player.getPos()) != null;
            boolean mainRealm = player.getWorld().getRegistryKey().equals(World.OVERWORLD)
                || player.getWorld().getRegistryKey().equals(MiguelRealm.WORLD);
            if (state.voice < 0) state.voice = 60 + player.getRandom().nextInt(61);
            if (mainRealm && !calm && !director.hasActiveEncounter(player)) {
                if (state.voice > 0) state.voice--;
                if (state.voice == 0 && state.scare > 5
                    && (SanityManager.value(player) > 0 || state.hallucination > 5)
                    && player.getServerWorld().getEntitiesByClass(WatcherEntity.class,
                        player.getBoundingBox().expand(48), entity -> entity.isAlive() && !entity.isRemoved()).isEmpty()) {
                    unseenVoice(player, director);
                    state.voice = 60 + player.getRandom().nextInt(61);
                    state.hallucination = Math.max(state.hallucination, 8);
                }
            }
            if (mainRealm && !calm && --state.scare <= 0) {
                scare(player, director); state.scare = 90 + player.getRandom().nextInt(61);
            }
            if (SanityManager.value(player) == 0 && !calm) {
                if (--state.hallucination <= 0) { hallucinate(player); state.hallucination = 25 + player.getRandom().nextInt(16); }
            } else state.hallucination = 25;
        }
        STATES.keySet().retainAll(online);
    }
    public static void message(ServerPlayerEntity player) {
        var state = STATES.computeIfAbsent(player.getUuid(), id -> new State());
        player.sendMessage(Text.literal("<MIGUEL.EXE> " + state.chat.next()).formatted(Formatting.DARK_RED), false);
    }
    public static void scare(ServerPlayerEntity player, EncounterDirector director) {
        if (!ServerPlayNetworking.canSend(player, HorrorPayload.ID)) return;
        director.frighten(player);
        SanityManager.appearance(player, 12);
        ServerPlayNetworking.send(player, new HorrorPayload(0));
    }
    public static void unseenVoice(ServerPlayerEntity player, EncounterDirector director) {
        director.frighten(player);
        SanityManager.appearance(player, 8);
        player.playSoundToPlayer(ModItems.HUNT_VOICES[2], net.minecraft.sound.SoundCategory.HOSTILE, 0.75F, 1.0F);
    }
    public static void hallucinate(ServerPlayerEntity player) {
        if (ServerPlayNetworking.canSend(player, HorrorPayload.ID)) ServerPlayNetworking.send(player, new HorrorPayload(1));
    }
    public static void clear() { STATES.clear(); ticks = 0; }
}
