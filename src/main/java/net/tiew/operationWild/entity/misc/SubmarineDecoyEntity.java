package net.tiew.operationWild.entity.misc;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.OWEntityRegistry;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;

public class SubmarineDecoyEntity extends Entity {

    private static final int LIFETIME = 600;
    private static final int PING_INTERVAL = 40;
    private static final double WATER_DRAG = 0.9;
    private static final double SINKING = 0.004;
    private static final double FALLING = 0.05;

    public SubmarineDecoyEntity(EntityType<? extends SubmarineDecoyEntity> type, Level level) {
        super(type, level);
    }

    public static void drop(ServerLevel level, Vec3 position, Vec3 velocity) {
        SubmarineDecoyEntity decoy = new SubmarineDecoyEntity(OWEntityRegistry.SUBMARINE_DECOY.get(), level);
        decoy.setPos(position);
        decoy.setDeltaMovement(velocity);
        level.addFreshEntity(decoy);
    }

    @Nullable
    public static SubmarineDecoyEntity nearest(Entity hunter, double range) {
        return hunter.level().getEntitiesOfClass(SubmarineDecoyEntity.class, hunter.getBoundingBox().inflate(range),
                        decoy -> decoy.isLuring() && hunter.distanceTo(decoy) <= range)
                .stream()
                .min(Comparator.comparingDouble(hunter::distanceToSqr))
                .orElse(null);
    }

    public boolean isLuring() {
        return this.isAlive() && this.isInWater();
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 velocity = this.getDeltaMovement();
        this.setDeltaMovement(this.isInWater() ? velocity.scale(WATER_DRAG).add(0, -SINKING, 0) : velocity.add(0, -FALLING, 0));
        this.move(MoverType.SELF, this.getDeltaMovement());

        if (this.level().isClientSide) {
            spawnGlow();
            return;
        }
        if (this.tickCount % PING_INTERVAL == 1) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.CONDUIT_AMBIENT_SHORT, SoundSource.NEUTRAL, 0.8f, 1.7f);
        }
        if (this.tickCount >= LIFETIME) burnOut();
    }

    private void spawnGlow() {
        if (this.tickCount % 3 != 0) return;
        this.level().addParticle(ParticleTypes.GLOW, this.getRandomX(1.4), this.getRandomY(), this.getRandomZ(1.4), 0, 0.02, 0);
        this.level().addParticle(ParticleTypes.BUBBLE, this.getX(), this.getY() + this.getBbHeight(), this.getZ(), 0, 0.08, 0);
    }

    private void burnOut() {
        if (this.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.BUBBLE, this.getX(), this.getY(0.5), this.getZ(), 16, 0.2, 0.2, 0.2, 0.1);
        }
        this.playSound(SoundEvents.FIRE_EXTINGUISH, 0.5f, 1.6f);
        this.discard();
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
