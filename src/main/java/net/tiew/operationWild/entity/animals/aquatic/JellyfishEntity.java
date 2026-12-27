package net.tiew.operationWild.entity.animals.aquatic;

import net.tiew.operationWild.advancements.OWAdvancementAwards;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.core.OWTags;
import net.tiew.operationWild.core.OWUtils;
import net.tiew.operationWild.entity.IOWCarriedCompanion;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.OWWaterEntity;
import net.tiew.operationWild.entity.animals.terrestrial.ChameleonEntity;
import net.tiew.operationWild.entity.breakout.OWBreakLevel;
import net.tiew.operationWild.entity.config.IOWEntity;
import net.tiew.operationWild.entity.config.IOWTamable;
import net.tiew.operationWild.entity.config.OWEntityConfig;
import net.tiew.operationWild.entity.config.OWTargetLists;
import net.tiew.operationWild.entity.goals.global.OWRoamSwimGoal;
import net.tiew.operationWild.entity.misc.JellyfishShock;
import net.tiew.operationWild.entity.misc.Submarine;
import net.tiew.operationWild.entity.variants.JellyfishVariant;
import net.tiew.operationWild.sound.OWSounds;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;

import java.util.EnumSet;
import java.util.List;
import java.util.UUID;
import net.tiew.operationWild.entity.skin.OWSkinFx;

public class JellyfishEntity extends OWWaterEntity implements IOWEntity, IOWTamable, IOWCarriedCompanion {

    // ==================================================
    //              CONSTANTES PRINCIPALES
    // ==================================================

    public static final double TAMING_EXPERIENCE = 35.0;
    public static final int MAX_SOMNOLENCE = 600;
    public static final int SOMNOLENCE_LOSS_INTERVAL = 1;
    public static final int ENTITY_COLOR = 0x84C1D2;
    public static final int DEFAULT_SKIN_INDEX = 0;
    public static final int ULTIMATE_KILLS_REQUIRED = 5;
    private static final double WILD_SURFACE_MARGIN = 1.6;
    public static final double ARC_RANGE = 6.0;
    public static final float ARC_DAMAGE_FACTOR = 0.5f;
    public static final int ARC_MAX_TICKS = 200;
    public static final int ARC_COOLDOWN_THRESHOLD_TICKS = 20;
    public static final int ARC_COOLDOWN_TICKS = 140;
    private static final int ARC_GRACE_TICKS = 6;
    public static final float ARC_ENERGY_RATIO = 0.0075f;
    public static final int ARC_MIN_ENERGY_TICKS = 10;
    public static final int ARC_CHAIN_MAX = 5;
    public static final double ARC_CHAIN_RANGE = 3.0;
    public static final float ARC_CHAIN_FALLOFF = 0.2f;
    public static final int ARC_MEND_INTERVAL = 10;
    private static final int ARC_SOUND_INTERVAL = 10;
    public static final float ARC_MEND_AMOUNT = 1.0f;
    public static final double SHOCKWAVE_RADIUS = 8.0;
    public static final int SHOCKWAVE_JAM_TICKS = 100;
    public static final int SHOCKWAVE_STUN_TICKS = 100;
    public static final int SHOCKWAVE_SLOW_TICKS = 300;

    public static final double BASE_HEALTH = 8.0;
    public static final double BASE_DAMAGE = 1.5;
    public static final double BASE_SPEED = 0.06;

    public static final int CLIMB_TICKS = 18;
    public static final float CARRIED_SCALE = 0.6f;
    public static final float CROUCH_BLEND = 0.35f;
    public static final int SHOCK_TICKS = 12;
    public static final int SPIN_PERIOD_TICKS = 160;
    public static final double BELL_HEIGHT = 1.5625;
    public static final double RIM_HEIGHT = 1.3125;

    private static final int SEDATION_WAKE_TICKS = 40;
    private static final int SOMNOLENCE_LOSS_INTERVAL_ASLEEP = 3;
    public static final int FOOD_WANTED_MIN = 3;
    public static final int FOOD_WANTED_MAX = 6;
    private static final float MAX_VITAL_ENERGY = 300f;

    private static final double CARRY_LEFT = 0.0;
    private static final double CARRY_DEPTH = 0.04;
    private static final double CARRY_UP = 0.12;
    private static final double CLIMB_ARC = 0.8;
    private static final double HOP_ARC = 0.5;
    private static final double HOP_DISTANCE = 1.2;
    private static final int CARRY_TOGGLE_COOLDOWN = 10;
    private static final double HUNTER_RELEASE_RANGE = 24.0;
    private static final int CARRIER_RESTORE_TIMEOUT = 600;
    private static final double CARRIER_RESTORE_RANGE = 8.0;
    private static final int SIT_TRANSITION_TICKS = 20;
    private static final int MAX_AIR_SUPPLY = 1200;
    private static final int AIR_LOSS_OUT_OF_WATER = 1;
    private static final int AIR_GAIN_IN_WATER = 20;
    public static final int REHYDRATE_TICKS = 30;
    private static final float DRY_BLEND_RATE = 1f / 30f;
    private static final double WILD_CRUISE_SPEED = 0.035;
    private static final double WILD_MAX_SPEED = 0.07;
    private static final int DRIFT_PULSE_TICKS = 40;
    private static final int DRIFT_THRUST_TICKS = 14;
    private static final double DRIFT_THRUST = 0.0055;
    private static final double DRIFT_BUOYANCY = 0.003;
    private static final double DRIFT_VERTICAL_SHARE = 0.35;
    private static final int DRIFT_BOB_TICKS = 240;
    private static final float DRIFT_TURN_NOISE = 0.6f;
    private static final float DRIFT_TURN_DAMPING = 0.9f;
    private static final float GLOW_RATE = 0.25f;

