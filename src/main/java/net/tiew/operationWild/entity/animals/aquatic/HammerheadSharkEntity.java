package net.tiew.operationWild.entity.animals.aquatic;

import net.tiew.operationWild.advancements.OWAdvancementAwards;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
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
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.goal.TryFindWaterGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.core.OWTags;
import net.tiew.operationWild.effect.OWEffects;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.OWWaterEntity;
import net.tiew.operationWild.entity.attacks.OWAttackIds;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import net.tiew.operationWild.entity.breakout.OWBreakLevel;
import net.tiew.operationWild.entity.config.IOWEntity;
import net.tiew.operationWild.entity.config.IOWRideable;
import net.tiew.operationWild.entity.config.IOWTamable;
import net.tiew.operationWild.entity.config.OWEntityConfig;
import net.tiew.operationWild.entity.goals.global.OWRoamSwimGoal;
import net.tiew.operationWild.entity.config.OWTargetLists;
import net.tiew.operationWild.entity.goals.global.OWAttackGoal;
import net.tiew.operationWild.entity.variants.HammerheadSharkVariant;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.networking.packets.to_client.OWAttackRejectedPacket;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.List;
import java.util.UUID;
import net.tiew.operationWild.entity.skin.OWSkinFx;

public class HammerheadSharkEntity extends OWWaterEntity implements IOWEntity, IOWTamable, IOWRideable {
    // ==================================================
    //              CONSTANTES PRINCIPALES
    // ==================================================

    public static final double TAMING_EXPERIENCE = 160.0;
    public static final int MAX_SOMNOLENCE = 3800;
    public static final int SOMNOLENCE_LOSS_INTERVAL = 2;
    public static final int SOMNOLENCE_LOSS_INTERVAL_ASLEEP = 4;
    public static final int FOOD_WANTED_MIN = 8;
    public static final int FOOD_WANTED_MAX = 12;
    public static final int ENTITY_COLOR = 0x767265;
    public static final int DEFAULT_SKIN_INDEX = 1;

    public static final double BASE_HEALTH = 38.0;
    public static final double BASE_DAMAGE = 8.0;
    public static final double BASE_SPEED = 0.2;

    public static final int DRIFT_LEVELS = 3;

    public static final int RESULT_NONE = 0;
    public static final int RESULT_FULFILLED = 1;
    public static final int RESULT_EXPIRED = 2;
    public static final int RESULT_ESCAPED = 3;
    public static final int RESULT_BROKEN = 4;
    public static final int RESULT_STOLEN = 5;

    private static final float MAX_VITAL_ENERGY = 330f;
    private static final double MODEL_ORIGIN_Y = 1.501;
    private static final double RIDER_SIT_DEPTH = 0.6;
    private static final Vector3f SEAT_IN_BODY = new Vector3f(0f, -9.5f / 16f, 11.5f / 16f);
    private static final Vector3f REST_SEAT = new Vector3f(0f, 7f / 16f, 11.5f / 16f);
    private static final Vector3f JAW_IN_HEAD = new Vector3f(0f, 0.5f / 16f, -10f / 16f);
    private static final Vector3f REST_JAW = new Vector3f(0f, 16.5f / 16f, -24f / 16f);
    private static final float ROTATION_SPEED = 0.12f;
    private static final float WILD_ROTATION_SPEED = 0.09f;
    private static final float PITCH_MAX_ANGLE = 50f;
    private static final float BANK_MAX_ANGLE = 40f;
    private static final float WILD_BANK_REFERENCE_YAW_RATE = 3.2f;
    private static final double WILD_CRUISE_SPEED = 0.12;
    private static final double WILD_RUN_SPEED = 0.2;
    private static final double WILD_MAX_SPEED = 0.4;
    private static final float SWIM_CYCLE_RATE = 1f / 30f;
    private static final float SWIM_FAST_CYCLE_RATE = 1f / 15f;
    private static final float FRENZY_CYCLE_FACTOR = 1.2f;
    private static final float AIR_PITCH_LIMIT = 65f;
    private static final float LAND_SPEED_FACTOR = 0.12f;
    private static final int SEDATION_WAKE_TICKS = 50;
    private static final int SIT_TRANSITION_TICKS = 20;
    private static final int AIR_LOSS_OUT_OF_WATER = 2;
    private static final int AIR_GAIN_IN_WATER = 6;
    private static final int DRY_OUT_DAMAGE_INTERVAL = 20;
    private static final float DRY_OUT_DAMAGE = 1f;
    private static final double SPLASH_MIN_SPEED = 0.18;
    private static final float DRIFT_HOLD = 1.7f;
    private static final float DRIFT_STIFF = 0.13f;
    private static final float DRIFT_DAMP = 0.42f;
    private static final float[] DRIFT_MAX_ANGLE = {0.6f, 1.05f, 1.5f};
    private static final float DRIFT_LIMIT = 2f;
    private static final float DRIFT_MAX_STEP = 0.22f;
    private static final float RUN_BLEND_RATE = 0.1f;
    private static final float SCAN_BLEND_RATE = 0.14f;
    private static final float FLOP_BLEND_RATE = 0.2f;
    private static final float FRENZY_BLEND_RATE = 0.08f;
    private static final int CONTRACT_POS_SYNC_INTERVAL = 10;
    private static final int CONTRACT_LOST_GRACE_TICKS = 60;
    private static final int CADENCE_REFRESH_INTERVAL = 4;
    private static final int RESULT_BITS = 3;
    private static final Vector3f BLOOD_COLOR = new Vector3f(0.52f, 0.02f, 0.03f);
    private static final Vector3f BLOOD_BRIGHT = new Vector3f(0.78f, 0.05f, 0.05f);

