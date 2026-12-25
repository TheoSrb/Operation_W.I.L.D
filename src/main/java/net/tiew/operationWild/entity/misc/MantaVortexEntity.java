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
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import net.tiew.operationWild.core.OWUtils;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.animals.aquatic.MantaEntity;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import net.tiew.operationWild.entity.bosses.OWBossStrikes;
import net.tiew.operationWild.entity.bosses.OWBossTarget;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.tiew.operationWild.entity.skin.OWSkinFx;
import net.tiew.operationWild.entity.skin.OWSkinFxSource;

public class MantaVortexEntity extends Entity implements OWSkinFxSource {

    @Override
    public Entity skinFxSource() {
        return this.level().getEntity(getOwnerId());
    }

    public static final int PHASE_SPINNING = 0;
    public static final int PHASE_IMPLODING = 1;
    public static final int PHASE_BURST = 2;
    public static final int BIRTH_TICKS = 34;
    public static final float MODEL_HEIGHT = 10f;

    private static final int DAMAGE_INTERVAL = 20;
    private static final int LOWEST_AIR = -19;
    private static final double OWNER_MAX_DISTANCE = 80.0;
    private static final double REACH_MARGIN = 1.2;
    private static final double SUCTION_SHARE = 0.45;
    private static final double BOTTOM_BAND = 1.1;
    private static final double ITEM_GRIP = 0.12;
    private static final double MIN_GRIP_SHARE = 0.25;
    private static final double SURFACE_EPSILON = 0.12;
    private static final int CLIENT_BUBBLES = 22;

