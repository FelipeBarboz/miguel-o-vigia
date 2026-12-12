package br.com.ovigia;

import net.minecraft.block.Blocks;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

public final class MiguelRealm {
    public static final RegistryKey<World> WORLD = RegistryKey.of(RegistryKeys.WORLD, Identifier.of("ovigia", "mundo_miguel"));
    private MiguelRealm() {}

    public static boolean enter(ServerPlayerEntity player) {
        ServerWorld destination = player.getServerWorld().getServer().getWorld(WORLD);
        if (destination == null) {
            player.sendMessage(Text.literal("A dimensão do Miguel não foi carregada. Reinicie o mundo com o mod atualizado."), false);
            return false;
        }
        if (!teleport(player, destination, player.getBlockPos())) return false;
        player.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.TitleS2CPacket(Text.literal("BEM-VINDO AO MUNDO MIGUEL")));
        player.sendMessage(Text.literal("Use /miguel voltar para retornar ao ponto inicial do Overworld."), false);
        return true;
    }
    public static boolean leave(ServerPlayerEntity player) {
        if (!player.getWorld().getRegistryKey().equals(WORLD)) return false;
        var overworld = player.getServerWorld().getServer().getOverworld();
        return teleport(player, overworld, overworld.getSpawnPos());
    }
    private static boolean teleport(ServerPlayerEntity player, ServerWorld world, BlockPos requested) {
        BlockPos safe = landing(world, requested);
        if (safe == null) {
            player.sendMessage(Text.literal("Não foi encontrado um ponto seguro de chegada. Tente em outra posição."), false);
            return false;
        }
        player.stopRiding();
        player.teleport(world, safe.getX() + 0.5, safe.getY(), safe.getZ() + 0.5, player.getYaw(), player.getPitch());
        player.setVelocity(0, 0, 0);
        player.fallDistance = 0;
        player.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 100, 4, false, false));
        return true;
    }
    private static BlockPos landing(ServerWorld world, BlockPos requested) {
        int x = net.minecraft.util.math.MathHelper.floor(net.minecraft.util.math.MathHelper.clamp(requested.getX(),
            world.getWorldBorder().getBoundWest() + 8, world.getWorldBorder().getBoundEast() - 8));
        int z = net.minecraft.util.math.MathHelper.floor(net.minecraft.util.math.MathHelper.clamp(requested.getZ(),
            world.getWorldBorder().getBoundNorth() + 8, world.getWorldBorder().getBoundSouth() - 8));
        for (int dx = -8; dx <= 8; dx += 8) for (int dz = -8; dz <= 8; dz += 8) {
            world.getChunk((x + dx) >> 4, (z + dz) >> 4);
            int y = world.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x + dx, z + dz);
            BlockPos pos = new BlockPos(x + dx, y, z + dz);
            var ground = world.getBlockState(pos.down());
            if (world.getWorldBorder().contains(pos) && y + 2 < world.getTopY()
                && ground.isSideSolidFullSquare(world, pos.down(), Direction.UP)
                && ground.getFluidState().isEmpty() && !ground.isOf(Blocks.MAGMA_BLOCK) && !ground.isOf(Blocks.CACTUS)
                && world.getBlockState(pos).isAir() && world.getBlockState(pos.up()).isAir()) return pos;
        }
        // Over oceans, create a small safe landing above the surface instead of teleporting into water.
        int y = world.getTopY(Heightmap.Type.WORLD_SURFACE, x, z) + 3;
        if (y + 2 >= world.getTopY()) return null;
        BlockPos pos = new BlockPos(x, y, z);
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
            BlockPos floor = pos.add(dx, -1, dz);
            if (world.getBlockState(floor).isAir()) world.setBlockState(floor, Blocks.OBSIDIAN.getDefaultState());
        }
        // The surface height leaves the arrival volume above existing terrain.
        return pos;
    }
}
