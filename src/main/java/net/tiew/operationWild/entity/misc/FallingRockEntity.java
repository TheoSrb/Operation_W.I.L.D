package net.tiew.operationWild.entity.misc;

import net.tiew.operationWild.advancements.OWAdvancementAwards;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.tiew.operationWild.core.OWDamageSources;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.worldgen.OWOilAbyss;

import java.util.HashSet;
import java.util.Set;

public class FallingRockEntity extends Entity {
    public static final int WARNING_TICKS = 34;
    public static final float MIN_SIZE = 0.9F;
    public static final float MAX_SIZE = 2.6F;
    private static final int LIFETIME = 300;
    private static final double GRAVITY = 0.045D;
    private static final double WATER_DRAG = 0.94D;
    private static final double AIR_DRAG = 0.98D;
    private static final float BODY_DAMAGE = 3.5F;
    private static final float HULL_DAMAGE = 0.04F;
    private static final double PUSH = 0.35D;
    private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(FallingRockEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DELAY = SynchedEntityData.defineId(FallingRockEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> LOOSE = SynchedEntityData.defineId(FallingRockEntity.class, EntityDataSerializers.BOOLEAN);

    private final Set<Integer> struck = new HashSet<>();
    private double omen = Double.MAX_VALUE;

    public FallingRockEntity(EntityType<? extends FallingRockEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public static FallingRockEntity hang(ServerLevel level, Vec3 ceiling, float size, int delay, double omen) {
        FallingRockEntity rock = hang(level, ceiling, size, delay);
        rock.omen = omen;
        return rock;
    }

    public static FallingRockEntity hang(ServerLevel level, Vec3 ceiling, float size, int delay) {
        FallingRockEntity rock = new FallingRockEntity(OWEntityRegistry.FALLING_ROCK.get(), level);
        rock.entityData.set(SIZE, size);
        rock.entityData.set(DELAY, delay);
        rock.setPos(ceiling.x, ceiling.y - size, ceiling.z);
        level.addFreshEntity(rock);
        return rock;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(SIZE, 1.0F);
        builder.define(DELAY, 0);
        builder.define(LOOSE, false);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (SIZE.equals(key)) this.refreshDimensions();
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return super.getDimensions(pose).scale(getSize());
    }

    public float getSize() {
        return this.entityData.get(SIZE);
    }

    public int getDelay() {
        return this.entityData.get(DELAY);
    }

    public boolean isLoose() {
        return this.entityData.get(LOOSE);
    }

    public BlockState rock(int part) {
        return OWOilAbyss.rock(this.getId() * 31 + part, part * 7, this.getId());
    }

    @Override
    public void tick() {
        super.tick();
        if (!isLoose()) {
            if (this.level() instanceof ServerLevel level) shake(level);
            return;
        }
        Vec3 from = this.position();
        Vec3 motion = this.getDeltaMovement().add(0.0D, -GRAVITY, 0.0D).scale(this.isInWater() ? WATER_DRAG : AIR_DRAG);
        BlockHitResult ground = this.level().clip(new ClipContext(from, from.add(motion), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
        boolean landed = ground.getType() != HitResult.Type.MISS;
        AABB path = this.getBoundingBox().expandTowards(motion);
        this.setDeltaMovement(motion);
        this.setPos(landed ? ground.getLocation() : from.add(motion));
        if (!(this.level() instanceof ServerLevel level)) return;
        warn(level, this.tickCount);
        strike(level, path);
        if (landed || this.tickCount > LIFETIME) {
            shatter(level);
            this.discard();
        }
    }

    private void shake(ServerLevel level) {
        int age = this.tickCount - getDelay();
        if (age < 0) return;
        double reach = getSize() * 0.4D;
        double top = this.getY() + getSize() - 0.1D;
        warn(level, age);
        level.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, rock(0)), this.getX(), top, this.getZ(), 2, reach, 0.05D, reach, 0.0D);
        if (age % 8 == 0) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, rock(1)), this.getX(), top, this.getZ(), 6, reach, 0.05D, reach, 0.02D);
        }
        if (age >= WARNING_TICKS) {
            this.entityData.set(LOOSE, true);
            level.playSound(null, this.getX(), omenHeight(), this.getZ(), SoundEvents.DRIPSTONE_BLOCK_BREAK, SoundSource.AMBIENT, 2.4F, 0.5F);
        }
    }

    private double omenHeight() {
        return Math.min(this.omen, this.getY());
    }

    private void warn(ServerLevel level, int age) {
        double reach = getSize() * 0.35D;
        double height = omenHeight();
        if (isLoose() && this.getY() <= this.omen) return;
        if (age % 2 == 0) level.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, rock(0)), this.getX(), height, this.getZ(), 2, reach, 0.4D, reach, 0.0D);
        if (age % 9 != 0) return;
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, rock(1)), this.getX(), height, this.getZ(), 7, reach, 0.2D, reach, 0.02D);
        level.playSound(null, this.getX(), height, this.getZ(), SoundEvents.DEEPSLATE_BREAK, SoundSource.AMBIENT, 1.5F, 0.5F + this.random.nextFloat() * 0.25F);
    }

    private void strike(ServerLevel level, AABB path) {
        for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, path, LivingEntity::isAlive)) {
            if (victim.isPassenger() || victim.isSpectator() || !this.struck.add(victim.getId())) continue;
            DamageSource source = OWDamageSources.createFallingRockDamage(level);
            float force = getSize();
            boolean hurt = victim.hurt(source, victim instanceof Submarine hull ? hull.getMaxHealth() * HULL_DAMAGE * force : BODY_DAMAGE * force);
            if (!hurt) continue;
            if (victim.isAlive()) {
                OWAdvancementAwards.grant(victim, OWAdvancements.HEADS_UP);
                OWAdvancementAwards.grantToPassengers(victim, OWAdvancements.HEADS_UP);
            }
            victim.push(0.0D, -PUSH, 0.0D);
            victim.hurtMarked = true;
            level.playSound(null, victim.getX(), victim.getY(), victim.getZ(), SoundEvents.POINTED_DRIPSTONE_LAND, SoundSource.AMBIENT, 1.6F, 0.6F);
        }
    }

    private void shatter(ServerLevel level) {
        float size = getSize();
        double spread = size * 0.45D;
        for (int part = 0; part < 3; part++) {
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, rock(part)), this.getX(), this.getY() + 0.3D, this.getZ(), Mth.ceil(14 * size), spread, spread * 0.5D, spread, 0.15D);
        }
        level.sendParticles(ParticleTypes.BUBBLE, this.getX(), this.getY() + 0.4D, this.getZ(), Mth.ceil(10 * size), spread, 0.3D, spread, 0.1D);
        BlockPos pos = this.blockPosition();
        level.playSound(null, pos, SoundEvents.DEEPSLATE_BREAK, SoundSource.AMBIENT, 1.4F + size * 0.6F, 0.5F);
        level.playSound(null, pos, SoundEvents.DRIPSTONE_BLOCK_FALL, SoundSource.AMBIENT, 1.4F + size * 0.6F, 0.5F);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
