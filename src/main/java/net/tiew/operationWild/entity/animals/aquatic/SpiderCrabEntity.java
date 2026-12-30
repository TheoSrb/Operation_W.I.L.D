package net.tiew.operationWild.entity.animals.aquatic;

import net.minecraft.core.BlockPos;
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
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.animal.AbstractFish;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.core.OWArena;
import net.tiew.operationWild.core.OWTags;
import net.tiew.operationWild.effect.OWEffects;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.OWSpawnConditions;
import net.tiew.operationWild.entity.OWWaterEntity;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import net.tiew.operationWild.entity.breakout.OWBreakLevel;
import net.tiew.operationWild.entity.config.IOWEntity;
import net.tiew.operationWild.entity.config.IOWRideable;
import net.tiew.operationWild.entity.config.IOWTamable;
import net.tiew.operationWild.entity.config.OWEntityConfig;
import net.tiew.operationWild.entity.config.OWTargetLists;
import net.tiew.operationWild.entity.goals.NapGoal;
import net.tiew.operationWild.entity.goals.global.OWBreedGoal;
import net.tiew.operationWild.entity.goals.global.OWRandomLookAroundGoal;
import net.tiew.operationWild.entity.skin.OWSkinFx;
import net.tiew.operationWild.entity.taming.OWSedationImpact;
import net.tiew.operationWild.entity.variants.SpiderCrabVariant;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.worldgen.biome.OWBiomes;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.List;

public class SpiderCrabEntity extends OWEntity implements IOWEntity, IOWTamable, IOWRideable {
    // ==================================================
    //              CONSTANTES PRINCIPALES
    // ==================================================

    public static final double TAMING_EXPERIENCE = 150.0;
    public static final int MAX_SOMNOLENCE = 4500;
    public static final int SOMNOLENCE_LOSS_INTERVAL = 2;
    public static final int SOMNOLENCE_LOSS_INTERVAL_ASLEEP = 4;
    public static final int FOOD_WANTED_MIN = 7;
    public static final int FOOD_WANTED_MAX = 11;
    public static final int ENTITY_COLOR = 0xE6682E;
    public static final int DEFAULT_SKIN_INDEX = 1;
    public static final int NAP_IN_TICKS = 32;
    public static final int NAP_OUT_TICKS = 28;

    public static final double BASE_HEALTH = 36.0;
    public static final double BASE_DAMAGE = 7.0;
    public static final double BASE_SPEED = 0.16;

    public static final float WALK_BLOCKS_PER_CYCLE = 1.69f;
    public static final float RUN_BLOCKS_PER_CYCLE = 2.68f;
    public static final float SIDE_BLOCKS_PER_CYCLE = 1.65f;

    private static final float MAX_VITAL_ENERGY = 320f;
    private static final float ROTATION_SPEED = 0.14f;
    private static final double CHASE_SPEED_MODIFIER = 1.9;
    private static final double STRIKE_REACH = 4.2;
    private static final double PREY_MAX_HEIGHT = 2.5;
    private static final double OPPONENT_MAX_HEIGHT = 6.0;
    private static final float SIDESTEP_SPEED_RATIO = 0.45f;
    private static final float LAND_STEP = 1.1f;
    private static final float SEABED_STEP = 2.1f;
    private static final double SEABED_FRICTION = 0.546;
    private static final double SINK_SPEED = 0.02;
    private static final double SINK_FRICTION = 0.85;
    private static final float DRIFTING_CONTROL = 0.4f;
    private static final int OWNER_TELEPORT_ATTEMPTS = 12;
    private static final int OWNER_TELEPORT_SPREAD = 4;
    private static final double OWNER_TELEPORT_MIN_DISTANCE = 10.0;

    private static final double JUMP_HEIGHT = 20.0;
    private static final double JUMP_SPEED = 0.45;
    private static final double JUMP_GRAVITY = JUMP_SPEED * JUMP_SPEED / (2.0 * JUMP_HEIGHT);
    private static final double JUMP_DRIFT_SPEED = 0.03;
    private static final double JUMP_STEERING = 0.2;
    private static final double JUMP_FALL_FRICTION = 0.92;
    private static final double JUMP_FALL_PULL = 0.0184;
    private static final double JUMP_RISING_STEP = 0.02;
    private static final int JUMP_GROUND_MEMORY_TICKS = 5;
    private static final int JUMP_LAUNCH_GRACE_TICKS = 4;
    private static final int JUMP_MAX_TICKS = 700;
    private static final double PILOTED_DRAG = 0.98;
    private static final int JUMP_LANDING_TICKS = 18;
    private static final float AIR_IN_STEP = 0.34f;
    private static final float AIR_OUT_STEP = 0.2f;
    private static final float FALL_IN_STEP = 0.1f;
    private static final float FALL_OUT_STEP = 0.25f;

