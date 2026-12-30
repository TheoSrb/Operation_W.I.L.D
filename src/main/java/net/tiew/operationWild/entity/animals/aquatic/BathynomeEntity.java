package net.tiew.operationWild.entity.animals.aquatic;

import net.minecraft.world.level.LevelReader;
import net.tiew.operationWild.entity.OWSpawnConditions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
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
import net.minecraft.util.RandomSource;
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
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Bucketable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.core.OWArena;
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
import net.tiew.operationWild.entity.goals.NapGoal;
import net.tiew.operationWild.entity.goals.bathynome.BathynomeBurrowTravelGoal;
import net.tiew.operationWild.entity.goals.bathynome.BathynomeEscapeBurrowGoal;
import net.tiew.operationWild.entity.goals.global.OWBreedGoal;
import net.tiew.operationWild.entity.goals.global.OWPanicGoal;
import net.tiew.operationWild.entity.goals.global.OWRandomLookAroundGoal;
import net.tiew.operationWild.entity.skin.OWSkinFx;
import net.tiew.operationWild.entity.variants.BathynomeVariant;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.team.OWTribePermission;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;

import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

public class BathynomeEntity extends OWEntity implements IOWEntity, IOWTamable, IOWCarriedCompanion, Bucketable {
    // ==================================================
    //              CONSTANTES PRINCIPALES
    // ==================================================

    public static final double TAMING_EXPERIENCE = 25.0;
    public static final int MAX_SOMNOLENCE = 90;
    public static final int SOMNOLENCE_LOSS_INTERVAL = 3;
    public static final int ENTITY_COLOR = 0x9A7F70;
    public static final int DEFAULT_SKIN_INDEX = 0;

    public static final double BASE_HEALTH = 14.0;
    public static final double BASE_DAMAGE = 1.0;
    public static final double BASE_SPEED = 0.17;

    public static final int BURROW_NONE = 0;
    public static final int BURROW_DIGGING = 1;
    public static final int BURROW_HIDDEN = 2;
    public static final int BURROW_EMERGING = 3;

    public static final int DIG_TICKS = 36;
    public static final int DIG_TICKS_FAST = 14;
    public static final int EMERGE_TICKS = 28;

    public static final int CLIMB_TICKS = 18;
    public static final float CARRIED_SCALE = 0.62f;
    public static final double BODY_CENTER = 0.19;

    private static final int SEDATION_WAKE_TICKS = 40;
    private static final int SOMNOLENCE_LOSS_INTERVAL_ASLEEP = 30;
    public static final int FOOD_WANTED_MIN = 3;
    public static final int FOOD_WANTED_MAX = 5;
    private static final float MAX_VITAL_ENERGY = 200f;

    private static final float CROUCH_BLEND = 0.35f;
    private static final double CARRY_LEFT = 0.0;
    private static final double CARRY_DEPTH = 0.03;
    private static final double CARRY_UP = 0.02;
    private static final double CLIMB_ARC = 0.8;
    private static final double HOP_ARC = 0.5;
    private static final double HOP_DISTANCE = 1.2;
    private static final int CARRY_TOGGLE_COOLDOWN = 10;
    private static final double HUNTER_RELEASE_RANGE = 24.0;
    private static final int CARRIER_RESTORE_TIMEOUT = 600;
    private static final double CARRIER_RESTORE_RANGE = 8.0;

    private static final int MAX_MOISTURE = 3600;
    private static final int MOISTURE_GAIN = 20;
    private static final float DRY_BLEND_RATE = 1f / 30f;
    private static final int SPAWN_MIN_DEPTH = 3;
    private static final int SPAWN_FLOOR_SCAN = 64;
    private static final double SPAWN_ROOM_RADIUS = 64.0;
    private static final int SPAWN_ROOM_LIMIT = 4;
    private static final String BUCKET_TAG = "Bathynome";

    private static final int SIT_TRANSITION_TICKS = 20;
    private static final int NAP_IN_TICKS = 20;
    private static final int NAP_OUT_TICKS = 18;
    private static final int IDLE_GESTURE_TICKS = 90;
    private static final int IDLE_GESTURE_MIN_DELAY = 300;
    private static final int IDLE_GESTURE_MAX_DELAY = 800;

