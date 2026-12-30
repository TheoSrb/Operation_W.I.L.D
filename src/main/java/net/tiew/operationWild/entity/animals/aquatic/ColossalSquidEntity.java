package net.tiew.operationWild.entity.animals.aquatic;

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
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.goal.TryFindWaterGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.advancements.OWAdvancementAwards;
import net.tiew.operationWild.core.OWTags;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.OWWaterEntity;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import net.tiew.operationWild.entity.breakout.OWBreakLevel;
import net.tiew.operationWild.entity.config.IOWEntity;
import net.tiew.operationWild.entity.config.IOWRideable;
import net.tiew.operationWild.entity.config.IOWTamable;
import net.tiew.operationWild.entity.config.OWEntityConfig;
import net.tiew.operationWild.entity.config.OWTargetLists;
import net.tiew.operationWild.entity.goals.colossal_squid.ColossalSquidWanderGoal;
import net.tiew.operationWild.entity.goals.colossal_squid.ColossalSquidWildGrabGoal;
import net.tiew.operationWild.entity.goals.global.OWAttackGoal;
import net.tiew.operationWild.entity.taming.OWSedationImpact;
import net.tiew.operationWild.entity.variants.ColossalSquidVariant;
import net.tiew.operationWild.item.OWItems;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import net.tiew.operationWild.entity.skin.OWSkinFx;

import static net.tiew.operationWild.core.OWUtils.RANDOM;

public class ColossalSquidEntity extends OWWaterEntity implements IOWEntity, IOWTamable, IOWRideable {
    // ==================================================
    //              CONSTANTES PRINCIPALES
    // ==================================================

    public static final double TAMING_EXPERIENCE = 500.0;
    public static final int MAX_SOMNOLENCE = 7000;
    public static final int SOMNOLENCE_LOSS_INTERVAL = 3;
    public static final int SOMNOLENCE_LOSS_INTERVAL_ASLEEP = 3;
    public static final int FOOD_WANTED_MIN = 8;
    public static final int FOOD_WANTED_MAX = 12;
    public static final int ENTITY_COLOR = 0xCD6D5D;

    private static final float MAX_VITAL_ENERGY = 360f;

    public static final int GRAB_NONE = 0;
    public static final int GRAB_PREPARE = 1;
    public static final int GRAB_LUNGE = 2;
    public static final int GRAB_PULL = 3;
    public static final int GRAB_HOLD = 4;
    public static final int GRAB_RELEASE = 5;
    public static final int GRAB_MISS = 6;

    private static final int SEDATION_WAKE_TICKS = 40;
    private static final float VOICE_PITCH = 0.5f;
    private static final float SEAT_LOCAL_Y = -9f;
    private static final float SEAT_LOCAL_Z = 21f;
    private static final float SEAT_SINK = 0.2f;
    private static final float MODEL_ORIGIN_Y = 1.501f;
    private static final double REST_SEAT_HEIGHT = 1.125;
    private static final double REST_SEAT_FORWARD = 0.25;
    private static final int AIR_LOSS_OUT_OF_WATER = 2;
    private static final int AIR_GAIN_IN_WATER = 8;
    private static final int DRY_OUT_DAMAGE_INTERVAL = 20;
    private static final float DRY_OUT_DAMAGE = 2.0f;
    private static final double COMBO_WIDTH = 4.5;
    private static final double COMBO_HEIGHT = 4.0;
    private static final double COMBO_REACH = 7.0;
    private static final double WILD_COMBAT_RANGE = 10.0;
    private static final float COMBAT_SLOW_TURNING = 1.0f;
    private static final float COMBAT_SLOW_FACING = 0.75f;
    private static final float COMBAT_SLOW_RESPONSE = 0.12f;
    private static final float COMBAT_SLOW_SPEED_LOSS = 0.35f;
    private static final float COMBAT_SLOW_ROTATION_LOSS = 0.7f;
    private static final float COMBAT_PITCH_RATE = 0.03f;
    private static final float BASE_ROTATION_SPEED = 0.0325f;
    private static final float FREE_YAW_CAP = 15f;
    private static final float WILD_MIN_TURN_STEP = OWEntity.MIN_TURN_STEP * 0.5f;
    private static final float COMBAT_YAW_CAP_FACING = 1.4f;
    private static final float COMBAT_YAW_CAP_TURNING = 0.6f;
    private static final float FREE_PITCH_CAP = 90f;
    private static final float COMBAT_PITCH_CAP = 0.9f;
    private static final float COMBAT_ROTATION_RESPONSE = 0.08f;

    private static final double SWIM_PERIOD_TICKS = 40.0;
    private static final float PULSE_START = 13f / 36f;
    private static final float PULSE_RISE = 6f / 36f;
    private static final float PULSE_DECAY = 12f / 36f;
    private static final float PULSE_TAIL = (float) Math.exp(-(1f - PULSE_RISE) / PULSE_DECAY);
    private static final float PULSE_GLIDE = 0.45f;
    private static final float PULSE_AMPLITUDE = 1.6075f;
    private static final float STROKE_MEAN = strokeMean();
    private static final double WILD_CRUISE_SPEED = 0.13;
    private static final double WILD_MAX_SPEED = 0.26;
    private static final double WILD_PANIC_BOOST = 1.45;
    private static final double WILD_PANIC_MAX_SPEED = 0.38;
    private static final double WILD_SPEED_EXPONENT = 0.6;
    private static final double WILD_GLIDE_DRAG = 0.94;
    private static final double WILD_IDLE_DRAG = 0.9;
    private static final float COMBAT_YAW_CAP_AIMING = 2.0f;
    private static final float COMBO_ROTATION_BOOST = 3.0f;
    private static final float JET_PHASE = 14f / 36f;
    private static final float WHIP_PHASE = 19f / 36f;
    private static final float STROKE_MIN_SWIM = 0.12f;
    private static final float GLIDE_BUBBLE_FROM = 0.45f;
    private static final float GLIDE_BUBBLE_CHANCE = 0.45f;