    private static final int SPAWN_MIN_DEPTH = 3;
    private static final int SPAWN_FLOOR_SCAN = 64;
    private static final int SPAWN_FLOOR_LIFT = 3;
    private static final int SPAWN_MIN_FLOOR_Y = -10;
    private static final double SPAWN_ROOM_RADIUS = 64.0;
    private static final int SPAWN_ROOM_LIMIT = 4;

    private static final float MODEL_ORIGIN_Y = 1.501f;
    private static final Vector3f RIDER_FEET_IN_BODY = new Vector3f(0f, 1.6f / 16f, 1.5f / 16f);
    private static final Vector3f REST_RIDER_FEET_MODEL = new Vector3f(0f, 5.6f / 16f, 1.5f / 16f);

    private static final int SEDATION_WAKE_TICKS = 49;
    private static final int SIT_TRANSITION_TICKS = 25;
    private static final int IDLE_GESTURE_MIN_DELAY = 360;
    private static final int IDLE_GESTURE_MAX_DELAY = 820;
    private static final int FEED_GESTURE_TICKS = 110;
    private static final int THREAT_GESTURE_TICKS = 70;
    private static final int STRIKE_TICKS = 27;
    private static final int SLAM_TICKS = 37;

    private static final float MOVE_BLEND_STEP = 0.14f;
    private static final float RUN_BLEND_STEP = 0.1f;
    private static final float SIDE_BLEND_STEP = 0.12f;
    private static final float DRIFT_BLEND_STEP = 0.1f;
    private static final float FULL_STRIDE_STEP = 0.03f;
    private static final float DRIFT_CYCLE_STEP = 0.016f;
    private static final float MIN_STEP = 0.004f;
    private static final float[] WALK_CONTACTS = {0.04f, 0.46f, 0.54f, 0.97f};
    private static final float[] RUN_CONTACTS = {0.15f, 0.48f, 0.66f, 0.99f};
    private static final float[] SIDE_CONTACTS = {0.13f, 0.48f, 0.58f, 0.97f};

