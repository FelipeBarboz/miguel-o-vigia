package br.com.ovigia;

import java.util.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

/** Repeating groups of actual passive entities; at most three per player, never forced chunks. */
public final class RealmObservers {
    private static final class Group {
        int wait = 12;
        final List<WatcherEntity> members = new ArrayList<>();
    }
    private static final Map<UUID, Group> GROUPS = new HashMap<>();
    private static int ticks;
    private RealmObservers() {}
    public static void tick(MinecraftServer server) {
        if (++ticks % 20 != 0) return;
        Set<UUID> present = new HashSet<>();
        for (var player : server.getPlayerManager().getPlayerList()) {
            if (!player.isAlive() || player.isSpectator() || !player.getWorld().getRegistryKey().equals(MiguelRealm.WORLD)) continue;
            present.add(player.getUuid());
            var group = GROUPS.computeIfAbsent(player.getUuid(), id -> new Group());
            group.members.removeIf(entity -> entity.isRemoved() || !entity.isAlive());
            if (group.wait > 0) { group.wait--; continue; }
            if (!group.members.isEmpty()) continue;
            var pending = candidates(player);
            if (pending.size() < 2) {
                pending.forEach(WatcherEntity::discard);
                group.wait = 5; continue;
            }
            for (var entity : pending) {
                entity.prepareObserver(player);
                if (player.getServerWorld().spawnEntity(entity)) group.members.add(entity);
                else entity.discard();
            }
            SanityManager.appearance(player, group.members.size() * 6);
            group.wait = 30;
        }
        for (var id : new HashSet<>(GROUPS.keySet())) if (!present.contains(id)) remove(id);
    }
    private static List<WatcherEntity> candidates(ServerPlayerEntity player) {
        var world = player.getServerWorld();
        var result = new ArrayList<WatcherEntity>();
        for (int attempt = 0; attempt < 60 && result.size() < 3; attempt++) {
            double angle = world.random.nextDouble() * Math.PI * 2;
            double radius = 18 + world.random.nextInt(13);
            int x = (int)Math.floor(player.getX() + Math.cos(angle) * radius);
            int z = (int)Math.floor(player.getZ() + Math.sin(angle) * radius);
            for (int dy = 8; dy >= -8; dy--) {
                BlockPos pos = new BlockPos(x, player.getBlockY() + dy, z);
                if (!world.isChunkLoaded(pos) || !world.getWorldBorder().contains(pos)
                    || pos.getY() <= world.getBottomY() || pos.getY() + 3 >= world.getTopY()
                    || !world.getBlockState(pos.down()).isSideSolidFullSquare(world, pos.down(), Direction.UP)) continue;
                var entity = OVigia.WATCHER.create(world);
                if (entity == null) return result;
                entity.refreshPositionAndAngles(x + 0.5, pos.getY(), z + 0.5, 0, 0);
                boolean apart = result.stream().allMatch(other -> other.squaredDistanceTo(entity) >= 64);
                if (apart && world.isSpaceEmpty(entity) && !world.containsFluid(entity.getBoundingBox()) && player.canSee(entity)) {
                    result.add(entity); break;
                }
                entity.discard();
            }
        }
        return result;
    }
    private static void remove(UUID id) {
        var group = GROUPS.remove(id);
        if (group != null) group.members.forEach(WatcherEntity::vanish);
    }
    public static void clear() {
        for (var id : new HashSet<>(GROUPS.keySet())) remove(id);
        ticks = 0;
    }
}
