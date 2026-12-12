package br.com.ovigia;

import java.util.*;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerBlockEntityEvents;
import net.minecraft.block.entity.JukeboxBlockEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;

/** Tracks loaded jukeboxes through lifecycle events, never scanning or loading chunks. */
public final class MusicDirector {
    private static final Set<JukeboxBlockEntity> LOADED = new HashSet<>();
    private static final Map<JukeboxBlockEntity, Concert> CONCERTS = new HashMap<>();
    private static final class Concert {
        final Set<UUID> listeners = new HashSet<>();
        final Set<WatcherEntity> creatures = new HashSet<>();
        int retry;
    }
    private MusicDirector() {}
    public static void initialize() {
        ServerBlockEntityEvents.BLOCK_ENTITY_LOAD.register((entity, world) -> {
            if (entity instanceof JukeboxBlockEntity jukebox) LOADED.add(jukebox);
        });
        ServerBlockEntityEvents.BLOCK_ENTITY_UNLOAD.register((entity, world) -> {
            if (entity instanceof JukeboxBlockEntity jukebox) LOADED.remove(jukebox);
        });
    }
    private static boolean playing(JukeboxBlockEntity box) {
        return LOADED.contains(box) && !box.isRemoved() && box.getStack().isOf(ModItems.DISC)
            && box.getManager().isPlaying();
    }
    public static boolean playingAt(ServerWorld world, BlockPos pos) {
        return world.isChunkLoaded(pos) && world.getBlockEntity(pos) instanceof JukeboxBlockEntity box && playing(box);
    }
    public static BlockPos nearby(ServerWorld world, Vec3d pos) {
        BlockPos closest = null;
        double distance = 24 * 24;
        for (var box : LOADED) {
            if (box.getWorld() != world || !playing(box)) continue;
            double candidate = pos.squaredDistanceTo(Vec3d.ofCenter(box.getPos()));
            if (candidate <= distance) { distance = candidate; closest = box.getPos(); }
        }
        return closest;
    }
    private static boolean eligible(ServerPlayerEntity p) {
        return p.isAlive() && !p.isCreative() && !p.isSpectator() && !p.isSleeping()
            && p.getWorld().getDifficulty() != Difficulty.PEACEFUL
            && p.getWorld().getRegistryKey().equals(net.minecraft.world.World.OVERWORLD);
    }
    public static void tick(MinecraftServer server, EncounterDirector director) {
        for (var entry : new ArrayList<>(CONCERTS.entrySet())) {
            if (playing(entry.getKey())) continue;
            Concert concert = CONCERTS.remove(entry.getKey());
            for (WatcherEntity creature : concert.creatures) creature.vanish();
            for (UUID id : concert.listeners) {
                var player = server.getPlayerManager().getPlayer(id);
                if (player != null && eligible(player) && player.getWorld() == entry.getKey().getWorld())
                    director.musicStopped(player);
            }
        }
        for (var box : LOADED) {
            if (!playing(box) || !(box.getWorld() instanceof ServerWorld world)) continue;
            var concert = CONCERTS.computeIfAbsent(box, key -> new Concert());
            boolean audience = false;
            for (var player : world.getPlayers()) {
                if (eligible(player) && player.squaredDistanceTo(Vec3d.ofCenter(box.getPos())) <= 24 * 24) {
                    concert.listeners.add(player.getUuid()); audience = true;
                }
            }
            // Any existing watcher in range is pacified, including an ongoing hunt.
            for (var creature : world.getEntitiesByClass(WatcherEntity.class, new Box(box.getPos()).expand(24),
                    entity -> entity.isAlive() && !entity.isObserver() && entity.squaredDistanceTo(Vec3d.ofCenter(box.getPos())) <= 24 * 24)) {
                if (!creature.isListening() || creature.listensTo(box.getPos())) {
                    creature.listen(box.getPos()); concert.creatures.add(creature);
                }
            }
            concert.creatures.removeIf(entity -> entity.isRemoved() || !entity.isAlive());
            if (concert.retry > 0) concert.retry--;
            if (audience && concert.creatures.isEmpty() && concert.retry == 0) {
                var entity = spawn(world, box.getPos());
                if (entity != null) concert.creatures.add(entity);
                concert.retry = 100;
            }
        }
    }
    private static WatcherEntity spawn(ServerWorld world, BlockPos center) {
        var entity = OVigia.WATCHER.create(world);
        if (entity == null) return null;
        for (int attempt = 0; attempt < 32; attempt++) {
            double angle = world.random.nextDouble() * Math.PI * 2;
            double radius = 8 + world.random.nextInt(5);
            int x = center.getX() + (int)Math.round(Math.cos(angle) * radius);
            int z = center.getZ() + (int)Math.round(Math.sin(angle) * radius);
            for (int dy = 4; dy >= -5; dy--) {
                BlockPos pos = new BlockPos(x, center.getY() + dy, z);
                if (!world.isChunkLoaded(pos) || !world.getWorldBorder().contains(pos)
                    || pos.getY() < world.getBottomY() + 1 || pos.getY() + 3 >= world.getTopY()
                    || !world.getBlockState(pos.down()).isSideSolidFullSquare(world, pos.down(), net.minecraft.util.math.Direction.UP)) continue;
                entity.refreshPositionAndAngles(x + 0.5, pos.getY(), z + 0.5, 0, 0);
                if (!world.isSpaceEmpty(entity) || world.containsFluid(entity.getBoundingBox())) continue;
                entity.listen(center);
                if (world.spawnEntity(entity)) return entity;
                entity.discard(); return null;
            }
        }
        entity.discard(); return null;
    }
    public static void clear() {
        for (var concert : CONCERTS.values()) for (var creature : concert.creatures) creature.discard();
        CONCERTS.clear(); LOADED.clear();
    }
}
