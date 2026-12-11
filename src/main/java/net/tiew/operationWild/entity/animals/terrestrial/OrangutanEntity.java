package net.tiew.operationWild.entity.animals.terrestrial;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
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
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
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
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.core.OWTags;
import net.tiew.operationWild.core.OWUtils;
import net.tiew.operationWild.effect.OWEffects;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.OWSaddleShield;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import net.tiew.operationWild.entity.breakout.OWBreakLevel;
import net.tiew.operationWild.entity.config.IOWEntity;
import net.tiew.operationWild.entity.config.IOWRideable;
import net.tiew.operationWild.entity.config.IOWTamable;
import net.tiew.operationWild.entity.config.OWEntityConfig;
import net.tiew.operationWild.entity.goals.NapGoal;
import net.tiew.operationWild.entity.goals.orangutan.OrangutanCuriousThiefGoal;
import net.tiew.operationWild.entity.misc.OrangutanCanopy;
import net.tiew.operationWild.entity.goals.global.OWBreedGoal;
import net.tiew.operationWild.entity.goals.global.OWRandomLookAroundGoal;
import net.tiew.operationWild.entity.taming.OWSedationImpact;
import net.tiew.operationWild.entity.variants.OrangutanVariant;
import net.tiew.operationWild.item.OWItems;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.List;

public class OrangutanEntity extends OWEntity implements IOWEntity, IOWTamable, IOWRideable {
    // ==================================================
    //              CONSTANTES PRINCIPALES
    // ==================================================

    public static final double TAMING_EXPERIENCE = 150.0;
    public static final int MAX_SOMNOLENCE = 4000;
    public static final int SOMNOLENCE_LOSS_INTERVAL = 1;
    public static final int FOOD_WANTED_MIN = 8;
    public static final int FOOD_WANTED_MAX = 13;
    public static final int ENTITY_COLOR = 0xa1563a;
    public static final int DEFAULT_SKIN_INDEX = 1;
    public static final int NAP_TRANSITION_TICKS = 30;

    public static final double BASE_HEALTH = 30.0;
    public static final double BASE_DAMAGE = 7.0;
    public static final double BASE_SPEED = 0.18;

    private static final float MAX_VITAL_ENERGY = 320f;
    private static final float WILD_ROTATION_SPEED = 0.2f;
    private static final float RIDDEN_ROTATION_SPEED = 0.25f;
    private static final double RIDER_HEIGHT_FACTOR = 0.9;
    private static final float BANK_MAX_ANGLE = 14f;
    private static final float RIDDEN_BANK_REFERENCE_YAW_RATE = 6f;
    private static final float WILD_BANK_REFERENCE_YAW_RATE = 5f;
    private static final float MODEL_ORIGIN_Y = 1.501f;
    public static final Vector3f RIDER_FEET_IN_BODY = new Vector3f(0f, -1f / 16f, -5f / 16f);
    private static final Vector3f REST_RIDER_FEET_MODEL = new Vector3f(0f, 9f / 16f, -5f / 16f);
    private static final int SEDATION_WAKE_TICKS = 50;
    private static final int SIT_TRANSITION_TICKS = 20;
    private static final float AI_STEP_JUMP_FACTOR = 0.45f;
    private static final int IDLE_GESTURE_MIN_DELAY = 300;
    private static final int IDLE_GESTURE_MAX_DELAY = 750;
    private static final int IDLE_GESTURE_TICKS = 80;
    private static final int EAT_GESTURE_TICKS = 70;
    private static final int STAND_UP_TICKS = 20;
    private static final int STANDING_TICKS = 90;
    private static final int STAND_DOWN_TICKS = 20;
    private static final double SWEEP_LIFT = 0.38;
    private static final double KICK_LIFT = 0.55;

    private static final int CANOPY_FALL_GRACE_TICKS = 14;
    private static final float CANOPY_SAFE_FALL = 4.0f;
    private static final double CANOPY_STEP_DISTANCE = 0.9;
    private static final double CLIMB_CYCLE_BLOCKS = 1.6;
    private static final double HANG_CYCLE_BLOCKS = 1.8;
    private static final float CANOPY_BLEND_SPEED = 0.25f;
    private static final float CANOPY_MOVE_BLEND_SPEED = 0.2f;
    private static final double CLIMB_SIDE_CYCLE_BLOCKS = 1.4;
    private static final float CLIMB_SIDE_BLEND_SPEED = 0.15f;
    private static final double CANOPY_MOVING_SPEED = 0.025;
    private static final int FLIP_TICKS = 15;
    private static final int MANTLE_TICKS = 9;
    private static final int LAND_TICKS = 10;