    private static final EntityDataAccessor<Integer> DATA_INITIAL_VARIANT = SynchedEntityData.defineId(ColossalSquidEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> COMBAT_FACING = SynchedEntityData.defineId(ColossalSquidEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> TURN_ID = SynchedEntityData.defineId(ColossalSquidEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FLIP_ID = SynchedEntityData.defineId(ColossalSquidEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> GRAB_PHASE = SynchedEntityData.defineId(ColossalSquidEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> GRABBED_TARGET_ID = SynchedEntityData.defineId(ColossalSquidEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> GRAB_FOCUS_ID = SynchedEntityData.defineId(ColossalSquidEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> GRAB_PULL_TICKS = SynchedEntityData.defineId(ColossalSquidEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> GRAB_TIMEOUT = SynchedEntityData.defineId(ColossalSquidEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> REEL_STRUGGLE = SynchedEntityData.defineId(ColossalSquidEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> INK_ID = SynchedEntityData.defineId(ColossalSquidEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MAELSTROM_ID = SynchedEntityData.defineId(ColossalSquidEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> INK_SPEED = SynchedEntityData.defineId(ColossalSquidEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> ULTIMATE_KILL_COUNT = SynchedEntityData.defineId(ColossalSquidEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SUBMARINE_ID = SynchedEntityData.defineId(ColossalSquidEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SUBMARINE_PHASE = SynchedEntityData.defineId(ColossalSquidEntity.class, EntityDataSerializers.INT);
    public static final int SUBMARINE_NONE = 0;
    public static final int SUBMARINE_LUNGE = 1;
    public static final int SUBMARINE_SEIZE = 2;
    public static final int SUBMARINE_SHAKE = 3;
    public static final int SUBMARINE_FINALE = 4;

    // ==================================================
    //             COMPTEURS ET ANIMATIONS
    // ==================================================

    public final AnimationState eyesAnimationState = new AnimationState();
    public final AnimationState combatIdleAnimationState = new AnimationState();
    public final AnimationState napAnimationState = new AnimationState();
    public final AnimationState beachedAnimationState = new AnimationState();
    public final AnimationState turnToCombatAnimationState = new AnimationState();
    public final AnimationState turnToSwimAnimationState = new AnimationState();
    public final AnimationState grabPrepareAnimationState = new AnimationState();
    public final AnimationState grabLungeAnimationState = new AnimationState();
    public final AnimationState grabPullAnimationState = new AnimationState();
    public final AnimationState grabHoldAnimationState = new AnimationState();
    public final AnimationState grabReleaseAnimationState = new AnimationState();
    public final AnimationState grabMissAnimationState = new AnimationState();
    public final AnimationState inkAnimationState = new AnimationState();
    public final AnimationState maelstromAnimationState = new AnimationState();
    public final AnimationState submarineSeizeAnimationState = new AnimationState();
    public final AnimationState submarineShakeAnimationState = new AnimationState();
    public final AnimationState submarineFinaleAnimationState = new AnimationState();
    public int submarinePhaseStartTick = -1000;
    private int lastSubmarinePhase = SUBMARINE_NONE;
    private int submarinePhaseTicks = 0;
    private int submarineCooldown = 0;
    private int scaldTicks = 0;
    private Vec3 scaldOrigin = Vec3.ZERO;
    private boolean submarineThrown = false;
    public int maelstromStartTick = -1000;
    private int lastMaelstromId = 0;
    private int maelstromTicks = 0;
    private boolean pendingMaelstrom = false;

    /** Bout de chaque tentacule, relevé à chaque image par le modèle : décalage monde depuis la position rendue. */
    public final Vec3[] tipOffsets = new Vec3[TIP_COUNT];
    private final Vec3[] lastTipWorld = new Vec3[TIP_COUNT];
    public static final int TIP_COUNT = 10;

    @Nullable
    public Vec3 beakOffset = null;
    private static final float BEAK_FORWARD = 2.65f;
    private static final float BEAK_HEIGHT = 0.38f;
    private static final float PREY_GAZE_RESPONSE = 0.2f;
    private static final float KO_BEAK_FORWARD = -1.98f;
    private static final float KO_BEAK_HEIGHT = 0.24f;
    private static final double HOLD_PIVOT_HEIGHT = 0.501;
    private static final double SUBMARINE_GAZE_HEIGHT = 0.626;
    private static final double SUBMARINE_WINDOW_FORWARD = 3.75;
    private static final double SUBMARINE_GAZE_FORWARD = 3.2;

    public static final int DRIFT_LEVELS = 8;
    public final org.joml.Vector3f[] drift = driftLevels();
    public final org.joml.Vector3f[] driftO = driftLevels();
    private final org.joml.Vector3f[] driftVelocity = driftLevels();
    public float driftWeight = 1f;
    public float driftWeightO = 1f;
    @Nullable
    public org.joml.Vector3f tentacleAxis = null;
    @Nullable
    private org.joml.Quaternionf driftBodyO = null;
    private static final float DRIFT_FULL_SPEED = 0.45f;
    private static final float DRIFT_AMPLITUDE = 2f;
    private static final float DRIFT_HOLD_STILL = 0.45f;
    private static final float DRIFT_HOLD_SWIM = 0.9f;
    private static final float DRIFT_STIFF_STILL = 0.5f;
    private static final float DRIFT_STIFF_SWIM = 0.32f;
    private static final float DRIFT_DAMP_STILL = 0.78f;
    private static final float DRIFT_DAMP_SWIM = 0.68f;
    private static final float DRIFT_FLOW_BEND = 0.6f;
    private static final float DRIFT_MAX_ANGLE = 2.4f;
    private static final float DRIFT_MAX_STEP = 0.35f;
    private static final float DRIFT_FLIP_STEP = 1.2f;
    private static final float DRIFT_WEIGHT_STEP = 0.1f;

    private int outOfWaterTicks = 0;
    private static final int BREACH_AIRTIME_TICKS = 40;

    public float reelWeight = 0f;
    public float reelWeightO = 0f;
    @Nullable
    public Vec3 reelTarget = null;
    private static final float REEL_LUNGE_FROM = 2f;
    private static final float REEL_FADE = 0.2f;
    private static final float REEL_SETTLE_DISTANCE = 2.5f;
    private static final float REEL_SETTLE_TICKS = 6f;
    private static final float REEL_RETURN_STEP = 0.25f;

    public int turnStartTick = -1000;
    public int inkStartTick = -1000;

    // ==================================================
    //                VARIABLES PROPRES
    // ==================================================

    public volatile float bodyAnimY = 0f;
    public volatile float bodyAnimYRot = 0f;
    public volatile org.joml.Matrix4f seatMatrix = null;
    public volatile org.joml.Matrix4f riderMatrix = null;

    private int turnTicks = 0;
    private float combatSlow = 0f;
    private float riddenPitch = 0f;
    private float yawVelocity = 0f;
    private float pitchVelocity = 0f;
    private float riddenRotationSpeed = BASE_ROTATION_SPEED;
    private float lastSwimPhase = 0f;
    private int combatIdleTicks = 0;
    private boolean pendingCombo = false;
    private boolean pendingGrab = false;
    private boolean pendingInk = false;
    private int grabPhaseTicks = 0;
    private boolean grabAiming = false;
    private int grabAimTicks = 0;
    @Nullable
    private LivingEntity grabAimTarget = null;
    private int grabCooldown = 0;
    private int grabHoldTicks = 0;
    private Vec3 grabPullStart = null;
    private boolean grabLungeQueued = false;
    private float reelBar = 0f;
    public float reelProgress = 0f;
    public float reelProgressO = 0f;
    private int inkTicks = 0;
    private int inkSpeedTicks = 0;
    private int dryOutTicks = 0;
    private int lastTurnId = 0;
    private int lastFlipId = -1;
    public int grabPhaseStartTick = -1000;
    private boolean visualCombatFacing = false;
    private float glideSpeed = 0f;
    private int glideTick = -1;
    private static final float GLIDE_BRAKE = 0.035f;
    private int beachedTicks = 0;
    private boolean beachedVisual = false;
    private float beachedBlend = 0f;
    private float beachedBlendO = 0f;
    private float beachedVelocity = 0f;
    private static final int BEACHED_SETTLE_TICKS = 6;
    private static final float BEACHED_SPRING = 0.05f;
    private static final float BEACHED_DAMPING = 0.44f;
    private static final float FLIP_LOOK_ANGLE = 75f;
    private int lastGrabPhase = GRAB_NONE;
    private int lastInkId = 0;

    // ==================================================
    //            INTELLIGENCE ARTIFICIELLE
    // ==================================================

    public ColossalSquidEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
        this.moveControl = new OWSwimMoveControl(this);
        this.lookControl = new SmoothSwimmingLookControl(this, 10);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 80.0)
                .add(Attributes.MOVEMENT_SPEED, 0.17D)
                .add(Attributes.FOLLOW_RANGE, 40.0D)
                .add(Attributes.ATTACK_DAMAGE, 13.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.85D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();

        this.goalSelector.addGoal(0, new TryFindWaterGoal(this));
        this.goalSelector.addGoal(0, new net.tiew.operationWild.entity.goals.colossal_squid.ColossalSquidScaldFleeGoal(this));
        this.goalSelector.addGoal(1, new net.tiew.operationWild.entity.goals.colossal_squid.ColossalSquidSubmarineAmbushGoal(this));
        this.goalSelector.addGoal(1, new ColossalSquidWildGrabGoal(this));
        this.goalSelector.addGoal(2, new OWAttackGoal(this, this.getSpeed() * 11f, 20, 5, false));
        this.goalSelector.addGoal(3, new net.tiew.operationWild.entity.goals.colossal_squid.ColossalSquidLightLureGoal(this));
        this.goalSelector.addGoal(4, new ColossalSquidWanderGoal(this));
    }

    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_INITIAL_VARIANT, ColossalSquidVariant.DEFAULT.getId());
        builder.define(COMBAT_FACING, false);
        builder.define(TURN_ID, 0);
        builder.define(FLIP_ID, 0);
        builder.define(GRAB_PHASE, GRAB_NONE);
        builder.define(GRABBED_TARGET_ID, -1);
        builder.define(GRAB_FOCUS_ID, -1);
        builder.define(GRAB_PULL_TICKS, OWAttacksConstants.ColossalSquid.GRAB_PULL_TICKS);
        builder.define(GRAB_TIMEOUT, 0);
        builder.define(REEL_STRUGGLE, false);
        builder.define(INK_ID, 0);
        builder.define(MAELSTROM_ID, 0);
        builder.define(INK_SPEED, false);
        builder.define(ULTIMATE_KILL_COUNT, 0);
        builder.define(SUBMARINE_ID, -1);
        builder.define(SUBMARINE_PHASE, SUBMARINE_NONE);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WaterBoundPathNavigation(this, level);
    }

    // ==================================================
    //             MÉTHODES PRINCIPALES
    // ==================================================

    @Override
    public int getEntityColor() {
        return ENTITY_COLOR;
    }

    @Override
    public float getTheoreticalScale() {
        return 20;
    }

    @Override
    public double getTamingExperience() {
        return TAMING_EXPERIENCE;
    }

    @Override
    public boolean usesAggressiveTaming() {
        return true;
    }

    @Override
    public List<EntityType<?>> getValidTamingProjectiles() {
        return List.of(OWEntityRegistry.TRANQUILIZER_ARROW.get(), OWEntityRegistry.TRANQUILIZER_WOODEN_STINGER.get(),
                OWEntityRegistry.SLINGSHOT_PROJECTILE.get(), OWEntityRegistry.TRANQUILIZER_DART.get());
    }

    @Override
    public float sedatedFleeSpeed() {
        return this.getSwimSpeed();
    }

    @Override
    public int blockBreakLevel() {
        return OWBreakLevel.STONE;
    }

    @Override
    public int asleepSomnolenceLossInterval() {
        return SOMNOLENCE_LOSS_INTERVAL_ASLEEP;
    }

    @Override
    public void onSedationKnockOut() {
        if (this.getGrabPhase() != GRAB_NONE) releaseGrab();
        cancelPendingActions();
        this.entityData.set(COMBAT_FACING, false);
        this.turnTicks = 0;
    }

    @Override
    public OWEntityConfig.Archetypes getArchetype() {
        return OWEntityConfig.Archetypes.BERSERKER;
    }

    @Override
    public OWEntityConfig.Diet getDiet() {
        return OWEntityConfig.Diet.CARNIVOROUS;
    }

    @Override
    public OWEntityConfig.Temperament getTemperament() {
        return OWEntityConfig.Temperament.NEUTRAL;
    }

    @Override
    public List<Class<?>> getFavoriteTargets() {
        return OWTargetLists.COLOSSAL_SQUID;
    }

    @Override
    public float vehicleRunSpeedMultiplier() {
        return 3.2f;
    }

    @Override
    public float vehicleWalkSpeedMultiplier() {
        return 1.5f;
    }

    @Override
    public float vehicleComboSpeedMultiplier() {
        return 3f;
    }

    @Override
    public float vehicleWaterSpeedDivider() {
        return 0.5f;
    }

    @Override
    public float sprintAccelerationMultiplier() {
        return 2.0f;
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
        return OWItems.COLOSSAL_SQUID_SADDLE.get();
    }

    @Override
    public ResourceLocation getTamingAdvancement() {
        return OWAdvancements.COLOSSAL_SQUID_TAMED_ADVANCEMENT;
    }

    @Override
    public float getMaxVitalEnergy() {
        return MAX_VITAL_ENERGY * (1f + this.getLevel() / 100f);
    }

    @Override
    public float getVitalEnergyRecuperation() {
        return 0.9f * (1 + ((float) this.getLevel() / 50));
    }

    @Override
    public boolean preferRawMeat() {
        return true;
    }

    @Override
    public boolean preferCookedMeat() {
        return false;
    }

    @Override
    public boolean preferVegetables() {
        return false;
    }

    @Override
    public boolean riderCameraFollowsBodyTilt() {
        return true;
    }

    @Override
    public void turnTowards(Vec3 direction, float factor) {
        if (direction.horizontalDistanceSqr() < 1.0E-6) return;
        float wanted = (float) (Mth.atan2(direction.z, direction.x) * Mth.RAD_TO_DEG) - 90.0F;
        float delta = Mth.wrapDegrees(wanted - this.getYRot());
        float step = delta * Mth.clamp(factor, 0f, 1f);
        float floor = Math.min(WILD_MIN_TURN_STEP, Math.abs(delta));
        if (Math.abs(step) < floor) step = Math.signum(delta) * floor;
        float yaw = this.getYRot() + step;
        this.setYRot(yaw);
        this.yBodyRot = yaw;
        this.yHeadRot = yaw;
    }

    @Override
    public float getRotationSpeed() {
        if (this.getControllingPassenger() != null) {
            return this.grabFacingFocus() != null ? OWAttacksConstants.ColossalSquid.GRAB_FACING_RATE : this.riddenRotationSpeed;
        }
        return BASE_ROTATION_SPEED * (1f - COMBAT_SLOW_ROTATION_LOSS * this.combatSlow);
    }

    @Override
    protected float pitchMaxAngle() {
        return 89.0f;
    }

    @Override
    protected float bankMaxAngle() {
        return 60.0f;
    }

    @Override
    protected float bankReferenceYawRate(boolean ridden) {
        return ridden ? 3.0f : 1.5f;
    }

    @Override
    public org.joml.Matrix4f riderBoneMatrix() {
        return this.riderMatrix;
    }

    @Override
    public Vec2 getRiddenRotation(LivingEntity livingEntity) {
        LivingEntity focus = this.grabFacingFocus();
        if (focus != null) return new Vec2(this.riddenPitch, yawTowards(focus));
        return new Vec2(this.riddenPitch, livingEntity.getYRot());
    }

    @Override
    public float getScale() {
        return super.getScale() <= 0 ? 1f : super.getScale();
    }

    @Override
    public int getMaxAirSupply() {
        return 300;
    }

    @Override
    protected int increaseAirSupply(int currentAir) {
        return currentAir;
    }

    @Override
    public int getMaxDepth() {
        return this.isTame() ? 90 : 40;
    }

    @Override
    public float getSwimSpeed() {
        return this.getSpeed() * 11 * (this.isInkSpeedActive() ? (float) (1 + OWAttacksConstants.ColossalSquid.INK_SPEED_BONUS) : 1f);
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
        return OWEntityRegistry.COLOSSAL_SQUID.get().create(serverLevel);
    }

    @Override
    public boolean isFood(ItemStack itemStack) {
        return itemStack.is(OWTags.Items.COLOSSAL_SQUID_FOOD);
    }

    @Override
    public Item favoriteFoodTier2() {
        return Items.COD;
    }

    @Override
    public Item favoriteFoodTier3() {
        return Items.SALMON;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * VOICE_PITCH;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        if (isNapping() || this.getSubmarinePhase() != SUBMARINE_NONE) return null;
        if (!RANDOM(3)) return null;
        return SoundEvents.SQUID_AMBIENT;
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return SoundEvents.SQUID_DEATH;
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.SQUID_HURT;
    }

    @Override
    public void playStepSound(BlockPos blockPos, BlockState blockState) {
    }

    public void onPulseStroke() {
        if (!this.level().isClientSide() || !this.isInWater()) return;
        if (this.getSubmarinePhase() == SUBMARINE_NONE) {
            this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.SQUID_SQUIRT,
                    this.getSoundSource(), 0.35f, 0.55f + this.random.nextFloat() * 0.15f, false);
        }
        spawnJetBubbles();
    }

    @Override
    protected double getBaseRiderYOffset() {
        return REST_SEAT_HEIGHT * this.getScale();
    }

    @Override
    protected float getRiderAnimYOffset() {
        return -bodyAnimY / 16.0f * this.getScale();
    }

    // ==================================================
    //             CORPS DU FONCTIONNEMENT
    // ==================================================

    @Override
    public void tick() {
        tickCombatSlow();
        super.tick();
        this.outOfWaterTicks = this.isInWater() ? 0 : this.outOfWaterTicks + 1;

        // ------------ FONCTIONNEMENT GLOBAL ------------

        createCombo(16, 10, SoundEvents.PLAYER_ATTACK_SWEEP, COMBO_WIDTH, COMBO_HEIGHT, COMBO_REACH, false, 0.6f);
        setTamingPercentage(this.foodGiven, this.foodWanted);

        if (this.level().isClientSide()) {
            setupAnimationState();
            tickSwimStrokes();
            tickTipTrails();
            tickTentacleDrift();
            tickTentacleReel();
            tickMaelstromVortex();
            followGrabYaw();
        }
        if (this.isInResurrection()) this.setSleeping(true);

        // ------------ FONCTIONNEMENT PROPRE ------------

        if (!this.level().isClientSide()) {
            tickEndlessCombo();
            tickFacing();
            tickMaelstrom();
            tickGrab();
            tickGrabFacing();
            tickInk();
            tickSubmarineAssault();
        }
    }

    private void tickGrabFacing() {
        if (this.getControllingPassenger() != null) return;
        LivingEntity focus = this.grabFacingFocus();
        if (focus == null) return;
        float yaw = this.getYRot() + this.grabFacingStep(focus);
        this.setYRot(yaw);
        this.yBodyRot = yaw;
        this.yHeadRot = yaw;
    }

    private void followGrabYaw() {
        if (this.getControllingPassenger() != null || !this.isCombatFacing() || this.isTurning()) return;
        int phase = this.getGrabPhase();
        if (phase != GRAB_PREPARE && phase != GRAB_LUNGE && phase != GRAB_PULL) return;
        this.yBodyRot = this.getYRot();
        this.yHeadRot = this.getYRot();
    }

    private float grabFacingStep(LivingEntity focus) {
        float delta = Mth.wrapDegrees(yawTowards(focus) - this.getYRot());
        float max = OWAttacksConstants.ColossalSquid.GRAB_FACING_MAX_STEP;
        return Mth.clamp(delta * OWAttacksConstants.ColossalSquid.GRAB_FACING_RATE, -max, max);
    }

    private float yawTowards(Entity entity) {
        double dx = entity.getX() - this.getX();
        double dz = entity.getZ() - this.getZ();
        if (dx * dx + dz * dz < 1.0E-4) return this.getYRot();
        return (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90f;
    }

    @Nullable
    private LivingEntity grabFacingFocus() {
        if (!this.isCombatFacing() || isPivoting()) return null;
        return switch (this.getGrabPhase()) {
            case GRAB_LUNGE, GRAB_PULL -> this.getGrabFocus();
            case GRAB_PREPARE -> this.getControllingPassenger() == null && !this.level().isClientSide() ? this.getTarget() : null;
            default -> null;
        };
    }

    @Override
    public void aiStep() {
        mirrorRiddenDeltaMovement();
        super.aiStep();

        if (!this.isInWater()) {
            int air = this.getAirSupply() - AIR_LOSS_OUT_OF_WATER;
            if (air > 0) {
                this.setAirSupply(air);
                this.dryOutTicks = 0;
            } else {
                this.setAirSupply(0);
                if (++this.dryOutTicks >= DRY_OUT_DAMAGE_INTERVAL) {
                    this.dryOutTicks = 0;
                    this.hurt(this.damageSources().dryOut(), DRY_OUT_DAMAGE);
                }
            }
        } else {
            this.dryOutTicks = 0;
            if (this.getAirSupply() < this.getMaxAirSupply()) {
                this.setAirSupply(Math.min(this.getAirSupply() + AIR_GAIN_IN_WATER, this.getMaxAirSupply()));
            }
        }
    }

    private void mirrorRiddenDeltaMovement() {
        if (this.level().isClientSide()) return;
        if (!(this.getControllingPassenger() instanceof Player)) return;
        this.setDeltaMovement(this.getX() - this.xOld, this.getY() - this.yOld, this.getZ() - this.zOld);
    }

    public boolean isBeached() {
        return !this.isInWater() && (this.onGround() || this.outOfWaterTicks > BREACH_AIRTIME_TICKS);
    }

    @Override
    public float getRiddenSpeedVehicle(Player player) {
        if (this.isBeached() || this.getGrabPhase() == GRAB_LUNGE || this.maelstromTicks > 0 || this.isMaelstromAnimating()) {
            this.resetRiddenSpeed();
            return 0f;
        }
        float speed = super.getRiddenSpeedVehicle(player) * combatSpeedFactor() * swimPulseFactor();
        if (this.isCombo() && player.zza <= 0f) speed = 0f;
        if (this.isInkSpeedActive()) speed *= (float) (1 + OWAttacksConstants.ColossalSquid.INK_SPEED_BONUS);
        return glide(player, speed);
    }

    /** Inertie : avance relâchée, la bête continue sur sa lancée au lieu de s'arrêter net. */
    private float glide(Player player, float speed) {
        if (this.glideTick == this.tickCount) return this.glideSpeed;
        this.glideTick = this.tickCount;
        boolean coasting = player.zza == 0f && speed >= 0f && speed < this.glideSpeed;
        this.glideSpeed = coasting ? this.glideSpeed + (speed - this.glideSpeed) * GLIDE_BRAKE : speed;
        if (Math.abs(this.glideSpeed) < 1.0e-4f) this.glideSpeed = 0f;
        return this.glideSpeed;
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (this.isInWater() && this.isEffectiveAi() && this.getControllingPassenger() == null && !this.isSitting()) {
            wildSwim(travelVector);
            return;
        }
        super.travel(travelVector.scale(combatSpeedFactor() * swimPulseFactor()));
    }

    private void wildSwim(Vec3 input) {
        double attribute = this.getAttributeValue(Attributes.MOVEMENT_SPEED);
        double length = input.length();
        boolean swimming = length > 1.0E-4 && attribute > 1.0E-4 && this.getSubmarinePhase() == SUBMARINE_NONE;
        if (swimming) {
            double modifier = length / attribute;
            boolean panic = this.isSedatedFleeing() || this.isScalded();
            double cruise = Math.min(WILD_CRUISE_SPEED * Math.pow(modifier, WILD_SPEED_EXPONENT) * (panic ? WILD_PANIC_BOOST : 1.0),
                    panic ? WILD_PANIC_MAX_SPEED : WILD_MAX_SPEED) * combatSpeedFactor();
            boolean strokes = !this.isCombatFacing() && !isPivoting();
            double drive = strokes ? strokeShape(this.getSwimPhase(0f)) / STROKE_MEAN : 1.0;
            this.moveRelative((float) (cruise * (1.0 - WILD_GLIDE_DRAG) / WILD_GLIDE_DRAG * drive), input.scale(1.0 / length));
        }
        this.move(MoverType.SELF, this.getDeltaMovement());
        this.setDeltaMovement(this.getDeltaMovement().scale(swimming ? WILD_GLIDE_DRAG : WILD_IDLE_DRAG));
        this.calculateEntityAnimation(false);
    }

    public float getSwimPhase(float partialTick) {
        double time = (this.level().getGameTime() % 4000L) + this.getId() * 7L + partialTick;
        return (float) ((time % SWIM_PERIOD_TICKS) / SWIM_PERIOD_TICKS);
    }

    private static float strokeShape(float phase) {
        float sinceStroke = phase - PULSE_START;
        if (sinceStroke < 0f) sinceStroke += 1f;
        float rise = Mth.clamp(sinceStroke / PULSE_RISE, 0f, 1f);
        rise = rise * rise * (3f - 2f * rise);
        float decay = ((float) Math.exp(-Math.max(sinceStroke - PULSE_RISE, 0f) / PULSE_DECAY) - PULSE_TAIL) / (1f - PULSE_TAIL);
        return rise * Math.max(decay, 0f);
    }

    private static float strokeMean() {
        int samples = (int) SWIM_PERIOD_TICKS;
        float sum = 0f;
        for (int i = 0; i < samples; i++) sum += strokeShape(i / (float) samples);
        return sum / samples;
    }

    private float swimPulseFactor() {
        if (!this.isInWater() || this.isCombatFacing() || isPivoting()) return 1f;
        return PULSE_GLIDE + PULSE_AMPLITUDE * strokeShape(this.getSwimPhase(0f));
    }

    private void tickSwimStrokes() {
        float phase = this.getSwimPhase(0f);
        float prev = this.lastSwimPhase;
        this.lastSwimPhase = phase;
        if (!this.isInWater() || this.isCombatFacing() || this.isTurning() || this.isSitting() || this.isNapping()) return;
        if (this.walkAnimation.speed() < STROKE_MIN_SWIM) return;
        if (crossed(prev, phase, JET_PHASE)) onPulseStroke();
        if (crossed(prev, phase, WHIP_PHASE)) spawnWhipBubbles();
        spawnGlideBubbles(phase);
    }

    /** Bulles de glisse : quelques-unes s'échappent tranquillement entre deux poussées. */
    private void spawnGlideBubbles(float phase) {
        float sinceStroke = phase - PULSE_START;
        if (sinceStroke < 0f) sinceStroke += 1f;
        if (sinceStroke < GLIDE_BUBBLE_FROM || this.random.nextFloat() > GLIDE_BUBBLE_CHANCE) return;
        Vec3 back = bodyPoint(0, 0, -1).normalize();
        Vec3 from = this.tipOffsets[this.random.nextInt(TIP_COUNT)];
        Vec3 at = from != null && this.random.nextBoolean()
                ? this.position().add(from)
                : this.position().add(bodyPoint((this.random.nextDouble() - 0.5) * 1.6, 0.3 + this.random.nextDouble() * 0.6, 0.4 + this.random.nextDouble() * 1.4));
        this.level().addParticle(OWSkinFx.tint(this, ParticleTypes.BUBBLE), at.x, at.y, at.z,
                back.x * 0.3 + (this.random.nextDouble() - 0.5) * 0.2, 0.15, back.z * 0.3 + (this.random.nextDouble() - 0.5) * 0.2);
    }

    /** Traînées de bulles au bout de chaque tentacule pendant le pivot, les frappes, la saisie et le tourbillon. */
    private void tickTipTrails() {
        int phase = this.getGrabPhase();
        boolean trailing = this.isTurning() || this.isCombo() || phase == GRAB_LUNGE || phase == GRAB_PULL || phase == GRAB_MISS
                || this.maelstromAnimationState.isStarted();
        for (int i = 0; i < TIP_COUNT; i++) {
            Vec3 offset = this.tipOffsets[i];
            if (offset == null) continue;
            Vec3 tip = this.position().add(offset);
            Vec3 last = this.lastTipWorld[i];
            this.lastTipWorld[i] = tip;
            if (!trailing || last == null || !this.isInWater()) continue;
            double travel = tip.distanceTo(last);
            int count = Mth.clamp((int) (travel * 3.0), 1, 5);
            for (int k = 0; k < count; k++) {
                Vec3 p = last.lerp(tip, (k + this.random.nextDouble()) / count);
                this.level().addParticle(OWSkinFx.tint(this, ParticleTypes.BUBBLE), p.x, p.y, p.z, 0, 0.02, 0);
            }
        }
    }

    private void tickMaelstromVortex() {
        if (!this.maelstromAnimationState.isStarted() || !this.isInWater()) return;
        float elapsed = this.tickCount - this.maelstromStartTick;
        if (elapsed < 12) return;
        double radius = OWAttacksConstants.ColossalSquid.MAELSTROM_RADIUS * this.getScale();
        for (int i = 0; i < 10; i++) {
            double ang = this.random.nextDouble() * Math.PI * 2;
            double r = radius * (0.3 + this.random.nextDouble() * 0.7);
            double x = this.getX() + Math.cos(ang) * r;
            double z = this.getZ() + Math.sin(ang) * r;
            double y = this.getY() + this.random.nextDouble() * 3.0 * this.getScale();
            double speed = 0.6 + this.random.nextDouble() * 0.6;
            this.level().addParticle(OWSkinFx.tint(this, ParticleTypes.BUBBLE), x, y, z, -Math.sin(ang) * speed, 0.25, Math.cos(ang) * speed);
        }
        if (this.random.nextInt(3) == 0) {
            this.level().addParticle(OWSkinFx.tint(this, ParticleTypes.BUBBLE_COLUMN_UP), this.getX(), this.getY() + 0.5, this.getZ(), 0, 0.4, 0);
        }
    }

    private static org.joml.Vector3f[] driftLevels() {
        org.joml.Vector3f[] levels = new org.joml.Vector3f[DRIFT_LEVELS];
        for (int i = 0; i < DRIFT_LEVELS; i++) levels[i] = new org.joml.Vector3f();
        return levels;
    }

    private void tickTentacleDrift() {
        for (int i = 0; i < DRIFT_LEVELS; i++) this.driftO[i].set(this.drift[i]);
        this.driftWeightO = this.driftWeight;
        boolean busy = this.isTurning() || this.maelstromAnimationState.isStarted() || this.getGrabPhase() != GRAB_NONE
                || this.getSubmarinePhase() >= SUBMARINE_SEIZE;
        this.driftWeight = Mth.approach(this.driftWeight, busy ? 0f : 1f, DRIFT_WEIGHT_STEP);

        org.joml.Quaternionf body = new org.joml.Quaternionf()
                .rotateY(this.yBodyRot * Mth.DEG_TO_RAD)
                .rotateZ(this.getBankRoll(1f) * Mth.DEG_TO_RAD)
                .rotateX(this.getRidePitch(1f) * Mth.DEG_TO_RAD);
        org.joml.Vector3f spin = new org.joml.Vector3f();
        if (this.driftBodyO != null) {
            org.joml.Quaternionf turn = new org.joml.Quaternionf(this.driftBodyO).conjugate().mul(body).normalize();
            if (turn.w < 0f) turn.set(-turn.x, -turn.y, -turn.z, -turn.w);
            float sine = (float) Math.sqrt(turn.x * turn.x + turn.y * turn.y + turn.z * turn.z);
            float angle = 2f * (float) Mth.atan2(sine, turn.w);
            if (sine > 1.0E-6f && angle < DRIFT_FLIP_STEP) {
                spin.set(turn.x, turn.y, turn.z).mul(Math.min(angle, DRIFT_MAX_STEP) / sine);
            }
        }
        this.driftBodyO = body;

        double dx = this.getX() - this.xOld;
        double dy = this.getY() - this.yOld;
        double dz = this.getZ() - this.zOld;
        float speed = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        float swim = Mth.clamp(speed / DRIFT_FULL_SPEED, 0f, 1f);

        org.joml.Vector3f bend = new org.joml.Vector3f();
        if (speed > 1.0E-4f) {
            org.joml.Vector3f flow = new org.joml.Quaternionf(body).conjugate()
                    .transform(new org.joml.Vector3f((float) -dx, (float) dy, (float) dz));
            org.joml.Vector3f axis = this.tentacleAxis != null ? this.tentacleAxis : new org.joml.Vector3f(0f, 0f, 1f);
            bend.set(axis).cross(flow).mul(DRIFT_AMPLITUDE * DRIFT_FLOW_BEND * swim / (speed * DRIFT_LEVELS));
        }

        float hold = DRIFT_AMPLITUDE * Mth.lerp(swim, DRIFT_HOLD_STILL, DRIFT_HOLD_SWIM);
        float stiff = Mth.lerp(swim, DRIFT_STIFF_STILL, DRIFT_STIFF_SWIM);
        float damp = Mth.lerp(swim, DRIFT_DAMP_STILL, DRIFT_DAMP_SWIM);
        org.joml.Vector3f parent = new org.joml.Vector3f();
        for (int i = 0; i < DRIFT_LEVELS; i++) {
            org.joml.Vector3f angle = this.drift[i];
            org.joml.Vector3f velocity = this.driftVelocity[i];
            angle.sub(spin.x * hold, spin.y * hold, spin.z * hold);
            org.joml.Vector3f pull = new org.joml.Vector3f(parent).add(bend).sub(angle).mul(stiff);
            velocity.mul(1f - damp).add(pull);
            angle.add(velocity);
            if (!angle.isFinite() || !velocity.isFinite()) {
                angle.zero();
                velocity.zero();
            }
            if (angle.length() > DRIFT_MAX_ANGLE) angle.normalize(DRIFT_MAX_ANGLE);
            parent.set(angle);
        }
    }

    /** Décalage monde de la selle depuis la position de la bête, pour un lacet donné. */
    public Vec3 seatOffset(float bodyYaw) {
        float s = this.modelRenderScale();
        Vec3 local;
        org.joml.Matrix4f matrix = this.seatMatrix;
        if (matrix != null) {
            org.joml.Vector3f seat = matrix.transformPosition(new org.joml.Vector3f(0f, SEAT_LOCAL_Y / 16f, SEAT_LOCAL_Z / 16f));
            local = new Vec3(-seat.x, MODEL_ORIGIN_Y - seat.y - SEAT_SINK, seat.z).scale(s);
        } else {
            local = new Vec3(0, REST_SEAT_HEIGHT - SEAT_SINK, -REST_SEAT_FORWARD).scale(s);
        }
        return local.yRot((float) Math.toRadians(180f - bodyYaw));
    }

    /** Convertit un point du modèle (blocs, repère du modèle) en décalage monde depuis la bête. */
    public Vec3 modelToWorld(org.joml.Vector3f p, float bodyYaw) {
        return new Vec3(-p.x, MODEL_ORIGIN_Y - p.y, p.z).scale(this.modelRenderScale()).yRot((float) Math.toRadians(180f - bodyYaw));
    }

    public org.joml.Vector3f worldToModel(Vec3 offset, float bodyYaw) {
        Vec3 local = offset.yRot((float) Math.toRadians(bodyYaw - 180f)).scale(1.0 / this.modelRenderScale());
        return new org.joml.Vector3f((float) -local.x, (float) (MODEL_ORIGIN_Y - local.y), (float) local.z);
    }

    private void tickTentacleReel() {
        this.reelWeightO = this.reelWeight;
        this.reelProgressO = this.reelProgress;
        this.reelProgress = this.getReelProgress();
        if (this.getGrabPhase() != GRAB_PULL) this.reelProgressO = this.reelProgress;
        LivingEntity focus = this.getGrabFocus();
        if (focus != null) this.reelTarget = focus.position().add(0, focus.getBbHeight() * 0.5, 0);
        int phase = this.getGrabPhase();
        if (phase == GRAB_HOLD || this.reelTarget == null) {
            this.reelWeight = 0f;
            this.reelWeightO = 0f;
            return;
        }
        if (focus != null && phase == GRAB_LUNGE) {
            float t = Mth.clamp((this.tickCount - this.grabPhaseStartTick - REEL_LUNGE_FROM)
                    / (OWAttacksConstants.ColossalSquid.GRAB_CATCH_TICK - REEL_LUNGE_FROM), 0f, 1f);
            this.reelWeight = t * t * (3f - 2f * t);
        } else if (focus != null && phase == GRAB_PULL) {
            this.reelWeight = Mth.approach(this.reelWeight, 1f, REEL_RETURN_STEP);
        } else {
            this.reelWeight = Math.max(0f, this.reelWeight - REEL_FADE);
        }
    }

    public float getReelSettle(@Nullable LivingEntity prey, float partialTick, float ageInTicks) {
        if (prey == null || this.getGrabPhase() != GRAB_PULL) return 0f;
        double half = prey.getBbHeight() * 0.5;
        Vec3 hold = this.holdPosition(prey).add(0, half, 0).subtract(this.position());
        Vec3 center = prey.getPosition(partialTick).add(0, half, 0).subtract(this.getPosition(partialTick));
        float near = 1f - (float) (center.distanceTo(hold) / (REEL_SETTLE_DISTANCE * this.modelRenderScale()));
        float late = this.isReelStruggle() ? 0f
                : (ageInTicks - this.grabPhaseStartTick - this.getGrabPullTicks() + REEL_SETTLE_TICKS) / REEL_SETTLE_TICKS;
        float t = Mth.clamp(Math.max(near, late), 0f, 1f);
        return t * t * (3f - 2f * t);
    }

    private static boolean crossed(float prev, float cur, float mark) {
        if (prev <= cur) return prev < mark && cur >= mark;
        return mark <= cur || mark > prev;
    }

    private Vec3 bodyPoint(double x, double y, double z) {
        float pitch = this.getRidePitch(1f) * Mth.DEG_TO_RAD;
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        return new Vec3(x, y, z).scale(this.getScale()).xRot(-pitch).yRot(-yaw);
    }

    private void spawnJetBubbles() {
        Vec3 back = bodyPoint(0, 0, -1).normalize();
        Vec3 siphon = this.position().add(bodyPoint(0, 0.45, -1.6));
        double spread = 0.35 * this.getScale();
        for (int i = 0; i < 22; i++) {
            double force = 2.5 + this.random.nextDouble() * 3.0;
            this.level().addParticle(OWSkinFx.tint(this, ParticleTypes.BUBBLE),
                    siphon.x + (this.random.nextDouble() - 0.5) * spread,
                    siphon.y + (this.random.nextDouble() - 0.5) * spread,
                    siphon.z + (this.random.nextDouble() - 0.5) * spread,
                    back.x * force + (this.random.nextDouble() - 0.5) * 0.8,
                    back.y * force + (this.random.nextDouble() - 0.5) * 0.8,
                    back.z * force + (this.random.nextDouble() - 0.5) * 0.8);
        }
        for (int i = 0; i < 4; i++) {
            this.level().addParticle(OWSkinFx.tint(this, ParticleTypes.BUBBLE_POP), siphon.x, siphon.y, siphon.z,
                    back.x * 0.15, back.y * 0.15, back.z * 0.15);
        }
    }

    private void spawnWhipBubbles() {
        Vec3 back = bodyPoint(0, 0, -1).normalize();
        for (int i = 0; i < 14; i++) {
            Vec3 tip = this.position().add(bodyPoint((this.random.nextDouble() - 0.5) * 2.6,
                    -0.4 + (this.random.nextDouble() - 0.5) * 1.2,
                    -(3.6 + this.random.nextDouble() * 1.6)));
            Vec3 side = bodyPoint((this.random.nextDouble() - 0.5) * 2.0, (this.random.nextDouble() - 0.5) * 2.0, 0);
            this.level().addParticle(OWSkinFx.tint(this, ParticleTypes.BUBBLE), tip.x, tip.y, tip.z,
                    back.x * 1.2 + side.x, back.y * 1.2 + side.y, back.z * 1.2 + side.z);
        }
    }

    private float combatSpeedFactor() {
        LivingEntity rider = this.getControllingPassenger();
        if (isPivoting() && rider != null && rider.isSprinting()) return 1f;
        return 1f - COMBAT_SLOW_SPEED_LOSS * this.combatSlow;
    }

    private boolean isPivoting() {
        return this.level().isClientSide() ? this.isTurning() : this.turnTicks > 0;
    }

    private void tickCombatSlow() {
        boolean aiming = this.getGrabPhase() == GRAB_PREPARE;
        float target = isPivoting() || aiming ? COMBAT_SLOW_TURNING : this.isCombatFacing() ? COMBAT_SLOW_FACING : 0f;
        this.combatSlow += (target - this.combatSlow) * COMBAT_SLOW_RESPONSE;

        LivingEntity rider = this.getControllingPassenger();
        if (rider == null) {
            this.yawVelocity = 0f;
            this.pitchVelocity = 0f;
            return;
        }
        float response = Mth.lerp(this.combatSlow, 1f, COMBAT_ROTATION_RESPONSE);

        float rate = BASE_ROTATION_SPEED * (1f - COMBAT_SLOW_ROTATION_LOSS * this.combatSlow);
        float yawCap = this.combatSlow <= COMBAT_SLOW_FACING
                ? Mth.lerp(this.combatSlow / COMBAT_SLOW_FACING, FREE_YAW_CAP, COMBAT_YAW_CAP_FACING)
                : Mth.lerp((this.combatSlow - COMBAT_SLOW_FACING) / (COMBAT_SLOW_TURNING - COMBAT_SLOW_FACING), COMBAT_YAW_CAP_FACING, COMBAT_YAW_CAP_TURNING);
        if (aiming) yawCap = COMBAT_YAW_CAP_AIMING;
        if (this.isCombo()) {
            yawCap *= COMBO_ROTATION_BOOST;
            rate *= COMBO_ROTATION_BOOST;
        }
        float yawDelta = Mth.wrapDegrees(rider.getYRot() - this.getYRot());
        float yawWanted = Mth.clamp(yawDelta * rate, -yawCap, yawCap);
        this.yawVelocity += (yawWanted - this.yawVelocity) * response;
        this.riddenRotationSpeed = Math.abs(yawDelta) > 0.01f ? Mth.clamp(this.yawVelocity / yawDelta, 0f, 1f) : rate;

        float pitchRate = Mth.lerp(this.combatSlow, 1f, COMBAT_PITCH_RATE);
        float pitchCap = Mth.lerp(this.combatSlow, FREE_PITCH_CAP, COMBAT_PITCH_CAP);
        float pitchWanted = Mth.clamp((rider.getXRot() - this.riddenPitch) * pitchRate, -pitchCap, pitchCap);
        this.pitchVelocity += (pitchWanted - this.pitchVelocity) * response;
        this.riddenPitch += this.pitchVelocity;
    }

    @Override
    protected float comboTrackingDegreesPerTick() {
        return this.isVehicle() ? 360f : 3f;
    }

    @Override
    public boolean canStartCombo() {
        int phase = this.getGrabPhase();
        boolean grabBusy = phase != GRAB_NONE && (phase != GRAB_HOLD || this.isReelStruggle());
        return super.canStartCombo() && !grabBusy && this.inkTicks <= 0 && !this.isBeached();
    }

    @Override
    public boolean canUseUltimate() {
        return super.canUseUltimate() && this.getGrabPhase() == GRAB_NONE && this.inkTicks <= 0
                && !this.pendingInk && this.maelstromTicks <= 0 && !this.pendingMaelstrom;
    }

    @Override
    public void setCombo(boolean isCombo, int numberOfAttacks) {
        if (isCombo && !this.level().isClientSide()) {
            if (!canStartCombo()) return;
            if (this.turnTicks > 0 && !this.isCombatFacing()) {
                this.pendingCombo = true;
                return;
            }
            if (!this.isCombatFacing()) requestFacing(true);
            float cost = OWAttacksConstants.ColossalSquid.COMBO_STRIKE_ENERGY;
            if (this.getVitalEnergy() > this.getVitalEnergyCapacity() - cost) {
                this.canShowVitalEnergyLack = true;
                return;
            }
            this.setVitalEnergy(this.getVitalEnergy() + cost);
            this.combatIdleTicks = 0;
        }
        super.setCombo(isCombo, numberOfAttacks);
    }

    private void tickEndlessCombo() {
        if (!this.isPauseCombo() || !this.playerContinueCombo) return;
        if (this.actualAttackNumber < MAX_ATTACKS_IN_COMBO - 1) return;
        this.actualAttackNumber = 0;
        this.resetCombo(0);
        this.setCombo(true, 1);
    }

    private void requestFacing(boolean combat) {
        if (this.isCombatFacing() == combat || this.turnTicks > 0) return;
        if (combat && riderFacesTentacles()) {
            flipToCombat();
            return;
        }
        this.entityData.set(COMBAT_FACING, combat);
        this.entityData.set(TURN_ID, this.entityData.get(TURN_ID) + 1);
        this.turnTicks = combat ? OWAttacksConstants.ColossalSquid.TURN_TICKS : OWAttacksConstants.ColossalSquid.TURN_TO_SWIM_TICKS;
        this.combatIdleTicks = 0;
        if (this.getSubmarinePhase() != SUBMARINE_NONE) return;
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.SQUID_SQUIRT,
                SoundSource.NEUTRAL, 0.8f, 0.5f);
    }

    private void tickFacing() {
        if (this.turnTicks > 0) {
            if (--this.turnTicks == 0) resolvePendingActions();
            return;
        }

        if (this.isSitting() || this.isNapping() || this.isSleeping() || this.isBeached()) {
            cancelPendingActions();
            if (this.isCombatFacing() && this.getGrabPhase() == GRAB_NONE) requestFacing(false);
            return;
        }

        if (!this.isCombatFacing()) return;

        boolean busy = this.isCombo() || this.getGrabPhase() != GRAB_NONE || this.inkTicks > 0 || this.maelstromTicks > 0
                || this.getSubmarinePhase() != SUBMARINE_NONE;
        if (busy) {
            this.combatIdleTicks = 0;
            return;
        }

        LivingEntity rider = this.getControllingPassenger();
        boolean moving = rider != null && (rider.isSprinting() || rider.zza > 0f);
        LivingEntity target = this.getTarget();
        boolean targetClose = rider == null && target != null && target.isAlive() && this.distanceTo(target) <= WILD_COMBAT_RANGE;

        this.combatIdleTicks++;
        if ((moving && this.combatIdleTicks >= OWAttacksConstants.ColossalSquid.TURN_BACK_MOVE_GRACE_TICKS)
                || (!targetClose && this.combatIdleTicks >= OWAttacksConstants.ColossalSquid.TURN_BACK_IDLE_TICKS)) {
            requestFacing(false);
        }
    }

    private boolean readyToStrike() {
        if (!this.isCombatFacing()) requestFacing(true);
        return this.isCombatFacing() && this.turnTicks == 0;
    }

    private void resolvePendingActions() {
        if (this.pendingMaelstrom) {
            if (readyToStrike()) beginMaelstrom();
            return;
        }
        if ((this.pendingInk || this.pendingGrab || this.grabAiming) && !readyToStrike()) return;
        if (!this.isCombatFacing()) {
            boolean combo = this.pendingCombo;
            cancelPendingActions();
            if (combo) this.setCombo(true, 1);
            return;
        }
        if (this.pendingInk) {
            this.pendingInk = false;
            startInkAnimation();
        } else if (this.pendingGrab) {
            this.pendingGrab = false;
            enterGrabPhase(GRAB_PREPARE);
        } else if (this.pendingCombo) {
            this.pendingCombo = false;
            this.setCombo(true, 1);
        }
        this.pendingCombo = false;
        this.pendingGrab = false;
    }

    private void cancelPendingActions() {
        this.pendingCombo = false;
        this.pendingGrab = false;
        this.pendingInk = false;
    }

    public boolean canWildGrab() {
        return this.grabCooldown <= 0 && this.getGrabPhase() == GRAB_NONE && this.inkTicks <= 0 && !this.isBeached()
                && this.maelstromTicks <= 0 && this.getSubmarinePhase() == SUBMARINE_NONE;
    }

    public boolean startAbyssalGrab() {
        if (this.level().isClientSide()) return false;
        int phase = this.getGrabPhase();
        if (phase == GRAB_HOLD) {
            releaseGrab();
            return true;
        }
        if (phase != GRAB_NONE || this.grabCooldown > 0 || this.inkTicks > 0 || this.isBeached()) return false;

        boolean wild = this.getControllingPassenger() == null && !this.isTame();
        float cost = OWAttacksConstants.ColossalSquid.GRAB_ENERGY;
        if (!wild && this.getVitalEnergy() > this.getVitalEnergyCapacity() - cost) {
            this.canShowVitalEnergyLack = true;
            return false;
        }
        if (!wild) this.setVitalEnergy(this.getVitalEnergy() + cost);
        this.grabCooldown = wild ? OWAttacksConstants.ColossalSquid.WILD_GRAB_COOLDOWN_TICKS : OWAttacksConstants.ColossalSquid.GRAB_COOLDOWN_TICKS;

        if (this.isCombo()) {
            this.resetCombo(0);
            this.actualAttackNumber = 0;
        }

        this.pendingGrab = true;
        if (this.turnTicks == 0 && readyToStrike()) resolvePendingActions();
        return true;
    }

    /** Deux cartes de clic droit : l'Étreinte Abyssale et le Maelström, échangées au switch. */
    @Override
    public int getSecondaryAttackCount() {
        return 2;
    }

    /**
     * Le cavalier couché vise forcément le manteau qu'il chevauche : son clic droit doit servir à
     * l'objet en main (manger, lancer, boire), pas à interagir avec sa propre monture.
     */
    @Override
    public net.minecraft.world.InteractionResult mobInteract(Player player, net.minecraft.world.InteractionHand hand) {
        if (this.hasPassenger(player)) return net.minecraft.world.InteractionResult.PASS;
        return super.mobInteract(player, hand);
    }

    @Override
    public int getSecondaryCooldownDuration() {
        return OWAttacksConstants.ColossalSquid.GRAB_COOLDOWN_TICKS;
    }

    public boolean beginGrabAim() {
        if (this.level().isClientSide()) return false;
        int phase = this.getGrabPhase();
        if (phase == GRAB_HOLD) {
            releaseGrab();
            return true;
        }
        if (phase != GRAB_NONE || this.grabCooldown > 0 || this.isSecondaryOnCooldown() || this.inkTicks > 0
                || this.isBeached() || this.isMaelstromAnimating()) return false;
        if (this.getVitalEnergy() > this.getVitalEnergyCapacity() - OWAttacksConstants.ColossalSquid.GRAB_ENERGY) {
            this.canShowVitalEnergyLack = true;
            return false;
        }
        if (this.isCombo()) {
            this.resetCombo(0);
            this.actualAttackNumber = 0;
        }
        this.pendingCombo = false;
        this.grabAiming = true;
        this.grabAimTicks = 0;
        this.grabAimTarget = null;
        if (!this.isCombatFacing() && this.turnTicks == 0) requestFacing(true);
        enterGrabPhase(GRAB_PREPARE);
        return true;
    }

    public void releaseGrabAim(int targetId) {
        if (this.level().isClientSide() || !this.grabAiming || this.getGrabPhase() != GRAB_PREPARE) return;
        this.grabAiming = false;

        float cost = OWAttacksConstants.ColossalSquid.GRAB_ENERGY;
        Entity aimed = targetId >= 0 ? this.level().getEntity(targetId) : null;
        double range = OWAttacksConstants.ColossalSquid.GRAB_RANGE * this.getScale() * OWAttacksConstants.ColossalSquid.GRAB_AIM_RANGE_SLACK;
        if (aimed instanceof LivingEntity prey && canGrab(prey) && this.distanceTo(prey) <= range
                && this.getVitalEnergy() <= this.getVitalEnergyCapacity() - cost) {
            this.setVitalEnergy(this.getVitalEnergy() + cost);
            this.startSecondaryCooldown();
            this.grabAimTarget = prey;
        } else {
            this.grabAimTarget = null;
            this.grabCooldown = OWAttacksConstants.ColossalSquid.GRAB_WHIFF_COOLDOWN_TICKS;
        }
        this.grabLungeQueued = true;
        if (readyToStrike()) enterGrabPhase(GRAB_LUNGE);
    }

    public boolean isGrabAiming() {
        return this.grabAiming;
    }

    private void enterGrabPhase(int phase) {
        this.entityData.set(GRAB_PHASE, phase);
        if (phase == GRAB_LUNGE) {
            LivingEntity focus = this.getControllingPassenger() != null ? this.grabAimTarget : this.getTarget();
            this.entityData.set(GRAB_FOCUS_ID, focus == null ? -1 : focus.getId());
        } else if (phase == GRAB_NONE || phase == GRAB_MISS || phase == GRAB_PREPARE) {
            this.entityData.set(GRAB_FOCUS_ID, -1);
        }
        this.grabPhaseTicks = 0;
        this.combatIdleTicks = 0;
        this.grabLungeQueued = false;
        if (phase == GRAB_PREPARE) {
            this.getNavigation().stop();
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.SQUID_AMBIENT,
                    SoundSource.HOSTILE, 1.4f, 0.4f);
        }
        if (phase == GRAB_LUNGE) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP,
                    SoundSource.HOSTILE, 1.2f, 0.6f);
        }
    }

    private void tickGrab() {
        if (this.grabCooldown > 0) this.grabCooldown--;

        int phase = this.getGrabPhase();
        if (phase == GRAB_NONE) return;
        this.grabPhaseTicks++;

        switch (phase) {
            case GRAB_PREPARE -> {
                if (this.grabAiming) {
                    if (this.getControllingPassenger() == null || ++this.grabAimTicks > OWAttacksConstants.ColossalSquid.GRAB_AIM_MAX_TICKS) {
                        releaseGrabAim(-1);
                    }
                } else if (this.grabPhaseTicks > OWAttacksConstants.ColossalSquid.GRAB_PREPARE_MAX_TICKS) {
                    enterGrabPhase(GRAB_NONE);
                } else if ((this.grabLungeQueued || this.grabPhaseTicks >= OWAttacksConstants.ColossalSquid.GRAB_PREPARE_TICKS) && readyToStrike()) {
                    enterGrabPhase(GRAB_LUNGE);
                }
            }
            case GRAB_LUNGE -> {
                if (this.grabPhaseTicks == OWAttacksConstants.ColossalSquid.GRAB_CATCH_TICK) tryCatchPrey();
                LivingEntity caught = this.getGrabbedTarget();
                if (caught != null && this.isReelStruggle() && !isPreyValid(caught)) {
                    releaseGrab();
                    forgetUntouchable(caught);
                    return;
                }
                if (this.grabPhaseTicks >= OWAttacksConstants.ColossalSquid.GRAB_LUNGE_TICKS) {
                    enterGrabPhase(caught != null ? GRAB_PULL : GRAB_MISS);
                }
            }
            case GRAB_PULL -> {
                LivingEntity prey = this.getGrabbedTarget();
                if (!isPreyValid(prey)) {
                    releaseGrab();
                    forgetUntouchable(prey);
                    return;
                }
                if (this.isReelStruggle()) {
                    tickStruggleReel(prey);
                } else if (this.grabPhaseTicks >= this.getGrabPullTicks()) {
                    if (!prey.isPassenger()) prey.startRiding(this, true);
                    this.grabHoldTicks = 0;
                    if (prey instanceof Player) this.setGrabTimeout(OWAttacksConstants.ColossalSquid.GRAB_START_TIMEOUT);
                    enterGrabPhase(GRAB_HOLD);
                } else {
                    float t = Mth.clamp((float) this.grabPhaseTicks / this.getGrabPullTicks(), 0f, 1f);
                    pullPrey(prey, t);
                }
            }
            case GRAB_HOLD -> tickHold();
            case GRAB_RELEASE -> {
                if (this.grabPhaseTicks >= OWAttacksConstants.ColossalSquid.GRAB_RELEASE_TICKS) enterGrabPhase(GRAB_NONE);
            }
            case GRAB_MISS -> {
                if (this.grabPhaseTicks >= OWAttacksConstants.ColossalSquid.GRAB_MISS_TICKS) enterGrabPhase(GRAB_NONE);
            }
            default -> enterGrabPhase(GRAB_NONE);
        }
    }

    private void tryCatchPrey() {
        double range = OWAttacksConstants.ColossalSquid.GRAB_RANGE * this.getScale();
        if (this.getControllingPassenger() != null) {
            LivingEntity aimed = this.grabAimTarget;
            this.grabAimTarget = null;
            if (aimed != null && isPreyValid(aimed) && canGrab(aimed)
                    && this.distanceTo(aimed) <= range * OWAttacksConstants.ColossalSquid.GRAB_AIM_RANGE_SLACK) {
                catchPrey(aimed);
            }
            return;
        }
        Vec3 look = this.grabDirection();
        Vec3 origin = this.position().add(0, this.getBbHeight() * 0.5, 0);
        LivingEntity best = null;
        double bestDistance = Double.MAX_VALUE;

        for (LivingEntity candidate : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(range))) {
            if (!canGrab(candidate)) continue;
            Vec3 toCandidate = candidate.position().add(0, candidate.getBbHeight() * 0.5, 0).subtract(origin);
            double distance = toCandidate.length();
            if (distance > range || distance < 1.0E-4) continue;
            if (toCandidate.scale(1 / distance).dot(look) < OWAttacksConstants.ColossalSquid.GRAB_CONE_DOT) continue;
            if (distance < bestDistance) {
                bestDistance = distance;
                best = candidate;
            }
        }

        if (best != null) catchPrey(best);
    }

    /** Proie passée en créatif ou en spectateur : plus de cible, plus de combo dans le vide. */
    private void forgetUntouchable(@Nullable LivingEntity prey) {
        if (!(prey instanceof Player player) || !(player.isCreative() || player.isSpectator())) return;
        if (this.getTarget() == player) this.setTarget(null);
        if (this.isCombo()) {
            this.resetCombo(0);
            this.actualAttackNumber = 0;
        }
    }

    private void catchPrey(LivingEntity prey) {
        boolean struggle = prey instanceof Player && this.getControllingPassenger() == null && !this.isTame();
        this.setGrabbedTarget(prey);
        this.grabPullStart = prey.position();
        this.entityData.set(GRAB_FOCUS_ID, prey.getId());
        this.entityData.set(GRAB_PULL_TICKS, reelTicksFor(prey, struggle));
        this.entityData.set(REEL_STRUGGLE, struggle);
        if (struggle) this.setGrabTimeout(OWAttacksConstants.ColossalSquid.GRAB_START_TIMEOUT);
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(OWSkinFx.tint(this, ParticleTypes.BUBBLE), prey.getX(), prey.getY(0.5), prey.getZ(), 40, 0.6, 0.6, 0.6, 0.25);
            serverLevel.sendParticles(OWSkinFx.tint(this, ParticleTypes.BUBBLE_POP), prey.getX(), prey.getY(0.5), prey.getZ(), 14, 0.5, 0.5, 0.5, 0.05);
            serverLevel.sendParticles(OWSkinFx.tint(this, ParticleTypes.SQUID_INK), prey.getX(), prey.getY(0.5), prey.getZ(), 10, 0.4, 0.4, 0.4, 0.04);
            serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK, prey.getX(), prey.getY(0.6), prey.getZ(), 2, 0.3, 0.2, 0.3, 0.0);
        }
        this.level().playSound(null, prey.getX(), prey.getY(), prey.getZ(), SoundEvents.PLAYER_ATTACK_KNOCKBACK,
                SoundSource.HOSTILE, 1.4f, 0.55f);
        prey.hurt(this.damageSources().mobAttack(this), (float) this.getCombatDamage() * 0.25f);
        this.level().playSound(null, prey.getX(), prey.getY(), prey.getZ(), SoundEvents.SLIME_SQUISH,
                SoundSource.HOSTILE, 1.5f, 0.5f);
    }

    public boolean canGrab(LivingEntity candidate) {
        if (candidate == this || !candidate.isAlive() || candidate.isSpectator()) return false;
        if (candidate instanceof net.tiew.operationWild.entity.animals.terrestrial.IHurtableMultipart) return false;
        if (candidate instanceof net.tiew.operationWild.entity.misc.Submarine) return false;
        if (this.hasPassenger(candidate) || candidate.isPassenger()) return false;
        if (candidate instanceof Player player && (player.isCreative() || player.isSpectator())) return false;
        if (candidate instanceof IOWTamable tamable && tamable.getTheoreticalScale() >= this.getTheoreticalScale()) return false;
        if (this.isAlliedTo(candidate) || OWEntity.shareTribe(this, candidate)) return false;
        LivingEntity owner = this.getOwner();
        return owner == null || (candidate != owner && !OWEntity.shareTribe(owner, candidate));
    }

    private boolean isPreyValid(@Nullable LivingEntity prey) {
        return prey != null && prey.isAlive() && !prey.isRemoved() && prey.level() == this.level()
                && !(prey instanceof Player player && (player.isCreative() || player.isSpectator()));
    }

    private int reelTicksFor(LivingEntity prey, boolean struggle) {
        double distance = prey.position().distanceTo(this.holdPosition(prey));
        if (struggle) {
            return Mth.clamp((int) Math.round(OWAttacksConstants.ColossalSquid.WILD_REEL_BASE_TICKS
                            + distance * OWAttacksConstants.ColossalSquid.WILD_REEL_TICKS_PER_BLOCK),
                    OWAttacksConstants.ColossalSquid.WILD_REEL_MIN_TICKS, OWAttacksConstants.ColossalSquid.WILD_REEL_MAX_TICKS);
        }
        return Mth.clamp((int) Math.round(OWAttacksConstants.ColossalSquid.GRAB_PULL_MIN_TICKS
                        + distance * OWAttacksConstants.ColossalSquid.GRAB_PULL_TICKS_PER_BLOCK),
                OWAttacksConstants.ColossalSquid.GRAB_PULL_MIN_TICKS, OWAttacksConstants.ColossalSquid.GRAB_PULL_MAX_TICKS);
    }

    private float reelRate() {
        return (float) (this.getGrabMaxTimeout() - OWAttacksConstants.ColossalSquid.GRAB_START_TIMEOUT)
                / (this.getGrabPullTicks() + OWAttacksConstants.ColossalSquid.NIBBLE_TICKS);
    }

    private float reelProgressAt(float bar) {
        float start = OWAttacksConstants.ColossalSquid.GRAB_START_TIMEOUT;
        float beak = this.getGrabMaxTimeout() - reelRate() * OWAttacksConstants.ColossalSquid.NIBBLE_TICKS;
        return Mth.clamp((bar - start) / Math.max(beak - start, 1f), 0f, 1f);
    }

    public float getReelProgress() {
        if (!this.isReelStruggle()) return 0f;
        return reelProgressAt(this.level().isClientSide() ? this.getGrabTimeout() : this.reelBar);
    }

    private boolean advanceReelBar(LivingEntity prey) {
        this.reelBar += reelRate();
        this.entityData.set(GRAB_TIMEOUT, Mth.floor(this.reelBar));
        if (this.reelBar < this.getGrabMaxTimeout()) return true;
        this.level().playSound(null, prey.getX(), prey.getY(), prey.getZ(), SoundEvents.PLAYER_ATTACK_CRIT,
                SoundSource.HOSTILE, 1.6f, 0.5f);
        this.level().playSound(null, prey.getX(), prey.getY(), prey.getZ(), SoundEvents.GENERIC_EAT,
                SoundSource.HOSTILE, 1.6f, 0.45f);
        prey.invulnerableTime = 0;
        prey.hurt(this.damageSources().mobAttack(this), Float.MAX_VALUE);
        releaseGrab();
        return false;
    }

    private void tickStruggleReel(LivingEntity prey) {
        if (!advanceReelBar(prey)) return;
        float progress = reelProgressAt(this.reelBar);
        if (progress >= 1f) {
            this.grabHoldTicks = 0;
            enterGrabPhase(GRAB_HOLD);
        }
        pullPrey(prey, progress);
    }

    private void tickNibble(LivingEntity prey) {
        pullPrey(prey, 1f);
        if (!advanceReelBar(prey)) return;
        this.grabHoldTicks++;
        if (this.grabHoldTicks % OWAttacksConstants.ColossalSquid.NIBBLE_BITE_INTERVAL == 1) {
            prey.invulnerableTime = 0;
            prey.hurt(this.damageSources().mobAttack(this), OWAttacksConstants.ColossalSquid.NIBBLE_BITE_DAMAGE);
            this.level().playSound(null, prey.getX(), prey.getY(), prey.getZ(), SoundEvents.GENERIC_EAT,
                    SoundSource.HOSTILE, 1.3f, 0.5f + this.random.nextFloat() * 0.15f);
            this.level().playSound(null, prey.getX(), prey.getY(), prey.getZ(), SoundEvents.SLIME_SQUISH,
                    SoundSource.HOSTILE, 1.0f, 0.45f);
            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.DAMAGE_INDICATOR, prey.getX(), prey.getY(0.6), prey.getZ(), 3, 0.3, 0.3, 0.3, 0.1);
                serverLevel.sendParticles(OWSkinFx.tint(this, ParticleTypes.BUBBLE), prey.getX(), prey.getY(0.6), prey.getZ(), 8, 0.4, 0.4, 0.4, 0.1);
            }
        }
        if (reelProgressAt(this.reelBar) < OWAttacksConstants.ColossalSquid.NIBBLE_ESCAPE_PROGRESS) enterGrabPhase(GRAB_PULL);
    }

    public boolean isReelStruggle() {
        return this.entityData.get(REEL_STRUGGLE);
    }

    public boolean holdsStruggling(Entity entity) {
        if (this.getGrabbedTarget() != entity) return false;
        return this.isGrabbing() || this.isReelStruggle();
    }

    @Nullable
    public static ColossalSquidEntity struggleCaptorOf(Player player) {
        return player.level().getEntitiesOfClass(ColossalSquidEntity.class,
                        player.getBoundingBox().inflate(OWAttacksConstants.ColossalSquid.STRUGGLE_SEARCH_RADIUS),
                        squid -> squid.holdsStruggling(player))
                .stream().findFirst().orElse(null);
    }

    private void pullPrey(LivingEntity prey, float t) {
        Vec3 start = this.grabPullStart != null ? this.grabPullStart : prey.position();
        float eased = t * t * (3f - 2f * t);
        Vec3 hold = this.holdPosition(prey);
        Vec3 pos = start.lerp(hold, eased);
        float tug = (1f - eased) * (0.08f + 0.06f * Mth.sin(this.grabPhaseTicks * 1.9f));
        Vec3 side = new Vec3(-(hold.z - start.z), 0, hold.x - start.x);
        if (side.lengthSqr() > 1.0E-4) pos = pos.add(side.normalize().scale(tug * Mth.sin(this.grabPhaseTicks * 0.9f)));
        if (this.grabPhaseTicks % 5 == 0 && this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(OWSkinFx.tint(this, ParticleTypes.BUBBLE), prey.getX(), prey.getY(0.5), prey.getZ(), 6, 0.3, 0.3, 0.3, 0.05);
        }
        if (prey instanceof Player) {
            prey.setDeltaMovement(pos.subtract(prey.position()));
            prey.hurtMarked = true;
        } else {
            prey.teleportTo(pos.x, pos.y, pos.z);
            prey.setDeltaMovement(Vec3.ZERO);
        }
        prey.fallDistance = 0f;
        if (prey instanceof Mob mob) mob.setTarget(null);
        turnPreyToBeak(prey);
    }

    @Override
    public Vec3 mealMouthPosition() {
        float s = this.modelRenderScale();
        Vec3 forward = Vec3.directionFromRotation(0f, this.yBodyRot);
        return this.position().add(forward.scale(KO_BEAK_FORWARD * s)).add(0, KO_BEAK_HEIGHT * s, 0);
    }

    public boolean holdsGazeOf(Entity entity) {
        int phase = this.getGrabPhase();
        return (phase == GRAB_PULL || phase == GRAB_HOLD) && this.getGrabFocus() == entity;
    }

    public int getSubmarinePhase() {
        return this.entityData.get(SUBMARINE_PHASE);
    }

    public boolean isSubmarineInGrasp() {
        return this.getSubmarinePhase() >= SUBMARINE_SEIZE;
    }

    @Nullable
    public net.tiew.operationWild.entity.misc.Submarine getHuntedSubmarine() {
        return this.level().getEntity(this.entityData.get(SUBMARINE_ID)) instanceof net.tiew.operationWild.entity.misc.Submarine submarine ? submarine : null;
    }

    public boolean canHuntSubmarine() {
        return !this.isTame() && !this.isBaby() && this.submarineCooldown <= 0 && this.isInWater() && !this.isVehicle()
                && this.getGrabPhase() == GRAB_NONE && !this.isSleeping() && !this.isNapping() && !this.isSitting()
                && !this.isKnockedOut() && this.inkTicks <= 0 && this.maelstromTicks <= 0;
    }

    public void beginSubmarineHunt(net.tiew.operationWild.entity.misc.Submarine submarine) {
        this.entityData.set(SUBMARINE_ID, submarine.getId());
        setSubmarinePhase(SUBMARINE_LUNGE);
    }

    public boolean readyToSeizeSubmarine() {
        net.tiew.operationWild.entity.misc.Submarine submarine = this.getHuntedSubmarine();
        if (submarine == null || !this.isCombatFacing() || this.turnTicks > 0) return false;
        return this.distanceTo(submarine) <= OWAttacksConstants.ColossalSquid.SUBMARINE_SEIZE_REACH * this.getScale() + submarine.getBbWidth();
    }

    public void requestCombatFacing() {
        if (!this.isCombatFacing()) requestFacing(true);
    }

    public void seizeSubmarine() {
        net.tiew.operationWild.entity.misc.Submarine submarine = this.getHuntedSubmarine();
        if (submarine == null || submarine.isPassenger() || !submarine.startRiding(this, true)) {
            abandonSubmarineHunt();
            return;
        }
        this.submarineThrown = false;
        setSubmarinePhase(SUBMARINE_SEIZE);
        this.getNavigation().stop();
        playFrom(submarine, SoundEvents.WARDEN_ROAR, 3.0f, 0.55f);
        playFrom(submarine, SoundEvents.ELDER_GUARDIAN_CURSE, 2.5f, 0.5f);
        playFrom(submarine, SoundEvents.RAVAGER_ROAR, 3.0f, 0.4f);
        if (this.level() instanceof ServerLevel serverLevel) {
            Vec3 at = submarine.position();
            serverLevel.sendParticles(OWSkinFx.tint(this, ParticleTypes.BUBBLE), at.x, at.y + 1, at.z, 80, 1.2, 1.0, 1.2, 0.3);
            serverLevel.sendParticles(OWSkinFx.tint(this, ParticleTypes.SQUID_INK), at.x, at.y + 1, at.z, 30, 1.0, 0.8, 1.0, 0.05);
        }
    }

    private void playFrom(net.tiew.operationWild.entity.misc.Submarine submarine, SoundEvent sound, float volume, float pitch) {
        this.level().playSound(null, submarine, sound, SoundSource.HOSTILE, volume, pitch);
    }

    private void setSubmarinePhase(int phase) {
        this.entityData.set(SUBMARINE_PHASE, phase);
        this.submarinePhaseTicks = 0;
        this.combatIdleTicks = 0;
    }

    private void tickSubmarineAssault() {
        if (this.submarineCooldown > 0) this.submarineCooldown--;
        if (this.scaldTicks > 0) this.scaldTicks--;
        int phase = this.getSubmarinePhase();
        if (phase == SUBMARINE_NONE) {
            for (Entity passenger : List.copyOf(this.getPassengers())) {
                if (passenger instanceof net.tiew.operationWild.entity.misc.Submarine) passenger.stopRiding();
            }
            return;
        }
        this.submarinePhaseTicks++;
        net.tiew.operationWild.entity.misc.Submarine submarine = this.getHuntedSubmarine();
        if (submarine == null || !submarine.isAlive() || this.isSleeping() || this.isKnockedOut() || this.isTame()) {
            endSubmarineAssault(OWAttacksConstants.ColossalSquid.SUBMARINE_COOLDOWN_TICKS);
            return;
        }
        if (phase == SUBMARINE_LUNGE) {
            if (this.submarinePhaseTicks > OWAttacksConstants.ColossalSquid.SUBMARINE_LUNGE_MAX_TICKS
                    || this.distanceTo(submarine) > OWAttacksConstants.ColossalSquid.SUBMARINE_DETECT_RANGE * 1.6) abandonSubmarineHunt();
            return;
        }
        if (!this.submarineThrown && submarine.getVehicle() != this) {
            endSubmarineAssault(OWAttacksConstants.ColossalSquid.SUBMARINE_COOLDOWN_TICKS);
            return;
        }
        this.combatIdleTicks = 0;
        switch (phase) {
            case SUBMARINE_SEIZE -> tickSubmarineSeize(submarine);
            case SUBMARINE_SHAKE -> tickSubmarineShake(submarine);
            default -> tickSubmarineFinale(submarine);
        }
    }

    private void tickSubmarineSeize(net.tiew.operationWild.entity.misc.Submarine submarine) {
        if (this.submarinePhaseTicks == OWAttacksConstants.ColossalSquid.SUBMARINE_STRIKE_TICK) {
            crushSubmarine(submarine, OWAttacksConstants.ColossalSquid.SUBMARINE_STRIKE_DAMAGE_RATIO);
            playFrom(submarine, SoundEvents.ANVIL_LAND, 2.0f, 0.55f);
        }
        if (this.submarinePhaseTicks == OWAttacksConstants.ColossalSquid.SUBMARINE_SECOND_STRIKE_TICK) {
            playFrom(submarine, SoundEvents.ANVIL_LAND, 2.0f, 0.55f);
        }
        if (this.submarinePhaseTicks < OWAttacksConstants.ColossalSquid.SUBMARINE_SEIZE_TICKS) return;
        setSubmarinePhase(SUBMARINE_SHAKE);
    }

    private void tickSubmarineShake(net.tiew.operationWild.entity.misc.Submarine submarine) {
        if (this.submarinePhaseTicks % OWAttacksConstants.ColossalSquid.SUBMARINE_GROWL_INTERVAL == 1) {
            float rise = this.submarinePhaseTicks / (float) OWAttacksConstants.ColossalSquid.SUBMARINE_SHAKE_TICKS;
            playFrom(submarine, SoundEvents.ENDER_DRAGON_GROWL, 0.55f + rise * 0.55f, 0.8f - rise * 0.3f);
        }
        if (this.submarinePhaseTicks % 2 == 0 && this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(OWSkinFx.tint(this, ParticleTypes.BUBBLE), this.getX(), this.getY(0.5), this.getZ(), 10, 1.0, 0.7, 1.0, 0.05);
        }
        if (this.submarinePhaseTicks % OWAttacksConstants.ColossalSquid.SUBMARINE_DAMAGE_INTERVAL == 0) {
            crushSubmarine(submarine, OWAttacksConstants.ColossalSquid.SUBMARINE_DAMAGE_RATIO);
            playFrom(submarine, SoundEvents.ANVIL_PLACE, 1.2f, 0.45f + this.random.nextFloat() * 0.15f);
        }
        if (this.submarinePhaseTicks < OWAttacksConstants.ColossalSquid.SUBMARINE_SHAKE_TICKS) return;
        setSubmarinePhase(SUBMARINE_FINALE);
    }

    private void tickSubmarineFinale(net.tiew.operationWild.entity.misc.Submarine submarine) {
        if (this.submarinePhaseTicks == OWAttacksConstants.ColossalSquid.SUBMARINE_FINALE_STRIKE_TICK) {
            playFrom(submarine, SoundEvents.ENDER_DRAGON_GROWL, 3.0f, 0.45f);
            playFrom(submarine, SoundEvents.ANVIL_LAND, 2.0f, 0.55f);
        }
        if (this.submarinePhaseTicks == OWAttacksConstants.ColossalSquid.SUBMARINE_THROW_TICK) {
            this.submarineThrown = true;
            crushSubmarine(submarine, OWAttacksConstants.ColossalSquid.SUBMARINE_THROW_DAMAGE_RATIO);
            playFrom(submarine, SoundEvents.ANVIL_LAND, 2.0f, 0.55f);
            throwSubmarine(submarine);
            if (this.level() instanceof ServerLevel serverLevel) {
                Vec3 at = this.heldCenter(0f);
                serverLevel.sendParticles(OWSkinFx.tint(this, ParticleTypes.SQUID_INK), at.x, at.y, at.z, 140, 1.8, 1.4, 1.8, 0.12);
            }
        }
        if (this.submarinePhaseTicks >= OWAttacksConstants.ColossalSquid.SUBMARINE_FINALE_TICKS) {
            OWAdvancementAwards.grantToPassengers(submarine, OWAdvancements.LET_GO_OF_MY_SUBMARINE);
            endSubmarineAssault(OWAttacksConstants.ColossalSquid.SUBMARINE_COOLDOWN_TICKS);
        }
    }

    private void crushSubmarine(net.tiew.operationWild.entity.misc.Submarine submarine, float ratio) {
        submarine.invulnerableTime = 0;
        submarine.hurt(this.damageSources().mobAttack(this), Math.max(2f, submarine.getMaxHealth() * ratio));
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(OWSkinFx.tint(this, ParticleTypes.BUBBLE), submarine.getX(), submarine.getY(0.5), submarine.getZ(), 25, 0.8, 0.6, 0.8, 0.2);
            serverLevel.sendParticles(OWSkinFx.tint(this, ParticleTypes.CRIT), submarine.getX(), submarine.getY(0.5), submarine.getZ(), 12, 0.6, 0.5, 0.6, 0.3);
        }
    }

    private void throwSubmarine(net.tiew.operationWild.entity.misc.Submarine submarine) {
        if (submarine.getVehicle() != this) return;
        submarine.stopRiding();
        submarine.setDeltaMovement(net.tiew.operationWild.entity.misc.Submarine.throwVelocity(this.yBodyRot));
        submarine.hurtMarked = true;
    }

    public void scaldBySteam(net.tiew.operationWild.entity.misc.Submarine submarine) {
        if (submarine.getVehicle() != this) return;
        Vec3 away = this.position().subtract(submarine.position()).multiply(1, 0, 1).normalize();
        OWAdvancementAwards.grantToPassengers(submarine, OWAdvancements.LET_GO_OF_MY_SUBMARINE);
        endSubmarineAssault(OWAttacksConstants.ColossalSquid.SUBMARINE_COOLDOWN_TICKS);
        this.scaldTicks = OWAttacksConstants.ColossalSquid.STEAM_FLEE_TICKS;
        this.scaldOrigin = submarine.position();
        this.setTarget(null);
        this.invulnerableTime = 0;
        this.hurt(this.damageSources().hotFloor(), this.getMaxHealth() * OWAttacksConstants.ColossalSquid.STEAM_DAMAGE_RATIO);
        this.setDeltaMovement(away.scale(OWAttacksConstants.ColossalSquid.STEAM_RECOIL));
        requestFacing(false);
    }

    public boolean isScalded() {
        return this.scaldTicks > 0;
    }

    public Vec3 getScaldOrigin() {
        return this.scaldOrigin;
    }

    public void abandonSubmarineHunt() {
        endSubmarineAssault(OWAttacksConstants.ColossalSquid.SUBMARINE_ABANDON_COOLDOWN_TICKS);
    }

    public void endSubmarineAssault(int cooldown) {
        net.tiew.operationWild.entity.misc.Submarine submarine = this.getHuntedSubmarine();
        if (submarine != null) throwSubmarine(submarine);
        this.entityData.set(SUBMARINE_ID, -1);
        this.submarineThrown = false;
        setSubmarinePhase(SUBMARINE_NONE);
        this.submarineCooldown = Math.max(this.submarineCooldown, cooldown);
    }

    public int getSubmarinePhaseTicks() {
        return this.level().isClientSide() ? this.tickCount - this.submarinePhaseStartTick : this.submarinePhaseTicks;
    }

    public float submarineThrash(float partialTick) {
        if (this.getSubmarinePhase() != SUBMARINE_SHAKE) return 0f;
        return OWAttacksConstants.ColossalSquid.SUBMARINE_THRASH_DEGREES
                * Mth.sin((this.getSubmarinePhaseTicks() + partialTick) * Mth.TWO_PI / OWAttacksConstants.ColossalSquid.SUBMARINE_THRASH_PERIOD);
    }

    public Vec3 submarineHoldPosition(net.tiew.operationWild.entity.misc.Submarine submarine, float thrashDegrees) {
        float scale = this.modelRenderScale();
        double forward = SUBMARINE_WINDOW_FORWARD * scale + submarine.getWindowDistance() + submarine.getPilotEyeForward();
        Vec3 eyes = heldPoint(SUBMARINE_GAZE_HEIGHT * scale, forward, thrashDegrees);
        return eyes.subtract(0, submarine.getPilotEyeHeight(), 0);
    }

    public Vec3 submarineGazePoint(float partialTick) {
        float scale = this.modelRenderScale();
        Vec3 point = heldPoint(SUBMARINE_GAZE_HEIGHT * scale, SUBMARINE_GAZE_FORWARD * scale, this.submarineThrash(partialTick) * 0.85f);
        return point.add(this.getPosition(partialTick).subtract(this.position()));
    }

    public Vec3 beakPosition(float partialTick) {
        Vec3 origin = this.getPosition(partialTick);
        if (this.level().isClientSide() && this.beakOffset != null) return origin.add(this.beakOffset);
        float s = this.modelRenderScale();
        Vec3 forward = Vec3.directionFromRotation(0f, this.yBodyRot);
        return origin.add(forward.scale(BEAK_FORWARD * s)).add(0, BEAK_HEIGHT * s, 0);
    }

    private void turnPreyToBeak(LivingEntity prey) {
        if (prey instanceof Player) return;
        Vec3 beak = this.beakPosition(1f);
        Vec3 eyes = prey.getEyePosition();
        double dx = beak.x - eyes.x;
        double dy = beak.y - eyes.y;
        double dz = beak.z - eyes.z;
        float yaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90f;
        float pitch = (float) -(Mth.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * Mth.RAD_TO_DEG);
        float newYaw = prey.getYRot() + Mth.wrapDegrees(yaw - prey.getYRot()) * PREY_GAZE_RESPONSE;
        float newPitch = Mth.clamp(prey.getXRot() + (pitch - prey.getXRot()) * PREY_GAZE_RESPONSE, -90f, 90f);
        prey.setYRot(newYaw);
        prey.setYHeadRot(newYaw);
        prey.setYBodyRot(newYaw);
        prey.setXRot(newPitch);
        if (prey instanceof Mob mob) mob.getLookControl().setLookAt(beak.x, beak.y, beak.z);
    }

    private void tickHold() {
        LivingEntity prey = this.getGrabbedTarget();
        if (!isPreyValid(prey)) {
            releaseGrab();
            forgetUntouchable(prey);
            return;
        }
        if (this.isReelStruggle()) {
            tickNibble(prey);
            return;
        }
        if (!prey.isPassenger()) prey.startRiding(this, true);
        prey.fallDistance = 0f;
        if (prey instanceof Mob mob) mob.setTarget(null);
        turnPreyToBeak(prey);

        this.grabHoldTicks++;
        if (prey instanceof Player) {
            if (this.getGrabTimeout() <= 0) {
                releaseGrab();
                return;
            }
            this.setGrabTimeout(this.getGrabTimeout() + 1);
            if (this.getGrabTimeout() >= this.getGrabMaxTimeout()) {
                this.setGrabTimeout(0);
                prey.invulnerableTime = 0;
                prey.hurt(this.damageSources().mobAttack(this), Float.MAX_VALUE);
                releaseGrab();
            }
        } else if (this.grabHoldTicks >= OWAttacksConstants.ColossalSquid.GRAB_ENTITY_RELEASE_TICKS) {
            releaseGrab();
        }
    }

    public void releaseGrab() {
        LivingEntity prey = this.getGrabbedTarget();
        if (prey != null && prey.getVehicle() == this) prey.stopRiding();
        this.setGrabbedTarget(null);
        this.setGrabTimeout(0);
        this.entityData.set(REEL_STRUGGLE, false);
        this.grabHoldTicks = 0;
        this.grabPullStart = null;
        int phase = this.getGrabPhase();
        if (phase == GRAB_HOLD || phase == GRAB_PULL) enterGrabPhase(GRAB_RELEASE);
        else if (phase != GRAB_NONE && phase != GRAB_RELEASE && phase != GRAB_MISS) enterGrabPhase(GRAB_NONE);
    }

    public void breakFreeFromGrab() {
        LivingEntity prey = this.getGrabbedTarget();
        releaseGrab();
        if (prey == null) return;
        Vec3 push = prey.position().subtract(this.position());
        push = push.lengthSqr() > 1.0E-4 ? push.normalize() : this.getLookAngle();
        prey.setDeltaMovement(push.scale(0.8));
        prey.hurtMarked = true;
        this.level().playSound(null, prey.getX(), prey.getY(), prey.getZ(), SoundEvents.SQUID_SQUIRT,
                SoundSource.HOSTILE, 1.0f, 0.7f);
    }

    public Vec3 grabDirection() {
        LivingEntity rider = this.getControllingPassenger();
        float pitch = rider != null ? rider.getXRot() : this.getXRot();
        float yaw = rider != null ? rider.getYRot() : this.getYRot();
        return Vec3.directionFromRotation(pitch, yaw).normalize();
    }

    public Vec3 holdPosition(Entity prey) {
        return heldCenter(0f).subtract(0, prey.getBbHeight() * 0.5, 0);
    }

    private Vec3 heldCenter(float thrashDegrees) {
        return heldPoint((OWAttacksConstants.ColossalSquid.GRAB_HOLD_HEIGHT + 0.55) * this.getScale(),
                OWAttacksConstants.ColossalSquid.GRAB_HOLD_FORWARD * this.getScale(), thrashDegrees);
    }

    private Vec3 heldPoint(double height, double forward, float thrashDegrees) {
        double pivot = HOLD_PIVOT_HEIGHT * this.modelRenderScale();
        double up = height - pivot;
        org.joml.Vector3f arm = new org.joml.Vector3f(0f, (float) -up, (float) -forward);
        new org.joml.Quaternionf()
                .rotationZYX(this.getBankRoll(1f) * Mth.DEG_TO_RAD, 0f, this.getRidePitch(1f) * Mth.DEG_TO_RAD)
                .rotateY(thrashDegrees * Mth.DEG_TO_RAD)
                .transform(arm);
        Vec3 local = new Vec3(-arm.x, -arm.y, arm.z).yRot((float) Math.toRadians(180f - this.yBodyRot));
        return this.position().add(0, pivot, 0).add(local);
    }

    @Override
    protected boolean canLean() {
        return super.canLean() && !this.isSubmarineInGrasp();
    }

    @Override
    protected boolean leansOnServer() {
        return true;
    }

    @Override
    public void attackEntitiesInFront(float attackDamage, SoundEvent sound, double width, double height, double reach, float knockbackMultiplier) {
        if (this.getGrabPhase() != GRAB_HOLD) {
            super.attackEntitiesInFront(attackDamage, sound, width, height, reach, knockbackMultiplier);
            return;
        }
        LivingEntity prey = this.getGrabbedTarget();
        if (!isPreyValid(prey)) return;

        float heal = Math.min(prey.getHealth() * OWAttacksConstants.ColossalSquid.GRAB_HEAL_TARGET_RATIO,
                this.getMaxHealth() * OWAttacksConstants.ColossalSquid.GRAB_HEAL_SELF_CAP_RATIO);
        prey.invulnerableTime = 0;
        if (prey.hurt(this.damageSources().mobAttack(this), attackDamage * OWAttacksConstants.ColossalSquid.GRAB_HOLD_DAMAGE_RATIO)) {
            this.heal(heal);
            this.hurtAfterCombo(prey, this.getComboAttack());
            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.DAMAGE_INDICATOR, prey.getX(), prey.getY(0.6), prey.getZ(), 4, 0.3, 0.3, 0.3, 0.1);
                serverLevel.sendParticles(ParticleTypes.HEART, this.getX(), this.getY(1.0), this.getZ(), 1, 0.6, 0.3, 0.6, 0.0);
            }
        }
        this.level().playSound(null, prey.getX(), prey.getY(), prey.getZ(), SoundEvents.SLIME_SQUISH,
                SoundSource.HOSTILE, 1.2f, 0.45f + this.random.nextFloat() * 0.2f);
    }