    private static final EntityDataAccessor<Integer> DATA_INITIAL_VARIANT = SynchedEntityData.defineId(JellyfishEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ULTIMATE_KILL_COUNT = SynchedEntityData.defineId(JellyfishEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CLIMB_TIMER = SynchedEntityData.defineId(JellyfishEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CLIMB_MOUNTING = SynchedEntityData.defineId(JellyfishEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> ELECTRIFIED_TIMER = SynchedEntityData.defineId(JellyfishEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SHOCK_TIMER = SynchedEntityData.defineId(JellyfishEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SHOCK_TARGET = SynchedEntityData.defineId(JellyfishEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DRIED = SynchedEntityData.defineId(JellyfishEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> REHYDRATE_TIMER = SynchedEntityData.defineId(JellyfishEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> ARC_ACTIVE = SynchedEntityData.defineId(JellyfishEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<org.joml.Vector3f> ARC_POINT = SynchedEntityData.defineId(JellyfishEntity.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<CompoundTag> ARC_CHAIN = SynchedEntityData.defineId(JellyfishEntity.class, EntityDataSerializers.COMPOUND_TAG);
    private static final EntityDataAccessor<Integer> SHOCKWAVE_COUNT = SynchedEntityData.defineId(JellyfishEntity.class, EntityDataSerializers.INT);

    // ==================================================
    //             COMPTEURS ET ANIMATIONS
    // ==================================================

    public final AnimationState shockAnimationState = new AnimationState();
    public final AnimationState backShockAnimationState = new AnimationState();
    public final AnimationState climbOnAnimationState = new AnimationState();
    public final AnimationState jumpOffAnimationState = new AnimationState();
    public final AnimationState dryOutAnimationState = new AnimationState();
    public final AnimationState rehydrateAnimationState = new AnimationState();

    // ==================================================
    //                VARIABLES PROPRES
    // ==================================================

    public float crouchAmount = 0f;
    public float crouchAmountO = 0f;
    public float swimBlend = 0f;
    public float swimBlendO = 0f;
    public float landBlend = 0f;
    public float landBlendO = 0f;
    public float electricGlow = 0f;
    public float electricGlowO = 0f;
    private float driftYaw = Float.NaN;
    private float driftTurn = 0f;
    private int driftPhase = -1;
    public float dryBlend = 0f;
    public float dryBlendO = 0f;
    public float spinAngle = 0f;
    public float spinAngleO = 0f;

    public float perchLastCarrierYaw = Float.NaN;
    public float perchSway = 0f;
    public float perchSwayVelocity = 0f;
    public float perchBob = 0f;
    public float perchBobVelocity = 0f;
    public float perchLastVerticalSpeed = 0f;
    public float perchLastAge = Float.NaN;

    private int lastClimbTimer = 0;
    private int lastShockTimer = 0;
    private boolean lastDried = false;
    private int lastRehydrateTimer = 0;
    private int carryCooldown = 0;
    private boolean arcHeld = false;
    @Nullable private Entity arcTarget;
    private int arcGrace = 0;
    private int arcTicks = 0;
    private int arcClientTicks = 0;
    private Vec3 climbStart = null;
    private Vec3 hopTarget = null;
    private float hopYaw = 0f;
    private int climbCarrierId = -1;
    private UUID pendingCarrier = null;
    private int pendingCarrierTicks = 0;

    // ==================================================
    //            INTELLIGENCE ARTIFICIELLE
    // ==================================================

    public JellyfishEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
        this.moveControl = new OWSwimMoveControl(this);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
        this.lookControl = new SmoothSwimmingLookControl(this, 10);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, BASE_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, BASE_SPEED)
                .add(Attributes.FOLLOW_RANGE, 12.0D)
                .add(Attributes.ATTACK_DAMAGE, BASE_DAMAGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.0D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();

        this.goalSelector.addGoal(0, new TryFindWaterGoal(this) {
            @Override
            public boolean canUse() {
                return !JellyfishEntity.this.isCarried() && !JellyfishEntity.this.isClimbing() && super.canUse();
            }
        });
        this.goalSelector.addGoal(3, new JellyfishDriftToTargetGoal());
        this.goalSelector.addGoal(8, new OWRoamSwimGoal(this, 0.7D, 60, 10, 4) {
            @Override
            public boolean canUse() {
                return !JellyfishEntity.this.isCarried() && !JellyfishEntity.this.isClimbing() && super.canUse();
            }
        });
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_INITIAL_VARIANT, -1);
        builder.define(ULTIMATE_KILL_COUNT, 0);
        builder.define(CLIMB_TIMER, 0);
        builder.define(CLIMB_MOUNTING, true);
        builder.define(ELECTRIFIED_TIMER, 0);
        builder.define(SHOCK_TIMER, 0);
        builder.define(SHOCK_TARGET, -1);
        builder.define(DRIED, false);
        builder.define(REHYDRATE_TIMER, 0);
        builder.define(ARC_ACTIVE, false);
        builder.define(ARC_POINT, new org.joml.Vector3f());
        builder.define(ARC_CHAIN, new CompoundTag());
        builder.define(SHOCKWAVE_COUNT, 0);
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
        return 3f;
    }

    @Override
    public double getTamingExperience() {
        return TAMING_EXPERIENCE;
    }

    @Override
    public boolean hasStandardHeadPose() {
        return false;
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
        if (this.entityData == null) return OWEntityConfig.Archetypes.NORMAL;
        return isMending() ? OWEntityConfig.Archetypes.HEALER : OWEntityConfig.Archetypes.NORMAL;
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
        return OWTargetLists.JELLYFISH;
    }

    @Override
    public ResourceLocation getTamingAdvancement() {
        return OWAdvancements.JELLYFISH_TAMED_ADVANCEMENT;
    }

    @Override
    public float getMaxVitalEnergy() {
        return MAX_VITAL_ENERGY * (1f + this.getLevel() / 100f);
    }

    @Override
    public float getVitalEnergyRecuperation() {
        return 1.0f * (1 + ((float) this.getLevel() / 50));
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
    public float getRotationSpeed() {
        return 0.05f;
    }

    @Override
    protected boolean canLean() {
        return false;
    }

    @Override
    protected int sitTransitionTicks() {
        return SIT_TRANSITION_TICKS;
    }

    @Override
    public float getScale() {
        return super.getScale() <= 0 ? 1f : super.getScale();
    }

    @Override
    public int getMaxAirSupply() {
        return MAX_AIR_SUPPLY;
    }

    @Override
    protected int increaseAirSupply(int currentAir) {
        return currentAir;
    }

    @Override
    public int getMaxDepth() {
        return 30;
    }

    @Override
    protected double wildCruiseSpeed() {
        return WILD_CRUISE_SPEED;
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
        return OWEntityRegistry.JELLYFISH.get().create(serverLevel);
    }

    @Override
    public boolean isFood(ItemStack itemStack) {
        return itemStack.is(OWTags.Items.JELLYFISH_FOOD);
    }

    @Override
    public Item favoriteFoodTier2() {
        return Items.SALMON;
    }

    @Override
    public Item favoriteFoodTier3() {
        return Items.TROPICAL_FISH;
    }

    @Override
    public boolean requiresSaddleToRide() {
        return false;
    }

    @Override
    public Item acceptSaddle() {
        return Items.AIR;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.SLIME_HURT_SMALL;
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return SoundEvents.SLIME_DEATH_SMALL;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 1.25f;
    }

    @Override
    public void playStepSound(BlockPos blockPos, BlockState blockState) {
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

        setTamingPercentage(this.foodGiven, this.foodWanted);
        if (this.isInResurrection()) this.setSleeping(true);
        if (carryCooldown > 0) carryCooldown--;

        // ------------ FONCTIONNEMENT PROPRE ------------

        if (this.level().isClientSide()) {
            tickClientBlends();
            tickClientEffects();
            setupAnimationState();
            return;
        }

        tickElectricTimers();
        handleCarrierClimb();
        handleCarrierRestore();

        if (isCarried()) {
            if (!this.isTame() || this.isInResurrection() || this.isKnockedOut()) dismountFromCarrier();
            else if (!isDried()) channelArc();
            else stopArc();
        } else {
            stopArc();
            if (!isClimbing() && !this.isKnockedOut() && !this.isSleeping()) discharge();
        }
    }

    private void tickClientBlends() {
        swimBlendO = swimBlend;
        landBlendO = landBlend;
        electricGlowO = electricGlow;
        dryBlendO = dryBlend;
        arcClientTicks = isArcActive() ? arcClientTicks + 1 : 0;
        dryBlend = Mth.approach(dryBlend, isDried() && getRehydrateTimer() <= 0 ? 1f : 0f, DRY_BLEND_RATE);
        boolean swimming = this.isInWater() && this.getDeltaMovement().lengthSqr() > 7.0E-4 && !isCarried();
        swimBlend = Mth.approach(swimBlend, swimming ? 1f : 0f, 0.06f);
        landBlend = Mth.approach(landBlend, isBeached() ? 1f : 0f, 0.08f);
        electricGlow = Mth.approach(electricGlow, isElectrified() ? 1f : 0f, GLOW_RATE);
        spinAngleO = spinAngle;
        float spinRate = isCarried() || isClimbing() || this.isKnockedOut() ? 0f : (1f - landBlend) * (1f - dryBlend) * 360f / SPIN_PERIOD_TICKS;
        spinAngle += spinRate;
        if (spinAngle >= 360f) {
            spinAngle -= 360f;
            spinAngleO -= 360f;
        }
    }

    private void tickClientEffects() {
        if (!isElectrified()) return;
        Vec3 bell = bellPosition(1f);
        if (this.random.nextInt(2) == 0) {
            double r = 0.55 * renderScale();
            this.level().addParticle(OWSkinFx.tint(this, ParticleTypes.ELECTRIC_SPARK),
                    bell.x + (this.random.nextDouble() - 0.5) * 2 * r, bell.y - this.random.nextDouble() * r * 1.6,
                    bell.z + (this.random.nextDouble() - 0.5) * 2 * r,
                    this.random.nextGaussian() * 0.06, this.random.nextGaussian() * 0.06, this.random.nextGaussian() * 0.06);
        }
    }

    private void tickElectricTimers() {
        int electrified = getElectrifiedTimer();
        if (electrified > 0) {
            this.entityData.set(ELECTRIFIED_TIMER, electrified - 1);
            if (electrified == 1) this.entityData.set(SHOCK_TARGET, -1);
        }
        int shock = getShockTimer();
        if (shock > 0) this.entityData.set(SHOCK_TIMER, shock - 1);
    }

    private void discharge() {
        LivingEntity target = this.getTarget();
        boolean tame = this.isTame();
        if (tame && target == null) return;
        for (Entity entity : this.level().getEntities(this, this.getBoundingBox().inflate(JellyfishShock.CONTACT_MARGIN),
                e -> JellyfishShock.canTouch(this, e))) {
            if (tame && entity != target) continue;
            if (!tame && entity instanceof JellyfishEntity) continue;
            JellyfishShock.zap(this, entity);
        }
        if (tame) return;
        for (net.minecraft.world.entity.item.ItemEntity item : this.level().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                this.getBoundingBox().inflate(JellyfishShock.CONTACT_MARGIN), net.minecraft.world.entity.item.ItemEntity::isAlive)) {
            JellyfishShock.zapItem(this, item);
        }
    }

    public boolean startArc() {
        if (!isCarried() || isDried() || arcHeld || isSecondaryOnCooldown()) return false;
        if (getVitalEnergy() > getVitalEnergyCapacity() - arcEnergyCost() * ARC_MIN_ENERGY_TICKS) return false;
        arcHeld = true;
        arcTicks = 0;
        this.entityData.set(ARC_ACTIVE, true);
        Vec3 bell = bellPosition(1f);
        this.level().playSound(null, bell.x, bell.y, bell.z, net.tiew.operationWild.sound.OWSounds.JELLYFISH_ELECTRIFIED.get(),
                SoundSource.PLAYERS, 0.7f, 0.95f + this.random.nextFloat() * 0.1f);
        return true;
    }

    public void stopArc() {
        if (arcHeld && arcTicks > ARC_COOLDOWN_THRESHOLD_TICKS) startSecondaryCooldown();
        arcHeld = false;
        arcTarget = null;
        arcGrace = 0;
        arcTicks = 0;
        if (this.entityData.get(ARC_ACTIVE)) this.entityData.set(ARC_ACTIVE, false);
        setArcChain(new int[0]);
    }

    public boolean isArcActive() {
        return this.entityData.get(ARC_ACTIVE);
    }

    public float getArcRemaining(float partialTick) {
        if (!isArcActive()) return 0f;
        return 1f - Mth.clamp((arcClientTicks + partialTick) / ARC_MAX_TICKS, 0f, 1f);
    }

    public float arcEnergyCost() {
        return getVitalEnergyCapacity() * ARC_ENERGY_RATIO;
    }

    public boolean isMending() {
        return net.tiew.operationWild.entity.attacks.OWPistePassives.has(this, net.tiew.operationWild.entity.attacks.OWPistePassives.JELLYFISH_MEND);
    }

    public boolean isChaining() {
        return net.tiew.operationWild.entity.attacks.OWPistePassives.has(this, net.tiew.operationWild.entity.attacks.OWPistePassives.JELLYFISH_CHAIN);
    }

    @Override
    public int getSecondaryCooldownDuration() {
        return ARC_COOLDOWN_TICKS;
    }

    @Override
    protected boolean pausesEnergyRecovery() {
        return super.pausesEnergyRecovery() || arcHeld;
    }

    public boolean isArcHeld() {
        return arcHeld;
    }

    private void channelArc() {
        if (!arcHeld) return;
        Player carrier = getCarrier();
        if (carrier == null || carrier.isSpectator() || net.tiew.operationWild.effect.OWStun.isStunned(this)) {
            stopArc();
            return;
        }
        float cost = arcEnergyCost();
        if (++arcTicks >= ARC_MAX_TICKS || getVitalEnergy() > getVitalEnergyCapacity() - cost) {
            stopArc();
            return;
        }
        setVitalEnergy(getVitalEnergy() + cost);
        if (getElectrifiedTimer() < JellyfishShock.ELECTRIFY_HOLD) this.entityData.set(ELECTRIFIED_TIMER, JellyfishShock.ELECTRIFY_HOLD);

        boolean mending = isMending();
        Vec3 eye = carrier.getEyePosition();
        Vec3 look = carrier.getLookAngle();
        Vec3 end = eye.add(look.scale(ARC_RANGE));
        net.minecraft.world.phys.BlockHitResult block = this.level().clip(new net.minecraft.world.level.ClipContext(eye, end,
                net.minecraft.world.level.ClipContext.Block.OUTLINE, net.minecraft.world.level.ClipContext.Fluid.NONE, carrier));
        boolean hitBlock = block.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK;
        Vec3 reach = hitBlock ? block.getLocation() : end;
        AABB sweep = carrier.getBoundingBox().expandTowards(look.scale(ARC_RANGE)).inflate(1.0);
        net.minecraft.world.phys.EntityHitResult hit = net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(
                this.level(), carrier, eye, reach, sweep, e -> e != carrier && arcAccepts(e, mending));

        if (hit != null) {
            arcTarget = hit.getEntity();
            arcGrace = ARC_GRACE_TICKS;
        } else if (arcGrace > 0 && arcTarget != null && arcTarget.isAlive() && arcAccepts(arcTarget, mending)
                && carrier.distanceToSqr(arcTarget) <= (ARC_RANGE + 1.0) * (ARC_RANGE + 1.0)) {
            arcGrace--;
        } else {
            arcTarget = null;
        }

        if (arcTarget == null) {
            setArcPoint(reach);
            setArcChain(new int[0]);
            if (arcTicks % ARC_SOUND_INTERVAL == 0) playArcCrackle(reach, hitBlock ? 0.6f : 0.45f, hitBlock ? 1.1f : 1.3f);
            if (hitBlock && this.level() instanceof ServerLevel serverLevel) {
                net.minecraft.world.level.block.state.BlockState idle = serverLevel.getBlockState(block.getBlockPos());
                net.tiew.operationWild.entity.misc.JellyfishRedstone.energize(serverLevel, block.getBlockPos());
                if (serverLevel.getBlockState(block.getBlockPos()) != idle) OWAdvancementAwards.grant(carrier, OWAdvancements.LIVING_BATTERY);
                if (arcTicks % 6 == 0) {
                    serverLevel.sendParticles(OWSkinFx.tint(this, ParticleTypes.ELECTRIC_SPARK), reach.x, reach.y, reach.z, 3, 0.08, 0.08, 0.08, 0.06);
                }
            }
            return;
        }

        setArcPoint(arcTarget.getBoundingBox().getCenter());
        if (mending) {
            if (arcTicks % ARC_SOUND_INTERVAL == 0) playArcCrackle(arcTarget.getBoundingBox().getCenter(), 0.35f, 1.55f);
            mendTarget(arcTarget);
            setArcChain(new int[]{arcTarget.getId()});
            return;
        }
        if (arcTarget instanceof net.minecraft.world.entity.monster.Creeper creeper) chargeCreeper(creeper);
        java.util.List<Entity> links = isChaining() ? chainFrom(arcTarget, carrier) : java.util.List.of(arcTarget);
        int[] ids = new int[links.size()];
        for (int i = 0; i < links.size(); i++) {
            Entity link = links.get(i);
            float factor = 1f - ARC_CHAIN_FALLOFF * i;
            JellyfishShock.zap(this, link, ARC_DAMAGE_FACTOR * factor, factor);
            ids[i] = link.getId();
        }
        setArcChain(ids);
    }

    private void playArcCrackle(Vec3 at, float volume, float pitch) {
        this.level().playSound(null, at.x, at.y, at.z, net.tiew.operationWild.sound.OWSounds.JELLYFISH_ELECTRIFIED.get(),
                SoundSource.PLAYERS, volume, pitch + this.random.nextFloat() * 0.2f);
    }

    private boolean arcAccepts(Entity entity, boolean mending) {
        if (entity == this || !entity.isAlive() || entity.isSpectator()) return false;
        if (mending) return entity instanceof LivingEntity living && isAlly(living) && living != getCarrier();
        return JellyfishShock.canTouch(this, entity) && !isAlly(entity);
    }

    private java.util.List<Entity> chainFrom(Entity first, Player carrier) {
        java.util.List<Entity> links = new java.util.ArrayList<>();
        links.add(first);
        Entity last = first;
        while (links.size() < ARC_CHAIN_MAX) {
            Vec3 from = last.getBoundingBox().getCenter();
            Entity next = null;
            double best = ARC_CHAIN_RANGE * ARC_CHAIN_RANGE;
            for (Entity candidate : this.level().getEntities(this, last.getBoundingBox().inflate(ARC_CHAIN_RANGE),
                    e -> e != carrier && !links.contains(e) && arcAccepts(e, false))) {
                double distance = candidate.getBoundingBox().getCenter().distanceToSqr(from);
                if (distance <= best) {
                    best = distance;
                    next = candidate;
                }
            }
            if (next == null) break;
            links.add(next);
            last = next;
        }
        return links;
    }

    private void mendTarget(Entity target) {
        if (!(target instanceof LivingEntity living) || !(this.level() instanceof ServerLevel serverLevel)) return;
        if (getShockTargetId() != target.getId()) this.entityData.set(SHOCK_TARGET, target.getId());
        if (arcTicks % ARC_MEND_INTERVAL != 0) return;
        living.heal(ARC_MEND_AMOUNT);
        Vec3 center = living.getBoundingBox().getCenter();
        serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, center.x, center.y, center.z, 4,
                living.getBbWidth() * 0.35, living.getBbHeight() * 0.3, living.getBbWidth() * 0.35, 0.02);
        serverLevel.playSound(null, center.x, center.y, center.z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 0.6f, 1.6f + this.random.nextFloat() * 0.3f);
    }

    private void chargeCreeper(net.minecraft.world.entity.monster.Creeper creeper) {
        if (creeper.isPowered()) return;
        creeper.getEntityData().set(net.tiew.operationWild.mixin.CreeperPowerAccessor.ow$poweredKey(), true);
        this.level().playSound(null, creeper.getX(), creeper.getY(), creeper.getZ(), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.HOSTILE, 0.6f, 1.6f);
    }

    private void setArcPoint(Vec3 point) {
        org.joml.Vector3f current = this.entityData.get(ARC_POINT);
        if (point.distanceToSqr(current.x, current.y, current.z) < 0.0025) return;
        this.entityData.set(ARC_POINT, new org.joml.Vector3f((float) point.x, (float) point.y, (float) point.z));
    }

    private void setArcChain(int[] ids) {
        if (java.util.Arrays.equals(ids, getArcChain())) return;
        CompoundTag tag = new CompoundTag();
        tag.putIntArray("ids", ids);
        this.entityData.set(ARC_CHAIN, tag);
    }

    public Vec3 getArcPoint() {
        org.joml.Vector3f point = this.entityData.get(ARC_POINT);
        return new Vec3(point.x, point.y, point.z);
    }

    public int[] getArcChain() {
        return this.entityData.get(ARC_CHAIN).getIntArray("ids");
    }

    public int getShockwaveCount() {
        return this.entityData.get(SHOCKWAVE_COUNT);
    }

    public boolean activateShockwave() {
        if (!(this.level() instanceof ServerLevel serverLevel) || !isCarried() || isDried()) return false;
        if (getUltimateKillCount() < ULTIMATE_KILLS_REQUIRED) return false;
        Player carrier = getCarrier();
        setUltimateKillCount(0);
        Vec3 center = bellPosition(1f);
        double radiusSqr = SHOCKWAVE_RADIUS * SHOCKWAVE_RADIUS;
        for (Entity entity : serverLevel.getEntities(this, new AABB(center, center).inflate(SHOCKWAVE_RADIUS),
                e -> e.isAlive() && e != carrier && e.getBoundingBox().getCenter().distanceToSqr(center) <= radiusSqr)) {
            if (entity instanceof net.tiew.operationWild.entity.misc.Submarine submarine) {
                Entity driver = submarine.getControllingPassenger();
                if (driver == null || !isAlly(driver)) submarine.jam(SHOCKWAVE_JAM_TICKS);
                continue;
            }
            if (!(entity instanceof LivingEntity living) || isAlly(living)) continue;
            if (living instanceof Player player && (player.isCreative() || player.isSpectator())) continue;
            net.tiew.operationWild.effect.OWStun.stun(living, SHOCKWAVE_STUN_TICKS, false);
            living.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,
                    SHOCKWAVE_SLOW_TICKS, 0, false, true, true));
            Vec3 hitAt = living.getBoundingBox().getCenter();
            serverLevel.sendParticles(OWSkinFx.tint(this, ParticleTypes.ELECTRIC_SPARK), hitAt.x, hitAt.y, hitAt.z, 10,
                    living.getBbWidth() * 0.4, living.getBbHeight() * 0.35, living.getBbWidth() * 0.4, 0.2);
            if (living instanceof ServerPlayer target) {
                net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(target,
                        new net.tiew.operationWild.networking.packets.to_client.JellyfishShockPacket(this.getId(), true));
            }
        }
        this.entityData.set(SHOCKWAVE_COUNT, getShockwaveCount() + 1);
        this.entityData.set(ELECTRIFIED_TIMER, 30);
        this.entityData.set(SHOCK_TIMER, SHOCK_TICKS);
        serverLevel.playSound(null, center.x, center.y, center.z, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 1.6f, 1.25f);
        serverLevel.playSound(null, center.x, center.y, center.z, SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.2f, 1.8f);
        serverLevel.sendParticles(ParticleTypes.FLASH, center.x, center.y, center.z, 1, 0, 0, 0, 0);
        return true;
    }

    public void onDischarge(Entity target, boolean jolt, boolean pulse) {
        if (this.level().isClientSide()) return;
        if (getElectrifiedTimer() < JellyfishShock.ELECTRIFY_HOLD / 2 || getShockTargetId() != target.getId()) {
            this.entityData.set(ELECTRIFIED_TIMER, JellyfishShock.ELECTRIFY_HOLD);
        }
        if (getShockTargetId() != target.getId()) this.entityData.set(SHOCK_TARGET, target.getId());
        if (jolt || (pulse && getShockTimer() <= 0)) this.entityData.set(SHOCK_TIMER, SHOCK_TICKS);
        if (jolt && this.level() instanceof ServerLevel level) {
            Vec3 center = target.getBoundingBox().getCenter();
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.ELECTRIC_SPARK), center.x, center.y, center.z, 18,
                    target.getBbWidth() * 0.4, target.getBbHeight() * 0.35, target.getBbWidth() * 0.4, 0.25);
            level.sendParticles(ParticleTypes.FLASH, center.x, center.y, center.z, 1, 0, 0, 0, 0);
        }
    }

    public void onShockKill(LivingEntity victim) {
        if (!this.isTame()) return;
        int kills = getUltimateKillCount();
        if (kills < ULTIMATE_KILLS_REQUIRED) setUltimateKillCount(kills + 1);
    }

    public float getShockDamage() {
        return this.getCombatDamage();
    }

    public boolean isAlly(@Nullable Entity target) {
        if (target == null || target == this) return true;
        if (target.getRootVehicle() == this.getRootVehicle()) return true;
        if (this.isAlliedTo(target)) return true;
        UUID owner = this.getOwnerUUID();
        if (owner == null) return false;
        if (target instanceof Player player && owner.equals(player.getUUID())) return true;
        if (target instanceof TamableAnimal tamable && owner.equals(tamable.getOwnerUUID())) return true;
        Player ownerPlayer = this.level().getPlayerByUUID(owner);
        return ownerPlayer != null && target.isAlliedTo(ownerPlayer);
    }

    @Override
    public boolean canStartCombo() {
        return false;
    }

    @Override
    public void setCombo(boolean isCombo, int numberOfAttacks) {
        if (isCombo && !canStartCombo()) return;
        super.setCombo(isCombo, numberOfAttacks);
    }

    private boolean canDrift() {
        return this.isInWater() && !isDried() && !isCarried() && !isClimbing() && !this.isKnockedOut() && !this.isSitting()
                && !this.isSleeping() && this.getControllingPassenger() == null && this.getNavigation().isDone();
    }

    private void drift() {
        if (Float.isNaN(driftYaw)) driftYaw = this.random.nextFloat() * 360f;
        if (driftPhase < 0) driftPhase = this.random.nextInt(DRIFT_PULSE_TICKS);
        if (!canDrift()) return;

        driftTurn = driftTurn * DRIFT_TURN_DAMPING + (float) this.random.nextGaussian() * DRIFT_TURN_NOISE;
        driftYaw += driftTurn;
        if (this.horizontalCollision) {
            driftYaw += 180f + (this.random.nextFloat() - 0.5f) * 80f;
            driftTurn = 0f;
        }

        double vertical = DRIFT_VERTICAL_SHARE * Math.sin((this.tickCount + driftPhase * 6) * Math.PI * 2 / DRIFT_BOB_TICKS);
        AABB box = this.getBoundingBox();
        if (!this.level().getFluidState(BlockPos.containing(this.getX(), box.maxY + (this.isTame() ? 0.6 : WILD_SURFACE_MARGIN), this.getZ())).is(FluidTags.WATER)) vertical = -0.6;
        else if (!this.level().getFluidState(BlockPos.containing(this.getX(), box.minY - 0.8, this.getZ())).is(FluidTags.WATER)) vertical = 0.6;

        int phase = (this.tickCount + driftPhase) % DRIFT_PULSE_TICKS;
        double thrust = phase < DRIFT_THRUST_TICKS ? DRIFT_THRUST * Math.sin(Math.PI * phase / DRIFT_THRUST_TICKS) : 0.0;
        double horizontal = Math.sqrt(1.0 - Math.min(1.0, vertical * vertical));
        double radians = Math.toRadians(driftYaw);
        this.setDeltaMovement(this.getDeltaMovement().add(
                -Math.sin(radians) * horizontal * thrust,
                vertical * thrust + DRIFT_BUOYANCY,
                Math.cos(radians) * horizontal * thrust));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide()) return;
        drift();
        keepBelowSurface();
        tickMoisture();
    }

    private void keepBelowSurface() {
        if (this.isTame() || isCarried() || isClimbing() || !this.isInWater() || this.getControllingPassenger() != null) return;
        AABB box = this.getBoundingBox();
        if (this.level().getFluidState(BlockPos.containing(this.getX(), box.maxY + WILD_SURFACE_MARGIN, this.getZ())).is(FluidTags.WATER)) return;
        if (!this.level().getFluidState(BlockPos.containing(this.getX(), box.minY - 0.5, this.getZ())).is(FluidTags.WATER)) return;
        Vec3 motion = this.getDeltaMovement();
        this.setDeltaMovement(motion.x, Math.min(motion.y, -0.015), motion.z);
    }

    private void tickMoisture() {
        int rehydrate = getRehydrateTimer();
        if (rehydrate > 0) {
            this.entityData.set(REHYDRATE_TIMER, --rehydrate);
            if (rehydrate == 0) this.entityData.set(DRIED, false);
        }

        if (isWet()) {
            if (this.getAirSupply() < this.getMaxAirSupply()) {
                this.setAirSupply(Math.min(this.getAirSupply() + AIR_GAIN_IN_WATER, this.getMaxAirSupply()));
            }
            if (isDried() && getRehydrateTimer() <= 0) rehydrate();
            return;
        }

        if (isDried() || isClimbing() || this.isInResurrection()) return;
        int air = this.getAirSupply() - AIR_LOSS_OUT_OF_WATER;
        this.setAirSupply(Math.max(0, air));
        if (air <= 0) dryOut();
    }

    private boolean isWet() {
        if (this.isInWaterRainOrBubble()) return true;
        Player carrier = getCarrier();
        return carrier != null && carrier.isInWaterRainOrBubble();
    }

    private void dryOut() {
        this.entityData.set(DRIED, true);
        this.entityData.set(REHYDRATE_TIMER, 0);
        this.getNavigation().stop();
        this.setTarget(null);
        this.setSitting(false);
        this.setDeltaMovement(this.getDeltaMovement().multiply(0, 1, 0));
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.SLIME_SQUISH_SMALL, SoundSource.NEUTRAL, 1.0f, 0.55f);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 0.35f, 1.6f);
        if (this.level() instanceof ServerLevel level) {
            Vec3 bell = bellPosition(1f);
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.WHITE_ASH), bell.x, bell.y, bell.z, 14, 0.35, 0.15, 0.35, 0.01);
        }
    }

    private void rehydrate() {
        this.setAirSupply(Math.max(this.getAirSupply(), this.getMaxAirSupply() / 4));
        this.entityData.set(REHYDRATE_TIMER, REHYDRATE_TICKS);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.SLIME_SQUISH_SMALL, SoundSource.NEUTRAL, 1.0f, 1.3f);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.BUCKET_EMPTY, SoundSource.NEUTRAL, 0.5f, 1.4f);
        if (this.level() instanceof ServerLevel level) {
            Vec3 bell = bellPosition(1f);
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.SPLASH), bell.x, bell.y, bell.z, 24, 0.4, 0.2, 0.4, 0.1);
        }
    }

    private boolean tryRewet(Player player, InteractionHand hand, ItemStack stack) {
        boolean bucket = stack.is(Items.WATER_BUCKET);
        boolean bottle = stack.is(Items.POTION) && stack.getOrDefault(net.minecraft.core.component.DataComponents.POTION_CONTENTS,
                net.minecraft.world.item.alchemy.PotionContents.EMPTY).is(net.minecraft.world.item.alchemy.Potions.WATER);
        if (!bucket && !bottle) return false;
        if (!player.getAbilities().instabuild) {
            player.setItemInHand(hand, net.minecraft.world.item.ItemUtils.createFilledResult(stack, player,
                    new ItemStack(bucket ? Items.BUCKET : Items.GLASS_BOTTLE)));
        }
        this.setAirSupply(this.getMaxAirSupply());
        rehydrate();
        return true;
    }

    @Override
    public void onStunned() {
        super.onStunned();
        stopArc();
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || isDried();
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.level().isClientSide() || this.isKnockedOut()) return super.mobInteract(player, hand);
        if (hand != InteractionHand.MAIN_HAND) return super.mobInteract(player, hand);

        ItemStack stack = player.getItemInHand(hand);
        if (isDried() && getRehydrateTimer() <= 0 && tryRewet(player, hand, stack)) return InteractionResult.SUCCESS;
        if (isDried()) return InteractionResult.PASS;

        if (!this.isTame() || this.isBaby() || this.isInResurrection()) return super.mobInteract(player, hand);
        if (isFood(stack) && this.getHealth() < this.getMaxHealth()) return super.mobInteract(player, hand);

        if (isCarried()) {
            if (!player.isSteppingCarefully() || this.getVehicle() != player) return InteractionResult.PASS;
            dismountFromCarrier();
            return InteractionResult.SUCCESS;
        }

        if (player.isSteppingCarefully()) return super.mobInteract(player, hand);
        if (carryCooldown > 0 || isClimbing()) return InteractionResult.PASS;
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
        this.setDeltaMovement(Vec3.ZERO);
        this.noPhysics = true;
        this.climbStart = this.position();
        this.climbCarrierId = carrier.getId();
        this.entityData.set(CLIMB_MOUNTING, true);
        this.entityData.set(CLIMB_TIMER, CLIMB_TICKS);
        carryCooldown = CARRY_TOGGLE_COOLDOWN + CLIMB_TICKS;

        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.SLIME_JUMP_SMALL, SoundSource.NEUTRAL, 0.8f, (float) OWUtils.generateRandomInterval(0.8, 0.95));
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

        this.entityData.set(CLIMB_TIMER, --remaining);
        float progress = 1f - remaining / (float) CLIMB_TICKS;
        Vec3 from = climbStart == null ? this.position() : climbStart;
        Vec3 to = mounting
                ? carryPose(carrier, carrier.isCrouching() ? 1f : 0f, 1f).position()
                : (hopTarget == null ? this.position() : hopTarget);

        double eased = progress * progress * (3 - 2 * progress);
        double arc = (mounting ? CLIMB_ARC : HOP_ARC) * 4.0 * progress * (1 - progress);
        this.setPos(from.lerp(to, eased).add(0, arc, 0));

        if (mounting) {
            float settle = Mth.clamp((progress - 0.45f) / 0.55f, 0f, 1f);
            this.setYRot(Mth.rotLerp(settle, this.getYRot(), carrier.yBodyRot));
        } else {
            this.setYRot(hopYaw);
        }
        this.yBodyRot = this.getYRot();
        this.setYHeadRot(this.getYRot());

        if (remaining > 0) return;

        abortClimb();
        if (!mounting) {
            this.setDeltaMovement(0, -0.05, 0);
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.SLIME_SQUISH_SMALL, SoundSource.NEUTRAL, 0.9f, 0.9f);
            return;
        }
        if (!carrier.getPassengers().isEmpty()) return;
        if (!this.startRiding(carrier, true)) return;

        syncPassengersToCarrier(carrier);
        shakeOffHunters();
        this.level().playSound(null, carrier.getX(), carrier.getY(), carrier.getZ(),
                SoundEvents.SLIME_SQUISH_SMALL, SoundSource.NEUTRAL, 0.9f, (float) OWUtils.generateRandomInterval(0.75, 0.9));
        this.level().playSound(null, carrier.getX(), carrier.getY(), carrier.getZ(),
                OWSounds.JELLYFISH_ELECTRIFIED.get(), SoundSource.NEUTRAL, 0.25f, 1.6f);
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
        if (timer <= 0) return isCarried() ? 1f : 0f;
        return Mth.clamp(1f - (timer - partialTicks) / CLIMB_TICKS, 0f, 1f);
    }

    public float climbScaleBlend(float partialTicks) {
        int timer = this.entityData.get(CLIMB_TIMER);
        if (timer <= 0) return isCarried() ? 1f : 0f;
        float progress = climbProgress(partialTicks);
        float eased = progress * progress * (3f - 2f * progress);
        return this.entityData.get(CLIMB_MOUNTING) ? eased : 1f - eased;
    }

    public float climbPitchDegrees(float partialTicks) {
        int timer = this.entityData.get(CLIMB_TIMER);
        if (timer <= 0) return 0f;
        float progress = climbProgress(partialTicks);
        if (isClimbMounting()) {
            float t = Mth.clamp((progress - 0.3f) / 0.7f, 0f, 1f);
            return -90f * t * t * (3f - 2f * t);
        }
        float t = Mth.clamp(progress / 0.6f, 0f, 1f);
        return -90f * (1f - t * t * (3f - 2f * t));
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
        Player carrier = getCarrier();
        Vec3 start = carrier == null ? this.position() : carryPose(carrier, this.crouchAmount, 1f).position();
        this.stopRiding();
        carryCooldown = CARRY_TOGGLE_COOLDOWN + CLIMB_TICKS;

        if (carrier == null) return;
        syncPassengersToCarrier(carrier);

        float yaw = carrier.yBodyRot * Mth.DEG_TO_RAD;
        Vec3 behind = new Vec3(carrier.getX() + Mth.sin(yaw) * HOP_DISTANCE, carrier.getY(), carrier.getZ() - Mth.cos(yaw) * HOP_DISTANCE);
        boolean free = this.level().noCollision(this, this.getDimensions(this.getPose()).makeBoundingBox(behind));
        this.hopTarget = free ? behind : carrier.position();
        this.hopYaw = carrier.yBodyRot;
        this.climbStart = start;
        this.climbCarrierId = carrier.getId();
        this.setPos(start);
        this.setDeltaMovement(Vec3.ZERO);
        this.noPhysics = true;
        this.entityData.set(CLIMB_MOUNTING, false);
        this.entityData.set(CLIMB_TIMER, CLIMB_TICKS);

        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                SoundEvents.SLIME_JUMP_SMALL, SoundSource.NEUTRAL, 0.8f, 1.0f);
    }

    private static void syncPassengersToCarrier(Player carrier) {
        if (carrier instanceof ServerPlayer serverPlayer) {
            serverPlayer.connection.send(new ClientboundSetPassengersPacket(serverPlayer));
        }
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
        return false;
    }

    public static ChameleonEntity.PerchPose carryPose(Player carrier, float crouch, float partialTicks) {
        ChameleonEntity.PerchPose back = ChameleonEntity.perchPose(carrier, 0f, crouch, partialTicks);
        float scale = carrier.getScale();
        Vec3 position = back.transform(CARRY_LEFT * scale, CARRY_DEPTH * scale, CARRY_UP * scale);
        Quaternionf rotation = new Quaternionf(back.rotation());
        return new ChameleonEntity.PerchPose(position, rotation, back.yaw());
    }

    public ChameleonEntity.PerchPose currentCarryPose(Player carrier, float partialTicks) {
        return carryPose(carrier, Mth.lerp(partialTicks, crouchAmountO, crouchAmount), partialTicks);
    }

    public Vec3 bellPosition(float partialTicks) {
        Player carrier = getCarrier();
        if (carrier != null) {
            return currentCarryPose(carrier, partialTicks).transform(0, -0.25 * CARRIED_SCALE, 0);
        }
        return this.getPosition(partialTicks).add(0, BELL_HEIGHT * renderScale(), 0);
    }

    public float renderScale() {
        return isCarried() ? CARRIED_SCALE : this.getScale();
    }

    @Override
    public void rideTick() {
        super.rideTick();

        Player carrier = getCarrier();
        if (carrier == null) return;

        this.getNavigation().stop();

        this.crouchAmountO = this.crouchAmount;
        this.crouchAmount += ((carrier.isCrouching() ? 1f : 0f) - this.crouchAmount) * CROUCH_BLEND;

        ChameleonEntity.PerchPose pose = carryPose(carrier, this.crouchAmount, 1f);
        this.setPos(pose.position());
        float yaw = pose.yaw();
        this.setYRot(yaw);
        this.yBodyRot = yaw;
        this.setYHeadRot(yaw);
        this.fallDistance = 0f;
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target != null && (isCarried() || isClimbing() || isSedatedFleeing() || isDried())) return;
        super.setTarget(target);
    }

    @Override
    public boolean hurt(DamageSource damageSource, float amount) {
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
        return !isCarried() && super.isPushable();
    }

    @Override
    public boolean isPickable() {
        return !isCarried() && super.isPickable();
    }

    @Override
    public boolean canBeHitByProjectile() {
        return this.isAlive() && !isCarried();
    }

    @Override
    public boolean canBeSeenAsEnemy() {
        return !isCarried() && super.canBeSeenAsEnemy();
    }

    private void shakeOffHunters() {
        for (Mob hunter : this.level().getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(HUNTER_RELEASE_RANGE))) {
            if (hunter.getTarget() == this) hunter.setTarget(null);
        }
    }

    @Override
    public void die(DamageSource damageSource) {
        if (isCarried()) this.stopRiding();
        super.die(damageSource);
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

            JellyfishVariant variant = JellyfishVariant.byId(this.random.nextInt(JellyfishVariant.values().length));
            this.setVariant(variant);
            this.setInitialVariant(variant);
        }
        if ((mobSpawnType == MobSpawnType.NATURAL || mobSpawnType == MobSpawnType.CHUNK_GENERATION)
                && data instanceof net.minecraft.world.entity.AgeableMob.AgeableMobGroupData group) {
            scatterSpawnHeight(levelAccessor, group.getGroupSize() - 1);
        }
        this.foodWanted = FOOD_WANTED_MIN + this.random.nextInt(FOOD_WANTED_MAX - FOOD_WANTED_MIN + 1);
        return data;
    }

    public static boolean checkJellyfishSpawnRules(EntityType<? extends Animal> type, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, net.minecraft.util.RandomSource random) {
        return isOpenWaterSpawn(level, pos, SPAWN_MIN_DEPTH);
    }

    private static final int SPAWN_MIN_DEPTH = 3;
    private static final int[] SPAWN_HEIGHT_OFFSETS = {0, 2, -2, 1, -1};

    private void scatterSpawnHeight(ServerLevelAccessor level, int memberIndex) {
        int offset = SPAWN_HEIGHT_OFFSETS[Math.floorMod(memberIndex, SPAWN_HEIGHT_OFFSETS.length)];
        if (offset == 0) return;
        BlockPos target = this.blockPosition().above(offset);
        if (!level.getFluidState(target).is(net.minecraft.tags.FluidTags.WATER)
                || !level.getFluidState(target.above()).is(net.minecraft.tags.FluidTags.WATER)) {
            return;
        }
        this.moveTo(this.getX(), this.getY() + offset, this.getZ(), this.getYRot(), this.getXRot());
    }

    @Override
    public boolean checkSpawnRules(net.minecraft.world.level.LevelAccessor level, MobSpawnType spawnType) {
        return true;
    }

    // ==================================================
    //                    ANIMATIONS
    // ==================================================

    private void setupAnimationState() {
        createIdleAnimation(true);
        createSitAnimation(!isCarried());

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
        lastClimbTimer = climbTimer;

        int shock = getShockTimer();
        if (shock > lastShockTimer) {
            if (isCarried()) {
                this.shockAnimationState.stop();
                this.backShockAnimationState.start(this.tickCount);
            } else {
                this.backShockAnimationState.stop();
                this.shockAnimationState.start(this.tickCount);
            }
        }
        lastShockTimer = shock;

        boolean dried = isDried();
        if (dried && !lastDried) {
            this.rehydrateAnimationState.stop();
            this.dryOutAnimationState.start(this.tickCount);
        }
        lastDried = dried;

        int rehydrate = getRehydrateTimer();
        if (rehydrate > lastRehydrateTimer) {
            this.dryOutAnimationState.stop();
            this.rehydrateAnimationState.start(this.tickCount);
        }
        lastRehydrateTimer = rehydrate;
    }

    public float swimBlend(float partialTick) { return Mth.lerp(partialTick, swimBlendO, swimBlend); }

    public float landBlend(float partialTick) { return Mth.lerp(partialTick, landBlendO, landBlend); }

    public float electricGlow(float partialTick) { return Mth.lerp(partialTick, electricGlowO, electricGlow); }

    public float spinDegrees(float partialTick) { return Mth.lerp(partialTick, spinAngleO, spinAngle); }

    public float dryBlend(float partialTick) { return Mth.lerp(partialTick, dryBlendO, dryBlend); }

    // ==================================================
    //                    ACCESSEURS
    // ==================================================

    @Override
    public void setVariant(OWEntity entity, int variant) {
        if (entity instanceof JellyfishEntity jellyfish) {
            jellyfish.setVariant(JellyfishVariant.byId(variant));
            jellyfish.setInitialVariant(JellyfishVariant.byId(variant));
        }
    }

    public JellyfishVariant getVariant() { return JellyfishVariant.byId(this.getTypeVariant() & 255); }

    public void setVariant(JellyfishVariant variant) { this.entityData.set(VARIANT, variant.getId() & 255); }

    @Override
    public void changeSkin(int skinIndex, boolean playingEffects) {
        super.changeSkin(skinIndex, playingEffects);
        this.setVariant(getInitialVariant());
    }

    @Override
    public void changeSkinSilent(int skinIndex) { changeSkin(skinIndex, false); }

    @Override
    public int getInitialTypeVariant() { return this.getInitialVariant().getId(); }

    public JellyfishVariant getInitialVariant() { return JellyfishVariant.byId(Math.max(0, this.entityData.get(DATA_INITIAL_VARIANT))); }

    public void setInitialVariant(JellyfishVariant variant) { this.entityData.set(DATA_INITIAL_VARIANT, variant.getId()); }

    public int getUltimateKillCount() { return this.entityData.get(ULTIMATE_KILL_COUNT); }

    public void setUltimateKillCount(int count) { this.entityData.set(ULTIMATE_KILL_COUNT, count); }

    public int getElectrifiedTimer() { return this.entityData.get(ELECTRIFIED_TIMER); }

    public boolean isElectrified() { return getElectrifiedTimer() > 0; }

    public int getShockTimer() { return this.entityData.get(SHOCK_TIMER); }

    public int getShockTargetId() { return this.entityData.get(SHOCK_TARGET); }

    public boolean isDried() { return this.entityData.get(DRIED); }

    public int getRehydrateTimer() { return this.entityData.get(REHYDRATE_TIMER); }

    public boolean isBeached() { return !this.isInWater() && !isCarried() && !isClimbing(); }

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
        tag.putBoolean("dried", this.isDried());

        Player carrier = getCarrier();
        if (carrier != null) tag.putUUID("backCarrier", carrier.getUUID());
        else if (pendingCarrier != null) tag.putUUID("backCarrier", pendingCarrier);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(DATA_INITIAL_VARIANT, tag.getInt("getInitialVariant"));
        this.entityData.set(VARIANT, tag.getInt("Variant"));
        this.foodGiven = tag.getInt("foodGiven");
        this.foodWanted = tag.getInt("foodWanted");
        this.setUltimateKillCount(tag.getInt("ultimateKillCount"));
        this.entityData.set(DRIED, tag.getBoolean("dried"));
        this.pendingCarrier = tag.hasUUID("backCarrier") ? tag.getUUID("backCarrier") : null;
        this.pendingCarrierTicks = 0;
        if (this.getSkinIndex() != 0) { this.nbtRestoring = true; this.changeSkin(this.getSkinIndex(), false); this.nbtRestoring = false; }
    }

    @Override
    protected int getDefaultSkinIndex() { return DEFAULT_SKIN_INDEX; }

    @Override
    protected int experienceRewardMin() {
        return 1;
    }

    @Override
    protected int experienceRewardMax() {
        return 3;
    }

    class JellyfishDriftToTargetGoal extends Goal {

        private static final int REPATH_TICKS = 10;
        private int repath = 0;

        JellyfishDriftToTargetGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        private boolean usable() {
            LivingEntity target = JellyfishEntity.this.getTarget();
            return target != null && target.isAlive() && !JellyfishEntity.this.isCarried() && !JellyfishEntity.this.isClimbing()
                    && !JellyfishEntity.this.isKnockedOut() && !JellyfishEntity.this.isSedatedFleeing()
                    && !JellyfishEntity.this.isSitting() && !JellyfishEntity.this.isDried() && JellyfishEntity.this.isInWater();
        }

        @Override
        public boolean canUse() {
            return usable();
        }

        @Override
        public boolean canContinueToUse() {
            return usable();
        }

        @Override
        public void start() {
            repath = 0;
        }

        @Override
        public void stop() {
            JellyfishEntity.this.getNavigation().stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity target = JellyfishEntity.this.getTarget();
            if (target == null) return;
            JellyfishEntity.this.getLookControl().setLookAt(target, 10f, 10f);
            if (--repath > 0) return;
            repath = REPATH_TICKS;
            JellyfishEntity.this.getNavigation().moveTo(target.getX(), target.getY() + target.getBbHeight() * 0.5 - JellyfishEntity.RIM_HEIGHT * 0.5,
                    target.getZ(), 1.3D);
        }
    }
}