    private static final EntityDataAccessor<Integer> DATA_INITIAL_VARIANT = SynchedEntityData.defineId(HammerheadSharkEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> TRACKING = SynchedEntityData.defineId(HammerheadSharkEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> CONTRACT_TARGET = SynchedEntityData.defineId(HammerheadSharkEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> CONTRACT_END = SynchedEntityData.defineId(HammerheadSharkEntity.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<BlockPos> CONTRACT_POS = SynchedEntityData.defineId(HammerheadSharkEntity.class, EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Integer> CONTRACT_RESULT = SynchedEntityData.defineId(HammerheadSharkEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BOUNTY_POINTS = SynchedEntityData.defineId(HammerheadSharkEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FRENZY_POINTS = SynchedEntityData.defineId(HammerheadSharkEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Long> FRENZY_END = SynchedEntityData.defineId(HammerheadSharkEntity.class, EntityDataSerializers.LONG);
    private static final EntityDataAccessor<Float> CADENCE = SynchedEntityData.defineId(HammerheadSharkEntity.class, EntityDataSerializers.FLOAT);

    // ==================================================
    //             COMPTEURS ET ANIMATIONS
    // ==================================================

    public final AnimationState scanAnimationState = new AnimationState();
    public final AnimationState flopAnimationState = new AnimationState();

    // ==================================================
    //                VARIABLES PROPRES
    // ==================================================

    public volatile Matrix4f boneMatrix = null;
    public volatile Matrix4f jawMatrix = null;

    private @Nullable UUID contractId = null;
    private @Nullable LivingEntity contractTarget = null;
    private int contractTicks = 0;
    private int contractLostTicks = 0;
    private int contractLastHit = -10000;

    private float comboCadence = 1f;
    private float chaseBonus = 0f;
    private float frenzySpeedBonus = 0f;
    private int dryOutTicks = 0;

    private float runBlend, runBlendO;
    private float swimCycle, swimCycleO;
    private float scanBlend, scanBlendO;
    private float flopBlend, flopBlendO;
    private float frenzyBlend, frenzyBlendO;
    private float airPitch, airPitchO;
    private final float[][] drift = new float[DRIFT_LEVELS][2];
    private final float[][] driftO = new float[DRIFT_LEVELS][2];
    private final float[][] driftVelocity = new float[DRIFT_LEVELS][2];
    private float driftYawO = Float.NaN;
    private float driftPitchO = 0f;
    private boolean clientWasInWater = true;
    private double clientRise = 0.0;
    private boolean sedatedOnLand = false;

    // ==================================================
    //            INTELLIGENCE ARTIFICIELLE
    // ==================================================

    public HammerheadSharkEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
        this.moveControl = new OWSwimMoveControl(this);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
        this.lookControl = new SmoothSwimmingLookControl(this, 10);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, BASE_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, BASE_SPEED)
                .add(Attributes.FOLLOW_RANGE, 36.0D)
                .add(Attributes.ATTACK_DAMAGE, BASE_DAMAGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.45D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();

        this.goalSelector.addGoal(0, new TryFindWaterGoal(this));
        this.goalSelector.addGoal(2, new SharkAttackGoal());
        this.goalSelector.addGoal(8, new OWRoamSwimGoal(this, 1.0D, 10, 14, 6));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_INITIAL_VARIANT, -1);
        builder.define(TRACKING, false);
        builder.define(CONTRACT_TARGET, 0);
        builder.define(CONTRACT_END, 0L);
        builder.define(CONTRACT_POS, BlockPos.ZERO);
        builder.define(CONTRACT_RESULT, 0);
        builder.define(BOUNTY_POINTS, 0);
        builder.define(FRENZY_POINTS, 0);
        builder.define(FRENZY_END, 0L);
        builder.define(CADENCE, 1f);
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
        return 12f;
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
        return OWBreakLevel.WOOD;
    }

    @Override
    public int asleepSomnolenceLossInterval() {
        return SOMNOLENCE_LOSS_INTERVAL_ASLEEP;
    }

    @Override
    public void onSedationKnockOut() {
        stopTracking();
    }

    @Override
    public OWEntityConfig.Archetypes getArchetype() {
        return OWEntityConfig.Archetypes.ASSASSIN;
    }

    @Override
    public OWEntityConfig.Diet getDiet() {
        return OWEntityConfig.Diet.CARNIVOROUS;
    }

    @Override
    public OWEntityConfig.Temperament getTemperament() {
        return OWEntityConfig.Temperament.AGGRESSIVE;
    }

    @Override
    public List<Class<?>> getFavoriteTargets() {
        return OWTargetLists.HAMMERHEAD_SHARK;
    }

    @Override
    public float vehicleRunSpeedMultiplier() {
        return 2.5f;
    }

    @Override
    public float vehicleWalkSpeedMultiplier() {
        return 2.0f;
    }

    @Override
    public float vehicleComboSpeedMultiplier() {
        return -1f;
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
        return 0.45f;
    }

    @Override
    public Item acceptSaddle() {
        return OWItems.HAMMERHEAD_SHARK_SADDLE.get();
    }

    @Override
    public ResourceLocation getTamingAdvancement() {
        return OWAdvancements.HAMMERHEAD_SHARK_TAMED_ADVANCEMENT;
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
        return this.isVehicle() ? ROTATION_SPEED : WILD_ROTATION_SPEED;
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
        int result = getContractResult();
        return result == RESULT_FULFILLED || result == RESULT_STOLEN
                ? OWAttacksConstants.HammerheadShark.CONTRACT_COOLDOWN_TICKS
                : OWAttacksConstants.HammerheadShark.CONTRACT_FAILED_COOLDOWN_TICKS;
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
        return this.isTame() ? 80 : 30;
    }

    @Override
    protected double wildCruiseSpeed() {
        return (this.isRunning() ? WILD_RUN_SPEED : WILD_CRUISE_SPEED) * (1.0 + this.chaseBonus) * (1.0 + this.frenzySpeedBonus);
    }

    @Override
    protected double wildMaxSpeed() {
        return WILD_MAX_SPEED * (1.0 + this.chaseBonus) * (1.0 + this.frenzySpeedBonus);
    }

    @Override
    public float getSwimSpeed() {
        return this.getSpeed() * 11;
    }

    @Override
    public float getSpeed() {
        return super.getSpeed() * (1f + this.chaseBonus) * (1f + this.frenzySpeedBonus);
    }

    @Override
    public float getCombatDamage() {
        return super.getCombatDamage() * (1f + frenzyDamageBonus());
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
        return OWEntityRegistry.HAMMERHEAD_SHARK.get().create(serverLevel);
    }

    @Override
    public boolean isFood(ItemStack itemStack) {
        return itemStack.is(OWTags.Items.HAMMERHEAD_SHARK_FOOD);
    }

    @Override
    public Item favoriteFoodTier2() {
        return Items.PUFFERFISH;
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
        return SoundEvents.GUARDIAN_HURT_LAND;
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return SoundEvents.GUARDIAN_DEATH_LAND;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.7f;
    }

    @Override
    protected float getSoundVolume() {
        return 0.7f;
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

        refreshCombatBonuses();
        this.comboSpeedMultiplier = this.comboCadence;
        boolean finisher = this.getComboAttack() == 3;
        createCombo(comboTicks(OWAttacksConstants.HammerheadShark.COMBO_TIME_MAX), comboHitTick(), SoundEvents.PLAYER_ATTACK_SWEEP,
                OWAttacksConstants.HammerheadShark.COMBO_WIDTH, OWAttacksConstants.HammerheadShark.COMBO_HEIGHT,
                OWAttacksConstants.HammerheadShark.COMBO_REACH, false,
                finisher ? OWAttacksConstants.HammerheadShark.COMBO_FINISHER_KNOCKBACK : OWAttacksConstants.HammerheadShark.COMBO_KNOCKBACK);
        setTamingPercentage(this.foodGiven, this.foodWanted);

        if (this.isInResurrection()) this.setSleeping(true);

        // ------------ FONCTIONNEMENT PROPRE ------------

        if (this.level() instanceof ServerLevel serverLevel) {
            if (!this.isVehicle()) this.setRunning(this.getTarget() != null || this.getState() == 2);
            tickTracking();
            tickContract(serverLevel);
            tickFrenzy(serverLevel);
        } else {
            tickClientBlends();
            tickClientDrift();
            tickClientWater();
            tickClientFrenzy();
            setupAnimationState();
        }
    }

    private void refreshCombatBonuses() {
        if (!this.level().isClientSide() && this.tickCount % CADENCE_REFRESH_INTERVAL == 0) {
            float cadence = 1f + frenzyCadenceBonus();
            LivingEntity target = getContractTargetEntity();
            if (target != null && this.distanceTo(target) <= OWAttacksConstants.HammerheadShark.CONTRACT_CADENCE_RANGE) {
                cadence += OWAttacksConstants.HammerheadShark.CONTRACT_CADENCE;
            }
            if (Math.abs(cadence - this.entityData.get(CADENCE)) > 0.01f) this.entityData.set(CADENCE, cadence);
        }
        if (!this.isCombo() || this.attackTimer == 0) this.comboCadence = this.entityData.get(CADENCE);

        this.frenzySpeedBonus = isFrenzied()
                ? OWAttacksConstants.HammerheadShark.FRENZY_SPEED_BASE + OWAttacksConstants.HammerheadShark.FRENZY_SPEED_PER_POINT * getFrenzyPoints()
                : 0f;
        this.chaseBonus = isChasingContract() ? OWAttacksConstants.HammerheadShark.CONTRACT_SPEED : 0f;
    }

    private boolean isChasingContract() {
        if (!hasContract()) return false;
        Vec3 toTarget = getContractPosition(1f).subtract(this.position());
        if (toTarget.lengthSqr() < 1.0E-4) return true;
        Vec3 heading = Vec3.directionFromRotation(this.isInWater() ? this.getXRot() : 0f, this.getYRot());
        return heading.dot(toTarget.normalize()) >= OWAttacksConstants.HammerheadShark.CONTRACT_CHASE_DOT;
    }

    private int comboTicks(int base) {
        return Math.max(2, Math.round(base / this.comboCadence));
    }

    private int comboHitTick() {
        return comboTicks(OWAttacksConstants.HammerheadShark.COMBO_TIME_TO_HIT);
    }

    @Override
    public int comboCardMaxTimer() {
        return comboHitTick() + 2;
    }

    @Override
    public void applyComboModification(int timeToHit) {
        super.applyComboModification(timeToHit);
        if (attackTimer != timeToHit || !(this.level() instanceof ServerLevel level)) return;

        boolean finisher = this.getComboAttack() == 3;
        Vec3 jaw = jawPosition();
        level.sendParticles(OWSkinFx.tint(this, ParticleTypes.BUBBLE), jaw.x, jaw.y, jaw.z, finisher ? 20 : 10, 0.4, 0.3, 0.4, 0.1);
        level.playSound(null, jaw.x, jaw.y, jaw.z, SoundEvents.FOX_BITE, SoundSource.NEUTRAL, 0.9f, finisher ? 0.55f : 0.75f + this.random.nextFloat() * 0.1f);
        for (LivingEntity victim : this.lastAttackHitEntities) {
            spillBlood(level, victim, finisher ? 16 : 7);
            if (finisher || isFrenzied()) {
                victim.addEffect(new MobEffectInstance(OWEffects.BLEEDING_EFFECT.getDelegate(),
                        OWAttacksConstants.HammerheadShark.BLEEDING_TICKS, OWAttacksConstants.HammerheadShark.BLEEDING_AMPLIFIER), this);
            }
        }
        if (finisher && !this.lastAttackHitEntities.isEmpty()) {
            level.playSound(null, jaw.x, jaw.y, jaw.z, SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.NEUTRAL, 0.8f, 0.65f);
        }
    }

    private void spillBlood(ServerLevel level, LivingEntity victim, int count) {
        Vec3 at = victim.getBoundingBox().getCenter();
        double spread = victim.getBbWidth() * 0.35;
        level.sendParticles(new DustParticleOptions(BLOOD_COLOR, 1.3f), at.x, at.y, at.z, count, spread, victim.getBbHeight() * 0.25, spread, 0.02);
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
        if (hurt && !this.level().isClientSide() && !this.isTame() && this.isSitting()) this.setSitting(false);
        return hurt;
    }

    @Override
    public boolean killedEntity(ServerLevel level, LivingEntity target) {
        if (isFrenzied()) extendFrenzy(level);
        return super.killedEntity(level, target);
    }

    @Override
    public void die(DamageSource damageSource) {
        stopTracking();
        if (!this.level().isClientSide()) clearContract();
        super.die(damageSource);
        if (!this.level().isClientSide() && this.isSaddled()) this.spawnAtLocation(acceptSaddle());
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        if (entity instanceof HammerheadSharkEntity other && !other.isTame() && !this.isTame()) return true;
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
        return super.canStartCombo() && !isStranded();
    }

    @Override
    public boolean canUseUltimate() {
        return super.canUseUltimate() && !isStranded() && !isFrenzied();
    }

    @Override
    public void setCombo(boolean isCombo, int numberOfAttacks) {
        if (isCombo && !canStartCombo()) return;
        super.setCombo(isCombo, numberOfAttacks);
    }

    @Override
    public float getRiddenSpeedVehicle(Player player) {
        float speed = super.getRiddenSpeedVehicle(player);
        return !this.isInWater() && this.onGround() ? speed * LAND_SPEED_FACTOR : speed;
    }

    // ------------ CONTRAT ------------

    public boolean canTrack() {
        return !hasContract() && !isStranded() && !this.isSitting() && !this.isKnockedOut() && !this.isSleeping()
                && !this.isAttackLocked() && this.isAlive();
    }

    public boolean hasContractEnergy() {
        return getVitalEnergy() <= getVitalEnergyCapacity() - OWAttacksConstants.HammerheadShark.CONTRACT_ENERGY;
    }

    public boolean isBountyCandidate(@Nullable Entity entity) {
        if (!(entity instanceof LivingEntity living) || !living.isAlive() || living instanceof ArmorStand) return false;
        if (living.getMaxHealth() < OWAttacksConstants.HammerheadShark.CONTRACT_MIN_HEALTH || living.isInvisible()) return false;
        if (!(living instanceof Player) && !living.getType().canSummon()) return false;
        return !isSparedByAttacks(living);
    }

    public void startTracking() {
        if (this.level().isClientSide() || isSecondaryOnCooldown() || !canTrack() || !(this.getControllingPassenger() instanceof Player)) return;
        this.entityData.set(TRACKING, true);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.CONDUIT_AMBIENT_SHORT, SoundSource.NEUTRAL, 0.8f, 1.5f);
    }

    public void stopTracking() {
        if (!this.level().isClientSide() && isTracking()) this.entityData.set(TRACKING, false);
    }

    private void tickTracking() {
        if (!isTracking()) return;
        if (!canTrack() || !(this.getControllingPassenger() instanceof Player)) stopTracking();
    }

    public void signContract(int targetId) {
        if (this.level().isClientSide()) return;
        stopTracking();
        Entity target = this.level().getEntity(targetId);
        boolean valid = !isSecondaryOnCooldown() && canTrack() && this.getControllingPassenger() instanceof Player
                && isBountyCandidate(target)
                && this.distanceTo(target) <= OWAttacksConstants.HammerheadShark.CONTRACT_RANGE + OWAttacksConstants.HammerheadShark.CONTRACT_RANGE_TOLERANCE;
        if (!valid) {
            rejectContract();
            return;
        }
        if (!hasContractEnergy()) {
            canShowVitalEnergyLack = true;
            rejectContract();
            return;
        }
        setVitalEnergy(getVitalEnergy() + OWAttacksConstants.HammerheadShark.CONTRACT_ENERGY);
        beginContract((LivingEntity) target, OWAttacksConstants.HammerheadShark.CONTRACT_TICKS);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.BOOK_PAGE_TURN, SoundSource.NEUTRAL, 1.2f, 0.8f);
    }

    private void rejectContract() {
        if (this.getControllingPassenger() instanceof ServerPlayer player) {
            PacketDistributor.sendToPlayer(player, new OWAttackRejectedPacket(this.getId(), OWAttackIds.HAMMERHEAD_CONTRACT));
        }
    }

    private void beginContract(LivingEntity target, int ticks) {
        this.contractId = target.getUUID();
        this.contractTarget = target;
        this.contractTicks = ticks;
        this.contractLostTicks = 0;
        this.contractLastHit = -10000;
        this.entityData.set(CONTRACT_END, this.level().getGameTime() + ticks);
        this.entityData.set(CONTRACT_POS, target.blockPosition());
        this.entityData.set(CONTRACT_TARGET, target.getId());
    }

    public void breakContract() {
        if (!this.level().isClientSide() && hasContract()) endContract(RESULT_BROKEN);
    }

    private void tickContract(ServerLevel level) {
        if (this.contractId == null) return;
        LivingEntity target = resolveContractTarget(level);
        if (target == null) {
            if (++this.contractLostTicks > CONTRACT_LOST_GRACE_TICKS) endContract(RESULT_ESCAPED);
            else if (--this.contractTicks <= 0) endContract(RESULT_EXPIRED);
            return;
        }
        this.contractLostTicks = 0;
        if (target.isDeadOrDying()) {
            boolean ours = this.tickCount - this.contractLastHit <= OWAttacksConstants.HammerheadShark.CONTRACT_CREDIT_TICKS;
            endContract(ours ? RESULT_FULFILLED : RESULT_STOLEN);
            return;
        }
        if (this.entityData.get(CONTRACT_TARGET) != target.getId()) this.entityData.set(CONTRACT_TARGET, target.getId());
        if (this.tickCount % CONTRACT_POS_SYNC_INTERVAL == 0) this.entityData.set(CONTRACT_POS, target.blockPosition());

        if (this.distanceTo(target) > OWAttacksConstants.HammerheadShark.CONTRACT_MAX_DISTANCE) endContract(RESULT_ESCAPED);
        else if (--this.contractTicks <= 0) endContract(RESULT_EXPIRED);
        else if (this.tickCount % 20 == 0) pursueContract(target);
    }

    private void pursueContract(LivingEntity target) {
        if (this.isVehicle() || !this.isTame() || this.isSitting() || this.getTarget() != null) return;
        if (this.isInWater() && target.isInWater()) this.setTarget(target);
    }

    private @Nullable LivingEntity resolveContractTarget(ServerLevel level) {
        if (this.contractTarget != null && (!this.contractTarget.isRemoved() || this.contractTarget.isDeadOrDying())) {
            return this.contractTarget.level() == level ? this.contractTarget : null;
        }
        this.contractTarget = level.getEntity(this.contractId) instanceof LivingEntity living ? living : null;
        return this.contractTarget;
    }

    private void endContract(int result) {
        Player rider = this.getControllingPassenger() instanceof Player player ? player : null;
        LivingEntity target = this.contractTarget;
        clearContract();
        int serial = (this.entityData.get(CONTRACT_RESULT) >> RESULT_BITS) + 1;
        this.entityData.set(CONTRACT_RESULT, (serial << RESULT_BITS) | result);
        setSecondaryCooldown(getSecondaryCooldownDuration());
        if (this.getTarget() != null && this.getTarget() == target) this.setTarget(null);
        if (result != RESULT_FULFILLED || !(this.level() instanceof ServerLevel level)) return;

        OWAdvancementAwards.grant(rider != null ? rider : this.getOwner(), OWAdvancements.CONTRACT_FULFILLED);
        setBountyPoints(getBountyPoints() + 1);
        if (target != null) spillBlood(level, target, 30);
        Vec3 at = rider != null ? rider.position() : this.position();
        level.playSound(null, at.x, at.y, at.z, SoundEvents.PLAYER_LEVELUP, SoundSource.NEUTRAL, 0.6f, 0.7f);
    }

    private void clearContract() {
        this.contractId = null;
        this.contractTarget = null;
        this.contractTicks = 0;
        this.contractLostTicks = 0;
        this.entityData.set(CONTRACT_TARGET, 0);
        this.entityData.set(CONTRACT_END, 0L);
    }

    public boolean isContractTarget(@Nullable Entity entity) {
        return entity != null && this.contractId != null && this.contractId.equals(entity.getUUID());
    }

    public void onContractTargetBitten(float dealt) {
        creditContractHit();
        if (dealt > 0f) this.heal(dealt * OWAttacksConstants.HammerheadShark.CONTRACT_LIFESTEAL);
    }

    public void creditContractHit() {
        this.contractLastHit = this.tickCount;
    }

    // ------------ FRÉNÉSIE DE SANG ------------

    public boolean activateFrenzy() {
        if (this.level().isClientSide() || isFrenzied()) return false;
        int points = getBountyPoints();
        if (points <= 0 || this.isSitting() || this.isKnockedOut() || isStranded()) return false;
        if (this.isCombo()) {
            resetCombo(0);
            actualAttackNumber = 0;
        }
        stopTracking();
        setBountyPoints(0);
        beginFrenzy(points, frenzyDuration(points));
        burstBlood(points);
        return true;
    }

    private void beginFrenzy(int points, int ticks) {
        this.entityData.set(FRENZY_END, this.level().getGameTime() + ticks);
        this.entityData.set(FRENZY_POINTS, points);
    }

    public static int frenzyDuration(int points) {
        return OWAttacksConstants.HammerheadShark.FRENZY_BASE_TICKS + OWAttacksConstants.HammerheadShark.FRENZY_TICKS_PER_POINT * points;
    }

    private void extendFrenzy(ServerLevel level) {
        this.entityData.set(FRENZY_END, this.entityData.get(FRENZY_END) + OWAttacksConstants.HammerheadShark.FRENZY_KILL_TICKS);
        Vec3 jaw = jawPosition();
        level.sendParticles(new DustParticleOptions(BLOOD_BRIGHT, 1.6f), jaw.x, jaw.y, jaw.z, 24, 0.6, 0.4, 0.6, 0.05);
        level.playSound(null, jaw.x, jaw.y, jaw.z, SoundEvents.WARDEN_HEARTBEAT, SoundSource.NEUTRAL, 1.6f, 1.5f);
    }

    private void burstBlood(int points) {
        if (!(this.level() instanceof ServerLevel level)) return;
        Vec3 center = this.getBoundingBox().getCenter();
        int count = 50 + points * 12;
        double spread = 0.9 + points * 0.12;
        level.sendParticles(new DustParticleOptions(BLOOD_COLOR, 1.6f), center.x, center.y, center.z, count, spread, spread * 0.6, spread, 0.05);
        level.sendParticles(new DustParticleOptions(BLOOD_BRIGHT, 1.4f), center.x, center.y, center.z, count / 2, spread * 1.3, spread * 0.8, spread * 1.3, 0.1);
        level.sendParticles(OWSkinFx.tint(this, ParticleTypes.BUBBLE), center.x, center.y, center.z, 40, spread, spread * 0.6, spread, 0.25);
        level.playSound(null, center.x, center.y, center.z, SoundEvents.ELDER_GUARDIAN_CURSE, SoundSource.NEUTRAL, 0.55f, 0.6f);
        level.playSound(null, center.x, center.y, center.z, SoundEvents.RAVAGER_ROAR, SoundSource.NEUTRAL, 1.2f, 1.25f - points * 0.03f);
    }

    private void tickFrenzy(ServerLevel level) {
        if (!isFrenzied()) return;
        if (level.getGameTime() < this.entityData.get(FRENZY_END) && !this.isKnockedOut()) return;
        this.entityData.set(FRENZY_POINTS, 0);
        this.entityData.set(FRENZY_END, 0L);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.CONDUIT_DEACTIVATE, SoundSource.NEUTRAL, 0.9f, 0.7f);
    }

    private float frenzyBonus(float base, float perPoint) {
        return isFrenzied() ? base + perPoint * getFrenzyPoints() : 0f;
    }

    private float frenzyDamageBonus() {
        return frenzyBonus(OWAttacksConstants.HammerheadShark.FRENZY_DAMAGE_BASE, OWAttacksConstants.HammerheadShark.FRENZY_DAMAGE_PER_POINT);
    }

    private float frenzyCadenceBonus() {
        return frenzyBonus(OWAttacksConstants.HammerheadShark.FRENZY_CADENCE_BASE, OWAttacksConstants.HammerheadShark.FRENZY_CADENCE_PER_POINT);
    }

    public float frenzyResistance() {
        return frenzyBonus(OWAttacksConstants.HammerheadShark.FRENZY_RESISTANCE_BASE, OWAttacksConstants.HammerheadShark.FRENZY_RESISTANCE_PER_POINT);
    }

    // ------------ RENDU CÔTÉ CLIENT ------------

    private void tickClientBlends() {
        runBlendO = runBlend;
        runBlend = Mth.approach(runBlend, this.isRunning() || this.getState() == 2 ? 1f : 0f, RUN_BLEND_RATE);

        swimCycleO = swimCycle;
        swimCycle += Mth.lerp(runBlend, SWIM_CYCLE_RATE, SWIM_FAST_CYCLE_RATE) * (isFrenzied() ? FRENZY_CYCLE_FACTOR : 1f);
        if (swimCycle >= 1f) {
            swimCycle -= 1f;
            swimCycleO -= 1f;
        }

        scanBlendO = scanBlend;
        scanBlend = Mth.approach(scanBlend, isTracking() ? 1f : 0f, SCAN_BLEND_RATE);

        flopBlendO = flopBlend;
        flopBlend = Mth.approach(flopBlend, isStranded() && !this.isKnockedOut() && !this.isSitting() ? 1f : 0f, FLOP_BLEND_RATE);

        frenzyBlendO = frenzyBlend;
        frenzyBlend = Mth.approach(frenzyBlend, isFrenzied() ? 1f : 0f, FRENZY_BLEND_RATE);

        if (!this.isKnockedOut()) this.sedatedOnLand = !this.isInWater();

        double dx = this.getX() - this.xOld;
        double dy = this.getY() - this.yOld;
        double dz = this.getZ() - this.zOld;
        double speed = Math.min(Math.sqrt(dx * dx + dy * dy + dz * dz), 2.0);

        airPitchO = airPitch;
        boolean flying = !this.isInWater() && !this.onGround() && speed > 0.1 && !this.isKnockedOut();
        float wanted = flying ? Mth.clamp((float) Math.toDegrees(Math.atan2(-dy, Math.sqrt(dx * dx + dz * dz))), -AIR_PITCH_LIMIT, AIR_PITCH_LIMIT) : 0f;
        airPitch += (wanted - airPitch) * (flying ? 0.3f : 0.2f);
    }

    private static float softLimit(float angle, float limit) {
        return limit * (float) Math.tanh(angle / limit);
    }

    private void tickClientDrift() {
        float yaw = this.yBodyRot;
        float pitch = this.getRidePitch(1f);
        float stepYaw = 0f;
        float stepPitch = 0f;
        if (!Float.isNaN(this.driftYawO)) {
            stepYaw = Mth.clamp(Mth.wrapDegrees(yaw - this.driftYawO) * Mth.DEG_TO_RAD, -DRIFT_MAX_STEP, DRIFT_MAX_STEP);
            stepPitch = Mth.clamp((pitch - this.driftPitchO) * Mth.DEG_TO_RAD, -DRIFT_MAX_STEP, DRIFT_MAX_STEP);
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
            angle[0] -= stepPitch * DRIFT_HOLD;
            angle[1] -= stepYaw * DRIFT_HOLD;
            velocity[0] = velocity[0] * (1f - DRIFT_DAMP) + (parentPitch - angle[0]) * DRIFT_STIFF;
            velocity[1] = velocity[1] * (1f - DRIFT_DAMP) + (parentYaw - angle[1]) * DRIFT_STIFF;
            angle[0] = Mth.clamp(angle[0] + velocity[0], -DRIFT_LIMIT, DRIFT_LIMIT);
            angle[1] = Mth.clamp(angle[1] + velocity[1], -DRIFT_LIMIT, DRIFT_LIMIT);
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
        }
        clientWasInWater = inWater;
        clientRise = rise;
    }

    private void splashSurface(boolean entering, float force) {
        double surface = surfaceY();
        int count = (int) (30 + 60 * force);
        for (int i = 0; i < count; i++) {
            double angle = this.random.nextDouble() * Math.PI * 2.0;
            double distance = 0.4 + this.random.nextDouble() * 1.7;
            double x = this.getX() + Math.cos(angle) * distance;
            double z = this.getZ() + Math.sin(angle) * distance;
            double lift = (0.15 + this.random.nextDouble() * 0.4) * force;
            this.level().addParticle(OWSkinFx.tint(this, ParticleTypes.SPLASH), x, surface + 0.1, z, Math.cos(angle) * 0.2, lift, Math.sin(angle) * 0.2);
            if (i % 2 == 0) this.level().addParticle(OWSkinFx.tint(this, ParticleTypes.BUBBLE_POP), x, surface + 0.15 + lift, z, Math.cos(angle) * 0.04, 0.02, Math.sin(angle) * 0.04);
            if (entering && i % 2 == 0) this.level().addParticle(OWSkinFx.tint(this, ParticleTypes.BUBBLE), x, surface - 0.4 - this.random.nextDouble(), z, 0, -0.15, 0);
        }
        this.level().playLocalSound(this.getX(), surface, this.getZ(), entering ? SoundEvents.PLAYER_SPLASH_HIGH_SPEED : SoundEvents.DOLPHIN_JUMP,
                SoundSource.NEUTRAL, 0.5f + 0.5f * force, 0.8f + this.random.nextFloat() * 0.2f, false);
    }

    private double surfaceY() {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = Mth.floor(this.getY()) + 2; y >= Mth.floor(this.getY()) - 4; y--) {
            pos.set(this.getBlockX(), y, this.getBlockZ());
            if (this.level().getFluidState(pos).is(FluidTags.WATER)) return y + this.level().getFluidState(pos).getHeight(this.level(), pos);
        }
        return this.getY();
    }

    private void tickClientFrenzy() {
        if (!isFrenzied()) return;
        int points = getFrenzyPoints();
        double dx = this.getX() - this.xOld;
        double dy = this.getY() - this.yOld;
        double dz = this.getZ() - this.zOld;
        double moved = Math.sqrt(dx * dx + dy * dy + dz * dz);
        int count = 1 + points / 3 + (moved > 0.2 ? 1 + points / 4 : 0);
        float size = 1.0f + points * 0.09f;
        Vec3 back = Vec3.directionFromRotation(this.getXRot(), this.yBodyRot).scale(-1.0);
        double length = 1.2 + this.getBbWidth();

        for (int i = 0; i < count; i++) {
            double along = this.random.nextDouble() * length;
            double x = this.getX() + back.x * along + (this.random.nextDouble() - 0.5) * this.getBbWidth() * 0.8 - dx * this.random.nextDouble();
            double y = this.getY() + this.getBbHeight() * (0.25 + this.random.nextDouble() * 0.55) + back.y * along - dy * this.random.nextDouble();
            double z = this.getZ() + back.z * along + (this.random.nextDouble() - 0.5) * this.getBbWidth() * 0.8 - dz * this.random.nextDouble();
            this.level().addParticle(new DustParticleOptions(this.random.nextInt(3) == 0 ? BLOOD_BRIGHT : BLOOD_COLOR, size), x, y, z, 0, 0.005, 0);
        }
        if (this.tickCount % 3 == 0) {
            Vec3 jaw = jawPosition();
            this.level().addParticle(new DustParticleOptions(BLOOD_BRIGHT, 0.8f + points * 0.05f),
                    jaw.x + (this.random.nextDouble() - 0.5) * 0.6, jaw.y, jaw.z + (this.random.nextDouble() - 0.5) * 0.6, 0, -0.03, 0);
        }
    }

    public Vec3 jawPosition() {
        Matrix4f jaw = this.level().isClientSide() ? this.jawMatrix : null;
        return modelToWorld(jaw != null ? jaw.transformPosition(new Vector3f(JAW_IN_HEAD)) : new Vector3f(REST_JAW));
    }

    public Vec3 modelToWorld(Vector3f model) {
        double scale = this.modelRenderScale();
        double yaw = Math.toRadians(this.yBodyRot);
        double cos = Math.cos(yaw);
        double sin = Math.sin(yaw);
        return this.position().add((model.x * cos + model.z * sin) * scale, (MODEL_ORIGIN_Y - model.y) * scale, (model.x * sin - model.z * cos) * scale);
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
            this.setVariant(roll < 45 ? HammerheadSharkVariant.DEFAULT : roll < 80 ? HammerheadSharkVariant.GREY : HammerheadSharkVariant.BLUE);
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
        if (scanBlend > 0f) this.scanAnimationState.startIfStopped(this.tickCount);
        else this.scanAnimationState.stop();
        if (flopBlend > 0f) this.flopAnimationState.startIfStopped(this.tickCount);
        else this.flopAnimationState.stop();
        setupComboAnimations();
    }

    private void setupComboAnimations() {
        setupComboAnimation(1, attack1Combo, attack1ComboTimer, (int) (25 / comboSpeedMultiplier));
        setupComboAnimation(2, attack2Combo, attack2ComboTimer, (int) (25 / comboSpeedMultiplier));
        setupComboAnimation(3, attack3Combo, attack3ComboTimer, (int) (27 / comboSpeedMultiplier));
    }

    private void setupComboAnimation(int comboNumber, AnimationState animationState, int timer, int maxTimer) {
        timer = tickComboAnimation(comboNumber, animationState, timer, maxTimer, this.isCombo(comboNumber));

        switch (comboNumber) {
            case 1: attack1ComboTimer = timer; break;
            case 2: attack2ComboTimer = timer; break;
            case 3: attack3ComboTimer = timer; break;
        }
    }

    public float swimCycle(float partialTick) { return Mth.positiveModulo(Mth.lerp(partialTick, swimCycleO, swimCycle), 1f); }
    public float runBlend(float partialTick) { return Mth.lerp(partialTick, runBlendO, runBlend); }

    public float scanBlend(float partialTick) { return Mth.lerp(partialTick, scanBlendO, scanBlend); }

    public float flopBlend(float partialTick) { return Mth.lerp(partialTick, flopBlendO, flopBlend); }

    public float frenzyBlend(float partialTick) { return Mth.lerp(partialTick, frenzyBlendO, frenzyBlend); }

    public float airPitch(float partialTick) { return Mth.lerp(partialTick, airPitchO, airPitch); }

    public float driftPitch(int level, float partialTick) { return softLimit(Mth.lerp(partialTick, driftO[level][0], drift[level][0]), DRIFT_MAX_ANGLE[level]); }

    public float driftYaw(int level, float partialTick) { return softLimit(Mth.lerp(partialTick, driftO[level][1], drift[level][1]), DRIFT_MAX_ANGLE[level]); }

    public boolean isSedatedOnLand() { return this.sedatedOnLand; }

    // ==================================================
    //                    ACCESSEURS
    // ==================================================

    @Override
    public void setVariant(OWEntity entity, int variant) {
        if (entity instanceof HammerheadSharkEntity shark) {
            shark.setVariant(HammerheadSharkVariant.byId(variant));
            shark.setInitialVariant(HammerheadSharkVariant.byId(variant));
        }
    }

    public HammerheadSharkVariant getVariant() {
        return HammerheadSharkVariant.byId(this.getTypeVariant() & 255);
    }

    public void setVariant(HammerheadSharkVariant variant) {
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

    public HammerheadSharkVariant getInitialVariant() {
        return HammerheadSharkVariant.byId(this.entityData.get(DATA_INITIAL_VARIANT));
    }

    public void setInitialVariant(HammerheadSharkVariant variant) {
        this.entityData.set(DATA_INITIAL_VARIANT, variant.getId());
    }

    public boolean isTracking() { return this.entityData.get(TRACKING); }

    public boolean hasContract() {
        return this.level().isClientSide() ? this.entityData.get(CONTRACT_TARGET) != 0 : this.contractId != null;
    }

    public int getContractTargetId() { return this.entityData.get(CONTRACT_TARGET); }

    public @Nullable LivingEntity getContractTargetEntity() {
        if (!this.level().isClientSide()) return this.contractTarget;
        return hasContract() && this.level().getEntity(getContractTargetId()) instanceof LivingEntity living ? living : null;
    }

    public Vec3 getContractPosition(float partialTick) {
        LivingEntity target = getContractTargetEntity();
        return target != null ? target.getPosition(partialTick) : Vec3.atCenterOf(this.entityData.get(CONTRACT_POS));
    }

    public int getContractRemaining() {
        return (int) Mth.clamp(this.entityData.get(CONTRACT_END) - this.level().getGameTime(), 0L, OWAttacksConstants.HammerheadShark.CONTRACT_TICKS);
    }

    public int getContractResult() { return this.entityData.get(CONTRACT_RESULT) & ((1 << RESULT_BITS) - 1); }

    public int getContractSerial() { return this.entityData.get(CONTRACT_RESULT) >> RESULT_BITS; }

    public int getBountyPoints() { return this.entityData.get(BOUNTY_POINTS); }

    public void setBountyPoints(int points) {
        this.entityData.set(BOUNTY_POINTS, Mth.clamp(points, 0, OWAttacksConstants.HammerheadShark.FRENZY_MAX_POINTS));
    }

    public int getFrenzyPoints() { return this.entityData.get(FRENZY_POINTS); }

    public boolean isFrenzied() { return this.entityData.get(FRENZY_POINTS) > 0; }

    public int getFrenzyRemaining() { return (int) Math.max(0L, this.entityData.get(FRENZY_END) - this.level().getGameTime()); }

    public float getFrenzyRatio() {
        return isFrenzied() ? Mth.clamp((float) getFrenzyRemaining() / frenzyDuration(getFrenzyPoints()), 0f, 1f) : 0f;
    }

    public boolean isStranded() {
        return !this.isInWater() && this.onGround();
    }

    // ==================================================
    //               DONNÉES SAUVEGARDÉES

    @Override
    public void onStunned() {
        super.onStunned();
        stopTracking();
    }

    // ==================================================

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("getInitialVariant", this.getInitialVariant().getId());
        tag.putInt("Variant", this.getTypeVariant());
        tag.putInt("foodGiven", this.foodGiven);
        tag.putInt("foodWanted", this.foodWanted);
        tag.putInt("bountyPoints", this.getBountyPoints());
        if (this.contractId != null) {
            tag.putUUID("contractTarget", this.contractId);
            tag.putInt("contractTicks", this.contractTicks);
        }
        if (isFrenzied()) {
            tag.putInt("frenzyPoints", this.getFrenzyPoints());
            tag.putInt("frenzyTicks", this.getFrenzyRemaining());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(DATA_INITIAL_VARIANT, tag.getInt("getInitialVariant"));
        this.entityData.set(VARIANT, tag.getInt("Variant"));
        this.foodGiven = tag.getInt("foodGiven");
        this.foodWanted = tag.getInt("foodWanted");
        this.setBountyPoints(tag.getInt("bountyPoints"));
        if (tag.hasUUID("contractTarget")) {
            this.contractId = tag.getUUID("contractTarget");
            this.contractTicks = tag.getInt("contractTicks");
            this.entityData.set(CONTRACT_END, this.level().getGameTime() + this.contractTicks);
        }
        if (tag.getInt("frenzyPoints") > 0) beginFrenzy(tag.getInt("frenzyPoints"), tag.getInt("frenzyTicks"));
        if (this.getSkinIndex() != 0) { this.nbtRestoring = true; this.changeSkin(this.getSkinIndex(), false); this.nbtRestoring = false; }
    }

    @Override
    protected int getDefaultSkinIndex() { return DEFAULT_SKIN_INDEX; }

    @Override
    protected int experienceRewardMin() {
        return 4;
    }

    @Override
    protected int experienceRewardMax() {
        return 8;
    }

    private class SharkAttackGoal extends OWAttackGoal {

        private SharkAttackGoal() {
            super(HammerheadSharkEntity.this, HammerheadSharkEntity.this.getSpeed() * 11f, 14, OWAttacksConstants.HammerheadShark.MELEE_REACH, false);
        }

        @Override
        public boolean canUse() {
            return canHunt() && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return canHunt() && super.canContinueToUse();
        }

        private boolean canHunt() {
            return isInWater() && !isVehicle() && !isSitting() && !isKnockedOut() && !isSedatedFleeing();
        }
    }

    private static final int SPAWN_MIN_DEPTH = 5;

    public static boolean checkHammerheadSpawnRules(net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.animal.Animal> type, net.minecraft.world.level.ServerLevelAccessor level, net.minecraft.world.entity.MobSpawnType spawnType, net.minecraft.core.BlockPos pos, net.minecraft.util.RandomSource random) {
        return isOpenWaterSpawn(level, pos, SPAWN_MIN_DEPTH);
    }

    @Override
    public boolean checkSpawnRules(net.minecraft.world.level.LevelAccessor level, net.minecraft.world.entity.MobSpawnType spawnType) {
        return true;
    }
}
