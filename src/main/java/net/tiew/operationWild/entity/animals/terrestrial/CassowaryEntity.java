package net.tiew.operationWild.entity.animals.terrestrial;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import net.tiew.operationWild.client.OWClientHooks;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.core.OWTags;
import net.tiew.operationWild.effect.OWEffects;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.OWSaddleShield;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import net.tiew.operationWild.entity.attacks.OWPistePassives;
import net.tiew.operationWild.entity.breakout.OWBreakLevel;
import net.tiew.operationWild.entity.config.IOWEntity;
import net.tiew.operationWild.entity.config.IOWRideable;
import net.tiew.operationWild.entity.config.IOWTamable;
import net.tiew.operationWild.entity.config.OWEntityConfig;
import net.tiew.operationWild.entity.config.OWTargetLists;
import net.tiew.operationWild.entity.goals.NapGoal;
import net.tiew.operationWild.entity.goals.global.OWBreedGoal;
import net.tiew.operationWild.entity.goals.global.OWRandomLookAroundGoal;
import net.tiew.operationWild.entity.taming.OWSedationImpact;
import net.tiew.operationWild.entity.variants.CassowaryVariant;
import net.tiew.operationWild.item.OWItems;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import net.tiew.operationWild.entity.skin.OWSkinFx;

public class CassowaryEntity extends OWEntity implements IOWEntity, IOWTamable, IOWRideable {
    // ==================================================
    //              CONSTANTES PRINCIPALES
    // ==================================================

    public static final double TAMING_EXPERIENCE = 130.0;
    public static final int MAX_SOMNOLENCE = 1500;
    public static final int SOMNOLENCE_LOSS_INTERVAL = 2;
    public static final int SOMNOLENCE_LOSS_INTERVAL_ASLEEP = 3;
    public static final int FOOD_WANTED_MIN = 7;
    public static final int FOOD_WANTED_MAX = 12;
    public static final int ENTITY_COLOR = 0x474C57;
    public static final int DEFAULT_SKIN_INDEX = 1;
    public static final int NAP_TRANSITION_TICKS = 30;

    public static final double BASE_HEALTH = 26.0;
    public static final double BASE_DAMAGE = 8.0;
    public static final double BASE_SPEED = 0.20;

    private static final float MAX_VITAL_ENERGY = 300f;
    private static final float ROTATION_SPEED = 0.30f;
    private static final float AI_STEP_JUMP_FACTOR = 0.45f;
    private static final double CHASE_SPEED_MODIFIER = 2.4;
    private static final double HOP_LIFT = 0.5;
    private static final double HOP_FORWARD = 0.42;
    private static final double HOP_STANDING_FORWARD = 0.12;
    private static final double HOP_RUN_BOOST = 1.35;
    private static final double HOP_AIR_GRAVITY = 0.075;
    private static final double HOP_AIR_DRAG = 0.985;
    private static final double HOP_AIR_STEER = 0.018;
    private static final double HOP_AIR_MAX_STEER_SPEED = 0.55;
    private static final int HOP_COOLDOWN_TICKS = 8;
    private static final double JUMP_POSE_RISE = 0.3;
    private static final int JUMP_POSE_FALL_TICKS = 6;
    private static final float JUMP_BLEND_STEP = 0.34f;
    private static final float FULL_CHARGE_SPEED_BONUS = 0.2f;
    private static final double RIDER_SEAT_HEIGHT = 0.95;
    private static final double RIDER_SEAT_FORWARD = -0.5 / 16.0;
    private static final int SEDATION_WAKE_TICKS = 50;
    private static final int SIT_TRANSITION_TICKS = 20;
    private static final int IDLE_GESTURE_MIN_DELAY = 400;
    private static final int IDLE_GESTURE_MAX_DELAY = 900;
    private static final int PREEN_GESTURE_TICKS = 80;
    private static final int BOOM_GESTURE_TICKS = 60;

