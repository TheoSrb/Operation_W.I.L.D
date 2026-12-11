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
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Mth;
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
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.TryFindWaterGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.core.OWTags;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.OWWaterEntity;
import net.tiew.operationWild.entity.attacks.OWAttackIds;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import net.tiew.operationWild.networking.packets.to_client.OWAttackRejectedPacket;
import net.neoforged.neoforge.network.PacketDistributor;
import net.tiew.operationWild.entity.breakout.OWBreakLevel;
import net.tiew.operationWild.entity.config.IOWEntity;
import net.tiew.operationWild.entity.config.IOWRideable;
import net.tiew.operationWild.entity.config.IOWTamable;
import net.tiew.operationWild.entity.config.OWEntityConfig;
import net.tiew.operationWild.entity.goals.NapGoal;
import net.tiew.operationWild.entity.goals.global.OWAttackGoal;
import net.tiew.operationWild.entity.platform.OWPlatformProfile;
import net.tiew.operationWild.entity.variants.WhaleVariant;
import net.tiew.operationWild.item.OWItems;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.List;

public class WhaleEntity extends OWWaterEntity implements IOWEntity, IOWTamable, IOWRideable {
    // ==================================================
    //              CONSTANTES PRINCIPALES
    // ==================================================

    public static final double TAMING_EXPERIENCE = 400.0;
    public static final int MAX_SOMNOLENCE = 8000;
    public static final int SOMNOLENCE_LOSS_INTERVAL = 3;
    public static final int SOMNOLENCE_LOSS_INTERVAL_ASLEEP = 4;
    public static final int FOOD_WANTED_MIN = 16;
    public static final int FOOD_WANTED_MAX = 24;
    public static final int ENTITY_COLOR = 0x495160;
    public static final int DEFAULT_SKIN_INDEX = 1;
    public static final int MAX_PASSENGERS = 5;
    public static final int SPAWN_CHUNK_ONE_IN = 32;

    public static final double BASE_HEALTH = 120.0;
    public static final double BASE_DAMAGE = 10.0;
    public static final double BASE_SPEED = 0.13;

    public static final int BONE_BODY = 0;
    public static final int BONE_HEAD = 1;
    public static final int BONE_TAIL = 2;
    public static final int BONE_TAIL2 = 3;
    public static final int BONE_FLUKE = 4;
    public static final int BONE_COUNT = 5;

    public static final float ALL2_PIVOT_Y = 3f;
    public static final float[][] REST_BONE_BOXES = {
            {-17f, -19f, -23f, 17f, 19f, 23f},
            {-16f, -13f, -69f, 16f, 21f, -23f},
            {-14f, -21f, 23f, 14f, 15f, 59f},
            {-9f, -11f, 59f, 9f, 9f, 87f},
            {-30f, -2.5f, 85f, 30f, 0.5f, 106f}
    };

    private static final float AVERAGE_RENDER_SCALE = 1.3f * 1.3f;
    private static final int PLATFORM_WIDTH = Math.round(48f / 16f * AVERAGE_RENDER_SCALE);
    private static final int PLATFORM_LENGTH = (int) (64f / 16f * AVERAGE_RENDER_SCALE);
    private static final int PLATFORM_HEIGHT = 5;
    private static final int PILOT_COLUMN = PLATFORM_WIDTH / 2;
    public static final OWPlatformProfile PLATFORM_PROFILE = new OWPlatformProfile(PLATFORM_WIDTH, PLATFORM_HEIGHT, PLATFORM_LENGTH,
            0, 0, PLATFORM_WIDTH, PLATFORM_LENGTH,
            41.0 / 16.0, -4.0 / 16.0, 2.0 / 16.0, null, List.of(),
            List.of(new BlockPos(PILOT_COLUMN, 0, PLATFORM_LENGTH - 1), new BlockPos(PILOT_COLUMN, 1, PLATFORM_LENGTH - 1),
                    new BlockPos(PILOT_COLUMN, 0, PLATFORM_LENGTH - 2)),
            null, 0.0);

