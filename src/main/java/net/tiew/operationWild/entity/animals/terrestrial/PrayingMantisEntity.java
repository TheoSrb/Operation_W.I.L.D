package net.tiew.operationWild.entity.animals.terrestrial;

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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.core.OWTags;
import net.tiew.operationWild.effect.OWEffects;
import net.tiew.operationWild.entity.OWClimberEntity;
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
import org.joml.Vector3f;

import java.util.List;
import net.tiew.operationWild.entity.skin.OWSkinFx;

public class PrayingMantisEntity extends OWClimberEntity implements IOWEntity, IOWTamable, IOWRideable {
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
    private static final double SAFE_FALL = 8.0;
    private static final int FLY_POSE_TICKS = 6;
    private static final float FLY_BLEND_STEP = 0.2f;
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

    private float flyBlend = 0f;
    private float flyBlendO = 0f;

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
        builder.define(DATA_INITIAL_VARIANT, PrayingMantisVariant.DEFAULT.getId());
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

    @Override
    protected void tickLegSteps() {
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
    protected float getJumpPower() {
        if (this.getControllingPassenger() != null) return super.getJumpPower();
        return super.getJumpPower() * AI_STEP_JUMP_FACTOR;
    }

    // ------------ ESCALADE, BOND ET PLANÉ ------------

    @Override
    protected void playLeapSound() {
        this.playSound(SoundEvents.ENDER_DRAGON_FLAP, 0.45f, 1.7f + this.random.nextFloat() * 0.15f);
    }

    @Override
    public boolean canGlideNow() {
        return super.canGlideNow() && !this.isClinging() && (!this.isLocalPilot() || !this.onGround() && cling.allowsGlide());
    }

    @Override
    protected int calculateFallDamage(float distance, float multiplier) {
        return super.calculateFallDamage(distance - (float) SAFE_FALL, multiplier);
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
    protected Vector3f seatFeet(Entity passenger) {
        Matrix4f bones = this.level().isClientSide() ? this.boneMatrix : null;
        return bones != null
                ? bones.transformPosition(new Vector3f(0f, SEAT_HEIGHT, SEAT_DEPTH))
                : new Vector3f(0f, BODY_REST_Y + SEAT_HEIGHT, SEAT_DEPTH);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().isEmpty();
    }

    private PrayingMantisVariant choosePrayingMantisVariant() {
        int roll = this.random.nextInt(100);
        if (roll < 10) return PrayingMantisVariant.PINK;
        if (roll < 40) return PrayingMantisVariant.BROWN;
        return PrayingMantisVariant.DEFAULT;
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

            this.setVariant(choosePrayingMantisVariant());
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

    @Override
    protected void tickAirPose(int mode) {
        flyBlendO = flyBlend;
        boolean resting = this.isSitting() || this.isKnockedOut() || this.isSleeping() || this.isNapping();
        boolean flying = !resting && !this.isInWater() && !this.onGround()
                && (mode == MantisCling.LEAP || mode == MantisCling.GLIDE || this.isGliding() || airborneTicks >= FLY_POSE_TICKS);
        flyBlend = Mth.approach(flyBlend, flying ? 1f : 0f, FLY_BLEND_STEP);
    }

    @Override
    protected boolean hasLegsInAir() {
        return flyBlend > 0.5f;
    }

    public float flyBlend(float partialTick) { return Mth.lerp(partialTick, flyBlendO, flyBlend); }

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