    private static final EntityDataAccessor<Integer> DATA_INITIAL_VARIANT = SynchedEntityData.defineId(CassowaryEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> RAPTOR_STRIDE_TICKS = SynchedEntityData.defineId(CassowaryEntity.class, EntityDataSerializers.INT);

    // ==================================================
    //             COMPTEURS ET ANIMATIONS
    // ==================================================

    public final AnimationState idleGestureAnimationState = new AnimationState();
    public final AnimationState boomAnimationState = new AnimationState();
    public final AnimationState napInState = new AnimationState();
    public final AnimationState napOutState = new AnimationState();
    public final AnimationState jumpAnimationState = new AnimationState();

    private int idleGestureCooldown = IDLE_GESTURE_MIN_DELAY;
    private int idleGestureTicks = 0;
    private int boomGestureTicks = 0;

    // ==================================================
    //                VARIABLES PROPRES
    // ==================================================

    public volatile float bodyAnimY = 0f;

    private boolean hopAirborne = false;
    private boolean hopJumpWasDown = false;
    private int hopAirTicks = 0;
    private int hopCooldown = 0;
    private Vec3 hopVelocity = Vec3.ZERO;
    private long lastStepSoundMs = 0L;
    private boolean jumpPoseAirborne = false;
    private int jumpPoseAirTicks = 0;
    private float jumpBlend = 0f;
    private float jumpBlendO = 0f;

    // ==================================================
    //            INTELLIGENCE ARTIFICIELLE
    // ==================================================

    public CassowaryEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, BASE_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, BASE_SPEED)
                .add(Attributes.FOLLOW_RANGE, 36.0D)
                .add(Attributes.ATTACK_DAMAGE, BASE_DAMAGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.3D)
                .add(Attributes.JUMP_STRENGTH, 1.0D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();

        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new CassowaryMeleeAttackGoal());
        this.goalSelector.addGoal(5, new NapGoal(this, 1f, 800, true));
        this.goalSelector.addGoal(10, new OWBreedGoal(this, 1.0D));
        this.goalSelector.addGoal(10, new RandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(11, new OWRandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_INITIAL_VARIANT, CassowaryVariant.DEFAULT.getId());
        builder.define(RAPTOR_STRIDE_TICKS, 0);
    }

    // ==================================================
    //               MÉTHODES PRINCIPALES
    // ==================================================

    @Override
    public int getEntityColor() {
        return ENTITY_COLOR;
    }

    @Override
    public float getTheoreticalScale() {
        return 7f;
    }

    @Override
    public double getTamingExperience() {
        return TAMING_EXPERIENCE;
    }

    @Override
    public boolean hasSedationAnimations() {
        return true;
    }

    @Override
    public int sedationWakeTicks() {
        return SEDATION_WAKE_TICKS;
    }

    @Override
    public List<EntityType<?>> getValidTamingProjectiles() {
        return List.of(OWEntityRegistry.TRANQUILIZER_ARROW.get(), OWEntityRegistry.TRANQUILIZER_WOODEN_STINGER.get(),
                OWEntityRegistry.SLINGSHOT_PROJECTILE.get(), OWEntityRegistry.TRANQUILIZER_DART.get());
    }

    @Override
    public float sedatedFleeSpeed() {
        return 6f;
    }

    @Override
    public int blockBreakLevel() {
        return OWBreakLevel.WOOD;
    }

    @Override
    public int asleepSomnolenceLossInterval() {
        return SOMNOLENCE_LOSS_INTERVAL_ASLEEP;
    }

    @Override
    public OWEntityConfig.Archetypes getArchetype() {
        return OWEntityConfig.Archetypes.ASSASSIN;
    }

    @Override
    public OWEntityConfig.Diet getDiet() {
        return OWEntityConfig.Diet.OMNIVOROUS;
    }

    @Override
    public OWEntityConfig.Temperament getTemperament() {
        return OWEntityConfig.Temperament.AGGRESSIVE;
    }

    @Override
    public List<Class<?>> getFavoriteTargets() {
        return OWTargetLists.CASSOWARY;
    }

    @Override
    public float vehicleRunSpeedMultiplier() {
        return 3.5f;
    }

    @Override
    public float vehicleWalkSpeedMultiplier() {
        return 2.0f;
    }

    @Override
    public float vehicleComboSpeedMultiplier() {
        return 3f;
    }

