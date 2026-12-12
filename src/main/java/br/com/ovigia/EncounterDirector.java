package br.com.ovigia;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.LightType;
import net.minecraft.world.World;

/** One independent encounter per eligible player; no chunk loading or world modification. */
public final class EncounterDirector {
    private static final class Session {
        final EncounterProgress progress = new EncounterProgress();
        final ServerWorld world;
        Vec3d lastPosition;
        Vec3d direction = Vec3d.ZERO;
        WatcherEntity active;
        int retry;
        int totemCooldown;
        int abductionDelay = -1;
        BlockPos lastTotem;
        Session(ServerPlayerEntity p) { world = p.getServerWorld(); lastPosition = p.getPos(); }
    }
    private final Map<UUID, Session> sessions = new HashMap<>();
    private final Map<UUID, HuntVoiceSequence> huntVoices = new HashMap<>();
    private int ticks;

    public void tick(MinecraftServer server) {
        if (++ticks % 20 != 0) return;
        var connected = new HashSet<UUID>();
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            connected.add(player.getUuid());
            if (!eligible(player)) {
                var existing = sessions.get(player.getUuid());
                if (!player.isAlive() || player.isCreative() || player.isSpectator()
                    || !player.getWorld().getRegistryKey().equals(MiguelRealm.WORLD)
                    || (existing != null && existing.world != player.getServerWorld())) remove(player.getUuid());
                continue;
            }
            var session = sessions.get(player.getUuid());
            if (session != null && session.world != player.getServerWorld()) {
                remove(player.getUuid()); session = null;
            }
            if (session == null) {
                session = new Session(player);
                sessions.put(player.getUuid(), session);
            }
            if (session.abductionDelay >= 0 && MusicDirector.nearby(player.getServerWorld(), player.getPos()) == null) {
                if (--session.abductionDelay <= 0) {
                    if (MiguelRealm.enter(player)) { remove(player.getUuid()); continue; }
                    session.abductionDelay = 10;
                }
            }
            if (session.totemCooldown > 0) session.totemCooldown--;
            if (session.lastTotem != null && player.squaredDistanceTo(Vec3d.ofCenter(session.lastTotem)) > 49)
                session.lastTotem = null;
            Vec3d delta = player.getPos().subtract(session.lastPosition);
            session.lastPosition = player.getPos();
            // Ignore teleports when estimating the route. Smooth real movement over several samples.
            if (delta.lengthSquared() < 256 && delta.horizontalLengthSquared() > 0.01)
                session.direction = session.direction.multiply(0.65).add(delta.multiply(0.35));
            if (session.active != null) {
                if (session.active.isRemoved() || !session.active.isAlive()) {
                    if (!session.active.isApparition()) session.progress.rest();
                    session.active = null;
                } else continue;
            }
            if (MusicDirector.nearby(player.getServerWorld(), player.getPos()) != null) continue;
            if (session.totemCooldown == 0 && session.lastTotem == null) {
                BlockPos core = nearbyTotem(player);
                if (core != null) {
                    if (spawn(player, session, true, true)) {
                        session.progress.provokedByTotem();
                        session.lastTotem = core;
                        session.totemCooldown = 60;
                        continue;
                    }
                    session.totemCooldown = 5;
                }
            }
            boolean exposed = exposed(player);
            session.progress.tick(exposed, Math.min(16, delta.length()), player.isSprinting());
            if (session.retry > 0) { session.retry--; continue; }
            if (!exposed) continue;
            if (session.progress.wantsHunt()) {
                if (!spawn(player, session, false)) session.retry = 5;
            } else if (session.progress.wantsApparition()) {
                if (spawn(player, session, true)) session.progress.appeared();
                else session.retry = 5;
            }
        }
        for (UUID id : new HashSet<>(sessions.keySet())) if (!connected.contains(id)) remove(id);
        huntVoices.keySet().retainAll(connected);
    }
    private static boolean eligible(ServerPlayerEntity p) {
        return p.isAlive() && !p.isCreative() && !p.isSpectator() && !p.isSleeping()
            && p.getWorld().getRegistryKey().equals(World.OVERWORLD)
            && p.getWorld().getDifficulty() != Difficulty.PEACEFUL;
    }
    private static boolean exposed(ServerPlayerEntity p) {
        return (p.getWorld().isNight() || !p.getWorld().isSkyVisible(p.getBlockPos()))
            && p.getWorld().getLightLevel(LightType.BLOCK, p.getBlockPos()) <= 7;
    }
    private static BlockPos nearbyTotem(ServerPlayerEntity player) {
        var world = player.getServerWorld();
        BlockPos center = player.getBlockPos();
        for (BlockPos candidate : BlockPos.iterate(center.add(-4, -3, -4), center.add(4, 3, 4))) {
            if (player.squaredDistanceTo(Vec3d.ofCenter(candidate)) > 16) continue;
            // Include the complete pattern in the loaded-chunk check; never load adjacent chunks.
            if (!world.isChunkLoaded(candidate.add(-1, 0, -1))
                || !world.isChunkLoaded(candidate.add(1, 0, 1))
                || !world.isChunkLoaded(candidate.add(-1, 0, 1))
                || !world.isChunkLoaded(candidate.add(1, 0, -1))) continue;
            if (Totems.isTotem(world, candidate)) return candidate.toImmutable();
        }
        return null;
    }
    private boolean spawn(ServerPlayerEntity p, Session session, boolean scare) {
        return spawn(p, session, scare, false);
    }
    private boolean spawn(ServerPlayerEntity p, Session session, boolean scare, boolean totem) {
        var world = p.getServerWorld();
        var entity = OVigia.WATCHER.create(world);
        if (entity == null) return false;
        Vec3d heading = session.direction.horizontalLengthSquared() > 0.01
            ? session.direction.normalize() : p.getRotationVec(1);
        double baseAngle = Math.atan2(heading.z, heading.x);
        for (int attempt = 0; attempt < 40; attempt++) {
            // Apparitions anticipate the observed route; attacks come from the rear/flanks.
            double angle = baseAngle + (scare ? 0 : Math.PI)
                + (world.random.nextDouble() - 0.5) * 2.4;
            double radius = totem ? 8 + world.random.nextInt(5) : scare ? 14 + world.random.nextInt(9) : 10 + world.random.nextInt(7);
            int x = (int)Math.floor(p.getX() + Math.cos(angle) * radius);
            int z = (int)Math.floor(p.getZ() + Math.sin(angle) * radius);
            for (int dy = 5; dy >= -6; dy--) {
                BlockPos pos = new BlockPos(x, p.getBlockY() + dy, z);
                if (!world.isChunkLoaded(pos) || !world.getWorldBorder().contains(pos)
                    || pos.getY() < world.getBottomY() + 1 || pos.getY() + 3 >= world.getTopY()
                    || !world.getBlockState(pos.down()).isSideSolidFullSquare(world, pos.down(), net.minecraft.util.math.Direction.UP)) continue;
                entity.refreshPositionAndAngles(x + 0.5, pos.getY(), z + 0.5, p.getYaw() + 180, 0);
                if (!world.isSpaceEmpty(entity) || world.containsFluid(entity.getBoundingBox())
                    || !p.canSee(entity)) continue;
                entity.prepare(p, scare);
                if (!world.spawnEntity(entity)) return false;
                SanityManager.appearance(p, 8);
                session.progress.manifested();
                entity.setPower(session.progress.power());
                if (session.progress.atLimit()) {
                    session.abductionDelay = 5;
                    p.sendMessage(net.minecraft.text.Text.literal("MIGUEL.EXE atingiu o limite. A realidade vai se romper...")
                        .formatted(net.minecraft.util.Formatting.DARK_RED), true);
                }
                session.active = entity;
                p.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.TitleFadeS2CPacket(5, 40, 15));
                p.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.TitleS2CPacket(
                    net.minecraft.text.Text.translatable("message.ovigia.arrival")
                        .formatted(net.minecraft.util.Formatting.RED, net.minecraft.util.Formatting.BOLD)));
                if (scare) {
                    p.playSoundToPlayer(SoundEvents.AMBIENT_CAVE.value(), net.minecraft.sound.SoundCategory.HOSTILE, 0.55F, 0.65F);
                } else {
                    int voice = huntVoices.computeIfAbsent(p.getUuid(), id -> new HuntVoiceSequence()).next();
                    // Forced rapid hunts must not overlap the previous hunt's voice.
                    for (var sound : ModItems.HUNT_VOICES)
                        p.networkHandler.sendPacket(new net.minecraft.network.packet.s2c.play.StopSoundS2CPacket(
                            sound.getId(), net.minecraft.sound.SoundCategory.HOSTILE));
                    p.playSoundToPlayer(ModItems.HUNT_VOICES[voice], net.minecraft.sound.SoundCategory.HOSTILE, 0.85F, 1.0F);
                }
                if (!scare) p.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 60, 0, false, false));
                return true;
            }
        }
        entity.discard();
        return false;
    }
    public void musicStopped(ServerPlayerEntity player) {
        var session = sessions.get(player.getUuid());
        if (session == null || session.world != player.getServerWorld()) {
            remove(player.getUuid());
            session = new Session(player);
            sessions.put(player.getUuid(), session);
        }
        if (session.active != null) { session.active.vanish(); session.active = null; }
        session.progress.musicStopped();
        player.sendMessage(net.minecraft.text.Text.translatable("message.ovigia.music_stopped")
            .formatted(net.minecraft.util.Formatting.DARK_RED), true);
    }
    public boolean hasActiveEncounter(ServerPlayerEntity player) {
        var session = sessions.get(player.getUuid());
        return session != null && session.world == player.getServerWorld() && session.active != null
            && session.active.isAlive() && !session.active.isRemoved();
    }
    public void frighten(ServerPlayerEntity player) {
        var session = sessions.get(player.getUuid());
        if (session == null || session.world != player.getServerWorld()) {
            remove(player.getUuid()); session = new Session(player); sessions.put(player.getUuid(), session);
        }
        session.progress.frighten();
    }
    public String command(ServerPlayerEntity player, String command) {
        if (command.equals("voz")) { HorrorEvents.unseenVoice(player, this); return "Voz sem aparição: +45 tensão e -8 sanidade em Sobrevivência."; }
        if (command.equals("mensagem")) { HorrorEvents.message(player); return "Mensagem enviada."; }
        if (command.equals("susto")) { HorrorEvents.scare(player, this); return "Susto iniciado: +45 tensão e -12 sanidade em Sobrevivência."; }
        if (command.equals("alucinacao")) { HorrorEvents.hallucinate(player); return "Alucinação visual iniciada, sem dano."; }
        if (command.equals("sanidade")) return "Sanidade: " + SanityManager.value(player) + "/100";
        if (command.equals("sujeira")) {
            net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player, StainPayload.INSTANCE);
            return "Efeito de sujeira ativado por oito segundos.";
        }
        if (command.equals("dimensao")) {
            if (MiguelRealm.enter(player)) { remove(player.getUuid()); return "Você entrou no Mundo Miguel."; }
            return "Não foi possível entrar na dimensão.";
        }
        if (command.equals("parar")) { remove(player.getUuid()); return "Encontro encerrado. A preparação reiniciará após 60 segundos."; }
        var session = sessions.get(player.getUuid());
        if (command.equals("status")) return session == null ? "Nenhum encontro em andamento."
            : "Tensão: " + session.progress.tension() + "/150 | Aparições: " + session.progress.apparitions()
                + "/3 | Poder: " + session.progress.power() + "/6 | Descanso: " + session.progress.cooldown() + " s | Criatura: "
                + (session.active == null ? "ausente" : session.active.isApparition() ? "aparição" : "caçada");
        if (MusicDirector.nearby(player.getServerWorld(), player.getPos()) != null) return "A música está acalmando MIGUEL.EXE. Retire o disco antes de forçar uma caçada.";
        if (!eligible(player)) return "Use Sobrevivência ou Aventura, no Mundo Superior, fora do Pacífico e sem dormir.";
        if (session == null || session.world != player.getServerWorld()) {
            remove(player.getUuid());
            session = new Session(player);
            sessions.put(player.getUuid(), session);
        }
        if (session.active != null) { session.active.vanish(); session.active = null; }
        return spawn(player, session, command.equals("aparicao")) ? "Evento iniciado: " + command + "."
            : "Não foi encontrado chão livre e visível nas proximidades. Tente em um local mais aberto.";
    }
    private void remove(UUID id) {
        var session = sessions.remove(id);
        if (session != null && session.active != null) session.active.vanish();
    }
    public void clear() {
        huntVoices.clear();
        for (UUID id : new HashSet<>(sessions.keySet())) remove(id);
        ticks = 0;
    }
}
