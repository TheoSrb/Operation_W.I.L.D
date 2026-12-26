package net.tiew.operationWild.entity.misc;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.OWEntityRegistry;

public class SeaTitanRivet extends ThrowableProjectile {

    private static final double AIR_RANGE = 24.0;
    private static final double WATER_RANGE = 12.0;
    private static final int MAX_LIFE = 40;

    private float damage = 1.0f;
    private double spent;

    public SeaTitanRivet(EntityType<? extends SeaTitanRivet> type, Level level) {
        super(type, level);
    }

    public SeaTitanRivet(LivingEntity shooter, Level level, float damage) {
        super(OWEntityRegistry.SEATITAN_RIVET.get(), shooter, level);
        this.damage = damage;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    protected double getDefaultGravity() {
        return 0.0;
    }

    @Override
    public void tick() {
        Vec3 before = this.position();
        super.tick();
        if (this.level().isClientSide || this.isRemoved()) return;
        spent += this.position().distanceTo(before) / (this.isInWater() ? WATER_RANGE : AIR_RANGE);
        if (spent >= 1.0 || this.tickCount > MAX_LIFE) this.discard();
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        if (!super.canHitEntity(target)) return false;
        if (!(this.getOwner() instanceof LivingEntity pilot)) return true;
        if (!(pilot.getRootVehicle() instanceof SeaTitanEntity titan)) return target != pilot;
        if (target == titan || titan.hasIndirectPassenger(target)) return false;
        return !(target instanceof LivingEntity living) || titan.canPunch(pilot, living);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (!(this.level() instanceof ServerLevel level)) return;
        Entity target = result.getEntity();
        Vec3 motion = target.getDeltaMovement();
        int immunity = target.invulnerableTime;
        target.invulnerableTime = 0;
        target.hurt(this.damageSources().thrown(this, this.getOwner()), damage);
        target.invulnerableTime = immunity;
        target.setDeltaMovement(motion);
        level.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY(), this.getZ(), 3, 0.1, 0.1, 0.1, 0.1);
        this.discard();
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!(this.level() instanceof ServerLevel level)) return;
        Vec3 spot = result.getLocation();
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(result.getBlockPos())), spot.x, spot.y, spot.z, 4, 0.05, 0.05, 0.05, 0.05);
        level.playSound(null, spot.x, spot.y, spot.z, SoundEvents.CHAIN_HIT, this.getSoundSource(), 0.5f, 1.4f + Mth.nextFloat(this.random, 0.0f, 0.3f));
        this.discard();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putFloat("Damage", damage);
        tag.putDouble("Spent", spent);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        damage = tag.getFloat("Damage");
        spent = tag.getDouble("Spent");
    }
}
