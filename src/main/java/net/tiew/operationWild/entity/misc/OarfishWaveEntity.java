package net.tiew.operationWild.entity.misc;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.core.OWUtils;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.animals.aquatic.OarfishEntity;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;

import java.util.HashSet;
import java.util.Set;
import net.tiew.operationWild.entity.skin.OWSkinFx;
import net.tiew.operationWild.entity.skin.OWSkinFxSource;

public class OarfishWaveEntity extends Entity implements OWSkinFxSource {

    @Override
    public Entity skinFxSource() {
        return this.level().getEntity(this.entityData.get(OWNER));
    }

    private static final EntityDataAccessor<Float> YAW = SynchedEntityData.defineId(OarfishWaveEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> OWNER = SynchedEntityData.defineId(OarfishWaveEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> COLLAPSE_TICK = SynchedEntityData.defineId(OarfishWaveEntity.class, EntityDataSerializers.INT);

    private final Set<Integer> struck = new HashSet<>();
    private boolean crashed;

    public OarfishWaveEntity(EntityType<? extends OarfishWaveEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public static OarfishWaveEntity spawn(OarfishEntity owner, Vec3 position, float yaw) {
        OarfishWaveEntity wave = new OarfishWaveEntity(OWEntityRegistry.OARFISH_WAVE.get(), owner.level());
        wave.moveTo(position.x, position.y, position.z, yaw, 0f);
        wave.entityData.set(YAW, yaw);
        wave.entityData.set(OWNER, owner.getId());
        owner.level().addFreshEntity(wave);
        return wave;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(YAW, 0f);
        builder.define(OWNER, -1);
        builder.define(COLLAPSE_TICK, -1);
    }

    public float waveYaw() {
        return this.entityData.get(YAW);
    }

    public Vec3 heading() {
        float radians = waveYaw() * Mth.DEG_TO_RAD;
        return new Vec3(-Mth.sin(radians), 0, Mth.cos(radians));
    }

    public int collapseTick() {
        int tick = this.entityData.get(COLLAPSE_TICK);
        return tick >= 0 ? tick : OWAttacksConstants.Oarfish.WAVE_LIFETIME_TICKS - OWAttacksConstants.Oarfish.WAVE_COLLAPSE_TICKS;
    }

    public float rise(float partialTick) {
        float age = this.tickCount + partialTick;
        float t = Mth.clamp(age / OWAttacksConstants.Oarfish.WAVE_RISE_TICKS, 0f, 1f);
        return t * t * (3f - 2f * t);
    }

    public float collapse(float partialTick) {
        float age = this.tickCount + partialTick;
        return Mth.clamp((age - collapseTick()) / OWAttacksConstants.Oarfish.WAVE_COLLAPSE_TICKS, 0f, 1f);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide()) {
            tickClientSpray();
            return;
        }
        ServerLevel level = (ServerLevel) this.level();
        OarfishEntity owner = level.getEntity(this.entityData.get(OWNER)) instanceof OarfishEntity fish ? fish : null;
        boolean collapsing = this.entityData.get(COLLAPSE_TICK) >= 0 || this.tickCount >= collapseTick();
        if (this.tickCount >= collapseTick() + OWAttacksConstants.Oarfish.WAVE_COLLAPSE_TICKS) {
            if (!this.crashed) crash(level, owner);
            this.discard();
            return;
        }

        Vec3 heading = heading();
        double speed = OWAttacksConstants.Oarfish.WAVE_SPEED * (0.35 + 0.65 * rise(0f)) * (collapsing ? 1.0 - 0.6 * collapse(0f) : 1.0);
        double nextX = this.getX() + heading.x * speed;
        double nextZ = this.getZ() + heading.z * speed;
        double surface = findSurface(level, nextX, this.getY(), nextZ);
        if (Double.isNaN(surface)) {
            surface = this.getY();
            if (!collapsing) beginCollapse(level, owner);
        }
        this.setPos(nextX, Mth.lerp(0.35, this.getY(), surface), nextZ);

        if (this.tickCount % 7 == 0) {
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GENERIC_SPLASH, SoundSource.NEUTRAL,
                    1.6f, 0.45f + this.random.nextFloat() * 0.15f);
        }
        if (this.tickCount % 23 == 0) {
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.AMBIENT_UNDERWATER_LOOP_ADDITIONS_RARE,
                    SoundSource.NEUTRAL, 1.4f, 0.6f);
        }
        if (owner != null) strike(level, owner, heading);
    }