    private static final EntityDataAccessor<Integer> OWNER_ID = SynchedEntityData.defineId(MantaVortexEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> HEIGHT = SynchedEntityData.defineId(MantaVortexEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> PHASE = SynchedEntityData.defineId(MantaVortexEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<CompoundTag> CAUGHT = SynchedEntityData.defineId(MantaVortexEntity.class, EntityDataSerializers.COMPOUND_TAG);

    public final AnimationState birthAnimationState = new AnimationState();
    public final AnimationState loopAnimationState = new AnimationState();
    public final AnimationState implodeAnimationState = new AnimationState();

    private @Nullable MantaEntity owner;
    private int phaseTick = 0;
    private Set<Integer> caughtIds = Set.of();

    private boolean soundStarted = false;

    public record Site(Vec3 foot, double height, boolean valid) {
    }

    public MantaVortexEntity(EntityType<? extends MantaVortexEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public static MantaVortexEntity spawn(ServerLevel level, MantaEntity owner, Site site) {
        MantaVortexEntity vortex = new MantaVortexEntity(OWEntityRegistry.MANTA_VORTEX.get(), level);
        Vec3 foot = site.foot();
        vortex.owner = owner;
        vortex.entityData.set(OWNER_ID, owner.getId());
        vortex.entityData.set(HEIGHT, (float) site.height());
        vortex.moveTo(foot.x, foot.y, foot.z, 0f, 0f);
        level.addFreshEntity(vortex);
        level.playSound(null, foot.x, foot.y + 2, foot.z, SoundEvents.TRIDENT_RIPTIDE_3.value(), SoundSource.NEUTRAL, 2.5f, 0.5f);
        level.playSound(null, foot.x, foot.y + 2, foot.z, SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_INSIDE, SoundSource.NEUTRAL, 2.5f, 0.6f);
        return vortex;
    }

    public static Site column(Level level, double x, double y, double z) {
        int max = (int) OWAttacksConstants.Manta.VORTEX_MAX_HEIGHT;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(Mth.floor(x), Mth.floor(y), Mth.floor(z));
        int start = pos.getY();
        int bottom = start;
        while (start - bottom < max && isOpenWater(level, pos.setY(bottom - 1))) bottom--;
        int top = start;
        while (top - start < max && isOpenWater(level, pos.setY(top + 1))) top++;

        pos.setY(top);
        double head = top + Math.max(0.2f, level.getFluidState(pos).getHeight(level, pos));
        double foot = Math.max(bottom, Math.min(y - max * 0.5, head - max));
        double height = Math.min(head - foot, max);
        return new Site(new Vec3(x, foot, z), height, height >= OWAttacksConstants.Manta.VORTEX_MIN_HEIGHT - SURFACE_EPSILON);
    }

    private static boolean isOpenWater(Level level, BlockPos pos) {
        return level.getFluidState(pos).is(FluidTags.WATER) && level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
    }

    public static float radiusAt(double height, double ratio) {
        double t = Mth.clamp(ratio, 0.0, 1.0);
        double top = OWAttacksConstants.Manta.VORTEX_RADIUS * reachScale(height);
        double foot = OWAttacksConstants.Manta.VORTEX_FOOT_RADIUS * reachScale(height);
        return (float) Mth.lerp(Math.pow(t, 1.35), foot, top);
    }

    public static double reachScale(double height) {
        return Mth.clampedLerp(0.7, 1.0, (height - OWAttacksConstants.Manta.VORTEX_MIN_HEIGHT)
                / (OWAttacksConstants.Manta.VORTEX_FULL_HEIGHT - OWAttacksConstants.Manta.VORTEX_MIN_HEIGHT));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(OWNER_ID, 0);
        builder.define(HEIGHT, (float) OWAttacksConstants.Manta.VORTEX_FULL_HEIGHT);
        builder.define(PHASE, PHASE_SPINNING);
        builder.define(CAUGHT, new CompoundTag());
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (!this.level().isClientSide()) return;
        if (CAUGHT.equals(accessor)) {
            Set<Integer> ids = new HashSet<>();
            for (int id : this.entityData.get(CAUGHT).getIntArray("ids")) ids.add(id);
            this.caughtIds = ids;
        }
        if (PHASE.equals(accessor)) {
            this.phaseTick = 0;
            if (getPhase() == PHASE_IMPLODING) this.implodeAnimationState.startIfStopped(this.tickCount);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level() instanceof ServerLevel level) tickServer(level);
        else tickClient();
    }

    private void tickServer(ServerLevel level) {
        if (this.owner == null) {
            this.discard();
            return;
        }
        boolean lost = this.owner.isRemoved() || !this.owner.isAlive() || this.owner.level() != level
                || this.owner.distanceTo(this) > OWNER_MAX_DISTANCE;
        switch (getPhase()) {
            case PHASE_SPINNING -> {
                sweep(level, 1.0);
                if (lost || this.tickCount >= OWAttacksConstants.Manta.VORTEX_DURATION_TICKS) collapse();
            }
            case PHASE_IMPLODING -> {
                sweep(level, 1.6);
                if (++this.phaseTick >= OWAttacksConstants.Manta.VORTEX_IMPLODE_TICKS) burst(level);
            }
            default -> {
                if (++this.phaseTick >= OWAttacksConstants.Manta.VORTEX_FADE_TICKS) this.discard();
            }
        }
    }

    private void sweep(ServerLevel level, double force) {
        Set<Integer> caught = new HashSet<>();
        boolean strike = getPhase() == PHASE_SPINNING && this.tickCount % DAMAGE_INTERVAL == 0 && this.tickCount >= BIRTH_TICKS - 5;
        float damage = this.owner.getCombatDamage() * OWAttacksConstants.Manta.VORTEX_DAMAGE_PER_SECOND;

        for (Entity entity : level.getEntities(this, reach(), e -> e.isAlive() && !e.isSpectator() && isWithinReach(e))) {
            if (entity instanceof ItemEntity || entity instanceof ExperienceOrb) {
                entity.setDeltaMovement(entity.getDeltaMovement().lerp(current(entity.position()), ITEM_GRIP));
                continue;
            }
            if (!(entity instanceof LivingEntity target) || this.owner.isSparedByAttacks(target) || isRiddenBySpared(target)) continue;
            if (!isInside(target)) {
                if (!isImmovable(target) && !target.isPassenger() && !(target instanceof Player) && !(target.getControllingPassenger() instanceof Player)) {
                    carry(target, force * SUCTION_SHARE);
                }
                continue;
            }
            drain(target);
            if (strike) target.hurt(damageSource(), damage);
            if (isImmovable(target) || target.isPassenger()) continue;
            caught.add(target.getId());
            if (target instanceof Player || target.getControllingPassenger() instanceof Player) continue;
            carry(target, force);
        }
        if (strike) OWBossStrikes.strike(this.owner, reach().deflate(1.0, 0.0, 1.0), damage);
        syncCaught(caught);
    }

    private void carry(LivingEntity target, double force) {
        double share = Math.max(MIN_GRIP_SHARE, 1.0 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
        double grip = Math.min(0.9, OWAttacksConstants.Manta.VORTEX_GRIP * share * force);
        target.setDeltaMovement(target.getDeltaMovement().lerp(current(target.position()), grip));
        target.hasImpulse = true;
        target.fallDistance = 0f;
    }

    private void drain(LivingEntity target) {
        if (getPhase() != PHASE_SPINNING || !target.isEyeInFluid(FluidTags.WATER) || target.canBreatheUnderwater()) return;
        if (target instanceof Player player && player.getAbilities().invulnerable) return;
        if (net.minecraft.world.effect.MobEffectUtil.hasWaterBreathing(target)) return;
        int air = target.getAirSupply();
        if (air > LOWEST_AIR) target.setAirSupply(Math.max(LOWEST_AIR, air - OWAttacksConstants.Manta.VORTEX_EXTRA_AIR_LOSS));
    }

    public Vec3 current(Vec3 at) {
        double height = Math.max(1.0, getVortexHeight());
        double dx = at.x - this.getX();
        double dz = at.z - this.getZ();
        double radius = Math.sqrt(dx * dx + dz * dz);
        double level = at.y - this.getY();
        double ratio = level / height;
        boolean imploding = getPhase() == PHASE_IMPLODING;
        double orbit = imploding ? 0.6 : Math.max(1.5, radiusAt(height, ratio) * 0.5);

        double outX = radius < 0.05 ? 1.0 : dx / radius;
        double outZ = radius < 0.05 ? 0.0 : dz / radius;
        double pull = Mth.clamp((orbit - radius) * 0.25, -1.0, 1.0) * OWAttacksConstants.Manta.VORTEX_PULL_SPEED * (imploding ? 2.2 : 1.0);
        double swirl = OWAttacksConstants.Manta.VORTEX_SWIRL_SPEED * Mth.clamp(radius / 1.4, 0.35, 1.0);
        double lift;
        if (imploding) lift = Mth.clamp((height * 0.4 - level) * 0.12, -0.3, 0.3);
        else if (level > BOTTOM_BAND) lift = -OWAttacksConstants.Manta.VORTEX_SINK_SPEED;
        else lift = Mth.clamp((BOTTOM_BAND * 0.4 - level) * 0.1, -0.05, 0.08);
        return new Vec3(outX * pull - outZ * swirl, lift, outZ * pull + outX * swirl);
    }

    private boolean isWithinReach(Entity entity) {
        double height = getVortexHeight();
        double level = entity.getY() + entity.getBbHeight() * 0.5 - this.getY();
        if (level < -1.5 || level > height + 0.6) return false;
        double dx = entity.getX() - this.getX();
        double dz = entity.getZ() - this.getZ();
        double radius = radiusAt(height, 1.0) * birthFactor() + REACH_MARGIN;
        return dx * dx + dz * dz <= radius * radius;
    }

    private boolean isInside(Entity entity) {
        double height = getVortexHeight();
        double level = entity.getY() + entity.getBbHeight() * 0.5 - this.getY();
        if (level < -1.5 || level > height + 0.6) return false;
        double dx = entity.getX() - this.getX();
        double dz = entity.getZ() - this.getZ();
        double radius = radiusAt(height, level / height) * birthFactor() + REACH_MARGIN + entity.getBbWidth() * 0.3;
        return dx * dx + dz * dz <= radius * radius;
    }

    private double birthFactor() {
        return Mth.clamp((this.tickCount + 2.0) / BIRTH_TICKS, 0.2, 1.0);
    }

    private static boolean isImmovable(LivingEntity target) {
        return target instanceof OWBossTarget || target.getType().is(Tags.EntityTypes.BOSSES);
    }

    private boolean isRiddenBySpared(LivingEntity target) {
        for (Entity passenger : target.getPassengers()) {
            if (passenger instanceof Player && this.owner.isSparedByAttacks(passenger)) return true;
        }
        return false;
    }

    private void syncCaught(Set<Integer> caught) {
        if (caught.equals(this.caughtIds)) return;
        this.caughtIds = caught;
        CompoundTag tag = new CompoundTag();
        tag.putIntArray("ids", caught.stream().mapToInt(Integer::intValue).toArray());
        this.entityData.set(CAUGHT, tag);
    }

    private DamageSource damageSource() {
        return this.damageSources().mobProjectile(this, this.owner);
    }

    private AABB reach() {
        double radius = OWAttacksConstants.Manta.VORTEX_RADIUS + REACH_MARGIN + 1.0;
        return new AABB(this.getX() - radius, this.getY() - 1.5, this.getZ() - radius,
                this.getX() + radius, this.getY() + getVortexHeight() + 1.0, this.getZ() + radius);
    }

    public boolean canCollapse() {
        return getPhase() == PHASE_SPINNING && this.tickCount >= BIRTH_TICKS;
    }

    public boolean isImploding() {
        return getPhase() != PHASE_SPINNING;
    }

    public void collapse() {
        if (getPhase() != PHASE_SPINNING || this.level().isClientSide()) return;
        this.phaseTick = 0;
        this.entityData.set(PHASE, PHASE_IMPLODING);
        this.level().playSound(null, this.getX(), this.getY() + 2, this.getZ(), SoundEvents.CONDUIT_DEACTIVATE, SoundSource.NEUTRAL, 2.5f, 1.3f);
        this.level().playSound(null, this.getX(), this.getY() + 2, this.getZ(), SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.NEUTRAL, 1.4f, 1.6f);
    }

    private void burst(ServerLevel level) {
        this.phaseTick = 0;
        float damage = this.owner.getCombatDamage() * OWAttacksConstants.Manta.VORTEX_BURST_DAMAGE;
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, reach(), e -> e.isAlive() && isInside(e));
        for (LivingEntity target : targets) {
            if (this.owner.isSparedByAttacks(target) || isRiddenBySpared(target) || target.isPassenger()) continue;
            target.invulnerableTime = 0;
            target.hurt(damageSource(), damage);
            if (isImmovable(target)) continue;
            Vec3 out = target.position().subtract(this.position()).multiply(1, 0, 1);
            out = out.lengthSqr() < 0.04 ? Vec3.directionFromRotation(0f, this.random.nextFloat() * 360f) : out.normalize();
            out = out.scale(OWAttacksConstants.Manta.VORTEX_BURST_PUSH);
            OWUtils.launchResisted(this.owner, target, out.x, OWAttacksConstants.Manta.VORTEX_BURST_LIFT, out.z);
            target.hurtMarked = true;
        }
        OWBossStrikes.strike(this.owner, reach().deflate(1.0, 0.0, 1.0), damage);
        syncCaught(new HashSet<>());
        this.entityData.set(PHASE, PHASE_BURST);

        double height = getVortexHeight();
        for (int i = 0; i < 7; i++) {
            double y = this.getY() + height * (i + 0.5) / 7.0;
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.BUBBLE), this.getX(), y, this.getZ(), 45, 1.8, 0.5, 1.8, 0.7);
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.BUBBLE_POP), this.getX(), y, this.getZ(), 20, 1.5, 0.5, 1.5, 0.4);
        }
        level.sendParticles(OWSkinFx.tint(this, ParticleTypes.SPLASH), this.getX(), this.getY() + height + 0.2, this.getZ(), 240, 2.6, 0.5, 2.6, 0.9);
        level.sendParticles(OWSkinFx.tint(this, ParticleTypes.BUBBLE_POP), this.getX(), this.getY() + height + 0.6, this.getZ(), 60, 2.4, 0.8, 2.4, 0.06);
        level.playSound(null, this.getX(), this.getY() + 2, this.getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.NEUTRAL, 2.0f, 1.3f);
        level.playSound(null, this.getX(), this.getY() + height, this.getZ(), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.NEUTRAL, 2.5f, 0.6f);
        level.playSound(null, this.getX(), this.getY() + height, this.getZ(), SoundEvents.TRIDENT_RIPTIDE_3.value(), SoundSource.NEUTRAL, 2.0f, 1.1f);
    }