    @Override
    public float vehicleWaterSpeedDivider() {
        return 3f;
    }

    @Override
    public boolean canIncreasesSpeedDuringSprint() {
        return true;
    }

    @Override
    public boolean isChangeSpeedDuringCombo() {
        return false;
    }

    @Override
    public Item acceptSaddle() {
        return OWItems.CASSOWARY_SADDLE.get();
    }

    private static final List<OWSaddleShield> SADDLE_SHIELDS = List.of(
            OWSaddleShield.modelPanel("body", 0f, 6f, 1f, 0f, 0f, 0f, 6.25f, -6f, -6f, 1f, 12f, 11f),
            OWSaddleShield.modelPanel("body", 0f, 6f, 1f, 0f, 0f, 0f, -7.25f, -6f, -6f, 1f, 12f, 11f));

    @Override
    public List<OWSaddleShield> saddleShields() {
        return SADDLE_SHIELDS;
    }

    @Override
    public ResourceLocation getTamingAdvancement() {
        return OWAdvancements.CASSOWARY_TAMED_ADVANCEMENT;
    }

    @Override
    public float getMaxVitalEnergy() {
        return MAX_VITAL_ENERGY * (1f + this.getLevel() / 100f);
    }

    @Override
    public float getVitalEnergyRecuperation() {
        return 1.15f * (1 + ((float) this.getLevel() / 50));
    }

    @Override
    public boolean preferRawMeat() {
        return false;
    }

    @Override
    public boolean preferCookedMeat() {
        return false;
    }

    @Override
    public boolean preferVegetables() {
        return true;
    }

    @Override
    public boolean riderCameraFollowsBodyTilt() {
        return false;
    }

    @Override
    public float getRotationSpeed() {
        return ROTATION_SPEED;
    }

    @Override
    protected int sitTransitionTicks() {
        return SIT_TRANSITION_TICKS;
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
        return OWEntityRegistry.CASSOWARY.get().create(serverLevel);
    }

    @Override
    public boolean isFood(ItemStack itemStack) {
        return itemStack.is(OWTags.Items.CASSOWARY_FOOD);
    }

    @Override
    public Item favoriteFoodTier2() {
        return Items.SWEET_BERRIES;
    }

    @Override
    public Item favoriteFoodTier3() {
        return Items.GLOW_BERRIES;
    }

    @Override
    public float getScale() {
        return super.getScale() <= 0 ? 1f : super.getScale();
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        if (isNapping() || isSleeping()) return null;
        return SoundEvents.CHICKEN_AMBIENT;
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.CHICKEN_HURT;
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return SoundEvents.CHICKEN_DEATH;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 320;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.45f;
    }

    @Override
    public void playStepSound(BlockPos blockPos, BlockState blockState) {
    }