    private void beginCollapse(ServerLevel level, OarfishEntity owner) {
        this.entityData.set(COLLAPSE_TICK, this.tickCount);
        crash(level, owner);
    }

    private static double findSurface(Level level, double x, double y, double z) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(Mth.floor(x), Mth.floor(y) + 3, Mth.floor(z));
        for (int k = 0; k < 10; k++) {
            if (level.getFluidState(pos).is(FluidTags.WATER)) {
                int top = pos.getY();
                for (int up = 0; up < 24 && level.getFluidState(pos.move(0, 1, 0)).is(FluidTags.WATER); up++) top = pos.getY();
                return top + 0.9;
            }
            if (!level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()) return Double.NaN;
            pos.move(0, -1, 0);
        }
        return Double.NaN;
    }

    private void strike(ServerLevel level, OarfishEntity owner, Vec3 heading) {
        float strength = rise(0f) * (1f - collapse(0f));
        if (strength < 0.25f) return;
        double halfWidth = OWAttacksConstants.Oarfish.WAVE_WIDTH * 0.5;
        double height = OWAttacksConstants.Oarfish.WAVE_HEIGHT * strength;
        Vec3 side = new Vec3(-heading.z, 0, heading.x);
        AABB area = this.getBoundingBox().inflate(halfWidth + 2.0, height + 2.0, halfWidth + 2.0);
        DamageSource source = this.damageSources().mobAttack(owner);
        for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, area)) {
            if (living == owner || owner.hasPassenger(living) || !living.isAlive()) continue;
            Vec3 offset = living.position().subtract(this.position());
            double forward = offset.dot(heading);
            double lateral = offset.dot(side);
            double edge = Math.abs(lateral) / halfWidth;
            if (edge > 1.0) continue;
            double crescent = edge * edge * 1.5;
            if (forward + crescent < -OWAttacksConstants.Oarfish.WAVE_DEPTH || forward + crescent > 2.2) continue;
            if (offset.y < -OWAttacksConstants.Oarfish.WAVE_REACH_BELOW || offset.y > height * (1.0 - edge * edge * 0.6) + 0.5) continue;

            if (owner.isUltimateAlly(living)) {
                if (this.struck.add(living.getId())) {
                    living.heal(OWAttacksConstants.Oarfish.TSUNAMI_HEAL);
                    living.addEffect(new MobEffectInstance(MobEffects.REGENERATION, OWAttacksConstants.Oarfish.TSUNAMI_REGEN_TICKS, 0, false, true));
                    living.setAirSupply(living.getMaxAirSupply());
                    level.sendParticles(ParticleTypes.HEART, living.getX(), living.getY() + living.getBbHeight() + 0.3, living.getZ(), 3, 0.3, 0.2, 0.3, 0.0);
                }
            } else if (owner.isUltimateFoe(living)) {
                if (this.struck.add(living.getId())) {
                    living.hurt(source, OWAttacksConstants.Oarfish.TSUNAMI_DAMAGE);
                    level.sendParticles(OWSkinFx.tint(this, ParticleTypes.SPLASH), living.getX(), living.getY() + living.getBbHeight(), living.getZ(), 20, 0.4, 0.4, 0.4, 0.3);
                }
                Vec3 velocity = living.getDeltaMovement();
                double along = velocity.dot(heading);
                double wanted = speedNow() + OWAttacksConstants.Oarfish.WAVE_CARRY;
                if (along < wanted) {
                    double add = Math.min(wanted - along, 0.35);
                    double lift = living.isInWater() || living.onGround() ? OWAttacksConstants.Oarfish.TSUNAMI_LIFT : 0.02;
                    OWUtils.addVelocityResisted(owner, living, heading.x * add, Math.max(0, lift - velocity.y * 0.5) * 0.5, heading.z * add);
                    living.hurtMarked = true;
                }
                living.clearFire();
            }
        }
    }

    private double speedNow() {
        return OWAttacksConstants.Oarfish.WAVE_SPEED * (0.35 + 0.65 * rise(0f));
    }

    private void crash(ServerLevel level, OarfishEntity owner) {
        this.crashed = true;
        Vec3 heading = heading();
        Vec3 front = this.position().add(heading.scale(1.5));
        Vec3 side = new Vec3(-heading.z, 0, heading.x);
        for (int i = -5; i <= 5; i++) {
            Vec3 at = front.add(side.scale(i * OWAttacksConstants.Oarfish.WAVE_WIDTH / 11.0));
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.SPLASH), at.x, at.y + 1.5, at.z, 25, 0.6, 1.2, 0.6, 0.6);
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.CLOUD), at.x, at.y + 1.0, at.z, 3, 0.5, 0.6, 0.5, 0.04);
        }
        level.playSound(null, front.x, front.y, front.z, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.NEUTRAL, 2.2f, 0.45f);
        level.playSound(null, front.x, front.y, front.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.NEUTRAL, 0.5f, 1.6f);
        if (owner == null) return;
        double radius = OWAttacksConstants.Oarfish.TSUNAMI_CRASH_RADIUS;
        DamageSource source = this.damageSources().mobAttack(owner);
        for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, new AABB(front, front).inflate(radius))) {
            if (living == owner || owner.hasPassenger(living) || living.distanceToSqr(front) > radius * radius || !owner.isUltimateFoe(living)) continue;
            living.hurt(source, OWAttacksConstants.Oarfish.TSUNAMI_CRASH_DAMAGE);
            Vec3 away = living.position().subtract(this.position()).multiply(1, 0, 1);
            away = away.lengthSqr() < 1.0E-4 ? heading : away.normalize();
            OWUtils.addVelocityResisted(owner, living, away.x * 0.7, 0.35, away.z * 0.7);
            living.hurtMarked = true;
        }
    }

    private void tickClientSpray() {
        float strength = rise(0f) * (1f - collapse(0f) * 0.8f);
        if (strength < 0.05f) return;
        Vec3 heading = heading();
        Vec3 side = new Vec3(-heading.z, 0, heading.x);
        double halfWidth = OWAttacksConstants.Oarfish.WAVE_WIDTH * 0.5;
        double height = OWAttacksConstants.Oarfish.WAVE_HEIGHT * strength;
        for (int i = 0; i < 6; i++) {
            double lateral = (this.random.nextDouble() * 2 - 1);
            double edge = lateral * lateral;
            double crest = height * (1.0 - Math.pow(Math.abs(lateral), 2.6));
            Vec3 at = this.position().add(side.scale(lateral * halfWidth)).add(heading.scale(1.2 - edge * 1.5));
            this.level().addParticle(OWSkinFx.tint(this, ParticleTypes.SPLASH), at.x, at.y + crest * 0.9, at.z, heading.x * 0.3, 0.25, heading.z * 0.3);
            if (i % 2 == 0) {
                this.level().addParticle(OWSkinFx.tint(this, ParticleTypes.FALLING_WATER), at.x + heading.x * 0.6, at.y + crest * 0.7, at.z + heading.z * 0.6, 0, 0, 0);
            }
            if (i == 0) {
                this.level().addParticle(OWSkinFx.tint(this, ParticleTypes.CLOUD), at.x, at.y + crest, at.z, heading.x * 0.05, 0.03, heading.z * 0.05);
            }
            if (i < 2) {
                Vec3 foot = this.position().add(side.scale(lateral * halfWidth)).add(heading.scale(1.8 - edge * 1.5));
                this.level().addParticle(OWSkinFx.tint(this, ParticleTypes.BUBBLE), foot.x, foot.y - 0.3, foot.z, heading.x * 0.2, 0.05, heading.z * 0.2);
            }
        }
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return this.getBoundingBox().inflate(OWAttacksConstants.Oarfish.WAVE_WIDTH, OWAttacksConstants.Oarfish.WAVE_HEIGHT + 2, OWAttacksConstants.Oarfish.WAVE_WIDTH);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 160 * 160;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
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
