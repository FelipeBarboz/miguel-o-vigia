package br.com.ovigia;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

public final class SanityManager {
    public static final int FOOD_RECOVERY = 25;
    private static int ticks;
    private SanityManager() {}
    public static void initialize() {
        net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> send(newPlayer));
        net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> send(handler.player));
    }
    private static SanitySave save(ServerPlayerEntity player) {
        return player.getServerWorld().getServer().getOverworld().getPersistentStateManager()
            .getOrCreate(SanitySave.TYPE, "ovigia_sanity");
    }
    public static void appearance(ServerPlayerEntity player, int amount) {
        if (!player.isAlive() || player.isCreative() || player.isSpectator()) return;
        var save = save(player);
        save.player(player.getUuid()).lose(amount);
        save.markDirty(); send(player);
    }
    /** Only called when the designated food finishes being eaten on the server. */
    public static void healFromFood(ServerPlayerEntity player) {
        var save = save(player);
        save.player(player.getUuid()).recover(FOOD_RECOVERY);
        save.markDirty(); send(player);
    }
    private static void send(ServerPlayerEntity player) {
        if (ServerPlayNetworking.canSend(player, SanityPayload.ID))
            ServerPlayNetworking.send(player, new SanityPayload(value(player)));
    }
    public static int value(ServerPlayerEntity player) { return save(player).player(player.getUuid()).value(); }
    public static void tick(MinecraftServer server) {
        if (++ticks % 20 != 0) return;
        for (var player : server.getPlayerManager().getPlayerList()) send(player);
    }
    public static void clear() { ticks = 0; }
}
