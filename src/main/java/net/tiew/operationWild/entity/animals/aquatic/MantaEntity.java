package net.tiew.operationWild.entity.animals.aquatic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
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
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.TryFindWaterGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.core.OWTags;
import net.tiew.operationWild.core.OWUtils;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.OWWaterEntity;
import net.tiew.operationWild.entity.attacks.OWAttackIds;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import net.tiew.operationWild.entity.bosses.OWBossStrikes;
import net.tiew.operationWild.entity.breakout.OWBreakLevel;
import net.tiew.operationWild.entity.config.IOWEntity;
import net.tiew.operationWild.entity.config.IOWRideable;
import net.tiew.operationWild.entity.config.IOWTamable;
import net.tiew.operationWild.entity.config.OWEntityConfig;
import net.tiew.operationWild.entity.goals.global.OWRoamSwimGoal;
import net.tiew.operationWild.entity.misc.MantaVortexEntity;
import net.tiew.operationWild.entity.variants.MantaVariant;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.networking.packets.to_client.OWAttackRejectedPacket;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.tiew.operationWild.entity.skin.OWSkinFx;

public class MantaEntity extends OWWaterEntity implements IOWEntity, IOWTamable, IOWRideable {
    // ==================================================
    //              CONSTANTES PRINCIPALES
    // ==================================================

    public static final double TAMING_EXPERIENCE = 90.0;
    public static final int MAX_SOMNOLENCE = 3500;
    public static final int SOMNOLENCE_LOSS_INTERVAL = 2;
    public static final int SOMNOLENCE_LOSS_INTERVAL_ASLEEP = 4;
    public static final int FOOD_WANTED_MIN = 8;
    public static final int FOOD_WANTED_MAX = 12;
    public static final int ENTITY_COLOR = 0x3D4C60;
    public static final int DEFAULT_SKIN_INDEX = 1;

    public static final double BASE_HEALTH = 26.0;
    public static final double BASE_DAMAGE = 5.0;
    public static final double BASE_SPEED = 0.2;

    public static final int BONE_LEFT_WING = 0;
    public static final int BONE_RIGHT_WING = 1;
    public static final int BONE_COUNT = 2;
    public static final int DRIFT_LEVELS = 2;

    public static final float ALL2_PIVOT_Y = 21f;
    public static final float ALL2_PIVOT_Z = 6f;
    private static final float[][] REST_BONE_BOXES = {
            {13f, -1f, -12f, 42f, 1f, 12f},
            {-42f, -1f, -12f, -13f, 1f, 12f}
    };

    private static final float MAX_VITAL_ENERGY = 350f;
    private static final double MODEL_ORIGIN_Y = 1.501;
    private static final double RIDER_SIT_DEPTH = 0.6;
    private static final Vector3f SEAT_IN_BODY = new Vector3f(0f, -5f / 16f, -1f / 16f);
    private static final Vector3f REST_SEAT = new Vector3f(0f, 17f / 16f, 4f / 16f);
    private static final float ROTATION_SPEED = 0.11f;
    private static final float ROTATION_SPEED_SPIN = 0.2f;
    private static final float WILD_ROTATION_SPEED = 0.07f;
    private static final float PITCH_MAX_ANGLE = 55f;
    private static final float BANK_MAX_ANGLE = 50f;
    private static final float WILD_BANK_REFERENCE_YAW_RATE = 2.4f;
    private static final float AIR_PITCH_LIMIT = 65f;
    private static final float LAND_SPEED_FACTOR = 0.12f;
    private static final int SEDATION_WAKE_TICKS = 40;
    private static final int SIT_TRANSITION_TICKS = 20;
    private static final int LIVE_BONE_BOX_TICKS = 2;
    private static final int AIR_LOSS_OUT_OF_WATER = 2;
    private static final int AIR_GAIN_IN_WATER = 6;
    private static final int DRY_OUT_DAMAGE_INTERVAL = 20;
    private static final float DRY_OUT_DAMAGE = 1f;
    private static final double WILD_CRUISE_SPEED = 0.1;
    private static final double WILD_RUN_SPEED = 0.17;
    private static final double WILD_MAX_SPEED = 0.34;
    private static final int FLEE_TICKS = 140;
    private static final double FLEE_SPEED = 2.2;
    private static final int FLEE_DISTANCE = 18;
    private static final int FLEE_HEIGHT = 6;
    private static final double TRAIL_MIN_SPEED = 0.3;
    private static final double TRAIL_FULL_SPEED = 0.52;
    private static final double SPLASH_MIN_SPEED = 0.18;
    private static final double PLUNGE_MIN_SPEED = 0.2;
    private static final int PLUNGE_TICKS = 10;
    private static final int SPIN_TIP_BUBBLES = 5;
    private static final float DRIFT_HOLD = 1.6f;
    private static final float DRIFT_STIFF = 0.22f;
    private static final float DRIFT_DAMP = 0.42f;
    private static final float DRIFT_MAX_ANGLE = 0.85f;
    private static final float DRIFT_MAX_STEP = 0.25f;
    private static final float WING_LAG_STIFF = 0.24f;
    private static final float WING_LAG_DAMP = 0.34f;
    private static final float WING_LAG_GAIN = 1.5f;
    private static final float WING_LAG_LIMIT = 0.42f;
    private static final float RUN_BLEND_RATE = 0.1f;
    private static final float FLAP_BLEND_RATE = 0.055f;
    private static final float SPIN_BLEND_RATE = 0.2f;
    private static final float WILD_GLIDE_RHYTHM = 0.032f;
    private static final float WILD_GLIDE_SHARE = -0.35f;
    private static final int SPIN_CHAIN_BITS = 4;

