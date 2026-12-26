package net.tiew.operationWild.entity.animals.terrestrial;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import net.tiew.operationWild.client.OWClientHooks;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.core.OWTags;
import net.tiew.operationWild.effect.OWEffects;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import net.tiew.operationWild.entity.breakout.OWBreakLevel;
import net.tiew.operationWild.entity.config.IOWEntity;
import net.tiew.operationWild.entity.config.IOWRideable;
import net.tiew.operationWild.entity.config.IOWTamable;
import net.tiew.operationWild.entity.config.OWEntityConfig;
import net.tiew.operationWild.entity.config.OWTargetLists;
import net.tiew.operationWild.entity.goals.NapGoal;
import net.tiew.operationWild.entity.misc.MantisCling;
import net.tiew.operationWild.entity.OWGlideProfile;
import net.tiew.operationWild.entity.goals.global.OWBreedGoal;
import net.tiew.operationWild.entity.goals.global.OWRandomLookAroundGoal;
import net.tiew.operationWild.entity.taming.OWSedationImpact;
import net.tiew.operationWild.entity.variants.PrayingMantisVariant;
import net.tiew.operationWild.item.OWItems;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.List;
import net.tiew.operationWild.entity.skin.OWSkinFx;

public class PrayingMantisEntity extends OWEntity implements IOWEntity, IOWTamable, IOWRideable {
    // ==================================================
    //              CONSTANTES PRINCIPALES
    // ==================================================

    public static final double TAMING_EXPERIENCE = 120.0;
    public static final int MAX_SOMNOLENCE = 3500;
    public static final int SOMNOLENCE_LOSS_INTERVAL = 1;
    public static final int SOMNOLENCE_LOSS_INTERVAL_ASLEEP = 3;
    public static final int FOOD_WANTED_MIN = 6;
    public static final int FOOD_WANTED_MAX = 10;
    public static final int ENTITY_COLOR = 0x7FAE58;
    public static final int DEFAULT_SKIN_INDEX = 1;
    public static final int NAP_TRANSITION_TICKS = 33;

    public static final double BASE_HEALTH = 28.0;
    public static final double BASE_DAMAGE = 9.0;
    public static final double BASE_SPEED = 0.19;

    private static final float MAX_VITAL_ENERGY = 300f;
    private static final float ROTATION_SPEED = 0.32f;
    private static final float AI_STEP_JUMP_FACTOR = 0.45f;
    private static final double CHASE_SPEED_MODIFIER = 2.4;
    private static final float DIAGONAL_RATIO = 0.7071f;
    private static final int CLING_FALL_GRACE_TICKS = 14;
    private static final double SAFE_FALL = 8.0;
    private static final float ORIENT_RATE = 0.27f;
    private static final float ORIENT_MIN_STEP = 1.5f * Mth.DEG_TO_RAD;
    private static final float ORIENT_MAX_STEP = 19f * Mth.DEG_TO_RAD;
    private static final float ORIENT_ACCELERATION = 5f * Mth.DEG_TO_RAD;
    private static final double RELIEF_AHEAD = 0.65;
    private static final double RELIEF_SIDE = 0.55;
    private static final double RELIEF_DEPTH = 0.6;
    private static final float RELIEF_SHARE = 0.7f;
    private static final float RELIEF_MAX_TILT = 26f * Mth.DEG_TO_RAD;
    private static final float RELIEF_MAX_SINK = 0.35f;
    private static final float RELIEF_RESPONSE = 0.22f;
    private static final double STRIKE_SURFACE_DEPTH = 0.5;
    private static final double STEP_MIN_RISE = 0.3;
    private static final double STEP_MAX_RISE = 1.1;
    private static final float STEP_DRAG = 0.62f;
    private static final float DROP_MAX_LIFT = 1.1f;
    private static final float ORIENT_EPSILON = 0.5f * Mth.DEG_TO_RAD;
    private static final int FLY_POSE_TICKS = 6;
    private static final float FLY_BLEND_STEP = 0.2f;
    private static final float CLING_BLEND_STEP = 0.2f;
    private static final float RUN_BLEND_STEP = 0.2f;
    public static final double WALK_MS_PER_BLOCK = 1250.0;
    public static final double RUN_MS_PER_BLOCK = 250.0;
    private static final int WALK_CYCLE_MS = 1500;
    private static final int RUN_CYCLE_MS = 750;
    private static final int[] WALK_CONTACTS_MS = {435, 1160, 1485, 715};
    private static final int[] WALK_LIFTS_MS = {850, 640, 975, 240};
    private static final int[] RUN_CONTACTS_MS = {737, 335, 350, 745};
    private static final int[] RUN_LIFTS_MS = {380, 25, 5, 390};
    private static final float[] LEG_PITCHES = {1.32f, 1.38f, 1.2f, 1.26f};
    private static final float LEG_SPREAD = 1.2f;
    private static final float LEG_REACH = 1.0f;
    private static final double GAIT_ORIGIN = 4096.0;
    private static final float MODEL_ORIGIN_Y = 1.501f;
    private static final float SEAT_HEIGHT = 5.6f / 16f;
    private static final float SEAT_DEPTH = 0.5f / 16f;
    private static final float BODY_REST_Y = 5f / 16f;
    private static final int SEDATION_WAKE_TICKS = 49;
    private static final int SIT_TRANSITION_TICKS = 27;
    private static final int IDLE_GESTURE_MIN_DELAY = 360;
    private static final int IDLE_GESTURE_MAX_DELAY = 820;
    private static final int GROOM_GESTURE_TICKS = 107;
    private static final int THREAT_GESTURE_TICKS = 80;