    private static final EntityDataAccessor<Integer> DATA_INITIAL_VARIANT = SynchedEntityData.defineId(OrangutanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_CANOPY_MODE = SynchedEntityData.defineId(OrangutanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_CANOPY_FACE = SynchedEntityData.defineId(OrangutanEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_CANOPY_EVENT = SynchedEntityData.defineId(OrangutanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_GRAB_PHASE = SynchedEntityData.defineId(OrangutanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_GRAB_TARGET = SynchedEntityData.defineId(OrangutanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_GRAB_TIMEOUT = SynchedEntityData.defineId(OrangutanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_LEAP_STATE = SynchedEntityData.defineId(OrangutanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_FRACAS_TICKS = SynchedEntityData.defineId(OrangutanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_ULTIMATE_KILLS = SynchedEntityData.defineId(OrangutanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<ItemStack> DATA_MOUTH_ITEM = SynchedEntityData.defineId(OrangutanEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<Integer> DATA_GREETING = SynchedEntityData.defineId(OrangutanEntity.class, EntityDataSerializers.INT);
    private static final int MOUTH_ITEM_MIN_TICKS = 2400;
    private static final int MOUTH_ITEM_MAX_TICKS = 3600;
    private static final int WILD_LEAP_FALL_GRACE_TICKS = 200;

    public static final int GRAB_NONE = 0;
    public static final int GRAB_REACH = 1;
    public static final int GRAB_HOLD = 2;
    public static final int GRAB_SLAM = 3;
    public static final int GRAB_THROW = 4;
    public static final int LEAP_NONE = 0;
    public static final int LEAP_CHARGING = 1;
    public static final int LEAP_AIR = 2;
    public static final int LEAP_DIVE = 3;
    public static final int LEAP_IMPACT = 4;
    public static final int GRAB_ACTION_START = 0;
    public static final int GRAB_ACTION_SLAM = 1;
    public static final int GRAB_ACTION_THROW = 2;
    private static final double HOLD_NECK_HEIGHT = 2.1;
    private static final double HOLD_SHOULDER_HEIGHT = 1.5;
    private static final double HOLD_GAP = 0.3;
    private static final float GRAB_RIDDEN_SPEED_FACTOR = 0.45f;
    private static final int LEAP_MAX_AIR_TICKS = 200;

    // ==================================================
    //             COMPTEURS ET ANIMATIONS
    // ==================================================

    public final AnimationState idleGestureAnimationState = new AnimationState();
    public final AnimationState eatGestureAnimationState = new AnimationState();
    public final AnimationState standUpAnimationState = new AnimationState();
    public final AnimationState standingAnimationState = new AnimationState();
    public final AnimationState standDownAnimationState = new AnimationState();
    public final AnimationState napInState = new AnimationState();
    public final AnimationState napOutState = new AnimationState();
    public final AnimationState canopyFlipState = new AnimationState();
    public final AnimationState canopySideFlipState = new AnimationState();
    public final AnimationState canopyMantleState = new AnimationState();
    public final AnimationState canopyLandState = new AnimationState();
    public final AnimationState grabReachState = new AnimationState();
    public final AnimationState grabHoldState = new AnimationState();
    public final AnimationState grabSlamLeftState = new AnimationState();
    public final AnimationState grabSlamRightState = new AnimationState();
    public final AnimationState grabThrowState = new AnimationState();
    public final AnimationState leapChargeState = new AnimationState();
    public final AnimationState heelDiveState = new AnimationState();
    public final AnimationState heelImpactState = new AnimationState();
    public final AnimationState fracasAnimationState = new AnimationState();

    private int canopyFlipTicks = 0;
    private int canopyMantleTicks = 0;
    private int canopyLandTicks = 0;
    private int idleGestureCooldown = IDLE_GESTURE_MIN_DELAY;
    private int idleGestureTicks = 0;
    private int standPhase = 0;
    private int standTicks = 0;

    // ==================================================
    //                VARIABLES PROPRES
    // ==================================================

    public volatile Matrix4f boneMatrix = null;

    private final OrangutanCanopy canopy = new OrangutanCanopy(this);
    private int canopyFallGrace = 0;
    private int canopyEventSeq = 0;
    private boolean wildClimbing = false;
    private boolean wildScriptedClimb = false;
    private boolean greetingPlayed = false;
    private int mouthItemTicks = 0;
    private float climbBlend, climbBlendO, hangBlend, hangBlendO, leapBlend, leapBlendO, canopyMoveBlend, canopyMoveBlendO;
    private double canopyDistance, canopyDistanceO, canopyStepAccumulator;
    private double climbRise, climbRiseO, climbSide, climbSideO;
    private float climbSideRight, climbSideRightO, climbSideLeft, climbSideLeftO;
    private int grabPhaseTicks = 0;
    private int grabHoldTicks = 0;
    private int grabCooldown = 0;
    private int leapAirTicks = 0;
    private double leapApexY = 0;
    private int leapImpactTicks = 0;
    private int localLeapAirTicks = 0;
    private int heelImpactStartTick = 0;
    private int grabThrowStartTick = 0;
    private Vec3 fracasDirection = Vec3.ZERO;
    private Vec3 fracasOrigin = Vec3.ZERO;
    private final java.util.Set<Integer> fracasHits = new java.util.HashSet<>();

    // ==================================================
    //            INTELLIGENCE ARTIFICIELLE
    // ==================================================

    public OrangutanEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, BASE_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, BASE_SPEED)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.ATTACK_DAMAGE, BASE_DAMAGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5D)
                .add(Attributes.JUMP_STRENGTH, 1.0D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();

        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new OrangutanMeleeAttackGoal());
        this.goalSelector.addGoal(4, new OrangutanCuriousThiefGoal(this));
        this.goalSelector.addGoal(5, new NapGoal(this, 1f, 800, true));
        this.goalSelector.addGoal(10, new OWBreedGoal(this, 1.0D));
        this.goalSelector.addGoal(10, new RandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(11, new OWRandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_INITIAL_VARIANT, -1);
        builder.define(DATA_CANOPY_MODE, OrangutanCanopy.NONE);
        builder.define(DATA_CANOPY_FACE, 0f);
        builder.define(DATA_CANOPY_EVENT, 0);
        builder.define(DATA_GRAB_PHASE, GRAB_NONE);
        builder.define(DATA_GRAB_TARGET, -1);
        builder.define(DATA_GRAB_TIMEOUT, 0);
        builder.define(DATA_LEAP_STATE, LEAP_NONE);
        builder.define(DATA_FRACAS_TICKS, 0);
        builder.define(DATA_ULTIMATE_KILLS, 0);
        builder.define(DATA_MOUTH_ITEM, ItemStack.EMPTY);
        builder.define(DATA_GREETING, 0);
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
        return 8.5f;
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
        return 4.0f;
    }

    @Override
    public int blockBreakLevel() {
        return OWBreakLevel.WOOD;
    }

    @Override
    public OWEntityConfig.Archetypes getArchetype() {
        return OWEntityConfig.Archetypes.SCOUT;
    }

    @Override
    public OWEntityConfig.Diet getDiet() {
        return OWEntityConfig.Diet.OMNIVOROUS;
    }

    @Override
    public OWEntityConfig.Temperament getTemperament() {
        return OWEntityConfig.Temperament.NEUTRAL;
    }

    @Override
    public float vehicleRunSpeedMultiplier() {
        return 4.0f;
    }

    @Override
    public float vehicleWalkSpeedMultiplier() {
        return 1.9f;
    }

    @Override
    public float vehicleComboSpeedMultiplier() {
        return 2f;
    }

    @Override
    public float vehicleWaterSpeedDivider() {
        return 3f;
    }

    @Override
    public boolean canIncreasesSpeedDuringSprint() {
        return false;
    }

    @Override
    public float sprintAccelerationMultiplier() {
        return 1.4f;
    }

    @Override
    public boolean isChangeSpeedDuringCombo() {
        return false;
    }

    @Override
    public Item acceptSaddle() {
        return OWItems.KODIAK_SADDLE.get();
    }

    private static final List<OWSaddleShield> SADDLE_SHIELDS = List.of(
            OWSaddleShield.modelPanel("body", 0f, 10f, 0f, 0f, 0f, 0f, 8.25f, -8f, 0.5f, 1f, 12f, 11f),
            OWSaddleShield.modelPanel("body", 0f, 10f, 0f, 0f, 0f, 0f, -9.25f, -8f, 0.5f, 1f, 12f, 11f));

    @Override
    public List<OWSaddleShield> saddleShields() {
        return SADDLE_SHIELDS;
    }

    @Override
    public ResourceLocation getTamingAdvancement() {
        return OWAdvancements.ORANGUTAN_TAMED_ADVANCEMENT;
    }

    @Override
    public float getMaxVitalEnergy() {
        return MAX_VITAL_ENERGY * (1f + this.getLevel() / 100f);
    }

    @Override
    public float getVitalEnergyRecuperation() {
        return 1.1f * (1 + ((float) this.getLevel() / 50));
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
    public Matrix4f riderBoneMatrix() {
        return this.boneMatrix;
    }

    @Override
    public float getRotationSpeed() {
        if (!this.isVehicle()) return WILD_ROTATION_SPEED;
        if (this.isChargingAttack) return 1f;
        return RIDDEN_ROTATION_SPEED;
    }

    @Override
    protected boolean canLean() {
        return !this.isSitting() && !this.isSleeping() && !this.isNapping();
    }

    @Override
    protected float bankMaxAngle() {
        return BANK_MAX_ANGLE;
    }

    @Override
    protected float bankReferenceYawRate(boolean ridden) {
        return ridden ? RIDDEN_BANK_REFERENCE_YAW_RATE : WILD_BANK_REFERENCE_YAW_RATE;
    }

    @Override
    protected float pitchMaxAngle() {
        return this.isInWater() ? super.pitchMaxAngle() : 0f;
    }

    @Override
    protected int sitTransitionTicks() {
        return SIT_TRANSITION_TICKS;
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
        return OWEntityRegistry.ORANGUTAN.get().create(serverLevel);
    }

    @Override
    public boolean isFood(ItemStack itemStack) {
        return itemStack.is(OWTags.Items.ORANGUTAN_FOOD);
    }

    @Override
    public Item favoriteFoodTier2() {
        return Items.MELON_SLICE;
    }

    @Override
    public Item favoriteFoodTier3() {
        return Items.GOLDEN_APPLE;
    }

    @Override
    public float getScale() {
        return super.getScale() <= 0 ? 1f : super.getScale();
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        if (isNapping() || isSleeping()) return null;
        return SoundEvents.PANDA_AMBIENT;
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.PANDA_HURT;
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return SoundEvents.PANDA_DEATH;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 320;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.75f;
    }

    private long lastStepSoundMs = 0L;

    @Override
    public void playStepSound(BlockPos blockPos, BlockState blockState) {
    }

    private void playStepSoundFromAnimation(float pitchMod, float volume) {
        if (!this.level().isClientSide()) return;
        if (!this.onGround()) return;
        if (this.isInWater()) return;
        if (this.getDeltaMovement().horizontalDistanceSqr() < 0.0001) return;

        long now = this.stepClockMs;
        if (now - lastStepSoundMs < 110L) return;
        lastStepSoundMs = now;

        BlockState blockState = this.getBlockStateOn();
        if (blockState.isAir()) return;

        BlockPos pos = this.blockPosition();
        SoundType soundtype = blockState.getSoundType(this.level(), pos, this);
        this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), soundtype.getStepSound(), this.getSoundSource(),
                soundtype.getVolume() * volume, soundtype.getPitch() * pitchMod, false);
    }

    public void onLeftFootDown() {
        playStepSoundFromAnimation(0.85f, 0.45f);
    }

    public void onRightFootDown() {
        playStepSoundFromAnimation(0.95f, 0.45f);
    }

    // ==================================================
    //             CORPS DU FONCTIONNEMENT
    // ==================================================

    @Override
    public void tick() {
        super.tick();

        // ------------ FONCTIONNEMENT GLOBAL ------------

        boolean kick = this.getComboAttack() == 3;
        createCombo(kick ? OWAttacksConstants.Orangutan.KICK_TIME_MAX : OWAttacksConstants.Orangutan.COMBO_TIME_MAX,
                kick ? OWAttacksConstants.Orangutan.KICK_TIME_TO_HIT : OWAttacksConstants.Orangutan.COMBO_TIME_TO_HIT,
                kick ? SoundEvents.PLAYER_ATTACK_KNOCKBACK : SoundEvents.PLAYER_ATTACK_STRONG,
                OWAttacksConstants.Orangutan.COMBO_WIDTH, OWAttacksConstants.Orangutan.COMBO_HEIGHT,
                kick ? OWAttacksConstants.Orangutan.KICK_REACH : OWAttacksConstants.Orangutan.COMBO_REACH, kick,
                kick ? OWAttacksConstants.Orangutan.KICK_KNOCKBACK : OWAttacksConstants.Orangutan.COMBO_KNOCKBACK);

        if (isPauseCombo() && kick) {
            resetCombo(0);
            actualAttackNumber = 0;
        }
        setTamingPercentage(this.foodGiven, this.foodWanted);

        if (this.level().isClientSide()) {
            tickCanopyClient();
            tickAttacksClient();
        } else {
            tickCanopyServer();
            tickGrabServer();
            tickLeapServer();
            tickFracasServer();
            tickWildCuriosityServer();
        }

        if (this.level().isClientSide()) setupAnimationState();
        if (this.isInResurrection()) this.setSleeping(true);
    }

    @Override
    public int getComboPauseDelay() {
        return getComboAttack() == 3 ? OWAttacksConstants.Orangutan.KICK_RECOVERY : super.getComboPauseDelay();
    }

    @Override
    public int comboCardMaxTimer() {
        return getComboAttack() == 3
                ? OWAttacksConstants.Orangutan.KICK_TIME_TO_HIT + OWAttacksConstants.Orangutan.KICK_RECOVERY
                : super.comboCardMaxTimer();
    }

    @Override
    public void applyComboModification(int timeToHit) {
        super.applyComboModification(timeToHit);
        if (attackTimer != timeToHit || !(this.level() instanceof ServerLevel level)) return;

        Vec3 forward = Vec3.directionFromRotation(0f, this.getYRot());
        double reach = 1.7 * this.getScale();
        double x = this.getX() + forward.x * reach;
        double z = this.getZ() + forward.z * reach;

        if (this.getComboAttack() == 3) {
            level.sendParticles(ParticleTypes.POOF, x, this.getY() + 0.4, z, 10, 0.4, 0.1, 0.4, 0.05);
            level.sendParticles(ParticleTypes.CRIT, x, this.getY() + 0.8, z, 12, 0.35, 0.35, 0.35, 0.35);
        } else {
            level.sendParticles(ParticleTypes.CRIT, x, this.getY() + 1.0, z, 6, 0.35, 0.25, 0.35, 0.2);
        }
        level.playSound(null, x, this.getY(), z, SoundEvents.PANDA_BITE, SoundSource.HOSTILE, 0.5f, 0.7f + this.random.nextFloat() * 0.15f);
    }

    @Override
    public void attackEntitiesInFront(float attackDamage, SoundEvent sound, double width, double height, double reach, float knockback) {
        float damage = this.getComboAttack() == 3
                ? attackDamage * (1f + OWAttacksConstants.Orangutan.KICK_DAMAGE_BONUS)
                : attackDamage;
        super.attackEntitiesInFront(damage, sound, width, height, reach, knockback);
    }

    @Override
    public void hurtAfterCombo(LivingEntity entity, int comboAttack) {
        if (this.level().isClientSide() || entity == null) return;
        if (entity == this.getControllingPassenger()) return;
        if (entity instanceof Player player && player.isCreative()) return;

        OWUtils.pushResisted(this, entity, 0, comboAttack == 3 ? KICK_LIFT : SWEEP_LIFT, 0);
        entity.hurtMarked = true;
    }

    @Override
    public boolean hurt(DamageSource damageSource, float amount) {
        if (!this.isTame() && this.isSitting()) this.setSitting(false);
        boolean hurt = super.hurt(damageSource, amount);
        if (hurt && !this.level().isClientSide() && this.hasMouthItem() && damageSource.getEntity() instanceof Player) this.dropMouthItem();
        return hurt;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!this.isTame() && this.hasMouthItem() && this.isFood(stack)) {
            if (this.level() instanceof ServerLevel server) {
                this.dropMouthItem();
                if (!player.getAbilities().instabuild) stack.shrink(1);
                this.playSound(SoundEvents.GENERIC_EAT, 1f, 0.9f + this.random.nextFloat() * 0.2f);
                this.playSound(SoundEvents.PANDA_AMBIENT, 1f, 1.3f);
                server.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY() + this.getBbHeight() + 0.3, this.getZ(), 7, 0.5, 0.3, 0.5, 0.02);
                this.setGreeting(40);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide());
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target != null && (isSedatedFleeing() || isNapping())) return;
        super.setTarget(target);
    }

    @Override
    public void die(DamageSource damageSource) {
        if (!this.level().isClientSide()) this.dropMouthItem();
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
        if (entity instanceof OrangutanEntity other && !other.isTame() && !this.isTame()) return true;
        return super.isAlliedTo(entity);
    }

    protected double getBaseRiderYOffset() {
        return this.getBbHeight() * RIDER_HEIGHT_FACTOR * this.getScale();
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction function) {
        if (!this.hasPassenger(passenger) || this.touchingUnloadedChunk()) return;
        if (passenger.getId() == this.getGrabTargetId()) {
            Vec3 hold = this.grabHoldPoint(passenger);
            passenger.fallDistance = 0f;
            function.accept(passenger, hold.x, hold.y, hold.z);
            if (passenger instanceof LivingEntity living) {
                living.yBodyRot = this.yBodyRot + 180f;
                living.yHeadRot = living.yBodyRot;
            }
            return;
        }

        Matrix4f bones = this.level().isClientSide() ? this.boneMatrix : null;
        Vector3f feet = bones != null
                ? bones.transformPosition(new Vector3f(RIDER_FEET_IN_BODY))
                : new Vector3f(REST_RIDER_FEET_MODEL);

        float scale = this.modelRenderScale();
        double yaw = Math.toRadians(this.yBodyRot);
        double cos = Math.cos(yaw);
        double sin = Math.sin(yaw);
        double offsetX = (feet.x * cos + feet.z * sin) * scale;
        double offsetZ = (feet.x * sin - feet.z * cos) * scale;
        double offsetY = (MODEL_ORIGIN_Y - feet.y) * scale;

        passenger.fallDistance = 0f;
        function.accept(passenger, this.getX() + offsetX, this.getY() + offsetY, this.getZ() + offsetZ);
        if (passenger instanceof LivingEntity living) living.yBodyRot = this.yBodyRot;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        if (passenger.getId() == this.getGrabTargetId()) return true;
        return this.getPassengers().isEmpty();
    }

    @Override
    @Nullable
    public LivingEntity getControllingPassenger() {
        Entity first = this.getFirstPassenger();
        if (first != null && first.getId() == this.getGrabTargetId()) return null;
        return super.getControllingPassenger();
    }

    @Override
    public float getRiddenSpeedVehicle(Player player) {
        float speed = super.getRiddenSpeedVehicle(player);
        if (this.isFracasActive() || this.getLeapState() == LEAP_IMPACT || this.getLeapState() == LEAP_CHARGING) return 0f;
        int grab = this.getGrabPhase();
        if (grab == GRAB_REACH || grab == GRAB_THROW) return speed * 0.2f;
        if (grab != GRAB_NONE) return speed * GRAB_RIDDEN_SPEED_FACTOR;
        return speed;
    }

    @Override
    public boolean isImmobile() {
        return super.isImmobile() || this.isFracasActive() || this.getLeapState() == LEAP_IMPACT;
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

            this.setVariant(chooseOrangutanVariant());
            this.setInitialVariant(this.getVariant());
        }
        this.foodWanted = FOOD_WANTED_MIN + this.random.nextInt(FOOD_WANTED_MAX - FOOD_WANTED_MIN + 1);
        return data;
    }

    private OrangutanVariant chooseOrangutanVariant() {
        int roll = this.random.nextInt(100);
        if (roll < 15) return OrangutanVariant.DARK;
        if (roll < 40) return OrangutanVariant.SUMATRA;
        return OrangutanVariant.DEFAULT;
    }

    // ==================================================
    //              ATTAQUES DE LA CANOPÉE
    // ==================================================

    @Override
    public int getSecondaryAttackCount() {
        return 2;
    }

    @Override
    public int getSecondaryCooldownDuration() {
        return OWAttacksConstants.Orangutan.GRAB_COOLDOWN_TICKS;
    }

    @Override
    public int secondaryCooldownTicksFor(int attackId) {
        return attackId == net.tiew.operationWild.entity.attacks.OWAttackIds.ORANGUTAN_LEAP
                ? OWAttacksConstants.Orangutan.LEAP_COOLDOWN_TICKS
                : OWAttacksConstants.Orangutan.GRAB_COOLDOWN_TICKS;
    }

    @Override
    public boolean killedEntity(ServerLevel level, LivingEntity target) {
        if (this.isTame()) {
            this.setUltimateKillCount(Math.min(OWAttacksConstants.Orangutan.FRACAS_KILLS_REQUIRED, this.getUltimateKillCount() + 1));
        }
        return super.killedEntity(level, target);
    }

    @Override
    public void remove(Entity.RemovalReason reason) {
        if (!this.level().isClientSide()) this.releaseGrab();
        super.remove(reason);
    }

    public boolean handleGrabAction(int action) {
        if (this.level().isClientSide()) return false;
        return switch (action) {
            case GRAB_ACTION_SLAM -> this.slamGrabbed();
            case GRAB_ACTION_THROW -> this.throwGrabbed();
            default -> this.startGrab();
        };
    }

    public boolean startGrab() {
        if (this.isBaby() || this.getGrabPhase() != GRAB_NONE || this.isFracasActive() || grabCooldown > 0) return false;
        if (this.getLeapState() != LEAP_NONE || this.getCanopyMode() != OrangutanCanopy.NONE) return false;
        if (this.isSecondaryOnCooldown()) return false;
        if (this.lacksVitalEnergyFor(OWAttacksConstants.Orangutan.GRAB_ENERGY)) {
            this.canShowVitalEnergyLack = true;
            return false;
        }
        if (this.isCombo()) {
            this.resetCombo(0);
            this.actualAttackNumber = 0;
        }
        this.setVitalEnergy(this.getVitalEnergy() + OWAttacksConstants.Orangutan.GRAB_ENERGY);
        this.startSecondaryCooldown(OWAttacksConstants.Orangutan.GRAB_COOLDOWN_TICKS);
        this.setGrabPhase(GRAB_REACH);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.NEUTRAL, 0.8f, 1.5f);
        return true;
    }

    private void tickGrabServer() {
        if (grabCooldown > 0) grabCooldown--;
        int phase = this.getGrabPhase();
        if (phase == GRAB_NONE) return;
        grabPhaseTicks++;

        if (phase == GRAB_REACH) {
            if (grabPhaseTicks >= OWAttacksConstants.Orangutan.GRAB_CATCH_FROM_TICK
                    && grabPhaseTicks <= OWAttacksConstants.Orangutan.GRAB_CATCH_UNTIL_TICK) {
                LivingEntity prey = this.findGrabPrey();
                if (prey != null) {
                    this.catchPrey(prey);
                    return;
                }
            }
            if (grabPhaseTicks >= OWAttacksConstants.Orangutan.GRAB_REACH_TICKS) this.setGrabPhase(GRAB_NONE);
            return;
        }

        LivingEntity prey = this.getGrabbedPrey();
        if (prey == null) {
            if (phase != GRAB_THROW || grabPhaseTicks >= OWAttacksConstants.Orangutan.THROW_TICKS) this.releaseGrab();
            return;
        }
        if (!prey.isAlive() || prey.isRemoved() || prey.level() != this.level()) {
            this.releaseGrab();
            return;
        }
        if (prey.getVehicle() != this) {
            if (prey.getVehicle() != null || prey.distanceToSqr(this) > 16.0) {
                this.releaseGrab();
                return;
            }
            prey.startRiding(this, true);
        }

        grabHoldTicks++;
        if (prey instanceof Player) {
            this.setGrabTimeout(Math.min(OWAttacksConstants.Orangutan.GRAB_MAX_TIMEOUT, this.getGrabTimeout() + 1));
        }

        if (phase == GRAB_SLAM) {
            if (grabPhaseTicks == OWAttacksConstants.Orangutan.SLAM_IMPACT_TICK) this.slamImpact(prey);
            if (grabPhaseTicks >= OWAttacksConstants.Orangutan.SLAM_TICKS) this.setGrabPhase(GRAB_HOLD, this.slamSide());
            return;
        }
        if (phase == GRAB_THROW) {
            if (grabPhaseTicks >= OWAttacksConstants.Orangutan.THROW_RELEASE_TICK) this.releaseThrow(prey);
            return;
        }
        boolean riderGone = !(this.getControllingPassenger() instanceof Player);
        if (grabHoldTicks >= OWAttacksConstants.Orangutan.GRAB_MAX_HOLD_TICKS || riderGone) {
            this.throwGrabbed();
        }
    }

    @Nullable
    private LivingEntity findGrabPrey() {
        Vec3 look = this.grabLookDirection();
        Vec3 from = this.position().add(0, this.getBbHeight() * 0.75, 0);
        Vec3 to = from.add(look.scale(OWAttacksConstants.Orangutan.GRAB_REACH + this.getBbWidth() * 0.5));
        net.minecraft.world.phys.AABB area = new net.minecraft.world.phys.AABB(from, to).inflate(OWAttacksConstants.Orangutan.GRAB_REACH_RADIUS + 1.5);
        LivingEntity best = null;
        double bestDistance = Double.MAX_VALUE;
        for (LivingEntity candidate : this.level().getEntitiesOfClass(LivingEntity.class, area)) {
            if (!this.canGrabEntity(candidate)) continue;
            net.minecraft.world.phys.AABB box = candidate.getBoundingBox().inflate(OWAttacksConstants.Orangutan.GRAB_REACH_RADIUS);
            if (!box.contains(from) && box.clip(from, to).isEmpty()) continue;
            double distance = candidate.distanceToSqr(this);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = candidate;
            }
        }
        return best;
    }

    public boolean canGrabEntity(LivingEntity entity) {
        if (entity == this || this.isBaby() || !entity.isAlive()) return false;
        if (entity == this.getFirstPassenger() || entity.hasPassenger(this) || this.hasPassenger(entity)) return false;
        if (entity instanceof Player player && (player.isCreative() || player.isSpectator())) return false;
        if (entity instanceof net.tiew.operationWild.entity.bosses.OWBossEntity) return false;
        if (entity instanceof net.minecraft.world.entity.boss.enderdragon.EnderDragon
                || entity instanceof net.minecraft.world.entity.boss.wither.WitherBoss) return false;
        if (entity instanceof OWEntity owEntity && owEntity.getTheoreticalScale() > OWAttacksConstants.Orangutan.GRAB_MAX_THEORETICAL_SCALE) return false;
        if (entity.getBbWidth() > OWAttacksConstants.Orangutan.GRAB_MAX_WIDTH
                || entity.getBbHeight() > OWAttacksConstants.Orangutan.GRAB_MAX_HEIGHT) return false;
        LivingEntity owner = this.getOwner();
        if (owner != null && entity == owner) return false;
        if (entity instanceof TamableAnimal tamed && owner != null && tamed.isOwnedBy(owner)) return false;
        return !this.isTameGrabAlly(entity);
    }

    private void catchPrey(LivingEntity prey) {
        if (prey.getVehicle() != null) prey.stopRiding();
        prey.ejectPassengers();
        this.entityData.set(DATA_GRAB_TARGET, prey.getId());
        this.setGrabTimeout(OWAttacksConstants.Orangutan.GRAB_START_TIMEOUT);
        grabHoldTicks = 0;
        this.setGrabPhase(GRAB_HOLD, 1);
        prey.startRiding(this, true);
        prey.invulnerableTime = 0;
        prey.hurt(this.damageSource, this.getCombatDamage() * 0.15f);
        this.level().playSound(null, prey.getX(), prey.getY(), prey.getZ(),
                SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.NEUTRAL, 1.0f, 0.75f);
        this.level().playSound(null, prey.getX(), prey.getY(), prey.getZ(),
                SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.NEUTRAL, 1.2f, 0.7f);
    }

    public boolean slamGrabbed() {
        if (this.getGrabPhase() != GRAB_HOLD || grabPhaseTicks < 2) return false;
        this.setGrabPhase(GRAB_SLAM, 1 - this.slamSide());
        return true;
    }

    private void slamImpact(LivingEntity prey) {
        prey.invulnerableTime = 0;
        prey.hurt(this.damageSource, this.getCombatDamage() * OWAttacksConstants.Orangutan.SLAM_DAMAGE);
        if (prey instanceof Player) {
            this.setGrabTimeout(Math.min(OWAttacksConstants.Orangutan.GRAB_MAX_TIMEOUT, this.getGrabTimeout() + 12));
        }
        if (!(this.level() instanceof ServerLevel server)) return;
        Vec3 at = this.slamPoint();
        BlockPos below = BlockPos.containing(at.x, this.getY() - 0.2, at.z);
        BlockState ground = server.getBlockState(below);
        if (!ground.isAir()) {
            server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), at.x, this.getY() + 0.1, at.z, 24, 0.35, 0.1, 0.35, 0.18);
            SoundType sound = ground.getSoundType(server, below, this);
            server.playSound(null, at.x, at.y, at.z, sound.getBreakSound(), SoundSource.NEUTRAL, sound.getVolume() * 1.2f, sound.getPitch() * 0.6f);
        }
        server.sendParticles(ParticleTypes.CRIT, at.x, this.getY() + 0.4, at.z, 10, 0.3, 0.2, 0.3, 0.25);
        server.playSound(null, at.x, at.y, at.z, SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.NEUTRAL, 1.2f, 0.7f);
        server.playSound(null, at.x, at.y, at.z, SoundEvents.IRON_GOLEM_DAMAGE, SoundSource.NEUTRAL, 0.6f, 1.3f);
    }

    public boolean throwGrabbed() {
        int phase = this.getGrabPhase();
        if (phase != GRAB_HOLD && phase != GRAB_SLAM) return false;
        this.setGrabPhase(GRAB_THROW, this.slamSide());
        return true;
    }

    private void releaseThrow(LivingEntity prey) {
        Vec3 flat = this.grabLookDirection();
        this.detachPrey(prey);
        prey.invulnerableTime = 0;
        prey.hurt(this.damageSource, this.getCombatDamage() * OWAttacksConstants.Orangutan.THROW_DAMAGE);
        double forward = OWAttacksConstants.Orangutan.THROW_FORWARD;
        OWUtils.launchResisted(this, prey, flat.x * forward, OWAttacksConstants.Orangutan.THROW_LIFT, flat.z * forward);
        prey.hasImpulse = true;
        prey.hurtMarked = true;
        this.playProjectionSound(prey.position(), 1.0f);
        if (this.level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.SWEEP_ATTACK, prey.getX(), prey.getY() + prey.getBbHeight() * 0.5, prey.getZ(), 1, 0, 0, 0, 0);
        }
    }