    private static final float MAX_VITAL_ENERGY = 450f;
    private static final double MODEL_ORIGIN_Y = 1.501;
    private static final double RIDER_SIT_DEPTH = 0.6;
    private static final Vector3f[] SEATS_IN_BODY = {
            new Vector3f(0f, -21f / 16f, -16f / 16f),
            new Vector3f(-8f / 16f, -21f / 16f, 0f),
            new Vector3f(8f / 16f, -21f / 16f, 0f),
            new Vector3f(-8f / 16f, -21f / 16f, 15f / 16f),
            new Vector3f(8f / 16f, -21f / 16f, 15f / 16f)
    };
    private static final float WILD_ROTATION_SPEED = 0.035f;
    private static final float RIDDEN_ROTATION_SPEED = 0.05f;
    private static final float PITCH_MAX_ANGLE = 25f;
    private static final float PLATFORM_PITCH_MAX_ANGLE = 8f;
    private static final float BANK_MAX_ANGLE = 36f;
    private static final float PLATFORM_BANK_MAX_ANGLE = 12f;
    private static final float RIDDEN_BANK_REFERENCE_YAW_RATE = 2.6f;
    private static final float WILD_BANK_REFERENCE_YAW_RATE = 0.9f;
    private static final float VOICE_PITCH = 0.45f;
    private static final int SEDATION_WAKE_TICKS = 80;
    private static final int SIT_TRANSITION_TICKS = 37;
    public static final int NAP_TRANSITION_TICKS = 50;
    private static final float RUN_BLEND_RATE = 0.08f;
    private static final int IDLE_GESTURE_MIN_DELAY = 500;
    private static final int IDLE_GESTURE_MAX_DELAY = 1100;
    private static final int IDLE_GESTURE_TICKS = 140;
    private static final int LIVE_BONE_BOX_TICKS = 2;
    private static final int AIR_LOSS_OUT_OF_WATER = 2;
    private static final int AIR_GAIN_IN_WATER = 4;
    private static final int DRY_OUT_DAMAGE_INTERVAL = 20;
    private static final float DRY_OUT_DAMAGE = 2f;
    private static final int SPAWN_MIN_DEPTH = 10;
    public static final int TAIL_DRIFT_LEVELS = 3;
    private static final float TAIL_DRIFT_HOLD = 1.4f;
    private static final float TAIL_DRIFT_STIFF = 0.2f;
    private static final float TAIL_DRIFT_DAMP = 0.52f;
    private static final float TAIL_DRIFT_MAX_ANGLE = 0.65f;
    private static final float TAIL_DRIFT_MAX_STEP = 0.2f;
    private static final long SPAWN_CHUNK_SALT = 928374615L;

    private static final EntityDataAccessor<Integer> DATA_INITIAL_VARIANT = SynchedEntityData.defineId(WhaleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SIPHON_PHASE = SynchedEntityData.defineId(WhaleEntity.class, EntityDataSerializers.INT);

    public static final int SIPHON_NONE = 0;
    public static final int SIPHON_HOLD = 1;
    public static final int SIPHON_GULP = 2;

    // ==================================================
    //             COMPTEURS ET ANIMATIONS
    // ==================================================

    public final AnimationState idleGestureAnimationState = new AnimationState();
    public final AnimationState feedGestureAnimationState = new AnimationState();
    public final AnimationState napInState = new AnimationState();
    public final AnimationState napOutState = new AnimationState();

    private int idleGestureCooldown = IDLE_GESTURE_MIN_DELAY;
    private int idleGestureTicks = 0;

    // ==================================================
    //                VARIABLES PROPRES
    // ==================================================

    public volatile Matrix4f boneMatrix = null;
    public final float[][] liveBoneBoxes = new float[BONE_COUNT][6];
    public int liveBoneBoxTick = -100;

    private final WhalePart[] parts;
    private float runBlend, runBlendO;
    public final float[][] tailDrift = new float[TAIL_DRIFT_LEVELS][2];
    public final float[][] tailDriftO = new float[TAIL_DRIFT_LEVELS][2];
    private final float[][] tailDriftVelocity = new float[TAIL_DRIFT_LEVELS][2];
    private float tailDriftYawO = Float.NaN;
    private float tailDriftPitchO = 0f;
    private int dryOutTicks = 0;
    private int siphonTicks = 0;
    private int siphonSwallowed = 0;
    private int siphonClientTicks = 0;
    private int siphonClientPhase = SIPHON_NONE;
    private float siphonReleaseOpen = 0f;

    // ==================================================
    //            INTELLIGENCE ARTIFICIELLE
    // ==================================================

    public WhaleEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
        this.moveControl = new OWSwimMoveControl(this);
        this.lookControl = new SmoothSwimmingLookControl(this, 10);
        this.parts = new WhalePart[BONE_COUNT];
        for (int bone = 0; bone < BONE_COUNT; bone++) this.parts[bone] = new WhalePart(this, bone, 2.0f, 2.0f);
        this.setId(ENTITY_COUNTER.getAndAdd(this.parts.length + 1) + 1);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, BASE_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, BASE_SPEED)
                .add(Attributes.FOLLOW_RANGE, 30.0D)
                .add(Attributes.ATTACK_DAMAGE, BASE_DAMAGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ARMOR, 4.0D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();

        this.goalSelector.addGoal(0, new TryFindWaterGoal(this));
        this.goalSelector.addGoal(2, new OWAttackGoal(this, this.getSpeed() * 10f, 30, 6, false));
        this.goalSelector.addGoal(5, new NapGoal(this, 0.6f, 900, true));
        this.goalSelector.addGoal(8, new RandomSwimmingGoal(this, 1.0D, 60));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_INITIAL_VARIANT, -1);
        builder.define(SIPHON_PHASE, SIPHON_NONE);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WaterBoundPathNavigation(this, level);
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
        return 30f;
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
    public boolean usesAggressiveTaming() {
        return true;
    }