    private static final OWGlideProfile GLIDE_PROFILE = OWGlideProfile.DEFAULT.withoutWildGlide();

    private static final EntityDataAccessor<Integer> DATA_INITIAL_VARIANT = SynchedEntityData.defineId(PrayingMantisEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DATA_CLING_MODE = SynchedEntityData.defineId(PrayingMantisEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Quaternionf> DATA_CLING_ORIENTATION = SynchedEntityData.defineId(PrayingMantisEntity.class, EntityDataSerializers.QUATERNION);

    // ==================================================
    //             COMPTEURS ET ANIMATIONS
    // ==================================================

    public final AnimationState groomAnimationState = new AnimationState();
    public final AnimationState threatAnimationState = new AnimationState();
    public final AnimationState napInState = new AnimationState();
    public final AnimationState napOutState = new AnimationState();

    private int idleGestureCooldown = IDLE_GESTURE_MIN_DELAY;
    private int groomGestureTicks = 0;
    private int threatGestureTicks = 0;

    // ==================================================
    //                VARIABLES PROPRES
    // ==================================================

    public volatile Matrix4f boneMatrix = null;

    private final MantisCling cling = new MantisCling(this);
    private boolean clingJumpWasDown = false;
    private int clingFallGrace = 0;

    private final Quaternionf orientation = new Quaternionf();
    private final Quaternionf orientationO = new Quaternionf();
    private boolean leaning = false;
    private boolean leaningO = false;
    private float orientationYaw = 0f;
    private float orientationTurn = 0f;
    private float reliefPitch = 0f;
    private float reliefRoll = 0f;
    private float reliefSink = 0f;
    private float reliefSinkO = 0f;
    private float stepSink = 0f;
    private float stepSinkO = 0f;

    private int airborneTicks = 0;
    private float flyBlend = 0f;
    private float flyBlendO = 0f;
    private float clingBlend = 0f;
    private float clingBlendO = 0f;
    private float runBlend = 0f;
    private float runBlendO = 0f;
    private double gait = GAIT_ORIGIN;
    private double gaitO = GAIT_ORIGIN;

    // ==================================================
    //            INTELLIGENCE ARTIFICIELLE
    // ==================================================

    public PrayingMantisEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, BASE_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, BASE_SPEED)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.ATTACK_DAMAGE, BASE_DAMAGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.3D)
                .add(Attributes.JUMP_STRENGTH, 1.0D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();

        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new PrayingMantisMeleeAttackGoal());
        this.goalSelector.addGoal(5, new NapGoal(this, 1f, 800, true));
        this.goalSelector.addGoal(10, new OWBreedGoal(this, 1.0D));
        this.goalSelector.addGoal(10, new RandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(11, new OWRandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_INITIAL_VARIANT, -1);
        builder.define(DATA_CLING_MODE, MantisCling.FREE);
        builder.define(DATA_CLING_ORIENTATION, new Quaternionf());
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
        return 7.5f;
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
        return 6f;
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
        return OWTargetLists.PRAYING_MANTIS;
    }

    @Override
    public float vehicleRunSpeedMultiplier() {
        return 3.52f;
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
        return 3f;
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
        return OWItems.PRAYING_MANTIS_SADDLE.get();
    }