    private void tickClient() {
        this.birthAnimationState.startIfStopped(this.tickCount);
        this.loopAnimationState.startIfStopped(this.tickCount);
        if (isImploding()) this.phaseTick++;
        if (!this.soundStarted) {
            this.soundStarted = true;
            net.tiew.operationWild.client.OWMantaClient.startVortexSound(this);
        }
        if (getPhase() != PHASE_BURST) {
            spawnCurrentParticles();
            net.tiew.operationWild.client.OWMantaClient.carryLocal(this);
        }
    }

    public void carryLocal(Entity root, boolean piloted) {
        if (!this.caughtIds.contains(root.getId())) return;
        Vec3 flow = current(root.position());
        double force = getPhase() == PHASE_IMPLODING ? 1.6 : 1.0;
        if (piloted) {
            double share = root instanceof LivingEntity living ? Math.max(MIN_GRIP_SHARE, 1.0 - living.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE)) : 1.0;
            root.move(MoverType.SELF, flow.scale(0.75 * share * force));
        } else {
            double grip = Math.min(0.9, OWAttacksConstants.Manta.VORTEX_GRIP * force);
            root.setDeltaMovement(root.getDeltaMovement().lerp(flow, grip));
        }
    }

    private void spawnCurrentParticles() {
        double height = getVortexHeight();
        double turn = this.tickCount * 0.35;
        double birth = birthFactor();
        for (int i = 0; i < CLIENT_BUBBLES; i++) {
            double ratio = this.random.nextDouble();
            if (ratio > birth) continue;
            double angle = turn + ratio * 9.0 + (i % 3) * Math.PI * 2.0 / 3.0 + this.random.nextDouble() * 0.4;
            double radius = radiusAt(height, ratio) * (0.55 + 0.4 * this.random.nextDouble());
            double x = this.getX() + Math.cos(angle) * radius;
            double z = this.getZ() + Math.sin(angle) * radius;
            double speed = 0.32;
            this.level().addParticle(OWSkinFx.tint(this, ParticleTypes.BUBBLE), x, this.getY() + ratio * height, z,
                    -Math.sin(angle) * speed - Math.cos(angle) * 0.06, -0.03, Math.cos(angle) * speed - Math.sin(angle) * 0.06);
        }
        if (this.tickCount % 2 == 1) spawnSurfaceFoam(height, turn);
    }

    private void spawnSurfaceFoam(double height, double turn) {
        double y = this.getY() + height;
        if (this.level().getFluidState(BlockPos.containing(this.getX(), y + 0.3, this.getZ())).is(FluidTags.WATER)) return;
        for (int i = 0; i < 6; i++) {
            double angle = turn + i * Math.PI / 3.0;
            double radius = radiusAt(height, 1.0) * (0.5 + 0.5 * this.random.nextDouble());
            this.level().addParticle(OWSkinFx.tint(this, ParticleTypes.SPLASH), this.getX() + Math.cos(angle) * radius, y + 0.1, this.getZ() + Math.sin(angle) * radius,
                    -Math.sin(angle) * 0.3, 0.1, Math.cos(angle) * 0.3);
        }
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return reach();
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 128.0 * 128.0;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    public int getPhase() { return this.entityData.get(PHASE); }

    public int getOwnerId() { return this.entityData.get(OWNER_ID); }

    public float getVortexHeight() { return this.entityData.get(HEIGHT); }

    public float implosion(float partialTick) {
        if (getPhase() == PHASE_SPINNING) return 0f;
        if (getPhase() == PHASE_BURST) return 1f;
        return Mth.clamp((this.phaseTick + partialTick) / OWAttacksConstants.Manta.VORTEX_IMPLODE_TICKS, 0f, 1f);
    }
}
