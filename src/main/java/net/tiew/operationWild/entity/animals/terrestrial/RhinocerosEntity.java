package net.tiew.operationWild.entity.animals.terrestrial;

import net.tiew.operationWild.advancements.OWAdvancementAwards;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.core.OWTags;
import net.tiew.operationWild.core.OWUtils;
import net.tiew.operationWild.effect.OWEffects;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.OWSaddleShield;
import net.tiew.operationWild.entity.attacks.OWAttackIds;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import net.tiew.operationWild.entity.bosses.OWBossStrikes;
import net.tiew.operationWild.entity.breakout.OWBreakLevel;
import net.tiew.operationWild.entity.breakout.OWRammer;
import net.tiew.operationWild.entity.config.IOWEntity;
import net.tiew.operationWild.entity.config.IOWRideable;
import net.tiew.operationWild.entity.config.IOWTamable;
import net.tiew.operationWild.entity.config.OWEntityConfig;
import net.tiew.operationWild.entity.goals.NapGoal;
import net.tiew.operationWild.entity.goals.global.OWBreedGoal;
import net.tiew.operationWild.entity.goals.global.OWRandomLookAroundGoal;
import net.tiew.operationWild.entity.taming.OWSedationImpact;
import net.tiew.operationWild.entity.variants.RhinocerosVariant;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.networking.packets.to_client.OWAttackRejectedPacket;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.tiew.operationWild.entity.skin.OWSkinFx;

public class RhinocerosEntity extends OWEntity implements IOWEntity, IOWTamable, IOWRideable {
    // ==================================================
    //              CONSTANTES PRINCIPALES
    // ==================================================

    public static final double TAMING_EXPERIENCE = 240.0;
    public static final int MAX_SOMNOLENCE = 3800;
    public static final int SOMNOLENCE_LOSS_INTERVAL = 3;
    public static final int SOMNOLENCE_LOSS_INTERVAL_ASLEEP = 7;
    public static final int FOOD_WANTED_MIN = 10;
    public static final int FOOD_WANTED_MAX = 16;
    public static final int ENTITY_COLOR = 0x6F7680;
    public static final int DEFAULT_SKIN_INDEX = 1;
    public static final int NAP_TRANSITION_TICKS = 27;

    public static final double BASE_HEALTH = 55.0;
    public static final double BASE_DAMAGE = 11.0;
    public static final double BASE_SPEED = 0.17;

    public static final int CHARGE_NONE = 0;
    public static final int CHARGE_PAW = 1;
    public static final int CHARGE_RUN = 2;
    public static final int CHARGE_IMPACT = 3;
    public static final int CHARGE_STUN = 4;

    private static final float MAX_VITAL_ENERGY = 360f;
    private static final float WILD_ROTATION_SPEED = 0.12f;
    private static final float ROTATION_SPEED_STILL = 0.09f;
    private static final float ROTATION_SPEED_FULL = 0.05f;
    private static final float FULL_GAUGE = 100f;
    private static final float SPRINT_START_RATIO = 0.55f;
    private static final float RIDDEN_ACCEL_RESPONSE = 0.10f;
    private static final float RIDDEN_BRAKE_RESPONSE = 0.18f;
    private static final float RIDDEN_BRAKE_RESPONSE_FULL = 0.07f;
    private static final float GAUGE_DISPLAY_RESPONSE = 0.2f;
    private static final double RIDER_HEIGHT_FACTOR = 0.845;
    private static final float BANK_MAX_ANGLE = 25f;
    private static final float RIDDEN_BANK_REFERENCE_YAW_RATE = 4.5f;
    private static final float WILD_BANK_REFERENCE_YAW_RATE = 4.0f;
    private static final float CHARGE_BANK_REFERENCE_YAW_RATE = 1.4f;
    private static final float MODEL_ORIGIN_Y = 1.501f;
    private static final Vector3f RIDER_FEET_IN_BODY = new Vector3f(0f, -7f / 16f, -7.5f / 16f);
    private static final Vector3f REST_RIDER_FEET_MODEL = new Vector3f(0f, -3f / 16f, -6.5f / 16f);
    private static final int SEDATION_WAKE_TICKS = 60;
    private static final int SIT_TRANSITION_TICKS = 20;
    private static final int IDLE_GESTURE_MIN_DELAY = 400;
    private static final int IDLE_GESTURE_MAX_DELAY = 900;
    private static final int IDLE_GESTURE_TICKS = 60;
    private static final float PAW_LOOP_START = 1.0f;
    private static final float PAW_LOOP_END = 1.75f;
    private static final float PAW_BRACE_START = 2.5f;
    private static final float PAW_END = 3.0f;
    private static final double SWEEP_LIFT = 0.45;
    private static final double GORE_LIFT = 0.62;
    private static final double SWIM_DEPTH = 0.9;