    private static final EntityDataAccessor<Integer> DATA_INITIAL_VARIANT = SynchedEntityData.defineId(SpiderCrabEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_JUMPING = SynchedEntityData.defineId(SpiderCrabEntity.class, EntityDataSerializers.BOOLEAN);

    // ==================================================
    //             COMPTEURS ET ANIMATIONS
    // ==================================================

    public final AnimationState feedAnimationState = new AnimationState();
    public final AnimationState threatAnimationState = new AnimationState();
    public final AnimationState napInState = new AnimationState();
    public final AnimationState napOutState = new AnimationState();

    private int idleGestureCooldown = IDLE_GESTURE_MIN_DELAY;
    private int feedGestureTicks = 0;
    private int threatGestureTicks = 0;

    // ==================================================
    //                VARIABLES PROPRES
    // ==================================================

    public volatile Matrix4f boneMatrix = null;

    private float moveBlend, moveBlendO;
    private float runBlend, runBlendO;
    private float sideBlend, sideBlendO;
    private float driftBlend, driftBlendO;
    private float gait, gaitO;
    private float sideGait, sideGaitO;
    private float airBlend, airBlendO;
    private float fallBlend, fallBlendO;
    private int riseAnimTicks = 0;
    private int fallAnimTicks = 0;
    private int landAnimTicks = JUMP_LANDING_TICKS;

    private int jumpTicks = 0;
    private boolean jumpAfloat = false;
    private int jumpAfloatTicks = 0;
    private int ticksOffGround = 0;
    private boolean jumpSeen = false;

    // ==================================================
    //            INTELLIGENCE ARTIFICIELLE
    // ==================================================

    public SpiderCrabEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
        this.setPathfindingMalus(PathType.WATER_BORDER, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, BASE_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, BASE_SPEED)
                .add(Attributes.FOLLOW_RANGE, 24.0D)
                .add(Attributes.ATTACK_DAMAGE, BASE_DAMAGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6D)
                .add(Attributes.ARMOR, 4.0D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();

        this.goalSelector.addGoal(2, new SpiderCrabMeleeAttackGoal());
        this.goalSelector.addGoal(5, new NapGoal(this, 1f, 900, true));
        this.goalSelector.addGoal(10, new OWBreedGoal(this, 1.0D));
        this.goalSelector.addGoal(10, new RandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(11, new OWRandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_INITIAL_VARIANT, SpiderCrabVariant.DEFAULT.getId());
        builder.define(DATA_JUMPING, false);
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
        return 3f;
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
    public OWEntityConfig.Archetypes getArchetype() {
        return OWEntityConfig.Archetypes.TANK;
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
    public List<Class<?>> getFavoriteTargetsByBeingNonTame() {
        return OWTargetLists.SPIDER_CRAB;
    }

    @Override
    public float vehicleRunSpeedMultiplier() {
        return 2.8f;
    }

    @Override
    public float vehicleWalkSpeedMultiplier() {
        return 1.75f;
    }

    @Override
    public float vehicleComboSpeedMultiplier() {
        return -1f;
    }

    @Override
    public float vehicleWaterSpeedDivider() {
        return 1f;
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
    protected boolean walksSeabed() {
        return true;
    }

    @Override
    protected boolean canStrafeRidden() {
        return true;
    }

    @Override
    protected float riddenStrafeSpeed(Player player) {
        return this.getSpeed() * SIDESTEP_SPEED_RATIO;
    }

    @Override
    public Item acceptSaddle() {
        return OWItems.SPIDER_CRAB_SADDLE.get();
    }

    @Override
    public ResourceLocation getTamingAdvancement() {
        return OWAdvancements.SPIDER_CRAB_TAMED_ADVANCEMENT;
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
        return true;
    }

    @Override
    public boolean riderCameraFollowsBodyTilt() {
        return false;
    }

    @Override
    public Matrix4f riderBoneMatrix() {
        return this.boneMatrix;
    }

    @Override
    public float getRotationSpeed() {
        return ROTATION_SPEED;
    }

    @Override
    protected int sitTransitionTicks() {
        return SIT_TRANSITION_TICKS;
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
        return OWEntityRegistry.SPIDER_CRAB.get().create(serverLevel);
    }

    @Override
    public boolean isFood(ItemStack itemStack) {
        return itemStack.is(OWTags.Items.SPIDER_CRAB_FOOD);
    }

    @Override
    public Item favoriteFoodTier2() {
        return Items.SEA_PICKLE;
    }

    @Override
    public Item favoriteFoodTier3() {
        return OWItems.RAW_OARFISH.get();
    }

    @Override
    public float getScale() {
        return super.getScale() <= 0 ? 1f : super.getScale();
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
        return this.isInWater() ? SEABED_STEP : LAND_STEP;
    }

    @Override
    public int arenaTerrainMask() {
        return OWArena.TERRAIN_BOTH;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        if (isNapping() || isSleeping()) return null;
        return SoundEvents.SPIDER_AMBIENT;
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.TURTLE_HURT;
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return SoundEvents.TURTLE_DEATH;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 360;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.6f;
    }

    @Override
    public void playStepSound(BlockPos blockPos, BlockState blockState) {
    }

    @Override
    protected void playSwimSound(float volume) {
    }

    private void tickLegSteps() {
        if (!this.onGround() || moveBlend < 0.3f) return;
        if (sideBlend > 0.5f) {
            this.playLegSteps(SIDE_CONTACTS, sideGaitO, sideGait, false);
            return;
        }
        boolean running = runBlend > 0.5f;
        this.playLegSteps(running ? RUN_CONTACTS : WALK_CONTACTS, gaitO, gait, running);
    }

    private void playLegSteps(float[] contacts, float before, float after, boolean running) {
        for (int leg = 0; leg < contacts.length; leg++) {
            if (Mth.floor(before - contacts[leg]) == Mth.floor(after - contacts[leg])) continue;
            BlockPos pos = this.getBlockPosBelowThatAffectsMyMovement();
            BlockState ground = this.level().getBlockState(pos);
            if (ground.isAir()) return;
            SoundType sound = ground.getSoundType(this.level(), pos, this);
            this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), sound.getStepSound(), this.getSoundSource(),
                    sound.getVolume() * (running ? 0.3f : 0.22f), sound.getPitch() * (1.1f + leg * 0.05f + this.random.nextFloat() * 0.08f), false);
        }
    }

    // ==================================================
    //             CORPS DU FONCTIONNEMENT
    // ==================================================

    @Override
    public void tick() {
        super.tick();
        this.ticksOffGround = this.onGround() ? 0 : this.ticksOffGround + 1;
        if (this.getControllingPassenger() == null) this.jumpAfloat = false;

        // ------------ FONCTIONNEMENT GLOBAL ------------

        boolean slam = this.getComboAttack() == 3;
        createCombo(slam ? OWAttacksConstants.SpiderCrab.SLAM_TIME_MAX : OWAttacksConstants.SpiderCrab.COMBO_TIME_MAX,
                comboHitTick(),
                slam ? SoundEvents.PLAYER_ATTACK_KNOCKBACK : SoundEvents.PLAYER_ATTACK_SWEEP,
                OWAttacksConstants.SpiderCrab.COMBO_WIDTH, OWAttacksConstants.SpiderCrab.COMBO_HEIGHT,
                OWAttacksConstants.SpiderCrab.COMBO_REACH, false,
                slam ? OWAttacksConstants.SpiderCrab.SLAM_KNOCKBACK : OWAttacksConstants.SpiderCrab.COMBO_KNOCKBACK);

        if (isPauseCombo() && slam) {
            resetCombo(0);
            actualAttackNumber = 0;
        }
        setTamingPercentage(this.foodGiven, this.foodWanted);

        if (this.isInResurrection()) this.setSleeping(true);

        // ------------ FONCTIONNEMENT PROPRE ------------

        if (this.level().isClientSide()) {
            tickGait();
            tickLegSteps();
            tickJumpPose();
            setupAnimationState();
        } else {
            tickJumpServer();
        }
    }

    // ------------ MARCHE AU FOND ------------

    @Override
    public void travel(Vec3 travelVector) {
        if (this.jumpAfloat && !this.isInWater() && this.onGround()) this.jumpAfloat = false;
        if (!this.isInWater() || !this.isControlledByLocalInstance() || this.isPassenger()) {
            super.travel(travelVector);
            return;
        }
        if (this.jumpAfloat) {
            this.travelJump();
            return;
        }
        this.moveRelative(this.onGround() ? this.getSpeed() : this.getSpeed() * DRIFTING_CONTROL, travelVector);
        this.move(MoverType.SELF, this.getDeltaMovement());
        Vec3 motion = this.getDeltaMovement().multiply(SEABED_FRICTION, SINK_FRICTION, SEABED_FRICTION);
        this.setDeltaMovement(this.isNoGravity() ? motion : motion.add(0.0, -SINK_SPEED, 0.0));
        this.calculateEntityAnimation(false);
    }

    @Override
    public void tryToTeleportToOwner() {
        LivingEntity owner = this.getOwner();
        if (owner == null || !owner.isInWater()) {
            super.tryToTeleportToOwner();
            return;
        }
        if (owner.position().subtract(this.position()).horizontalDistance() < OWNER_TELEPORT_MIN_DISTANCE) return;
        for (int attempt = 0; attempt < OWNER_TELEPORT_ATTEMPTS; attempt++) {
            BlockPos around = owner.blockPosition().offset(
                    this.random.nextIntBetweenInclusive(-OWNER_TELEPORT_SPREAD, OWNER_TELEPORT_SPREAD), 0,
                    this.random.nextIntBetweenInclusive(-OWNER_TELEPORT_SPREAD, OWNER_TELEPORT_SPREAD));
            BlockPos floor = OWSpawnConditions.seafloorBelow(this.level(), around, SPAWN_FLOOR_SCAN);
            if (floor != null && this.standOn(this.level(), floor)) {
                this.getNavigation().stop();
                return;
            }
        }
    }

    private boolean standOn(LevelReader level, BlockPos floor) {
        Vec3 seat = Vec3.atBottomCenterOf(floor);
        if (!level.noCollision(this, this.getDimensions(this.getPose()).makeBoundingBox(seat))) return false;
        this.moveTo(seat.x, seat.y, seat.z, this.getYRot(), 0f);
        return true;
    }

    // ------------ SAUT SOUS L'EAU ------------

    public boolean isSeabedJumping() { return this.jumpAfloat || this.entityData.get(DATA_JUMPING); }

    public boolean canSeabedJump() {
        return this.isUnderWater() && !this.jumpAfloat && this.ticksOffGround <= JUMP_GROUND_MEMORY_TICKS
                && !this.isAttackLocked() && !this.isSitting() && !this.isKnockedOut();
    }

    public void beginSeabedJump(Player rider) {
        if (!this.isUnderWater() || this.entityData.get(DATA_JUMPING) && this.jumpTicks <= JUMP_LAUNCH_GRACE_TICKS) return;
        this.jumpTicks = 0;
        this.entityData.set(DATA_JUMPING, true);
        this.level().playSound(rider, this.getX(), this.getY(), this.getZ(), SoundEvents.DOLPHIN_JUMP, SoundSource.NEUTRAL, 1.1f, 0.6f);
        this.seabedBurst(26);
    }

    private void tickJumpServer() {
        if (!this.entityData.get(DATA_JUMPING)) return;
        this.jumpTicks++;
        this.fallDistance = 0f;
        if (this.getY() - this.yo > JUMP_RISING_STEP && this.jumpTicks % 2 == 0 && this.level() instanceof ServerLevel server) {
            server.sendParticles(ParticleTypes.BUBBLE, this.getX(), this.getY(), this.getZ(), 5, 0.7, 0.1, 0.7, 0.03);
        }
        boolean landed = this.onGround() && this.jumpTicks > JUMP_LAUNCH_GRACE_TICKS;
        if (!landed && this.isInWater() && this.jumpTicks < JUMP_MAX_TICKS && this.getControllingPassenger() != null) return;
        this.entityData.set(DATA_JUMPING, false);
        if (!landed || !this.isInWater()) return;
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), this.getBlockStateOn().getSoundType().getFallSound(), SoundSource.NEUTRAL, 1.0f, 0.65f);
        this.seabedBurst(16);
    }

    private void seabedBurst(int count) {
        if (!(this.level() instanceof ServerLevel server)) return;
        BlockState ground = this.level().getBlockState(this.getBlockPosBelowThatAffectsMyMovement());
        if (!ground.isAir()) server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), this.getX(), this.getY() + 0.1, this.getZ(), count, 1.1, 0.05, 1.1, 0.05);
        server.sendParticles(ParticleTypes.BUBBLE, this.getX(), this.getY() + 0.3, this.getZ(), count, 1.0, 0.2, 1.0, 0.1);
    }

    public void launchSeabedJump(Player rider) {
        Vec3 steer = jumpSteering(rider).scale(JUMP_DRIFT_SPEED);
        this.setDeltaMovement(steer.x, JUMP_SPEED, steer.z);
        this.hasImpulse = true;
        this.setOnGround(false);
        this.jumpAfloat = true;
        this.jumpAfloatTicks = 0;
        this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.DOLPHIN_JUMP, SoundSource.NEUTRAL, 1.1f, 0.6f, false);
    }

    private static Vec3 jumpSteering(Player rider) {
        Vec3 input = new Vec3(rider.xxa, 0, rider.zza);
        return input.lengthSqr() < 1.0E-4 ? Vec3.ZERO : input.normalize().yRot(-rider.getYRot() * Mth.DEG_TO_RAD);
    }

    @Override
    protected boolean ownsRiddenMotion() {
        return this.jumpAfloat && this.isInWater();
    }

    private void travelJump() {
        this.move(MoverType.SELF, this.getDeltaMovement());
        Vec3 motion = this.getDeltaMovement();
        Vec3 wanted = this.getControllingPassenger() instanceof Player rider ? jumpSteering(rider).scale(JUMP_DRIFT_SPEED) : Vec3.ZERO;
        double vertical = motion.y > 0.0 ? motion.y - JUMP_GRAVITY : motion.y * JUMP_FALL_FRICTION - JUMP_FALL_PULL;
        double drag = this.isEffectiveAi() ? 1.0 : PILOTED_DRAG;
        this.setDeltaMovement(Mth.lerp(JUMP_STEERING, motion.x, wanted.x) / drag, vertical / drag, Mth.lerp(JUMP_STEERING, motion.z, wanted.z) / drag);
        this.fallDistance = 0f;
        this.calculateEntityAnimation(false);
        if (++this.jumpAfloatTicks > JUMP_LAUNCH_GRACE_TICKS && this.onGround()) this.jumpAfloat = false;
    }

    // ------------ COMBO ------------

    private int comboHitTick() {
        return switch (this.getComboAttack()) {
            case 2 -> OWAttacksConstants.SpiderCrab.COMBO_HIT_TICK_2;
            case 3 -> OWAttacksConstants.SpiderCrab.SLAM_HIT_TICK;
            default -> OWAttacksConstants.SpiderCrab.COMBO_HIT_TICK_1;
        };
    }

    @Override
    public int comboCardMaxTimer() {
        return comboHitTick() + getComboPauseDelay();
    }

    @Override
    public void attackEntitiesInFront(float attackDamage, SoundEvent sound, double width, double height, double reach, float knockback) {
        float factor = this.getComboAttack() == 3 ? OWAttacksConstants.SpiderCrab.SLAM_DAMAGE_FACTOR : 1f;
        super.attackEntitiesInFront(attackDamage * factor, sound, width, height, reach, knockback);
    }

    @Override
    public void applyComboModification(int timeToHit) {
        super.applyComboModification(timeToHit);
        if (attackTimer != timeToHit || !(this.level() instanceof ServerLevel level)) return;

        boolean slam = this.getComboAttack() == 3;
        Vec3 claw = this.position().add(Vec3.directionFromRotation(0f, this.getYRot())
                .scale(OWAttacksConstants.SpiderCrab.COMBO_REACH * 1.4 * this.getScale()));
        boolean wet = this.isInWater();
        if (slam) {
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.POOF), claw.x, claw.y + 0.15, claw.z, 16, 0.8, 0.05, 0.8, 0.05);
            if (wet) level.sendParticles(ParticleTypes.BUBBLE, claw.x, claw.y + 0.3, claw.z, 26, 0.9, 0.2, 0.9, 0.12);
            level.playSound(null, claw.x, claw.y, claw.z, SoundEvents.GENERIC_SMALL_FALL, SoundSource.HOSTILE, 1.2f, 0.65f);
        } else {
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.CRIT), claw.x, claw.y + 0.5, claw.z, 7, 0.35, 0.2, 0.35, 0.25);
            if (wet) level.sendParticles(ParticleTypes.BUBBLE, claw.x, claw.y + 0.5, claw.z, 10, 0.4, 0.25, 0.4, 0.08);
        }
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        double limit = target instanceof AbstractFish ? PREY_MAX_HEIGHT : OPPONENT_MAX_HEIGHT;
        if (this.isInWater() && target.isInWater() && this.getControllingPassenger() == null && target.getY() - this.getY() > limit) return false;
        return super.canAttack(target);
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target != null && (isSedatedFleeing() || isNapping())) return;
        super.setTarget(target);
    }

    @Override
    public boolean hurt(DamageSource damageSource, float amount) {
        if (!this.isTame() && this.isSitting()) this.setSitting(false);
        return super.hurt(damageSource, amount);
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);
        if (!this.level().isClientSide() && this.isSaddled()) {
            this.spawnAtLocation(acceptSaddle());
        }
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        if (entity instanceof SpiderCrabEntity other && !other.isTame() && !this.isTame()) return true;
        return super.isAlliedTo(entity);
    }

    // ------------ MONTE ------------

    @Override
    protected void positionRider(Entity passenger, MoveFunction function) {
        if (!this.hasPassenger(passenger) || this.touchingUnloadedChunk()) return;

        Matrix4f bones = this.level().isClientSide() ? this.boneMatrix : null;
        Vector3f seat = bones != null ? bones.transformPosition(new Vector3f(RIDER_FEET_IN_BODY)) : new Vector3f(REST_RIDER_FEET_MODEL);

        float scale = this.getScale();
        double yaw = Math.toRadians(this.yBodyRot);
        double cos = Math.cos(yaw);
        double sin = Math.sin(yaw);
        double worldX = (seat.x * cos + seat.z * sin) * scale;
        double worldZ = (seat.x * sin - seat.z * cos) * scale;
        double worldY = (MODEL_ORIGIN_Y - seat.y) * scale;

        passenger.fallDistance = 0f;
        function.accept(passenger, this.getX() + worldX, this.getY() + worldY, this.getZ() + worldZ);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().isEmpty();
    }

    // ------------ APPARITION ------------

    private SpiderCrabVariant chooseSpiderCrabVariant() {
        int roll = this.random.nextInt(100);
        if (roll < 10) return SpiderCrabVariant.PINK;
        if (roll < 30) return SpiderCrabVariant.RED;
        if (roll < 50) return SpiderCrabVariant.BROWN;
        return SpiderCrabVariant.DEFAULT;
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor levelAccessor, DifficultyInstance difficultyInstance, MobSpawnType mobSpawnType, @Nullable SpawnGroupData spawnGroupData) {
        SpawnGroupData data = super.finalizeSpawn(levelAccessor, difficultyInstance, mobSpawnType, spawnGroupData);
        if (mobSpawnType == MobSpawnType.NATURAL || mobSpawnType == MobSpawnType.CHUNK_GENERATION) {
            BlockPos floor = OWSpawnConditions.seafloorBelow(levelAccessor, this.blockPosition(), SPAWN_FLOOR_SCAN);
            for (int lift = 0; floor != null && lift <= SPAWN_FLOOR_LIFT; lift++) {
                if (this.standOn(levelAccessor, floor.above(lift))) break;
            }
        }
        if (mobSpawnType != MobSpawnType.BREEDING) {
            this.setRandomAttributes(this, BASE_HEALTH, BASE_DAMAGE, BASE_SPEED);
            this.setBaseHealth((float) BASE_HEALTH * 1.3f);
            this.setBaseDamage((float) BASE_DAMAGE);
            this.setBaseSpeed((float) BASE_SPEED);
            this.setHealth(this.getMaxHealth());

            this.setVariant(chooseSpiderCrabVariant());
            this.setInitialVariant(this.getVariant());
        }
        this.foodWanted = FOOD_WANTED_MIN + this.random.nextInt(FOOD_WANTED_MAX - FOOD_WANTED_MIN + 1);
        return data;
    }

    public static boolean checkSpiderCrabSpawnRules(EntityType<SpiderCrabEntity> type, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        if (!OWWaterEntity.isOpenWaterSpawn(level, pos, SPAWN_MIN_DEPTH)) return false;
        BlockPos floor = OWSpawnConditions.seafloorBelow(level, pos, SPAWN_FLOOR_SCAN);
        if (floor == null || floor.getY() < SPAWN_MIN_FLOOR_Y || !level.getBiome(floor).is(OWBiomes.SCARLET_OCEAN_BIOME)) return false;
        if (level.getHeight(Heightmap.Types.OCEAN_FLOOR, floor.getX(), floor.getZ()) > floor.getY() + 1) return false;
        return OWSpawnConditions.hasRoom(level, spawnType, floor, SpiderCrabEntity.class, SPAWN_ROOM_RADIUS, SPAWN_ROOM_LIMIT);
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

    private void setupAnimationState() {
        createIdleAnimation(true);
        createSitAnimation(true);

        boolean napPose = this.isNapping() || (this.isSleeping() && !this.hasSedationAnimations());
        createTransitionAnimation("spiderCrabNapIn", napInState, napPose, NAP_IN_TICKS);
        createTransitionAnimation("spiderCrabNapOut", napOutState, !napPose, NAP_OUT_TICKS);

        handleIdleGestures();
        setupComboAnimations();
    }

    private void tickGait() {
        double dx = this.getX() - this.xOld;
        double dz = this.getZ() - this.zOld;
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        float forward = (float) (dz * Mth.cos(yaw) - dx * Mth.sin(yaw));
        float left = (float) (dx * Mth.cos(yaw) + dz * Mth.sin(yaw));
        float step = Math.min(1f, Mth.sqrt(forward * forward + left * left));
        boolean drifting = this.isInWater() && !this.onGround() && !this.isKnockedOut();

        moveBlendO = moveBlend;
        moveBlend = Mth.approach(moveBlend, Mth.clamp((step - MIN_STEP) / FULL_STRIDE_STEP, 0f, 1f), MOVE_BLEND_STEP);

        runBlendO = runBlend;
        runBlend = Mth.approach(runBlend, this.isRunning() || this.getState() == 2 ? 1f : 0f, RUN_BLEND_STEP);

        sideBlendO = sideBlend;
        float sideways = step > MIN_STEP ? Math.abs(left) / (Math.abs(forward) + Math.abs(left)) : sideBlend;
        sideBlend = Mth.approach(sideBlend, sideways, SIDE_BLEND_STEP);

        driftBlendO = driftBlend;
        driftBlend = Mth.approach(driftBlend, drifting ? 1f : 0f, DRIFT_BLEND_STEP);

        gaitO = gait;
        gait += Mth.clamp(forward, -1f, 1f) / Mth.lerp(runBlend, WALK_BLOCKS_PER_CYCLE, RUN_BLOCKS_PER_CYCLE) + driftBlend * DRIFT_CYCLE_STEP;
        sideGaitO = sideGait;
        sideGait -= Mth.clamp(left, -1f, 1f) / SIDE_BLOCKS_PER_CYCLE;

        if (Math.abs(gait) > 1f) {
            int turns = Mth.floor(gait);
            gait -= turns;
            gaitO -= turns;
        }
        if (Math.abs(sideGait) > 1f) {
            int turns = Mth.floor(sideGait);
            sideGait -= turns;
            sideGaitO -= turns;
        }
    }

    private void tickJumpPose() {
        boolean jumping = this.isControlledByLocalInstance() ? this.jumpAfloat : this.entityData.get(DATA_JUMPING);
        boolean rising = jumping && this.getY() - this.yOld > JUMP_RISING_STEP;

        if (jumping && (!jumpSeen || rising && fallAnimTicks > 0)) {
            riseAnimTicks = 0;
            fallAnimTicks = 0;
        } else if (jumping) {
            riseAnimTicks++;
            if (!rising && riseAnimTicks > JUMP_LAUNCH_GRACE_TICKS) fallAnimTicks++;
        }

        if (jumpSeen && !jumping && this.onGround()) landAnimTicks = 0;
        else if (landAnimTicks < JUMP_LANDING_TICKS) landAnimTicks++;
        jumpSeen = jumping;

        airBlendO = airBlend;
        airBlend = Mth.approach(airBlend, jumping ? 1f : 0f, jumping ? AIR_IN_STEP : AIR_OUT_STEP);
        fallBlendO = fallBlend;
        boolean falling = fallAnimTicks > 0;
        fallBlend = Mth.approach(fallBlend, falling ? 1f : 0f, falling ? FALL_IN_STEP : FALL_OUT_STEP);
    }

    public float airBlend(float partialTick) { return Mth.lerp(partialTick, airBlendO, airBlend); }

    public float fallBlend(float partialTick) { return Mth.lerp(partialTick, fallBlendO, fallBlend); }

    public float riseAnimTime(float partialTick) { return riseAnimTicks + (jumpSeen ? partialTick : 0f); }

    public float fallAnimTime(float partialTick) { return fallAnimTicks + (jumpSeen && fallAnimTicks > 0 ? partialTick : 0f); }

    public boolean isLandingJump() { return landAnimTicks < JUMP_LANDING_TICKS; }

    public float landAnimTime(float partialTick) { return landAnimTicks + partialTick; }

    public float moveBlend(float partialTick) { return Mth.lerp(partialTick, moveBlendO, moveBlend); }

    public float runBlend(float partialTick) { return Mth.lerp(partialTick, runBlendO, runBlend); }

    public float sideBlend(float partialTick) { return Mth.lerp(partialTick, sideBlendO, sideBlend); }

    public float driftBlend(float partialTick) { return Mth.lerp(partialTick, driftBlendO, driftBlend); }

    public float gait(float partialTick) { return Mth.lerp(partialTick, gaitO, gait); }

    public float sideGait(float partialTick) { return Mth.lerp(partialTick, sideGaitO, sideGait); }

    private void handleIdleGestures() {
        if (feedGestureTicks > 0 && --feedGestureTicks <= 0) this.feedAnimationState.stop();
        if (threatGestureTicks > 0 && --threatGestureTicks <= 0) this.threatAnimationState.stop();
        if (!canPlayIdleGesture()) {
            stopIdleGestures();
            return;
        }
        if (feedGestureTicks > 0 || threatGestureTicks > 0 || --idleGestureCooldown > 0) return;

        idleGestureCooldown = IDLE_GESTURE_MIN_DELAY + this.random.nextInt(IDLE_GESTURE_MAX_DELAY - IDLE_GESTURE_MIN_DELAY);
        if (this.random.nextInt(3) == 0) {
            this.threatAnimationState.start(this.tickCount);
            threatGestureTicks = THREAT_GESTURE_TICKS;
            this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.SPIDER_AMBIENT, SoundSource.NEUTRAL,
                    0.8f, 0.5f + this.random.nextFloat() * 0.08f, false);
        } else {
            this.feedAnimationState.start(this.tickCount);
            feedGestureTicks = FEED_GESTURE_TICKS;
        }
    }

    private void stopIdleGestures() {
        if (feedGestureTicks > 0) {
            feedGestureTicks = 0;
            this.feedAnimationState.stop();
        }
        if (threatGestureTicks > 0) {
            threatGestureTicks = 0;
            this.threatAnimationState.stop();
        }
    }

    public boolean canPlayIdleGesture() {
        return this.getTarget() == null && !this.isNapping() && !this.isSleeping() && !this.isSitting() && !this.isMoving()
                && this.onGround() && !this.isCombo() && !isKnockedOut() && !this.isVehicle();
    }

    private void setupComboAnimations() {
        setupComboAnimation(1, attack1Combo, attack1ComboTimer, (int) (STRIKE_TICKS / comboSpeedMultiplier));
        setupComboAnimation(2, attack2Combo, attack2ComboTimer, (int) (STRIKE_TICKS / comboSpeedMultiplier));
        setupComboAnimation(3, attack3Combo, attack3ComboTimer, (int) (SLAM_TICKS / comboSpeedMultiplier));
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
        if (entity instanceof SpiderCrabEntity spiderCrab) {
            spiderCrab.setVariant(SpiderCrabVariant.byId(variant));
            spiderCrab.setInitialVariant(SpiderCrabVariant.byId(variant));
        }
    }

    public SpiderCrabVariant getVariant() {
        return SpiderCrabVariant.byId(this.getTypeVariant() & 255);
    }

    public void setVariant(SpiderCrabVariant variant) {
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

    public SpiderCrabVariant getInitialVariant() {
        return SpiderCrabVariant.byId(this.entityData.get(DATA_INITIAL_VARIANT));
    }

    public void setInitialVariant(SpiderCrabVariant variant) {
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

    private static final List<OWSedationImpact> SEDATION_IMPACTS = List.of(
            new OWSedationImpact(25, 0f, 0f, 0.9f),
            new OWSedationImpact(37, 0f, 12f, 0.35f)
    );

    @Override
    public List<OWSedationImpact> sedationImpacts() {
        return SEDATION_IMPACTS;
    }

    @Override
    protected int experienceRewardMin() {
        return 3;
    }

    @Override
    protected int experienceRewardMax() {
        return 7;
    }

    class SpiderCrabMeleeAttackGoal extends MeleeAttackGoal {

        public SpiderCrabMeleeAttackGoal() {
            super(SpiderCrabEntity.this, CHASE_SPEED_MODIFIER, true);
        }

        @Override
        public boolean canUse() {
            if (SpiderCrabEntity.this.isSedatedFleeing()) return false;
            return super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            if (SpiderCrabEntity.this.isSedatedFleeing()) return false;
            return super.canContinueToUse();
        }

        @Override
        public void start() {
            super.start();
            SpiderCrabEntity.this.setRunning(true);
        }

        @Override
        public void stop() {
            super.stop();
            SpiderCrabEntity.this.setRunning(false);
        }

        @Override
        protected boolean canPerformAttack(LivingEntity entity) {
            double reach = STRIKE_REACH;
            return this.isTimeToAttack()
                    && this.mob.distanceToSqr(entity) <= reach * reach
                    && this.mob.getSensing().hasLineOfSight(entity);
        }

        @Override
        protected void checkAndPerformAttack(LivingEntity target) {
            if (this.mob.hasEffect(OWEffects.FRACTURE.getDelegate())) return;
            if (!this.canPerformAttack(target)) return;

            if (!SpiderCrabEntity.this.isCombo()) {
                SpiderCrabEntity.this.setCombo(true, 1);
            } else if (SpiderCrabEntity.this.isPauseCombo()) {
                SpiderCrabEntity.this.playerContinueCombo = true;
            }
        }
    }
}