    @Override
    public List<EntityType<?>> getValidTamingProjectiles() {
        return List.of(OWEntityRegistry.TRANQUILIZER_ARROW.get(), OWEntityRegistry.TRANQUILIZER_DART.get());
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
    public OWEntityConfig.Archetypes getArchetype() {
        return OWEntityConfig.Archetypes.TANK;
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
    public float vehicleRunSpeedMultiplier() {
        return 2.2f;
    }

    @Override
    public float vehicleWalkSpeedMultiplier() {
        return 1.0f;
    }

    @Override
    public float vehicleComboSpeedMultiplier() {
        return 1.0f;
    }

    @Override
    public float vehicleWaterSpeedDivider() {
        return 0.5f;
    }

    @Override
    public boolean canIncreasesSpeedDuringSprint() {
        return false;
    }

    @Override
    public boolean isChangeSpeedDuringCombo() {
        return false;
    }

    @Override
    public Item acceptSaddle() {
        return OWItems.ORCA_SADDLE.get();
    }

    @Override
    public OWPlatformProfile platformProfile() {
        return PLATFORM_PROFILE;
    }

    @Override
    public float platformRoll(float partialTick) {
        return this.getBankRoll(partialTick);
    }

    @Override
    public int platformBlockLimit() {
        return 70;
    }

    @Override
    public float platformPitch(float partialTick) {
        return this.getRidePitch(partialTick);
    }

    @Override
    public double platformTiltPivotUp() {
        return 21.0 / 16.0;
    }

    @Override
    public float platformCameraRoll(float partialTick) {
        return this.getBankCameraRoll(partialTick) * 0.5f;
    }

    @Override
    public Item acceptPlatform() {
        return OWItems.WHALE_PLATFORM.get();
    }

    @Override
    public ResourceLocation getTamingAdvancement() {
        return OWAdvancements.WHALE_TAMED_ADVANCEMENT;
    }

    @Override
    public float getMaxVitalEnergy() {
        return MAX_VITAL_ENERGY * (1f + this.getLevel() / 100f);
    }

    @Override
    public float getVitalEnergyRecuperation() {
        return 0.8f * (1 + ((float) this.getLevel() / 50));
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
        return false;
    }

    @Override
    public float getRotationSpeed() {
        return this.isVehicle() ? RIDDEN_ROTATION_SPEED : WILD_ROTATION_SPEED;
    }

    @Override
    protected float pitchMaxAngle() {
        return this.hasPlatform() ? PLATFORM_PITCH_MAX_ANGLE : PITCH_MAX_ANGLE;
    }

    @Override
    protected float bankMaxAngle() {
        return this.hasPlatform() ? PLATFORM_BANK_MAX_ANGLE : BANK_MAX_ANGLE;
    }

    @Override
    protected float bankReferenceYawRate(boolean ridden) {
        return ridden ? RIDDEN_BANK_REFERENCE_YAW_RATE : WILD_BANK_REFERENCE_YAW_RATE;
    }

    @Override
    protected int sitTransitionTicks() {
        return SIT_TRANSITION_TICKS;
    }

    @Override
    public Matrix4f riderBoneMatrix() {
        return this.boneMatrix;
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
        return this.isTame() ? 90 : 45;
    }

    @Override
    public float getSwimSpeed() {
        return this.getSpeed() * 10;
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
        return OWEntityRegistry.WHALE.get().create(serverLevel);
    }

    @Override
    public boolean isFood(ItemStack itemStack) {
        return itemStack.is(OWTags.Items.WHALE_FOOD);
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
        if (isNapping() || isSleeping()) return null;
        return this.isInWater() ? SoundEvents.DOLPHIN_AMBIENT_WATER : SoundEvents.DOLPHIN_AMBIENT;
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.DOLPHIN_HURT;
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return SoundEvents.DOLPHIN_DEATH;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 500;
    }

    @Override
    public void playStepSound(BlockPos blockPos, BlockState blockState) {
    }

    @Override
    protected double getBaseRiderYOffset() {
        return (MODEL_ORIGIN_Y - (SEATS_IN_BODY[0].y + ALL2_PIVOT_Y / 16f)) * this.modelRenderScale() - RIDER_SIT_DEPTH;
    }

    // ==================================================
    //             CORPS DU FONCTIONNEMENT
    // ==================================================

    @Override
    public void tick() {
        super.tick();

        // ------------ FONCTIONNEMENT GLOBAL ------------

        float reachScale = this.modelRenderScale();
        createCombo(OWAttacksConstants.Whale.COMBO_TIME_MAX, comboHitTick(), SoundEvents.PLAYER_ATTACK_KNOCKBACK,
                OWAttacksConstants.Whale.COMBO_WIDTH * reachScale, OWAttacksConstants.Whale.COMBO_HEIGHT * reachScale,
                OWAttacksConstants.Whale.COMBO_REACH * reachScale, false,
                this.getComboAttack() == 3 ? OWAttacksConstants.Whale.COMBO_FINISHER_KNOCKBACK : OWAttacksConstants.Whale.COMBO_KNOCKBACK);
        setTamingPercentage(this.foodGiven, this.foodWanted);

        if (this.level().isClientSide()) {
            setupAnimationState();
            runBlendO = runBlend;
            runBlend = Mth.approach(runBlend, this.isRunning() || this.getState() == 2 ? 1f : 0f, RUN_BLEND_RATE);
            tickTailDrift();
            tickSiphonClient();
        } else if (this.level() instanceof ServerLevel serverLevel) {
            tickSiphon(serverLevel);
        }
        if (this.isInResurrection()) this.setSleeping(true);

        // ------------ FONCTIONNEMENT PROPRE ------------

        updateParts();
    }

    private void tickTailDrift() {
        float yaw = this.yBodyRot;
        float pitch = this.getRidePitch(1f);
        float spinYaw = 0f;
        float spinPitch = 0f;
        if (!Float.isNaN(this.tailDriftYawO)) {
            spinYaw = Mth.clamp(Mth.wrapDegrees(yaw - this.tailDriftYawO) * Mth.DEG_TO_RAD, -TAIL_DRIFT_MAX_STEP, TAIL_DRIFT_MAX_STEP);
            spinPitch = Mth.clamp((pitch - this.tailDriftPitchO) * Mth.DEG_TO_RAD, -TAIL_DRIFT_MAX_STEP, TAIL_DRIFT_MAX_STEP);
        }
        this.tailDriftYawO = yaw;
        this.tailDriftPitchO = pitch;

        float parentPitch = 0f;
        float parentYaw = 0f;
        for (int i = 0; i < TAIL_DRIFT_LEVELS; i++) {
            float[] angle = this.tailDrift[i];
            float[] velocity = this.tailDriftVelocity[i];
            this.tailDriftO[i][0] = angle[0];
            this.tailDriftO[i][1] = angle[1];

            angle[0] -= spinPitch * TAIL_DRIFT_HOLD;
            angle[1] -= spinYaw * TAIL_DRIFT_HOLD;
            velocity[0] = velocity[0] * (1f - TAIL_DRIFT_DAMP) + (parentPitch - angle[0]) * TAIL_DRIFT_STIFF;
            velocity[1] = velocity[1] * (1f - TAIL_DRIFT_DAMP) + (parentYaw - angle[1]) * TAIL_DRIFT_STIFF;
            angle[0] = Mth.clamp(angle[0] + velocity[0], -TAIL_DRIFT_MAX_ANGLE, TAIL_DRIFT_MAX_ANGLE);
            angle[1] = Mth.clamp(angle[1] + velocity[1], -TAIL_DRIFT_MAX_ANGLE, TAIL_DRIFT_MAX_ANGLE);
            if (!Float.isFinite(angle[0]) || !Float.isFinite(angle[1]) || !Float.isFinite(velocity[0]) || !Float.isFinite(velocity[1])) {
                angle[0] = angle[1] = velocity[0] = velocity[1] = 0f;
            }

            parentPitch = angle[0];
            parentYaw = angle[1];
        }
    }

    public float tailDriftPitch(int level, float partialTick) {
        return Mth.lerp(partialTick, this.tailDriftO[level][0], this.tailDrift[level][0]);
    }

    public float tailDriftYaw(int level, float partialTick) {
        return Mth.lerp(partialTick, this.tailDriftO[level][1], this.tailDrift[level][1]);
    }

    private int comboHitTick() {
        return switch (this.getComboAttack()) {
            case 2 -> OWAttacksConstants.Whale.COMBO_HIT_TICK_2;
            case 3 -> OWAttacksConstants.Whale.COMBO_HIT_TICK_3;
            default -> OWAttacksConstants.Whale.COMBO_HIT_TICK_1;
        };
    }

    @Override
    public void applyComboModification(int timeToHit) {
        super.applyComboModification(timeToHit);
        if (attackTimer != timeToHit || !(this.level() instanceof ServerLevel level)) return;

        Vec3 mouth = mouthPosition();
        int count = this.getComboAttack() == 3 ? 40 : 20;
        level.sendParticles(ParticleTypes.SPLASH, mouth.x, mouth.y, mouth.z, count, 1.2, 0.6, 1.2, 0.2);
        level.sendParticles(ParticleTypes.BUBBLE, mouth.x, mouth.y, mouth.z, count, 1.0, 0.8, 1.0, 0.1);
    }

    public int getSiphonPhase() {
        return this.entityData.get(SIPHON_PHASE);
    }

    public boolean isSiphonHolding() {
        return getSiphonPhase() == SIPHON_HOLD;
    }

    public boolean isSiphonActive() {
        return getSiphonPhase() != SIPHON_NONE;
    }

    public boolean canSiphon() {
        return !isSiphonActive() && !this.isSitting() && !this.isKnockedOut() && !this.isSleeping() && !this.isAttackLocked();
    }

    public boolean hasSiphonEnergy() {
        return getVitalEnergy() <= getVitalEnergyCapacity() - OWAttacksConstants.Whale.SIPHON_ENERGY;
    }

    public void startSiphon() {
        if (!(this.level() instanceof ServerLevel serverLevel)) return;
        if (!canSiphon() || isSecondaryOnCooldown() || this.isCombo() || !(this.getControllingPassenger() instanceof Player)) {
            rejectSiphon();
            return;
        }
        if (!hasSiphonEnergy()) {
            canShowVitalEnergyLack = true;
            rejectSiphon();
            return;
        }
        setVitalEnergy(getVitalEnergy() + OWAttacksConstants.Whale.SIPHON_ENERGY);
        siphonSwallowed = 0;
        setSiphonPhase(SIPHON_HOLD);
        Vec3 mouth = mouthPosition();
        serverLevel.playSound(null, mouth.x, mouth.y, mouth.z, SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_INSIDE, SoundSource.NEUTRAL, 1.1f, 0.55f);
        serverLevel.playSound(null, mouth.x, mouth.y, mouth.z, SoundEvents.DOLPHIN_AMBIENT_WATER, SoundSource.NEUTRAL, 0.9f, 0.45f);
    }

    public void releaseSiphon() {
        if (!(this.level() instanceof ServerLevel serverLevel) || getSiphonPhase() != SIPHON_HOLD) return;
        setSiphonPhase(SIPHON_GULP);
        Vec3 mouth = mouthPosition();
        serverLevel.playSound(null, mouth.x, mouth.y, mouth.z, SoundEvents.GENERIC_DRINK, SoundSource.NEUTRAL, 1.3f, 0.4f);
        if (siphonSwallowed > 0) startSecondaryCooldown();
        else startSecondaryCooldown(OWAttacksConstants.Whale.SIPHON_EMPTY_COOLDOWN_TICKS);
    }

    private void rejectSiphon() {
        if (this.getControllingPassenger() instanceof ServerPlayer player) {
            PacketDistributor.sendToPlayer(player, new OWAttackRejectedPacket(this.getId(), OWAttackIds.WHALE_SECONDARY));
        }
    }

    private void setSiphonPhase(int phase) {
        siphonTicks = 0;
        this.entityData.set(SIPHON_PHASE, phase);
    }

    private void tickSiphon(ServerLevel level) {
        int phase = getSiphonPhase();
        if (phase == SIPHON_NONE) return;
        siphonTicks++;

        if (!this.isAlive() || this.isKnockedOut() || this.isSleeping()) {
            setSiphonPhase(SIPHON_NONE);
            return;
        }

        if (phase == SIPHON_GULP) {
            if (siphonTicks == 5 && siphonSwallowed > 0) {
                Vec3 mouth = mouthPosition();
                level.playSound(null, mouth.x, mouth.y, mouth.z, SoundEvents.PLAYER_BURP, SoundSource.NEUTRAL, 1.2f, 0.35f);
                level.sendParticles(ParticleTypes.BUBBLE, mouth.x, mouth.y, mouth.z, 18, 0.8, 0.5, 0.8, 0.15);
            }
            if (siphonTicks >= OWAttacksConstants.Whale.SIPHON_GULP_TICKS) setSiphonPhase(SIPHON_NONE);
            return;
        }

        float open = siphonOpen(siphonTicks);
        Vec3 mouth = mouthPosition();
        AABB zone = this.parts[BONE_HEAD].getBoundingBox().inflate(OWAttacksConstants.Whale.SIPHON_RADIUS).minmax(new AABB(mouth, mouth).inflate(OWAttacksConstants.Whale.SIPHON_RADIUS));
        double reach = OWAttacksConstants.Whale.SIPHON_RADIUS + this.parts[BONE_HEAD].getBbWidth() * 0.5;
        for (AbstractFish fish : level.getEntitiesOfClass(AbstractFish.class, zone, f -> f.isAlive() && !f.hasCustomName())) {
            Vec3 center = fish.position().add(0, fish.getBbHeight() * 0.5, 0);
            Vec3 toMouth = mouth.subtract(center);
            double distance = toMouth.length();
            if (distance <= OWAttacksConstants.Whale.SIPHON_SWALLOW_DISTANCE + open * 0.6 && open > 0.3f) {
                swallowFish(level, fish);
                continue;
            }
            Vec3 dir = distance > 1.0E-4 ? toMouth.scale(1.0 / distance) : Vec3.ZERO;
            Vec3 swirl = dir.cross(new Vec3(0, 1, 0));
            double closeness = 1.0 - Mth.clamp(distance / (reach + 2.0), 0.0, 1.0);
            double pull = Mth.lerp(open, OWAttacksConstants.Whale.SIPHON_PULL_MIN, OWAttacksConstants.Whale.SIPHON_PULL_MAX) * (0.6 + 0.8 * closeness);
            fish.setDeltaMovement(fish.getDeltaMovement().scale(0.35).add(dir.scale(pull)).add(swirl.scale(pull * 0.45)));
            fish.hurtMarked = true;
            fish.getNavigation().stop();
        }

        if (siphonTicks % 16 == 1) {
            level.playSound(null, mouth.x, mouth.y, mouth.z, SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_AMBIENT, SoundSource.NEUTRAL, 0.8f, 0.55f + 0.25f * open);
        }

        boolean riderless = !(this.getControllingPassenger() instanceof Player) || this.isSitting();
        if (riderless || siphonTicks >= OWAttacksConstants.Whale.SIPHON_MAX_TICKS) releaseSiphon();
    }

    private void swallowFish(ServerLevel level, AbstractFish fish) {
        Player rider = this.getControllingPassenger() instanceof Player player ? player : null;
        Vec3 at = fish.position();
        if (rider != null) fish.setLastHurtByPlayer(rider);
        fish.invulnerableTime = 0;
        fish.hurt(this.damageSources().mobAttack(this), fish.getMaxHealth() * 10f + 100f);
        if (fish.isAlive()) return;
        siphonSwallowed++;
        level.sendParticles(ParticleTypes.BUBBLE_POP, at.x, at.y + 0.2, at.z, 8, 0.25, 0.25, 0.25, 0.05);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EAT, SoundSource.NEUTRAL, 0.9f, 0.55f + this.random.nextFloat() * 0.15f);
        if (rider == null) return;
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, new AABB(at, at).inflate(1.5), i -> i.getAge() < 2)) {
            item.setPos(rider.getX(), rider.getY() + 0.4, rider.getZ());
            item.setDeltaMovement(Vec3.ZERO);
            item.setNoPickUpDelay();
        }
    }

    private void tickSiphonClient() {
        int phase = getSiphonPhase();
        if (phase != siphonClientPhase) {
            if (phase == SIPHON_GULP) siphonReleaseOpen = siphonClientPhase == SIPHON_HOLD ? siphonOpen(siphonClientTicks) : 1f;
            siphonClientPhase = phase;
            siphonClientTicks = 0;
        } else {
            siphonClientTicks++;
        }
        if (phase != SIPHON_HOLD) return;

        float open = siphonOpen(siphonClientTicks);
        Vec3 mouth = mouthPosition();
        int count = 1 + Math.round(open * 4f);
        for (int i = 0; i < count; i++) {
            double angle = this.tickCount * 0.55 + i * (Math.PI * 2 / count);
            double radius = 1.4 + this.random.nextDouble() * (1.2 + open * 1.4);
            double ox = Math.cos(angle) * radius;
            double oz = Math.sin(angle) * radius;
            double oy = (this.random.nextDouble() - 0.5) * 1.6;
            this.level().addParticle(ParticleTypes.NAUTILUS, mouth.x, mouth.y, mouth.z, ox, oy, oz);
            if (this.isInWater() && this.random.nextFloat() < 0.6f) {
                this.level().addParticle(ParticleTypes.BUBBLE, mouth.x + ox, mouth.y + oy, mouth.z + oz, -ox * 0.12, -oy * 0.12, -oz * 0.12);
            }
        }
    }

    private static float siphonOpen(float ticks) {
        float t = Mth.clamp(ticks / OWAttacksConstants.Whale.SIPHON_OPEN_TICKS, 0f, 1f);
        return t * t * (3f - 2f * t);
    }

    public float getSiphonOpen(float partialTick) {
        int phase = siphonClientPhase;
        if (phase == SIPHON_HOLD) return siphonOpen(siphonClientTicks + partialTick);
        if (phase == SIPHON_GULP) {
            float t = Mth.clamp((siphonClientTicks + partialTick) / OWAttacksConstants.Whale.SIPHON_GULP_TICKS, 0f, 1f);
            float shut = Mth.clamp(t * 2.2f, 0f, 1f);
            return siphonReleaseOpen * (1f - shut) * (1f - shut);
        }
        return 0f;
    }

    public float getSiphonPouch(float partialTick) {
        int phase = siphonClientPhase;
        if (phase == SIPHON_HOLD) return 0.28f * siphonOpen(siphonClientTicks + partialTick);
        if (phase == SIPHON_GULP) {
            float t = Mth.clamp((siphonClientTicks + partialTick) / OWAttacksConstants.Whale.SIPHON_GULP_TICKS, 0f, 1f);
            return (0.28f * siphonReleaseOpen + 0.1f) * Mth.sin((float) Math.PI * Math.min(1f, 0.35f + t * 0.65f));
        }
        return 0f;
    }

    public float getSiphonRemaining(float partialTick) {
        if (siphonClientPhase != SIPHON_HOLD) return 0f;
        return 1f - Mth.clamp((siphonClientTicks + partialTick) / OWAttacksConstants.Whale.SIPHON_MAX_TICKS, 0f, 1f);
    }

    @Override
    public float getRiddenSpeedVehicle(Player player) {
        float speed = super.getRiddenSpeedVehicle(player);
        return isSiphonActive() ? speed * OWAttacksConstants.Whale.SIPHON_SPEED_FACTOR : speed;
    }

    @Override
    protected boolean pausesEnergyRecovery() {
        return super.pausesEnergyRecovery() || isSiphonHolding();
    }

    @Override
    public int getSecondaryCooldownDuration() {
        return OWAttacksConstants.Whale.SIPHON_COOLDOWN_TICKS;
    }

    public Vec3 mouthPosition() {
        double forward = 4.6 * this.modelRenderScale();
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        return new Vec3(this.getX() - Mth.sin(yaw) * forward, this.getY() + 0.8 * this.modelRenderScale(), this.getZ() + Mth.cos(yaw) * forward);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide()) return;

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

    @Override
    public boolean hurt(DamageSource damageSource, float amount) {
        if (!this.isTame() && this.isSitting()) this.setSitting(false);
        return super.hurt(damageSource, amount);
    }

    public boolean hurtPart(WhalePart part, DamageSource source, float amount) {
        Entity attacker = source.getEntity();
        if (attacker == this || (attacker != null && this.hasPassenger(attacker))) return false;
        return this.hurt(source, amount);
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);
        if (!this.level().isClientSide() && this.isSaddled()) {
            this.flushPlatform();
            this.spawnAtLocation(this.hasPlatform() ? this.equippedSaddleStack().copy() : new ItemStack(acceptSaddle()));
        }
    }

    @Override
    public boolean isMultipartEntity() {
        return true;
    }

    @Override
    public PartEntity<?>[] getParts() {
        return this.parts;
    }

    @Override
    public void setId(int id) {
        super.setId(id);
        if (this.parts == null) return;
        for (int i = 0; i < this.parts.length; i++) this.parts[i].setId(id + i + 1);
    }

    private void updateParts() {
        boolean live = this.level().isClientSide() && this.tickCount - this.liveBoneBoxTick <= LIVE_BONE_BOX_TICKS;
        Matrix4f rest = live ? null : restPose();
        for (int bone = 0; bone < BONE_COUNT; bone++) {
            float[] box = live ? this.liveBoneBoxes[bone] : restBoneBox(bone, rest);
            this.parts[bone].fit(modelBoxToWorld(box));
        }
    }

    private Matrix4f restPose() {
        float pitch = this.getRidePitch(1f) * Mth.DEG_TO_RAD;
        float roll = this.getBankRoll(1f) * Mth.DEG_TO_RAD;
        return new Matrix4f().translate(0f, ALL2_PIVOT_Y / 16f, 0f).rotateZYX(roll, 0f, pitch);
    }

    private static float[] restBoneBox(int bone, Matrix4f pose) {
        float[] local = REST_BONE_BOXES[bone];
        float[] box = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
        Vector3f corner = new Vector3f();
        for (int i = 0; i < 8; i++) {
            corner.set(((i & 1) == 0 ? local[0] : local[3]) / 16f, ((i & 2) == 0 ? local[1] : local[4]) / 16f, ((i & 4) == 0 ? local[2] : local[5]) / 16f);
            pose.transformPosition(corner);
            box[0] = Math.min(box[0], corner.x);
            box[1] = Math.min(box[1], corner.y);
            box[2] = Math.min(box[2], corner.z);
            box[3] = Math.max(box[3], corner.x);
            box[4] = Math.max(box[4], corner.y);
            box[5] = Math.max(box[5], corner.z);
        }
        return box;
    }

    private AABB modelBoxToWorld(float[] box) {
        float scale = this.modelRenderScale();
        double yaw = Math.toRadians(this.yBodyRot);
        double cos = Math.cos(yaw);
        double sin = Math.sin(yaw);
        double minX = Double.MAX_VALUE, minY = Double.MAX_VALUE, minZ = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE, maxY = -Double.MAX_VALUE, maxZ = -Double.MAX_VALUE;
        for (int i = 0; i < 8; i++) {
            double x = (i & 1) == 0 ? box[0] : box[3];
            double y = (i & 2) == 0 ? box[1] : box[4];
            double z = (i & 4) == 0 ? box[2] : box[5];
            double worldX = this.getX() + (x * cos + z * sin) * scale;
            double worldY = this.getY() + (MODEL_ORIGIN_Y - y) * scale;
            double worldZ = this.getZ() + (x * sin - z * cos) * scale;
            minX = Math.min(minX, worldX);
            minY = Math.min(minY, worldY);
            minZ = Math.min(minZ, worldZ);
            maxX = Math.max(maxX, worldX);
            maxY = Math.max(maxY, worldY);
            maxZ = Math.max(maxZ, worldZ);
        }
        return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().size() < (this.hasPlatform() ? 1 : MAX_PASSENGERS);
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

        int index = Mth.clamp(this.getPassengers().indexOf(passenger), 0, SEATS_IN_BODY.length - 1);
        Matrix4f bones = this.boneMatrix;
        Vector3f seat = new Vector3f(SEATS_IN_BODY[index]);
        if (bones != null) bones.transformPosition(seat);
        else seat.add(0f, ALL2_PIVOT_Y / 16f, 0f);

        float scale = this.modelRenderScale();
        double yaw = Math.toRadians(this.yBodyRot);
        double cos = Math.cos(yaw);
        double sin = Math.sin(yaw);
        double worldX = (seat.x * cos + seat.z * sin) * scale;
        double worldZ = (seat.x * sin - seat.z * cos) * scale;
        double worldY = (MODEL_ORIGIN_Y - seat.y) * scale - RIDER_SIT_DEPTH;

        passenger.fallDistance = 0f;
        function.accept(passenger, this.getX() + worldX, this.getY() + worldY, this.getZ() + worldZ);
        if (index == 0 && passenger instanceof LivingEntity living) living.yBodyRot = this.yBodyRot;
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

            this.setVariant(WhaleVariant.DEFAULT);
            this.setInitialVariant(this.getVariant());
        }
        this.foodWanted = FOOD_WANTED_MIN + this.random.nextInt(FOOD_WANTED_MAX - FOOD_WANTED_MIN + 1);
        return data;
    }

    public static boolean checkWhaleSpawnRules(EntityType<? extends Animal> type, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        ChunkPos chunk = new ChunkPos(pos);
        if (WorldgenRandom.seedSlimeChunk(chunk.x, chunk.z, level.getLevel().getSeed(), SPAWN_CHUNK_SALT).nextInt(SPAWN_CHUNK_ONE_IN) != 0) {
            return false;
        }
        for (int depth = 0; depth <= SPAWN_MIN_DEPTH; depth++) {
            if (!level.getFluidState(pos.above(depth)).is(FluidTags.WATER)) return false;
        }
        return true;
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, MobSpawnType spawnType) {
        return true;
    }

    // ==================================================
    //                    ANIMATIONS
    // ==================================================

    private void setupAnimationState() {
        createIdleAnimation(true);
        createSitAnimation(true);

        boolean napPose = this.isNapping() || (this.isSleeping() && !this.hasSedationAnimations());
        createTransitionAnimation("whaleNapIn", napInState, napPose, NAP_TRANSITION_TICKS);
        createTransitionAnimation("whaleNapOut", napOutState, !napPose, NAP_TRANSITION_TICKS);

        handleIdleGestures();
        setupComboAnimations();
    }

    private void handleIdleGestures() {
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
        if (this.random.nextBoolean()) this.idleGestureAnimationState.start(this.tickCount);
        else this.feedGestureAnimationState.start(this.tickCount);
        idleGestureTicks = IDLE_GESTURE_TICKS;
    }

    private void stopIdleGestures() {
        this.idleGestureAnimationState.stop();
        this.feedGestureAnimationState.stop();
    }

    public boolean canPlayIdleGesture() {
        return this.getTarget() == null && !this.isNapping() && !this.isSitting() && !this.isMoving()
                && !this.isVehicle() && !this.isCombo() && !isKnockedOut();
    }

    private void setupComboAnimations() {
        setupComboAnimation(1, attack1Combo, attack1ComboTimer, (int) (51 / comboSpeedMultiplier));
        setupComboAnimation(2, attack2Combo, attack2ComboTimer, (int) (46 / comboSpeedMultiplier));
        setupComboAnimation(3, attack3Combo, attack3ComboTimer, (int) (42 / comboSpeedMultiplier));
    }

    private void setupComboAnimation(int comboNumber, AnimationState animationState, int timer, int maxTimer) {
        timer = tickComboAnimation(comboNumber, animationState, timer, maxTimer, this.isCombo(comboNumber));

        switch (comboNumber) {
            case 1: attack1ComboTimer = timer; break;
            case 2: attack2ComboTimer = timer; break;
            case 3: attack3ComboTimer = timer; break;
        }
    }

    public float runBlend(float partialTick) { return Mth.lerp(partialTick, runBlendO, runBlend); }

    // ==================================================
    //                    ACCESSEURS
    // ==================================================

    @Override
    public void setVariant(OWEntity entity, int variant) {
        if (entity instanceof WhaleEntity whale) {
            whale.setVariant(WhaleVariant.byId(variant));
            whale.setInitialVariant(WhaleVariant.byId(variant));
        }
    }

    public WhaleVariant getVariant() {
        return WhaleVariant.byId(this.getTypeVariant() & 255);
    }

    public void setVariant(WhaleVariant variant) {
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

    public WhaleVariant getInitialVariant() {
        return WhaleVariant.byId(this.entityData.get(DATA_INITIAL_VARIANT));
    }

    public void setInitialVariant(WhaleVariant variant) {
        this.entityData.set(DATA_INITIAL_VARIANT, variant.getId());
    }

    public WhalePart getPart(int bone) { return this.parts[bone]; }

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

    @Override
    protected int experienceRewardMin() {
        return 6;
    }

    @Override
    protected int experienceRewardMax() {
        return 12;
    }
}