    private static final EntityDataAccessor<Integer> DATA_INITIAL_VARIANT = SynchedEntityData.defineId(RhinocerosEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CHARGE_PHASE = SynchedEntityData.defineId(RhinocerosEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> CHARGE_POWER = SynchedEntityData.defineId(RhinocerosEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> CHARGE_HITS = SynchedEntityData.defineId(RhinocerosEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> CHARGE_LOSS = SynchedEntityData.defineId(RhinocerosEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DATA_THUNDER_TICKS = SynchedEntityData.defineId(RhinocerosEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_ULTIMATE_KILLS = SynchedEntityData.defineId(RhinocerosEntity.class, EntityDataSerializers.INT);

    // ==================================================
    //             COMPTEURS ET ANIMATIONS
    // ==================================================

    public final AnimationState idleGestureAnimationState = new AnimationState();
    public final AnimationState chargeRunAnimationState = new AnimationState();
    public final AnimationState chargeImpactAnimationState = new AnimationState();
    public final AnimationState chargeStunAnimationState = new AnimationState();
    public final AnimationState thunderAnimationState = new AnimationState();
    public final AnimationState napInState = new AnimationState();
    public final AnimationState napOutState = new AnimationState();

    private int idleGestureCooldown = IDLE_GESTURE_MIN_DELAY;
    private int idleGestureTicks = 0;

    // ==================================================
    //                VARIABLES PROPRES
    // ==================================================

    public volatile Matrix4f boneMatrix = null;

    private int phaseTicks = 0;
    private int pawCooldown = 0;
    private int stuckTicks = 0;
    private int floatTicks = 0;
    private int rumbleCooldown = 0;
    private double lastTickX = Double.NaN;
    private double lastTickZ = Double.NaN;
    private double measuredSpeed = 0.0;
    private double recentSpeed = 0.0;
    private static final int CLEARED_TARGETS = 4;
    private final Set<Integer> chargeStruck = new HashSet<>();
    private int chargeTossed = 0;
    private final OWRammer rammer = new OWRammer(this);
    private Vec3 thunderDirection = Vec3.ZERO;
    private Vec3 thunderOrigin = Vec3.ZERO;
    private final Set<Integer> thunderHits = new HashSet<>();

    private float riddenSpeed = 0f;
    private float gaugeDisplay = 0f;
    private boolean riderBraking = false;
    private boolean braking = false;
    private float seenLoss = 0f;
    private int momentumSeenHits = 0;

    private int clientPhase = CHARGE_NONE;
    private int clientPhaseTicks = 0;
    private int clientSeenHits = 0;
    private float clientSpeedRatio = 0f;
    private int clientThudTimer = 0;
    private float pawBlend, pawBlendO;
    private float pawTime, pawTimeO;
    private float runBlend, runBlendO;
    private float stunBlend, stunBlendO;
    private float chargeShake = 0f;

    // ==================================================
    //            INTELLIGENCE ARTIFICIELLE
    // ==================================================

    public RhinocerosEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, BASE_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, BASE_SPEED)
                .add(Attributes.FOLLOW_RANGE, 26.0D)
                .add(Attributes.ATTACK_DAMAGE, BASE_DAMAGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9D)
                .add(Attributes.ARMOR, 2.5D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();

        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new RhinocerosMeleeAttackGoal());
        this.goalSelector.addGoal(5, new NapGoal(this, 1f, 800, true));
        this.goalSelector.addGoal(10, new OWBreedGoal(this, 1.0D));
        this.goalSelector.addGoal(10, new RandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(11, new OWRandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_INITIAL_VARIANT, -1);
        builder.define(CHARGE_PHASE, CHARGE_NONE);
        builder.define(CHARGE_POWER, 0f);
        builder.define(CHARGE_HITS, 0);
        builder.define(CHARGE_LOSS, 0f);
        builder.define(DATA_THUNDER_TICKS, 0);
        builder.define(DATA_ULTIMATE_KILLS, 0);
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
        return 14f;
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
    public boolean hasStandardHeadPose() {
        return getChargePhase() == CHARGE_NONE;
    }

    @Override
    public List<EntityType<?>> getValidTamingProjectiles() {
        return List.of(OWEntityRegistry.TRANQUILIZER_ARROW.get(), OWEntityRegistry.TRANQUILIZER_WOODEN_STINGER.get(),
                OWEntityRegistry.SLINGSHOT_PROJECTILE.get(), OWEntityRegistry.TRANQUILIZER_DART.get());
    }

    @Override
    public float sedatedFleeSpeed() {
        return 4.5f;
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
        resetCharge();
    }

    @Override
    public OWEntityConfig.Archetypes getArchetype() {
        return OWEntityConfig.Archetypes.BERSERKER;
    }

    @Override
    public OWEntityConfig.Diet getDiet() {
        return OWEntityConfig.Diet.VEGETARIAN;
    }

    @Override
    public OWEntityConfig.Temperament getTemperament() {
        return OWEntityConfig.Temperament.NEUTRAL;
    }

    @Override
    public float vehicleRunSpeedMultiplier() {
        return 3.6f;
    }

    @Override
    public float vehicleWalkSpeedMultiplier() {
        return 1.8f;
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
        return true;
    }

    @Override
    public float sprintAccelerationMultiplier() {
        return 1.3f;
    }

    @Override
    public boolean isChangeSpeedDuringCombo() {
        return false;
    }

    @Override
    public Item acceptSaddle() {
        return OWItems.RHINOCEROS_SADDLE.get();
    }

    private static final List<OWSaddleShield> SADDLE_SHIELDS = List.of(
            OWSaddleShield.modelPanel("body", 0f, 4f, 1f, 0f, 0f, 0f, 12.75f, -7f, -14f, 1f, 12f, 22f),
            OWSaddleShield.modelPanel("body", 0f, 4f, 1f, 0f, 0f, 0f, -13.75f, -7f, -14f, 1f, 12f, 22f));

    @Override
    public List<OWSaddleShield> saddleShields() {
        return SADDLE_SHIELDS;
    }

    @Override
    public ResourceLocation getTamingAdvancement() {
        return OWAdvancements.RHINOCEROS_TAMED_ADVANCEMENT;
    }

    @Override
    public float getMaxVitalEnergy() {
        return MAX_VITAL_ENERGY * (1f + this.getLevel() / 100f);
    }

    @Override
    public float getVitalEnergyRecuperation() {
        return 0.85f * (1 + ((float) this.getLevel() / 50));
    }

    @Override
    protected float runningEnergyCost() {
        return isChargeRunning() ? OWAttacksConstants.Rhinoceros.CHARGE_ENERGY_PER_TICK : super.runningEnergyCost();
    }

    @Override
    protected boolean pausesEnergyRecovery() {
        return super.pausesEnergyRecovery() || getChargePhase() == CHARGE_PAW;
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
        return true;
    }

    @Override
    public Matrix4f riderBoneMatrix() {
        return this.boneMatrix;
    }

    @Override
    public float getRotationSpeed() {
        int phase = getChargePhase();
        if (phase == CHARGE_STUN || phase == CHARGE_IMPACT) return 0f;
        if (phase == CHARGE_PAW) return OWAttacksConstants.Rhinoceros.CHARGE_PAW_TURN_SPEED;
        if (phase == CHARGE_RUN) return chargeTurnSpeed();
        if (!this.isVehicle()) return WILD_ROTATION_SPEED;
        return Mth.lerp(gaugeRamp(), ROTATION_SPEED_STILL, ROTATION_SPEED_FULL);
    }

    private float chargeTurnSpeed() {
        LivingEntity rider = this.getControllingPassenger();
        float base = OWAttacksConstants.Rhinoceros.CHARGE_TURN_SPEED;
        if (rider == null) return base;
        float delta = Math.abs(Mth.wrapDegrees(rider.getYRot() - this.getYRot()));
        if (delta < 1.0E-3f) return base;
        float maxDegrees = Mth.lerp(chargeSpeedRatio(), OWAttacksConstants.Rhinoceros.CHARGE_TURN_DEGREES_SLOW,
                OWAttacksConstants.Rhinoceros.CHARGE_TURN_DEGREES_FULL);
        return Math.min(base, maxDegrees / delta);
    }

    @Override
    protected boolean forceRiderLookBodyRotation() {
        return isChargeActive();
    }

    @Override
    protected boolean canLean() {
        return !this.isSitting() && !this.isSleeping() && !this.isNapping() && !isChargeStaggered();
    }

    @Override
    protected float bankMaxAngle() {
        return BANK_MAX_ANGLE;
    }

    @Override
    protected float bankReferenceYawRate(boolean ridden) {
        if (isChargeRunning()) return CHARGE_BANK_REFERENCE_YAW_RATE;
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
    public int getSecondaryCooldownDuration() {
        return OWAttacksConstants.Rhinoceros.CHARGE_COOLDOWN_TICKS;
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
        return OWEntityRegistry.RHINOCEROS.get().create(serverLevel);
    }

    @Override
    public boolean isFood(ItemStack itemStack) {
        return itemStack.is(OWTags.Items.RHINOCEROS_FOOD);
    }

    @Override
    public Item favoriteFoodTier2() {
        return Items.HAY_BLOCK;
    }

    @Override
    public Item favoriteFoodTier3() {
        return Items.GOLDEN_CARROT;
    }

    @Override
    public float getScale() {
        return super.getScale() <= 0 ? 1f : super.getScale();
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        if (isNapping() || isSleeping()) return null;
        return SoundEvents.RAVAGER_AMBIENT;
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.RAVAGER_HURT;
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return SoundEvents.RAVAGER_DEATH;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 360;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.8f;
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
                soundtype.getVolume() * 0.57F, soundtype.getPitch() * pitchMod, false);
        this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.RAVAGER_STEP, this.getSoundSource(),
                volume, pitchMod, false);
    }

    public void onLeftFootDown() {
        playStepSoundFromAnimation(0.65f, 0.25f);
    }

    public void onRightFootDown() {
        playStepSoundFromAnimation(0.75f, 0.25f);
    }

    // ==================================================
    //             CORPS DU FONCTIONNEMENT
    // ==================================================

    @Override
    public void tick() {
        super.tick();

        // ------------ FONCTIONNEMENT GLOBAL ------------

        boolean gore = this.getComboAttack() == 3;
        createCombo(gore ? OWAttacksConstants.Rhinoceros.GORE_TIME_MAX : OWAttacksConstants.Rhinoceros.COMBO_TIME_MAX,
                gore ? OWAttacksConstants.Rhinoceros.GORE_TIME_TO_HIT : OWAttacksConstants.Rhinoceros.COMBO_TIME_TO_HIT,
                gore ? SoundEvents.GOAT_RAM_IMPACT : SoundEvents.PLAYER_ATTACK_STRONG,
                OWAttacksConstants.Rhinoceros.COMBO_WIDTH, OWAttacksConstants.Rhinoceros.COMBO_HEIGHT,
                OWAttacksConstants.Rhinoceros.COMBO_REACH, gore,
                gore ? OWAttacksConstants.Rhinoceros.GORE_KNOCKBACK : OWAttacksConstants.Rhinoceros.COMBO_KNOCKBACK);

        if (isPauseCombo() && gore) {
            resetCombo(0);
            actualAttackNumber = 0;
        }
        setTamingPercentage(this.foodGiven, this.foodWanted);

        if (this.level().isClientSide()) setupAnimationState();
        if (this.isInResurrection()) this.setSleeping(true);

        // ------------ FONCTIONNEMENT PROPRE ------------

        if (!this.isVehicle()) {
            riddenSpeed = 0f;
            gaugeDisplay = 0f;
            braking = false;
            riderBraking = false;
        }

        if (this.level() instanceof ServerLevel serverLevel) {
            tickCharge(serverLevel);
            tickThunderServer(serverLevel);
        } else {
            tickClientCharge();
        }
    }

    public boolean activateThunder() {
        if (this.level().isClientSide() || this.isThunderActive()) return false;
        if (this.getUltimateKillCount() < OWAttacksConstants.Rhinoceros.THUNDER_KILLS_REQUIRED) return false;
        if (getChargePhase() != CHARGE_NONE) return false;
        this.setUltimateKillCount(0);
        this.resetCombo(0);
        this.actualAttackNumber = 0;
        Entity rider = this.getFirstPassenger();
        Vec3 look = rider != null ? rider.getLookAngle() : this.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0, look.z);
        thunderDirection = flat.lengthSqr() > 1.0E-4 ? flat.normalize() : Vec3.directionFromRotation(0, this.yBodyRot);
        thunderHits.clear();
        this.entityData.set(DATA_THUNDER_TICKS, OWAttacksConstants.Rhinoceros.THUNDER_TICKS);
        this.getNavigation().stop();
        riddenSpeed = 0f;
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.NEUTRAL, 2.4f, 0.75f);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.HORSE_ANGRY, SoundSource.NEUTRAL, 1.6f, 0.45f);
        return true;
    }

    private void tickThunderServer(ServerLevel server) {
        int ticks = this.entityData.get(DATA_THUNDER_TICKS);
        if (ticks <= 0) return;
        this.entityData.set(DATA_THUNDER_TICKS, ticks - 1);
        int elapsed = OWAttacksConstants.Rhinoceros.THUNDER_TICKS - ticks;
        if (elapsed < OWAttacksConstants.Rhinoceros.THUNDER_IMPACT_TICK) {
            Entity rider = this.getFirstPassenger();
            if (rider != null) {
                Vec3 look = rider.getLookAngle();
                Vec3 flat = new Vec3(look.x, 0, look.z);
                if (flat.lengthSqr() > 1.0E-4) thunderDirection = flat.normalize();
            }
            if (elapsed == 8) {
                server.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.RAVAGER_STUNNED, SoundSource.NEUTRAL, 1.4f, 0.6f);
            }
            return;
        }
        if (elapsed == OWAttacksConstants.Rhinoceros.THUNDER_IMPACT_TICK) {
            thunderOrigin = this.position();
            Vec3 feet = thunderOrigin.add(thunderDirection.scale(OWAttacksConstants.Rhinoceros.THUNDER_START - 0.9));
            BlockPos below = BlockPos.containing(feet.x, this.getY() - 0.2, feet.z);
            BlockState ground = server.getBlockState(below);
            if (!ground.isAir()) {
                server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), feet.x, this.getY() + 0.1, feet.z, 90, 1.1, 0.1, 1.1, 0.35);
                server.playSound(null, feet.x, feet.y, feet.z, ground.getSoundType(server, below, this).getBreakSound(), SoundSource.NEUTRAL, 2.2f, 0.45f);
            }
            server.sendParticles(ParticleTypes.EXPLOSION, feet.x, this.getY() + 0.3, feet.z, 3, 0.7, 0.1, 0.7, 0);
            server.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, feet.x, this.getY() + 0.2, feet.z, 10, 1.0, 0.1, 1.0, 0.02);
            server.playSound(null, feet.x, feet.y, feet.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.NEUTRAL, 1.8f, 0.6f);
            server.playSound(null, feet.x, feet.y, feet.z, SoundEvents.ANVIL_LAND, SoundSource.NEUTRAL, 0.8f, 0.4f);
            server.playSound(null, feet.x, feet.y, feet.z, SoundEvents.RAVAGER_ATTACK, SoundSource.NEUTRAL, 1.6f, 0.6f);
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(this,
                    new net.tiew.operationWild.networking.packets.to_client.OrangutanQuakePacket(thunderOrigin.x, this.getY(), thunderOrigin.z,
                            (float) thunderDirection.x, (float) thunderDirection.z, 1f,
                            net.tiew.operationWild.networking.packets.to_client.OrangutanQuakePacket.WAVE));
        }
        int waveTicks = elapsed - OWAttacksConstants.Rhinoceros.THUNDER_IMPACT_TICK;
        if (waveTicks % OWAttacksConstants.Rhinoceros.THUNDER_ROW_DELAY != 0) return;
        int row = waveTicks / OWAttacksConstants.Rhinoceros.THUNDER_ROW_DELAY;
        if (row >= OWAttacksConstants.Rhinoceros.THUNDER_ROWS) return;
        this.thunderRowHit(server, row);
    }

    private void thunderRowHit(ServerLevel server, int row) {
        double distance = OWAttacksConstants.Rhinoceros.THUNDER_START + row;
        double halfWidth = thunderHalfWidth(row);
        Vec3 side = new Vec3(-thunderDirection.z, 0, thunderDirection.x);
        Vec3 center = thunderOrigin.add(thunderDirection.scale(distance));
        AABB area = new AABB(center, center).inflate(halfWidth + 1.5, 0, halfWidth + 1.5).expandTowards(0, 2.8, 0).move(0, -0.6, 0);
        for (LivingEntity living : server.getEntitiesOfClass(LivingEntity.class, area)) {
            if (thunderHits.contains(living.getId()) || !this.isUltimateFoe(living)) continue;
            Vec3 offset = living.position().subtract(thunderOrigin);
            double along = offset.dot(thunderDirection);
            double across = Math.abs(offset.dot(side));
            if (Math.abs(along - distance) > 0.9 || across > halfWidth + living.getBbWidth() * 0.5) continue;
            thunderHits.add(living.getId());
            living.invulnerableTime = 0;
            living.hurt(this.damageSources().mobAttack(this), this.getCombatDamage() * OWAttacksConstants.Rhinoceros.THUNDER_DAMAGE);
            OWUtils.launchResisted(this, living, thunderDirection.x * OWAttacksConstants.Rhinoceros.THUNDER_PUSH,
                    OWAttacksConstants.Rhinoceros.THUNDER_LIFT, thunderDirection.z * OWAttacksConstants.Rhinoceros.THUNDER_PUSH);
            living.hasImpulse = true;
            living.hurtMarked = true;
            server.playSound(null, living.getX(), living.getY(), living.getZ(), SoundEvents.PLAYER_ATTACK_KNOCKBACK, SoundSource.NEUTRAL, 1.0f, 0.7f);
        }
        if (row % 3 == 0) {
            server.playSound(null, center.x, center.y, center.z, SoundEvents.ROOTED_DIRT_BREAK, SoundSource.NEUTRAL, 1.5f, 0.55f);
        }
    }

    public static double thunderHalfWidth(int row) {
        float t = row / (float) Math.max(1, OWAttacksConstants.Rhinoceros.THUNDER_ROWS - 1);
        return Mth.lerp(t, OWAttacksConstants.Rhinoceros.THUNDER_HALF_WIDTH_START, OWAttacksConstants.Rhinoceros.THUNDER_HALF_WIDTH_END);
    }

    public boolean isThunderActive() { return this.entityData.get(DATA_THUNDER_TICKS) > 0; }

    public int getUltimateKillCount() { return this.entityData.get(DATA_ULTIMATE_KILLS); }

    private void setUltimateKillCount(int count) { this.entityData.set(DATA_ULTIMATE_KILLS, Math.max(0, count)); }

    @Override
    public boolean killedEntity(ServerLevel level, LivingEntity target) {
        if (this.isTame()) {
            this.setUltimateKillCount(Math.min(OWAttacksConstants.Rhinoceros.THUNDER_KILLS_REQUIRED, this.getUltimateKillCount() + 1));
        }
        return super.killedEntity(level, target);
    }

    @Override
    public int getComboPauseDelay() {
        return getComboAttack() == 3 ? OWAttacksConstants.Rhinoceros.GORE_RECOVERY : super.getComboPauseDelay();
    }

    @Override
    public int comboCardMaxTimer() {
        return getComboAttack() == 3
                ? OWAttacksConstants.Rhinoceros.GORE_TIME_TO_HIT + OWAttacksConstants.Rhinoceros.GORE_RECOVERY
                : super.comboCardMaxTimer();
    }

    @Override
    public void applyComboModification(int timeToHit) {
        super.applyComboModification(timeToHit);
        if (attackTimer != timeToHit || !(this.level() instanceof ServerLevel level)) return;

        Vec3 forward = Vec3.directionFromRotation(0f, this.getYRot());
        double reach = 2.1 * this.getScale();
        double x = this.getX() + forward.x * reach;
        double z = this.getZ() + forward.z * reach;

        if (this.getComboAttack() == 3) {
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.POOF), x, this.getY() + 0.2, z, 12, 0.5, 0.05, 0.5, 0.05);
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.CRIT), x, this.getY() + 1.3, z, 10, 0.3, 0.5, 0.3, 0.35);
        } else {
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.CRIT), x, this.getY() + 0.9, z, 6, 0.4, 0.25, 0.4, 0.2);
        }
        level.playSound(null, x, this.getY(), z, SoundEvents.RAVAGER_ATTACK, SoundSource.HOSTILE, 0.5f, 0.8f + this.random.nextFloat() * 0.15f);
    }

    @Override
    public void attackEntitiesInFront(float attackDamage, SoundEvent sound, double width, double height, double reach, float knockback) {
        float damage = this.getComboAttack() == 3
                ? attackDamage * (1f + OWAttacksConstants.Rhinoceros.GORE_DAMAGE_BONUS)
                : attackDamage;
        super.attackEntitiesInFront(damage, sound, width, height, reach, knockback);
    }

    @Override
    public void hurtAfterCombo(LivingEntity entity, int comboAttack) {
        if (this.level().isClientSide() || entity == null) return;
        if (entity == this.getControllingPassenger()) return;
        if (entity instanceof Player player && player.isCreative()) return;

        OWUtils.pushResisted(this, entity, 0, comboAttack == 3 ? GORE_LIFT : SWEEP_LIFT, 0);
        entity.hurtMarked = true;
    }

    @Override
    public boolean hurt(DamageSource damageSource, float amount) {
        if (!this.isTame() && this.isSitting()) this.setSitting(false);
        return super.hurt(damageSource, amount);
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target != null && (isSedatedFleeing() || isNapping())) return;
        super.setTarget(target);
    }

    @Override
    public void die(DamageSource damageSource) {
        resetCharge();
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
        if (entity instanceof RhinocerosEntity other && !other.isTame() && !this.isTame()) return true;
        return super.isAlliedTo(entity);
    }

    @Override
    public void knockback(double strength, double x, double z) {
        if (isChargeRunning()) return;
        super.knockback(strength, x, z);
    }

    @Override
    public void onStunned() {
        super.onStunned();
        stopCharge();
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || isChargeStaggered() || isThunderActive();
    }

    @Override
    public boolean canStartCombo() {
        return super.canStartCombo() && getChargePhase() == CHARGE_NONE && !isThunderActive();
    }

    @Override
    public boolean canUseUltimate() {
        return super.canUseUltimate() && getChargePhase() == CHARGE_NONE && !isThunderActive();
    }

    @Override
    public void setCombo(boolean isCombo, int numberOfAttacks) {
        if (isCombo && !canStartCombo()) return;
        super.setCombo(isCombo, numberOfAttacks);
    }

    @Override
    public void setRunning(boolean isRunning) {
        super.setRunning(isRunning || isChargeRunning());
    }

    @Override
    public void setAcceleration(float acceleration) {
        if (getChargePhase() != CHARGE_NONE) return;
        super.setAcceleration(Mth.clamp(acceleration, 0f, FULL_GAUGE));
    }

    public boolean canPrepareCharge() {
        return getChargePhase() == CHARGE_NONE
                && !this.isSitting()
                && !this.isKnockedOut()
                && !this.isSleeping()
                && !this.isAttackLocked()
                && !isInDeepWater();
    }

    public boolean hasChargeEnergy() {
        return getVitalEnergy() <= getVitalEnergyCapacity() - OWAttacksConstants.Rhinoceros.CHARGE_ENERGY;
    }

    private boolean isInDeepWater() {
        return this.isInWater() && this.getFluidHeight(FluidTags.WATER) > SWIM_DEPTH;
    }

    public void startCharge() {
        if (this.level().isClientSide()) return;
        if (!canPrepareCharge() || isSecondaryOnCooldown() || this.isCombo()
                || !(this.getControllingPassenger() instanceof Player)) {
            rejectCharge();
            return;
        }
        if (!hasChargeEnergy()) {
            canShowVitalEnergyLack = true;
            rejectCharge();
            return;
        }

        pawCooldown = 0;
        this.entityData.set(CHARGE_POWER, 0f);
        super.setAcceleration(0f);
        setChargePhase(CHARGE_PAW);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.RAVAGER_AMBIENT, SoundSource.NEUTRAL, 1.0f, 0.7f);
    }

    public void releaseCharge() {
        if (!(this.level() instanceof ServerLevel serverLevel) || getChargePhase() != CHARGE_PAW) return;
        if (phaseTicks < OWAttacksConstants.Rhinoceros.CHARGE_MIN_TICKS) {
            endCharge(CHARGE_NONE);
            return;
        }
        launchCharge(serverLevel);
    }

    public void stopCharge() {
        if (this.level().isClientSide() || !isChargeActive()) return;
        if (isChargeRunning()) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.RAVAGER_AMBIENT, SoundSource.NEUTRAL, 0.9f, 0.9f);
        }
        endCharge(CHARGE_NONE);
    }

    private void rejectCharge() {
        if (this.getControllingPassenger() instanceof ServerPlayer player) {
            PacketDistributor.sendToPlayer(player, new OWAttackRejectedPacket(this.getId(), OWAttackIds.RHINO_CHARGE));
        }
    }

    private void setChargePhase(int phase) {
        phaseTicks = 0;
        this.entityData.set(CHARGE_PHASE, phase);
    }

    private void endCharge(int nextPhase) {
        int previous = getChargePhase();
        setChargePhase(nextPhase);
        if (previous == CHARGE_RUN) {
            super.setRunning(false);
            super.setAcceleration(0f);
            startSecondaryCooldown();
        } else if (previous == CHARGE_PAW) {
            super.setAcceleration(0f);
        }
    }

    private void resetCharge() {
        if (this.level().isClientSide() || getChargePhase() == CHARGE_NONE) return;
        endCharge(CHARGE_NONE);
    }

    private void tickCharge(ServerLevel level) {
        measureSpeed();

        int phase = getChargePhase();
        if (phase == CHARGE_NONE) return;
        phaseTicks++;

        if (this.isKnockedOut() || this.isSleeping() || !this.isAlive() || this.isAttackLocked()) {
            resetCharge();
            return;
        }

        switch (phase) {
            case CHARGE_PAW -> tickPaw(level);
            case CHARGE_RUN -> tickRun(level);
            case CHARGE_IMPACT -> tickImpact(level);
            case CHARGE_STUN -> tickStun(level);
            default -> resetCharge();
        }
    }

    private void measureSpeed() {
        double speed = 0.0;
        if (!Double.isNaN(lastTickX)) {
            double dx = this.getX() - lastTickX;
            double dz = this.getZ() - lastTickZ;
            speed = Math.min(Math.sqrt(dx * dx + dz * dz), 2.0);
        }
        lastTickX = this.getX();
        lastTickZ = this.getZ();
        measuredSpeed = speed;
        recentSpeed = Math.max(speed, recentSpeed * OWAttacksConstants.Rhinoceros.CHARGE_SPEED_MEMORY);
    }

    private boolean hasChargeRider() {
        return this.getControllingPassenger() instanceof Player && !this.isSitting();
    }

    private void tickPaw(ServerLevel level) {
        if (!hasChargeRider() || isInDeepWater()) {
            endCharge(CHARGE_NONE);
            return;
        }

        float held = Math.min(1f, (float) phaseTicks / OWAttacksConstants.Rhinoceros.CHARGE_FULL_TICKS);
        super.setAcceleration(held * FULL_GAUGE);

        if (phaseTicks == OWAttacksConstants.Rhinoceros.CHARGE_FULL_TICKS) announceFullCharge(level);
        if (--pawCooldown <= 0 && held < 1f) {
            pawCooldown = Math.round(Mth.lerp(held, OWAttacksConstants.Rhinoceros.CHARGE_PAW_INTERVAL_SLOW,
                    OWAttacksConstants.Rhinoceros.CHARGE_PAW_INTERVAL_FAST));
            scrapeGround(level, held);
        }
    }

    private void announceFullCharge(ServerLevel level) {
        Vec3 forward = Vec3.directionFromRotation(0f, this.yBodyRot);
        Vec3 nose = this.position().add(forward.scale(2.4 * this.getScale())).add(0, this.getScale(), 0);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.NEUTRAL, 0.7f, 1.4f);
        level.sendParticles(OWSkinFx.tint(this, ParticleTypes.POOF), nose.x, nose.y, nose.z, 14, 0.25, 0.1, 0.25, 0.08);
        level.sendParticles(OWSkinFx.tint(this, ParticleTypes.POOF), this.getX(), this.getY() + 0.1, this.getZ(), 12, 0.8, 0.02, 0.8, 0.04);
    }

    private void scrapeGround(ServerLevel level, float held) {
        BlockState below = this.getBlockStateOn();
        if (below.isAir() || !this.onGround()) return;

        Vec3 forward = Vec3.directionFromRotation(0f, this.yBodyRot);
        double x = this.getX() + forward.x * 0.6;
        double z = this.getZ() + forward.z * 0.6;
        int grit = Math.round(Mth.lerp(held, 6f, 16f));
        for (int i = 0; i < grit; i++) {
            double spread = (this.random.nextDouble() - 0.5) * 0.5;
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, below), x + spread, this.getY() + 0.1, z + spread,
                    0, -forward.x + spread, 0.45, -forward.z + spread, 0.28);
        }
        level.sendParticles(OWSkinFx.tint(this, ParticleTypes.POOF), this.getX() - forward.x, this.getY() + 0.1, this.getZ() - forward.z,
                4, 0.4, 0.02, 0.4, 0.03);

        SoundType soundType = below.getSoundType(level, this.blockPosition(), this);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), soundType.getBreakSound(), SoundSource.NEUTRAL,
                Mth.lerp(held, 0.45f, 0.85f), soundType.getPitch() * 0.6f);

        Vec3 nose = this.position().add(forward.scale(2.3 * this.getScale())).add(0, this.getScale(), 0);
        level.sendParticles(OWSkinFx.tint(this, ParticleTypes.POOF), nose.x, nose.y, nose.z, 3, 0.15, 0.05, 0.15, 0.02);
    }

    private void launchCharge(ServerLevel level) {
        if (!hasChargeEnergy()) {
            canShowVitalEnergyLack = true;
            rejectCharge();
            endCharge(CHARGE_NONE);
            return;
        }
        setVitalEnergy(getVitalEnergy() + OWAttacksConstants.Rhinoceros.CHARGE_ENERGY);
        float span = OWAttacksConstants.Rhinoceros.CHARGE_FULL_TICKS - OWAttacksConstants.Rhinoceros.CHARGE_MIN_TICKS;
        float power = Mth.clamp((phaseTicks - OWAttacksConstants.Rhinoceros.CHARGE_MIN_TICKS) / span, 0f, 1f);
        this.entityData.set(CHARGE_POWER, power);
        chargeStruck.clear();
        chargeTossed = 0;
        stuckTicks = 0;
        floatTicks = 0;
        rumbleCooldown = 0;
        recentSpeed = measuredSpeed;
        endSlide();
        setChargePhase(CHARGE_RUN);
        super.setRunning(true);
        super.setAcceleration(FULL_GAUGE);

        Vec3 forward = Vec3.directionFromRotation(0f, this.getYRot());
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.NEUTRAL, Mth.lerp(power, 0.7f, 1.4f), Mth.lerp(power, 1.3f, 1.0f));
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, this.getX() - forward.x, this.getY() + 0.15, this.getZ() - forward.z,
                6, 0.7, 0.05, 0.7, 0.012);
        level.sendParticles(OWSkinFx.tint(this, ParticleTypes.POOF), this.getX() - forward.x, this.getY() + 0.15, this.getZ() - forward.z,
                14, 0.6, 0.05, 0.6, 0.08);
    }

    private void tickRun(ServerLevel level) {
        if (!hasChargeRider()) {
            endCharge(CHARGE_NONE);
            return;
        }
        floatTicks = this.isInWater() && !this.onGround() ? floatTicks + 1 : 0;
        if (isInDeepWater() || floatTicks >= OWAttacksConstants.Rhinoceros.CHARGE_FLOAT_TICKS) {
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.NEUTRAL, 1.0f, 0.7f);
            endCharge(CHARGE_NONE);
            return;
        }
        if (getVitalEnergy() >= getVitalEnergyCapacity()) {
            setVitalEnergy(getVitalEnergyCapacity());
            canShowVitalEnergyLack = true;
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.RAVAGER_STUNNED, SoundSource.NEUTRAL, 0.8f, 1.1f);
            endCharge(CHARGE_NONE);
            return;
        }

        OWRammer.Result ram = rammer.ram(level, recentSpeed);
        if (ram.speedLoss() > 0f) {
            this.entityData.set(CHARGE_LOSS, this.entityData.get(CHARGE_LOSS) + ram.speedLoss());
        }
        if (ram.hardBlock() != null && recentSpeed >= OWAttacksConstants.Rhinoceros.CHARGE_CRASH_MIN_SPEED) {
            crash(level, ram.hardBlock());
            return;
        }

        boolean stuck = phaseTicks > OWAttacksConstants.Rhinoceros.CHARGE_STUCK_GRACE_TICKS
                && measuredSpeed < OWAttacksConstants.Rhinoceros.CHARGE_STUCK_SPEED;
        stuckTicks = stuck ? stuckTicks + 1 : 0;
        if (stuckTicks >= OWAttacksConstants.Rhinoceros.CHARGE_STUCK_TICKS) {
            endCharge(CHARGE_NONE);
            return;
        }

        tickRumble(level);
        if (recentSpeed >= OWAttacksConstants.Rhinoceros.CHARGE_HIT_MIN_SPEED) trample(level);
    }

    private void tickRumble(ServerLevel level) {
        if (--rumbleCooldown > 0 || !this.onGround() || measuredSpeed < 0.05) return;
        rumbleCooldown = 2;

        BlockState below = this.getBlockStateOn();
        if (below.isAir()) return;

        Vec3 forward = Vec3.directionFromRotation(0f, this.getYRot());
        double x = this.getX() - forward.x * this.getBbWidth() * 0.5;
        double z = this.getZ() - forward.z * this.getBbWidth() * 0.5;
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, below), x, this.getY() + 0.1, z,
                8, this.getBbWidth() * 0.35, 0.05, this.getBbWidth() * 0.35, 0.2);
        if (measuredSpeed > 0.3) {
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.POOF), x, this.getY() + 0.15, z, 2, this.getBbWidth() * 0.35, 0.05, this.getBbWidth() * 0.35, 0.03);
        }
    }

    private void trample(ServerLevel level) {
        Vec3 forward = Vec3.directionFromRotation(0f, this.getYRot());
        AABB box = this.getBoundingBox().inflate(0.3, 0.0, 0.3).move(forward.scale(0.95));
        float force = chargeSpeedRatio();
        float damage = this.getCombatDamage() * Mth.lerp(force,
                OWAttacksConstants.Rhinoceros.CHARGE_DAMAGE_MIN, OWAttacksConstants.Rhinoceros.CHARGE_DAMAGE_MAX);

        if (OWBossStrikes.strike(this, box, damage)) {
            ramHeavy(level, null);
            return;
        }

        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box)) {
            if (target == this || target.getRootVehicle() == this) continue;
            if (!target.isAlive() || target.isSpectator()) continue;
            if (target instanceof Player player && player.isCreative()) continue;
            if (!chargeStruck.add(target.getId())) continue;

            if (this.isAlliedTo(target) || target == this.getOwner()) {
                nudgeAlly(target, forward);
                continue;
            }

            boolean heavy = isTooHeavyToTrample(target);
            boolean hurt = target.hurt(this.damageSources().mobAttack(this), damage);
            if (heavy) {
                ramHeavy(level, target);
                return;
            }
            if (!hurt) continue;

            toss(target, forward, force);
            this.setFighting(true);
            this.entityData.set(CHARGE_HITS, getChargeHits() + 1);
            if (++chargeTossed == CLEARED_TARGETS) OWAdvancementAwards.grant(this.getControllingPassenger(), OWAdvancements.CLEAR_THE_WAY);
            level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.GOAT_RAM_IMPACT, SoundSource.NEUTRAL, 1.3f, 0.75f);
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.CRIT), target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(),
                    10, 0.3, 0.3, 0.3, 0.3);
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.POOF), target.getX(), target.getY() + 0.2, target.getZ(), 6, 0.3, 0.05, 0.3, 0.05);
        }
    }

    private void toss(LivingEntity target, Vec3 forward, float force) {
        Vec3 side = new Vec3(-forward.z, 0, forward.x);
        double lateral = Mth.clamp(target.position().subtract(this.position()).dot(side) / Math.max(0.5, this.getBbWidth() * 0.5), -1.0, 1.0);
        if (Math.abs(lateral) < 0.15) lateral = this.random.nextBoolean() ? 0.35 : -0.35;

        double push = Mth.lerp(force, 0.35, OWAttacksConstants.Rhinoceros.CHARGE_TOSS_FORWARD);
        double lift = Mth.lerp(force, 0.3, OWAttacksConstants.Rhinoceros.CHARGE_TOSS_LIFT);
        double spread = lateral * OWAttacksConstants.Rhinoceros.CHARGE_TOSS_SIDE;
        OWUtils.launchResisted(this, target, forward.x * push + side.x * spread, lift, forward.z * push + side.z * spread);
        target.hasImpulse = true;
        target.hurtMarked = true;
    }

    private boolean isTooHeavyToTrample(LivingEntity target) {
        if (target instanceof OWEntity owEntity) {
            return !owEntity.isBaby() && owEntity.getTheoreticalScale() >= OWAttacksConstants.Rhinoceros.CHARGE_HEAVY_SCALE;
        }
        return target.getBbWidth() * target.getBbHeight() >= OWAttacksConstants.Rhinoceros.CHARGE_HEAVY_VOLUME;
    }

    private void nudgeAlly(LivingEntity ally, Vec3 forward) {
        Vec3 side = new Vec3(-forward.z, 0, forward.x);
        double way = ally.position().subtract(this.position()).dot(side) >= 0 ? 1.0 : -1.0;
        double nudge = way * OWAttacksConstants.Rhinoceros.CHARGE_ALLY_NUDGE;
        ally.push(side.x * nudge, 0.15, side.z * nudge);
        ally.hurtMarked = true;
    }

    private void ramHeavy(ServerLevel level, @Nullable LivingEntity target) {
        this.setFighting(true);
        endCharge(CHARGE_IMPACT);

        Vec3 at = chargeFront();
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GOAT_RAM_IMPACT, SoundSource.NEUTRAL, 1.6f, 0.55f);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.RAVAGER_ATTACK, SoundSource.NEUTRAL, 1.2f, 0.7f);
        level.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y, at.z, 1, 0, 0, 0, 0);
        if (target == null) return;

        Vec3 forward = Vec3.directionFromRotation(0f, this.getYRot());
        double push = OWAttacksConstants.Rhinoceros.CHARGE_HEAVY_PUSH;
        OWUtils.pushResisted(this, target, forward.x * push, 0.12, forward.z * push);
        target.hurtMarked = true;
    }

    private Vec3 chargeFront() {
        Vec3 forward = Vec3.directionFromRotation(0f, this.getYRot());
        return this.position().add(forward.scale(this.getBbWidth() * 0.5 + 0.6)).add(0, this.getBbHeight() * 0.5, 0);
    }

    private void crash(ServerLevel level, BlockPos hardBlock) {
        endCharge(CHARGE_STUN);

        Vec3 at = chargeFront();
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.RAVAGER_STUNNED, SoundSource.NEUTRAL, 1.4f, 0.8f);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_LAND, SoundSource.NEUTRAL, 0.5f, 0.5f);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.SHIELD_BLOCK, SoundSource.NEUTRAL, 1.0f, 0.5f);
        level.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y, at.z, 1, 0, 0, 0, 0);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(hardBlock)),
                at.x, at.y, at.z, 30, 0.6, 0.6, 0.6, 0.25);
    }

    private void tickImpact(ServerLevel level) {
        if (phaseTicks == OWAttacksConstants.Rhinoceros.IMPACT_TOSS_TICK) {
            AABB box = this.getBoundingBox().inflate(0.4, 0.0, 0.4).move(Vec3.directionFromRotation(0f, this.getYRot()).scale(1.2));
            for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box)) {
                if (target == this || target.getRootVehicle() == this || !chargeStruck.contains(target.getId())) continue;
                if (this.isAlliedTo(target) || target == this.getOwner() || !target.isAlive()) continue;
                if (target instanceof Player player && player.isCreative()) continue;
                OWUtils.pushResisted(this, target, 0, OWAttacksConstants.Rhinoceros.IMPACT_LIFT, 0);
                target.hurtMarked = true;
            }
            Vec3 at = chargeFront();
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.CRIT), at.x, at.y + 0.5, at.z, 16, 0.4, 0.5, 0.4, 0.4);
        }
        if (phaseTicks >= OWAttacksConstants.Rhinoceros.IMPACT_TICKS) endCharge(CHARGE_NONE);
    }

    private void tickStun(ServerLevel level) {
        if (phaseTicks % 6 == 0) {
            Vec3 forward = Vec3.directionFromRotation(0f, this.getYRot());
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.CRIT), this.getX() + forward.x * 1.6, this.getY() + this.getBbHeight() * 1.05,
                    this.getZ() + forward.z * 1.6, 4, 0.35, 0.1, 0.35, 0.02);
        }
        if (phaseTicks >= OWAttacksConstants.Rhinoceros.STUN_TICKS) endCharge(CHARGE_NONE);
    }

    private float sprintTopSpeed() {
        return this.getSpeed() * (vehicleRunSpeedMultiplier() / 1.75f);
    }

    private float chargeMaxSpeed() {
        return Math.max(0.05f, sprintTopSpeed() * OWAttacksConstants.Rhinoceros.CHARGE_SPEED_RATIO_FULL);
    }

    private float chargeTopSpeed() {
        return Math.max(0.05f, sprintTopSpeed() * Mth.lerp(this.entityData.get(CHARGE_POWER),
                OWAttacksConstants.Rhinoceros.CHARGE_SPEED_RATIO_MIN, OWAttacksConstants.Rhinoceros.CHARGE_SPEED_RATIO_FULL));
    }

    private float gaugeRamp() {
        if (!this.isVehicle()) return 0f;
        return Mth.clamp(this.getAcceleration() / FULL_GAUGE, 0f, 1f);
    }

    public float chargeSpeedRatio() {
        double speed = recentSpeed;
        if (this.level().isClientSide()) {
            if (!this.isControlledByLocalInstance()) return clientSpeedRatio;
            speed = riddenSpeed;
        }
        return Mth.clamp((float) speed / chargeMaxSpeed(), 0f, 1f);
    }

    @Override
    public float getRiddenSpeedVehicle(Player player) {
        int phase = getChargePhase();
        if (phase != CHARGE_RUN) {
            seenLoss = this.entityData.get(CHARGE_LOSS);
            momentumSeenHits = getChargeHits();
            riderBraking = false;
        }

        if (isThunderActive()) {
            riddenSpeed = 0f;
            braking = false;
            updateGauge(phase);
            return 0f;
        }
        float speed = switch (phase) {
            case CHARGE_STUN -> crashRecoil();
            case CHARGE_IMPACT -> {
                riddenSpeed = 0f;
                braking = false;
                yield 0f;
            }
            case CHARGE_PAW -> riddenSpeed *= OWAttacksConstants.Rhinoceros.CHARGE_PAW_GLIDE;
            case CHARGE_RUN -> tickMomentum();
            default -> tickNormalSpeed(player);
        };
        updateGauge(phase);
        return speed;
    }

    private float crashRecoil() {
        riddenSpeed = 0f;
        braking = false;
        int recoil = OWAttacksConstants.Rhinoceros.CRASH_RECOIL_TICKS;
        if (clientPhaseTicks >= recoil) return 0f;
        return -OWAttacksConstants.Rhinoceros.CRASH_RECOIL_SPEED * (1f - (float) clientPhaseTicks / recoil);
    }

    private float tickMomentum() {
        float top = chargeTopSpeed();

        float loss = this.entityData.get(CHARGE_LOSS);
        if (loss > seenLoss) riddenSpeed -= (loss - seenLoss) * top;
        seenLoss = loss;

        int hits = getChargeHits();
        if (hits > momentumSeenHits) riddenSpeed *= OWAttacksConstants.Rhinoceros.CHARGE_HIT_SLOWDOWN;
        momentumSeenHits = hits;

        braking = true;
        if (riderBraking) {
            riddenSpeed = Math.max(0f, riddenSpeed * OWAttacksConstants.Rhinoceros.CHARGE_BRAKE_GLIDE);
            return riddenSpeed;
        }

        if (clientPhaseTicks <= 2) riddenSpeed = Math.max(riddenSpeed, top * OWAttacksConstants.Rhinoceros.CHARGE_LAUNCH_RATIO);
        riddenSpeed = Math.min(top, riddenSpeed + top / OWAttacksConstants.Rhinoceros.CHARGE_ACCEL_TICKS);
        if (this.horizontalCollision) riddenSpeed *= OWAttacksConstants.Rhinoceros.CHARGE_COLLISION_SLOWDOWN;
        riddenSpeed = Math.max(top * OWAttacksConstants.Rhinoceros.CHARGE_FLOOR_RATIO, riddenSpeed);
        return riddenSpeed;
    }

    private float tickNormalSpeed(Player player) {
        if (this.isSitting() || this.jumping) {
            riddenSpeed = 0f;
            braking = false;
            return 0f;
        }

        float ramp = gaugeRamp();
        float target;
        if (player.zza < 0 && !isRunning()) target = -this.getSpeed() * 0.2f;
        else if (player.zza == 0) target = 0f;
        else if (isRunning()) target = sprintTopSpeed() * Mth.lerp(ramp, SPRINT_START_RATIO, 1f);
        else target = (this.getSpeed() / 3) * (vehicleWalkSpeedMultiplier() / 2);

        if (braking) {
            riddenSpeed *= OWAttacksConstants.Rhinoceros.CHARGE_BRAKE_GLIDE;
            if (riddenSpeed > Math.max(0f, target) + 0.01f) return riddenSpeed;
            braking = false;
        }

        float response = Math.abs(target) >= Math.abs(riddenSpeed)
                ? RIDDEN_ACCEL_RESPONSE
                : Mth.lerp(ramp, RIDDEN_BRAKE_RESPONSE, RIDDEN_BRAKE_RESPONSE_FULL);
        riddenSpeed += (target - riddenSpeed) * response;
        if (Math.abs(riddenSpeed) < 1.0e-4f) riddenSpeed = 0f;
        return riddenSpeed;
    }

    private void updateGauge(int phase) {
        float speedGauge = Mth.clamp(riddenSpeed / chargeMaxSpeed(), 0f, 1f) * FULL_GAUGE;
        float wanted = switch (phase) {
            case CHARGE_RUN -> speedGauge;
            case CHARGE_STUN, CHARGE_IMPACT -> 0f;
            default -> braking ? Math.max(this.getAcceleration(), speedGauge) : this.getAcceleration();
        };
        float response = phase == CHARGE_RUN || wanted >= gaugeDisplay ? 0.5f : GAUGE_DISPLAY_RESPONSE;
        gaugeDisplay += (Math.min(FULL_GAUGE, wanted) - gaugeDisplay) * response;
    }

    public void brakeLocally() {
        if (isChargeRunning()) riderBraking = true;
    }

    @Override
    public float getChargeDisplay() {
        return gaugeDisplay;
    }

    @Override
    public boolean isChargeBarFull() {
        return gaugeDisplay >= FULL_GAUGE * 0.985f;
    }

    @Override
    public float windRushTarget(Player rider) {
        if (this.getPassengers().indexOf(rider) != 0) return 0f;
        if (isChargeRunning()) return chargeSpeedRatio();
        return super.windRushTarget(rider);
    }

    private void tickClientCharge() {
        double dx = this.getX() - this.xo;
        double dz = this.getZ() - this.zo;
        float ratio = Mth.clamp((float) Math.sqrt(dx * dx + dz * dz) / chargeMaxSpeed(), 0f, 1f);
        clientSpeedRatio += (ratio - clientSpeedRatio) * 0.35f;

        int phase = getChargePhase();
        if (phase != clientPhase) {
            onClientPhaseChanged(phase);
            clientPhase = phase;
            clientPhaseTicks = 0;
        } else {
            clientPhaseTicks++;
        }

        tickChargeBlends(phase);

        int hits = getChargeHits();
        if (hits > clientSeenHits && this.tickCount > 5) chargeShake = Math.max(chargeShake, 0.45f);
        clientSeenHits = hits;
        chargeShake *= 0.86f;
        if (chargeShake < 0.01f) chargeShake = 0f;

        if (phase == CHARGE_RUN && this.onGround() && --clientThudTimer <= 0) playChargeThud();
    }

    private void tickChargeBlends(int phase) {
        pawBlendO = pawBlend;
        runBlendO = runBlend;
        stunBlendO = stunBlend;
        pawBlend = approach(pawBlend, phase == CHARGE_PAW ? 1f : 0f, 0.2f);
        tickPawTime(phase);
        runBlend = approach(runBlend, phase == CHARGE_RUN ? 1f : 0f, phase == CHARGE_IMPACT ? 1f : 0.2f);
        stunBlend = approach(stunBlend, phase == CHARGE_STUN ? 1f : 0f, phase == CHARGE_STUN ? 0.5f : 0.125f);

        if (phase != CHARGE_RUN && runBlend <= 0f) this.chargeRunAnimationState.stop();
        if (phase != CHARGE_STUN && stunBlend <= 0f) this.chargeStunAnimationState.stop();
        if (phase != CHARGE_IMPACT) this.chargeImpactAnimationState.stop();
    }

    private void tickPawTime(int phase) {
        pawTimeO = pawTime;
        if (phase != CHARGE_PAW) return;

        float held = gaugeRamp();
        pawTime += Mth.lerp(held, OWAttacksConstants.Rhinoceros.CHARGE_PAW_RATE_SLOW, OWAttacksConstants.Rhinoceros.CHARGE_PAW_RATE_FAST) / 20f;
        if (pawTime >= PAW_LOOP_END && pawTime < PAW_BRACE_START) {
            float shift = held >= 1f ? PAW_BRACE_START - PAW_LOOP_END : PAW_LOOP_START - PAW_LOOP_END;
            pawTime += shift;
            pawTimeO += shift;
        }
        pawTime = Math.min(pawTime, PAW_END);
    }

    private void playChargeThud() {
        clientThudTimer = Math.round(Mth.lerp(clientSpeedRatio, 8f, 5f));
        BlockState below = this.getBlockStateOn();
        if (!below.isAir()) {
            SoundType soundType = below.getSoundType(this.level(), this.blockPosition(), this);
            this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), soundType.getStepSound(), this.getSoundSource(),
                    soundType.getVolume() * 0.9f, soundType.getPitch() * 0.55f, false);
        }
        this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.RAVAGER_STEP, this.getSoundSource(),
                0.8f, 0.6f + this.random.nextFloat() * 0.1f, false);
        net.tiew.operationWild.event.ClientEvents.addGroundShake(this, true);
    }

    private void onClientPhaseChanged(int phase) {
        switch (phase) {
            case CHARGE_PAW -> {
                pawTime = 0f;
                pawTimeO = 0f;
            }
            case CHARGE_RUN -> {
                this.chargeRunAnimationState.start(this.tickCount);
                clientThudTimer = 0;
            }
            case CHARGE_IMPACT -> {
                this.chargeImpactAnimationState.start(this.tickCount);
                chargeShake = 0.9f;
                net.tiew.operationWild.event.ClientEvents.addGroundShake(this, true);
            }
            case CHARGE_STUN -> {
                this.chargeStunAnimationState.start(this.tickCount);
                chargeShake = 1.2f;
                net.tiew.operationWild.event.ClientEvents.addGroundShake(this, true);
            }
            default -> {
            }
        }
    }

    private static float approach(float value, float target, float step) {
        return value < target ? Math.min(target, value + step) : Math.max(target, value - step);
    }

    @Override
    protected double getBaseRiderYOffset() {
        return this.getBbHeight() * RIDER_HEIGHT_FACTOR * this.getScale();
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction function) {
        if (!this.hasPassenger(passenger) || this.touchingUnloadedChunk()) return;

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
        return this.getPassengers().isEmpty();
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

            this.setVariant(chooseRhinocerosVariant());
            this.setInitialVariant(this.getVariant());
        }
        this.foodWanted = FOOD_WANTED_MIN + this.random.nextInt(FOOD_WANTED_MAX - FOOD_WANTED_MIN + 1);
        return data;
    }

    private RhinocerosVariant chooseRhinocerosVariant() {
        int roll = this.random.nextInt(100);
        if (roll < 15) return RhinocerosVariant.RED;
        if (roll < 40) return RhinocerosVariant.LIGHT;
        return RhinocerosVariant.DEFAULT;
    }

    // ==================================================
    //                    ANIMATIONS
    // ==================================================

    private void setupAnimationState() {
        createIdleAnimation(true);
        createSitAnimation(true);

        boolean napPose = this.isNapping() || (this.isSleeping() && !this.hasSedationAnimations());
        createTransitionAnimation("rhinocerosNapIn", napInState, napPose, NAP_TRANSITION_TICKS);
        createTransitionAnimation("rhinocerosNapOut", napOutState, !napPose, NAP_TRANSITION_TICKS);

        handleIdleGestures();
        setupComboAnimations();

        int thunder = this.entityData.get(DATA_THUNDER_TICKS);
        if (thunder > 0 && !thunderAnimationState.isStarted()) {
            thunderAnimationState.start(this.tickCount - (OWAttacksConstants.Rhinoceros.THUNDER_TICKS - thunder));
        } else if (thunder <= 0 && thunderAnimationState.isStarted()) {
            thunderAnimationState.stop();
        }
    }

    private void handleIdleGestures() {
        if (idleGestureTicks > 0 && --idleGestureTicks <= 0) this.idleGestureAnimationState.stop();
        if (!canPlayIdleGesture()) {
            if (idleGestureTicks > 0) {
                idleGestureTicks = 0;
                this.idleGestureAnimationState.stop();
            }
            return;
        }
        if (idleGestureTicks > 0 || --idleGestureCooldown > 0) return;

        idleGestureCooldown = IDLE_GESTURE_MIN_DELAY + this.random.nextInt(IDLE_GESTURE_MAX_DELAY - IDLE_GESTURE_MIN_DELAY);
        this.idleGestureAnimationState.start(this.tickCount);
        idleGestureTicks = IDLE_GESTURE_TICKS;
    }

    public boolean canPlayIdleGesture() {
        return this.getTarget() == null && !this.isNapping() && !this.isSleeping() && !this.isSitting() && !this.isMoving()
                && !this.isInWater() && !this.isCombo() && getChargePhase() == CHARGE_NONE && !isKnockedOut() && !isThunderActive();
    }

    private void setupComboAnimations() {
        setupComboAnimation(1, attack1Combo, attack1ComboTimer, (int) (33 / comboSpeedMultiplier));
        setupComboAnimation(2, attack2Combo, attack2ComboTimer, (int) (32 / comboSpeedMultiplier));
        setupComboAnimation(3, attack3Combo, attack3ComboTimer, (int) (35 / comboSpeedMultiplier));
    }

    private void setupComboAnimation(int comboNumber, AnimationState animationState, int timer, int maxTimer) {
        timer = tickComboAnimation(comboNumber, animationState, timer, maxTimer, this.isCombo(comboNumber));

        switch (comboNumber) {
            case 1: attack1ComboTimer = timer; break;
            case 2: attack2ComboTimer = timer; break;
            case 3: attack3ComboTimer = timer; break;
        }
    }

    public float pawBlend(float partialTick) { return Mth.lerp(partialTick, pawBlendO, pawBlend); }

    public float pawSeconds(float partialTick) { return Mth.lerp(partialTick, pawTimeO, pawTime); }

    public float runBlend(float partialTick) { return Mth.lerp(partialTick, runBlendO, runBlend); }

    public float stunBlend(float partialTick) { return Mth.lerp(partialTick, stunBlendO, stunBlend); }

    // ==================================================
    //                    ACCESSEURS
    // ==================================================

    @Override
    public void setVariant(OWEntity entity, int variant) {
        if (entity instanceof RhinocerosEntity rhinoceros) {
            rhinoceros.setVariant(RhinocerosVariant.byId(variant));
            rhinoceros.setInitialVariant(RhinocerosVariant.byId(variant));
        }
    }

    public RhinocerosVariant getVariant() {
        return RhinocerosVariant.byId(this.getTypeVariant() & 255);
    }

    public void setVariant(RhinocerosVariant variant) {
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

    public RhinocerosVariant getInitialVariant() {
        return RhinocerosVariant.byId(this.entityData.get(DATA_INITIAL_VARIANT));
    }

    public void setInitialVariant(RhinocerosVariant variant) {
        this.entityData.set(DATA_INITIAL_VARIANT, variant.getId());
    }

    public int getChargePhase() { return this.entityData.get(CHARGE_PHASE); }

    public int getChargeHits() { return this.entityData.get(CHARGE_HITS); }

    public float getChargeShake() { return chargeShake; }

    public float getPawProgress() { return getChargePhase() == CHARGE_PAW ? gaugeRamp() : 0f; }

    public boolean isChargeRunning() { return getChargePhase() == CHARGE_RUN; }

    public boolean isChargeActive() { return getChargePhase() == CHARGE_PAW || getChargePhase() == CHARGE_RUN; }

    public boolean isChargeStaggered() { return getChargePhase() == CHARGE_IMPACT || getChargePhase() == CHARGE_STUN; }

    public boolean isChargeLaunchable() {
        return getPawProgress() * OWAttacksConstants.Rhinoceros.CHARGE_FULL_TICKS >= OWAttacksConstants.Rhinoceros.CHARGE_MIN_TICKS;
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

    private static final List<OWSedationImpact> SEDATION_IMPACTS = List.of(
            new OWSedationImpact(31, -11f, 0f, 1.0f),
            new OWSedationImpact(36, -10f, 24f, 0.4f)
    );

    @Override
    public List<OWSedationImpact> sedationImpacts() {
        return SEDATION_IMPACTS;
    }

    @Override
    protected int experienceRewardMin() {
        return 8;
    }

    @Override
    protected int experienceRewardMax() {
        return 12;
    }

    class RhinocerosMeleeAttackGoal extends MeleeAttackGoal {

        public RhinocerosMeleeAttackGoal() {
            super(RhinocerosEntity.this, 2.0, true);
        }

        @Override
        public boolean canUse() {
            if (RhinocerosEntity.this.isSedatedFleeing()) return false;
            return super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            if (RhinocerosEntity.this.isSedatedFleeing()) return false;
            return super.canContinueToUse();
        }

        @Override
        public void start() {
            super.start();
            RhinocerosEntity.this.setRunning(true);
        }

        @Override
        public void stop() {
            super.stop();
            RhinocerosEntity.this.setRunning(false);
        }

        @Override
        protected boolean canPerformAttack(LivingEntity entity) {
            double reach = OWAttacksConstants.Rhinoceros.MELEE_REACH;
            return this.isTimeToAttack()
                    && this.mob.distanceToSqr(entity) <= reach * reach
                    && this.mob.getSensing().hasLineOfSight(entity);
        }

        @Override
        protected void checkAndPerformAttack(LivingEntity target) {
            if (this.mob.hasEffect(OWEffects.FRACTURE.getDelegate())) return;
            if (!this.canPerformAttack(target)) return;

            if (!RhinocerosEntity.this.isCombo()) {
                RhinocerosEntity.this.setCombo(true, 1);
            } else if (RhinocerosEntity.this.isPauseCombo()) {
                RhinocerosEntity.this.playerContinueCombo = true;
            }
        }
    }
}