    private static final float SEABED_STEP = 1.1f;
    private static final double SEABED_FRICTION = 0.546;
    private static final double SINK_SPEED = 0.02;
    private static final double SINK_FRICTION = 0.85;
    private static final float DRIFTING_CONTROL = 0.4f;
    private static final float SWIM_BLEND_RATE = 0.12f;
    private static final float RUN_BLEND_RATE = 0.12f;
    private static final float BURROW_BLEND = 0.5f;
    private static final float CYCLE_PER_BLOCK = 1.15f;
    private static final float SWIM_CYCLE_STEP = 0.06f;

    private static final EntityDataAccessor<Integer> BURROW_PHASE = SynchedEntityData.defineId(BathynomeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BURROW_TIMER = SynchedEntityData.defineId(BathynomeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> BURROW_FAST = SynchedEntityData.defineId(BathynomeEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> CLIMB_TIMER = SynchedEntityData.defineId(BathynomeEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CLIMB_MOUNTING = SynchedEntityData.defineId(BathynomeEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> DRIED = SynchedEntityData.defineId(BathynomeEntity.class, EntityDataSerializers.BOOLEAN);

    // ==================================================
    //             COMPTEURS ET ANIMATIONS
    // ==================================================

    public final AnimationState feedAnimationState = new AnimationState();
    public final AnimationState napInState = new AnimationState();
    public final AnimationState napOutState = new AnimationState();

    private int idleGestureTicks = 0;
    private int idleGestureCooldown = IDLE_GESTURE_MIN_DELAY;

    // ==================================================
    //                VARIABLES PROPRES
    // ==================================================

    public float crouchAmount = 0f;
    public float crouchAmountO = 0f;

    private int carryCooldown = 0;
    private Vec3 climbStart = null;
    private Vec3 hopTarget = null;
    private float hopYaw = 0f;
    private int climbCarrierId = -1;
    private int climbAfterEmergeCarrierId = -1;
    private UUID pendingCarrier = null;
    private int pendingCarrierTicks = 0;
    private boolean fromBucket = false;
    private boolean swimmingUp = false;

    private float burrowDepth, burrowDepthO;
    private float swimBlend, swimBlendO;
    private float runBlend, runBlendO;
    private float dryBlend, dryBlendO;
    private float gaitCycle, gaitCycleO;

    // ==================================================
    //            INTELLIGENCE ARTIFICIELLE
    // ==================================================

    public BathynomeEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
        this.setPathfindingMalus(PathType.WATER_BORDER, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, BASE_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, BASE_SPEED)
                .add(Attributes.FOLLOW_RANGE, 16.0D)
                .add(Attributes.ATTACK_DAMAGE, BASE_DAMAGE)
                .add(Attributes.ARMOR, 6.0D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();

        this.goalSelector.addGoal(0, new BathynomeEscapeBurrowGoal(this));
        this.goalSelector.addGoal(1, new OWPanicGoal(this, 1.6f, 1.0, 0) {
            @Override
            protected boolean shouldPanic() {
                return !BathynomeEntity.this.isTame() && !BathynomeEntity.this.isBurrowBusy() && !BathynomeEntity.this.isDried()
                        && BathynomeEntity.this.getLastHurtByMob() != null;
            }
        });
        this.goalSelector.addGoal(2, new SwimToOwnerGoal());
        this.goalSelector.addGoal(5, new NapGoal(this, 1.2f, 1200, true, true));
        this.goalSelector.addGoal(7, new BathynomeBurrowTravelGoal(this));
        this.goalSelector.addGoal(10, new OWBreedGoal(this, 1.0D));
        this.goalSelector.addGoal(10, new RandomStrollGoal(this, 0.8D) {
            @Override
            public boolean canUse() {
                return !BathynomeEntity.this.isBusy() && super.canUse();
            }
        });
        this.goalSelector.addGoal(11, new OWRandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(BURROW_PHASE, BURROW_NONE);
        builder.define(BURROW_TIMER, 0);
        builder.define(BURROW_FAST, false);
        builder.define(CLIMB_TIMER, 0);
        builder.define(CLIMB_MOUNTING, true);
        builder.define(DRIED, false);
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
    public double napParticleHeight() {
        return 0.3;
    }

    @Override
    public double napParticleForward() {
        return 0.5;
    }

    @Override
    public double getTamingExperience() {
        return TAMING_EXPERIENCE;
    }

    @Override
    public boolean hasStandardHeadPose() {
        return !isClimbing() && !isCarried() && !isBurrowBusy() && !isDried();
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
        return 1.5f;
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
        return OWEntityConfig.Diet.CARNIVOROUS;
    }

    @Override
    public OWEntityConfig.Temperament getTemperament() {
        return OWEntityConfig.Temperament.PASSIVE;
    }

    @Override
    public ResourceLocation getTamingAdvancement() {
        return OWAdvancements.BATHYNOME_TAMED_ADVANCEMENT;
    }

    @Override
    public float getMaxVitalEnergy() {
        return MAX_VITAL_ENERGY * (1f + this.getLevel() / 100f);
    }

    @Override
    public float getVitalEnergyRecuperation() {
        return 0.3f * (1 + ((float) this.getLevel() / 50));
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
        return 0.25f;
    }

    @Override
    protected int sitTransitionTicks() {
        return SIT_TRANSITION_TICKS;
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
        return OWEntityRegistry.BATHYNOME.get().create(serverLevel);
    }

    @Override
    public boolean isFood(ItemStack itemStack) {
        return itemStack.is(OWTags.Items.BATHYNOME_FOOD);
    }

    @Override
    public Item favoriteFoodTier2() {
        return Items.ROTTEN_FLESH;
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
    public float getScale() {
        return super.getScale() <= 0 ? 1f : super.getScale();
    }

    @Override
    public int getMaxAirSupply() {
        return MAX_MOISTURE;
    }

    @Override
    protected int increaseAirSupply(int currentAir) {
        return currentAir;
    }

    @Override
    protected int decreaseAirSupply(int currentAir) {
        return currentAir;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public float maxUpStep() {
        return this.isInWater() ? SEABED_STEP : super.maxUpStep();
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.SILVERFISH_HURT;
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return SoundEvents.SILVERFISH_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.65f;
    }

    @Override
    public void playStepSound(BlockPos blockPos, BlockState blockState) {
        if (isBurrowBusy()) return;
        this.playSound(SoundEvents.SPIDER_STEP, 0.05f, 1.5f + this.random.nextFloat() * 0.2f);
    }

    @Override
    protected float nextStep() {
        return this.moveDist + 0.5f;
    }

    @Override
    public int arenaTerrainMask() {
        return OWArena.TERRAIN_BOTH;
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
            tickClientDust();
            setupAnimationState();
            return;
        }

        handleBurrow();
        handleCarrierClimb();
        handleCarrierRestore();
        handleClimbAfterEmerge();
        tickMoisture();
        if (isCarried() && (!this.isTame() || this.isInResurrection() || this.isKnockedOut() || isDried())) dismountFromCarrier();
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (!this.isInWater() || !this.isEffectiveAi() || this.isPassenger()) {
            super.travel(travelVector);
            return;
        }
        this.moveRelative(this.onGround() ? this.getSpeed() : this.getSpeed() * DRIFTING_CONTROL, travelVector);
        this.move(MoverType.SELF, this.getDeltaMovement());
        Vec3 motion = this.getDeltaMovement().multiply(SEABED_FRICTION, SINK_FRICTION, SEABED_FRICTION);
        this.setDeltaMovement(this.swimmingUp || this.isNoGravity() ? motion : motion.add(0.0, -SINK_SPEED, 0.0));
        this.calculateEntityAnimation(false);
    }

    @Override
    public boolean canFollowOwner(LivingEntity owner) {
        return !isBusy() && super.canFollowOwner(owner);
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || isDried();
    }

    public boolean isBusy() {
        return isCarried() || isClimbing() || isBurrowBusy() || isDried();
    }

    // ------------ ENFOUISSEMENT ------------

    private BlockState groundState() {
        return this.level().getBlockState(BlockPos.containing(this.getX(), this.getY() - 0.2, this.getZ()));
    }

    public boolean isOnDiggableGround() {
        return this.onGround() && !this.isInLava() && groundState().is(OWTags.Blocks.BATHYNOME_DIGGABLE);
    }

    public boolean beginBurrow(boolean fast) {
        if (isBusy() || !isOnDiggableGround()) return false;
        this.getNavigation().stop();
        this.entityData.set(BURROW_FAST, fast);
        this.entityData.set(BURROW_TIMER, fast ? DIG_TICKS_FAST : DIG_TICKS);
        this.entityData.set(BURROW_PHASE, BURROW_DIGGING);
        playGroundSound(0.9f, fast ? 1.1f : 0.8f);
        return true;
    }

    public void surface() {
        int phase = getBurrowPhase();
        if (phase == BURROW_NONE || phase == BURROW_EMERGING) return;
        this.getNavigation().stop();
        this.entityData.set(BURROW_FAST, false);
        this.entityData.set(BURROW_TIMER, EMERGE_TICKS);
        this.entityData.set(BURROW_PHASE, BURROW_EMERGING);
        playGroundSound(0.9f, 0.95f);
    }

    private void playGroundSound(float volume, float pitch) {
        SoundType sound = groundState().getSoundType(this.level(), this.blockPosition().below(), this);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), sound.getBreakSound(), SoundSource.NEUTRAL,
                sound.getVolume() * volume, sound.getPitch() * pitch);
    }

    private void handleBurrow() {
        int phase = getBurrowPhase();
        if (phase == BURROW_NONE) return;

        if (isCarried() || isClimbing() || isDried() || this.isKnockedOut()) {
            this.entityData.set(BURROW_PHASE, BURROW_NONE);
            this.entityData.set(BURROW_TIMER, 0);
            return;
        }

        if (phase == BURROW_HIDDEN) {
            if (this.onGround() && !isOnDiggableGround()) surface();
            return;
        }

        this.getNavigation().stop();
        this.setDeltaMovement(this.getDeltaMovement().multiply(0, 1, 0));
        int timer = this.entityData.get(BURROW_TIMER) - 1;
        this.entityData.set(BURROW_TIMER, Math.max(0, timer));
        if (timer <= 0) this.entityData.set(BURROW_PHASE, phase == BURROW_DIGGING ? BURROW_HIDDEN : BURROW_NONE);
    }

    private void tickClientDust() {
        int phase = getBurrowPhase();
        BlockState ground = groundState();
        if (phase == BURROW_NONE || ground.isAir() || !ground.getFluidState().isEmpty()) return;
        boolean moving = this.getDeltaMovement().horizontalDistanceSqr() > 1.0e-4;
        int count = phase == BURROW_HIDDEN ? (moving ? 3 : (this.random.nextInt(6) == 0 ? 1 : 0)) : 3 + this.random.nextInt(3);
        double spread = phase == BURROW_HIDDEN ? 0.35 : 0.8;
        BlockParticleOption dust = new BlockParticleOption(ParticleTypes.BLOCK, ground);
        for (int i = 0; i < count; i++) {
            this.level().addParticle(OWSkinFx.tint(this, dust),
                    this.getX() + (this.random.nextDouble() - 0.5) * spread, this.getY() + 0.05, this.getZ() + (this.random.nextDouble() - 0.5) * spread,
                    (this.random.nextDouble() - 0.5) * 0.15, 0.08 + this.random.nextDouble() * 0.12, (this.random.nextDouble() - 0.5) * 0.15);
        }
        if (phase == BURROW_HIDDEN && moving && this.tickCount % 7 == 0) {
            SoundType sound = ground.getSoundType(this.level(), this.blockPosition().below(), this);
            this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), sound.getHitSound(), SoundSource.NEUTRAL,
                    sound.getVolume() * 0.35f, sound.getPitch() * 0.8f, false);
        }
    }

    // ------------ DESSÈCHEMENT ------------

    private void tickMoisture() {
        if (isWet()) {
            if (this.getAirSupply() < this.getMaxAirSupply()) {
                this.setAirSupply(Math.min(this.getAirSupply() + MOISTURE_GAIN, this.getMaxAirSupply()));
            }
            if (isDried()) rehydrate();
            return;
        }
        if (isDried() || isClimbing() || this.isInResurrection()) return;
        this.setAirSupply(Math.max(0, this.getAirSupply() - 1));
        if (this.getAirSupply() <= 0) dryOut();
    }

    private boolean isWet() {
        if (this.isInWaterRainOrBubble()) return true;
        Player carrier = getCarrier();
        return carrier != null && carrier.isInWaterRainOrBubble();
    }

    private void dryOut() {
        this.entityData.set(DRIED, true);
        this.getNavigation().stop();
        this.setSitting(false);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.TURTLE_EGG_CRACK, SoundSource.NEUTRAL, 0.8f, 0.6f);
        if (this.level() instanceof ServerLevel level) {
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.WHITE_ASH), this.getX(), this.getY() + BODY_CENTER, this.getZ(), 14, 0.35, 0.15, 0.35, 0.01);
        }
    }

    private void rehydrate() {
        this.entityData.set(DRIED, false);
        this.setAirSupply(Math.max(this.getAirSupply(), this.getMaxAirSupply() / 4));
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.BUCKET_EMPTY, SoundSource.NEUTRAL, 0.5f, 1.4f);
        if (this.level() instanceof ServerLevel level) {
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.SPLASH), this.getX(), this.getY() + BODY_CENTER, this.getZ(), 24, 0.4, 0.2, 0.4, 0.1);
        }
    }

    // ------------ SEAU D'EAU ------------

    private boolean canBeBucketed(Player player) {
        return this.isAlive() && !isCarried() && !isClimbing() && !isBurrowBusy() && !this.isKnockedOut() && !this.isInResurrection()
                && (!this.isTame() || this.isOwnedBy(player));
    }

    @Override
    public boolean fromBucket() {
        return this.fromBucket;
    }

    @Override
    public void setFromBucket(boolean fromBucket) {
        this.fromBucket = fromBucket;
    }

    @Override
    public ItemStack getBucketItemStack() {
        return new ItemStack(OWItems.BATHYNOME_BUCKET.get());
    }

    @Override
    public SoundEvent getPickupSound() {
        return SoundEvents.BUCKET_FILL_FISH;
    }

    @Override
    public void saveToBucketTag(ItemStack stack) {
        stack.set(DataComponents.CUSTOM_NAME, this.getCustomName());
        CompoundTag animal = new CompoundTag();
        this.addAdditionalSaveData(animal);
        CustomData.update(DataComponents.BUCKET_ENTITY_DATA, stack, tag -> tag.put(BUCKET_TAG, animal));
    }

    @Override
    public void loadFromBucketTag(CompoundTag tag) {
        if (tag.contains(BUCKET_TAG)) this.readAdditionalSaveData(tag.getCompound(BUCKET_TAG));
        this.setAirSupply(this.getMaxAirSupply());
        this.entityData.set(DRIED, false);
    }

    // ------------ PORTAGE DANS LE DOS ------------

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is(Items.WATER_BUCKET) && canBeBucketed(player)) {
            return Bucketable.bucketMobPickup(player, hand, this).orElse(InteractionResult.PASS);
        }

        if (this.level().isClientSide() || this.isKnockedOut()) return super.mobInteract(player, hand);
        if (hand != InteractionHand.MAIN_HAND) return super.mobInteract(player, hand);
        if (isDried()) return InteractionResult.PASS;

        if (!this.isTame() || this.isBaby() || this.isInResurrection()) return super.mobInteract(player, hand);
        if (isFood(stack) && this.getHealth() < this.getMaxHealth()) return super.mobInteract(player, hand);

        if (isCarried()) {
            if (!player.isSteppingCarefully() || this.getVehicle() != player) return InteractionResult.PASS;
            dismountFromCarrier();
            return InteractionResult.SUCCESS;
        }

        if (player.isSteppingCarefully() || !stack.isEmpty()) return super.mobInteract(player, hand);
        if (carryCooldown > 0 || isClimbing()) return InteractionResult.PASS;
        if (!this.hasTribePermission(player, OWTribePermission.CONTROL)) return InteractionResult.PASS;
        if (!player.getPassengers().isEmpty()) return InteractionResult.PASS;

        if (isNapping() || isSleeping()) {
            setNap(false);
            setSleeping(false);
        }

        if (isBurrowBusy()) {
            surface();
            climbAfterEmergeCarrierId = player.getId();
            return InteractionResult.SUCCESS;
        }

        return beginClimb(player) ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    private void handleClimbAfterEmerge() {
        if (climbAfterEmergeCarrierId < 0 || isBurrowBusy()) return;
        int id = climbAfterEmergeCarrierId;
        climbAfterEmergeCarrierId = -1;
        if (!(this.level().getEntity(id) instanceof Player carrier) || !carrier.isAlive()) return;
        if (!carrier.getPassengers().isEmpty() || this.distanceTo(carrier) > CARRIER_RESTORE_RANGE) return;
        beginClimb(carrier);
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
                SoundEvents.SPIDER_STEP, SoundSource.NEUTRAL, 0.6f, (float) OWUtils.generateRandomInterval(1.4, 1.6));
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
                    SoundEvents.SPIDER_STEP, SoundSource.NEUTRAL, 0.5f, 1.3f);
            return;
        }
        if (!carrier.getPassengers().isEmpty()) return;
        if (!this.startRiding(carrier, true)) return;

        syncPassengersToCarrier(carrier);
        shakeOffHunters();
        this.level().playSound(null, carrier.getX(), carrier.getY(), carrier.getZ(),
                SoundEvents.SPIDER_STEP, SoundSource.NEUTRAL, 0.6f, (float) OWUtils.generateRandomInterval(1.2, 1.4));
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
                SoundEvents.SPIDER_STEP, SoundSource.NEUTRAL, 0.6f, 1.5f);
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
    public boolean canStartNap() {
        return !isBusy();
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        super.setTarget(null);
    }

    @Override
    public boolean hurt(DamageSource damageSource, float amount) {
        if (isCarried() && isShieldedWhileCarried(damageSource)) return false;
        if (isBurrowed() && !damageSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && !damageSource.is(DamageTypeTags.IS_EXPLOSION)) return false;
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

    private void shakeOffHunters() {
        for (Mob hunter : this.level().getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(HUNTER_RELEASE_RANGE))) {
            if (hunter.getTarget() == this) hunter.setTarget(null);
        }
    }

    @Override
    public boolean isPushable() {
        return !isCarried() && !isBurrowed() && super.isPushable();
    }

    @Override
    public boolean isPickable() {
        return !isCarried() && super.isPickable();
    }

    @Override
    public boolean canBeHitByProjectile() {
        return this.isAlive() && !isCarried() && !isBurrowed();
    }

    @Override
    public boolean canBeSeenAsEnemy() {
        return !isCarried() && !isBurrowed() && super.canBeSeenAsEnemy();
    }

    @Override
    public void die(DamageSource damageSource) {
        if (isCarried()) this.stopRiding();
        super.die(damageSource);
    }

    private BathynomeVariant chooseBathynomeVariant() {
        int roll = this.random.nextInt(100);
        if (roll < 20) return BathynomeVariant.BLACK;
        if (roll < 40) return BathynomeVariant.RUSSET;
        if (roll < 60) return BathynomeVariant.GREY;
        return BathynomeVariant.DEFAULT;
    }

    @Override
    public void setVariant(OWEntity entity, int variant) {
        if (entity instanceof BathynomeEntity bathynome) bathynome.setVariant(BathynomeVariant.byId(variant));
    }

    public BathynomeVariant getVariant() {
        return BathynomeVariant.byId(this.getTypeVariant());
    }

    public void setVariant(BathynomeVariant variant) {
        this.entityData.set(VARIANT, variant.getId());
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor levelAccessor, DifficultyInstance difficultyInstance, MobSpawnType mobSpawnType, @Nullable SpawnGroupData spawnGroupData) {
        SpawnGroupData data = super.finalizeSpawn(levelAccessor, difficultyInstance, mobSpawnType, spawnGroupData);
        if (mobSpawnType == MobSpawnType.NATURAL) settleOnSeafloor(levelAccessor);
        if (mobSpawnType != MobSpawnType.BREEDING) {
            this.setRandomAttributes(this, BASE_HEALTH, BASE_DAMAGE, BASE_SPEED);
            this.setBaseHealth((float) BASE_HEALTH * 1.3f);
            this.setBaseDamage((float) BASE_DAMAGE);
            this.setBaseSpeed((float) BASE_SPEED);
            this.setHealth(this.getMaxHealth());
            this.setVariant(chooseBathynomeVariant());
        }
        this.foodWanted = FOOD_WANTED_MIN + this.random.nextInt(FOOD_WANTED_MAX - FOOD_WANTED_MIN + 1);
        return data;
    }

    private void settleOnSeafloor(ServerLevelAccessor levelAccessor) {
        BlockPos floor = OWSpawnConditions.seafloorBelow(levelAccessor, this.blockPosition(), SPAWN_FLOOR_SCAN);
        if (floor == null) return;
        Vec3 seat = Vec3.atBottomCenterOf(floor);
        if (levelAccessor.noCollision(this, this.getDimensions(this.getPose()).makeBoundingBox(seat))) this.moveTo(seat.x, seat.y, seat.z, this.getYRot(), 0f);
    }

    public static boolean checkBathynomeSpawnRules(EntityType<? extends Animal> type, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return OWWaterEntity.isOpenWaterSpawn(level, pos, SPAWN_MIN_DEPTH)
                && OWSpawnConditions.hasRoom(level, spawnType, pos, BathynomeEntity.class, SPAWN_ROOM_RADIUS, SPAWN_ROOM_LIMIT);
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, MobSpawnType spawnType) {
        return true;
    }

    @Override
    public boolean checkSpawnObstruction(LevelReader level) {
        return level.isUnobstructed(this);
    }

    // ==================================================
    //                    ANIMATIONS
    // ==================================================

    private void tickClientBlends() {
        burrowDepthO = burrowDepth;
        burrowDepth += (wantedBurrowDepth() - burrowDepth) * BURROW_BLEND;

        swimBlendO = swimBlend;
        boolean afloat = this.isInWater() && !this.onGround() && !isCarried() && !isBurrowBusy() && !this.isKnockedOut();
        swimBlend = Mth.approach(swimBlend, afloat ? 1f : 0f, SWIM_BLEND_RATE);

        runBlendO = runBlend;
        runBlend = Mth.approach(runBlend, this.isRunning() || this.getState() == 2 || getBurrowPhase() == BURROW_DIGGING ? 1f : 0f, RUN_BLEND_RATE);

        dryBlendO = dryBlend;
        dryBlend = Mth.approach(dryBlend, isDried() ? 1f : 0f, DRY_BLEND_RATE);

        gaitCycleO = gaitCycle;
        double dx = this.getX() - this.xOld;
        double dz = this.getZ() - this.zOld;
        float step = (float) Math.min(1.0, Math.sqrt(dx * dx + dz * dz)) * CYCLE_PER_BLOCK;
        gaitCycle += getBurrowPhase() == BURROW_DIGGING || getBurrowPhase() == BURROW_EMERGING ? SWIM_CYCLE_STEP * 2f : Math.max(step, swimBlend * SWIM_CYCLE_STEP);
        if (gaitCycle >= 1f) {
            float turns = Mth.floor(gaitCycle);
            gaitCycle -= turns;
            gaitCycleO -= turns;
        }
    }

    private float wantedBurrowDepth() {
        float timer = this.entityData.get(BURROW_TIMER);
        return switch (getBurrowPhase()) {
            case BURROW_DIGGING -> 1f - timer / (this.entityData.get(BURROW_FAST) ? DIG_TICKS_FAST : DIG_TICKS);
            case BURROW_HIDDEN -> 1f;
            case BURROW_EMERGING -> timer / EMERGE_TICKS;
            default -> 0f;
        };
    }

    private void setupAnimationState() {
        createIdleAnimation(true);
        createSitAnimation(true);

        boolean napPose = isNapping();
        createTransitionAnimation("bathynomeNapIn", napInState, napPose, NAP_IN_TICKS);
        createTransitionAnimation("bathynomeNapOut", napOutState, !napPose, NAP_OUT_TICKS);
        if (isCarried()) {
            this.napInState.stop();
            this.napOutState.stop();
        }
        handleIdleGestures();
    }

    private void handleIdleGestures() {
        if (idleGestureTicks > 0 && --idleGestureTicks <= 0) this.feedAnimationState.stop();
        if (isBusy() || isNapping() || isSleeping() || isSitting() || !this.onGround() || this.walkAnimation.speed() > 0.05f) {
            idleGestureTicks = 0;
            this.feedAnimationState.stop();
            return;
        }
        if (idleGestureTicks > 0 || --idleGestureCooldown > 0) return;
        idleGestureCooldown = IDLE_GESTURE_MIN_DELAY + this.random.nextInt(IDLE_GESTURE_MAX_DELAY - IDLE_GESTURE_MIN_DELAY);
        this.feedAnimationState.start(this.tickCount);
        idleGestureTicks = IDLE_GESTURE_TICKS;
    }

    public float burrowDepth(float partialTick) { return Mth.lerp(partialTick, burrowDepthO, burrowDepth); }

    public float swimBlend(float partialTick) { return Mth.lerp(partialTick, swimBlendO, swimBlend); }

    public float runBlend(float partialTick) { return Mth.lerp(partialTick, runBlendO, runBlend); }

    public float dryBlend(float partialTick) { return Mth.lerp(partialTick, dryBlendO, dryBlend); }

    public float gaitCycle(float partialTick) { return Mth.positiveModulo(Mth.lerp(partialTick, gaitCycleO, gaitCycle), 1f); }

    // ==================================================
    //                    ACCESSEURS
    // ==================================================

    public int getBurrowPhase() { return this.entityData.get(BURROW_PHASE); }

    public boolean isBurrowed() { return getBurrowPhase() == BURROW_HIDDEN; }

    public boolean isBurrowBusy() { return getBurrowPhase() != BURROW_NONE; }

    public boolean isDried() { return this.entityData.get(DRIED); }

    // ==================================================
    //               DONNÉES SAUVEGARDÉES
    // ==================================================

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Variant", this.getTypeVariant());
        tag.putInt("foodGiven", this.foodGiven);
        tag.putInt("foodWanted", this.foodWanted);
        tag.putBoolean("dried", isDried());
        tag.putBoolean("FromBucket", this.fromBucket);

        Player carrier = getCarrier();
        if (carrier != null) tag.putUUID("backCarrier", carrier.getUUID());
        else if (pendingCarrier != null) tag.putUUID("backCarrier", pendingCarrier);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(VARIANT, tag.getInt("Variant"));
        this.foodGiven = tag.getInt("foodGiven");
        this.foodWanted = tag.getInt("foodWanted");
        this.entityData.set(DRIED, tag.getBoolean("dried"));
        this.fromBucket = tag.getBoolean("FromBucket");
        this.pendingCarrier = tag.hasUUID("backCarrier") ? tag.getUUID("backCarrier") : null;
        this.pendingCarrierTicks = 0;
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

    class SwimToOwnerGoal extends Goal {

        private static final double START_HEIGHT = 2.5;
        private static final double STOP_DISTANCE = 2.2;
        private static final double MAX_DISTANCE = 24.0;
        private static final double SPEED = 0.17;
        private static final double RESPONSE = 0.2;

        SwimToOwnerGoal() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
        }

        private boolean usable() {
            LivingEntity owner = BathynomeEntity.this.getOwner();
            return owner != null && owner.isInWater() && BathynomeEntity.this.isInWater() && BathynomeEntity.this.isTame()
                    && BathynomeEntity.this.isFollowingOwner() && !BathynomeEntity.this.unableToMoveToOwner() && BathynomeEntity.this.canFollowOwner(owner)
                    && BathynomeEntity.this.distanceToSqr(owner) < MAX_DISTANCE * MAX_DISTANCE;
        }

        @Override
        public boolean canUse() {
            return usable() && BathynomeEntity.this.getOwner().getY() - BathynomeEntity.this.getY() > START_HEIGHT;
        }

        @Override
        public boolean canContinueToUse() {
            return usable() && !(BathynomeEntity.this.onGround() && BathynomeEntity.this.getOwner().getY() - BathynomeEntity.this.getY() < START_HEIGHT);
        }

        @Override
        public void start() {
            BathynomeEntity.this.getNavigation().stop();
            BathynomeEntity.this.swimmingUp = true;
        }

        @Override
        public void stop() {
            BathynomeEntity.this.swimmingUp = false;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity owner = BathynomeEntity.this.getOwner();
            if (owner == null) return;
            Vec3 toOwner = owner.position().subtract(BathynomeEntity.this.position());
            double distance = toOwner.length();
            Vec3 wanted = distance < STOP_DISTANCE ? Vec3.ZERO : toOwner.scale(SPEED / distance);
            BathynomeEntity.this.setDeltaMovement(BathynomeEntity.this.getDeltaMovement().add(
                    wanted.x * (1.0 - SEABED_FRICTION), wanted.y * RESPONSE, wanted.z * (1.0 - SEABED_FRICTION)));
            BathynomeEntity.this.turnTowards(toOwner);
        }
    }
}
