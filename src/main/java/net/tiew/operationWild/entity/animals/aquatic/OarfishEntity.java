package net.tiew.operationWild.entity.animals.aquatic;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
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
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.neoforged.neoforge.network.PacketDistributor;
import net.tiew.operationWild.entity.attacks.OWAttackIds;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import net.tiew.operationWild.networking.packets.to_client.OWAttackRejectedPacket;
import net.neoforged.neoforge.entity.PartEntity;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.core.OWTags;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.OWWaterEntity;
import net.tiew.operationWild.entity.breakout.OWBreakLevel;
import net.tiew.operationWild.entity.config.IOWEntity;
import net.tiew.operationWild.entity.config.IOWRideable;
import net.tiew.operationWild.entity.config.IOWTamable;
import net.tiew.operationWild.entity.config.OWEntityConfig;
import net.tiew.operationWild.entity.goals.global.OWRoamSwimGoal;
import net.tiew.operationWild.entity.taming.OWSedationAnimState;
import net.tiew.operationWild.entity.variants.OarfishVariant;
import net.tiew.operationWild.item.OWItems;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.tiew.operationWild.entity.skin.OWSkinFx;

public class OarfishEntity extends OWWaterEntity implements IOWEntity, IOWTamable, IOWRideable {
    // ==================================================
    //              CONSTANTES PRINCIPALES
    // ==================================================

    public static final double TAMING_EXPERIENCE = 110.0;
    public static final int MAX_SOMNOLENCE = 4000;
    public static final int SOMNOLENCE_LOSS_INTERVAL = 2;
    public static final int SOMNOLENCE_LOSS_INTERVAL_ASLEEP = 4;
    public static final int FOOD_WANTED_MIN = 8;
    public static final int FOOD_WANTED_MAX = 12;
    public static final int ENTITY_COLOR = 0x7F869F;
    public static final int DEFAULT_SKIN_INDEX = 1;
    public static final int ULTIMATE_KILLS_REQUIRED = 5;

    public static final double BASE_HEALTH = 28.0;
    public static final double BASE_DAMAGE = 4.0;
    public static final double BASE_SPEED = 0.18;

    public static final int SEGMENT_COUNT = 6;
    public static final int[] PART_SEGMENTS = {0, 1, 1, 2, 2, 3, 3, 4, 4, 5, 5, 5};
    public static final float[][] PART_BOXES = {
            {-4f, -7f, -15f, 4f, 6f, 0f},
            {-3.5f, -7.5f, 0f, 3.5f, 6f, 10f},
            {-3.5f, -7.5f, 10f, 3.5f, 6f, 20f},
            {-3f, -7f, 0f, 3f, 5.5f, 10f},
            {-3f, -7f, 10f, 3f, 5.5f, 20f},
            {-3f, -6.5f, 0f, 3f, 5f, 10f},
            {-3f, -6.5f, 10f, 3f, 5f, 20f},
            {-2.5f, -5f, 0f, 2.5f, 4.5f, 9f},
            {-2.5f, -5f, 9f, 2.5f, 4.5f, 18f},
            {-2.5f, -4f, 0f, 2.5f, 3.5f, 7f},
            {-2.5f, -4f, 7f, 2.5f, 3.5f, 14f},
            {-2f, -2f, 14f, 2f, 2.5f, 24f}
    };
    public static final int BONE_COUNT = PART_BOXES.length;

    public static final float ALL2_PIVOT_Y = 11f;
    public static final float ALL2_PIVOT_Z = 40f;
    public static final float HEAD_PIVOT_Z = -52f;
    private static final float[][] REST_SEGMENT_PIVOTS = {
            {0f, 0f, -52f},
            {0f, 0f, -32f},
            {0f, -0.5f, -12f},
            {0f, -1f, 8f},
            {0f, -1.5f, 28f},
            {0f, -1.5f, 46f}
    };

    private static final float MAX_VITAL_ENERGY = 300f;
    private static final double MODEL_ORIGIN_Y = 1.501;
    private static final double RIDER_SIT_DEPTH = 0.55;
    private static final Vector3f SEAT_IN_BODY = new Vector3f(0f, -12f / 16f, 14f / 16f);
    private static final Vector3f REST_SEAT = new Vector3f(0f, (ALL2_PIVOT_Y - 12f) / 16f, (ALL2_PIVOT_Z + HEAD_PIVOT_Z + 14f) / 16f);
    private static final float RIDDEN_ROTATION_SPEED = 0.08f;
    private static final float WILD_ROTATION_SPEED = 0.06f;
    private static final float PITCH_MAX_ANGLE = 45f;
    private static final float BANK_MAX_ANGLE = 35f;
    private static final float WILD_BANK_REFERENCE_YAW_RATE = 1.6f;
    private static final float LAND_SPEED_FACTOR = 0.12f;
    private static final int SEDATION_WAKE_TICKS = 50;
    private static final int SIT_TRANSITION_TICKS = 20;
    private static final int LIVE_BONE_BOX_TICKS = 2;
    private static final int AIR_LOSS_OUT_OF_WATER = 2;
    private static final int AIR_GAIN_IN_WATER = 6;
    private static final int DRY_OUT_DAMAGE_INTERVAL = 20;
    private static final float DRY_OUT_DAMAGE = 1f;
    private static final double WILD_CRUISE_SPEED = 0.09;
    private static final double WILD_RUN_SPEED = 0.15;
    private static final double WILD_MAX_SPEED = 0.3;
    private static final float RUN_BLEND_RATE = 0.1f;
    private static final float VOICE_PITCH = 0.6f;
    private static final int PEARL_CHANCE = 25;
    public static final int TAIL_DRIFT_LEVELS = 6;
    private static final float TAIL_DRIFT_HOLD = 1.7f;
    private static final float TAIL_DRIFT_STIFF = 0.17f;
    private static final float TAIL_DRIFT_DAMP = 0.42f;
    private static final float TAIL_DRIFT_MAX_ANGLE = 1.1f;
    private static final float TAIL_DRIFT_MAX_STEP = 0.22f;

