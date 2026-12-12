package br.com.ovigia;

import java.util.UUID;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;

public final class WatcherEntity extends HostileEntity {
    private UUID victim;
    private final LowHealthVoice lowHealthVoice = new LowHealthVoice();
    private boolean apparition = true;
    private boolean observer;
    private int powerLevel;
    private int remaining = 100;
    private int watchedTicks;
    private net.minecraft.util.math.BlockPos musicPos;
    private boolean chaseMusicStarted;

    public WatcherEntity(EntityType<? extends HostileEntity> type, World world) {
        super(type, world);
        experiencePoints = 0;
    }
    public static DefaultAttributeContainer.Builder attributes() {
        return createHostileAttributes().add(EntityAttributes.GENERIC_MAX_HEALTH, 36)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.50)
            .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 10)
            .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 48);
    }
    @Override protected void initGoals() {
        goalSelector.add(0, new SwimGoal(this));
        goalSelector.add(1, new MeleeAttackGoal(this, 1.15, false) {
            @Override protected boolean isCooledDown() {
                return super.isCooledDown() || (getTarget() instanceof ServerPlayerEntity player
                    && SanityManager.value(player) == 0 && getCooldown() <= 8);
            }
        });
    }
    public void prepare(ServerPlayerEntity player, boolean scare) {
        victim = player.getUuid();
        apparition = scare;
        remaining = scare ? 100 : 600;
        setInvulnerable(scare);
        setSilent(scare);
        if (!scare) setTarget(player);
    }
    public void prepareObserver(ServerPlayerEntity player) {
        victim = player.getUuid(); observer = true; apparition = true; remaining = 300;
        setTarget(null); setSilent(true); setInvulnerable(true);
    }
    public boolean isObserver() { return observer; }
    @Override protected boolean isDisallowedInPeaceful() { return !observer && super.isDisallowedInPeaceful(); }
    public void setPower(int level) {
        powerLevel = Math.clamp(level, 0, EncounterProgress.MAX_POWER);
        getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(EncounterProgress.speedAt(level));
        getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(EncounterProgress.damageAt(level));
    }
    public boolean isListening() { return musicPos != null; }
    public boolean listensTo(net.minecraft.util.math.BlockPos pos) { return pos.equals(musicPos); }
    public void listen(net.minecraft.util.math.BlockPos pos) {
        if (!pos.equals(musicPos)) getNavigation().stop();
        stopChaseMusic();
        musicPos = pos.toImmutable();
        apparition = true;
        setTarget(null);
        setInvulnerable(true);
        setSilent(true);
    }
    public boolean isApparition() { return apparition; }

    @Override public void tick() {
        if (getWorld() instanceof ServerWorld world) {
            if (observer) {
                var player = world.getServer().getPlayerManager().getPlayer(victim);
                if (player == null || !player.isAlive() || player.getWorld() != world || player.isSpectator()
                    || !world.getRegistryKey().equals(MiguelRealm.WORLD) || --remaining <= 0
                    || squaredDistanceTo(player) < 64 || squaredDistanceTo(player) > 80 * 80) {
                    vanish(); return;
                }
                setTarget(null); getNavigation().stop();
                getLookControl().lookAt(player, 90, 90);
                super.tick(); return;
            }
            if (musicPos == null) {
                var attraction = MusicDirector.nearby(world, getPos());
                if (attraction == null && getTarget() != null)
                    attraction = MusicDirector.nearby(world, getTarget().getPos());
                if (attraction != null) listen(attraction);
            }
            if (musicPos != null) {
                if (!MusicDirector.playingAt(world, musicPos) || world.getDifficulty() == Difficulty.PEACEFUL) {
                    vanish(); return;
                }
                setTarget(null);
                getLookControl().lookAt(musicPos.getX() + 0.5, musicPos.getY() + 1, musicPos.getZ() + 0.5);
                if (squaredDistanceTo(Vec3d.ofCenter(musicPos)) > 12.25) {
                    if (age % 20 == 0) getNavigation().startMovingTo(musicPos.getX() + 0.5,
                        musicPos.getY(), musicPos.getZ() + 0.5, 0.65);
                } else getNavigation().stop();
                if (age % 20 == 0) world.spawnParticles(ParticleTypes.NOTE, getX(), getY() + 2.8, getZ(), 1, 0, 0, 0, 0);
                super.tick();
                return;
            }
            var player = victim == null ? null : world.getServer().getPlayerManager().getPlayer(victim);
            if (player == null || player.getWorld() != world || !player.isAlive()
                || player.isCreative() || player.isSpectator() || player.isSleeping()
                || world.getDifficulty() == Difficulty.PEACEFUL || squaredDistanceTo(player) > 96 * 96
                || --remaining <= 0) {
                vanish();
                return;
            }
            getLookControl().lookAt(player, 90, 90);
            if (apparition) {
                getNavigation().stop();
                setTarget(null);
                Vec3d towards = getEyePos().subtract(player.getEyePos()).normalize();
                boolean seen = player.getRotationVec(1).dotProduct(towards) > 0.96 && player.canSee(this);
                watchedTicks = seen ? watchedTicks + 1 : 0;
                if (watchedTicks >= 8 || squaredDistanceTo(player) < 36) { vanish(); return; }
            } else {
                setTarget(player);
                if (!chaseMusicStarted && canSee(player)) {
                    chaseMusicStarted = true;
                    sendChaseMusic(player, true);
                }
                boolean zero = SanityManager.value(player) == 0;
                getAttributeInstance(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(EncounterProgress.aggressiveSpeedAt(powerLevel, zero));
                getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(EncounterProgress.aggressiveDamageAt(powerLevel, zero));
            }
        }
        super.tick();
    }
    public void vanish() {
        stopChaseMusic();
        if (getWorld() instanceof ServerWorld world && !isRemoved()) {
            world.spawnParticles(ParticleTypes.SMOKE, getX(), getY() + 1.2, getZ(), 16, 0.25, 0.7, 0.25, 0.01);
        }
        discard();
    }
    @Override public void onRemoved() {
        super.onRemoved();
        stopChaseMusic();
    }
    private void stopChaseMusic() {
        if (!chaseMusicStarted) return;
        chaseMusicStarted = false;
        if (victim != null && getWorld() instanceof ServerWorld world) {
            var player = world.getServer().getPlayerManager().getPlayer(victim);
            if (player != null) sendChaseMusic(player, false);
        }
    }
    private static void sendChaseMusic(ServerPlayerEntity player, boolean playing) {
        if (net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.canSend(player, ChaseMusicPayload.ID)) {
            net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player, new ChaseMusicPayload(playing));
        }
    }
    @Override public boolean tryAttack(net.minecraft.entity.Entity target) {
        if (apparition || musicPos != null || (getWorld() instanceof ServerWorld world
            && (MusicDirector.nearby(world, getPos()) != null || MusicDirector.nearby(world, target.getPos()) != null))) return false;
        boolean hit = super.tryAttack(target);
        if (hit && target instanceof ServerPlayerEntity player
            && net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.canSend(player, StainPayload.ID)) {
            net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player, StainPayload.INSTANCE);
        }
        return hit;
    }
    @Override public boolean damage(DamageSource source, float amount) {
        if (observer || musicPos != null) return false;
        if (apparition && !getWorld().isClient) { vanish(); return false; }
        float before = getHealth();
        boolean hit = super.damage(source, amount);
        if (hit && getWorld() instanceof ServerWorld world && source.getAttacker() instanceof ServerPlayerEntity
            && getHealth() < before && isAlive() && lowHealthVoice.trigger(getHealth(), getMaxHealth())) {
            world.playSound(null, getX(), getY(), getZ(), ModItems.LOW_HEALTH_VOICE,
                net.minecraft.sound.SoundCategory.HOSTILE, 1.0F, 1.0F);
        }
        return hit;
    }
    @Override protected net.minecraft.sound.SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.ENTITY_ENDERMAN_HURT;
    }
    @Override protected net.minecraft.sound.SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_ENDERMAN_DEATH;
    }
}
