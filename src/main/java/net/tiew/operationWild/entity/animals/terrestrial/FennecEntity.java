package net.tiew.operationWild.entity.animals.terrestrial;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.core.OWTags;
import net.tiew.operationWild.core.OWUtils;
import net.tiew.operationWild.effect.OWEffects;
import net.tiew.operationWild.entity.IOWCarriedCompanion;
import net.tiew.operationWild.entity.OWCarriedCompanions;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.attacks.OWAttackIds;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants.Fennec;
import net.tiew.operationWild.entity.attacks.OWPistePassives;
import net.tiew.operationWild.entity.breakout.OWBreakLevel;
import net.tiew.operationWild.entity.config.IOWEntity;
import net.tiew.operationWild.entity.config.IOWTamable;
import net.tiew.operationWild.entity.config.OWEntityConfig;
import net.tiew.operationWild.entity.goals.NapGoal;
import net.tiew.operationWild.entity.goals.global.OWBreedGoal;
import net.tiew.operationWild.entity.goals.global.OWHurtByTargetGoal;
import net.tiew.operationWild.entity.goals.global.OWPanicGoal;
import net.tiew.operationWild.entity.goals.global.OWRandomLookAroundGoal;
import net.tiew.operationWild.entity.misc.FennecPounce;
import net.tiew.operationWild.entity.taming.OWSedationImpact;
import net.tiew.operationWild.entity.variants.FennecVariant;
import net.tiew.operationWild.sound.OWSounds;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.tiew.operationWild.entity.skin.OWSkinFx;

public class FennecEntity extends OWEntity implements IOWEntity, IOWTamable, IOWCarriedCompanion {

    // ==================================================
    //              CONSTANTES PRINCIPALES
    // ==================================================

    public static final double TAMING_EXPERIENCE = 30.0;
    public static final int MAX_SOMNOLENCE = 80;
    public static final int SOMNOLENCE_LOSS_INTERVAL = 3;
    public static final int ENTITY_COLOR = 0xd9bf92;
    public static final int DEFAULT_SKIN_INDEX = 0;

    public static final int CLIMB_TICKS = 18;
    public static final int HOP_TICKS = 14;
    public static final float CARRIED_SCALE = 0.88f;
    public static final float NECK_YAW_OFFSET = 90f;
    public static final float CROUCH_TILT_DEGREES = 22f;

    public static final int POUNCE_NONE = 0;
    public static final int POUNCE_CHARGING = 1;
    public static final int POUNCE_FLIGHT = 2;
    public static final int POUNCE_LATCH = 3;
    public static final int POUNCE_LANDED = 4;
    public static final int POUNCE_RETURN = 5;

    private static final int SEDATION_WAKE_TICKS = 50;
    private static final int SOMNOLENCE_LOSS_INTERVAL_ASLEEP = 30;
    public static final int FOOD_WANTED_MIN = 3;
    public static final int FOOD_WANTED_MAX = 5;
    private static final float MAX_VITAL_ENERGY = 200f;
    private static final float RED_VARIANT_CHANCE = 0.25f;

    private static final double NECK_HEIGHT = 1.14;
    private static final double NECK_BACK = 0.24;
    private static final double NECK_SIDE = 0.14;
    private static final double CROUCH_DROP = 0.28;
    private static final double CROUCH_BACK = -0.05;
    private static final float CROUCH_BLEND = 0.35f;

    private static final int CARRY_TOGGLE_COOLDOWN = 10;
    private static final double HUNTER_RELEASE_RANGE = 24.0;
    private static final int NAP_COOLDOWN_AFTER_DISMOUNT = 200;
    private static final int CARRIER_RESTORE_TIMEOUT = 600;
    private static final double CARRIER_RESTORE_RANGE = 8.0;
    private static final double HOP_DISTANCE = 1.4;
    private static final int POUNCE_CHARGE_TIMEOUT = 600;

    private static final int IDLE_GESTURE_MIN_DELAY = 400;
    private static final int IDLE_GESTURE_MAX_DELAY = 900;
    private static final int GESTURE_TILT = 0;
    private static final int GESTURE_TAIL_CHASE = 1;
    private static final int GESTURE_SCRATCH = 2;
    private static final int GESTURE_SNEEZE = 3;
    private static final int[] GESTURE_TICKS = {60, 70, 60, 40};

