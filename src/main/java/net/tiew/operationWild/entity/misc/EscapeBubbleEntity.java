package net.tiew.operationWild.entity.misc;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.OWEntityRegistry;

public class EscapeBubbleEntity extends Entity {

    private static final int MAX_LIFETIME = 1200;
    private static final int BLOCKED_LIMIT = 20;
    private static final double RISE_ACCELERATION = 0.02;
    private static final double RISE_SPEED = 0.35;
    private static final double WATERLINE = 0.8;

    private double riseSpeed = 0.0;
    private int blockedTicks = 0;
    private int lerpTicks = 0;
    private Vec3 lerpTarget = Vec3.ZERO;

    public EscapeBubbleEntity(EntityType<? extends EscapeBubbleEntity> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    public static void rescue(ServerLevel level, LivingEntity castaway, Vec3 position) {
        EscapeBubbleEntity bubble = new EscapeBubbleEntity(OWEntityRegistry.ESCAPE_BUBBLE.get(), level);
        bubble.setPos(position);
        if (!level.addFreshEntity(bubble)) return;
        castaway.startRiding(bubble, true);
        bubble.playSound(SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, 1.0f, 0.8f);
    }

    @Override
    public void tick() {
        super.tick();
        refillAir();
        if (this.level().isClientSide) {
            tickLerp();
            spawnBubbles();
            return;
        }
        if (this.getFirstPassenger() == null || this.tickCount > MAX_LIFETIME || !isSubmerged()) {
            pop();
            return;
        }
        riseSpeed = Math.min(RISE_SPEED, riseSpeed + RISE_ACCELERATION);
        this.move(MoverType.SELF, new Vec3(0, riseSpeed, 0));
        blockedTicks = this.verticalCollision ? blockedTicks + 1 : 0;
        if (blockedTicks > BLOCKED_LIMIT) pop();
    }

    private boolean isSubmerged() {
        return this.level().getFluidState(BlockPos.containing(this.getX(), this.getY(WATERLINE), this.getZ())).is(FluidTags.WATER);
    }

    private void refillAir() {
        for (Entity passenger : this.getPassengers()) {
            passenger.setAirSupply(passenger.getMaxAirSupply());
            passenger.resetFallDistance();
        }
    }

    private void pop() {
        this.ejectPassengers();
        if (this.level() instanceof ServerLevel level) {
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, SoundSource.NEUTRAL, 1.2f, 0.7f);
            level.sendParticles(ParticleTypes.BUBBLE_POP, this.getX(), this.getY(0.5), this.getZ(), 24, 0.5, 0.8, 0.5, 0.05);
        }
        this.discard();
    }

    private void tickLerp() {
        if (lerpTicks <= 0) return;
        this.setPos(this.position().add(lerpTarget.subtract(this.position()).scale(1.0 / lerpTicks)));
        lerpTicks--;
    }

    private void spawnBubbles() {
        for (int i = 0; i < 3; i++) {
            this.level().addParticle(i == 0 ? ParticleTypes.BUBBLE_COLUMN_UP : ParticleTypes.BUBBLE,
                    this.getRandomX(0.8), this.getY() - this.random.nextDouble() * 0.6, this.getRandomZ(0.8), 0, -0.05, 0);
        }
    }

    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int steps) {
        this.lerpTarget = new Vec3(x, y, z);
        this.lerpTicks = 3;
    }

    @Override
    public boolean shouldRiderSit() {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public void onInsideBubbleColumn(boolean downwards) {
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