    public boolean isMaelstromAnimating() {
        return this.maelstromAnimationState.isStarted() || this.maelstromTicks > 0;
    }

    public boolean startMaelstrom() {
        if (this.level().isClientSide()) return false;
        if (this.maelstromTicks > 0 || this.getGrabPhase() != GRAB_NONE || this.inkTicks > 0 || this.isBeached()) return false;
        if (this.isSecondaryOnCooldown()) return false;
        float cost = OWAttacksConstants.ColossalSquid.MAELSTROM_ENERGY;
        if (this.getVitalEnergy() > this.getVitalEnergyCapacity() - cost) {
            this.canShowVitalEnergyLack = true;
            return false;
        }
        if (this.isCombo()) {
            this.resetCombo(0);
            this.actualAttackNumber = 0;
        }
        if (this.turnTicks > 0 || !this.isCombatFacing()) {
            this.pendingMaelstrom = true;
            if (!this.isCombatFacing()) requestFacing(true);
            if (this.isCombatFacing() && this.turnTicks == 0) beginMaelstrom();
            return true;
        }
        beginMaelstrom();
        return true;
    }

    private void beginMaelstrom() {
        this.pendingMaelstrom = false;
        float cost = OWAttacksConstants.ColossalSquid.MAELSTROM_ENERGY;
        if (this.getVitalEnergy() > this.getVitalEnergyCapacity() - cost) return;
        this.setVitalEnergy(this.getVitalEnergy() + cost);
        this.startSecondaryCooldown();
        this.maelstromTicks = OWAttacksConstants.ColossalSquid.MAELSTROM_TICKS;
        this.combatIdleTicks = 0;
        this.entityData.set(MAELSTROM_ID, this.entityData.get(MAELSTROM_ID) + 1);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.SQUID_SQUIRT, SoundSource.HOSTILE, 1.6f, 0.4f);
    }

    private void tickMaelstrom() {
        if (this.maelstromTicks <= 0) return;
        int elapsed = OWAttacksConstants.ColossalSquid.MAELSTROM_TICKS - this.maelstromTicks;
        this.maelstromTicks--;
        this.combatIdleTicks = 0;
        if (elapsed < OWAttacksConstants.ColossalSquid.MAELSTROM_FIRST_PULSE || elapsed > OWAttacksConstants.ColossalSquid.MAELSTROM_LAST_PULSE) return;
        if ((elapsed - OWAttacksConstants.ColossalSquid.MAELSTROM_FIRST_PULSE) % OWAttacksConstants.ColossalSquid.MAELSTROM_PULSE_INTERVAL != 0) return;

        double radius = OWAttacksConstants.ColossalSquid.MAELSTROM_RADIUS * this.getScale();
        float damage = (float) this.getCombatDamage() * OWAttacksConstants.ColossalSquid.MAELSTROM_DAMAGE_RATIO;
        Vec3 center = this.position().add(0, this.getBbHeight() * 0.5, 0);
        net.tiew.operationWild.entity.bosses.OWBossStrikes.strike(this, this.getBoundingBox().inflate(radius), damage);
        for (LivingEntity victim : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(radius))) {
            if (!canGrab(victim) || victim.distanceToSqr(center) > radius * radius) continue;
            victim.hurt(this.damageSources().mobAttack(this), damage);
            Vec3 away = victim.position().subtract(this.position());
            Vec3 push = new Vec3(away.x, 0, away.z);
            push = push.lengthSqr() < 1.0E-4 ? new Vec3(1, 0, 0) : push.normalize();
            double force = OWAttacksConstants.ColossalSquid.MAELSTROM_KNOCKBACK * (1.0 - victim.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE) * 0.6);
            victim.push(push.x * force, 0.35, push.z * force);
            victim.hurtMarked = true;
        }
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.5f, 0.5f);
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK, center.x, center.y, center.z, 6, radius * 0.5, 0.4, radius * 0.5, 0.0);
        }
    }

    public boolean activateInkFrenzy() {
        if (this.level().isClientSide()) return false;
        if (this.getUltimateKillCount() < OWAttacksConstants.ColossalSquid.INK_KILLS_REQUIRED) return false;
        if (!canUseUltimate()) return false;
        if (this.isSitting() || this.isNapping() || this.isSleeping() || this.isBeached()) return false;

        this.setUltimateKillCount(0);

        this.pendingInk = true;
        if (this.turnTicks == 0 && readyToStrike()) resolvePendingActions();
        return true;
    }

    private void startInkAnimation() {
        this.inkTicks = OWAttacksConstants.ColossalSquid.INK_ANIMATION_TICKS;
        this.entityData.set(INK_ID, this.entityData.get(INK_ID) + 1);
        this.getNavigation().stop();
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ELDER_GUARDIAN_CURSE,
                SoundSource.HOSTILE, 1.2f, 0.45f);
    }

    private void tickInk() {
        if (this.inkSpeedTicks > 0 && --this.inkSpeedTicks == 0) this.entityData.set(INK_SPEED, false);
        if (this.inkTicks <= 0) return;

        int elapsed = OWAttacksConstants.ColossalSquid.INK_ANIMATION_TICKS - this.inkTicks;
        if (elapsed == OWAttacksConstants.ColossalSquid.INK_BURST_TICK) releaseInkCloud();

        if (--this.inkTicks == 0) {
            this.entityData.set(COMBAT_FACING, false);
            this.turnTicks = 0;
            this.inkSpeedTicks = OWAttacksConstants.ColossalSquid.INK_SPEED_TICKS;
            this.entityData.set(INK_SPEED, true);
        }
    }

    private void releaseInkCloud() {
        if (!(this.level() instanceof ServerLevel serverLevel)) return;
        double radius = OWAttacksConstants.ColossalSquid.INK_RADIUS;
        Vec3 center = this.position().add(0, this.getBbHeight() * 0.5, 0);

        serverLevel.sendParticles(OWSkinFx.tint(this, ParticleTypes.SQUID_INK), center.x, center.y, center.z, 450, radius * 0.3, radius * 0.2, radius * 0.3, 0.15);
        serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE, center.x, center.y, center.z, 120, radius * 0.25, radius * 0.15, radius * 0.25, 0.02);
        this.level().playSound(null, center.x, center.y, center.z, SoundEvents.SQUID_SQUIRT, SoundSource.HOSTILE, 2.5f, 0.35f);

        LivingEntity owner = this.getOwner();
        for (LivingEntity victim : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(radius))) {
            if (victim == this || this.hasPassenger(victim) || victim.distanceToSqr(center) > radius * radius) continue;
            if (this.isAlliedTo(victim) || OWEntity.shareTribe(this, victim)) continue;
            if (owner != null && (victim == owner || OWEntity.shareTribe(owner, victim))) continue;
            victim.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, OWAttacksConstants.ColossalSquid.INK_BLIND_TICKS, 0), this);
            victim.addEffect(new MobEffectInstance(MobEffects.DARKNESS, OWAttacksConstants.ColossalSquid.INK_BLIND_TICKS, 0), this);
            if (victim instanceof Mob mob && mob.getTarget() == this) mob.setTarget(null);
        }
    }

    @Override
    public boolean killedEntity(ServerLevel serverLevel, LivingEntity entity) {
        int kills = getUltimateKillCount();
        if (kills < OWAttacksConstants.ColossalSquid.INK_KILLS_REQUIRED) setUltimateKillCount(kills + 1);
        return super.killedEntity(serverLevel, entity);
    }

    @Override
    public void die(DamageSource damageSource) {
        if (!this.level().isClientSide() && this.getGrabPhase() != GRAB_NONE) releaseGrab();
        if (!this.level().isClientSide() && this.getSubmarinePhase() != SUBMARINE_NONE) endSubmarineAssault(0);
        super.die(damageSource);
        if (this.isSaddled()) this.spawnAtLocation(acceptSaddle());
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (this.isNapping() || this.isBaby()) return;
        super.setTarget(this.isScalded() ? null : target);
    }

    @Override
    public void hurtAfterCombo(LivingEntity entity, int comboAttack) {
    }

    @Override
    public int arenaTerrainMask() {
        return net.tiew.operationWild.core.OWArena.Terrain.AQUATIC.bit();
    }

    @Override
    public LivingEntity getControllingPassenger() {
        LivingEntity prey = this.getGrabbedTarget();
        if (prey != null && this.getFirstPassenger() == prey) return null;
        if (this.getFirstPassenger() instanceof net.tiew.operationWild.entity.misc.Submarine) return null;
        return super.getControllingPassenger();
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        if (passenger == this.getGrabbedTarget()) return true;
        if (passenger instanceof net.tiew.operationWild.entity.misc.Submarine) return this.getPassengers().isEmpty();
        return this.getPassengers().stream().noneMatch(p -> p != this.getGrabbedTarget());
    }

    @Override
    public boolean isControlledByLocalInstance() {
        Entity controlling = this.getControllingPassenger();
        if (controlling == null) return super.isControlledByLocalInstance();
        return this.getPassengers().indexOf(controlling) == 0 && super.isControlledByLocalInstance();
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction function) {
        if (!this.hasPassenger(passenger) || this.touchingUnloadedChunk()) return;

        if (passenger == this.getGrabbedTarget()) {
            Vec3 hold = this.holdPosition(passenger);
            passenger.fallDistance = 0f;
            function.accept(passenger, hold.x, hold.y, hold.z);
            return;
        }

        if (passenger instanceof net.tiew.operationWild.entity.misc.Submarine submarine) {
            float thrash = this.submarineThrash(0f);
            Vec3 hold = this.submarineHoldPosition(submarine, thrash);
            passenger.fallDistance = 0f;
            function.accept(passenger, hold.x, hold.y, hold.z);
            float facing = this.yBodyRot + 180f + thrash;
            submarine.setYRot(facing);
            submarine.yRotO = facing;
            submarine.setXRot(0f);
            submarine.yBodyRot = facing;
            submarine.yBodyRotO = facing;
            submarine.setYHeadRot(facing);
            return;
        }

        Vec3 offset = this.seatOffset(this.yBodyRot);

        passenger.fallDistance = 0f;
        function.accept(passenger, this.getX() + offset.x, this.getY() + offset.y, this.getZ() + offset.z);
        if (passenger instanceof LivingEntity living) living.yBodyRot = this.yBodyRot;
    }

    private ColossalSquidVariant chooseColossalSquidVariant() {
        int roll = this.random.nextInt(100);
        if (roll < 10) return ColossalSquidVariant.PURPLE;
        if (roll < 30) return ColossalSquidVariant.RED;
        if (roll < 50) return ColossalSquidVariant.BROWN;
        return ColossalSquidVariant.DEFAULT;
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor levelAccessor, DifficultyInstance difficultyInstance, MobSpawnType mobSpawnType, @Nullable SpawnGroupData spawnGroupData) {
        if (mobSpawnType != MobSpawnType.BREEDING) {
            this.setRandomAttributes(this, this.getAttributeBaseValue(Attributes.MAX_HEALTH), this.getAttributeBaseValue(Attributes.ATTACK_DAMAGE), this.getAttributeBaseValue(Attributes.MOVEMENT_SPEED));
            this.setBaseHealth((float) this.getAttributeBaseValue(Attributes.MAX_HEALTH) * 1.3f);
            this.setBaseDamage((float) this.getAttributeBaseValue(Attributes.ATTACK_DAMAGE));
            this.setBaseSpeed((float) this.getAttributeBaseValue(Attributes.MOVEMENT_SPEED));

            this.setVariant(chooseColossalSquidVariant());
            this.setInitialVariant(this.getVariant());
        }
        this.foodWanted = FOOD_WANTED_MIN + this.random.nextInt(FOOD_WANTED_MAX - FOOD_WANTED_MIN + 1);

        if (this.isBaby()) {
            maxHealth = (float) this.getAttribute(Attributes.MAX_HEALTH).getValue();
            maxMaturation = (int) (2000 * maxHealth + 10000 * this.getDamage());
            this.setHealth(1);
            foodWanted = (int) this.getMaxHealth();
        }
        return super.finalizeSpawn(levelAccessor, difficultyInstance, mobSpawnType, spawnGroupData);
    }

    @Override
    public boolean hasSedationAnimations() {
        return true;
    }

    @Override
    public int sedationWakeTicks() {
        return SEDATION_WAKE_TICKS;
    }

    private static final List<OWSedationImpact> SEDATION_IMPACTS = List.of(
            new OWSedationImpact(4, 0f, -20f, 0.4f),
            new OWSedationImpact(19, 3.5f, -10f, 1.0f)
    );

    @Override
    public List<OWSedationImpact> sedationImpacts() {
        return SEDATION_IMPACTS;
    }

    // ==================================================
    //                    ANIMATIONS
    // ==================================================

    private void setupAnimationState() {
        this.eyesAnimationState.startIfStopped(this.tickCount);
        createIdleAnimation(true);
        createSitAnimation(true);
        this.combatIdleAnimationState.startIfStopped(this.tickCount);

        if (this.isRestPosed()) this.napAnimationState.startIfStopped(this.tickCount);
        else this.napAnimationState.stop();

        tickBeachedBlend();
        if (this.beachedVisual || this.beachedBlend > 0f) this.beachedAnimationState.startIfStopped(this.tickCount);
        else this.beachedAnimationState.stop();

        int flipId = this.entityData.get(FLIP_ID);
        if (this.lastFlipId == -1) this.lastFlipId = flipId;
        if (flipId != this.lastFlipId) {
            this.lastFlipId = flipId;
            applyYawFlip();
        }

        startTurnIfNeeded();
        if (!this.isTurning() && this.visualCombatFacing != this.isCombatFacing()) {
            this.visualCombatFacing = this.isCombatFacing();
        }
        if (this.tickCount - this.turnStartTick > getTurnDuration(this.isCombatFacing()) + 1) {
            this.turnToCombatAnimationState.stop();
            this.turnToSwimAnimationState.stop();
        }

        int phase = this.getGrabPhase();
        if (phase != this.lastGrabPhase) {
            this.lastGrabPhase = phase;
            this.grabPhaseStartTick = this.tickCount;
            this.grabPrepareAnimationState.stop();
            this.grabLungeAnimationState.stop();
            this.grabPullAnimationState.stop();
            this.grabReleaseAnimationState.stop();
            this.grabMissAnimationState.stop();
            if (phase != GRAB_HOLD) this.grabHoldAnimationState.stop();
            switch (phase) {
                case GRAB_PREPARE -> this.grabPrepareAnimationState.start(this.tickCount);
                case GRAB_LUNGE -> this.grabLungeAnimationState.start(this.tickCount);
                case GRAB_PULL -> this.grabPullAnimationState.start(this.tickCount);
                case GRAB_HOLD -> this.grabHoldAnimationState.startIfStopped(this.tickCount);
                case GRAB_RELEASE -> this.grabReleaseAnimationState.start(this.tickCount);
                case GRAB_MISS -> this.grabMissAnimationState.start(this.tickCount);
                default -> { }
            }
        }

        int submarinePhase = this.getSubmarinePhase();
        if (submarinePhase != this.lastSubmarinePhase) {
            this.lastSubmarinePhase = submarinePhase;
            this.submarinePhaseStartTick = this.tickCount;
            this.submarineSeizeAnimationState.stop();
            this.submarineShakeAnimationState.stop();
            this.submarineFinaleAnimationState.stop();
            if (submarinePhase == SUBMARINE_SEIZE) this.submarineSeizeAnimationState.start(this.tickCount);
            if (submarinePhase == SUBMARINE_SHAKE) this.submarineShakeAnimationState.start(this.tickCount);
            if (submarinePhase == SUBMARINE_FINALE) this.submarineFinaleAnimationState.start(this.tickCount);
            if (submarinePhase == SUBMARINE_NONE) this.combatIdleAnimationState.start(this.tickCount);
        }

        int maelstromId = this.entityData.get(MAELSTROM_ID);
        if (maelstromId != this.lastMaelstromId) {
            this.lastMaelstromId = maelstromId;
            if (this.tickCount > 5) {
                this.maelstromStartTick = this.tickCount;
                this.maelstromAnimationState.start(this.tickCount);
            }
        }
        if (this.tickCount - this.maelstromStartTick > OWAttacksConstants.ColossalSquid.MAELSTROM_TICKS + 1) {
            this.maelstromAnimationState.stop();
        }

        int inkId = this.entityData.get(INK_ID);
        if (inkId != this.lastInkId) {
            this.lastInkId = inkId;
            if (this.tickCount > 5) {
                this.inkStartTick = this.tickCount;
                this.inkAnimationState.start(this.tickCount);
            }
        }
        if (this.tickCount - this.inkStartTick > OWAttacksConstants.ColossalSquid.INK_ANIMATION_TICKS + 1) {
            this.inkAnimationState.stop();
        }

        setupComboAnimations();
    }

    private void setupComboAnimations() {
        boolean holding = this.getGrabPhase() == GRAB_HOLD;
        setupComboAnimation(1, attack1Combo, attack1ComboTimer, (int) ((holding ? 20 : 27) / comboSpeedMultiplier));
        setupComboAnimation(2, attack2Combo, attack2ComboTimer, (int) ((holding ? 20 : 27) / comboSpeedMultiplier));
        setupComboAnimation(3, attack3Combo, attack3ComboTimer, (int) ((holding ? 20 : 29) / comboSpeedMultiplier));
    }

    private void setupComboAnimation(int comboNumber, AnimationState animationState, int timer, int maxTimer) {
        timer = tickComboAnimation(comboNumber, animationState, timer, maxTimer, this.isCombo(comboNumber));

        switch (comboNumber) {
            case 1 -> attack1ComboTimer = timer;
            case 2 -> attack2ComboTimer = timer;
            case 3 -> attack3ComboTimer = timer;
        }
    }

    /** Caméra du cavalier déjà tournée vers les tentacules : inutile de pivoter pour frapper. */
    private boolean riderFacesTentacles() {
        LivingEntity rider = this.getControllingPassenger();
        if (rider == null) return false;
        return Math.abs(Mth.wrapDegrees(rider.getYRot() - (this.yBodyRot + 180f))) < FLIP_LOOK_ANGLE;
    }

    /**
     * Passage en face combat sans pivot : le lacet fait un demi-tour en même temps que les clés
     * d'animation, si bien que les tentacules restent où elles sont à l'écran. Le corps est décalé
     * pour que la selle ne bouge pas.
     */
    private void flipToCombat() {
        this.entityData.set(COMBAT_FACING, true);
        this.entityData.set(FLIP_ID, this.entityData.get(FLIP_ID) + 1);
        this.combatIdleTicks = 0;
        applyYawFlip();
    }

    private void applyYawFlip() {
        float s = this.modelRenderScale();
        Vec3 seat = new Vec3(0, 0, -REST_SEAT_FORWARD).scale(s).yRot((float) Math.toRadians(180f - this.yBodyRot));
        this.setYRot(this.getYRot() + 180f);
        this.yRotO += 180f;
        this.yBodyRot += 180f;
        this.yBodyRotO += 180f;
        this.yHeadRot += 180f;
        this.yHeadRotO += 180f;
        this.yawVelocity = 0f;
        if (!this.level().isClientSide() || this.isControlledByLocalInstance()) {
            this.setPos(this.getX() + seat.x * 2, this.getY(), this.getZ() + seat.z * 2);
        }
    }

    private void tickBeachedBlend() {
        this.beachedTicks = Mth.clamp(this.beachedTicks + (this.isBeached() ? 1 : -1), 0, BEACHED_SETTLE_TICKS);
        if (this.beachedTicks >= BEACHED_SETTLE_TICKS) this.beachedVisual = true;
        else if (this.beachedTicks == 0) this.beachedVisual = false;
        this.beachedBlendO = this.beachedBlend;
        this.beachedVelocity += ((this.beachedVisual ? 1f : 0f) - this.beachedBlend) * BEACHED_SPRING - this.beachedVelocity * BEACHED_DAMPING;
        this.beachedBlend += this.beachedVelocity;
        if (this.beachedBlend <= 0f || this.beachedBlend >= 1f) {
            this.beachedBlend = Mth.clamp(this.beachedBlend, 0f, 1f);
            this.beachedVelocity = 0f;
        }
    }

    public float getBeachedBlend(float partialTick) {
        float t = Mth.lerp(partialTick, this.beachedBlendO, this.beachedBlend);
        return t * t * (3f - 2f * t);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (TURN_ID.equals(key) && this.level().isClientSide()) startTurnIfNeeded();
    }

    /**
     * Lancé dès la réception du paquet, et non au tick suivant : sinon la face synchronisée basculait
     * avant que l'animation de pivot ne démarre, et la bête apparaissait déjà retournée une fraction
     * de seconde.
     */
    private void startTurnIfNeeded() {
        int turnId = this.entityData.get(TURN_ID);
        if (turnId == this.lastTurnId) return;
        this.lastTurnId = turnId;
        if (this.tickCount > 5 && this.tickCount - this.inkStartTick > OWAttacksConstants.ColossalSquid.INK_ANIMATION_TICKS + 2) {
            this.turnStartTick = this.tickCount;
            if (this.isCombatFacing()) {
                this.turnToSwimAnimationState.stop();
                this.turnToCombatAnimationState.start(this.tickCount);
            } else {
                this.turnToCombatAnimationState.stop();
                this.turnToSwimAnimationState.start(this.tickCount);
            }
        }
        this.visualCombatFacing = this.isCombatFacing();
    }

    /** Face affichée : ne bascule côté client qu'avec le départ du pivot (ou une bascule silencieuse). */
    public boolean isCombatFacingVisual() {
        return this.level().isClientSide() ? this.visualCombatFacing : this.isCombatFacing();
    }

    public int getGrabPullTicks() {
        return Math.max(1, this.entityData.get(GRAB_PULL_TICKS));
    }

    /** Créature que les tentacules visent : la proie désignée pendant la détente, puis la proie prise. */
    @Nullable
    public LivingEntity getGrabFocus() {
        int id = this.entityData.get(GRAB_FOCUS_ID);
        return id >= 0 && this.level().getEntity(id) instanceof LivingEntity living && living.isAlive() ? living : null;
    }

    /** Poids du guidage des tentacules vers la proie, selon la phase de saisie en cours. */
    public float getGrabGuideWeight(float ageInTicks) {
        float elapsed = ageInTicks - this.grabPhaseStartTick;
        return switch (this.getGrabPhase()) {
            case GRAB_LUNGE -> Mth.clamp(elapsed / 3f, 0f, 1f);
            case GRAB_PULL, GRAB_HOLD -> 1f;
            case GRAB_RELEASE, GRAB_MISS -> 1f - Mth.clamp(elapsed / 5f, 0f, 1f);
            default -> 0f;
        };
    }

    public static int getTurnDuration(boolean toCombat) {
        return toCombat ? OWAttacksConstants.ColossalSquid.TURN_TICKS : OWAttacksConstants.ColossalSquid.TURN_TO_SWIM_TICKS;
    }

    @Override
    protected boolean forceRiderLookBodyRotation() {
        return this.getGrabPhase() == GRAB_PREPARE || this.grabFacingFocus() != null;
    }

    public boolean isTurning() {
        return this.turnToCombatAnimationState.isStarted() || this.turnToSwimAnimationState.isStarted();
    }

    public boolean isInkAnimating() {
        return this.inkAnimationState.isStarted();
    }

    // ==================================================
    //                    ACCESSEURS
    // ==================================================

    @Override
    public void setVariant(OWEntity entity, int variant) {
        if (entity instanceof ColossalSquidEntity squid) {
            squid.setVariant(ColossalSquidVariant.byId(variant));
            squid.setInitialVariant(ColossalSquidVariant.byId(variant));
        }
    }

    public ColossalSquidVariant getVariant() { return ColossalSquidVariant.byId(this.getTypeVariant() & 255); }
    public void setVariant(ColossalSquidVariant variant) { this.entityData.set(VARIANT, variant.getId() & 255); }
    public void setSkin(ColossalSquidVariant skin) { this.setVariant(skin); }

    @Override
    public void changeSkin(int skinIndex, boolean playingEffects) {
        super.changeSkin(skinIndex, playingEffects);
        this.setVariant(getInitialVariant());
    }

    @Override
    public void changeSkinSilent(int skinIndex) { changeSkin(skinIndex, false); }

    @Override
    public int getInitialTypeVariant() { return this.getInitialVariant().getId(); }

    public ColossalSquidVariant getInitialVariant() { return ColossalSquidVariant.byId(this.entityData.get(DATA_INITIAL_VARIANT)); }
    public void setInitialVariant(ColossalSquidVariant variant) { this.entityData.set(DATA_INITIAL_VARIANT, variant.getId()); }

    public boolean isCombatFacing() { return this.entityData.get(COMBAT_FACING); }
    public int getGrabPhase() { return this.entityData.get(GRAB_PHASE); }
    public boolean isGrabbing() { return this.getGrabPhase() == GRAB_HOLD && this.getGrabbedTarget() != null; }
    public int getGrabTimeout() { return this.entityData.get(GRAB_TIMEOUT); }
    public void setGrabTimeout(int timeout) {
        this.entityData.set(GRAB_TIMEOUT, timeout);
        this.reelBar = timeout;
    }
    public int getGrabMaxTimeout() { return OWAttacksConstants.ColossalSquid.GRAB_MAX_TIMEOUT; }
    public boolean isInkSpeedActive() { return this.entityData.get(INK_SPEED); }
    public int getUltimateKillCount() { return this.entityData.get(ULTIMATE_KILL_COUNT); }
    public void setUltimateKillCount(int count) { this.entityData.set(ULTIMATE_KILL_COUNT, count); }

    public @Nullable LivingEntity getGrabbedTarget() {
        int id = this.entityData.get(GRABBED_TARGET_ID);
        if (id == -1) return null;
        Entity entity = this.level().getEntity(id);
        return entity instanceof LivingEntity living ? living : null;
    }

    public void setGrabbedTarget(@Nullable LivingEntity target) {
        this.entityData.set(GRABBED_TARGET_ID, target == null ? -1 : target.getId());
    }

    // ==================================================
    //               DONNÉES SAUVEGARDÉES
    // ==================================================

    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("getInitialVariant", this.getInitialVariant().getId());
        tag.putInt("Variant", this.getTypeVariant());
        tag.putInt("foodGiven", this.foodGiven);
        tag.putInt("foodWanted", this.foodWanted);
        tag.putInt("ultimateKillCount", this.getUltimateKillCount());
    }

    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(DATA_INITIAL_VARIANT, tag.getInt("getInitialVariant"));
        this.entityData.set(VARIANT, tag.getInt("Variant"));
        this.foodGiven = tag.getInt("foodGiven");
        this.foodWanted = tag.getInt("foodWanted");
        if (tag.contains("ultimateKillCount")) this.setUltimateKillCount(tag.getInt("ultimateKillCount"));

        if (this.getSkinIndex() != 0) {
            this.nbtRestoring = true;
            this.changeSkin(this.getSkinIndex(), false);
            this.nbtRestoring = false;
        }
    }

    @Override
    protected int getDefaultSkinIndex() {
        return 0;
    }

    @Override
    protected int experienceRewardMin() {
        return 14;
    }

    @Override
    protected int experienceRewardMax() {
        return 20;
    }

    private static final int SPAWN_MIN_DEPTH = 6;
    private static final double SPAWN_SEPARATION = 64.0;

    public static boolean checkColossalSquidSpawnRules(net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.animal.Animal> type, net.minecraft.world.level.ServerLevelAccessor level, net.minecraft.world.entity.MobSpawnType spawnType, net.minecraft.core.BlockPos pos, net.minecraft.util.RandomSource random) {
        if (!isOpenWaterSpawn(level, pos, SPAWN_MIN_DEPTH)) return false;
        if (spawnType != MobSpawnType.NATURAL) return true;
        return level.getEntitiesOfClass(ColossalSquidEntity.class, new AABB(pos).inflate(SPAWN_SEPARATION), squid -> !squid.isTame()).isEmpty();
    }

    @Override
    public int getMaxSpawnClusterSize() {
        return 1;
    }

    @Override
    public boolean checkSpawnRules(net.minecraft.world.level.LevelAccessor level, net.minecraft.world.entity.MobSpawnType spawnType) {
        return true;
    }
}