    private static final EntityDataAccessor<Integer> DATA_INITIAL_VARIANT = SynchedEntityData.defineId(OarfishEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ULTIMATE_KILL_COUNT = SynchedEntityData.defineId(OarfishEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> COIL_TARGET = SynchedEntityData.defineId(OarfishEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> COIL_PHASE = SynchedEntityData.defineId(OarfishEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> COIL_COOLDOWN = SynchedEntityData.defineId(OarfishEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> COIL_YAW = SynchedEntityData.defineId(OarfishEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> TSUNAMI_TICKS = SynchedEntityData.defineId(OarfishEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TSUNAMI_COOLDOWN = SynchedEntityData.defineId(OarfishEntity.class, EntityDataSerializers.INT);

    public static final int COIL_NONE = 0;
    public static final int COIL_APPROACH = 1;
    public static final int COIL_WRAPPED = 2;
    public static final int COIL_RELEASE = 3;
    private static final double COIL_MAX_WIDTH = 1.6;
    private static final int COIL_DRY_GRACE_TICKS = 40;
    private int coilDryTicks;
    private static final double COIL_MAX_HEIGHT = 2.6;
    private static final Map<LivingEntity, OarfishEntity> GUARDIANS = new WeakHashMap<>();

    // ==================================================
    //                VARIABLES PROPRES
    // ==================================================

    public volatile Matrix4f boneMatrix = null;
    public final float[][] liveBoneBoxes = new float[BONE_COUNT][6];
    public int liveBoneBoxTick = -100;

    private final OarfishPart[] parts;
    private float runBlend, runBlendO;
    public final float[][] tailDrift = new float[TAIL_DRIFT_LEVELS][2];
    public final float[][] tailDriftO = new float[TAIL_DRIFT_LEVELS][2];
    private final float[][] tailDriftVelocity = new float[TAIL_DRIFT_LEVELS][2];
    private float tailDriftYawO = Float.NaN;
    private float tailDriftPitchO = 0f;
    private boolean sedatedOnLand = false;
    private int dryOutTicks = 0;

    public final AnimationState coilAnimationState = new AnimationState();
    public final AnimationState coilSqueezeAnimationState = new AnimationState();
    public final AnimationState tsunamiAnimationState = new AnimationState();
    private int coilPhaseSeen = COIL_NONE;
    private int coilPhaseTicks = 0;
    private float coilBlend, coilBlendO;
    private boolean tsunamiWasActive = false;

    // ==================================================
    //            INTELLIGENCE ARTIFICIELLE
    // ==================================================

    public OarfishEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
        this.moveControl = new OWSwimMoveControl(this);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
        this.lookControl = new SmoothSwimmingLookControl(this, 10);
        this.parts = new OarfishPart[BONE_COUNT];
        for (int bone = 0; bone < BONE_COUNT; bone++) this.parts[bone] = new OarfishPart(this, bone, 0.5f, 0.8f);
        this.setId(ENTITY_COUNTER.getAndAdd(this.parts.length + 1) + 1);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, BASE_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, BASE_SPEED)
                .add(Attributes.FOLLOW_RANGE, 30.0D)
                .add(Attributes.ATTACK_DAMAGE, BASE_DAMAGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.25D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();

        this.goalSelector.addGoal(0, new TryFindWaterGoal(this));
        this.goalSelector.addGoal(8, new OWRoamSwimGoal(this, 1.0D, 10, 14, 6));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_INITIAL_VARIANT, -1);
        builder.define(ULTIMATE_KILL_COUNT, 0);
        builder.define(COIL_TARGET, -1);
        builder.define(COIL_PHASE, COIL_NONE);
        builder.define(COIL_COOLDOWN, 0);
        builder.define(COIL_YAW, 0f);
        builder.define(TSUNAMI_TICKS, 0);
        builder.define(TSUNAMI_COOLDOWN, 0);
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
        return 10f;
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
        return this.getSwimSpeed();
    }

    @Override
    public int blockBreakLevel() {
        return OWBreakLevel.NONE;
    }

    @Override
    public int asleepSomnolenceLossInterval() {
        return SOMNOLENCE_LOSS_INTERVAL_ASLEEP;
    }

    @Override
    public OWEntityConfig.Archetypes getArchetype() {
        return OWEntityConfig.Archetypes.HEALER;
    }

    @Override
    public OWEntityConfig.Diet getDiet() {
        return OWEntityConfig.Diet.CARNIVOROUS;
    }

    @Override
    public OWEntityConfig.Temperament getTemperament() {
        return OWEntityConfig.Temperament.PASSIVE;
    }

    @Override
    public float vehicleRunSpeedMultiplier() {
        return 2.3f;
    }

    @Override
    public float vehicleWalkSpeedMultiplier() {
        return 1.6f;
    }

    @Override
    public float vehicleComboSpeedMultiplier() {
        return 1.0f;
    }

    @Override
    public float vehicleWaterSpeedDivider() {
        return 0.6f;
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
    protected float runningEnergyCost() {
        return 0.4f;
    }

    @Override
    public Item acceptSaddle() {
        return OWItems.OARFISH_SADDLE.get();
    }

    @Override
    public ResourceLocation getTamingAdvancement() {
        return OWAdvancements.OARFISH_TAMED_ADVANCEMENT;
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
    protected boolean canLean() {
        return super.canLean() && !this.isKnockedOut();
    }

    @Override
    protected float pitchMaxAngle() {
        return PITCH_MAX_ANGLE;
    }

    @Override
    protected float bankMaxAngle() {
        return BANK_MAX_ANGLE;
    }

    @Override
    protected float bankReferenceYawRate(boolean ridden) {
        return ridden ? super.bankReferenceYawRate(true) : WILD_BANK_REFERENCE_YAW_RATE;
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
        return this.isTame() ? 75 : 60;
    }

    @Override
    protected double wildCruiseSpeed() {
        return this.isRunning() ? WILD_RUN_SPEED : WILD_CRUISE_SPEED;
    }

    @Override
    protected double wildMaxSpeed() {
        return WILD_MAX_SPEED;
    }

    @Override
    public float getSwimSpeed() {
        return this.getSpeed() * 10;
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
        return OWEntityRegistry.OARFISH.get().create(serverLevel);
    }

    @Override
    public boolean isFood(ItemStack itemStack) {
        return itemStack.is(OWTags.Items.OARFISH_FOOD);
    }

    @Override
    public Item favoriteFoodTier2() {
        return Items.TROPICAL_FISH;
    }

    @Override
    public Item favoriteFoodTier3() {
        return Items.SALMON;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.SALMON_HURT;
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return SoundEvents.SALMON_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * VOICE_PITCH;
    }

    @Override
    public void playStepSound(BlockPos blockPos, BlockState blockState) {
    }

    @Override
    protected double getBaseRiderYOffset() {
        return (MODEL_ORIGIN_Y - REST_SEAT.y) * this.modelRenderScale() - RIDER_SIT_DEPTH;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().isEmpty();
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    // ==================================================
    //             CORPS DU FONCTIONNEMENT
    // ==================================================

    @Override
    public void tick() {
        super.tick();

        // ------------ FONCTIONNEMENT GLOBAL ------------

        boolean finisher = this.getComboAttack() == 3;
        createCombo(OWAttacksConstants.Oarfish.COMBO_TIME_MAX, OWAttacksConstants.Oarfish.COMBO_TIME_TO_HIT, SoundEvents.TRIDENT_HIT,
                OWAttacksConstants.Oarfish.COMBO_WIDTH, OWAttacksConstants.Oarfish.COMBO_HEIGHT, OWAttacksConstants.Oarfish.COMBO_REACH, false,
                finisher ? OWAttacksConstants.Oarfish.COMBO_FINISHER_KNOCKBACK : OWAttacksConstants.Oarfish.COMBO_KNOCKBACK);
        setTamingPercentage(this.foodGiven, this.foodWanted);
        if (this.isInResurrection()) this.setSleeping(true);

        // ------------ FONCTIONNEMENT PROPRE ------------

        int coilPhase = getCoilPhase();
        if (coilPhase != this.coilPhaseSeen) {
            this.coilPhaseSeen = coilPhase;
            this.coilPhaseTicks = 0;
        } else {
            this.coilPhaseTicks++;
        }

        if (this.level() instanceof ServerLevel serverLevel) {
            tickCoil(serverLevel);
            tickTsunami(serverLevel);
        } else {
            coilBlendO = coilBlend;
            if (coilPhase == COIL_WRAPPED) coilBlend = 1f;
            else coilBlend = Math.max(0f, coilBlend - 1f / OWAttacksConstants.Oarfish.COIL_RELEASE_TICKS);
        }

        if (this.level().isClientSide()) {
            runBlendO = runBlend;
            runBlend = Mth.approach(runBlend, this.isRunning() || this.getState() == 2 ? 1f : 0f, RUN_BLEND_RATE);
            if (this.sedationAnim.phase() == OWSedationAnimState.Phase.NONE) this.sedatedOnLand = !this.isInWater();
            tickTailDrift();
            setupAnimationState();
        }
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

    @Override
    public boolean canStartCombo() {
        return !isStranded() && !isCoiling() && !isTsunamiActive() && !isKnockedOut();
    }

    @Override
    protected boolean ownsRiddenMotion() {
        int phase = getCoilPhase();
        return phase == COIL_APPROACH || phase == COIL_WRAPPED || isTsunamiActive();
    }

    @Override
    protected void afterRiddenTick(Player player, float yawOBefore, float yawBefore, float bodyBefore) {
        super.afterRiddenTick(player, yawOBefore, yawBefore, bodyBefore);
        if (!this.isControlledByLocalInstance()) return;
        if (isTsunamiActive()) {
            holdTsunamiCast(player);
            return;
        }
        int phase = getCoilPhase();
        LivingEntity target = getCoilTarget();
        if (target == null || (phase != COIL_APPROACH && phase != COIL_WRAPPED)) return;

        float yaw;
        if (phase == COIL_APPROACH) {
            Vec3 to = target.position().subtract(this.position());
            float wanted = (float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90f;
            yaw = Mth.approachDegrees(this.getYRot(), wanted, 14f);
            Vec3 delta = coilAnchor(target, yaw).subtract(this.position());
            double distance = delta.length();
            double speed = Math.min(distance, OWAttacksConstants.Oarfish.COIL_APPROACH_SPEED);
            this.setDeltaMovement(distance < 1.0E-4 ? Vec3.ZERO : delta.scale(speed / distance));
        } else {
            yaw = coilYawAt(this.coilPhaseTicks);
            this.setDeltaMovement(coilAnchor(target, yaw).subtract(this.position()).scale(OWAttacksConstants.Oarfish.COIL_FOLLOW_RESPONSE));
        }
        this.setYRot(yaw);
        this.yBodyRot = yaw;
        this.yHeadRot = yaw;
    }

    @Override
    public boolean isPushable() {
        return !isCoiling() && super.isPushable();
    }

    @Override
    protected void doPush(Entity entity) {
        if (isCoiling() && entity == getCoilTarget()) return;
        super.doPush(entity);
    }

    @Override
    public void setCombo(boolean isCombo, int numberOfAttacks) {
        if (isCombo && !canStartCombo()) return;
        super.setCombo(isCombo, numberOfAttacks);
    }

    @Override
    public float getRiddenSpeedVehicle(Player player) {
        float speed = super.getRiddenSpeedVehicle(player);
        return isStranded() ? speed * LAND_SPEED_FACTOR : speed;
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

    public boolean hurtPart(OarfishPart part, DamageSource source, float amount) {
        Entity attacker = source.getEntity();
        if (attacker == this || (attacker != null && this.hasPassenger(attacker))) return false;
        if (attacker != null && isCoiling() && attacker == getCoilTarget()) return false;
        return this.hurt(source, amount);
    }

    @Override
    public boolean killedEntity(ServerLevel level, LivingEntity target) {
        int kills = getUltimateKillCount();
        if (kills < ULTIMATE_KILLS_REQUIRED) setUltimateKillCount(kills + 1);
        return super.killedEntity(level, target);
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);
        if (!this.level().isClientSide() && this.isSaddled()) this.spawnAtLocation(acceptSaddle());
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
        return new Matrix4f().translate(0f, ALL2_PIVOT_Y / 16f, ALL2_PIVOT_Z / 16f).rotateZYX(roll, 0f, pitch);
    }

    private static float[] restBoneBox(int bone, Matrix4f pose) {
        float[] local = PART_BOXES[bone];
        float[] pivot = REST_SEGMENT_PIVOTS[PART_SEGMENTS[bone]];
        float[] box = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
        Vector3f corner = new Vector3f();
        for (int i = 0; i < 8; i++) {
            corner.set((((i & 1) == 0 ? local[0] : local[3]) + pivot[0]) / 16f, (((i & 2) == 0 ? local[1] : local[4]) + pivot[1]) / 16f,
                    (((i & 4) == 0 ? local[2] : local[5]) + pivot[2]) / 16f);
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
    protected void positionRider(Entity passenger, MoveFunction function) {
        if (!this.hasPassenger(passenger) || this.touchingUnloadedChunk()) return;

        Matrix4f bones = this.boneMatrix;
        Vector3f seat = new Vector3f(SEAT_IN_BODY);
        if (bones != null) bones.transformPosition(seat);
        else seat.set(REST_SEAT);

        float scale = this.modelRenderScale();
        double yaw = Math.toRadians(this.yBodyRot);
        double cos = Math.cos(yaw);
        double sin = Math.sin(yaw);
        double worldX = (seat.x * cos + seat.z * sin) * scale;
        double worldZ = (seat.x * sin - seat.z * cos) * scale;
        double worldY = (MODEL_ORIGIN_Y - seat.y) * scale - RIDER_SIT_DEPTH;

        passenger.fallDistance = 0f;
        function.accept(passenger, this.getX() + worldX, this.getY() + worldY, this.getZ() + worldZ);
        if (passenger instanceof LivingEntity living) living.yBodyRot = this.yBodyRot;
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

            this.setVariant(this.random.nextInt(100) < PEARL_CHANCE ? OarfishVariant.PEARL : OarfishVariant.DEFAULT);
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
        setupComboAnimations();

        int phase = getCoilPhase();
        if (phase == COIL_WRAPPED) {
            this.coilAnimationState.startIfStopped(this.tickCount);
            this.coilSqueezeAnimationState.startIfStopped(this.tickCount);
        } else if (coilBlend <= 0f) {
            this.coilAnimationState.stop();
            this.coilSqueezeAnimationState.stop();
        }

        boolean tsunami = isTsunamiActive();
        if (tsunami && !this.tsunamiWasActive) this.tsunamiAnimationState.start(this.tickCount);
        else if (!tsunami) this.tsunamiAnimationState.stop();
        this.tsunamiWasActive = tsunami;
    }

    private void setupComboAnimations() {
        setupComboAnimation(1, attack1Combo, attack1ComboTimer, OWAttacksConstants.Oarfish.COMBO_STRIKE_TICKS);
        setupComboAnimation(2, attack2Combo, attack2ComboTimer, OWAttacksConstants.Oarfish.COMBO_STRIKE_TICKS);
        setupComboAnimation(3, attack3Combo, attack3ComboTimer, OWAttacksConstants.Oarfish.COMBO_FINISHER_TICKS);
    }

    private void setupComboAnimation(int comboNumber, AnimationState animationState, int timer, int maxTimer) {
        timer = tickComboAnimation(comboNumber, animationState, timer, maxTimer, this.isCombo(comboNumber));
        switch (comboNumber) {
            case 1: attack1ComboTimer = timer; break;
            case 2: attack2ComboTimer = timer; break;
            case 3: attack3ComboTimer = timer; break;
        }
    }

    public float coilBlend(float partialTick) { return Mth.lerp(partialTick, coilBlendO, coilBlend); }

    public int getCoilPhase() { return this.entityData.get(COIL_PHASE); }

    public boolean isCoiling() { return getCoilPhase() != COIL_NONE; }

    public int getCoilCooldown() { return this.entityData.get(COIL_COOLDOWN); }

    public int getCoilPhaseTicks() { return this.coilPhaseTicks; }

    public int getCoilTargetId() { return this.entityData.get(COIL_TARGET); }

    public @Nullable LivingEntity getCoilTarget() {
        int id = getCoilTargetId();
        if (id < 0) return null;
        return this.level().getEntity(id) instanceof LivingEntity living && living.isAlive() ? living : null;
    }

    public boolean isCoilGuarding(LivingEntity living) {
        return getCoilPhase() == COIL_WRAPPED && living != null && living.getId() == getCoilTargetId();
    }

    public float coilHoldProgress() {
        int phase = getCoilPhase();
        if (phase == COIL_APPROACH) return 1f;
        if (phase != COIL_WRAPPED) return 0f;
        return 1f - Mth.clamp((float) this.coilPhaseTicks / (OWAttacksConstants.Oarfish.COIL_WRAP_TICKS + OWAttacksConstants.Oarfish.COIL_HOLD_TICKS), 0f, 1f);
    }

    public boolean canCoil() {
        return !isCoiling() && !isTsunamiActive() && getCoilCooldown() <= 0 && !isKnockedOut() && !this.isSitting()
                && this.isInWater() && !isStranded();
    }

    public boolean isCoilCandidate(@Nullable Entity entity) {
        if (!(entity instanceof LivingEntity living) || living == this || !living.isAlive()) return false;
        if (living instanceof Player player && player.isSpectator()) return false;
        if (this.isAlliedTo(living)) return true;
        java.util.UUID owner = this.getOwnerUUID();
        if (owner == null) return false;
        if (living instanceof Player player && owner.equals(player.getUUID())) return true;
        if (living instanceof OWEntity other && owner.equals(other.getOwnerUUID())) return true;
        if (!this.level().isClientSide()) return shareTribe(this, living);
        net.tiew.operationWild.team.OWTeam tribe = net.tiew.operationWild.client.OWClientTribeData.get();
        if (tribe == null || !tribe.isMember(owner)) return false;
        if (living instanceof Player player) return tribe.isMember(player.getUUID());
        return living instanceof OWEntity other && other.getOwnerUUID() != null && tribe.isMember(other.getOwnerUUID());
    }

    private boolean isCoilWet(LivingEntity target) {
        if (target.isInWaterOrBubble()) return true;
        BlockPos below = BlockPos.containing(target.getX(), target.getY() - 0.4, target.getZ());
        return target.level().getFluidState(below).is(FluidTags.WATER);
    }

    public @Nullable String coilBlockReason(LivingEntity target) {
        if (target.getBbWidth() > COIL_MAX_WIDTH || target.getBbHeight() > COIL_MAX_HEIGHT) return "ow.attacks.oarfish.coil.too_big";
        if (!isCoilWet(target)) return "ow.attacks.oarfish.coil.dry";
        return null;
    }

    public @Nullable LivingEntity pickCoilTarget(LivingEntity aimer) {
        double range = OWAttacksConstants.Oarfish.COIL_RANGE;
        double tolerance = OWAttacksConstants.Oarfish.COIL_AIM_TOLERANCE;
        Vec3 eye = aimer.getEyePosition();
        Vec3 look = aimer.getLookAngle().normalize();
        LivingEntity best = null;
        double bestScore = Double.MAX_VALUE;
        for (LivingEntity candidate : this.level().getEntitiesOfClass(LivingEntity.class, aimer.getBoundingBox().inflate(range))) {
            if (candidate == aimer || candidate.getVehicle() != null || this.hasPassenger(candidate) || !isCoilCandidate(candidate)) continue;
            Vec3 center = candidate.position().add(0, candidate.getBbHeight() * 0.5, 0);
            Vec3 delta = center.subtract(eye);
            double along = delta.dot(look);
            if (along < OWAttacksConstants.Oarfish.COIL_MIN_AIM_DISTANCE || along > range) continue;
            double offset = delta.subtract(look.scale(along)).length() - candidate.getBbWidth() * 0.5;
            if (offset > tolerance) continue;
            double score = offset * 4 + along * 0.05;
            if (score < bestScore) {
                bestScore = score;
                best = candidate;
            }
        }
        return best;
    }

    public void requestCoil(int targetId) {
        if (this.level().isClientSide()) return;
        if (isCoiling()) {
            releaseCoil();
            return;
        }
        Entity picked = this.level().getEntity(targetId);
        if (!(this.getControllingPassenger() instanceof Player) || !(picked instanceof LivingEntity target) || !isCoilCandidate(target)
                || target.getVehicle() != null || this.hasPassenger(target) || coilBlockReason(target) != null
                || this.distanceTo(target) > OWAttacksConstants.Oarfish.COIL_RANGE + 4.0 || !canCoil()) {
            rejectAttack(OWAttackIds.OARFISH_SECONDARY);
            return;
        }
        float cost = OWAttacksConstants.Oarfish.COIL_ENERGY;
        if (getVitalEnergy() > getVitalEnergyCapacity() - cost) {
            canShowVitalEnergyLack = true;
            rejectAttack(OWAttackIds.OARFISH_SECONDARY);
            return;
        }
        setVitalEnergy(getVitalEnergy() + cost);
        if (this.isCombo()) {
            resetCombo(0);
            actualAttackNumber = 0;
        }
        this.entityData.set(COIL_TARGET, target.getId());
        this.entityData.set(COIL_PHASE, COIL_APPROACH);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.DOLPHIN_PLAY, SoundSource.NEUTRAL, 1.0f, 0.6f);
    }

    public void releaseCoil() {
        int phase = getCoilPhase();
        LivingEntity target = getCoilTarget();
        if (target != null && GUARDIANS.get(target) == this) GUARDIANS.remove(target);
        if (phase == COIL_APPROACH) {
            this.entityData.set(COIL_PHASE, COIL_NONE);
            this.entityData.set(COIL_TARGET, -1);
            this.entityData.set(COIL_COOLDOWN, OWAttacksConstants.Oarfish.COIL_COOLDOWN_TICKS / 4);
        } else if (phase == COIL_WRAPPED) {
            this.entityData.set(COIL_PHASE, COIL_RELEASE);
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.AMBIENT_UNDERWATER_EXIT, SoundSource.NEUTRAL, 0.8f, 1.2f);
        }
    }

    public Vec3 coilAnchor(LivingEntity target, float yaw) {
        Vec3 center = target.position().add(0, target.getBbHeight() * 0.5, 0);
        float scale = this.modelRenderScale();
        double radians = Math.toRadians(yaw);
        double cos = Math.cos(radians);
        double sin = Math.sin(radians);
        double x = OWAttacksConstants.Oarfish.COIL_CENTER_X / 16.0;
        double y = OWAttacksConstants.Oarfish.COIL_CENTER_Y / 16.0;
        double z = OWAttacksConstants.Oarfish.COIL_CENTER_Z / 16.0;
        return center.subtract((x * cos + z * sin) * scale, (MODEL_ORIGIN_Y - y) * scale, (x * sin - z * cos) * scale);
    }

    private float coilYawAt(int ticks) {
        return Mth.wrapDegrees(this.entityData.get(COIL_YAW) + ticks * OWAttacksConstants.Oarfish.COIL_ORBIT_DEGREES_PER_TICK);
    }

    private void tickCoil(ServerLevel level) {
        int phase = getCoilPhase();
        if (phase == COIL_NONE) {
            int cooldown = getCoilCooldown();
            if (cooldown > 0) this.entityData.set(COIL_COOLDOWN, cooldown - 1);
            return;
        }
        LivingEntity target = getCoilTarget();
        this.coilDryTicks = phase == COIL_WRAPPED && target != null && !isCoilWet(target) ? this.coilDryTicks + 1 : 0;
        if (phase == COIL_RELEASE) {
            if (this.coilPhaseTicks >= OWAttacksConstants.Oarfish.COIL_RELEASE_TICKS) {
                this.entityData.set(COIL_PHASE, COIL_NONE);
                this.entityData.set(COIL_TARGET, -1);
                this.entityData.set(COIL_COOLDOWN, OWAttacksConstants.Oarfish.COIL_COOLDOWN_TICKS);
            }
            return;
        }
        boolean broken = target == null || !(this.getControllingPassenger() instanceof Player) || isKnockedOut() || !this.isAlive()
                || this.distanceTo(target) > OWAttacksConstants.Oarfish.COIL_BREAK_DISTANCE
                || this.getHealth() < this.getMaxHealth() * OWAttacksConstants.Oarfish.COIL_MIN_HEALTH_FRACTION
                || this.coilDryTicks > COIL_DRY_GRACE_TICKS;
        if (broken) {
            if (target == null && phase == COIL_WRAPPED) {
                this.entityData.set(COIL_PHASE, COIL_RELEASE);
            } else {
                releaseCoil();
            }
            return;
        }

        if (phase == COIL_APPROACH) {
            if (coilAnchor(target, this.getYRot()).distanceTo(this.position()) <= OWAttacksConstants.Oarfish.COIL_ARRIVE_DISTANCE) {
                this.entityData.set(COIL_YAW, this.getYRot());
                this.entityData.set(COIL_PHASE, COIL_WRAPPED);
                GUARDIANS.put(target, this);
                level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.CONDUIT_ACTIVATE, SoundSource.NEUTRAL, 0.9f, 1.3f);
                level.sendParticles(OWSkinFx.tint(this, ParticleTypes.BUBBLE_COLUMN_UP), target.getX(), target.getY() + 0.2, target.getZ(), 30, 0.6, 0.2, 0.6, 0.1);
            } else if (this.coilPhaseTicks > OWAttacksConstants.Oarfish.COIL_APPROACH_MAX_TICKS) {
                releaseCoil();
            }
            return;
        }

        GUARDIANS.put(target, this);
        target.setAirSupply(target.getMaxAirSupply());
        Vec3 center = target.position().add(0, target.getBbHeight() * 0.5, 0);
        if (this.coilPhaseTicks % 4 == 0) {
            double angle = this.coilPhaseTicks * 0.45;
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.BUBBLE), center.x + Math.cos(angle) * 1.1, center.y - 0.6 + (this.coilPhaseTicks % 20) * 0.06,
                    center.z + Math.sin(angle) * 1.1, 3, 0.1, 0.1, 0.1, 0.02);
        }
        if (this.coilPhaseTicks > 0 && this.coilPhaseTicks % OWAttacksConstants.Oarfish.COIL_HEAL_INTERVAL == 0 && target.getHealth() < target.getMaxHealth()) {
            target.heal(OWAttacksConstants.Oarfish.COIL_HEAL_AMOUNT);
            level.sendParticles(ParticleTypes.HEART, center.x, target.getY() + target.getBbHeight() + 0.3, center.z, 2, 0.3, 0.1, 0.3, 0.0);
            level.playSound(null, center.x, center.y, center.z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 0.9f, 1.4f);
        }
        if (this.coilPhaseTicks >= OWAttacksConstants.Oarfish.COIL_WRAP_TICKS + OWAttacksConstants.Oarfish.COIL_HOLD_TICKS) releaseCoil();
    }

    public float absorbGuardedDamage(LivingEntity ally, DamageSource source, float amount) {
        if (!isCoilGuarding(ally) || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return amount;
        Entity attacker = source.getEntity();
        if (attacker == this || (attacker != null && this.hasPassenger(attacker))) return amount;
        this.hurt(source, amount * OWAttacksConstants.Oarfish.COIL_DAMAGE_SHARE);
        if (this.level() instanceof ServerLevel level) {
            Vec3 center = ally.position().add(0, ally.getBbHeight() * 0.5, 0);
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.SPLASH), center.x, center.y, center.z, 14, 0.5, 0.4, 0.5, 0.2);
            level.playSound(null, center.x, center.y, center.z, SoundEvents.SHIELD_BLOCK, SoundSource.NEUTRAL, 0.7f, 1.3f);
        }
        return 0f;
    }

    public static float redirectGuardedDamage(LivingEntity victim, DamageSource source, float amount) {
        OarfishEntity guardian = GUARDIANS.get(victim);
        if (guardian == null) return amount;
        if (guardian.isRemoved()) {
            GUARDIANS.remove(victim);
            return amount;
        }
        return guardian.absorbGuardedDamage(victim, source, amount);
    }

    private void rejectAttack(int attackId) {
        if (this.getControllingPassenger() instanceof ServerPlayer player) {
            PacketDistributor.sendToPlayer(player, new OWAttackRejectedPacket(this.getId(), attackId));
        }
    }

    public int getTsunamiTicks() { return this.entityData.get(TSUNAMI_TICKS); }

    public int getTsunamiCooldown() { return this.entityData.get(TSUNAMI_COOLDOWN); }

    public boolean isTsunamiActive() { return getTsunamiTicks() > 0; }

    public int tsunamiElapsed() { return isTsunamiActive() ? OWAttacksConstants.Oarfish.TSUNAMI_TICKS - getTsunamiTicks() : 0; }

    public boolean canStartTsunami() {
        return !isTsunamiActive() && !isCoiling() && getTsunamiCooldown() <= 0 && !isKnockedOut() && !this.isSitting()
                && this.isInWater() && !isStranded() && this.getControllingPassenger() instanceof Player;
    }

    public boolean activateTsunami() {
        if (this.level().isClientSide() || !canStartTsunami()) return false;
        if (getUltimateKillCount() < ULTIMATE_KILLS_REQUIRED) return false;
        setUltimateKillCount(0);
        this.resetCombo(0);
        this.actualAttackNumber = 0;
        this.entityData.set(TSUNAMI_TICKS, OWAttacksConstants.Oarfish.TSUNAMI_TICKS);
        this.entityData.set(TSUNAMI_COOLDOWN, OWAttacksConstants.Oarfish.TSUNAMI_COOLDOWN_TICKS);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.NEUTRAL, 0.7f, 1.6f);
        return true;
    }

    private void holdTsunamiCast(Player player) {
        float yaw = Mth.approachDegrees(this.getYRot(), player.getYRot(), 7f);
        this.setYRot(yaw);
        this.yBodyRot = yaw;
        this.yHeadRot = yaw;
        this.setDeltaMovement(this.getDeltaMovement().scale(0.55));
    }

    private void tickTsunami(ServerLevel level) {
        int cooldown = getTsunamiCooldown();
        if (cooldown > 0 && !isTsunamiActive()) this.entityData.set(TSUNAMI_COOLDOWN, cooldown - 1);
        int ticks = getTsunamiTicks();
        if (ticks <= 0) return;
        if (isKnockedOut() || !this.isAlive()) {
            this.entityData.set(TSUNAMI_TICKS, 0);
            return;
        }
        int elapsed = OWAttacksConstants.Oarfish.TSUNAMI_TICKS - ticks;
        this.entityData.set(TSUNAMI_TICKS, ticks - 1);
        if (elapsed < OWAttacksConstants.Oarfish.TSUNAMI_CAST_TICK) {
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.BUBBLE_COLUMN_UP), this.getX(), this.getY() + 0.3, this.getZ(), 8, 1.4, 0.4, 1.4, 0.15);
            if (elapsed % 4 == 0) level.sendParticles(OWSkinFx.tint(this, ParticleTypes.SPLASH), this.getX(), this.getY() + this.getBbHeight() + 0.4, this.getZ(), 15, 1.5, 0.2, 1.5, 0.2);
            return;
        }
        if (elapsed != OWAttacksConstants.Oarfish.TSUNAMI_CAST_TICK) return;
        float yaw = this.getControllingPassenger() instanceof Player rider ? rider.getYRot() : this.getYRot();
        Vec3 heading = Vec3.directionFromRotation(0f, yaw);
        Vec3 at = this.position().add(heading.scale(OWAttacksConstants.Oarfish.TSUNAMI_SPAWN_DISTANCE));
        net.tiew.operationWild.entity.misc.OarfishWaveEntity.spawn(this, new Vec3(at.x, this.getY() + this.getBbHeight() * 0.5, at.z), yaw);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.NEUTRAL, 2.0f, 0.5f);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.TRIDENT_RIPTIDE_3.value(), SoundSource.NEUTRAL, 1.4f, 0.55f);
        level.sendParticles(OWSkinFx.tint(this, ParticleTypes.SPLASH), at.x, this.getY() + 1.5, at.z, 80, 2.5, 1.0, 2.5, 0.5);
    }


    public float runBlend(float partialTick) { return Mth.lerp(partialTick, runBlendO, runBlend); }

    // ==================================================
    //                    ACCESSEURS
    // ==================================================

    @Override
    public void setVariant(OWEntity entity, int variant) {
        if (entity instanceof OarfishEntity oarfish) {
            oarfish.setVariant(OarfishVariant.byId(variant));
            oarfish.setInitialVariant(OarfishVariant.byId(variant));
        }
    }

    public OarfishVariant getVariant() {
        return OarfishVariant.byId(this.getTypeVariant() & 255);
    }

    public void setVariant(OarfishVariant variant) {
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

    public OarfishVariant getInitialVariant() {
        return OarfishVariant.byId(this.entityData.get(DATA_INITIAL_VARIANT));
    }

    public void setInitialVariant(OarfishVariant variant) {
        this.entityData.set(DATA_INITIAL_VARIANT, variant.getId());
    }

    public OarfishPart getPart(int bone) { return this.parts[bone]; }

    public int getUltimateKillCount() { return this.entityData.get(ULTIMATE_KILL_COUNT); }

    public void setUltimateKillCount(int count) { this.entityData.set(ULTIMATE_KILL_COUNT, count); }

    public boolean isStranded() { return !this.isInWater() && this.onGround(); }

    public boolean isSedatedOnLand() { return this.sedatedOnLand; }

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
        tag.putInt("coilCooldown", this.getCoilCooldown());
        tag.putInt("tsunamiCooldown", this.getTsunamiCooldown());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(DATA_INITIAL_VARIANT, tag.getInt("getInitialVariant"));
        this.entityData.set(VARIANT, tag.getInt("Variant"));
        this.foodGiven = tag.getInt("foodGiven");
        this.foodWanted = tag.getInt("foodWanted");
        this.setUltimateKillCount(tag.getInt("ultimateKillCount"));
        this.entityData.set(COIL_COOLDOWN, tag.getInt("coilCooldown"));
        this.entityData.set(TSUNAMI_COOLDOWN, tag.getInt("tsunamiCooldown"));
        if (this.getSkinIndex() != 0) { this.nbtRestoring = true; this.changeSkin(this.getSkinIndex(), false); this.nbtRestoring = false; }
    }

    @Override
    protected int getDefaultSkinIndex() { return DEFAULT_SKIN_INDEX; }

    @Override
    protected int experienceRewardMin() {
        return 2;
    }

    @Override
    protected int experienceRewardMax() {
        return 5;
    }

    private static final int SPAWN_MIN_DEPTH = 4;

    public static boolean checkOarfishSpawnRules(EntityType<? extends Animal> type, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, net.minecraft.util.RandomSource random) {
        return isOpenWaterSpawn(level, pos, SPAWN_MIN_DEPTH);
    }

    @Override
    public boolean checkSpawnRules(net.minecraft.world.level.LevelAccessor level, MobSpawnType spawnType) {
        return true;
    }
}