    public void breakFreeFromGrab() {
        LivingEntity prey = this.getGrabbedPrey();
        this.releaseGrab();
        grabCooldown = 40;
        if (prey == null) return;
        Vec3 push = prey.position().subtract(this.position()).multiply(1, 0, 1);
        push = push.lengthSqr() > 1.0E-4 ? push.normalize() : this.getLookAngle().multiply(1, 0, 1);
        OWUtils.launchResisted(this, prey, push.x * 0.45, 0.4, push.z * 0.45);
        prey.hasImpulse = true;
        prey.hurtMarked = true;
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.NEUTRAL, 1.0f, 1.4f);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.PANDA_HURT, SoundSource.NEUTRAL, 1.0f, 1.3f);
    }

    public void releaseGrab() {
        LivingEntity prey = this.getGrabbedPrey();
        if (prey != null) this.detachPrey(prey);
        this.entityData.set(DATA_GRAB_TARGET, -1);
        this.setGrabTimeout(0);
        grabHoldTicks = 0;
        if (this.getGrabPhase() != GRAB_NONE) this.setGrabPhase(GRAB_NONE);
    }

    private void detachPrey(LivingEntity prey) {
        Vec3 held = prey.position();
        boolean riding = prey.getVehicle() == this;
        this.entityData.set(DATA_GRAB_TARGET, -1);
        if (riding) {
            prey.stopRiding();
            Vec3 at = new Vec3(held.x, Math.max(held.y, this.getY()), held.z);
            if (this.level().noCollision(prey, prey.getDimensions(prey.getPose()).makeBoundingBox(at))) {
                prey.teleportTo(at.x, at.y, at.z);
            }
        }
        prey.fallDistance = 0f;
        this.setGrabTimeout(0);
    }

    public Vec3 grabHoldPoint(Entity prey) {
        Vec3 forward = this.grabLookDirection();
        Vec3 side = new Vec3(-forward.z, 0, forward.x);
        double reach = this.getBbWidth() * 0.5 + prey.getBbWidth() * 0.5 + HOLD_GAP;
        double holdY = Math.max(this.getY() + 0.35, this.getY() + HOLD_NECK_HEIGHT - prey.getBbHeight() * 0.85);
        double shoulderY = Math.max(this.getY() + 0.35, this.getY() + HOLD_SHOULDER_HEIGHT - prey.getBbHeight() * 0.85);
        int phase = this.getGrabPhase();

        if (phase == GRAB_SLAM) {
            float t = Mth.clamp(grabPhaseTicks / (float) OWAttacksConstants.Orangutan.SLAM_IMPACT_TICK, 0f, 1f);
            float back = Mth.clamp((grabPhaseTicks - OWAttacksConstants.Orangutan.SLAM_IMPACT_TICK)
                    / (float) (OWAttacksConstants.Orangutan.SLAM_TICKS - OWAttacksConstants.Orangutan.SLAM_IMPACT_TICK), 0f, 1f);
            float swing = t * t * (1f - back * back);
            double angle = swing * Math.PI * 0.5;
            double sign = this.slamSide() == 0 ? -1 : 1;
            Vec3 arc = forward.scale(Math.cos(angle) * reach).add(side.scale(Math.sin(angle) * (reach + 0.4) * sign));
            double y = Mth.lerp(swing, holdY, this.getY());
            return new Vec3(this.getX() + arc.x, y, this.getZ() + arc.z);
        }
        if (phase == GRAB_THROW) {
            float t = Mth.clamp(grabPhaseTicks / (float) OWAttacksConstants.Orangutan.THROW_RELEASE_TICK, 0f, 1f);
            double pull = Mth.lerp(t, -0.35, 0.3);
            double y = Mth.lerp(t, shoulderY + 0.5, holdY + 0.3);
            Vec3 at = forward.scale(reach + pull);
            return new Vec3(this.getX() + at.x, y, this.getZ() + at.z);
        }
        float lift = Mth.clamp(grabPhaseTicks / 4f, 0f, 1f);
        Vec3 at = forward.scale(reach);
        return new Vec3(this.getX() + at.x, Mth.lerp(lift, shoulderY, holdY), this.getZ() + at.z);
    }

    private Vec3 slamPoint() {
        Vec3 forward = this.grabLookDirection();
        Vec3 side = new Vec3(-forward.z, 0, forward.x).scale(this.slamSide() == 0 ? -1 : 1);
        return this.position().add(side.scale(this.getBbWidth() * 0.5 + 0.9));
    }

    private Vec3 grabLookDirection() {
        return Vec3.directionFromRotation(0, this.yBodyRot);
    }

    private void playProjectionSound(Vec3 at, float power) {
        this.level().playSound(null, at.x, at.y, at.z, SoundEvents.IRON_GOLEM_ATTACK, SoundSource.NEUTRAL, 1.2f * power, 0.85f);
        this.level().playSound(null, at.x, at.y, at.z, SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.NEUTRAL, 1.0f * power, 0.8f);
        this.level().playSound(null, at.x, at.y, at.z, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.NEUTRAL, 0.8f * power, 0.6f);
    }

    public void startLeapCharge() {
        if (this.getLeapState() != LEAP_NONE || this.getGrabPhase() != GRAB_NONE || this.isFracasActive()) return;
        this.entityData.set(DATA_LEAP_STATE, LEAP_CHARGING);
    }

    public void cancelLeapCharge() {
        if (this.getLeapState() == LEAP_CHARGING) this.entityData.set(DATA_LEAP_STATE, LEAP_NONE);
    }

    public boolean performLeap(float factor) {
        if (this.getLeapState() != LEAP_CHARGING) {
            this.cancelLeapCharge();
            return false;
        }
        if (this.isSecondaryOnCooldown()) {
            this.cancelLeapCharge();
            return false;
        }
        this.setVitalEnergy(this.getVitalEnergy() + OWAttacksConstants.Orangutan.LEAP_ENERGY);
        this.startSecondaryCooldown(OWAttacksConstants.Orangutan.LEAP_COOLDOWN_TICKS);
        leapAirTicks = 0;
        leapApexY = this.getY();
        canopyFallGrace = Math.max(canopyFallGrace, CANOPY_FALL_GRACE_TICKS);
        this.entityData.set(DATA_LEAP_STATE, LEAP_AIR);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.GOAT_LONG_JUMP, SoundSource.NEUTRAL, 1.4f, 0.8f + factor * 0.2f);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.PANDA_AMBIENT, SoundSource.NEUTRAL, 1.0f, 1.3f);
        if (this.level() instanceof ServerLevel server) this.groundBurst(server, this.getBlockPosBelowThatAffectsMyMovement(), 18);
        return true;
    }

    public boolean startHeelDive() {
        if (this.getLeapState() != LEAP_AIR || leapAirTicks < OWAttacksConstants.Orangutan.LEAP_DIVE_LOCK_TICKS - 1) return false;
        this.entityData.set(DATA_LEAP_STATE, LEAP_DIVE);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.PHANTOM_SWOOP, SoundSource.NEUTRAL, 1.0f, 1.2f);
        return true;
    }

    private void tickLeapServer() {
        int state = this.getLeapState();
        if (state == LEAP_NONE || state == LEAP_CHARGING) return;
        if (state == LEAP_IMPACT) {
            if (--leapImpactTicks <= 0) this.entityData.set(DATA_LEAP_STATE, LEAP_NONE);
            return;
        }
        leapAirTicks++;
        leapApexY = Math.max(leapApexY, this.getY());
        this.fallDistance = 0f;
        canopyFallGrace = Math.max(canopyFallGrace, 2);
        if (this.isInWater() || this.isInLava() || leapAirTicks > LEAP_MAX_AIR_TICKS
                || state == LEAP_AIR && this.getCanopyMode() != OrangutanCanopy.NONE) {
            this.entityData.set(DATA_LEAP_STATE, LEAP_NONE);
            return;
        }
        if (!this.onGround() || leapAirTicks <= 3) return;
        if (state == LEAP_DIVE) {
            this.heelImpact(Math.max(0.0, leapApexY - this.getY()));
            return;
        }
        this.entityData.set(DATA_LEAP_STATE, LEAP_NONE);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                this.getBlockStateOn().getSoundType().getFallSound(), SoundSource.NEUTRAL, 1.0f, 0.8f);
    }

    private void heelImpact(double height) {
        leapImpactTicks = OWAttacksConstants.Orangutan.HEEL_IMPACT_TICKS;
        this.entityData.set(DATA_LEAP_STATE, LEAP_IMPACT);
        if (!(this.level() instanceof ServerLevel server)) return;
        double radius = Math.min(OWAttacksConstants.Orangutan.HEEL_RADIUS_MAX,
                OWAttacksConstants.Orangutan.HEEL_RADIUS_BASE + OWAttacksConstants.Orangutan.HEEL_RADIUS_PER_BLOCK * height);
        float damageFactor = (float) Math.min(OWAttacksConstants.Orangutan.HEEL_DAMAGE_MAX,
                OWAttacksConstants.Orangutan.HEEL_DAMAGE_BASE + OWAttacksConstants.Orangutan.HEEL_DAMAGE_PER_BLOCK * height);
        float power = (float) (radius / OWAttacksConstants.Orangutan.HEEL_RADIUS_MAX);

        net.minecraft.world.phys.AABB area = this.getBoundingBox().inflate(radius, 1.5, radius);
        for (LivingEntity living : server.getEntitiesOfClass(LivingEntity.class, area)) {
            if (living == this || living == this.getFirstPassenger() || !this.isAreaEnemy(living)) continue;
            Vec3 offset = living.position().subtract(this.position()).multiply(1, 0, 1);
            double distance = offset.length();
            if (distance > radius) continue;
            Vec3 push = distance > 1.0E-3 ? offset.scale(1.0 / distance) : this.getLookAngle().multiply(1, 0, 1);
            float falloff = (float) (1.0 - 0.5 * distance / radius);
            living.invulnerableTime = 0;
            living.hurt(this.damageSource, this.getCombatDamage() * damageFactor * falloff);
            double strength = OWAttacksConstants.Orangutan.HEEL_PUSH * (0.6 + 0.4 * power);
            OWUtils.launchResisted(this, living, push.x * strength, OWAttacksConstants.Orangutan.HEEL_LIFT * (0.7 + 0.3 * power), push.z * strength);
            living.hasImpulse = true;
            living.hurtMarked = true;
        }

        BlockPos below = this.getBlockPosBelowThatAffectsMyMovement();
        this.groundBurst(server, below, 40 + (int) (power * 60));
        server.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + 0.2, this.getZ(), 1 + (int) (power * 3), radius * 0.3, 0.1, radius * 0.3, 0);
        server.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.1, this.getZ(), 20, radius * 0.4, 0.05, radius * 0.4, 0.08);
        server.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.NEUTRAL, 0.7f + power * 0.8f, 1.15f - power * 0.3f);
        BlockState ground = server.getBlockState(below);
        if (!ground.isAir()) {
            server.playSound(null, this.getX(), this.getY(), this.getZ(), ground.getSoundType(server, below, this).getBreakSound(), SoundSource.NEUTRAL, 1.5f, 0.6f);
        }
        this.playProjectionSound(this.position(), 0.8f + power * 0.4f);
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntityAndSelf(this,
                new net.tiew.operationWild.networking.packets.to_client.OrangutanQuakePacket(this.getX(), this.getY(), this.getZ(),
                        0f, 0f, (float) radius, net.tiew.operationWild.networking.packets.to_client.OrangutanQuakePacket.RING));
    }

    private void groundBurst(ServerLevel server, BlockPos pos, int count) {
        BlockState state = server.getBlockState(pos);
        if (state.isAir()) return;
        server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), this.getX(), this.getY() + 0.1, this.getZ(), count, 0.6, 0.1, 0.6, 0.25);
    }

    private boolean isAreaEnemy(LivingEntity living) {
        if (living instanceof Player player && (player.isCreative() || player.isSpectator())) return false;
        LivingEntity owner = this.getOwner();
        if (owner != null && living == owner) return false;
        if (living instanceof TamableAnimal tamed && owner != null && tamed.isOwnedBy(owner)) return false;
        if (living.getVehicle() == this) return false;
        if (!this.isTame()) return living == this.getTarget();
        return !this.isTameGrabAlly(living);
    }

    public boolean activateFracas() {
        if (this.level().isClientSide() || this.isFracasActive()) return false;
        if (this.getUltimateKillCount() < OWAttacksConstants.Orangutan.FRACAS_KILLS_REQUIRED) return false;
        this.setUltimateKillCount(0);
        this.releaseGrab();
        this.cancelLeapCharge();
        this.resetCombo(0);
        this.actualAttackNumber = 0;
        Entity rider = this.getFirstPassenger();
        Vec3 look = rider != null ? rider.getLookAngle() : this.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0, look.z);
        fracasDirection = flat.lengthSqr() > 1.0E-4 ? flat.normalize() : Vec3.directionFromRotation(0, this.yBodyRot);
        fracasHits.clear();
        this.entityData.set(DATA_FRACAS_TICKS, OWAttacksConstants.Orangutan.FRACAS_TICKS);
        this.getNavigation().stop();
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.NEUTRAL, 2.2f, 1.35f);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PANDA_AGGRESSIVE_AMBIENT, SoundSource.NEUTRAL, 2.0f, 0.7f);
        return true;
    }

    private void tickFracasServer() {
        int ticks = this.entityData.get(DATA_FRACAS_TICKS);
        if (ticks <= 0) return;
        this.entityData.set(DATA_FRACAS_TICKS, ticks - 1);
        int elapsed = OWAttacksConstants.Orangutan.FRACAS_TICKS - ticks;
        if (!(this.level() instanceof ServerLevel server)) return;
        if (elapsed < OWAttacksConstants.Orangutan.FRACAS_IMPACT_TICK) {
            Entity rider = this.getFirstPassenger();
            if (rider != null) {
                Vec3 look = rider.getLookAngle();
                Vec3 flat = new Vec3(look.x, 0, look.z);
                if (flat.lengthSqr() > 1.0E-4) fracasDirection = flat.normalize();
            }
            return;
        }
        if (elapsed == OWAttacksConstants.Orangutan.FRACAS_IMPACT_TICK) {
            fracasOrigin = this.position();
            Vec3 fists = fracasOrigin.add(fracasDirection.scale(OWAttacksConstants.Orangutan.FRACAS_START - 0.6));
            BlockPos below = BlockPos.containing(fists.x, this.getY() - 0.2, fists.z);
            BlockState ground = server.getBlockState(below);
            if (!ground.isAir()) {
                server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), fists.x, this.getY() + 0.1, fists.z, 60, 0.8, 0.1, 0.8, 0.3);
                server.playSound(null, fists.x, fists.y, fists.z, ground.getSoundType(server, below, this).getBreakSound(), SoundSource.NEUTRAL, 2.0f, 0.5f);
            }
            server.sendParticles(ParticleTypes.EXPLOSION, fists.x, this.getY() + 0.3, fists.z, 2, 0.5, 0.1, 0.5, 0);
            server.playSound(null, fists.x, fists.y, fists.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.NEUTRAL, 1.6f, 0.7f);
            server.playSound(null, fists.x, fists.y, fists.z, SoundEvents.ANVIL_LAND, SoundSource.NEUTRAL, 0.7f, 0.5f);
            this.playProjectionSound(fists, 1.2f);
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntityAndSelf(this,
                    new net.tiew.operationWild.networking.packets.to_client.OrangutanQuakePacket(fracasOrigin.x, this.getY(), fracasOrigin.z,
                            (float) fracasDirection.x, (float) fracasDirection.z, 0f,
                            net.tiew.operationWild.networking.packets.to_client.OrangutanQuakePacket.WAVE));
        }
        int waveTicks = elapsed - OWAttacksConstants.Orangutan.FRACAS_IMPACT_TICK;
        if (waveTicks % OWAttacksConstants.Orangutan.FRACAS_ROW_DELAY != 0) return;
        int row = waveTicks / OWAttacksConstants.Orangutan.FRACAS_ROW_DELAY;
        if (row >= OWAttacksConstants.Orangutan.FRACAS_ROWS) return;
        this.fracasRowHit(server, row);
    }

    private void fracasRowHit(ServerLevel server, int row) {
        double distance = OWAttacksConstants.Orangutan.FRACAS_START + row;
        double halfWidth = fracasHalfWidth(row);
        Vec3 side = new Vec3(-fracasDirection.z, 0, fracasDirection.x);
        Vec3 center = fracasOrigin.add(fracasDirection.scale(distance));
        net.minecraft.world.phys.AABB area = new net.minecraft.world.phys.AABB(center, center)
                .inflate(halfWidth + 1.5, 0, halfWidth + 1.5).expandTowards(0, 2.8, 0).move(0, -0.6, 0);
        for (LivingEntity living : server.getEntitiesOfClass(LivingEntity.class, area)) {
            if (living == this || fracasHits.contains(living.getId()) || !this.isAreaEnemy(living)) continue;
            Vec3 offset = living.position().subtract(fracasOrigin);
            double along = offset.dot(fracasDirection);
            double across = Math.abs(offset.dot(side));
            if (Math.abs(along - distance) > 0.9 || across > halfWidth + living.getBbWidth() * 0.5) continue;
            fracasHits.add(living.getId());
            living.invulnerableTime = 0;
            living.hurt(this.damageSource, this.getCombatDamage() * OWAttacksConstants.Orangutan.FRACAS_DAMAGE);
            OWUtils.launchResisted(this, living, fracasDirection.x * OWAttacksConstants.Orangutan.FRACAS_PUSH,
                    OWAttacksConstants.Orangutan.FRACAS_LIFT, fracasDirection.z * OWAttacksConstants.Orangutan.FRACAS_PUSH);
            living.hasImpulse = true;
            living.hurtMarked = true;
            this.playProjectionSound(living.position(), 0.8f);
        }
        if (row % 3 == 0) {
            server.playSound(null, center.x, center.y, center.z, SoundEvents.ROOTED_DIRT_BREAK, SoundSource.NEUTRAL, 1.4f, 0.6f);
        }
    }

    public static double fracasHalfWidth(int row) {
        float t = row / (float) Math.max(1, OWAttacksConstants.Orangutan.FRACAS_ROWS - 1);
        return Mth.lerp(t, OWAttacksConstants.Orangutan.FRACAS_HALF_WIDTH_START, OWAttacksConstants.Orangutan.FRACAS_HALF_WIDTH_END);
    }

    private void tickAttacksClient() {
        grabPhaseTicks++;
        if (this.getLeapState() == LEAP_AIR || this.getLeapState() == LEAP_DIVE) localLeapAirTicks++;
        else localLeapAirTicks = 0;
        int fracas = this.entityData.get(DATA_FRACAS_TICKS);
        if (fracas > 0 && !fracasAnimationState.isStarted()) {
            fracasAnimationState.start(this.tickCount - (OWAttacksConstants.Orangutan.FRACAS_TICKS - fracas));
        } else if (fracas <= 0 && fracasAnimationState.isStarted()) {
            fracasAnimationState.stop();
        }
        if (heelImpactState.isStarted() && this.tickCount - heelImpactStartTick > 30) heelImpactState.stop();
        if (grabThrowState.isStarted() && this.getGrabPhase() != GRAB_THROW && this.tickCount - grabThrowStartTick > 12) grabThrowState.stop();
        if (grabReachState.isStarted() && this.getGrabPhase() != GRAB_REACH && this.getGrabPhase() != GRAB_HOLD) grabReachState.stop();
    }

    private void onGrabPhaseChanged(int phase) {
        grabPhaseTicks = 0;
        switch (phase) {
            case GRAB_REACH -> {
                grabHoldState.stop();
                grabSlamLeftState.stop();
                grabSlamRightState.stop();
                grabThrowState.stop();
                grabReachState.start(this.tickCount);
            }
            case GRAB_HOLD -> grabHoldState.startIfStopped(this.tickCount);
            case GRAB_SLAM -> {
                grabHoldState.startIfStopped(this.tickCount);
                if (this.slamSide() == 0) grabSlamLeftState.start(this.tickCount);
                else grabSlamRightState.start(this.tickCount);
            }
            case GRAB_THROW -> {
                grabReachState.stop();
                grabSlamLeftState.stop();
                grabSlamRightState.stop();
                grabThrowStartTick = this.tickCount;
                grabThrowState.start(this.tickCount);
            }
            default -> {
                grabHoldState.stop();
                grabSlamLeftState.stop();
                grabSlamRightState.stop();
            }
        }
    }

    private void onLeapStateChanged(int state) {
        switch (state) {
            case LEAP_CHARGING -> leapChargeState.startIfStopped(this.tickCount);
            case LEAP_AIR -> {
                leapChargeState.stop();
                this.startCanopyEventAnimation(OrangutanCanopy.EVENT_FLIP);
            }
            case LEAP_DIVE -> {
                leapChargeState.stop();
                heelDiveState.start(this.tickCount);
            }
            case LEAP_IMPACT -> {
                heelDiveState.stop();
                heelImpactStartTick = this.tickCount;
                heelImpactState.start(this.tickCount);
            }
            default -> {
                leapChargeState.stop();
                heelDiveState.stop();
            }
        }
    }

    public void applyLeapLaunch(float factor, Vec3 look) {
        double vertical = Mth.lerp(factor, OWAttacksConstants.Orangutan.LEAP_MIN_VELOCITY, OWAttacksConstants.Orangutan.LEAP_MAX_VELOCITY);
        Vec3 flat = new Vec3(look.x, 0, look.z);
        flat = flat.lengthSqr() > 1.0E-4 ? flat.normalize() : Vec3.ZERO;
        Vec3 current = this.getDeltaMovement();
        double forward = 0.18 + 0.22 * factor;
        this.setDeltaMovement(current.x * 0.5 + flat.x * forward, vertical, current.z * 0.5 + flat.z * forward);
        this.hasImpulse = true;
        this.setOnGround(false);
        canopyFallGrace = Math.max(canopyFallGrace, CANOPY_FALL_GRACE_TICKS);
    }

    public void applyHeelDiveLocal() {
        Vec3 current = this.getDeltaMovement();
        this.setDeltaMovement(current.x * 0.3, OWAttacksConstants.Orangutan.HEEL_DIVE_VELOCITY, current.z * 0.3);
        this.hasImpulse = true;
    }

    public boolean canHeelDiveLocal() {
        return this.getLeapState() == LEAP_AIR && localLeapAirTicks >= OWAttacksConstants.Orangutan.LEAP_DIVE_LOCK_TICKS && !this.onGround();
    }

    public boolean isLeaping() {
        int state = this.getLeapState();
        return state == LEAP_AIR || state == LEAP_DIVE;
    }

    public boolean isGrabbing() {
        int phase = this.getGrabPhase();
        return phase == GRAB_HOLD || phase == GRAB_SLAM || phase == GRAB_THROW;
    }

    public boolean holdsPrey(Entity entity) {
        return entity != null && this.isGrabbing() && this.getGrabTargetId() == entity.getId();
    }

    public static boolean isHeldPrey(Entity entity) {
        return entity != null && entity.getVehicle() instanceof OrangutanEntity orangutan && orangutan.holdsPrey(entity);
    }

    @Nullable
    public LivingEntity getGrabbedPrey() {
        int id = this.getGrabTargetId();
        if (id < 0) return null;
        return this.level().getEntity(id) instanceof LivingEntity living ? living : null;
    }

    public int getGrabTargetId() { return this.entityData.get(DATA_GRAB_TARGET); }

    public int getGrabPhase() { return this.entityData.get(DATA_GRAB_PHASE) & 15; }

    public int slamSide() { return (this.entityData.get(DATA_GRAB_PHASE) >> 4) & 1; }

    private void setGrabPhase(int phase) { this.setGrabPhase(phase, this.slamSide()); }

    private void setGrabPhase(int phase, int side) {
        grabPhaseTicks = 0;
        this.entityData.set(DATA_GRAB_PHASE, (phase & 15) | ((side & 1) << 4));
    }

    public int getGrabTimeout() { return this.entityData.get(DATA_GRAB_TIMEOUT); }

    public void setGrabTimeout(int timeout) { this.entityData.set(DATA_GRAB_TIMEOUT, Math.max(0, timeout)); }

    public int getGrabMaxTimeout() { return OWAttacksConstants.Orangutan.GRAB_MAX_TIMEOUT; }

    public int getLeapState() { return this.entityData.get(DATA_LEAP_STATE); }

    public boolean isFracasActive() { return this.entityData.get(DATA_FRACAS_TICKS) > 0; }

    public int getUltimateKillCount() { return this.entityData.get(DATA_ULTIMATE_KILLS); }

    private void setUltimateKillCount(int count) { this.entityData.set(DATA_ULTIMATE_KILLS, Math.max(0, count)); }


    @Override
    public void tickRidden(Player player, Vec3 travelVector) {
        super.tickRidden(player, travelVector);
        if (this.isLocalCanopyPilot()) canopy.tickRider(player);
    }

    @Override
    protected void afterRiddenTick(Player player, float yawOBefore, float yawBefore, float bodyBefore) {
        if (this.getCanopyMode() == OrangutanCanopy.NONE) return;
        this.yRotO = yawOBefore;
        this.setYRot(yawBefore);
        this.yBodyRot = this.level().isClientSide() ? bodyBefore : yawBefore;
        this.yHeadRot = this.yBodyRot;
    }

    @Override
    protected boolean ownsRiddenMotion() {
        return this.isLocalCanopyPilot() && canopy.ownsMotion();
    }

    @Override
    protected float getJumpPower() {
        if (this.getControllingPassenger() != null) return super.getJumpPower();
        return super.getJumpPower() * AI_STEP_JUMP_FACTOR;
    }

    @Override
    protected boolean absorbsFallDamage() {
        return canopyFallGrace > 0 || this.getCanopyMode() != OrangutanCanopy.NONE || this.getLeapState() != LEAP_NONE;
    }

    @Override
    protected int calculateFallDamage(float distance, float multiplier) {
        return super.calculateFallDamage(distance - CANOPY_SAFE_FALL, multiplier);
    }

    @Override
    public boolean onClimbable() {
        if (this.getControllingPassenger() instanceof Player) {
            return this.getCanopyMode() == OrangutanCanopy.NONE && super.onClimbable();
        }
        return wildClimbing || super.onClimbable();
    }

    @Override
    public boolean canStartCombo() {
        return super.canStartCombo() && this.getCanopyMode() == OrangutanCanopy.NONE;
    }

    private boolean isLocalCanopyPilot() {
        return this.level().isClientSide() && this.isControlledByLocalInstance() && this.getControllingPassenger() instanceof Player;
    }

    private boolean canWildClimb() {
        return this.isAlive() && !this.isSitting() && !this.isSleeping() && !this.isNapping() && !this.isKnockedOut()
                && !this.isInWater() && !this.isInLava() && !this.isBaby();
    }

    private void tickCanopyServer() {
        if (canopyFallGrace > 0) canopyFallGrace--;
        int mode = this.entityData.get(DATA_CANOPY_MODE);
        if (wildScriptedClimb) {
            if (this.isVehicle() || !this.isAlive()) {
                this.endWildClimb();
            } else {
                this.fallDistance = 0f;
                canopyFallGrace = CANOPY_FALL_GRACE_TICKS;
                return;
            }
        }
        if (this.getControllingPassenger() instanceof Player) {
            wildClimbing = false;
            if (mode != OrangutanCanopy.NONE) {
                this.fallDistance = 0f;
                canopyFallGrace = CANOPY_FALL_GRACE_TICKS;
            }
            return;
        }
        Direction face = canWildClimb() && this.horizontalCollision
                ? OrangutanCanopy.gripFaceAround(this.level(), this.getBoundingBox(), Direction.fromYRot(this.getYRot()))
                : null;
        wildClimbing = face != null;
        int wanted = wildClimbing && !this.onGround() ? OrangutanCanopy.CLIMB : OrangutanCanopy.NONE;
        if (wanted != mode) this.entityData.set(DATA_CANOPY_MODE, wanted);
        if (face != null) {
            this.entityData.set(DATA_CANOPY_FACE, face.toYRot());
            this.fallDistance = 0f;
            canopyFallGrace = CANOPY_FALL_GRACE_TICKS;
        }
    }

    private void tickCanopyClient() {
        climbBlendO = climbBlend;
        hangBlendO = hangBlend;
        leapBlendO = leapBlend;
        canopyMoveBlendO = canopyMoveBlend;
        canopyDistanceO = canopyDistance;
        climbRiseO = climbRise;
        climbSideO = climbSide;
        climbSideRightO = climbSideRight;
        climbSideLeftO = climbSideLeft;

        if (!this.isLocalCanopyPilot() && canopy.mode() != OrangutanCanopy.NONE) canopy.reset();

        int mode = this.getCanopyMode();
        boolean airborne = (mode == OrangutanCanopy.LAUNCH || this.getLeapState() == LEAP_AIR) && !this.onGround();
        climbBlend = Mth.approach(climbBlend, mode == OrangutanCanopy.CLIMB ? 1f : 0f, CANOPY_BLEND_SPEED);
        hangBlend = Mth.approach(hangBlend, mode == OrangutanCanopy.HANG ? 1f : 0f, CANOPY_BLEND_SPEED);
        leapBlend = Mth.approach(leapBlend, airborne ? 1f : 0f, CANOPY_BLEND_SPEED);
        if (mode == OrangutanCanopy.MANTLE) {
            climbBlend = 0f;
            climbBlendO = 0f;
        }

        double moved = Math.sqrt(Mth.square(this.getX() - this.xo) + Mth.square(this.getY() - this.yo) + Mth.square(this.getZ() - this.zo));
        boolean gripping = mode == OrangutanCanopy.CLIMB || mode == OrangutanCanopy.HANG;
        if (gripping) {
            canopyDistance += moved;
            canopyStepAccumulator += moved;
            if (canopyStepAccumulator >= CANOPY_STEP_DISTANCE) {
                canopyStepAccumulator -= CANOPY_STEP_DISTANCE;
                playCanopyStep(mode);
            }
        } else {
            canopyStepAccumulator = CANOPY_STEP_DISTANCE * 0.6;
        }
        canopyMoveBlend = Mth.approach(canopyMoveBlend, gripping && moved > CANOPY_MOVING_SPEED ? 1f : 0f, CANOPY_MOVE_BLEND_SPEED);
        float sideRightTarget = 0f;
        float sideLeftTarget = 0f;
        if (mode == OrangutanCanopy.CLIMB) {
            float yaw = this.getYRot() * Mth.DEG_TO_RAD;
            double rise = this.getY() - this.yo;
            double lateral = -(this.getX() - this.xo) * Mth.cos(yaw) - (this.getZ() - this.zo) * Mth.sin(yaw);
            climbRise += rise;
            climbSide += Math.abs(lateral);
            double total = Math.abs(rise) + Math.abs(lateral);
            if (moved > CANOPY_MOVING_SPEED && total > 1.0E-4) {
                float share = (float) (Math.abs(lateral) / total);
                if (lateral > 0) sideRightTarget = share;
                else sideLeftTarget = share;
            } else {
                sideRightTarget = climbSideRight;
                sideLeftTarget = climbSideLeft;
            }
        }
        climbSideRight = Mth.approach(climbSideRight, sideRightTarget, CLIMB_SIDE_BLEND_SPEED);
        climbSideLeft = Mth.approach(climbSideLeft, sideLeftTarget, CLIMB_SIDE_BLEND_SPEED);

        if (canopyFlipTicks > 0 && --canopyFlipTicks == 0) {
            canopyFlipState.stop();
            canopySideFlipState.stop();
        }
        if (canopyMantleTicks > 0 && --canopyMantleTicks == 0) canopyMantleState.stop();
        if (canopyLandTicks > 0 && --canopyLandTicks == 0) canopyLandState.stop();
    }

    private void playCanopyStep(int mode) {
        BlockState grip = this.canopyGripState(mode);
        if (grip.isAir()) return;
        SoundType sound = grip.getSoundType();
        this.level().playLocalSound(this.getX(), this.getY() + 0.8, this.getZ(), sound.getHitSound(), SoundSource.NEUTRAL,
                sound.getVolume() * 0.55f, sound.getPitch() * (0.8f + this.random.nextFloat() * 0.2f), false);
        Vec3 at = this.canopyGripPoint(mode);
        for (int i = 0; i < 3; i++) {
            this.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, grip),
                    at.x + (this.random.nextDouble() - 0.5) * 0.6, at.y + (this.random.nextDouble() - 0.5) * 0.6, at.z + (this.random.nextDouble() - 0.5) * 0.6,
                    0, -0.05, 0);
        }
    }

    private Vec3 canopyGripPoint(int mode) {
        double half = this.getBbWidth() * 0.5;
        if (mode == OrangutanCanopy.HANG) return new Vec3(this.getX(), this.getBoundingBox().maxY + 0.1, this.getZ());
        if (mode == OrangutanCanopy.CLIMB || mode == OrangutanCanopy.MANTLE) {
            Vec3 face = Vec3.directionFromRotation(0f, this.getCanopyFaceYaw());
            return new Vec3(this.getX() + face.x * (half + 0.15), this.getY() + this.getBbHeight() * 0.6, this.getZ() + face.z * (half + 0.15));
        }
        return new Vec3(this.getX(), this.getY() - 0.2, this.getZ());
    }

    private BlockState canopyGripState(int mode) {
        return this.level().getBlockState(BlockPos.containing(this.canopyGripPoint(mode)));
    }

    public int getCanopyMode() {
        if (this.isLocalCanopyPilot()) return canopy.mode();
        return this.entityData.get(DATA_CANOPY_MODE);
    }

    public float getCanopyFaceYaw() {
        if (this.isLocalCanopyPilot()) return canopy.faceYaw();
        return this.entityData.get(DATA_CANOPY_FACE);
    }

    public boolean isCanopyLocked() {
        return this.isCombo() || this.getGrabPhase() != GRAB_NONE || this.isFracasActive()
                || this.getLeapState() == LEAP_CHARGING || this.getLeapState() == LEAP_DIVE || this.getLeapState() == LEAP_IMPACT;
    }

    public void onLocalCanopyChanged(int mode, float faceYaw, int event) {
        if (event != OrangutanCanopy.EVENT_NONE) this.startCanopyEventAnimation(event);
    }

    public void receiveCanopyState(int mode, float faceYaw, int event) {
        int safeMode = Mth.clamp(mode, OrangutanCanopy.NONE, OrangutanCanopy.MANTLE);
        this.entityData.set(DATA_CANOPY_MODE, safeMode);
        this.entityData.set(DATA_CANOPY_FACE, Mth.wrapDegrees(faceYaw));
        if (safeMode != OrangutanCanopy.NONE) {
            this.fallDistance = 0f;
            canopyFallGrace = CANOPY_FALL_GRACE_TICKS;
        }
        if (event <= OrangutanCanopy.EVENT_NONE || event > OrangutanCanopy.EVENT_HOP) return;
        canopyEventSeq = (canopyEventSeq + 1) & 0xFFFFFF;
        this.entityData.set(DATA_CANOPY_EVENT, (canopyEventSeq << 4) | event);
        this.playCanopyEvent(event, safeMode);
    }

    private void playCanopyEvent(int event, int mode) {
        BlockState grip = this.canopyGripState(event == OrangutanCanopy.EVENT_LAND ? OrangutanCanopy.NONE : mode);
        SoundType sound = grip.getSoundType();
        switch (event) {
            case OrangutanCanopy.EVENT_GRIP -> {
                if (!grip.isAir()) this.playSound(sound.getHitSound(), sound.getVolume() * 0.9f, sound.getPitch() * 0.85f);
                this.canopyBurst(grip, mode, 6);
            }
            case OrangutanCanopy.EVENT_LAUNCH, OrangutanCanopy.EVENT_HOP -> {
                this.playSound(SoundEvents.GOAT_LONG_JUMP, 0.8f, 1.1f + this.random.nextFloat() * 0.15f);
                this.canopyBurst(grip, mode, 4);
            }
            case OrangutanCanopy.EVENT_FLIP, OrangutanCanopy.EVENT_SIDE_FLIP -> {
                this.playSound(SoundEvents.GOAT_LONG_JUMP, 0.9f, 1.25f);
                this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.45f, 1.7f);
                if (this.random.nextFloat() < 0.35f) this.playSound(SoundEvents.PANDA_AMBIENT, 0.9f, 1.35f);
                this.canopyBurst(grip, mode, 8);
            }
            case OrangutanCanopy.EVENT_MANTLE -> {
                if (!grip.isAir()) this.playSound(sound.getStepSound(), sound.getVolume(), sound.getPitch() * 0.8f);
                this.canopyBurst(grip, mode, 5);
            }
            case OrangutanCanopy.EVENT_LAND -> {
                if (!grip.isAir()) this.playSound(sound.getFallSound(), sound.getVolume(), sound.getPitch() * 0.75f);
                this.canopyBurst(grip, OrangutanCanopy.NONE, 10);
            }
            default -> {
            }
        }
    }

    private void canopyBurst(BlockState state, int mode, int count) {
        if (state.isAir() || !(this.level() instanceof ServerLevel server)) return;
        Vec3 at = this.canopyGripPoint(mode);
        server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), at.x, at.y, at.z, count, 0.35, 0.3, 0.35, 0.12);
    }

    private void tickWildCuriosityServer() {
        int greeting = this.entityData.get(DATA_GREETING);
        if (greeting > 0) this.entityData.set(DATA_GREETING, greeting - 1);
        if (!this.hasMouthItem()) return;
        if (this.isTame() || --mouthItemTicks <= 0) this.dropMouthItem();
    }

    public ItemStack getMouthItem() { return this.entityData.get(DATA_MOUTH_ITEM); }

    public boolean hasMouthItem() { return !this.getMouthItem().isEmpty(); }

    public boolean stealFrom(Player player) {
        ItemStack held = player.getMainHandItem();
        if (held.isEmpty() || this.hasMouthItem()) return false;
        ItemStack taken = held.split(1);
        this.entityData.set(DATA_MOUTH_ITEM, taken);
        mouthItemTicks = MOUTH_ITEM_MIN_TICKS + this.random.nextInt(MOUTH_ITEM_MAX_TICKS - MOUTH_ITEM_MIN_TICKS);
        this.setPersistenceRequired();
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.NEUTRAL, 0.9f, 0.7f);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PANDA_AMBIENT, SoundSource.NEUTRAL, 1.2f, 1.5f);
        this.swing(InteractionHand.MAIN_HAND);
        return true;
    }

    public void dropMouthItem() {
        if (!this.hasMouthItem()) return;
        ItemStack stack = this.getMouthItem().copy();
        this.entityData.set(DATA_MOUTH_ITEM, ItemStack.EMPTY);
        mouthItemTicks = 0;
        this.spawnAtLocation(stack, 0.6f);
    }

    public void setGreeting(int ticks) { this.entityData.set(DATA_GREETING, Math.max(0, ticks)); }

    public boolean isGreeting() { return this.entityData.get(DATA_GREETING) > 0; }

    public boolean isWildScriptedClimb() { return wildScriptedClimb; }

    public void beginWildClimb(float faceYaw) {
        wildScriptedClimb = true;
        this.noPhysics = true;
        this.setNoGravity(true);
        this.setDeltaMovement(Vec3.ZERO);
        this.getNavigation().stop();
        this.entityData.set(DATA_CANOPY_MODE, OrangutanCanopy.CLIMB);
        this.entityData.set(DATA_CANOPY_FACE, Mth.wrapDegrees(faceYaw));
        this.broadcastCanopyEvent(OrangutanCanopy.EVENT_GRIP);
    }

    public void endWildClimb() {
        if (!wildScriptedClimb) return;
        wildScriptedClimb = false;
        this.noPhysics = false;
        this.setNoGravity(false);
        this.entityData.set(DATA_CANOPY_MODE, OrangutanCanopy.NONE);
        canopyFallGrace = Math.max(canopyFallGrace, CANOPY_FALL_GRACE_TICKS);
    }

    public void wildCanopyLeap(Vec3 direction) {
        this.endWildClimb();
        Vec3 flat = new Vec3(direction.x, 0, direction.z);
        flat = flat.lengthSqr() > 1.0E-4 ? flat.normalize() : Vec3.ZERO;
        this.setDeltaMovement(flat.x * 0.72, 0.45, flat.z * 0.72);
        this.hasImpulse = true;
        this.setYRot((float) (Mth.atan2(flat.z, flat.x) * Mth.RAD_TO_DEG) - 90f);
        this.yBodyRot = this.getYRot();
        canopyFallGrace = WILD_LEAP_FALL_GRACE_TICKS;
        this.broadcastCanopyEvent(OrangutanCanopy.EVENT_FLIP);
    }

    private void broadcastCanopyEvent(int event) {
        canopyEventSeq = (canopyEventSeq + 1) & 0xFFFFFF;
        this.entityData.set(DATA_CANOPY_EVENT, (canopyEventSeq << 4) | event);
    }

    private void startCanopyEventAnimation(int event) {
        switch (event) {
            case OrangutanCanopy.EVENT_FLIP -> {
                canopySideFlipState.stop();
                canopyFlipState.start(this.tickCount);
                canopyFlipTicks = FLIP_TICKS;
            }
            case OrangutanCanopy.EVENT_SIDE_FLIP -> {
                canopyFlipState.stop();
                canopySideFlipState.start(this.tickCount);
                canopyFlipTicks = FLIP_TICKS;
            }
            case OrangutanCanopy.EVENT_MANTLE -> {
                canopyMantleState.start(this.tickCount);
                canopyMantleTicks = MANTLE_TICKS + 1;
            }
            case OrangutanCanopy.EVENT_LAND -> {
                canopyLandState.start(this.tickCount);
                canopyLandTicks = LAND_TICKS;
            }
            default -> {
            }
        }
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (DATA_CANOPY_EVENT.equals(accessor) && this.level().isClientSide() && this.tickCount > 2 && !this.isLocalCanopyPilot()) {
            this.startCanopyEventAnimation(this.entityData.get(DATA_CANOPY_EVENT) & 15);
        }
        if (DATA_GRAB_PHASE.equals(accessor) && this.level().isClientSide() && this.tickCount > 2) {
            this.onGrabPhaseChanged(this.getGrabPhase());
        }
        if (DATA_LEAP_STATE.equals(accessor) && this.level().isClientSide() && this.tickCount > 2) {
            this.onLeapStateChanged(this.getLeapState());
        }
    }

    public float climbBlend(float partialTick) {
        return Mth.lerp(partialTick, climbBlendO, climbBlend);
    }

    public float hangBlend(float partialTick) {
        return Mth.lerp(partialTick, hangBlendO, hangBlend);
    }

    public float leapBlend(float partialTick) {
        return Mth.lerp(partialTick, leapBlendO, leapBlend);
    }

    public float canopyMoveBlend(float partialTick) {
        return Mth.lerp(partialTick, canopyMoveBlendO, canopyMoveBlend);
    }

    public long climbRiseMs(float partialTick) {
        double rise = Mth.lerp(partialTick, climbRiseO, climbRise);
        return Math.floorMod((long) (rise / CLIMB_CYCLE_BLOCKS * 1000.0), 1000L);
    }

    public long climbSideMs(float partialTick) {
        double side = Mth.lerp(partialTick, climbSideO, climbSide);
        return Math.floorMod((long) (side / CLIMB_SIDE_CYCLE_BLOCKS * 1000.0), 1000L);
    }

    public float climbSideRight(float partialTick) {
        return Mth.lerp(partialTick, climbSideRightO, climbSideRight);
    }

    public float climbSideLeft(float partialTick) {
        return Mth.lerp(partialTick, climbSideLeftO, climbSideLeft);
    }

    public long canopyPhaseMs(float partialTick, boolean hanging) {
        double distance = Mth.lerp(partialTick, canopyDistanceO, canopyDistance);
        return hanging ? (long) (distance / HANG_CYCLE_BLOCKS * 1200.0) : (long) (distance / CLIMB_CYCLE_BLOCKS * 1000.0);
    }

    // ==================================================
    //                    ANIMATIONS
    // ==================================================

    private void setupAnimationState() {
        createIdleAnimation(true);
        createSitAnimation(true);

        boolean napPose = this.isNapping() || (this.isSleeping() && !this.hasSedationAnimations());
        createTransitionAnimation("orangutanNapIn", napInState, napPose, NAP_TRANSITION_TICKS);
        createTransitionAnimation("orangutanNapOut", napOutState, !napPose, NAP_TRANSITION_TICKS);

        handleIdleGestures();
        setupComboAnimations();
    }

    private void handleIdleGestures() {
        if (!this.isGreeting()) {
            greetingPlayed = false;
        } else if (!greetingPlayed && standPhase == 0 && this.onGround() && !this.isVehicle()) {
            greetingPlayed = true;
            stopIdleGestures();
            idleGestureTicks = 0;
            standPhase = 1;
            standTicks = STAND_UP_TICKS;
            this.standUpAnimationState.start(this.tickCount);
        }
        if (standPhase != 0) {
            tickStandGesture();
            return;
        }
        if (idleGestureTicks > 0 && --idleGestureTicks <= 0) stopIdleGestures();
        if (!canPlayIdleGesture()) {
            if (idleGestureTicks > 0) {
                idleGestureTicks = 0;
                stopIdleGestures();
            }
            return;
        }
        if (idleGestureTicks > 0 || --idleGestureCooldown > 0) return;

        idleGestureCooldown = IDLE_GESTURE_MIN_DELAY + this.random.nextInt(IDLE_GESTURE_MAX_DELAY - IDLE_GESTURE_MIN_DELAY);
        int roll = this.random.nextInt(3);
        if (roll == 0) {
            this.idleGestureAnimationState.start(this.tickCount);
            idleGestureTicks = IDLE_GESTURE_TICKS;
        } else if (roll == 1) {
            this.eatGestureAnimationState.start(this.tickCount);
            idleGestureTicks = EAT_GESTURE_TICKS;
        } else {
            standPhase = 1;
            standTicks = STAND_UP_TICKS;
            this.standUpAnimationState.start(this.tickCount);
        }
    }

    private void tickStandGesture() {
        boolean interrupted = this.isGreeting() ? !this.onGround() || this.isVehicle() || this.getTarget() != null : !canPlayIdleGesture();
        if (interrupted && standPhase != 3) {
            standPhase = 3;
            standTicks = STAND_DOWN_TICKS;
            this.standUpAnimationState.stop();
            this.standingAnimationState.stop();
            this.standDownAnimationState.start(this.tickCount);
            return;
        }
        if (--standTicks > 0) return;
        switch (standPhase) {
            case 1 -> {
                standPhase = 2;
                standTicks = STANDING_TICKS;
                this.standUpAnimationState.stop();
                this.standingAnimationState.start(this.tickCount);
            }
            case 2 -> {
                standPhase = 3;
                standTicks = STAND_DOWN_TICKS;
                this.standingAnimationState.stop();
                this.standDownAnimationState.start(this.tickCount);
            }
            default -> {
                standPhase = 0;
                this.standDownAnimationState.stop();
            }
        }
    }

    private void stopIdleGestures() {
        this.idleGestureAnimationState.stop();
        this.eatGestureAnimationState.stop();
    }

    public boolean canPlayIdleGesture() {
        return this.getTarget() == null && !this.isNapping() && !this.isSleeping() && !this.isSitting() && !this.isMoving()
                && !this.isInWater() && !this.isCombo() && !isKnockedOut() && !this.isVehicle() && this.onGround();
    }

    private void setupComboAnimations() {
        setupComboAnimation(1, attack1Combo, attack1ComboTimer, (int) (28 / comboSpeedMultiplier));
        setupComboAnimation(2, attack2Combo, attack2ComboTimer, (int) (28 / comboSpeedMultiplier));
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
        if (entity instanceof OrangutanEntity orangutan) {
            orangutan.setVariant(OrangutanVariant.byId(variant));
            orangutan.setInitialVariant(OrangutanVariant.byId(variant));
        }
    }

    public OrangutanVariant getVariant() {
        return OrangutanVariant.byId(this.getTypeVariant() & 255);
    }

    public void setVariant(OrangutanVariant variant) {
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

    public OrangutanVariant getInitialVariant() {
        return OrangutanVariant.byId(this.entityData.get(DATA_INITIAL_VARIANT));
    }

    public void setInitialVariant(OrangutanVariant variant) {
        this.entityData.set(DATA_INITIAL_VARIANT, variant.getId());
    }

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
        tag.putInt("ultimateKillCount", this.getUltimateKillCount());
        if (this.hasMouthItem()) tag.put("mouthItem", this.getMouthItem().save(this.registryAccess()));
        tag.putInt("mouthItemTicks", this.mouthItemTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(DATA_INITIAL_VARIANT, tag.getInt("getInitialVariant"));
        this.entityData.set(VARIANT, tag.getInt("Variant"));
        this.foodGiven = tag.getInt("foodGiven");
        this.foodWanted = tag.getInt("foodWanted");
        this.setUltimateKillCount(tag.getInt("ultimateKillCount"));
        if (tag.contains("mouthItem")) this.entityData.set(DATA_MOUTH_ITEM, ItemStack.parse(this.registryAccess(), tag.getCompound("mouthItem")).orElse(ItemStack.EMPTY));
        this.mouthItemTicks = tag.getInt("mouthItemTicks");
        this.setNoGravity(false);
        if (this.getSkinIndex() != 0) { this.nbtRestoring = true; this.changeSkin(this.getSkinIndex(), false); this.nbtRestoring = false; }
    }

    @Override
    protected int getDefaultSkinIndex() { return DEFAULT_SKIN_INDEX; }

    private static final List<OWSedationImpact> SEDATION_IMPACTS = List.of(
            new OWSedationImpact(30, -9f, 0f, 0.8f),
            new OWSedationImpact(36, -8f, 18f, 0.35f)
    );

    @Override
    public List<OWSedationImpact> sedationImpacts() {
        return SEDATION_IMPACTS;
    }

    @Override
    protected int experienceRewardMin() {
        return 5;
    }

    @Override
    protected int experienceRewardMax() {
        return 9;
    }

    class OrangutanMeleeAttackGoal extends MeleeAttackGoal {

        public OrangutanMeleeAttackGoal() {
            super(OrangutanEntity.this, 2.0, true);
        }

        @Override
        public boolean canUse() {
            if (OrangutanEntity.this.isSedatedFleeing()) return false;
            return super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            if (OrangutanEntity.this.isSedatedFleeing()) return false;
            return super.canContinueToUse();
        }

        @Override
        public void start() {
            super.start();
            OrangutanEntity.this.setRunning(true);
        }

        @Override
        public void stop() {
            super.stop();
            OrangutanEntity.this.setRunning(false);
        }

        @Override
        protected boolean canPerformAttack(LivingEntity entity) {
            double reach = OWAttacksConstants.Orangutan.MELEE_REACH;
            return this.isTimeToAttack()
                    && this.mob.distanceToSqr(entity) <= reach * reach
                    && this.mob.getSensing().hasLineOfSight(entity);
        }

        @Override
        protected void checkAndPerformAttack(LivingEntity target) {
            if (this.mob.hasEffect(OWEffects.FRACTURE.getDelegate())) return;
            if (!this.canPerformAttack(target)) return;

            if (!OrangutanEntity.this.isCombo()) {
                OrangutanEntity.this.setCombo(true, 1);
            } else if (OrangutanEntity.this.isPauseCombo()) {
                OrangutanEntity.this.playerContinueCombo = true;
            }
        }
    }
}
