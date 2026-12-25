package net.tiew.operationWild.entity.misc;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.core.OWUtils;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.animals.aquatic.WalrusEntity;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import net.tiew.operationWild.entity.bosses.OWBossTarget;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import net.tiew.operationWild.entity.skin.OWSkinFx;
import net.tiew.operationWild.entity.skin.OWSkinFxSource;

public class WalrusIceSpikeEntity extends Entity implements OWBossTarget, OWSkinFxSource {

    @Override
    public Entity skinFxSource() {
        return this.owner != null ? this.owner : this.level().getEntity(this.entityData.get(OWNER_ID));
    }


    public static final float WIDTH = 1.45f;
    public static final float MODEL_HEIGHT = 3.4f;
    public static final int VARIANTS = 3;
    public static final int CRACK_STAGES = 3;
    public static final int RISE_TICKS = 8;
    public static final int MELT_TICKS = 20;

    private static final int FLASH_TICKS = 8;
    private static final int SHAKE_TICKS = 8;

    private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(WalrusIceSpikeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> HEIGHT = SynchedEntityData.defineId(WalrusIceSpikeEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> HEALTH = SynchedEntityData.defineId(WalrusIceSpikeEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> HITS = SynchedEntityData.defineId(WalrusIceSpikeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> MELTING = SynchedEntityData.defineId(WalrusIceSpikeEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> OWNER_ID = SynchedEntityData.defineId(WalrusIceSpikeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> PRIMED = SynchedEntityData.defineId(WalrusIceSpikeEntity.class, EntityDataSerializers.BOOLEAN);

    private @Nullable WalrusEntity owner;
    private Vec3 outward = new Vec3(0, 0, 1);
    private int meltTick = 0;
    private int shatterIn = -1;
    private @Nullable Set<Integer> shatterStruck;

    private int clientHits = 0;
    private int shakeTicks = 0;
    private int clientMelt = 0;

    public WalrusIceSpikeEntity(EntityType<? extends WalrusIceSpikeEntity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.blocksBuilding = true;
    }

    public static WalrusIceSpikeEntity spawn(ServerLevel level, WalrusEntity owner, Vec3 at, Vec3 outward, float height) {
        WalrusIceSpikeEntity spike = new WalrusIceSpikeEntity(OWEntityRegistry.WALRUS_ICE_SPIKE.get(), level);
        spike.owner = owner;
        spike.entityData.set(OWNER_ID, owner.getId());
        spike.outward = outward;
        spike.entityData.set(VARIANT, level.random.nextInt(VARIANTS));
        spike.entityData.set(HEIGHT, height);
        spike.entityData.set(HEALTH, OWAttacksConstants.Walrus.SPIKE_HEALTH);
        spike.moveTo(at.x, at.y, at.z, (float) Math.toDegrees(Math.atan2(-outward.x, outward.z)), 0f);
        spike.refreshDimensions();
        level.addFreshEntity(spike);
        spike.burstOut(level);
        return spike;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(VARIANT, 0);
        builder.define(HEIGHT, MODEL_HEIGHT);
        builder.define(HEALTH, OWAttacksConstants.Walrus.SPIKE_HEALTH);
        builder.define(HITS, 0);
        builder.define(MELTING, false);
        builder.define(PRIMED, false);
        builder.define(OWNER_ID, -1);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (HEIGHT.equals(accessor)) refreshDimensions();
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return EntityDimensions.fixed(WIDTH, getSpikeHeight() * 0.92f);
    }

    private void burstOut(ServerLevel level) {
        double y = this.getY() + 0.1;
        level.sendParticles(OWSkinFx.tint(this, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState())),
                this.getX(), y, this.getZ(), 26, 0.5, 0.15, 0.5, 0.25);
        level.sendParticles(OWSkinFx.tint(this, ParticleTypes.SNOWFLAKE), this.getX(), y + 0.4, this.getZ(), 14, 0.5, 0.5, 0.5, 0.08);
        level.sendParticles(OWSkinFx.tint(this, ParticleTypes.POOF), this.getX(), y, this.getZ(), 5, 0.5, 0.05, 0.5, 0.04);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GLASS_BREAK, SoundSource.NEUTRAL, 0.8f, 0.5f + this.random.nextFloat() * 0.2f);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_HURT_FREEZE, SoundSource.NEUTRAL, 0.7f, 0.6f);

        if (owner == null) return;
        AABB box = new AABB(this.position(), this.position()).inflate(1.15, 0, 1.15).expandTowards(0, getSpikeHeight(), 0).expandTowards(0, -0.5, 0);
        float damage = owner.getCombatDamage() * OWAttacksConstants.Walrus.SPIKE_RISE_DAMAGE;
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box)) {
            if (!canHarm(target)) continue;
            if (!target.hurt(this.damageSources().mobAttack(owner), damage)) continue;
            OWUtils.launchResisted(owner, target, outward.x * 0.5, OWAttacksConstants.Walrus.SPIKE_LAUNCH, outward.z * 0.5);
            target.hurtMarked = true;
            chill(target, 60);
        }
    }

    private boolean canHarm(LivingEntity target) {
        if (!target.isAlive() || target.isSpectator()) return false;
        if (target instanceof Player player && player.isCreative()) return false;
        return owner == null || !owner.isWallAlly(target);
    }

    private void chill(LivingEntity target, int ticks) {
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, OWAttacksConstants.Walrus.SPIKE_SLOW_AMPLIFIER, false, true), owner);
        if (target.canFreeze()) {
            target.setTicksFrozen(Math.min(target.getTicksRequiredToFreeze() + 60, target.getTicksFrozen() + ticks));
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel level)) {
            tickClient();
            return;
        }

        if (owner == null || owner.isRemoved() || !owner.isAlive()) {
            if (!isMelting()) melt();
        }
        if (shatterIn >= 0 && --shatterIn < 0) {
            shatter(level);
            return;
        }
        if (isMelting()) {
            if (++meltTick >= MELT_TICKS) this.discard();
            return;
        }
        if (this.tickCount >= OWAttacksConstants.Walrus.WALL_DURATION_TICKS) {
            melt();
            return;
        }
        if (this.tickCount % 10 == 0) tickFrost(level);
    }

    private void tickFrost(ServerLevel level) {
        double reach = OWAttacksConstants.Walrus.SPIKE_CHILL_REACH;
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(reach, 0.5, reach))) {
            if (canHarm(target)) chill(target, 40);
        }
        level.sendParticles(OWSkinFx.tint(this, ParticleTypes.SNOWFLAKE), this.getX(), this.getY() + getSpikeHeight() * 0.5, this.getZ(),
                1, 0.5, getSpikeHeight() * 0.3, 0.5, 0.01);
    }

    private void tickClient() {
        int hits = this.entityData.get(HITS);
        if (hits > clientHits) shakeTicks = SHAKE_TICKS;
        clientHits = hits;
        if (shakeTicks > 0) shakeTicks--;
        if (isMelting()) clientMelt++;
    }

    public void melt() {
        if (isMelting()) return;
        this.entityData.set(MELTING, true);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.NEUTRAL, 0.5f, 0.6f);
    }

    public void prime(int delay, Set<Integer> struck) {
        if (shatterIn >= 0 || isMelting()) return;
        this.shatterIn = delay;
        this.shatterStruck = struck;
        this.entityData.set(PRIMED, true);
    }

    private void shatter(ServerLevel level) {
        Vec3 from = this.position().add(0, getSpikeHeight() * 0.45, 0);
        for (int i = 0; i < 34; i++) {
            double spread = 0.55;
            level.sendParticles(OWSkinFx.tint(this, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BLUE_ICE.defaultBlockState())),
                    from.x, from.y + (this.random.nextDouble() - 0.5) * getSpikeHeight() * 0.8, from.z, 0,
                    outward.x + (this.random.nextDouble() - 0.5) * spread, 0.15 + this.random.nextDouble() * 0.25,
                    outward.z + (this.random.nextDouble() - 0.5) * spread, 1.1);
        }
        for (int i = 0; i < 12; i++) {
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.SNOWFLAKE), from.x, from.y, from.z, 0,
                    outward.x + (this.random.nextDouble() - 0.5) * 0.6, (this.random.nextDouble() - 0.4) * 0.4,
                    outward.z + (this.random.nextDouble() - 0.5) * 0.6, 0.5);
        }
        level.sendParticles(ParticleTypes.EXPLOSION, from.x, from.y, from.z, 1, 0, 0, 0, 0);
        level.playSound(null, from.x, from.y, from.z, SoundEvents.GLASS_BREAK, SoundSource.NEUTRAL, 1.4f, 0.6f + this.random.nextFloat() * 0.2f);
        level.playSound(null, from.x, from.y, from.z, SoundEvents.TRIDENT_HIT, SoundSource.NEUTRAL, 0.8f, 1.3f);

        if (owner != null) strikeForward(level, from);
        this.discard();
    }

    private void strikeForward(ServerLevel level, Vec3 from) {
        double reach = OWAttacksConstants.Walrus.SHATTER_REACH;
        float strength = Mth.lerp(getHealthRatio(), OWAttacksConstants.Walrus.SHATTER_DAMAGE_MIN, OWAttacksConstants.Walrus.SHATTER_DAMAGE_MAX);
        float damage = owner.getCombatDamage() * strength;
        AABB box = this.getBoundingBox().inflate(reach, 1.0, reach);

        net.tiew.operationWild.entity.bosses.OWBossStrikes.strike(owner, this.getBoundingBox().expandTowards(outward.scale(reach)), damage * 0.35f);

        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box)) {
            if (!canHarm(target)) continue;
            Vec3 to = target.getBoundingBox().getCenter().subtract(from);
            double distance = to.horizontalDistance();
            if (distance > reach + target.getBbWidth() * 0.5) continue;
            boolean ahead = distance < 0.8 || (to.x * outward.x + to.z * outward.z) / distance >= OWAttacksConstants.Walrus.SHATTER_CONE_COS;
            if (!ahead) continue;
            if (shatterStruck != null && !shatterStruck.add(target.getId())) continue;
            if (!target.hurt(this.damageSources().mobAttack(owner), damage)) continue;
            OWUtils.launchResisted(owner, target, outward.x * 0.9, 0.35, outward.z * 0.9);
            target.hurtMarked = true;
            chill(target, 100);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.isInvulnerableTo(source) || isMelting()) return false;
        if (!(this.level() instanceof ServerLevel)) return true;
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            this.discard();
            return true;
        }
        Entity attacker = source.getEntity();
        if (attacker != null && owner != null && owner.isWallAlly(attacker)) return false;
        absorb(amount);
        return true;
    }

    public void absorb(float amount) {
        if (!(this.level() instanceof ServerLevel level) || isMelting() || this.isRemoved() || amount <= 0f) return;
        float left = this.entityData.get(HEALTH) - amount;
        this.entityData.set(HITS, this.entityData.get(HITS) + 1);
        if (left <= 0f) {
            breakApart(level);
            return;
        }
        this.entityData.set(HEALTH, left);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GLASS_HIT, SoundSource.NEUTRAL, 1.0f, 0.6f + this.random.nextFloat() * 0.2f);
        level.sendParticles(OWSkinFx.tint(this, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState())),
                this.getX(), this.getY() + getSpikeHeight() * 0.5, this.getZ(), 8, 0.4, getSpikeHeight() * 0.25, 0.4, 0.1);
    }

    private void breakApart(ServerLevel level) {
        double middle = this.getY() + getSpikeHeight() * 0.45;
        level.sendParticles(OWSkinFx.tint(this, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState())),
                this.getX(), middle, this.getZ(), 60, 0.5, getSpikeHeight() * 0.3, 0.5, 0.3);
        level.sendParticles(OWSkinFx.tint(this, ParticleTypes.SNOWFLAKE), this.getX(), middle, this.getZ(), 20, 0.6, getSpikeHeight() * 0.3, 0.6, 0.12);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GLASS_BREAK, SoundSource.NEUTRAL, 1.3f, 0.7f);

        if (owner != null) {
            double reach = OWAttacksConstants.Walrus.BREAK_REACH;
            float damage = owner.getCombatDamage() * OWAttacksConstants.Walrus.BREAK_DAMAGE;
            for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(reach, 0.5, reach))) {
                if (!canHarm(target) || !target.hurt(this.damageSources().mobAttack(owner), damage)) continue;
                chill(target, 60);
            }
        }
        this.discard();
    }

    @Override
    public Entity strikeGroup() {
        return this;
    }

    @Override
    public int strikePriority() {
        return 0;
    }

    @Override
    public boolean canBeCollidedWith() {
        return this.isAlive() && !isMelting();
    }

    @Override
    public boolean isPickable() {
        return !this.isRemoved() && !isMelting();
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(Blocks.PACKED_ICE);
    }

    public float riseProgress(float partialTick) {
        float t = Mth.clamp((this.tickCount + partialTick) / RISE_TICKS, 0f, 1f);
        float overshoot = 1.9f;
        float u = t - 1f;
        return 1f + (overshoot + 1f) * u * u * u + overshoot * u * u;
    }

    public float meltProgress(float partialTick) {
        return isMelting() ? Mth.clamp((clientMelt + partialTick) / MELT_TICKS, 0f, 1f) : 0f;
    }

    public float birthFlash(float partialTick) {
        return 1f - Mth.clamp((this.tickCount + partialTick) / FLASH_TICKS, 0f, 1f);
    }

    public float shake(float partialTick) {
        return Math.max(0f, shakeTicks - partialTick) / SHAKE_TICKS;
    }

    public int crackStage() {
        return Mth.clamp((int) ((1f - getHealthRatio()) * (CRACK_STAGES + 1)), 0, CRACK_STAGES);
    }

    public float getHealthRatio() {
        return Mth.clamp(this.entityData.get(HEALTH) / OWAttacksConstants.Walrus.SPIKE_HEALTH, 0f, 1f);
    }

    public float getSpikeHeight() { return this.entityData.get(HEIGHT); }

    public int getVariant() { return Math.floorMod(this.entityData.get(VARIANT), VARIANTS); }

    public boolean isMelting() { return this.entityData.get(MELTING); }

    public boolean isPrimed() { return this.entityData.get(PRIMED); }

    public boolean isStanding() { return !this.isRemoved() && !isMelting() && shatterIn < 0; }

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
}