    @Override
    public ResourceLocation getTamingAdvancement() {
        return OWAdvancements.PRAYING_MANTIS_TAMED_ADVANCEMENT;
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
    public Matrix4f riderBoneMatrix() {
        return this.boneMatrix;
    }

    @Override
    public OWGlideProfile glideProfile() {
        return GLIDE_PROFILE;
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
        return OWEntityRegistry.PRAYING_MANTIS.get().create(serverLevel);
    }

    @Override
    public boolean isFood(ItemStack itemStack) {
        return itemStack.is(OWTags.Items.PRAYING_MANTIS_FOOD);
    }

    @Override
    public Item favoriteFoodTier2() {
        return Items.SPIDER_EYE;
    }

    @Override
    public Item favoriteFoodTier3() {
        return Items.FERMENTED_SPIDER_EYE;
    }

    @Override
    public float getScale() {
        return super.getScale() <= 0 ? 1f : super.getScale();
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        if (isNapping() || isSleeping()) return null;
        return SoundEvents.SPIDER_AMBIENT;
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.SPIDER_HURT;
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return SoundEvents.SPIDER_DEATH;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 320;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 1.25f;
    }

    @Override
    public void playStepSound(BlockPos blockPos, BlockState blockState) {
    }

    private void tickLegSteps() {
        boolean running = runBlend > 0.5f;
        boolean backward = gait < gaitO;
        double scale = running ? RUN_MS_PER_BLOCK : WALK_MS_PER_BLOCK;
        int cycle = running ? RUN_CYCLE_MS : WALK_CYCLE_MS;
        int[] contacts = running ? (backward ? RUN_LIFTS_MS : RUN_CONTACTS_MS) : backward ? WALK_LIFTS_MS : WALK_CONTACTS_MS;
        for (int leg = 0; leg < contacts.length; leg++) {
            double before = Math.floor((gaitO * scale - contacts[leg]) / cycle);
            double after = Math.floor((gait * scale - contacts[leg]) / cycle);
            if (before != after) this.playLegStep(leg, running);
        }
    }

    private void playLegStep(int leg, boolean running) {
        Vector3f normal = orientation.transform(new Vector3f(0f, 1f, 0f));
        Vector3f foot = orientation.transform(new Vector3f(leg % 2 == 0 ? LEG_SPREAD : -LEG_SPREAD, 0f, leg < 2 ? LEG_REACH : -LEG_REACH));
        double base = Math.abs(normal.y) > 0.5f ? this.getBbHeight() * 0.5 : this.getBbWidth() * 0.5;
        Vec3 under = this.getBoundingBox().getCenter().subtract(new Vec3(normal).scale(base + 0.3));
        Vec3 at = under.add(foot.x, foot.y, foot.z);
        BlockPos pos = BlockPos.containing(at);
        BlockState blockState = this.level().getBlockState(pos);
        if (blockState.isAir()) {
            pos = BlockPos.containing(under);
            blockState = this.level().getBlockState(pos);
            if (blockState.isAir()) return;
        }
        SoundType soundtype = blockState.getSoundType(this.level(), pos, this);
        this.level().playLocalSound(at.x, at.y, at.z, soundtype.getStepSound(), this.getSoundSource(),
                soundtype.getVolume() * (running ? 0.26F : 0.2F), soundtype.getPitch() * (LEG_PITCHES[leg] + this.random.nextFloat() * 0.08f), false);
    }

    // ==================================================
    //             CORPS DU FONCTIONNEMENT
    // ==================================================

    @Override
    public void tick() {
        super.tick();

        // ------------ FONCTIONNEMENT GLOBAL ------------

        boolean scythes = this.getComboAttack() == 3;
        createCombo(scythes ? OWAttacksConstants.PrayingMantis.SCYTHES_TIME_MAX : OWAttacksConstants.PrayingMantis.COMBO_TIME_MAX,
                comboHitTick(),
                scythes ? SoundEvents.PLAYER_ATTACK_KNOCKBACK : SoundEvents.PLAYER_ATTACK_SWEEP,
                OWAttacksConstants.PrayingMantis.COMBO_WIDTH, OWAttacksConstants.PrayingMantis.COMBO_HEIGHT,
                OWAttacksConstants.PrayingMantis.COMBO_REACH, this.getComboAttack() == 2 && !this.isClinging(),
                scythes ? OWAttacksConstants.PrayingMantis.SCYTHES_KNOCKBACK : OWAttacksConstants.PrayingMantis.COMBO_KNOCKBACK);

        if (isPauseCombo() && scythes) {
            resetCombo(0);
            actualAttackNumber = 0;
        }
        setTamingPercentage(this.foodGiven, this.foodWanted);

        if (this.level().isClientSide()) setupAnimationState();
        if (this.isInResurrection()) this.setSleeping(true);

        // ------------ FONCTIONNEMENT PROPRE ------------

        if (this.level().isClientSide()) tickClingClient();
        else tickClingServer();
    }

    private int comboHitTick() {
        return switch (this.getComboAttack()) {
            case 2 -> OWAttacksConstants.PrayingMantis.COMBO_HIT_TICK_2;
            case 3 -> OWAttacksConstants.PrayingMantis.SCYTHES_HIT_TICK;
            default -> OWAttacksConstants.PrayingMantis.COMBO_HIT_TICK_1;
        };
    }

    @Override
    public int comboCardMaxTimer() {
        return comboHitTick() + getComboPauseDelay();
    }

    @Override
    public void applyComboModification(int timeToHit) {
        super.applyComboModification(timeToHit);
        if (attackTimer != timeToHit || !(this.level() instanceof ServerLevel level)) return;

        boolean clinging = this.isClinging();
        Vec3 forward = clinging ? this.surfaceAxis(0f, 0f, 1f) : Vec3.directionFromRotation(0f, this.getYRot());
        Vec3 up = clinging ? this.surfaceAxis(0f, 1f, 0f) : new Vec3(0, 1, 0);
        Vec3 foot = (clinging ? this.surfaceContact() : this.position()).add(forward.scale(1.4 * this.getScale()));
        Vec3 low = foot.add(up.scale(0.15));
        Vec3 middle = foot.add(up.scale(0.4));
        Vec3 high = foot.add(up.scale(0.6));

        if (this.getComboAttack() == 3) {
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.POOF), low.x, low.y, low.z, 10, 0.5, 0.05, 0.5, 0.04);
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, high.x, high.y, high.z, 1, 0.0, 0.0, 0.0, 0.0);
            level.playSound(null, foot.x, foot.y, foot.z, SoundEvents.GENERIC_SMALL_FALL, SoundSource.HOSTILE, 1.0f, 0.8f);
        } else {
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.CRIT), middle.x, middle.y, middle.z, 6, 0.3, 0.15, 0.3, 0.25);
        }
    }

    @Override
    public float getRiddenSpeedVehicle(Player player) {
        float speed = super.getRiddenSpeedVehicle(player);
        return player.xxa != 0 && player.zza != 0 ? speed * DIAGONAL_RATIO : speed;
    }

    @Override
    protected boolean canStrafeRidden() {
        return true;
    }

    @Override
    public boolean ridesEvenlyAllWays() {
        return true;
    }

    @Override
    protected float riddenReverseSpeed() {
        return this.clingSpeed(this.isRunning());
    }

    @Override
    protected float riddenStrafeSpeed(Player player) {
        float speed = this.clingSpeed(this.isRunning());
        return player.zza != 0 ? speed * DIAGONAL_RATIO : speed;
    }

    private float riddenRunSpeed() {
        return this.getSpeed() * (vehicleRunSpeedMultiplier() / 1.75f);
    }

    private float riddenWalkSpeed() {
        return (this.getSpeed() / 3) * (vehicleWalkSpeedMultiplier() / 2);
    }

    @Override
    protected float getJumpPower() {
        if (this.getControllingPassenger() != null) return super.getJumpPower();
        return super.getJumpPower() * AI_STEP_JUMP_FACTOR;
    }

    // ------------ ESCALADE, BOND ET PLANÉ ------------

    @Override
    public void tickRidden(Player player, Vec3 travelVector) {
        super.tickRidden(player, travelVector);
        if (!this.isLocalPilot()) return;
        boolean jumpDown = OWClientHooks.isJumpKeyDown();
        cling.tick(new MantisCling.Input(Math.signum(player.zza), Math.signum(player.xxa), player.getYRot(), player.getXRot(),
                jumpDown && !clingJumpWasDown, this.isRunning()));
        clingJumpWasDown = jumpDown;
    }

    private boolean isLocalPilot() {
        return this.level().isClientSide() && this.isControlledByLocalInstance() && this.getControllingPassenger() instanceof Player;
    }

    public MantisCling cling() { return cling; }

    public boolean canCling(int mode) {
        return this.isAlive() && !(MantisCling.isSurfaced(mode) ? this.isUnderWater() : this.isInWater()) && !this.isInLava() && !this.isSitting() && !this.isKnockedOut()
                && !this.isSleeping() && !this.isNapping() && !this.isSliding() && !this.isSlideMotionActive()
                && !(MantisCling.isSurfaced(mode) && this.isAttackLocked());
    }

    public float clingSpeed(boolean running) {
        return running ? this.riddenRunSpeed() : this.riddenWalkSpeed();
    }

    public void carryClingSpeed(float speed) {
        this.carryRiddenSpeed(speed);
    }

    public void faceBodyYaw(float yaw) {
        this.setYRot(yaw);
        this.yBodyRot = yaw;
        this.yHeadRot = yaw;
    }

    public void publishCling(int mode, Quaternionf orientation, int event) {
        if (this.level().isClientSide()) OWClientHooks.sendMantisCling(mode, new Quaternionf(orientation), event);
        else this.receiveCling(mode, orientation, event);
    }

    public void receiveCling(int mode, Quaternionf orientation, int event) {
        int safeMode = Mth.clamp(mode, MantisCling.FREE, MantisCling.GLIDE);
        if (!orientation.isFinite() || orientation.lengthSquared() < 1.0E-4f) return;
        this.entityData.set(DATA_CLING_MODE, safeMode);
        this.entityData.set(DATA_CLING_ORIENTATION, new Quaternionf(orientation).normalize());
        if (safeMode != MantisCling.FREE) this.refreshFallGrace();
        if (event > MantisCling.EVENT_NONE && event <= MantisCling.EVENT_LAND) this.playClingEvent(event);
    }

    private void refreshFallGrace() {
        this.fallDistance = 0f;
        clingFallGrace = CLING_FALL_GRACE_TICKS;
    }

    private void playClingEvent(int event) {
        Direction surface = this.surfaceDirection();
        Vec3 into = new Vec3(surface.getStepX(), surface.getStepY(), surface.getStepZ());
        Vec3 center = this.getBoundingBox().getCenter();
        double reach = (surface.getAxis() == Direction.Axis.Y ? this.getBbHeight() : this.getBbWidth()) * 0.5;
        BlockState state = this.level().getBlockState(BlockPos.containing(center.add(into.scale(reach + 0.3))));
        SoundType sound = state.getSoundType();
        switch (event) {
            case MantisCling.EVENT_GRIP -> {
                if (!state.isAir()) this.playSound(sound.getHitSound(), sound.getVolume() * 0.8f, sound.getPitch() * 1.2f);
            }
            case MantisCling.EVENT_LAND -> {
                if (!state.isAir()) this.playSound(sound.getFallSound(), sound.getVolume() * 0.8f, sound.getPitch());
            }
            case MantisCling.EVENT_LEAP -> this.playSound(SoundEvents.ENDER_DRAGON_FLAP, 0.45f, 1.7f + this.random.nextFloat() * 0.15f);
            default -> {
            }
        }
        if (state.isAir() || !(this.level() instanceof ServerLevel server)) return;
        Vec3 at = center.add(into.scale(reach));
        server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), at.x, at.y, at.z, 6, 0.3, 0.25, 0.3, 0.1);
    }

    private void tickClingServer() {
        if (clingFallGrace > 0) clingFallGrace--;
        int mode = this.entityData.get(DATA_CLING_MODE);
        if (mode == MantisCling.FREE) return;
        if (!(this.getControllingPassenger() instanceof Player) && !this.isNoAi()) {
            this.entityData.set(DATA_CLING_MODE, MantisCling.FREE);
            return;
        }
        this.refreshFallGrace();
    }

    public int clingMode() { return this.isLocalPilot() ? cling.mode() : this.entityData.get(DATA_CLING_MODE); }

    public boolean isClinging() { return MantisCling.isSurfaced(this.clingMode()); }

    private Direction surfaceDirection() {
        if (!this.isClinging()) return Direction.DOWN;
        Vector3f normal = this.targetOrientation().transform(new Vector3f(0f, 1f, 0f));
        return Direction.getNearest(-normal.x, -normal.y, -normal.z);
    }

    private Quaternionf targetOrientation() {
        return this.isLocalPilot() ? cling.orientation() : new Quaternionf(this.entityData.get(DATA_CLING_ORIENTATION));
    }

    @Override
    protected boolean ownsRiddenMotion() {
        return this.isLocalPilot() && cling.ownsMotion();
    }

    @Override
    protected void afterRiddenTick(Player player, float yawOBefore, float yawBefore, float bodyBefore) {
        int mode = this.clingMode();
        if (mode == MantisCling.FREE || mode == MantisCling.GLIDE) return;
        this.yRotO = yawOBefore;
        this.setYRot(yawBefore);
        this.yBodyRot = this.level().isClientSide() ? bodyBefore : yawBefore;
        this.yHeadRot = this.yBodyRot;
    }

    @Override
    public boolean canGlideNow() {
        return super.canGlideNow() && !this.isClinging() && (!this.isLocalPilot() || !this.onGround() && cling.allowsGlide());
    }

    @Override
    protected AABB strikeBox(double width, double height, double reach) {
        if (!this.isClinging()) return super.strikeBox(width, height, reach);
        Vec3 up = this.surfaceAxis(0f, 1f, 0f);
        Vec3 foot = this.surfaceContact().add(this.surfaceAxis(0f, 0f, 1f).scale(reach));
        double half = width / 2;
        return new AABB(foot.subtract(up.scale(STRIKE_SURFACE_DEPTH)), foot.add(up.scale(height + STRIKE_SURFACE_DEPTH)))
                .inflate(half * (1 - Math.abs(up.x)), half * (1 - Math.abs(up.y)), half * (1 - Math.abs(up.z)));
    }

    private Vec3 surfaceAxis(float x, float y, float z) {
        return new Vec3(this.targetOrientation().transform(new Vector3f(x, y, z)));
    }

    private Vec3 surfaceContact() {
        Vec3 up = this.surfaceAxis(0f, 1f, 0f);
        double base = Math.abs(up.y) > 0.5 ? this.getBbHeight() * 0.5 : this.getBbWidth() * 0.5;
        return this.getBoundingBox().getCenter().subtract(up.scale(base));
    }

    @Override
    public float maxUpStep() {
        return this.isClinging() ? 0f : super.maxUpStep();
    }

    @Override
    public boolean onClimbable() {
        return this.clingMode() == MantisCling.FREE && super.onClimbable();
    }

    @Override
    protected boolean absorbsFallDamage() {
        return clingFallGrace > 0 || this.clingMode() != MantisCling.FREE;
    }

    @Override
    protected int calculateFallDamage(float distance, float multiplier) {
        return super.calculateFallDamage(distance - (float) SAFE_FALL, multiplier);
    }

    @Override
    public void calculateEntityAnimation(boolean includeHeight) {
        super.calculateEntityAnimation(includeHeight || this.isClinging());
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
    public int arenaTerrainMask() {
        return net.tiew.operationWild.core.OWArena.Terrain.TERRESTRIAL.bit();
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        if (entity instanceof PrayingMantisEntity other && !other.isTame() && !this.isTame()) return true;
        return super.isAlliedTo(entity);
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction function) {
        if (!this.hasPassenger(passenger) || this.touchingUnloadedChunk()) return;

        Matrix4f bones = this.level().isClientSide() ? this.boneMatrix : null;
        Vector3f feet = bones != null
                ? bones.transformPosition(new Vector3f(0f, SEAT_HEIGHT, SEAT_DEPTH))
                : new Vector3f(0f, BODY_REST_Y + SEAT_HEIGHT, SEAT_DEPTH);
        float scale = this.modelRenderScale();
        Vector3f seat = new Vector3f(feet.x, MODEL_ORIGIN_Y - feet.y, -feet.z).mul(scale);

        passenger.fallDistance = 0f;
        Quaternionf lean = this.worldOrientation(seatPartialTick);
        if (lean == null) {
            yawRotation(this.yBodyRot).transform(seat);
            function.accept(passenger, this.getX() + seat.x, this.getY() + seat.y + this.stepSink(seatPartialTick), this.getZ() + seat.z);
        } else {
            float eye = passenger.getEyeHeight();
            Vec3 origin = this.surfaceOrigin(lean, seatPartialTick);
            lean.transform(seat);
            Vector3f head = lean.transform(new Vector3f(0f, eye, 0f));
            function.accept(passenger, this.getX() + origin.x + seat.x + head.x,
                    this.getY() + origin.y + seat.y + head.y - eye, this.getZ() + origin.z + seat.z + head.z);
        }
        if (passenger instanceof LivingEntity living) living.yBodyRot = this.yBodyRot;
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity passenger) {
        if (!this.isClinging()) return super.getDismountLocationForPassenger(passenger);
        super.getDismountLocationForPassenger(passenger);
        AABB box = this.getBoundingBox();
        double top = box.maxY - passenger.getBbHeight() - 0.02;
        AABB hanging = passenger.getDimensions(passenger.getPose()).makeBoundingBox(this.getX(), top, this.getZ());
        return new Vec3(this.getX(), this.level().noBlockCollision(passenger, hanging) ? top : box.minY, this.getZ());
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

            this.setVariant(PrayingMantisVariant.DEFAULT);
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

        boolean napPose = this.isNapping() || (this.isSleeping() && !this.hasSedationAnimations());
        createTransitionAnimation("prayingMantisNapIn", napInState, napPose, NAP_TRANSITION_TICKS);
        createTransitionAnimation("prayingMantisNapOut", napOutState, !napPose, NAP_TRANSITION_TICKS);

        handleIdleGestures();
        setupComboAnimations();
    }

    private void handleIdleGestures() {
        if (groomGestureTicks > 0 && --groomGestureTicks <= 0) this.groomAnimationState.stop();
        if (threatGestureTicks > 0 && --threatGestureTicks <= 0) this.threatAnimationState.stop();
        if (!canPlayIdleGesture()) {
            stopIdleGestures();
            return;
        }
        if (groomGestureTicks > 0 || threatGestureTicks > 0 || --idleGestureCooldown > 0) return;

        idleGestureCooldown = IDLE_GESTURE_MIN_DELAY + this.random.nextInt(IDLE_GESTURE_MAX_DELAY - IDLE_GESTURE_MIN_DELAY);
        if (this.random.nextInt(3) == 0) {
            this.threatAnimationState.start(this.tickCount);
            threatGestureTicks = THREAT_GESTURE_TICKS;
            this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.SPIDER_AMBIENT, SoundSource.NEUTRAL,
                    0.8f, 0.7f + this.random.nextFloat() * 0.08f, false);
        } else {
            this.groomAnimationState.start(this.tickCount);
            groomGestureTicks = GROOM_GESTURE_TICKS;
        }
    }

    private void tickClingClient() {
        tickOrientation();
        tickStepSink();

        flyBlendO = flyBlend;
        clingBlendO = clingBlend;
        runBlendO = runBlend;
        int mode = this.clingMode();
        airborneTicks = this.onGround() || this.isInWater() || MantisCling.isSurfaced(mode) ? 0 : airborneTicks + 1;
        boolean resting = this.isSitting() || this.isKnockedOut() || this.isSleeping() || this.isNapping();
        boolean flying = !resting && !this.isInWater() && !this.onGround()
                && (mode == MantisCling.LEAP || mode == MantisCling.GLIDE || this.isGliding() || airborneTicks >= FLY_POSE_TICKS);
        flyBlend = Mth.approach(flyBlend, flying ? 1f : 0f, FLY_BLEND_STEP);
        clingBlend = Mth.approach(clingBlend, MantisCling.isSurfaced(mode) ? 1f : 0f, CLING_BLEND_STEP);
        runBlend = Mth.approach(runBlend, this.isRunning() || this.getState() == 2 ? 1f : 0f, RUN_BLEND_STEP);

        tickGait();
    }

    private void tickStepSink() {
        stepSinkO = stepSink;
        stepSink *= STEP_DRAG;
        double rise = this.getY() - this.yo;
        double shift = Math.max(Math.abs(this.getX() - this.xo), Math.abs(this.getZ() - this.zo));
        if (this.onGround() && !this.isClinging() && rise > STEP_MIN_RISE && rise < STEP_MAX_RISE && shift < 1.0) stepSink -= (float) rise * STEP_DRAG;
        if (cling.isDescending() && rise < -STEP_MIN_RISE && shift < 1.0) stepSink = Math.min(DROP_MAX_LIFT, stepSink - (float) rise * STEP_DRAG);
        if (Math.abs(stepSink) < 0.01f) stepSink = 0f;
    }

    private float stepSink(float partialTick) { return Mth.lerp(partialTick, stepSinkO, stepSink); }

    private void tickGait() {
        gaitO = gait;
        Vector3f ahead = orientation.transform(new Vector3f(0f, 0f, 1f));
        Vector3f up = orientation.transform(new Vector3f(0f, 1f, 0f));
        Vec3 moved = new Vec3(this.getX() - this.xo, this.getY() - this.yo, this.getZ() - this.zo);
        Vec3 normal = new Vec3(up);
        Vec3 along = moved.subtract(normal.scale(moved.dot(normal)));
        double distance = Math.min(1.0, along.length());
        if (distance < 1.0E-4) return;
        gait += along.dot(new Vec3(ahead)) < -0.3 * distance ? -distance : distance;

        if (flyBlend > 0.5f || this.isInWater() || airborneTicks > 1) return;
        tickLegSteps();
    }

    private void tickOrientation() {
        orientationO.set(orientation);
        leaningO = leaning;
        Quaternionf upright = yawRotation(this.yBodyRot);
        reliefSinkO = reliefSink;
        if (this.isClinging()) {
            Quaternionf target = this.targetOrientation();
            this.tickRelief(target);
            approach(orientation, target.rotateX(reliefPitch).rotateZ(-reliefRoll));
            leaning = true;
        } else if (leaning) {
            Quaternionf residual = new Quaternionf(orientation).mul(yawRotation(orientationYaw).invert());
            leaning = approach(residual, new Quaternionf()) > ORIENT_EPSILON;
            orientation.set(leaning ? residual.mul(upright) : upright);
            settleRelief(0f, 0f, 0f);
        } else {
            orientation.set(upright);
            orientationTurn = 0f;
            reliefPitch = reliefRoll = reliefSink = 0f;
        }
        orientationYaw = this.yBodyRot;
    }

    private void tickRelief(Quaternionf target) {
        if (this.clingMode() != MantisCling.CLING) {
            settleRelief(0f, 0f, 0f);
            return;
        }
        Vec3 normal = new Vec3(target.transform(new Vector3f(0f, 1f, 0f)));
        Vec3 ahead = new Vec3(target.transform(new Vector3f(0f, 0f, 1f))).scale(RELIEF_AHEAD);
        Vec3 side = new Vec3(target.transform(new Vector3f(1f, 0f, 0f))).scale(RELIEF_SIDE);
        double frontLeft = reliefDepth(ahead.add(side), normal);
        double frontRight = reliefDepth(ahead.subtract(side), normal);
        double backLeft = reliefDepth(side.subtract(ahead), normal);
        double backRight = reliefDepth(side.add(ahead).reverse(), normal);
        double middle = reliefDepth(Vec3.ZERO, normal);

        float pitch = (float) Math.atan((frontLeft + frontRight - backLeft - backRight) / (4 * RELIEF_AHEAD));
        float roll = (float) Math.atan((frontLeft + backLeft - frontRight - backRight) / (4 * RELIEF_SIDE));
        double sink = (frontLeft + frontRight + backLeft + backRight + middle) / 5;
        settleRelief(Mth.clamp(pitch * RELIEF_SHARE, -RELIEF_MAX_TILT, RELIEF_MAX_TILT),
                Mth.clamp(roll * RELIEF_SHARE, -RELIEF_MAX_TILT, RELIEF_MAX_TILT),
                (float) Mth.clamp(sink * RELIEF_SHARE, 0, RELIEF_MAX_SINK));
    }

    private void settleRelief(float pitch, float roll, float sink) {
        reliefPitch += (pitch - reliefPitch) * RELIEF_RESPONSE;
        reliefRoll += (roll - reliefRoll) * RELIEF_RESPONSE;
        reliefSink += (sink - reliefSink) * RELIEF_RESPONSE;
    }

    private double reliefDepth(Vec3 offset, Vec3 normal) {
        double base = Math.abs(normal.y) > 0.5 ? this.getBbHeight() * 0.5 : this.getBbWidth() * 0.5;
        Vec3 from = this.getBoundingBox().getCenter().add(offset);
        Vec3 to = from.subtract(normal.scale(base + RELIEF_DEPTH));
        BlockHitResult hit = this.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (hit.getType() == HitResult.Type.MISS) return RELIEF_DEPTH;
        return Math.max(-RELIEF_DEPTH, hit.getLocation().distanceTo(from) - base);
    }

    private float approach(Quaternionf from, Quaternionf to) {
        float angle = 2f * (float) Math.acos(Mth.clamp(Math.abs(from.dot(to)), 0f, 1f));
        if (angle <= ORIENT_EPSILON) {
            from.set(to);
            orientationTurn = 0f;
            return 0f;
        }
        float step = Mth.clamp(Math.min(angle * ORIENT_RATE, orientationTurn + ORIENT_ACCELERATION), ORIENT_MIN_STEP, ORIENT_MAX_STEP);
        orientationTurn = step;
        from.slerp(to, Math.min(1f, step / angle)).normalize();
        return Math.max(0f, angle - step);
    }

    private static Quaternionf yawRotation(float yaw) {
        return new Quaternionf().rotationY(-yaw * Mth.DEG_TO_RAD);
    }

    @Nullable
    private Quaternionf worldOrientation(float partialTick) {
        if (!this.level().isClientSide()) return this.isClinging() ? this.targetOrientation() : null;
        if (!leaning && !leaningO) return null;
        return new Quaternionf(orientationO).slerp(orientation, partialTick);
    }

    private Vec3 surfaceOrigin(Quaternionf orientation, float partialTick) {
        Vector3f normal = orientation.transform(new Vector3f(0f, 1f, 0f));
        float halfHeight = this.getBbHeight() * 0.5f;
        float flat = Mth.sqrt(normal.x * normal.x + normal.z * normal.z);
        float reach = this.getBbWidth() * 0.5f * flat + halfHeight * Math.abs(normal.y) + Mth.lerp(partialTick, reliefSinkO, reliefSink);
        return new Vec3(-normal.x * reach, halfHeight - normal.y * reach + this.stepSink(partialTick), -normal.z * reach);
    }

    @Override
    public @Nullable Quaternionf riderSurfaceRotation(float partialTick) {
        Quaternionf world = this.worldOrientation(partialTick);
        if (world == null) return null;
        return world.mul(yawRotation(Mth.rotLerp(partialTick, this.yBodyRotO, this.yBodyRot)).invert());
    }

    public Vec3 surfaceOffset(float partialTick) {
        Quaternionf world = this.worldOrientation(partialTick);
        return world == null ? new Vec3(0, this.stepSink(partialTick), 0) : this.surfaceOrigin(world, partialTick);
    }

    public float flyBlend(float partialTick) { return Mth.lerp(partialTick, flyBlendO, flyBlend); }

    public float clingBlend(float partialTick) { return Mth.lerp(partialTick, clingBlendO, clingBlend); }

    public float runBlend(float partialTick) { return Mth.lerp(partialTick, runBlendO, runBlend); }

    public double gait(float partialTick) { return Mth.lerp(partialTick, gaitO, gait); }

    private void stopIdleGestures() {
        if (groomGestureTicks > 0) {
            groomGestureTicks = 0;
            this.groomAnimationState.stop();
        }
        if (threatGestureTicks > 0) {
            threatGestureTicks = 0;
            this.threatAnimationState.stop();
        }
    }

    public boolean canPlayIdleGesture() {
        return this.getTarget() == null && !this.isNapping() && !this.isSleeping() && !this.isSitting() && !this.isMoving()
                && !this.isInWater() && !this.isCombo() && !isKnockedOut() && !this.isVehicle();
    }

    private void setupComboAnimations() {
        setupComboAnimation(1, attack1Combo, attack1ComboTimer, (int) (19 / comboSpeedMultiplier));
        setupComboAnimation(2, attack2Combo, attack2ComboTimer, (int) (19 / comboSpeedMultiplier));
        setupComboAnimation(3, attack3Combo, attack3ComboTimer, (int) (30 / comboSpeedMultiplier));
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
        if (entity instanceof PrayingMantisEntity prayingMantis) {
            prayingMantis.setVariant(PrayingMantisVariant.byId(variant));
            prayingMantis.setInitialVariant(PrayingMantisVariant.byId(variant));
        }
    }

    public PrayingMantisVariant getVariant() {
        return PrayingMantisVariant.byId(this.getTypeVariant() & 255);
    }

    public void setVariant(PrayingMantisVariant variant) {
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

    public PrayingMantisVariant getInitialVariant() {
        return PrayingMantisVariant.byId(this.entityData.get(DATA_INITIAL_VARIANT));
    }

    public void setInitialVariant(PrayingMantisVariant variant) {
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
            new OWSedationImpact(12, 0f, 0f, 0.7f),
            new OWSedationImpact(20, 0f, 10f, 0.4f)
    );

    @Override
    public List<OWSedationImpact> sedationImpacts() {
        return SEDATION_IMPACTS;
    }

    @Override
    protected int experienceRewardMin() {
        return 2;
    }

    @Override
    protected int experienceRewardMax() {
        return 5;
    }

    class PrayingMantisMeleeAttackGoal extends MeleeAttackGoal {

        public PrayingMantisMeleeAttackGoal() {
            super(PrayingMantisEntity.this, CHASE_SPEED_MODIFIER, true);
        }

        @Override
        public boolean canUse() {
            if (PrayingMantisEntity.this.isSedatedFleeing()) return false;
            return super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            if (PrayingMantisEntity.this.isSedatedFleeing()) return false;
            return super.canContinueToUse();
        }

        @Override
        public void start() {
            super.start();
            PrayingMantisEntity.this.setRunning(true);
        }

        @Override
        public void stop() {
            super.stop();
            PrayingMantisEntity.this.setRunning(false);
        }

        @Override
        protected boolean canPerformAttack(LivingEntity entity) {
            double reach = 2.6;
            return this.isTimeToAttack()
                    && this.mob.distanceToSqr(entity) <= reach * reach
                    && this.mob.getSensing().hasLineOfSight(entity);
        }

        @Override
        protected void checkAndPerformAttack(LivingEntity target) {
            if (this.mob.hasEffect(OWEffects.FRACTURE.getDelegate())) return;
            if (!this.canPerformAttack(target)) return;

            if (!PrayingMantisEntity.this.isCombo()) {
                PrayingMantisEntity.this.setCombo(true, 1);
            } else if (PrayingMantisEntity.this.isPauseCombo()) {
                PrayingMantisEntity.this.playerContinueCombo = true;
            }
        }
    }

    @Override
    public boolean checkSpawnRules(net.minecraft.world.level.LevelAccessor level, MobSpawnType spawnType) {
        return true;
    }
}