    private static final EntityDataAccessor<Integer> DATA_INITIAL_VARIANT = SynchedEntityData.defineId(FennecEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CLIMB_TIMER = SynchedEntityData.defineId(FennecEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CLIMB_MOUNTING = SynchedEntityData.defineId(FennecEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> POUNCE_PHASE = SynchedEntityData.defineId(FennecEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> POUNCE_CARRIER = SynchedEntityData.defineId(FennecEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> POUNCE_TARGET = SynchedEntityData.defineId(FennecEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> POUNCE_DURATION = SynchedEntityData.defineId(FennecEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> POUNCE_COOLDOWN = SynchedEntityData.defineId(FennecEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> POUNCE_SERIAL = SynchedEntityData.defineId(FennecEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Vector3f> POUNCE_ORIGIN = SynchedEntityData.defineId(FennecEntity.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Vector3f> POUNCE_VELOCITY = SynchedEntityData.defineId(FennecEntity.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Integer> HEARING_TIMER = SynchedEntityData.defineId(FennecEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> HEARING_TOTAL = SynchedEntityData.defineId(FennecEntity.class, EntityDataSerializers.INT);

    // ==================================================
    //             COMPTEURS ET ANIMATIONS
    // ==================================================

    public final AnimationState neckIdleAnimationState = new AnimationState();
    public final AnimationState climbOnAnimationState = new AnimationState();
    public final AnimationState jumpOffAnimationState = new AnimationState();
    public final AnimationState pounceChargeAnimationState = new AnimationState();
    public final AnimationState pounceAirAnimationState = new AnimationState();
    public final AnimationState latchAnimationState = new AnimationState();
    public final AnimationState listenAnimationState = new AnimationState();
    public final AnimationState sitInState = new AnimationState();
    public final AnimationState sitOutState = new AnimationState();
    public final AnimationState napInState = new AnimationState();
    public final AnimationState napOutState = new AnimationState();
    public final AnimationState tiltAnimationState = new AnimationState();
    public final AnimationState tailChaseAnimationState = new AnimationState();
    public final AnimationState scratchAnimationState = new AnimationState();
    public final AnimationState sneezeAnimationState = new AnimationState();

    private int idleGestureTicks = 0;
    private int idleGestureCooldown = IDLE_GESTURE_MIN_DELAY;
    private int idleGesture = -1;

    // ==================================================
    //                VARIABLES PROPRES
    // ==================================================

    public float crouchAmount = 0f;
    public float crouchAmountO = 0f;

    public float perchLastAge = Float.NaN;
    public float perchLastCarrierYaw = Float.NaN;
    public float perchTurnRate = 0f;
    public float perchRoll = 0f;
    public float perchSway = 0f;
    public float perchSwayVelocity = 0f;
    public float perchPitch = 0f;
    public float perchPitchVelocity = 0f;
    public float perchSquash = 0f;
    public float perchSquashVelocity = 0f;
    public float perchLastVerticalSpeed = 0f;
    public boolean perchWasAirborne = false;
    public float perchTailLag = 0f;
    public float perchTailLagVelocity = 0f;
    public float perchEarLag = 0f;
    public float perchEarLagVelocity = 0f;
    public float listenBlend = 0f;
    public float listenBlendAge = Float.NaN;

    private int lastClimbTimer = 0;
    private boolean lastCarried = false;
    private int carryCooldown = 0;
    private int napCooldown = 0;
    private Vec3 climbStart = null;
    private Vec3 hopTarget = null;
    private int climbCarrierId = -1;
    private UUID pendingCarrier = null;
    private int pendingCarrierTicks = 0;

    private int pounceChargeStartTick = -1;
    private int pounceTicks = 0;
    private float pounceCharge = 0f;
    private Vec3 pounceVelocity = Vec3.ZERO;
    private Vec3 latchOffset = Vec3.ZERO;
    private Vec3 returnStart = null;
    private boolean chainUsed = false;
    private final Set<Integer> pounceVictims = new HashSet<>();

    private int lastPouncePhase = POUNCE_NONE;
    private int lastPounceSerial = 0;
    private int clientPounceTicks = 0;
    private Vec3 clientFlightPos = null;
    private Vec3 clientFlightVel = null;
    private boolean clientFlightStopped = false;
    public int pounceChargeTicksClient = 0;
    private int lastHearingTimer = 0;
    public int hearingPulseTicks = -1;

    public FennecEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
    }

    // ==================================================
    //            INTELLIGENCE ARTIFICIELLE
    // ==================================================

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 12.0)
                .add(Attributes.MOVEMENT_SPEED, 0.27D)
                .add(Attributes.FOLLOW_RANGE, 24.0D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();

        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new OWPanicGoal(this, 1.7f, 1.0, 0) {
            @Override
            protected boolean shouldPanic() {
                return !FennecEntity.this.isTame() && FennecEntity.this.getLastHurtByMob() != null;
            }

            @Override
            public void start() {
                super.start();
                FennecEntity.this.setState(2);
            }

            @Override
            public void stop() {
                super.stop();
                if (FennecEntity.this.getState() == 2) FennecEntity.this.resetState();
            }
        });
        this.goalSelector.addGoal(3, new FennecMeleeAttackGoal());
        this.goalSelector.addGoal(5, new NapGoal(this, 1.2f, 1200, true, true));
        this.goalSelector.addGoal(10, new OWBreedGoal(this, 1.0D));
        this.goalSelector.addGoal(10, new RandomStrollGoal(this, 0.8D) {
            @Override
            public boolean canUse() {
                return !FennecEntity.this.isCarried() && !FennecEntity.this.isClimbing() && !FennecEntity.this.isPouncing() && super.canUse();
            }
        });
        this.goalSelector.addGoal(11, new OWRandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new OWHurtByTargetGoal(this) {
            @Override
            public boolean canUse() {
                return FennecEntity.this.isTame() && !FennecEntity.this.isCarried() && super.canUse();
            }
        });
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_INITIAL_VARIANT, -1);
        builder.define(CLIMB_TIMER, 0);
        builder.define(CLIMB_MOUNTING, true);
        builder.define(POUNCE_PHASE, POUNCE_NONE);
        builder.define(POUNCE_CARRIER, -1);
        builder.define(POUNCE_TARGET, -1);
        builder.define(POUNCE_DURATION, 0);
        builder.define(POUNCE_COOLDOWN, 0);
        builder.define(POUNCE_SERIAL, 0);
        builder.define(POUNCE_ORIGIN, new Vector3f());
        builder.define(POUNCE_VELOCITY, new Vector3f());
        builder.define(HEARING_TIMER, 0);
        builder.define(HEARING_TOTAL, Fennec.HEARING_TICKS);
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
        return 2f;
    }

    @Override
    public double napParticleHeight() { return 0.3; }

    @Override
    public double napParticleForward() { return 0.4; }

    @Override
    public double getTamingExperience() {
        return TAMING_EXPERIENCE;
    }

    @Override
    public boolean hasStandardHeadPose() {
        return !this.isClimbing() && !this.isCarried() && !this.isPouncing();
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
    public boolean hasSedationAnimations() {
        return true;
    }

    @Override
    public int sedationWakeTicks() {
        return SEDATION_WAKE_TICKS;
    }

    @Override
    public float sedatedFleeSpeed() {
        return 1.6f;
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
        return OWEntityConfig.Archetypes.NORMAL;
    }

    @Override
    public OWEntityConfig.Diet getDiet() {
        return OWEntityConfig.Diet.OMNIVOROUS;
    }

    @Override
    public OWEntityConfig.Temperament getTemperament() {
        return OWEntityConfig.Temperament.PASSIVE;
    }

    @Override
    public ResourceLocation getTamingAdvancement() {
        return OWAdvancements.FENNEC_TAMED_ADVANCEMENT;
    }

    @Override
    public float getMaxVitalEnergy() {
        return MAX_VITAL_ENERGY * (1f + this.getLevel() / 100f);
    }

    @Override
    public float getVitalEnergyRecuperation() {
        return 0.35f * (1 + ((float) this.getLevel() / 50));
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
        return true;
    }

    @Override
    public float getRotationSpeed() {
        return 0.3f;
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
        return OWEntityRegistry.FENNEC.get().create(serverLevel);
    }

    @Override
    public boolean isFood(ItemStack itemStack) {
        return itemStack.is(OWTags.Items.FENNEC_FOOD);
    }

    @Override
    public Item favoriteFoodTier2() {
        return Items.SWEET_BERRIES;
    }

    @Override
    public Item favoriteFoodTier3() {
        return Items.RABBIT;
    }

    @Override
    public float getScale() {
        return super.getScale() <= 0 ? 1f : super.getScale();
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        if (isNapping() || isSleeping()) return null;
        return OWSounds.FENNEC_AMBIENT.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 360;
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource damageSource) {
        return OWSounds.FENNEC_HURT.get();
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return OWSounds.FENNEC_DEATH.get();
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 1.25f;
    }

    private long lastStepSoundMs = 0L;

    @Override
    public void playStepSound(BlockPos blockPos, BlockState blockState) {
    }

    private void playStepSoundFromAnimation(float pitchMod) {
        if (!this.level().isClientSide()) return;
        if (!this.onGround() || this.isInWater() || this.isPassenger() || isPouncing()) return;
        if (this.getDeltaMovement().horizontalDistanceSqr() < 0.0001) return;

        long now = this.stepClockMs;
        if (now - lastStepSoundMs < 140L) return;
        lastStepSoundMs = now;

        BlockState blockState = this.getBlockStateOn();
        if (blockState.isAir()) return;

        SoundType soundtype = blockState.getSoundType(this.level(), this.blockPosition(), this);
        this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), soundtype.getStepSound(),
                this.getSoundSource(), soundtype.getVolume() * 0.05F, soundtype.getPitch() * pitchMod * 1.4f, false);
    }

    public void onLeftFootDown() {
        playStepSoundFromAnimation(0.95f);
    }

    public void onRightFootDown() {
        playStepSoundFromAnimation(1.05f);
    }

    // ==================================================
    //             CORPS DU FONCTIONNEMENT
    // ==================================================

    @Override
    public void tick() {
        super.tick();

        // ------------ FONCTIONNEMENT GLOBAL ------------

        boolean finisher = this.getComboAttack() == 3;
        createCombo(finisher ? Fennec.FINISHER_TIME_MAX : Fennec.COMBO_TIME_MAX,
                finisher ? Fennec.FINISHER_TIME_TO_HIT : Fennec.COMBO_TIME_TO_HIT,
                finisher ? SoundEvents.PLAYER_ATTACK_KNOCKBACK : SoundEvents.PLAYER_ATTACK_WEAK,
                Fennec.COMBO_WIDTH, Fennec.COMBO_HEIGHT, Fennec.COMBO_REACH, finisher,
                finisher ? Fennec.FINISHER_KNOCKBACK : Fennec.COMBO_KNOCKBACK);
        if (isPauseCombo() && getComboAttack() == 3) {
            resetCombo(0);
            actualAttackNumber = 0;
        }

        if (carryCooldown > 0) carryCooldown--;
        if (napCooldown > 0) napCooldown--;

        setTamingPercentage(this.foodGiven, this.foodWanted);

        if (this.level().isClientSide()) {
            tickPounceClient();
            tickHearingClient();
            setupAnimationState();
        }
        if (this.isInResurrection()) this.setSleeping(true);

        // ------------ FONCTIONNEMENT PROPRE ------------

        if (!this.level().isClientSide()) {
            int cooldown = this.entityData.get(POUNCE_COOLDOWN);
            if (cooldown > 0) this.entityData.set(POUNCE_COOLDOWN, cooldown - 1);
            tickHearing();
            if (isPouncing()) {
                tickPounce();
                return;
            }
            if (getPouncePhase() == POUNCE_CHARGING) tickPounceCharge();
            handleCarrierClimb();
            handleCarrierRestore();

            if (isCarried() && (!this.isTame() || this.isInResurrection())) dismountFromCarrier();
        }
    }

    // ------------ BOND DU FENNEC ------------

    public boolean canStartPounce() {
        return isCarried() && getPouncePhase() == POUNCE_NONE && getPounceCooldown() <= 0 && !isClimbing() && this.isTame() && !this.isInResurrection();
    }

    public void startPounceCharge(Player sender) {
        if (getCarrier() != sender || !canStartPounce()) return;
        pounceChargeStartTick = this.tickCount;
        this.entityData.set(POUNCE_PHASE, POUNCE_CHARGING);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), OWSounds.FENNEC_CLIMB.get(), SoundSource.NEUTRAL, 0.5f, 1.5f);
    }

    public void cancelPounceCharge() {
        pounceChargeStartTick = -1;
        if (getPouncePhase() == POUNCE_CHARGING) this.entityData.set(POUNCE_PHASE, POUNCE_NONE);
    }

    private void tickPounceCharge() {
        if (getCarrier() == null || pounceChargeStartTick < 0 || this.tickCount - pounceChargeStartTick > POUNCE_CHARGE_TIMEOUT) cancelPounceCharge();
    }

    public void releasePounce(Player sender, float clientFactor) {
        if (getPouncePhase() != POUNCE_CHARGING || getCarrier() != sender || pounceChargeStartTick < 0) {
            cancelPounceCharge();
            return;
        }
        int held = this.tickCount - pounceChargeStartTick;
        cancelPounceCharge();
        if (held < Fennec.POUNCE_CHARGE_MIN_TICKS - 1 || lacksVitalEnergyFor(Fennec.POUNCE_ENERGY)) return;

        float serverFactor = Mth.clamp((held * 50f - Fennec.POUNCE_CHARGE_MIN_MS) / (float) (Fennec.POUNCE_CHARGE_MAX_MS - Fennec.POUNCE_CHARGE_MIN_MS), 0f, 1f);
        float charge = Mth.clamp(Math.min(clientFactor, serverFactor + 0.15f), 0f, 1f);
        this.setVitalEnergy(this.getVitalEnergy() + Fennec.POUNCE_ENERGY);

        Vec3 origin = FennecPounce.origin(sender, 1f);
        Vec3 velocity = FennecPounce.velocity(sender, 1f, charge);
        this.stopRiding();
        syncPassengersToCarrier(sender);

        pounceCharge = charge;
        chainUsed = false;
        pounceVictims.clear();
        this.entityData.set(POUNCE_CARRIER, sender.getId());
        launch(origin, velocity);
        OWCarriedCompanions.markAway(sender, this);

        this.level().playSound(null, origin.x, origin.y, origin.z, OWSounds.FENNEC_POUNCE.get(), SoundSource.PLAYERS, 0.9f, 0.95f + charge * 0.3f);
    }

    private void launch(Vec3 origin, Vec3 velocity) {
        pounceVelocity = velocity;
        this.noPhysics = true;
        this.setNoGravity(true);
        this.setDeltaMovement(Vec3.ZERO);
        this.fallDistance = 0f;
        this.setPos(origin);
        faceAlong(velocity);
        this.entityData.set(POUNCE_TARGET, -1);
        this.entityData.set(POUNCE_ORIGIN, origin.toVector3f());
        this.entityData.set(POUNCE_VELOCITY, velocity.toVector3f());
        this.entityData.set(POUNCE_SERIAL, this.entityData.get(POUNCE_SERIAL) + 1);
        setPouncePhase(POUNCE_FLIGHT);
    }

    public void recallPounce() {
        int phase = getPouncePhase();
        if (phase != POUNCE_FLIGHT && phase != POUNCE_LATCH && phase != POUNCE_LANDED) return;
        if (activePounceCarrier() == null) {
            landPounce();
            return;
        }
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), OWSounds.FENNEC_AMBIENT.get(), SoundSource.NEUTRAL, 0.7f, 1.4f);
        beginReturn(false);
    }

    private void setPouncePhase(int phase) {
        pounceTicks = 0;
        this.entityData.set(POUNCE_PHASE, phase);
    }

    private @Nullable Player activePounceCarrier() {
        if (!(this.level().getEntity(getPounceCarrierId()) instanceof Player carrier) || !carrier.isAlive() || carrier.isSpectator()) return null;
        return this.distanceToSqr(carrier) > Fennec.POUNCE_RETURN_LEASH * Fennec.POUNCE_RETURN_LEASH ? null : carrier;
    }

    private void tickPounce() {
        this.getNavigation().stop();
        this.setDeltaMovement(Vec3.ZERO);
        this.fallDistance = 0f;
        pounceTicks++;

        Player carrier = activePounceCarrier();
        if (carrier == null) {
            landPounce();
            return;
        }
        switch (getPouncePhase()) {
            case POUNCE_FLIGHT -> tickPounceFlight(carrier);
            case POUNCE_LATCH -> tickPounceLatch(carrier);
            case POUNCE_LANDED -> {
                if (pounceTicks >= Fennec.POUNCE_LAND_TICKS) beginReturn(false);
            }
            case POUNCE_RETURN -> tickPounceReturn(carrier);
            default -> { }
        }
    }

    private void tickPounceFlight(Player carrier) {
        HitResult hit = FennecPounce.stepHit(this.level(), this, this.position(), pounceVelocity,
                candidate -> FennecPounce.isTarget(this, carrier, candidate) && !pounceVictims.contains(candidate.getId()));
        if (hit instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof LivingEntity target) {
            beginLatch(target, entityHit.getLocation());
            return;
        }
        if (hit instanceof BlockHitResult blockHit) {
            landOnBlock(blockHit);
            return;
        }
        Vec3 next = this.position().add(pounceVelocity);
        this.setPos(next);
        faceAlong(pounceVelocity);
        pounceVelocity = FennecPounce.nextVelocity(this.level(), next, pounceVelocity);
        if (pounceTicks >= Fennec.POUNCE_MAX_FLIGHT_TICKS || next.y < this.level().getMinBuildHeight()) beginReturn(false);
    }

    private void landOnBlock(BlockHitResult hit) {
        Vec3 dir = pounceVelocity.normalize();
        this.setPos(hit.getLocation().subtract(dir.scale(0.2)));
        BlockState struck = this.level().getBlockState(hit.getBlockPos());
        if (this.level() instanceof ServerLevel server && !struck.isAir()) {
            Vec3 at = hit.getLocation();
            server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, struck), at.x, at.y, at.z, 10, 0.2, 0.1, 0.2, 0.12);
            SoundType sound = struck.getSoundType(server, hit.getBlockPos(), this);
            server.playSound(null, at.x, at.y, at.z, sound.getStepSound(), SoundSource.NEUTRAL, sound.getVolume() * 0.8f, sound.getPitch() * 1.2f);
        }
        if (hit.getDirection() != Direction.UP) {
            bonk();
            return;
        }
        this.setPos(hit.getLocation());
        faceAlong(new Vec3(dir.x, 0, dir.z));
        this.setXRot(0f);
        setPouncePhase(POUNCE_LANDED);
    }

    private void bonk() {
        if (this.level() instanceof ServerLevel server) {
            server.sendParticles(OWSkinFx.tint(this, ParticleTypes.CRIT), this.getX(), this.getY() + 0.2, this.getZ(), 6, 0.15, 0.15, 0.15, 0.2);
            server.playSound(null, this.getX(), this.getY(), this.getZ(), OWSounds.FENNEC_HURT.get(), SoundSource.NEUTRAL, 0.5f, 1.4f);
        }
        beginReturn(true);
    }

    private void beginLatch(LivingEntity target, Vec3 hit) {
        Vec3 dir = pounceVelocity.normalize();
        DamageSource source = this.damageSources().mobAttack(this);
        boolean blocked = target.isDamageSourceBlocked(source);
        float damage = this.getCombatDamage() * Mth.lerp(pounceCharge, Fennec.POUNCE_IMPACT_DAMAGE_MIN, Fennec.POUNCE_IMPACT_DAMAGE_MAX);
        target.hurt(source, damage);
        pounceVictims.add(target.getId());
        this.setPos(hit);
        if (blocked || !target.isAlive()) {
            this.setPos(hit.subtract(dir.scale(0.3)));
            bonk();
            return;
        }
        OWUtils.addVelocityResisted(this, target, dir.x * 0.2, 0.1, dir.z * 0.2);

        Vec3 offset = hit.subtract(target.position());
        double half = target.getBbWidth() * 0.5 + 0.06;
        Vec3 flat = new Vec3(offset.x, 0, offset.z);
        if (flat.lengthSqr() < 1.0e-4) flat = dir.scale(-1).multiply(1, 0, 1);
        flat = flat.normalize().scale(half);
        double height = Mth.clamp(offset.y, target.getBbHeight() * 0.4, target.getBbHeight() * 0.85);
        latchOffset = new Vec3(flat.x, height, flat.z).yRot(target.yBodyRot * Mth.DEG_TO_RAD);

        this.entityData.set(POUNCE_TARGET, target.getId());
        this.entityData.set(POUNCE_ORIGIN, latchOffset.toVector3f());
        setPouncePhase(POUNCE_LATCH);
        this.setPos(latchPoint(target, latchOffset));
        this.level().playSound(null, hit.x, hit.y, hit.z, SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.NEUTRAL, 0.8f, 1.35f);
        this.level().playSound(null, hit.x, hit.y, hit.z, OWSounds.FENNEC_SCRATCH.get(), SoundSource.NEUTRAL, 0.9f, 1.2f);
    }

    private void tickPounceLatch(Player carrier) {
        if (!(this.level().getEntity(this.entityData.get(POUNCE_TARGET)) instanceof LivingEntity target) || !target.isAlive()
                || pounceTicks > Fennec.POUNCE_LATCH_TICKS) {
            LivingEntity previous = this.level().getEntity(this.entityData.get(POUNCE_TARGET)) instanceof LivingEntity living ? living : null;
            if (!tryChainPounce(carrier, previous)) beginReturn(false);
            return;
        }
        this.setPos(latchPoint(target, latchOffset));
        faceAlong(target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(this.position()));
        if (pounceTicks % Fennec.POUNCE_SCRATCH_INTERVAL != 0) return;

        target.invulnerableTime = 0;
        target.hurt(this.damageSources().mobAttack(this), this.getCombatDamage() * Fennec.POUNCE_SCRATCH_DAMAGE);
        if (this.level() instanceof ServerLevel server) {
            server.sendParticles(OWSkinFx.tint(this, ParticleTypes.CRIT), this.getX(), this.getY() + 0.15, this.getZ(), 4, 0.12, 0.12, 0.12, 0.15);
        }
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), OWSounds.FENNEC_SCRATCH.get(), SoundSource.NEUTRAL, 0.5f,
                1.4f + this.random.nextFloat() * 0.3f);
    }

    private boolean tryChainPounce(Player carrier, @Nullable LivingEntity previous) {
        if (chainUsed || !OWPistePassives.has(this, OWPistePassives.CHAIN_POUNCE)) return false;
        Vec3 from = this.position();
        LivingEntity next = null;
        double best = Fennec.CHAIN_POUNCE_RADIUS * Fennec.CHAIN_POUNCE_RADIUS;
        for (LivingEntity candidate : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(Fennec.CHAIN_POUNCE_RADIUS))) {
            if (candidate == previous || pounceVictims.contains(candidate.getId()) || !FennecPounce.isTarget(this, carrier, candidate)) continue;
            if (!isHostileTo(candidate, carrier)) continue;
            double distance = candidate.distanceToSqr(from);
            if (distance < best) {
                best = distance;
                next = candidate;
            }
        }
        if (next == null) return false;
        chainUsed = true;
        Vec3 aim = next.position().add(0, next.getBbHeight() * 0.6, 0).subtract(from);
        double ticks = Fennec.CHAIN_POUNCE_TICKS;
        Vec3 velocity = new Vec3(aim.x / ticks, aim.y / ticks + Fennec.POUNCE_GRAVITY * ticks * 0.5, aim.z / ticks);
        launch(from, velocity);
        this.level().playSound(null, from.x, from.y, from.z, OWSounds.FENNEC_POUNCE.get(), SoundSource.NEUTRAL, 0.8f, 1.3f);
        return true;
    }

    private boolean isHostileTo(LivingEntity candidate, Player carrier) {
        if (candidate instanceof net.minecraft.world.entity.monster.Enemy) return true;
        if (candidate instanceof Mob mob && (mob.getTarget() == carrier || mob.getTarget() == this)) return true;
        return candidate.getLastHurtByMob() == carrier || carrier.getLastHurtByMob() == candidate || carrier.getLastHurtMob() == candidate;
    }

    public static Vec3 latchPoint(LivingEntity target, Vec3 localOffset) {
        return target.position().add(localOffset.yRot(-target.yBodyRot * Mth.DEG_TO_RAD));
    }

    private void beginReturn(boolean bonked) {
        Player carrier = activePounceCarrier();
        if (carrier == null) {
            landPounce();
            return;
        }
        returnStart = this.position();
        double distance = returnStart.distanceTo(returnEnd(carrier));
        int duration = Mth.clamp(Mth.ceil(6 + distance * 1.0), Fennec.POUNCE_RETURN_MIN_TICKS, Fennec.POUNCE_RETURN_MAX_TICKS);
        if (bonked) duration += Fennec.POUNCE_BONK_TICKS / 2;
        this.entityData.set(POUNCE_TARGET, -1);
        this.entityData.set(POUNCE_DURATION, duration);
        this.entityData.set(POUNCE_ORIGIN, returnStart.toVector3f());
        setPouncePhase(POUNCE_RETURN);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), OWSounds.FENNEC_CLIMB.get(), SoundSource.NEUTRAL, 0.7f, 1.3f);
    }

    private void tickPounceReturn(Player carrier) {
        int duration = Math.max(1, this.entityData.get(POUNCE_DURATION));
        float t = Math.min(1f, pounceTicks / (float) duration);
        Vec3 start = returnStart == null ? this.position() : returnStart;
        Vec3 previous = this.position();
        this.setPos(returnPoint(start, carrier, t));
        faceAlong(this.position().subtract(previous));
        if (t >= 1f) finishReturn(carrier);
    }

    public static Vec3 returnEnd(Player carrier) {
        return carrier.position().add(neckOffset(carrier.yBodyRot, carrier.getScale(), carrier.isCrouching() ? 1f : 0f));
    }

    public static Vec3 returnPoint(Vec3 start, Player carrier, float t) {
        Vec3 end = returnEnd(carrier);
        double height = 0.8 + start.distanceTo(end) * 0.09;
        return start.lerp(end, smooth(t)).add(0, height * 4.0 * t * (1.0 - t), 0);
    }

    private void finishReturn(Player carrier) {
        endPounceState(carrier);
        this.entityData.set(POUNCE_COOLDOWN, Fennec.POUNCE_COOLDOWN_TICKS);
        if (carrier.getPassengers().isEmpty() && this.startRiding(carrier, true)) {
            syncPassengersToCarrier(carrier);
            shakeOffHunters();
            this.level().playSound(null, carrier.getX(), carrier.getY(), carrier.getZ(),
                    SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.NEUTRAL, 0.6f, (float) OWUtils.generateRandomInterval(1.3, 1.5));
            return;
        }
        this.setPos(carrier.position());
    }

    private void landPounce() {
        Player carrier = this.level().getEntity(getPounceCarrierId()) instanceof Player player ? player : null;
        endPounceState(carrier);
        this.entityData.set(POUNCE_COOLDOWN, Fennec.POUNCE_COOLDOWN_TICKS);
        for (int i = 0; i < 8 && !this.level().noCollision(this); i++) this.setPos(this.getX(), Math.floor(this.getY()) + 1.0, this.getZ());
        this.setDeltaMovement(0, -0.1, 0);
    }

    private void endPounceState(@Nullable Player carrier) {
        if (carrier != null) OWCarriedCompanions.clearAway(carrier, this);
        returnStart = null;
        pounceTicks = 0;
        pounceCharge = 0f;
        pounceVelocity = Vec3.ZERO;
        latchOffset = Vec3.ZERO;
        chainUsed = false;
        pounceVictims.clear();
        pounceChargeStartTick = -1;
        this.noPhysics = false;
        this.setNoGravity(false);
        this.setXRot(0f);
        this.entityData.set(POUNCE_TARGET, -1);
        this.entityData.set(POUNCE_CARRIER, -1);
        this.entityData.set(POUNCE_PHASE, POUNCE_NONE);
        carryCooldown = CARRY_TOGGLE_COOLDOWN;
    }

    private void faceAlong(Vec3 direction) {
        double horizontal = direction.horizontalDistance();
        if (direction.lengthSqr() < 1.0e-6) return;
        float yaw = horizontal < 1.0e-4 ? this.getYRot() : (float) (Mth.atan2(direction.z, direction.x) * Mth.RAD_TO_DEG) - 90f;
        float pitch = (float) -(Mth.atan2(direction.y, horizontal) * Mth.RAD_TO_DEG);
        this.setYRot(yaw);
        this.setXRot(pitch);
        this.yBodyRot = yaw;
        this.setYHeadRot(yaw);
    }

    private boolean usesClientPounceMotion() {
        int phase = getPouncePhase();
        return phase == POUNCE_FLIGHT || phase == POUNCE_LATCH || phase == POUNCE_RETURN;
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        if (this.level().isClientSide() && usesClientPounceMotion()) return;
        super.lerpTo(x, y, z, yRot, xRot, steps);
    }

    private void tickPounceClient() {
        int phase = getPouncePhase();
        int serial = this.entityData.get(POUNCE_SERIAL);
        Player carrier = this.level().getEntity(getPounceCarrierId()) instanceof Player player ? player : null;
        if (phase != lastPouncePhase || (phase == POUNCE_FLIGHT && serial != lastPounceSerial)) {
            onClientPouncePhase(phase, carrier);
            lastPouncePhase = phase;
            lastPounceSerial = serial;
        }
        if (isPouncing() && carrier != null) OWCarriedCompanions.markAway(carrier, this);
        if (!isPouncing() || this.isPassenger()) return;
        clientPounceTicks++;

        switch (phase) {
            case POUNCE_FLIGHT -> {
                if (clientFlightPos == null || clientFlightVel == null) return;
                if (!clientFlightStopped) {
                    HitResult hit = carrier == null ? null : FennecPounce.stepHit(this.level(), this, carrier, clientFlightPos, clientFlightVel);
                    if (hit != null) {
                        clientFlightPos = hit.getLocation().subtract(clientFlightVel.normalize().scale(0.2));
                        clientFlightStopped = true;
                    } else {
                        clientFlightPos = clientFlightPos.add(clientFlightVel);
                        faceAlong(clientFlightVel);
                        clientFlightVel = FennecPounce.nextVelocity(this.level(), clientFlightPos, clientFlightVel);
                    }
                }
                this.setPos(clientFlightPos);
            }
            case POUNCE_LATCH -> {
                if (this.level().getEntity(this.entityData.get(POUNCE_TARGET)) instanceof LivingEntity target) {
                    this.setPos(latchPoint(target, new Vec3(this.entityData.get(POUNCE_ORIGIN))));
                    faceAlong(target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(this.position()));
                }
            }
            case POUNCE_RETURN -> {
                if (carrier == null) return;
                int duration = Math.max(1, this.entityData.get(POUNCE_DURATION));
                float t = Math.min(1f, clientPounceTicks / (float) duration);
                Vec3 previous = this.position();
                this.setPos(returnPoint(new Vec3(this.entityData.get(POUNCE_ORIGIN)), carrier, t));
                faceAlong(this.position().subtract(previous));
            }
            default -> { }
        }
    }

    private void onClientPouncePhase(int phase, @Nullable Player carrier) {
        clientPounceTicks = 0;
        if (phase == POUNCE_FLIGHT) {
            clientFlightPos = new Vec3(this.entityData.get(POUNCE_ORIGIN));
            clientFlightVel = new Vec3(this.entityData.get(POUNCE_VELOCITY));
            clientFlightStopped = false;
            this.lerpSteps = 0;
            this.setPos(clientFlightPos);
            faceAlong(clientFlightVel);
            this.setOldPosAndRot();
        } else if (phase == POUNCE_LATCH || phase == POUNCE_RETURN) {
            this.lerpSteps = 0;
        }
        if (phase == POUNCE_NONE && lastPouncePhase >= POUNCE_FLIGHT) {
            clientFlightPos = null;
            clientFlightVel = null;
            this.setXRot(0f);
            if (carrier != null) OWCarriedCompanions.clearAway(carrier, this);
        }
    }

    // ------------ OUÏE DU DÉSERT ------------

    public boolean activateHearing() {
        if (this.level().isClientSide()) return false;
        Player carrier = getCarrier();
        if (carrier == null || !this.isTame() || this.isInResurrection() || isHearing()) return false;
        if (isServerAttackOnCooldown(OWAttackIds.FENNEC_HEARING)) return false;
        if (lacksVitalEnergyFor(Fennec.HEARING_ENERGY)) {
            this.canShowVitalEnergyLack = true;
            return false;
        }
        if (getPouncePhase() == POUNCE_CHARGING) cancelPounceCharge();

        this.setVitalEnergy(this.getVitalEnergy() + Fennec.HEARING_ENERGY);
        this.startServerAttackCooldown(OWAttackIds.FENNEC_HEARING, Fennec.HEARING_COOLDOWN_TICKS);
        int total = OWPistePassives.has(this, OWPistePassives.LONG_ECHO) ? Fennec.HEARING_LONG_TICKS : Fennec.HEARING_TICKS;
        this.entityData.set(HEARING_TOTAL, total);
        this.entityData.set(HEARING_TIMER, total);
        this.level().playSound(null, carrier.getX(), carrier.getY() + 1.6, carrier.getZ(), OWSounds.FENNEC_LISTEN.get(), SoundSource.NEUTRAL, 1.0f, 1.0f);
        return true;
    }

    private void tickHearing() {
        int timer = this.entityData.get(HEARING_TIMER);
        if (timer <= 0) return;
        if (getCarrier() == null && !isPouncing()) {
            this.entityData.set(HEARING_TIMER, 0);
            return;
        }
        this.entityData.set(HEARING_TIMER, timer - 1);
    }

    private void tickHearingClient() {
        int timer = this.entityData.get(HEARING_TIMER);
        if (timer > lastHearingTimer + 1) hearingPulseTicks = 0;
        lastHearingTimer = timer;
        if (hearingPulseTicks >= 0 && ++hearingPulseTicks > Fennec.HEARING_PULSE_TICKS) hearingPulseTicks = -1;
    }

    public boolean isHearing() {
        return this.entityData.get(HEARING_TIMER) > 0;
    }

    public int getHearingTimer() {
        return this.entityData.get(HEARING_TIMER);
    }

    public double hearingRadius() {
        return this.entityData.get(HEARING_TOTAL) > Fennec.HEARING_TICKS ? Fennec.HEARING_LONG_RADIUS : Fennec.HEARING_RADIUS;
    }

    // ------------ PORTAGE EN ÉCHARPE ------------

    @Override
    public boolean requiresSaddleToRide() {
        return false;
    }

    @Override
    public Item acceptSaddle() {
        return Items.AIR;
    }

    @Override
    protected double followOwnerSpeedFactor() {
        return 11;
    }

    @Override
    public boolean canFollowOwner(LivingEntity owner) {
        return !isPouncing() && super.canFollowOwner(owner);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.level().isClientSide() || this.isKnockedOut()) return super.mobInteract(player, hand);
        if (hand != InteractionHand.MAIN_HAND) return super.mobInteract(player, hand);

        ItemStack stack = player.getItemInHand(hand);

        if (!this.isTame() || this.isBaby() || this.isInResurrection()) return super.mobInteract(player, hand);
        if (isFood(stack) && this.getHealth() < this.getMaxHealth()) return super.mobInteract(player, hand);

        if (isCarried()) {
            if (!player.isSteppingCarefully() || this.getVehicle() != player) return InteractionResult.PASS;
            dismountFromCarrier();
            return InteractionResult.SUCCESS;
        }

        if (player.isSteppingCarefully()) return super.mobInteract(player, hand);
        if (!stack.isEmpty()) return super.mobInteract(player, hand);
        if (carryCooldown > 0 || isClimbing() || isPouncing()) return InteractionResult.PASS;
        if (!this.hasTribePermission(player, net.tiew.operationWild.team.OWTribePermission.CONTROL)) return InteractionResult.PASS;
        if (!player.getPassengers().isEmpty()) return InteractionResult.PASS;

        if (isNapping() || isSleeping()) {
            setNap(false);
            setSleeping(false);
        }
        return beginClimb(player) ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    private boolean beginClimb(Player carrier) {
        this.setSitting(false);
        this.getNavigation().stop();
        this.setTarget(null);
        if (this.isCombo()) {
            resetCombo(0);
            actualAttackNumber = 0;
        }
        this.setDeltaMovement(Vec3.ZERO);
        this.noPhysics = true;
        this.climbStart = this.position();
        this.climbCarrierId = carrier.getId();
        this.entityData.set(CLIMB_MOUNTING, true);
        this.entityData.set(CLIMB_TIMER, CLIMB_TICKS);
        carryCooldown = CARRY_TOGGLE_COOLDOWN + CLIMB_TICKS;

        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                OWSounds.FENNEC_CLIMB.get(), SoundSource.NEUTRAL, 0.8f, (float) OWUtils.generateRandomInterval(1.0, 1.15));
        return true;
    }

    private void handleCarrierClimb() {
        int remaining = this.entityData.get(CLIMB_TIMER);
        if (remaining <= 0) return;

        boolean mounting = this.entityData.get(CLIMB_MOUNTING);
        Player carrier = this.level().getEntity(climbCarrierId) instanceof Player player && player.isAlive() ? player : null;
        if (mounting && carrier == null) {
            abortClimb();
            return;
        }

        int total = mounting ? CLIMB_TICKS : HOP_TICKS;
        this.entityData.set(CLIMB_TIMER, --remaining);
        float progress = 1f - remaining / (float) total;
        Vec3 from = climbStart == null ? this.position() : climbStart;

        if (mounting) {
            this.setPos(climbCurve(from, carrier, progress, this.crouchAmount));
            double dx = carrier.getX() - this.getX(), dz = carrier.getZ() - this.getZ();
            float toward = dx * dx + dz * dz > 1.0e-4 ? (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90f : this.getYRot();
            float settle = Mth.clamp((progress - 0.7f) / 0.3f, 0f, 1f);
            this.setYRot(Mth.rotLerp(settle, toward, carrier.yBodyRot + NECK_YAW_OFFSET));
        } else {
            Vec3 to = hopTarget == null ? this.position() : hopTarget;
            double eased = progress * progress * (3 - 2 * progress);
            double arc = 0.6 * 4.0 * progress * (1 - progress);
            this.setPos(from.lerp(to, eased).add(0, arc * (1 - progress * 0.5), 0));
        }
        this.yBodyRot = this.getYRot();
        this.setYHeadRot(this.getYRot());

        if (remaining > 0) return;

        abortClimb();
        if (!mounting) {
            this.setDeltaMovement(0, -0.1, 0);
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), OWSounds.FENNEC_CLIMB.get(), SoundSource.NEUTRAL, 0.6f, 1.25f);
            return;
        }
        if (!carrier.getPassengers().isEmpty()) return;
        if (!this.startRiding(carrier, true)) return;

        syncPassengersToCarrier(carrier);
        shakeOffHunters();
        this.level().playSound(null, carrier.getX(), carrier.getY(), carrier.getZ(),
                SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.NEUTRAL, 0.6f, (float) OWUtils.generateRandomInterval(1.3, 1.5));
        this.level().playSound(null, carrier.getX(), carrier.getY(), carrier.getZ(),
                OWSounds.FENNEC_AMBIENT.get(), SoundSource.NEUTRAL, 0.6f, 1.2f);
    }

    private static Vec3 climbCurve(Vec3 from, Player carrier, float progress, float crouch) {
        float yaw = carrier.yBodyRot * Mth.DEG_TO_RAD;
        Vec3 back = new Vec3(Mth.sin(yaw), 0, -Mth.cos(yaw));
        Vec3 behind = carrier.position().add(back.scale(0.55));
        Vec3 neck = carrier.position().add(neckOffset(carrier.yBodyRot, carrier.getScale(), crouch));

        if (progress < 0.3f) {
            float t = progress / 0.3f;
            float eased = t * t * (3f - 2f * t);
            Vec3 ground = new Vec3(behind.x, from.y, behind.z);
            return from.lerp(ground, eased).add(0, 0.1 * Mth.sin(t * Mth.PI * 2f) * (1f - t), 0);
        }
        float t = (progress - 0.3f) / 0.7f;
        Vec3 start = new Vec3(behind.x, Math.min(from.y, carrier.getY()), behind.z);
        double lift = (1.0 + 0.5 * carrier.getScale()) * 4.0 * t * (1.0 - t) * 0.5;
        return start.lerp(neck, t * t * (3f - 2f * t)).add(0, lift, 0);
    }

    private void abortClimb() {
        this.entityData.set(CLIMB_TIMER, 0);
        this.noPhysics = false;
        this.climbStart = null;
        this.hopTarget = null;
        this.climbCarrierId = -1;
    }

    public float climbProgress(float partialTicks) {
        int timer = this.entityData.get(CLIMB_TIMER);
        if (timer <= 0) return 0f;
        int total = isClimbMounting() ? CLIMB_TICKS : HOP_TICKS;
        return Mth.clamp(1f - (timer - partialTicks) / total, 0f, 1f);
    }

    public float climbScaleBlend(float partialTicks) {
        if (isPouncing()) return 1f;
        int timer = this.entityData.get(CLIMB_TIMER);
        if (timer <= 0) return isCarried() ? 1f : 0f;
        float progress = climbProgress(partialTicks);
        if (isClimbMounting()) return smooth(Mth.clamp((progress - 0.3f) / 0.7f, 0f, 1f));
        return 1f - smooth(Mth.clamp(progress / 0.8f, 0f, 1f));
    }

    private static float smooth(float t) {
        return t * t * (3f - 2f * t);
    }

    public boolean isClimbMounting() {
        return this.entityData.get(CLIMB_MOUNTING);
    }

    private void handleCarrierRestore() {
        if (pendingCarrier == null) return;

        if (isCarried() || ++pendingCarrierTicks > CARRIER_RESTORE_TIMEOUT) {
            pendingCarrier = null;
            pendingCarrierTicks = 0;
            return;
        }

        Player carrier = this.level().getPlayerByUUID(pendingCarrier);
        if (carrier == null || carrier.isRemoved()) return;
        if (this.distanceTo(carrier) > CARRIER_RESTORE_RANGE) return;
        if (!carrier.getPassengers().isEmpty()) return;

        pendingCarrier = null;
        pendingCarrierTicks = 0;
        if (this.startRiding(carrier, true)) {
            syncPassengersToCarrier(carrier);
            shakeOffHunters();
        }
    }

    @Override
    public void dismountFromCarrier() {
        if (isPouncing()) {
            recallPounce();
            return;
        }
        if (getPouncePhase() == POUNCE_CHARGING) cancelPounceCharge();
        Player carrier = getCarrier();
        Vec3 start = carrier == null ? this.position()
                : carrier.position().add(neckOffset(carrier.yBodyRot, carrier.getScale(), this.crouchAmount));
        this.stopRiding();
        carryCooldown = CARRY_TOGGLE_COOLDOWN + HOP_TICKS;
        napCooldown = NAP_COOLDOWN_AFTER_DISMOUNT;

        if (carrier == null) return;
        syncPassengersToCarrier(carrier);

        float yaw = carrier.yBodyRot * Mth.DEG_TO_RAD;
        Vec3 ahead = new Vec3(carrier.getX() - Mth.sin(yaw) * HOP_DISTANCE - Mth.cos(yaw) * 0.5, carrier.getY(),
                carrier.getZ() + Mth.cos(yaw) * HOP_DISTANCE - Mth.sin(yaw) * 0.5);
        boolean free = this.level().noCollision(this, this.getDimensions(this.getPose()).makeBoundingBox(ahead));
        this.hopTarget = free ? ahead : carrier.position();
        this.climbStart = start;
        this.climbCarrierId = carrier.getId();
        this.setPos(start);
        this.setYRot(carrier.yBodyRot);
        this.setDeltaMovement(Vec3.ZERO);
        this.noPhysics = true;
        this.entityData.set(CLIMB_MOUNTING, false);
        this.entityData.set(CLIMB_TIMER, HOP_TICKS);

        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                OWSounds.FENNEC_CLIMB.get(), SoundSource.NEUTRAL, 0.7f, 1.3f);
    }

    private static void syncPassengersToCarrier(Player carrier) {
        if (carrier instanceof ServerPlayer serverPlayer) {
            serverPlayer.connection.send(new ClientboundSetPassengersPacket(serverPlayer));
        }
    }

    public static Vec3 neckOffset(float yawDegrees, double scale, float crouch) {
        float yaw = yawDegrees * Mth.DEG_TO_RAD;
        double rightX = -Mth.cos(yaw);
        double rightZ = -Mth.sin(yaw);
        double forwardX = -Mth.sin(yaw);
        double forwardZ = Mth.cos(yaw);

        double side = NECK_SIDE * scale;
        double forward = -(NECK_BACK + CROUCH_BACK * crouch) * scale;

        return new Vec3(
                rightX * side + forwardX * forward,
                (NECK_HEIGHT - CROUCH_DROP * crouch) * scale,
                rightZ * side + forwardZ * forward);
    }

    @Override
    public boolean isCarried() {
        return this.getVehicle() instanceof Player;
    }

    public boolean isClimbing() {
        return this.entityData.get(CLIMB_TIMER) > 0;
    }

    public @Nullable Player getCarrier() {
        return this.getVehicle() instanceof Player player ? player : null;
    }

    @Override
    public boolean canStartNap() {
        return napCooldown <= 0 && !isClimbing() && !isCarried() && !isPouncing();
    }

    @Override
    public void rideTick() {
        super.rideTick();

        Player carrier = getCarrier();
        if (carrier == null) return;

        this.getNavigation().stop();

        this.crouchAmountO = this.crouchAmount;
        this.crouchAmount += ((carrier.isCrouching() ? 1f : 0f) - this.crouchAmount) * CROUCH_BLEND;

        Vec3 offset = neckOffset(carrier.yBodyRot, carrier.getScale(), this.crouchAmount);
        this.setPos(carrier.getX() + offset.x, carrier.getY() + offset.y, carrier.getZ() + offset.z);
        float yaw = carrier.yBodyRot + NECK_YAW_OFFSET;
        this.setYRot(yaw);
        this.yBodyRot = yaw;
        this.setYHeadRot(yaw);
        this.fallDistance = 0f;
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target != null && (isCarried() || isClimbing() || isNapping() || isSedatedFleeing() || isPouncing())) return;
        super.setTarget(target);
    }

    @Override
    public boolean hurt(DamageSource damageSource, float amount) {
        if (isPouncing() && !damageSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        if (isCarried() && isShieldedWhileCarried(damageSource)) return false;
        if (!this.isTame() && this.isSitting()) this.setSitting(false);
        return super.hurt(damageSource, amount);
    }

    private boolean isShieldedWhileCarried(DamageSource source) {
        if (source.is(DamageTypeTags.IS_EXPLOSION) || source.is(DamageTypeTags.IS_PROJECTILE)) return false;
        return source.getDirectEntity() instanceof LivingEntity;
    }

    @Override
    public boolean startRiding(Entity vehicle, boolean force) {
        if (vehicle instanceof Player && !force) return false;
        return super.startRiding(vehicle, force);
    }

    @Override
    protected boolean canRide(Entity vehicle) {
        return vehicle instanceof Player || super.canRide(vehicle);
    }

    @Override
    public boolean isPushable() {
        return !isCarried() && !isPouncing() && super.isPushable();
    }

    @Override
    public boolean isPickable() {
        return !isCarried() && !isPouncing() && super.isPickable();
    }

    @Override
    public boolean canBeHitByProjectile() {
        return this.isAlive() && !isCarried() && !isPouncing();
    }

    @Override
    public boolean canBeSeenAsEnemy() {
        return !isCarried() && !isPouncing() && super.canBeSeenAsEnemy();
    }

    private void shakeOffHunters() {
        for (Mob hunter : this.level().getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(HUNTER_RELEASE_RANGE))) {
            if (hunter.getTarget() == this) hunter.setTarget(null);
        }
    }

    @Override
    public void die(DamageSource damageSource) {
        if (!this.level().isClientSide()) {
            Player pounceCarrier = getPounceCarrier();
            if (pounceCarrier != null) OWCarriedCompanions.clearAway(pounceCarrier, this);
        }
        if (isCarried()) this.stopRiding();
        super.die(damageSource);
    }

    @Override
    public int arenaTerrainMask() {
        return net.tiew.operationWild.core.OWArena.Terrain.TERRESTRIAL.bit();
    }

    @Override
    public void onStunned() {
        super.onStunned();
        cancelPounceCharge();
    }

    // ==================================================
    //                    ANIMATIONS
    // ==================================================

    private void setupAnimationState() {
        boolean carried = isCarried();
        if (carried && !lastCarried) {
            this.perchSquashVelocity += 0.9f;
            this.perchLastAge = Float.NaN;
        }
        lastCarried = carried;

        if (carried) this.neckIdleAnimationState.startIfStopped(this.tickCount);
        else this.neckIdleAnimationState.stop();

        int climbTimer = this.entityData.get(CLIMB_TIMER);
        if (climbTimer > lastClimbTimer) {
            if (isClimbMounting()) {
                this.jumpOffAnimationState.stop();
                this.climbOnAnimationState.start(this.tickCount);
            } else {
                this.climbOnAnimationState.stop();
                this.jumpOffAnimationState.start(this.tickCount);
            }
        }
        if (climbTimer <= 0) {
            this.climbOnAnimationState.stop();
            this.jumpOffAnimationState.stop();
        }
        lastClimbTimer = climbTimer;

        int phase = getPouncePhase();
        if (phase == POUNCE_CHARGING) pounceChargeTicksClient++;
        else pounceChargeTicksClient = 0;
        if (phase == POUNCE_CHARGING) this.pounceChargeAnimationState.startIfStopped(this.tickCount);
        else this.pounceChargeAnimationState.stop();
        if (phase == POUNCE_FLIGHT || phase == POUNCE_RETURN || phase == POUNCE_LANDED) this.pounceAirAnimationState.startIfStopped(this.tickCount);
        else this.pounceAirAnimationState.stop();
        if (phase == POUNCE_LATCH) this.latchAnimationState.startIfStopped(this.tickCount);
        else this.latchAnimationState.stop();

        if (isHearing() || this.listenBlend > 0.01f) this.listenAnimationState.startIfStopped(this.tickCount);
        else this.listenAnimationState.stop();

        createIdleAnimation(true);

        boolean sitPose = this.isSitting() && !carried;
        createTransitionAnimation("fennecSitIn", sitInState, sitPose, 10);
        createTransitionAnimation("fennecSitOut", sitOutState, !sitPose, 10);
        createSitAnimation(!carried);
        if (carried) this.sittingAnimationState.stop();

        boolean napPose = isNapping() || (isSleeping() && !hasSedationAnimations());
        createTransitionAnimation("fennecNapIn", napInState, napPose, 15);
        createTransitionAnimation("fennecNapOut", napOutState, !napPose, 15);
        if (carried) {
            this.napInState.stop();
            this.napOutState.stop();
            this.sitInState.stop();
            this.sitOutState.stop();
        }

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
        idleGesture = this.random.nextInt(GESTURE_TICKS.length);
        idleGestureTicks = GESTURE_TICKS[idleGesture];
        gestureState(idleGesture).start(this.tickCount);
    }

    private AnimationState gestureState(int gesture) {
        return switch (gesture) {
            case GESTURE_TAIL_CHASE -> tailChaseAnimationState;
            case GESTURE_SCRATCH -> scratchAnimationState;
            case GESTURE_SNEEZE -> sneezeAnimationState;
            default -> tiltAnimationState;
        };
    }

    private void stopIdleGestures() {
        this.tiltAnimationState.stop();
        this.tailChaseAnimationState.stop();
        this.scratchAnimationState.stop();
        this.sneezeAnimationState.stop();
        idleGesture = -1;
    }

    public boolean canPlayIdleGesture() {
        return this.getTarget() == null && !this.isNapping() && !this.isSleeping() && !this.isMoving() && !this.isSitting()
                && !this.isInWater() && !this.isCombo() && !isKnockedOut() && !isClimbing() && !isCarried() && !isPouncing();
    }

    private void setupComboAnimations() {
        setupComboAnimation(1, attack1Combo, attack1ComboTimer, 27);
        setupComboAnimation(2, attack2Combo, attack2ComboTimer, 27);
        setupComboAnimation(3, attack3Combo, attack3ComboTimer, 36);
    }

    private void setupComboAnimation(int comboNumber, AnimationState animationState, int timer, int maxTimer) {
        timer = tickComboAnimation(comboNumber, animationState, timer, maxTimer, this.isCombo(comboNumber));

        switch (comboNumber) {
            case 1: attack1ComboTimer = timer; break;
            case 2: attack2ComboTimer = timer; break;
            case 3: attack3ComboTimer = timer; break;
        }
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor levelAccessor, DifficultyInstance difficultyInstance, MobSpawnType mobSpawnType, @Nullable SpawnGroupData spawnGroupData) {
        if (mobSpawnType != MobSpawnType.BREEDING) {
            this.setRandomAttributes(this, this.getAttributeBaseValue(Attributes.MAX_HEALTH), this.getAttributeBaseValue(Attributes.ATTACK_DAMAGE), this.getAttributeBaseValue(Attributes.MOVEMENT_SPEED));
            this.setBaseHealth((float) this.getAttributeBaseValue(Attributes.MAX_HEALTH) * 1.3f);
            this.setBaseDamage((float) this.getAttributeBaseValue(Attributes.ATTACK_DAMAGE));
            this.setBaseSpeed((float) this.getAttributeBaseValue(Attributes.MOVEMENT_SPEED));

            FennecVariant variant = this.random.nextFloat() < RED_VARIANT_CHANCE ? FennecVariant.RED : FennecVariant.DEFAULT;
            this.setVariant(variant);
            this.setInitialVariant(variant);
        }
        this.foodWanted = FOOD_WANTED_MIN + this.random.nextInt(FOOD_WANTED_MAX - FOOD_WANTED_MIN + 1);
        return super.finalizeSpawn(levelAccessor, difficultyInstance, mobSpawnType, spawnGroupData);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (OWEntity.NAPPING.equals(accessor) && !isNapping() && !isSleeping() && this.level().isClientSide()) {
            this.restAnimationState.stop();
        }
    }

    // ==================================================
    //                    ACCESSEURS
    // ==================================================

    @Override
    public void setVariant(OWEntity entity, int variant) {
        if (entity instanceof FennecEntity fennec) {
            fennec.setVariant(FennecVariant.byId(variant));
            fennec.setInitialVariant(FennecVariant.byId(variant));
        }
    }

    public FennecVariant getVariant() { return FennecVariant.byId(this.getTypeVariant() & 255); }

    public void setVariant(FennecVariant variant) { this.entityData.set(VARIANT, variant.getId() & 255); }

    @Override
    public void changeSkin(int skinIndex, boolean playingEffects) {
        super.changeSkin(skinIndex, playingEffects);
        this.setVariant(getInitialVariant());
    }

    @Override
    public void changeSkinSilent(int skinIndex) { changeSkin(skinIndex, false); }

    @Override
    public int getInitialTypeVariant() { return this.getInitialVariant().getId(); }

    public FennecVariant getInitialVariant() { return FennecVariant.byId(Math.max(0, this.entityData.get(DATA_INITIAL_VARIANT))); }

    public void setInitialVariant(FennecVariant variant) { this.entityData.set(DATA_INITIAL_VARIANT, variant.getId()); }

    public int getPouncePhase() { return this.entityData.get(POUNCE_PHASE); }

    public boolean isPouncing() { return getPouncePhase() >= POUNCE_FLIGHT; }

    public boolean isPounceCharging() { return getPouncePhase() == POUNCE_CHARGING; }

    public int getPounceCooldown() { return this.entityData.get(POUNCE_COOLDOWN); }

    public int getPounceCarrierId() { return this.entityData.get(POUNCE_CARRIER); }

    public @Nullable Player getPounceCarrier() {
        return isPouncing() && this.level().getEntity(getPounceCarrierId()) instanceof Player player ? player : null;
    }

    @Override
    public int awayCarrierId() {
        return isPouncing() ? getPounceCarrierId() : -1;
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

        Player carrier = getCarrier() != null ? getCarrier() : getPounceCarrier();
        if (carrier != null) tag.putUUID("neckCarrier", carrier.getUUID());
        else if (pendingCarrier != null) tag.putUUID("neckCarrier", pendingCarrier);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(DATA_INITIAL_VARIANT, tag.getInt("getInitialVariant"));
        this.entityData.set(VARIANT, tag.getInt("Variant"));
        this.foodGiven = tag.getInt("foodGiven");
        this.foodWanted = tag.getInt("foodWanted");
        this.pendingCarrier = tag.hasUUID("neckCarrier") ? tag.getUUID("neckCarrier") : null;
        this.pendingCarrierTicks = 0;
        this.setNoGravity(false);
        this.noPhysics = false;
        if (this.getSkinIndex() != 0) { this.nbtRestoring = true; this.changeSkin(this.getSkinIndex(), false); this.nbtRestoring = false; }
    }

    @Override
    protected int getDefaultSkinIndex() { return DEFAULT_SKIN_INDEX; }

    private static final List<OWSedationImpact> SEDATION_IMPACTS = List.of(
            new OWSedationImpact(22, -1.0f, 3.0f, 0.8f)
    );

    @Override
    public List<OWSedationImpact> sedationImpacts() {
        return SEDATION_IMPACTS;
    }

    @Override
    protected int experienceRewardMin() {
        return 1;
    }

    @Override
    protected int experienceRewardMax() {
        return 3;
    }

    class FennecMeleeAttackGoal extends MeleeAttackGoal {

        public FennecMeleeAttackGoal() {
            super(FennecEntity.this, 1.5, true);
        }

        @Override
        public boolean canUse() {
            if (blocked()) return false;
            return super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            if (blocked()) return false;
            return super.canContinueToUse();
        }

        private boolean blocked() {
            return FennecEntity.this.isSedatedFleeing() || FennecEntity.this.isCarried() || FennecEntity.this.isClimbing() || FennecEntity.this.isPouncing();
        }

        @Override
        protected boolean canPerformAttack(LivingEntity entity) {
            double reach = Fennec.MELEE_REACH * FennecEntity.this.getScale() + entity.getBbWidth() * 0.5;
            return this.isTimeToAttack()
                    && this.mob.distanceToSqr(entity) <= reach * reach
                    && this.mob.getSensing().hasLineOfSight(entity);
        }

        @Override
        protected void checkAndPerformAttack(LivingEntity target) {
            if (this.mob.hasEffect(OWEffects.FRACTURE.getDelegate())) return;
            if (!this.canPerformAttack(target)) return;

            if (!FennecEntity.this.isCombo()) {
                FennecEntity.this.setCombo(true, 1);
            } else if (FennecEntity.this.isPauseCombo()) {
                FennecEntity.this.playerContinueCombo = true;
            }
        }
    }
}