    private static final EntityDataAccessor<Integer> DATA_INITIAL_VARIANT = SynchedEntityData.defineId(MantaEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ULTIMATE_KILL_COUNT = SynchedEntityData.defineId(MantaEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SPIN_STATE = SynchedEntityData.defineId(MantaEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CAST_TICK = SynchedEntityData.defineId(MantaEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> VORTEX_ID = SynchedEntityData.defineId(MantaEntity.class, EntityDataSerializers.INT);

    // ==================================================
    //             COMPTEURS ET ANIMATIONS
    // ==================================================

    public final AnimationState spinRightAnimationState = new AnimationState();
    public final AnimationState spinLeftAnimationState = new AnimationState();
    public final AnimationState spinGlideAnimationState = new AnimationState();
    public final AnimationState vortexCastAnimationState = new AnimationState();

    private int spinRightTicks = 0;
    private int spinLeftTicks = 0;
    private int spinGlideTicks = 0;
    private int castAnimationTicks = 0;

    // ==================================================
    //                VARIABLES PROPRES
    // ==================================================

    public volatile Matrix4f boneMatrix = null;
    public final float[][] liveBoneBoxes = new float[BONE_COUNT][6];
    public final Vector3f[] wingTips = {new Vector3f(), new Vector3f()};
    private final Vec3[] lastTips = new Vec3[BONE_COUNT];
    public int liveBoneBoxTick = -100;

    private final MantaPart[] parts;

    private int spinTick = -1;
    private int spinChain = 0;
    private int spinWindow = 0;
    private boolean spinBuffered = false;
    private Vec3 spinDirection = Vec3.ZERO;
    private double spinEntrySpeed = 0.0;
    private boolean spinLeap = false;
    private int plungeTicks = 0;
    private double plungeSpeed = 0.0;
    private final Set<UUID> spinHits = new HashSet<>();

    private int fleeTicks = 0;
    private int dryOutTicks = 0;
    private @Nullable MantaVortexEntity.Site vortexSite = null;
    private @Nullable MantaVortexEntity vortex = null;

    private float runBlend, runBlendO;
    private float flapBlend = 1f, flapBlendO = 1f;
    private float spinBlend, spinBlendO;
    private float airPitch, airPitchO;
    private float trailStrength;
    private float wingLag, wingLagO, wingLagVelocity;
    private float tipLag, tipLagO, tipLagVelocity;
    private final float[][] drift = new float[DRIFT_LEVELS][2];
    private final float[][] driftO = new float[DRIFT_LEVELS][2];
    private final float[][] driftVelocity = new float[DRIFT_LEVELS][2];
    private float driftYawO = Float.NaN;
    private float driftPitchO = 0f;
    private int clientCastTick = 0;
    private boolean clientWasInWater = true;
    private double clientRise = 0.0;

    // ==================================================
    //            INTELLIGENCE ARTIFICIELLE
    // ==================================================

    public MantaEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
        this.moveControl = new OWSwimMoveControl(this);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
        this.lookControl = new SmoothSwimmingLookControl(this, 10);
        this.parts = new MantaPart[BONE_COUNT];
        for (int bone = 0; bone < BONE_COUNT; bone++) this.parts[bone] = new MantaPart(this, bone, 1.8f, 0.5f);
        this.setId(ENTITY_COUNTER.getAndAdd(this.parts.length + 1) + 1);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, BASE_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, BASE_SPEED)
                .add(Attributes.FOLLOW_RANGE, 30.0D)
                .add(Attributes.ATTACK_DAMAGE, BASE_DAMAGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.2D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();

        this.goalSelector.addGoal(0, new TryFindWaterGoal(this));
        this.goalSelector.addGoal(1, new MantaFleeGoal());
        this.goalSelector.addGoal(2, new net.tiew.operationWild.entity.goals.global.OWAttackGoal(this, this.getSpeed() * 10f, 20, 4, false) {
            @Override
            public boolean canUse() {
                return MantaEntity.this.isTame() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return MantaEntity.this.isTame() && super.canContinueToUse();
            }
        });
        this.targetSelector.addGoal(1, new net.tiew.operationWild.entity.goals.global.OWHurtByTargetGoal(this) {
            @Override
            public boolean canUse() {
                return MantaEntity.this.isTame() && super.canUse();
            }
        });
        this.goalSelector.addGoal(8, new OWRoamSwimGoal(this, 1.0D, 10, 14, 6));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_INITIAL_VARIANT, -1);
        builder.define(ULTIMATE_KILL_COUNT, 0);
        builder.define(SPIN_STATE, 0);
        builder.define(CAST_TICK, 0);
        builder.define(VORTEX_ID, 0);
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
        return 9f;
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
    public boolean hasStandardHeadPose() {
        return !isSpinning() && !isCastingVortex();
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
    public void onSedationKnockOut() {
        resetAttacks();
    }

    @Override
    public OWEntityConfig.Archetypes getArchetype() {
        return OWEntityConfig.Archetypes.SCOUT;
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
        return 2.6f;
    }

    @Override
    public float vehicleWalkSpeedMultiplier() {
        return 1.9f;
    }

    @Override
    public float vehicleComboSpeedMultiplier() {
        return 2.6f;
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
        return OWItems.MANTA_SADDLE.get();
    }

    @Override
    public ResourceLocation getTamingAdvancement() {
        return OWAdvancements.MANTA_TAMED_ADVANCEMENT;
    }

    @Override
    public float getMaxVitalEnergy() {
        return MAX_VITAL_ENERGY * (1f + this.getLevel() / 100f);
    }

    @Override
    public float getVitalEnergyRecuperation() {
        return 1.2f * (1 + ((float) this.getLevel() / 50));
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
    public boolean isRollingFigure() {
        return this.spinRightTicks > 0 || this.spinLeftTicks > 0 || this.castAnimationTicks > 0;
    }

    @Override
    public float getRotationSpeed() {
        if (!this.isVehicle()) return WILD_ROTATION_SPEED;
        return isSpinning() ? ROTATION_SPEED_SPIN : ROTATION_SPEED;
    }

    @Override
    protected boolean forceRiderLookBodyRotation() {
        return isSpinning();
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
    public int getSecondaryCooldownDuration() {
        return OWAttacksConstants.Manta.SPIN_COOLDOWN_TICKS;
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
        return this.isTame() ? 40 : 15;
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
        return OWEntityRegistry.MANTA.get().create(serverLevel);
    }

    @Override
    public boolean isFood(ItemStack itemStack) {
        return itemStack.is(OWTags.Items.MANTA_FOOD);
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
        return SoundEvents.DOLPHIN_HURT;
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return SoundEvents.DOLPHIN_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 1.25f;
    }

    @Override
    protected float getSoundVolume() {
        return 0.6f;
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
        createCombo(OWAttacksConstants.Manta.COMBO_TIME_MAX, comboHitTick(), SoundEvents.PLAYER_ATTACK_SWEEP,
                OWAttacksConstants.Manta.COMBO_WIDTH, OWAttacksConstants.Manta.COMBO_HEIGHT, OWAttacksConstants.Manta.COMBO_REACH, false,
                finisher ? OWAttacksConstants.Manta.COMBO_FINISHER_KNOCKBACK : OWAttacksConstants.Manta.COMBO_KNOCKBACK);
        setTamingPercentage(this.foodGiven, this.foodWanted);

        if (this.isInResurrection()) this.setSleeping(true);

        // ------------ FONCTIONNEMENT PROPRE ------------

        tickSpin();
        if (this.level() instanceof ServerLevel serverLevel) {
            if (fleeTicks > 0) fleeTicks--;
            if (!this.isVehicle()) this.setRunning(fleeTicks > 0 || this.getState() == 2);
            tickVortexCast(serverLevel);
        } else {
            tickClientCast();
            tickClientBlends();
            tickClientDrift();
            tickClientWater();
            setupAnimationState();
        }
        updateParts();
    }

    private int comboHitTick() {
        return switch (this.getComboAttack()) {
            case 2 -> OWAttacksConstants.Manta.COMBO_HIT_TICK_2;
            case 3 -> OWAttacksConstants.Manta.COMBO_HIT_TICK_3;
            default -> OWAttacksConstants.Manta.COMBO_HIT_TICK_1;
        };
    }

    @Override
    public int comboCardMaxTimer() {
        return comboHitTick() + 2;
    }

    @Override
    public void applyComboModification(int timeToHit) {
        super.applyComboModification(timeToHit);
        if (attackTimer != timeToHit || !(this.level() instanceof ServerLevel level)) return;

        Vec3 at = this.getBoundingBox().getCenter().add(Vec3.directionFromRotation(0f, this.yBodyRot).scale(2.0));
        int count = this.getComboAttack() == 3 ? 34 : 18;
        level.sendParticles(OWSkinFx.tint(this, ParticleTypes.BUBBLE), at.x, at.y, at.z, count, 1.1, 0.5, 1.1, 0.12);
        if (this.isInWater()) level.sendParticles(OWSkinFx.tint(this, ParticleTypes.BUBBLE_POP), at.x, at.y, at.z, count / 2, 0.9, 0.5, 0.9, 0.06);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.NEUTRAL,
                0.35f, this.getComboAttack() == 3 ? 0.9f : 1.3f);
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
        boolean hurt = super.hurt(damageSource, amount);
        if (hurt && !this.level().isClientSide() && !this.isTame()) {
            if (this.isSitting()) this.setSitting(false);
            if (damageSource.getEntity() != null) this.fleeTicks = FLEE_TICKS;
        }
        return hurt;
    }

    public boolean hurtPart(MantaPart part, DamageSource source, float amount) {
        Entity attacker = source.getEntity();
        if (attacker == this || (attacker != null && this.hasPassenger(attacker))) return false;
        return this.hurt(source, amount);
    }

    @Override
    public boolean killedEntity(ServerLevel level, LivingEntity target) {
        int kills = getUltimateKillCount();
        if (kills < OWAttacksConstants.Manta.VORTEX_KILLS_REQUIRED) setUltimateKillCount(kills + 1);
        return super.killedEntity(level, target);
    }

    @Override
    public void die(DamageSource damageSource) {
        resetAttacks();
        super.die(damageSource);
        if (!this.level().isClientSide() && this.isSaddled()) this.spawnAtLocation(acceptSaddle());
    }

    @Override
    public void remove(RemovalReason reason) {
        if (reason.shouldDestroy()) resetAttacks();
        super.remove(reason);
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        if (entity instanceof MantaEntity other && !other.isTame() && !this.isTame()) return true;
        return super.isAlliedTo(entity);
    }

    public boolean isSparedByAttacks(@Nullable Entity entity) {
        if (entity == null || entity == this) return true;
        if (this.hasPassenger(entity) || entity.getRootVehicle() == this) return true;
        if (this.isAlliedTo(entity) || this.isTameGrabAlly(entity)) return true;
        if (entity instanceof Player player && (player.isCreative() || player.isSpectator())) return true;
        UUID owner = this.getOwnerUUID();
        if (owner == null) return false;
        if (owner.equals(entity.getUUID())) return true;
        return entity instanceof TamableAnimal pet && owner.equals(pet.getOwnerUUID());
    }

    @Override
    public boolean canStartCombo() {
        return super.canStartCombo() && !isSpinning() && !isCastingVortex();
    }

    @Override
    public boolean canUseUltimate() {
        return super.canUseUltimate() && !isSpinning() && !isCastingVortex();
    }

    @Override
    public void setCombo(boolean isCombo, int numberOfAttacks) {
        if (isCombo && !canStartCombo()) return;
        super.setCombo(isCombo, numberOfAttacks);
    }

    @Override
    public float getRiddenSpeedVehicle(Player player) {
        float speed = super.getRiddenSpeedVehicle(player);
        if (isCastingVortex()) return speed * OWAttacksConstants.Manta.VORTEX_CAST_SPEED_FACTOR;
        return !this.isInWater() && this.onGround() ? speed * LAND_SPEED_FACTOR : speed;
    }

    @Override
    protected boolean ownsRiddenMotion() {
        return isSpinning();
    }

    @Override
    protected double breachLaunch() {
        return isSpinning() || this.spinLeap ? 1.0 : super.breachLaunch();
    }

    @Override
    protected boolean isBreaching() {
        return isSpinning() || this.spinLeap;
    }

    private void resetAttacks() {
        if (this.level().isClientSide()) return;
        endSpinChain(false);
        this.vortexSite = null;
        setCastTick(0);
        if (this.vortex != null && !this.vortex.isRemoved()) this.vortex.collapse();
        this.vortex = null;
        this.entityData.set(VORTEX_ID, 0);
    }

    // ------------ VRILLE SOYEUSE ------------

    public boolean canSpin() {
        return this.isInWater() && !this.isSitting() && !this.isKnockedOut() && !this.isSleeping()
                && !this.isAttackLocked() && !isCastingVortex() && this.isAlive();
    }

    public boolean hasSpinEnergy() {
        return getVitalEnergy() <= getVitalEnergyCapacity() - OWAttacksConstants.Manta.SPIN_ENERGY;
    }

    public boolean canChainSpin() {
        return this.spinChain > 0 && this.spinChain < OWAttacksConstants.Manta.SPIN_MAX_CHAIN && (isSpinning() || this.spinWindow > 0);
    }

    public boolean bufferSpin() {
        if (!canChainSpin() || (isSpinning() && this.spinTick < OWAttacksConstants.Manta.SPIN_BUFFER_TICK)) return false;
        this.spinBuffered = true;
        return true;
    }

    public boolean isSpinReady() {
        if (!isSpinning()) return true;
        return canChainSpin() && this.spinTick >= OWAttacksConstants.Manta.SPIN_CHAIN_TICK;
    }

    public boolean consumeBufferedSpin() {
        if (!this.spinBuffered || !canChainSpin() || !isSpinReady() || !canSpin()) return false;
        this.spinBuffered = false;
        return true;
    }

    public void startSpin() {
        if (this.level().isClientSide()) return;
        boolean chained = canChainSpin();
        boolean tooEarly = isSpinning() && this.spinTick < OWAttacksConstants.Manta.SPIN_CHAIN_TICK - OWAttacksConstants.Manta.SPIN_CHAIN_TOLERANCE;
        boolean blocked = isSpinning() && !chained;
        if (!canSpin() || tooEarly || blocked || (!chained && isSecondaryOnCooldown()) || !(this.getControllingPassenger() instanceof Player)) {
            rejectSpin();
            return;
        }
        if (!hasSpinEnergy()) {
            canShowVitalEnergyLack = true;
            rejectSpin();
            return;
        }
        setVitalEnergy(getVitalEnergy() + OWAttacksConstants.Manta.SPIN_ENERGY);
        if (this.isCombo()) {
            resetCombo(0);
            actualAttackNumber = 0;
        }
        beginSpin(chained ? this.spinChain + 1 : 1);
        int serial = (this.entityData.get(SPIN_STATE) >> SPIN_CHAIN_BITS) + 1;
        this.entityData.set(SPIN_STATE, (serial << SPIN_CHAIN_BITS) | this.spinChain);
    }

    private void rejectSpin() {
        if (this.getControllingPassenger() instanceof ServerPlayer player) {
            PacketDistributor.sendToPlayer(player, new OWAttackRejectedPacket(this.getId(), OWAttackIds.MANTA_SPIN));
        }
    }

    public void predictSpin() {
        beginSpin(canChainSpin() ? this.spinChain + 1 : 1);
    }

    public void cancelPredictedSpin() {
        this.spinTick = -1;
        this.spinChain = 0;
        this.spinWindow = 0;
        this.spinBuffered = false;
        stopSpinAnimations();
    }

    private void beginSpin(int chain) {
        this.spinTick = 0;
        this.spinChain = chain;
        this.spinWindow = 0;
        this.spinBuffered = false;
        this.spinHits.clear();
        LivingEntity rider = this.getControllingPassenger();
        this.spinDirection = rider != null ? rider.getLookAngle() : this.getLookAngle();
        this.spinEntrySpeed = this.getDeltaMovement().length();
        if (this.level().isClientSide()) onClientSpin(chain);
    }

    private void tickSpin() {
        if (this.spinTick >= 0) {
            this.spinTick++;
            if (this.level() instanceof ServerLevel level) tickSpinServer(level);
            if (this.spinTick >= OWAttacksConstants.Manta.SPIN_TICKS) finishSpin();
        } else if (this.spinWindow > 0 && (this.isInWater() || this.onGround()) && --this.spinWindow <= 0) {
            endSpinChain(true);
        }
    }

    private void finishSpin() {
        this.spinTick = -1;
        if (this.isControlledByLocalInstance()) carryRiddenSpeed((float) OWAttacksConstants.Manta.SPIN_EXIT_SPEED * this.vehicleWaterSpeedDivider());
        if (this.level().isClientSide()) {
            this.spinGlideAnimationState.start(this.tickCount);
            this.spinGlideTicks = 20;
        }
        if (this.spinChain >= OWAttacksConstants.Manta.SPIN_MAX_CHAIN) endSpinChain(true);
        else this.spinWindow = OWAttacksConstants.Manta.SPIN_CHAIN_WINDOW + (this.level().isClientSide() ? 0 : OWAttacksConstants.Manta.SPIN_CHAIN_TOLERANCE);
    }

    private void endSpinChain(boolean cooldown) {
        boolean active = this.spinChain > 0;
        this.spinTick = -1;
        this.spinChain = 0;
        this.spinWindow = 0;
        this.spinBuffered = false;
        if (this.level().isClientSide() || !active) return;
        this.entityData.set(SPIN_STATE, (this.entityData.get(SPIN_STATE) >> SPIN_CHAIN_BITS) << SPIN_CHAIN_BITS);
        if (cooldown) startSecondaryCooldown();
    }

    private void tickSpinServer(ServerLevel level) {
        if (this.isKnockedOut() || this.isSleeping() || !this.isAlive() || !(this.getControllingPassenger() instanceof Player)) {
            endSpinChain(true);
            return;
        }
        if (this.spinTick < 2) return;

        Vec3 travel = new Vec3(this.getX() - this.xOld, this.getY() - this.yOld, this.getZ() - this.zOld);
        AABB sweep = this.getBoundingBox().expandTowards(travel.scale(-1.0))
                .inflate(OWAttacksConstants.Manta.SPIN_REACH, OWAttacksConstants.Manta.SPIN_REACH * 0.8, OWAttacksConstants.Manta.SPIN_REACH);
        float damage = this.getCombatDamage() * OWAttacksConstants.Manta.SPIN_DAMAGE;

        if (this.spinTick == OWAttacksConstants.Manta.SPIN_LAUNCH_TICKS + 2) OWBossStrikes.strike(this, sweep, damage);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, sweep)) {
            if (!target.isAlive() || isSparedByAttacks(target) || !this.spinHits.add(target.getUUID())) continue;
            if (!target.hurt(this.damageSources().mobAttack(this), damage)) continue;
            slideAside(level, target);
        }
    }

    private void slideAside(ServerLevel level, LivingEntity target) {
        Vec3 forward = Vec3.directionFromRotation(0f, this.yBodyRot);
        Vec3 to = target.position().subtract(this.position());
        double side = forward.x * to.z - forward.z * to.x >= 0.0 ? 1.0 : -1.0;
        double push = OWAttacksConstants.Manta.SPIN_PUSH;
        OWUtils.pushResisted(this, target, (-forward.z * side * 0.8 + forward.x * 0.3) * push, OWAttacksConstants.Manta.SPIN_LIFT,
                (forward.x * side * 0.8 + forward.z * 0.3) * push);
        target.hurtMarked = true;

        Vec3 at = target.getBoundingBox().getCenter();
        level.sendParticles(OWSkinFx.tint(this, ParticleTypes.BUBBLE_POP), at.x, at.y, at.z, 12, 0.35, 0.35, 0.35, 0.08);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.NEUTRAL, 0.5f, 1.5f);
    }

    @Override
    protected void afterRiddenTick(Player player, float yawOBefore, float yawBefore, float bodyBefore) {
        super.afterRiddenTick(player, yawOBefore, yawBefore, bodyBefore);
        if (!this.isControlledByLocalInstance()) return;
        if (!isSpinning()) {
            tickPlunge();
            return;
        }

        this.plungeTicks = 0;
        if (this.isInWater()) {
            this.spinLeap = false;
            Vec3 look = player.getLookAngle();
            Vec3 steered = this.spinDirection.lerp(look, OWAttacksConstants.Manta.SPIN_STEERING);
            this.spinDirection = steered.lengthSqr() < 1.0E-4 ? look : steered.normalize();
            this.setDeltaMovement(this.spinDirection.scale(spinSpeed()));
        } else {
            Vec3 motion = this.getDeltaMovement();
            double drive = OWAttacksConstants.Manta.SPIN_AIR_DRIVE;
            double rise = this.spinLeap ? motion.y
                    : Math.min(motion.y * OWAttacksConstants.Manta.SPIN_LEAP_BOOST, OWAttacksConstants.Manta.SPIN_LEAP_MAX_RISE);
            this.spinLeap = true;
            this.setDeltaMovement(motion.x * drive, rise, motion.z * drive);
        }
    }

    private void tickPlunge() {
        if (!this.isInWater()) {
            if (this.spinLeap) this.plungeSpeed = Math.min(this.plungeSpeed, this.getDeltaMovement().y);
            this.plungeTicks = this.spinLeap && this.plungeSpeed < -PLUNGE_MIN_SPEED ? PLUNGE_TICKS : 0;
            return;
        }
        if (this.plungeTicks <= 0) {
            this.plungeSpeed = 0.0;
            return;
        }
        this.plungeTicks--;
    }

    @Override
    protected double riddenBuoyancy() {
        double plunge = this.isInWater() ? this.plungeSpeed * smoothStep((float) this.plungeTicks / PLUNGE_TICKS) : 0.0;
        return super.riddenBuoyancy() + plunge;
    }

    private double spinSpeed() {
        int launch = OWAttacksConstants.Manta.SPIN_LAUNCH_TICKS;
        double peak = OWAttacksConstants.Manta.SPIN_PEAK_SPEED;
        if (this.spinTick <= launch) {
            double t = (this.spinTick + 1.0) / (launch + 1.0);
            return Mth.lerp(t * (2.0 - t), Math.min(this.spinEntrySpeed, peak), peak);
        }
        double t = Mth.clamp((double) (this.spinTick - launch) / (OWAttacksConstants.Manta.SPIN_TICKS - launch), 0.0, 1.0);
        return Mth.lerp(t * t * (3.0 - 2.0 * t), peak, OWAttacksConstants.Manta.SPIN_EXIT_SPEED);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (SPIN_STATE.equals(accessor) && this.level().isClientSide()) onSpinStateSynced(this.entityData.get(SPIN_STATE));
    }

    private void onSpinStateSynced(int state) {
        int chain = state & ((1 << SPIN_CHAIN_BITS) - 1);
        if (this.isControlledByLocalInstance() && this.isVehicle()) {
            if (chain == 0 && !isSpinning()) endSpinChain(false);
            return;
        }
        if (chain > 0) beginSpin(chain);
        else endSpinChain(false);
    }

    private void onClientSpin(int chain) {
        boolean right = chain % 2 == 1;
        AnimationState state = right ? this.spinRightAnimationState : this.spinLeftAnimationState;
        state.start(this.tickCount);
        if (right) this.spinRightTicks = OWAttacksConstants.Manta.SPIN_TICKS;
        else this.spinLeftTicks = OWAttacksConstants.Manta.SPIN_TICKS;
        this.spinGlideAnimationState.stop();
        this.spinGlideTicks = 0;

        float pitch = 0.85f + 0.2f * chain;
        this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.TRIDENT_RIPTIDE_1.value(), SoundSource.NEUTRAL, 0.55f, pitch + 0.25f, false);
        this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.NEUTRAL, 0.7f, pitch, false);
        this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 0.5f, 0.7f + 0.2f * chain, false);
    }

    private void stopSpinAnimations() {
        this.spinRightAnimationState.stop();
        this.spinLeftAnimationState.stop();
        this.spinRightTicks = 0;
        this.spinLeftTicks = 0;
    }

    public float spinFov(float partialTick) {
        return smoothStep(Mth.lerp(partialTick, this.spinBlendO, this.spinBlend));
    }

    public float spinCameraRoll(float partialTick) {
        if (!isSpinning()) return 0f;
        float t = Mth.clamp((this.spinTick + partialTick) / OWAttacksConstants.Manta.SPIN_TICKS, 0f, 1f);
        float side = this.spinChain % 2 == 1 ? 1f : -1f;
        return side * Mth.sin(t * Mth.TWO_PI) * (1f - 0.4f * t);
    }

    // ------------ GRAND TOURBILLON ------------

    public boolean activateVortex() {
        if (!(this.level() instanceof ServerLevel level)) return false;
        if (isVortexActive()) return collapseVortex();
        if (getUltimateKillCount() < OWAttacksConstants.Manta.VORTEX_KILLS_REQUIRED || !canCastVortex()) return false;
        if (!(this.getControllingPassenger() instanceof Player)) return false;

        MantaVortexEntity.Site site = MantaVortexEntity.column(level, this.getX(), this.getY(0.5), this.getZ());
        if (!site.valid()) return false;

        setUltimateKillCount(0);
        resetCombo(0);
        actualAttackNumber = 0;
        this.getNavigation().stop();
        this.vortexSite = site;
        setCastTick(1);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.CONDUIT_ACTIVATE, SoundSource.NEUTRAL, 1.6f, 1.2f);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.TRIDENT_RIPTIDE_3.value(), SoundSource.NEUTRAL, 0.9f, 0.7f);
        return true;
    }

    public boolean canCastVortex() {
        return this.isInWater() && !this.isSitting() && !this.isKnockedOut() && !this.isSleeping() && !this.isPanicking();
    }

    private boolean collapseVortex() {
        if (this.vortex == null || this.vortex.isRemoved() || !this.vortex.canCollapse()) return false;
        this.vortex.collapse();
        return true;
    }

    private void tickVortexCast(ServerLevel level) {
        if (this.vortex != null && (this.vortex.isRemoved() || this.vortex.isImploding())) {
            this.vortex = null;
            this.entityData.set(VORTEX_ID, 0);
        }
        int tick = getCastTick();
        if (tick <= 0) return;

        if (this.vortexSite != null) {
            if (tick >= OWAttacksConstants.Manta.VORTEX_BIRTH_TICK) {
                this.vortex = MantaVortexEntity.spawn(level, this, this.vortexSite);
                this.entityData.set(VORTEX_ID, this.vortex.getId());
                this.vortexSite = null;
            }
        }
        setCastTick(tick >= OWAttacksConstants.Manta.VORTEX_CAST_TICKS ? 0 : tick + 1);
    }

    private void tickClientCast() {
        int tick = getCastTick();
        if (tick > 0 && clientCastTick == 0) {
            this.vortexCastAnimationState.start(this.tickCount);
            this.castAnimationTicks = OWAttacksConstants.Manta.VORTEX_CAST_TICKS;
        }
        clientCastTick = tick;
    }

    // ------------ GRÂCE DE NAGE ------------

    private void tickClientBlends() {
        runBlendO = runBlend;
        runBlend = Mth.approach(runBlend, this.isRunning() || this.getState() == 2 ? 1f : 0f, RUN_BLEND_RATE);

        flapBlendO = flapBlend;
        flapBlend = Mth.approach(flapBlend, wantsToFlap() ? 1f : 0f, FLAP_BLEND_RATE);

        spinBlendO = spinBlend;
        spinBlend = Mth.approach(spinBlend, isSpinning() || castAnimationTicks > 6 ? 1f : 0f, SPIN_BLEND_RATE);

        double dx = this.getX() - this.xOld;
        double dy = this.getY() - this.yOld;
        double dz = this.getZ() - this.zOld;
        double speed = Math.min(Math.sqrt(dx * dx + dy * dy + dz * dz), 2.0);

        airPitchO = airPitch;
        boolean flying = !this.isInWater() && !this.onGround() && speed > 0.1 && !this.isKnockedOut();
        float wanted = flying ? Mth.clamp((float) Math.toDegrees(Math.atan2(-dy, Math.sqrt(dx * dx + dz * dz))), -AIR_PITCH_LIMIT, AIR_PITCH_LIMIT) : 0f;
        airPitch += (wanted - airPitch) * (flying ? 0.3f : 0.2f);

        float trail = isSpinning() || isCastingVortex() ? 1f : (float) Mth.clamp((speed - TRAIL_MIN_SPEED) / (TRAIL_FULL_SPEED - TRAIL_MIN_SPEED), 0.0, 1.0) * 0.55f;
        trailStrength = Mth.approach(trailStrength, this.isInWater() || isSpinning() ? trail : 0f, 0.12f);

        wingLagO = wingLag;
        float lagTarget = Mth.clamp((float) dy * WING_LAG_GAIN, -WING_LAG_LIMIT, WING_LAG_LIMIT);
        wingLagVelocity = wingLagVelocity * (1f - WING_LAG_DAMP) + (lagTarget - wingLag) * WING_LAG_STIFF;
        wingLag = Mth.clamp(wingLag + wingLagVelocity, -WING_LAG_LIMIT, WING_LAG_LIMIT);
        tipLagO = tipLag;
        tipLagVelocity = tipLagVelocity * (1f - WING_LAG_DAMP) + (wingLag * 1.4f - tipLag) * WING_LAG_STIFF;
        tipLag = Mth.clamp(tipLag + tipLagVelocity, -WING_LAG_LIMIT * 1.5f, WING_LAG_LIMIT * 1.5f);
    }

    private boolean wantsToFlap() {
        if (isSpinning()) return false;
        if (this.getControllingPassenger() instanceof Player rider) {
            return rider.isLocalPlayer() ? rider.zza != 0f : this.walkAnimation.speed() > 0.2f;
        }
        return this.isRunning() || Mth.sin(this.tickCount * WILD_GLIDE_RHYTHM + this.getId()) > WILD_GLIDE_SHARE;
    }

    private void tickClientDrift() {
        float yaw = this.yBodyRot;
        float pitch = this.getRidePitch(1f);
        float spinYaw = 0f;
        float spinPitch = 0f;
        if (!Float.isNaN(this.driftYawO)) {
            spinYaw = Mth.clamp(Mth.wrapDegrees(yaw - this.driftYawO) * Mth.DEG_TO_RAD, -DRIFT_MAX_STEP, DRIFT_MAX_STEP);
            spinPitch = Mth.clamp((pitch - this.driftPitchO) * Mth.DEG_TO_RAD, -DRIFT_MAX_STEP, DRIFT_MAX_STEP);
        }
        this.driftYawO = yaw;
        this.driftPitchO = pitch;

        float parentPitch = 0f;
        float parentYaw = 0f;
        for (int i = 0; i < DRIFT_LEVELS; i++) {
            float[] angle = this.drift[i];
            float[] velocity = this.driftVelocity[i];
            this.driftO[i][0] = angle[0];
            this.driftO[i][1] = angle[1];
            angle[0] -= spinPitch * DRIFT_HOLD;
            angle[1] -= spinYaw * DRIFT_HOLD;
            velocity[0] = velocity[0] * (1f - DRIFT_DAMP) + (parentPitch - angle[0]) * DRIFT_STIFF;
            velocity[1] = velocity[1] * (1f - DRIFT_DAMP) + (parentYaw - angle[1]) * DRIFT_STIFF;
            angle[0] = Mth.clamp(angle[0] + velocity[0], -DRIFT_MAX_ANGLE, DRIFT_MAX_ANGLE);
            angle[1] = Mth.clamp(angle[1] + velocity[1], -DRIFT_MAX_ANGLE, DRIFT_MAX_ANGLE);
            parentPitch = angle[0];
            parentYaw = angle[1];
        }
    }

    private void tickClientWater() {
        boolean inWater = this.isInWater();
        double rise = this.getY() - this.yOld;
        if (inWater != clientWasInWater && this.tickCount > 5) {
            double force = Math.max(Math.abs(rise), Math.abs(clientRise));
            if (force > SPLASH_MIN_SPEED) splashSurface(inWater, (float) Math.min(1.0, force / 0.6));
            if (inWater) this.spinLeap = false;
        }
        clientWasInWater = inWater;
        clientRise = rise;

        if (inWater && trailStrength > 0.1f) spawnTipBubbles();
    }

    private void splashSurface(boolean entering, float force) {
        double surface = surfaceY();
        int count = (int) (30 + 60 * force);
        for (int i = 0; i < count; i++) {
            double angle = this.random.nextDouble() * Math.PI * 2.0;
            double distance = 0.4 + this.random.nextDouble() * 1.9;
            double x = this.getX() + Math.cos(angle) * distance;
            double z = this.getZ() + Math.sin(angle) * distance;
            double lift = (0.15 + this.random.nextDouble() * 0.4) * force;
            this.level().addParticle(OWSkinFx.tint(this, ParticleTypes.SPLASH), x, surface + 0.1, z, Math.cos(angle) * 0.2, lift, Math.sin(angle) * 0.2);
            if (i % 2 == 0) this.level().addParticle(OWSkinFx.tint(this, ParticleTypes.BUBBLE_POP), x, surface + 0.15 + lift, z, Math.cos(angle) * 0.04, 0.02, Math.sin(angle) * 0.04);
            if (entering && i % 2 == 0) this.level().addParticle(OWSkinFx.tint(this, ParticleTypes.BUBBLE), x, surface - 0.4 - this.random.nextDouble(), z, 0, -0.15, 0);
        }
        this.level().playLocalSound(this.getX(), surface, this.getZ(), entering ? SoundEvents.PLAYER_SPLASH_HIGH_SPEED : SoundEvents.DOLPHIN_JUMP,
                SoundSource.NEUTRAL, 0.5f + 0.5f * force, 0.9f + this.random.nextFloat() * 0.2f, false);
    }

    private double surfaceY() {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = Mth.floor(this.getY()) + 2; y >= Mth.floor(this.getY()) - 4; y--) {
            pos.set(this.getBlockX(), y, this.getBlockZ());
            if (this.level().getFluidState(pos).is(FluidTags.WATER)) return y + this.level().getFluidState(pos).getHeight(this.level(), pos);
        }
        return this.getY();
    }

    private void spawnTipBubbles() {
        int count = isSpinning() || isCastingVortex() ? SPIN_TIP_BUBBLES : 1;
        for (int wing = 0; wing < BONE_COUNT; wing++) {
            Vec3 tip = modelToWorld(this.wingTips[wing]);
            Vec3 from = this.lastTips[wing] == null || this.lastTips[wing].distanceToSqr(tip) > 16.0 ? tip : this.lastTips[wing];
            this.lastTips[wing] = tip;
            if (this.random.nextFloat() > this.trailStrength + 0.15f) continue;
            for (int i = 0; i < count; i++) {
                Vec3 at = from.lerp(tip, (i + this.random.nextDouble()) / count);
                this.level().addParticle(OWSkinFx.tint(this, ParticleTypes.BUBBLE), at.x, at.y, at.z, 0, 0.01, 0);
            }
        }
    }

    public Vec3 modelToWorld(Vector3f model) {
        return modelToWorld(model, this.position(), this.yBodyRot);
    }

    private Vec3 modelToWorld(Vector3f model, Vec3 origin, float bodyYaw) {
        double scale = this.modelRenderScale();
        double yaw = Math.toRadians(bodyYaw);
        double cos = Math.cos(yaw);
        double sin = Math.sin(yaw);
        return origin.add((model.x * cos + model.z * sin) * scale, (MODEL_ORIGIN_Y - model.y) * scale, (model.x * sin - model.z * cos) * scale);
    }

    // ------------ HITBOX ET SELLE ------------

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
        Vec3 min = null;
        Vec3 max = null;
        Vector3f corner = new Vector3f();
        for (int i = 0; i < 8; i++) {
            corner.set((i & 1) == 0 ? box[0] : box[3], (i & 2) == 0 ? box[1] : box[4], (i & 4) == 0 ? box[2] : box[5]);
            Vec3 world = modelToWorld(corner);
            min = min == null ? world : new Vec3(Math.min(min.x, world.x), Math.min(min.y, world.y), Math.min(min.z, world.z));
            max = max == null ? world : new Vec3(Math.max(max.x, world.x), Math.max(max.y, world.y), Math.max(max.z, world.z));
        }
        return new AABB(min, max);
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction function) {
        if (!this.hasPassenger(passenger) || this.touchingUnloadedChunk()) return;

        float scale = this.modelRenderScale();
        float depth = (float) RIDER_SIT_DEPTH / scale;
        Matrix4f bones = this.level().isClientSide() ? this.boneMatrix : null;
        Vector3f feet = bones != null
                ? bones.transformPosition(new Vector3f(SEAT_IN_BODY).add(0f, depth, 0f))
                : new Vector3f(REST_SEAT).add(0f, depth, 0f);

        passenger.fallDistance = 0f;
        Vec3 at = modelToWorld(feet);
        function.accept(passenger, at.x, at.y, at.z);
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

            int roll = this.random.nextInt(100);
            this.setVariant(roll < 45 ? MantaVariant.DEFAULT : roll < 80 ? MantaVariant.AQUA : MantaVariant.DARK);
            this.setInitialVariant(this.getVariant());
        }
        this.foodWanted = FOOD_WANTED_MIN + this.random.nextInt(FOOD_WANTED_MAX - FOOD_WANTED_MIN + 1);
        return data;
    }

    private static float smoothStep(float value) {
        float t = Mth.clamp(value, 0f, 1f);
        return t * t * (3f - 2f * t);
    }

    // ==================================================
    //                    ANIMATIONS
    // ==================================================

    private void setupAnimationState() {
        createIdleAnimation(true);
        createSitAnimation(true);
        tickSpinAnimations();
        setupComboAnimations();
    }

    private void tickSpinAnimations() {
        if (spinRightTicks > 0 && --spinRightTicks <= 0) this.spinRightAnimationState.stop();
        if (spinLeftTicks > 0 && --spinLeftTicks <= 0) this.spinLeftAnimationState.stop();
        if (spinGlideTicks > 0 && --spinGlideTicks <= 0) this.spinGlideAnimationState.stop();
        if (castAnimationTicks > 0 && --castAnimationTicks <= 0) this.vortexCastAnimationState.stop();
    }

    private void setupComboAnimations() {
        setupComboAnimation(1, attack1Combo, attack1ComboTimer, (int) (25 / comboSpeedMultiplier));
        setupComboAnimation(2, attack2Combo, attack2ComboTimer, (int) (25 / comboSpeedMultiplier));
        setupComboAnimation(3, attack3Combo, attack3ComboTimer, (int) (28 / comboSpeedMultiplier));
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

    public float flapBlend(float partialTick) { return Mth.lerp(partialTick, flapBlendO, flapBlend); }

    public float spinBlend(float partialTick) { return Mth.lerp(partialTick, spinBlendO, spinBlend); }

    public float airPitch(float partialTick) { return Mth.lerp(partialTick, airPitchO, airPitch); }


    public float wingLag(float partialTick) { return Mth.lerp(partialTick, wingLagO, wingLag); }

    public float tipLag(float partialTick) { return Mth.lerp(partialTick, tipLagO, tipLag); }

    public float driftPitch(int level, float partialTick) { return Mth.lerp(partialTick, driftO[level][0], drift[level][0]); }

    public float driftYaw(int level, float partialTick) { return Mth.lerp(partialTick, driftO[level][1], drift[level][1]); }

    // ==================================================
    //                    ACCESSEURS
    // ==================================================

    @Override
    public void setVariant(OWEntity entity, int variant) {
        if (entity instanceof MantaEntity manta) {
            manta.setVariant(MantaVariant.byId(variant));
            manta.setInitialVariant(MantaVariant.byId(variant));
        }
    }

    public MantaVariant getVariant() {
        return MantaVariant.byId(this.getTypeVariant() & 255);
    }

    public void setVariant(MantaVariant variant) {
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

    public MantaVariant getInitialVariant() {
        return MantaVariant.byId(this.entityData.get(DATA_INITIAL_VARIANT));
    }

    public void setInitialVariant(MantaVariant variant) {
        this.entityData.set(DATA_INITIAL_VARIANT, variant.getId());
    }

    public MantaPart getPart(int bone) { return this.parts[bone]; }

    public boolean isSpinning() { return this.spinTick >= 0; }

    public int getSpinTick() { return this.spinTick; }

    public int getSpinChain() { return this.spinChain; }

    public float getSpinProgress() {
        if (isSpinning()) return 1f - Mth.clamp((float) this.spinTick / OWAttacksConstants.Manta.SPIN_TICKS, 0f, 1f);
        return this.spinWindow > 0 ? (float) this.spinWindow / OWAttacksConstants.Manta.SPIN_CHAIN_WINDOW : 0f;
    }

    public int getUltimateKillCount() { return this.entityData.get(ULTIMATE_KILL_COUNT); }

    public void setUltimateKillCount(int count) { this.entityData.set(ULTIMATE_KILL_COUNT, count); }

    public int getCastTick() { return this.entityData.get(CAST_TICK); }

    private void setCastTick(int tick) { this.entityData.set(CAST_TICK, tick); }

    public boolean isCastingVortex() { return getCastTick() > 0; }

    public int getVortexId() { return this.entityData.get(VORTEX_ID); }

    public boolean isVortexActive() { return getVortexId() != 0; }

    public boolean isVortexCollapsible() {
        return this.level().getEntity(getVortexId()) instanceof MantaVortexEntity active && active.canCollapse();
    }

    public boolean isStranded() {
        return !this.isInWater() && this.onGround();
    }

    public boolean isFleeing() { return this.fleeTicks > 0; }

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
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(DATA_INITIAL_VARIANT, tag.getInt("getInitialVariant"));
        this.entityData.set(VARIANT, tag.getInt("Variant"));
        this.foodGiven = tag.getInt("foodGiven");
        this.foodWanted = tag.getInt("foodWanted");
        this.setUltimateKillCount(tag.getInt("ultimateKillCount"));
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

    private class MantaFleeGoal extends Goal {

        private int repath = 0;

        private MantaFleeGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return isFleeing() && isInWater() && !isVehicle() && !isSitting() && !isKnockedOut();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void start() {
            this.repath = 0;
        }

        @Override
        public void tick() {
            if (--this.repath > 0 && !getNavigation().isDone()) return;
            this.repath = 20;
            Vec3 refuge = refuge();
            if (refuge != null) getNavigation().moveTo(refuge.x, refuge.y, refuge.z, FLEE_SPEED);
        }

        @Override
        public void stop() {
            getNavigation().stop();
        }

        private @Nullable Vec3 refuge() {
            LivingEntity threat = getLastHurtByMob();
            Vec3 away = threat != null ? position().subtract(threat.position()).multiply(1, 0, 1) : getLookAngle().multiply(1, 0, 1);
            if (away.lengthSqr() < 1.0E-3) away = getLookAngle().multiply(1, 0, 1);
            away = away.normalize();
            for (int attempt = 0; attempt < 10; attempt++) {
                Vec3 direction = away.yRot((getRandom().nextFloat() - 0.5f) * (0.6f + attempt * 0.25f));
                Vec3 spot = position().add(direction.scale(FLEE_DISTANCE - attempt)).add(0, getRandom().nextIntBetweenInclusive(-FLEE_HEIGHT, FLEE_HEIGHT / 2), 0);
                if (level().getFluidState(BlockPos.containing(spot)).is(FluidTags.WATER)) return spot;
            }
            return null;
        }
    }

    private static final int SPAWN_MIN_DEPTH = 4;

    public static boolean checkMantaSpawnRules(net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.animal.Animal> type, net.minecraft.world.level.ServerLevelAccessor level, net.minecraft.world.entity.MobSpawnType spawnType, net.minecraft.core.BlockPos pos, net.minecraft.util.RandomSource random) {
        return isOpenWaterSpawn(level, pos, SPAWN_MIN_DEPTH);
    }

    @Override
    public boolean checkSpawnRules(net.minecraft.world.level.LevelAccessor level, net.minecraft.world.entity.MobSpawnType spawnType) {
        return true;
    }
}