    private void playStepSoundFromAnimation(float pitchMod) {
        if (!this.level().isClientSide()) return;
        if (!this.onGround()) return;
        if (this.isInWater()) return;
        if (this.getDeltaMovement().horizontalDistanceSqr() < 0.0001) return;

        long now = this.stepClockMs;
        if (now - lastStepSoundMs < 120L) return;
        lastStepSoundMs = now;

        BlockState blockState = this.getBlockStateOn();
        if (blockState.isAir()) return;

        BlockPos pos = this.blockPosition();
        SoundType soundtype = blockState.getSoundType(this.level(), pos, this);
        this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), soundtype.getStepSound(), this.getSoundSource(),
                soundtype.getVolume() * 0.35F, soundtype.getPitch() * pitchMod, false);
    }

    public void onLeftFootDown() {
        playStepSoundFromAnimation(1.05f);
    }

    public void onRightFootDown() {
        playStepSoundFromAnimation(1.15f);
    }

    // ==================================================
    //             CORPS DU FONCTIONNEMENT
    // ==================================================

    @Override
    public void tick() {
        super.tick();

        // ------------ FONCTIONNEMENT GLOBAL ------------

        boolean leap = this.getComboAttack() == 3;
        createCombo(leap ? OWAttacksConstants.Cassowary.LEAP_TIME_MAX : OWAttacksConstants.Cassowary.COMBO_TIME_MAX,
                comboHitTick(),
                leap ? SoundEvents.PLAYER_ATTACK_KNOCKBACK : SoundEvents.PLAYER_ATTACK_SWEEP,
                OWAttacksConstants.Cassowary.COMBO_WIDTH, OWAttacksConstants.Cassowary.COMBO_HEIGHT,
                OWAttacksConstants.Cassowary.COMBO_REACH, this.getComboAttack() == 2,
                leap ? OWAttacksConstants.Cassowary.LEAP_KNOCKBACK : OWAttacksConstants.Cassowary.COMBO_KNOCKBACK);

        if (isPauseCombo() && leap) {
            resetCombo(0);
            actualAttackNumber = 0;
        }
        setTamingPercentage(this.foodGiven, this.foodWanted);

        if (this.level().isClientSide()) setupAnimationState();
        if (this.isInResurrection()) this.setSleeping(true);

        // ------------ FONCTIONNEMENT PROPRE ------------

        if (!this.level().isClientSide()) {
            int stride = getRaptorStrideTicks();
            if (stride > 0) this.entityData.set(RAPTOR_STRIDE_TICKS, stride - 1);
        }
    }

    private int comboHitTick() {
        return switch (this.getComboAttack()) {
            case 2 -> OWAttacksConstants.Cassowary.COMBO_HIT_TICK_2;
            case 3 -> OWAttacksConstants.Cassowary.LEAP_HIT_TICK;
            default -> OWAttacksConstants.Cassowary.COMBO_HIT_TICK_1;
        };
    }

    @Override
    public int comboCardMaxTimer() {
        return comboHitTick() + getComboPauseDelay();
    }

    @Override
    public void applyComboModification(int timeToHit) {
        super.applyComboModification(timeToHit);
        if (attackTimer != timeToHit || !(this.level() instanceof ServerLevel level)) return;

        Vec3 forward = Vec3.directionFromRotation(0f, this.getYRot());
        double reach = 1.4 * this.getScale();
        double x = this.getX() + forward.x * reach;
        double z = this.getZ() + forward.z * reach;

        if (this.getComboAttack() == 3) {
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.POOF), x, this.getY() + 0.15, z, 10, 0.5, 0.05, 0.5, 0.04);
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, x, this.getY() + 0.6, z, 1, 0.0, 0.0, 0.0, 0.0);
            level.playSound(null, x, this.getY(), z, SoundEvents.GENERIC_SMALL_FALL, SoundSource.HOSTILE, 1.0f, 0.8f);
        } else {
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.CRIT), x, this.getY() + 0.4, z, 6, 0.3, 0.15, 0.3, 0.25);
        }
    }

    @Override
    protected void onSuccessfulHit(LivingEntity entity) {
        if (this.level().isClientSide() || entity == null || !this.isTame()) return;
        if (this.getComboAttack() == 3 && OWPistePassives.has(this, OWPistePassives.RIPPER_SPUR)) {
            entity.addEffect(new MobEffectInstance(OWEffects.BLEEDING_EFFECT.getDelegate(),
                    OWAttacksConstants.Cassowary.RIPPER_SPUR_BLEED_TICKS, 0), this);
        }
        if (OWPistePassives.has(this, OWPistePassives.RAPTOR_STRIDE)) {
            this.entityData.set(RAPTOR_STRIDE_TICKS, OWAttacksConstants.Cassowary.RAPTOR_STRIDE_TICKS);
        }
    }

    @Override
    public float getRiddenSpeedVehicle(Player player) {
        float speed = super.getRiddenSpeedVehicle(player);
        if (getRaptorStrideTicks() > 0) speed *= 1f + OWAttacksConstants.Cassowary.RAPTOR_STRIDE_SPEED_BONUS;
        return speed;
    }

    @Override
    protected float acceleratedRunSpeed() {
        float speed = this.getSpeed() * (vehicleRunSpeedMultiplier() / 1.75f);
        return this.isChargeBarFull() ? speed * (1f + FULL_CHARGE_SPEED_BONUS) : speed;
    }

    @Override
    protected boolean keepsRunInertia() {
        return true;
    }

    @Override
    protected float getJumpPower() {
        if (this.getControllingPassenger() != null) return super.getJumpPower();
        return super.getJumpPower() * AI_STEP_JUMP_FACTOR;
    }

    @Override
    public void tickRidden(Player player, Vec3 travelVector) {
        super.tickRidden(player, travelVector);
        if (this.isLocalPilot()) tickHop(player);
    }

    private boolean isLocalPilot() {
        return this.level().isClientSide() && this.isControlledByLocalInstance() && this.getControllingPassenger() instanceof Player;
    }

    private boolean canHop() {
        return !this.isInWater() && !this.isInLava() && !this.isSitting() && !this.isKnockedOut() && !this.isSleeping()
                && this.isAlive() && !this.isSliding() && !this.isSlideMotionActive();
    }

    private void tickHop(Player rider) {
        if (hopCooldown > 0) hopCooldown--;
        boolean jumpDown = OWClientHooks.isJumpKeyDown();
        boolean jumpPressed = jumpDown && !hopJumpWasDown;
        hopJumpWasDown = jumpDown;

        if (!canHop()) {
            endHop();
            return;
        }

        if (!hopAirborne) {
            if (jumpPressed && this.onGround() && hopCooldown == 0 && !this.isCombo()) startHop(rider);
            return;
        }

        hopAirTicks++;
        if (this.onGround() && hopAirTicks > 1) {
            endHop();
            return;
        }

        if (this.horizontalCollision) {
            Vec3 actual = this.getDeltaMovement();
            hopVelocity = new Vec3(Math.abs(actual.x) < 1.0E-4 ? 0 : hopVelocity.x, hopVelocity.y, Math.abs(actual.z) < 1.0E-4 ? 0 : hopVelocity.z);
        }
        if (this.verticalCollision) hopVelocity = new Vec3(hopVelocity.x, Math.min(0, hopVelocity.y), hopVelocity.z);

        Vec3 forward = Vec3.directionFromRotation(0f, rider.getYRot());
        Vec3 right = new Vec3(-forward.z, 0, forward.x);
        Vec3 wish = forward.scale(rider.zza).add(right.scale(-rider.xxa));
        double vx = hopVelocity.x * HOP_AIR_DRAG;
        double vz = hopVelocity.z * HOP_AIR_DRAG;
        if (wish.lengthSqr() > 1.0E-3 && Math.sqrt(vx * vx + vz * vz) < HOP_AIR_MAX_STEER_SPEED) {
            wish = wish.normalize();
            vx += wish.x * HOP_AIR_STEER;
            vz += wish.z * HOP_AIR_STEER;
        }
        hopVelocity = new Vec3(vx, Math.max(-3.0, (hopVelocity.y - HOP_AIR_GRAVITY) * 0.98), vz);
        if (hopVelocity.horizontalDistanceSqr() > 0.01) {
            float yaw = (float) (Mth.atan2(hopVelocity.z, hopVelocity.x) * Mth.RAD_TO_DEG) - 90f;
            float turned = Mth.approachDegrees(this.getYRot(), yaw, 9f);
            this.setYRot(turned);
            this.yBodyRot = turned;
            this.yHeadRot = turned;
        }

        this.setDeltaMovement(hopVelocity);
        this.hasImpulse = true;
        this.fallDistance = 0f;
    }

    private void startHop(Player rider) {
        Vec3 look = Vec3.directionFromRotation(0f, rider.getYRot());
        double forward = rider.zza > 0 ? HOP_FORWARD * (this.isRunning() ? HOP_RUN_BOOST : 1.0) : HOP_STANDING_FORWARD;
        Vec3 current = this.getDeltaMovement();
        hopVelocity = new Vec3(current.x * 0.5 + look.x * forward, HOP_LIFT, current.z * 0.5 + look.z * forward);
        hopCooldown = HOP_COOLDOWN_TICKS;
        hopAirTicks = 0;
        hopAirborne = true;
        this.setDeltaMovement(hopVelocity);
        this.hasImpulse = true;
        this.level().playLocalSound(getX(), getY(), getZ(), SoundEvents.GOAT_LONG_JUMP, SoundSource.NEUTRAL, 0.8f, 1.2f, false);
    }

    private void endHop() {
        hopAirborne = false;
        hopAirTicks = 0;
        hopVelocity = Vec3.ZERO;
    }

    @Override
    protected boolean ownsRiddenMotion() {
        return this.isLocalPilot() && hopAirborne;
    }

    @Override
    protected void afterRiddenTick(Player player, float yawOBefore, float yawBefore, float bodyBefore) {
        if (!this.isLocalPilot() || !hopAirborne) return;
        this.yRotO = yawOBefore;
        this.setYRot(yawBefore);
        this.yBodyRot = bodyBefore;
        this.yHeadRot = this.yBodyRot;
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target != null && (isSedatedFleeing() || isNapping())) return;
        super.setTarget(target);
    }

    @Override
    public boolean hurt(DamageSource damageSource, float amount) {
        if (!this.isTame() && this.isSitting()) this.setSitting(false);
        return super.hurt(damageSource, amount);
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);
        if (!this.level().isClientSide() && this.isSaddled()) {
            this.spawnAtLocation(acceptSaddle());
        }
    }

    @Override
    public int arenaTerrainMask() {
        return net.tiew.operationWild.core.OWArena.Terrain.TERRESTRIAL.bit();
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        if (entity instanceof CassowaryEntity other && !other.isTame() && !this.isTame()) return true;
        return super.isAlliedTo(entity);
    }

    @Override
    protected double getBaseRiderYOffset() {
        return RIDER_SEAT_HEIGHT * this.getScale();
    }

    @Override
    protected float getRiderAnimYOffset() {
        return -bodyAnimY / 16.0f * this.getScale();
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction function) {
        if (!this.hasPassenger(passenger) || this.touchingUnloadedChunk()) return;

        double forward = RIDER_SEAT_FORWARD * this.getScale();
        double yaw = Math.toRadians(this.yBodyRot);
        double tilt = Math.sin(Math.toRadians(this.getBodyXRot())) * forward;
        double riderY = this.getY() + getBaseRiderYOffset() + getRiderAnimYOffset() + tilt;

        passenger.fallDistance = 0f;
        function.accept(passenger, this.getX() - Math.sin(yaw) * forward, riderY, this.getZ() + Math.cos(yaw) * forward);
        if (passenger instanceof LivingEntity living) living.yBodyRot = this.yBodyRot;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().isEmpty();
    }

    private CassowaryVariant chooseCassowaryVariant() {
        int roll = this.random.nextInt(100);
        if (roll < 20) return CassowaryVariant.BROWN;
        if (roll < 45) return CassowaryVariant.BLACK;
        return CassowaryVariant.DEFAULT;
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor levelAccessor, DifficultyInstance difficultyInstance, MobSpawnType mobSpawnType, @Nullable SpawnGroupData spawnGroupData) {
        SpawnGroupData data = super.finalizeSpawn(levelAccessor, difficultyInstance, mobSpawnType, spawnGroupData);
        if (mobSpawnType != MobSpawnType.BREEDING) {
            this.setRandomAttributes(this, BASE_HEALTH, BASE_DAMAGE, BASE_SPEED);
            this.setBaseHealth((float) BASE_HEALTH * 1.3f);
            this.setBaseDamage((float) BASE_DAMAGE);
            this.setBaseSpeed((float) BASE_SPEED);
            this.setHealth(this.getMaxHealth());

            this.setVariant(chooseCassowaryVariant());
            this.setInitialVariant(this.getVariant());
        }
        this.foodWanted = FOOD_WANTED_MIN + this.random.nextInt(FOOD_WANTED_MAX - FOOD_WANTED_MIN + 1);
        return data;
    }

    // ==================================================
    //                    ANIMATIONS
    // ==================================================

    private void setupAnimationState() {
        createIdleAnimation(true);
        createSitAnimation(true);

        boolean napPose = this.isNapping() || (this.isSleeping() && !this.hasSedationAnimations());
        createTransitionAnimation("cassowaryNapIn", napInState, napPose, NAP_TRANSITION_TICKS);
        createTransitionAnimation("cassowaryNapOut", napOutState, !napPose, NAP_TRANSITION_TICKS);

        handleIdleGestures();
        tickJumpPose();
        setupComboAnimations();
    }

    private void handleIdleGestures() {
        if (idleGestureTicks > 0 && --idleGestureTicks <= 0) this.idleGestureAnimationState.stop();
        if (boomGestureTicks > 0 && --boomGestureTicks <= 0) this.boomAnimationState.stop();
        if (!canPlayIdleGesture()) {
            stopIdleGestures();
            return;
        }
        if (idleGestureTicks > 0 || boomGestureTicks > 0 || --idleGestureCooldown > 0) return;

        idleGestureCooldown = IDLE_GESTURE_MIN_DELAY + this.random.nextInt(IDLE_GESTURE_MAX_DELAY - IDLE_GESTURE_MIN_DELAY);
        if (this.random.nextInt(3) == 0) {
            this.boomAnimationState.start(this.tickCount);
            boomGestureTicks = BOOM_GESTURE_TICKS;
            this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.RAVAGER_AMBIENT, SoundSource.NEUTRAL,
                    0.7f, 0.5f + this.random.nextFloat() * 0.08f, false);
        } else {
            this.idleGestureAnimationState.start(this.tickCount);
            idleGestureTicks = PREEN_GESTURE_TICKS;
        }
    }

    private void tickJumpPose() {
        boolean airborne = isJumpPoseAirborne();
        if (airborne && !jumpPoseAirborne) this.jumpAnimationState.start(this.tickCount);
        jumpPoseAirborne = airborne;
        jumpBlendO = jumpBlend;
        jumpBlend = Mth.clamp(jumpBlend + (airborne ? JUMP_BLEND_STEP : -JUMP_BLEND_STEP), 0f, 1f);
        if (!airborne && jumpBlend <= 0f) this.jumpAnimationState.stop();
    }

    private boolean isJumpPoseAirborne() {
        if (this.onGround() || this.isInWater() || this.isSitting() || this.isKnockedOut() || this.isSleeping() || this.isNapping()) {
            jumpPoseAirTicks = 0;
            return false;
        }
        jumpPoseAirTicks++;
        return jumpPoseAirborne || hopAirborne || this.getY() - this.yo > JUMP_POSE_RISE || jumpPoseAirTicks >= JUMP_POSE_FALL_TICKS;
    }

    public float getJumpBlend(float partialTick) {
        return Mth.lerp(partialTick, jumpBlendO, jumpBlend);
    }

    private void stopIdleGestures() {
        if (idleGestureTicks > 0) {
            idleGestureTicks = 0;
            this.idleGestureAnimationState.stop();
        }
        if (boomGestureTicks > 0) {
            boomGestureTicks = 0;
            this.boomAnimationState.stop();
        }
    }

    public boolean canPlayIdleGesture() {
        return this.getTarget() == null && !this.isNapping() && !this.isSleeping() && !this.isSitting() && !this.isMoving()
                && !this.isInWater() && !this.isCombo() && !isKnockedOut() && !this.isVehicle();
    }

    private void setupComboAnimations() {
        setupComboAnimation(1, attack1Combo, attack1ComboTimer, (int) (33 / comboSpeedMultiplier));
        setupComboAnimation(2, attack2Combo, attack2ComboTimer, (int) (30 / comboSpeedMultiplier));
        setupComboAnimation(3, attack3Combo, attack3ComboTimer, (int) (33 / comboSpeedMultiplier));
    }

    private void setupComboAnimation(int comboNumber, AnimationState animationState, int timer, int maxTimer) {
        timer = tickComboAnimation(comboNumber, animationState, timer, maxTimer, this.isCombo(comboNumber));

        switch (comboNumber) {
            case 1: attack1ComboTimer = timer; break;
            case 2: attack2ComboTimer = timer; break;
            case 3: attack3ComboTimer = timer; break;
        }
    }

    // ==================================================
    //                    ACCESSEURS
    // ==================================================

    @Override
    public void setVariant(OWEntity entity, int variant) {
        if (entity instanceof CassowaryEntity cassowary) {
            cassowary.setVariant(CassowaryVariant.byId(variant));
            cassowary.setInitialVariant(CassowaryVariant.byId(variant));
        }
    }

    public CassowaryVariant getVariant() {
        return CassowaryVariant.byId(this.getTypeVariant() & 255);
    }

    public void setVariant(CassowaryVariant variant) {
        this.entityData.set(VARIANT, variant.getId() & 255);
    }

    @Override
    public void changeSkin(int skinIndex, boolean playingEffects) {
        super.changeSkin(skinIndex, playingEffects);
        this.setVariant(getInitialVariant());
    }

    @Override
    public void changeSkinSilent(int skinIndex) {
        changeSkin(skinIndex, false);
    }

    @Override
    public int getInitialTypeVariant() { return this.getInitialVariant().getId(); }

    public CassowaryVariant getInitialVariant() {
        return CassowaryVariant.byId(this.entityData.get(DATA_INITIAL_VARIANT));
    }

    public void setInitialVariant(CassowaryVariant variant) {
        this.entityData.set(DATA_INITIAL_VARIANT, variant.getId());
    }

    public int getRaptorStrideTicks() { return this.entityData.get(RAPTOR_STRIDE_TICKS); }

    // ==================================================
    //               DONNÉES SAUVEGARDÉES
    // ==================================================

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("getInitialVariant", this.getInitialVariant().getId());
        tag.putInt("Variant", this.getTypeVariant());
        tag.putInt("foodGiven", this.foodGiven);
        tag.putInt("foodWanted", this.foodWanted);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(DATA_INITIAL_VARIANT, tag.getInt("getInitialVariant"));
        this.entityData.set(VARIANT, tag.getInt("Variant"));
        this.foodGiven = tag.getInt("foodGiven");
        this.foodWanted = tag.getInt("foodWanted");
        if (this.getSkinIndex() != 0) { this.nbtRestoring = true; this.changeSkin(this.getSkinIndex(), false); this.nbtRestoring = false; }
    }

    @Override
    protected int getDefaultSkinIndex() { return DEFAULT_SKIN_INDEX; }

    private static final List<OWSedationImpact> SEDATION_IMPACTS = List.of(
            new OWSedationImpact(12, 0f, 0f, 0.7f),
            new OWSedationImpact(20, 0f, 10f, 0.4f)
    );

    @Override
    public List<OWSedationImpact> sedationImpacts() {
        return SEDATION_IMPACTS;
    }

    @Override
    protected int experienceRewardMin() {
        return 2;
    }

    @Override
    protected int experienceRewardMax() {
        return 5;
    }

    class CassowaryMeleeAttackGoal extends MeleeAttackGoal {

        public CassowaryMeleeAttackGoal() {
            super(CassowaryEntity.this, CHASE_SPEED_MODIFIER, true);
        }

        @Override
        public boolean canUse() {
            if (CassowaryEntity.this.isSedatedFleeing()) return false;
            return super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            if (CassowaryEntity.this.isSedatedFleeing()) return false;
            return super.canContinueToUse();
        }

        @Override
        public void start() {
            super.start();
            CassowaryEntity.this.setRunning(true);
        }

        @Override
        public void stop() {
            super.stop();
            CassowaryEntity.this.setRunning(false);
        }

        @Override
        protected boolean canPerformAttack(LivingEntity entity) {
            double reach = 2.4;
            return this.isTimeToAttack()
                    && this.mob.distanceToSqr(entity) <= reach * reach
                    && this.mob.getSensing().hasLineOfSight(entity);
        }

        @Override
        protected void checkAndPerformAttack(LivingEntity target) {
            if (this.mob.hasEffect(OWEffects.FRACTURE.getDelegate())) return;
            if (!this.canPerformAttack(target)) return;

            if (!CassowaryEntity.this.isCombo()) {
                CassowaryEntity.this.setCombo(true, 1);
            } else if (CassowaryEntity.this.isPauseCombo()) {
                CassowaryEntity.this.playerContinueCombo = true;
            }
        }
    }

    @Override
    public boolean checkSpawnRules(net.minecraft.world.level.LevelAccessor level, MobSpawnType spawnType) {
        return true;
    }
}
