package net.tiew.operationWild.entity.animals.terrestrial;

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
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.core.OWTags;
import net.tiew.operationWild.effect.OWEffects;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.OWSaddleShield;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import net.tiew.operationWild.entity.breakout.OWBreakLevel;
import net.tiew.operationWild.entity.config.IOWEntity;
import net.tiew.operationWild.entity.config.IOWRideable;
import net.tiew.operationWild.entity.config.IOWTamable;
import net.tiew.operationWild.entity.config.OWEntityConfig;
import net.tiew.operationWild.entity.goals.NapGoal;
import net.tiew.operationWild.entity.goals.global.OWRandomLookAroundGoal;
import net.tiew.operationWild.entity.skin.OWSkinFx;
import net.tiew.operationWild.entity.taming.OWSedationImpact;
import net.tiew.operationWild.entity.variants.BuffaloVariant;
import net.tiew.operationWild.item.OWItems;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.List;

public class BuffaloEntity extends OWEntity implements IOWEntity, IOWTamable, IOWRideable {
    // ==================================================
    //              CONSTANTES PRINCIPALES
    // ==================================================

    public static final double TAMING_EXPERIENCE = 200.0;
    public static final int MAX_SOMNOLENCE = 6000;
    public static final int SOMNOLENCE_LOSS_INTERVAL = 2;
    public static final int SOMNOLENCE_LOSS_INTERVAL_ASLEEP = 3;
    public static final int FOOD_WANTED_MIN = 9;
    public static final int FOOD_WANTED_MAX = 14;
    public static final int ENTITY_COLOR = 0x4B4044;
    public static final int DEFAULT_SKIN_INDEX = 1;
    public static final int NAP_IN_TICKS = 31;
    public static final int NAP_OUT_TICKS = 29;

    public static final double BASE_HEALTH = 50.0;
    public static final double BASE_DAMAGE = 8.0;
    public static final double BASE_SPEED = 0.16;

    public static final double WALK_MS_PER_BLOCK = 1650.0;
    public static final double RUN_MS_PER_BLOCK = 160.0;

    private static final float MAX_VITAL_ENERGY = 500f;
    private static final float ROTATION_SPEED = 0.12f;
    private static final float AI_STEP_JUMP_FACTOR = 0.5f;
    private static final double CHASE_SPEED_MODIFIER = 6.2;
    private static final double STRIKE_REACH = 3.4;
    private static final float RUN_BLEND_STEP = 0.2f;
    private static final int WALK_CYCLE_MS = 1667;
    private static final int RUN_CYCLE_MS = 750;
    private static final int[] WALK_CONTACTS_MS = {354, 458, 1139, 1319};
    private static final int[] RUN_CONTACTS_MS = {59, 156, 494, 560};
    private static final float MODEL_ORIGIN_Y = 1.501f;
    private static final int SEATS = 2;
    private static final Vector3f[] RIDER_FEET_IN_BODY = {new Vector3f(0f, -5f / 16f, -7f / 16f), new Vector3f(0f, -2f / 16f, 7f / 16f)};
    private static final Vector3f[] REST_RIDER_FEET_MODEL = {new Vector3f(0f, -1f / 16f, -6f / 16f), new Vector3f(0f, 2f / 16f, 8f / 16f)};
    private static final List<OWSaddleShield> SADDLE_SHIELDS = List.of(
            OWSaddleShield.modelPanel("body", 0f, 4f, 1f, 0f, 0f, 0f, 10.75f, -7f, -14f, 1f, 12f, 22f),
            OWSaddleShield.modelPanel("body", 0f, 4f, 1f, 0f, 0f, 0f, -11.75f, -7f, -14f, 1f, 12f, 22f));
    private static final double SWIM_DEPTH_RATIO = 0.67;
    private static final double SWIM_BUOYANCY = 0.35;
    private static final double SWIM_MAX_RISE = 0.16;
    private static final double CULLING_MARGIN = 2.0;
    private static final int SEDATION_WAKE_TICKS = 52;
    private static final int SIT_TRANSITION_TICKS = 31;
    private static final int IDLE_GESTURE_MIN_DELAY = 400;
    private static final int IDLE_GESTURE_MAX_DELAY = 900;
    private static final int IDLE_GESTURE_TICKS = 110;
    private static final int BELLOW_GESTURE_TICKS = 61;
    private static final int BELLOW_SOUND_TICK = 16;

    private static final EntityDataAccessor<Integer> DATA_INITIAL_VARIANT = SynchedEntityData.defineId(BuffaloEntity.class, EntityDataSerializers.INT);

    // ==================================================
    //             COMPTEURS ET ANIMATIONS
    // ==================================================

    public final AnimationState idleGestureAnimationState = new AnimationState();
    public final AnimationState bellowAnimationState = new AnimationState();
    public final AnimationState napInState = new AnimationState();
    public final AnimationState napOutState = new AnimationState();

    private int idleGestureCooldown = IDLE_GESTURE_MIN_DELAY;
    private int idleGestureTicks = 0;
    private int bellowGestureTicks = 0;

    // ==================================================
    //                VARIABLES PROPRES
    // ==================================================

    public volatile Matrix4f boneMatrix = null;

    private float runBlend = 0f;
    private float runBlendO = 0f;
    private double gait = 0.0;
    private double gaitO = 0.0;

    // ==================================================
    //            INTELLIGENCE ARTIFICIELLE
    // ==================================================

    public BuffaloEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, BASE_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, BASE_SPEED)
                .add(Attributes.FOLLOW_RANGE, 28.0D)
                .add(Attributes.ATTACK_DAMAGE, BASE_DAMAGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8D)
                .add(Attributes.JUMP_STRENGTH, 0.8D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 0.5D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();

        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new BuffaloMeleeAttackGoal());
        this.goalSelector.addGoal(5, new NapGoal(this, 1f, 800, true));
        this.goalSelector.addGoal(10, new RandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(11, new OWRandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_INITIAL_VARIANT, BuffaloVariant.DEFAULT.getId());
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
        return 11f;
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
        return List.of(OWEntityRegistry.TRANQUILIZER_ARROW.get(), OWEntityRegistry.TRANQUILIZER_DART.get());
    }

    @Override
    public float sedatedFleeSpeed() {
        return 5f;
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
        return OWEntityConfig.Diet.VEGETARIAN;
    }

    @Override
    public OWEntityConfig.Temperament getTemperament() {
        return OWEntityConfig.Temperament.NEUTRAL;
    }

    @Override
    public float vehicleRunSpeedMultiplier() {
        return 3.8f;
    }

    @Override
    public float vehicleWalkSpeedMultiplier() {
        return 2.8f;
    }

    @Override
    public float vehicleComboSpeedMultiplier() {
        return 3f;
    }

    @Override
    public float vehicleWaterSpeedDivider() {
        return 1.3f;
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
        return OWItems.BUFFALO_SADDLE.get();
    }

    @Override
    public List<OWSaddleShield> saddleShields() {
        return SADDLE_SHIELDS;
    }

    @Override
    public ResourceLocation getTamingAdvancement() {
        return OWAdvancements.BUFFALO_TAMED_ADVANCEMENT;
    }

    @Override
    public float getMaxVitalEnergy() {
        return MAX_VITAL_ENERGY * (1f + this.getLevel() / 100f);
    }

    @Override
    public float getVitalEnergyRecuperation() {
        return 1.35f * (1 + ((float) this.getLevel() / 50));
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
    public boolean isFood(ItemStack itemStack) {
        return itemStack.is(OWTags.Items.BUFFALO_FOOD);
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
        return SoundEvents.COW_AMBIENT;
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.COW_HURT;
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return SoundEvents.COW_DEATH;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 320;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.52f;
    }

    @Override
    public void playStepSound(BlockPos blockPos, BlockState blockState) {
    }

    private void playHoofStep(boolean run) {
        BlockState blockState = this.getBlockStateOn();
        if (blockState.isAir()) return;

        SoundType soundtype = blockState.getSoundType(this.level(), this.getOnPos(), this);
        float pitchMod = 0.72f + this.random.nextFloat() * 0.12f;
        this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), soundtype.getStepSound(), this.getSoundSource(),
                soundtype.getVolume() * (run ? 0.5F : 0.32F), soundtype.getPitch() * pitchMod, false);
        this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.HORSE_STEP, this.getSoundSource(),
                run ? 0.2f : 0.1f, pitchMod, false);
    }

    // ==================================================
    //             CORPS DU FONCTIONNEMENT
    // ==================================================

    @Override
    public void tick() {
        super.tick();

        // ------------ FONCTIONNEMENT GLOBAL ------------

        boolean slam = this.getComboAttack() == 3;
        createCombo(slam ? OWAttacksConstants.Buffalo.SLAM_TIME_MAX : OWAttacksConstants.Buffalo.COMBO_TIME_MAX,
                comboHitTick(),
                slam ? SoundEvents.GOAT_RAM_IMPACT : SoundEvents.PLAYER_ATTACK_STRONG,
                OWAttacksConstants.Buffalo.COMBO_WIDTH, OWAttacksConstants.Buffalo.COMBO_HEIGHT,
                OWAttacksConstants.Buffalo.COMBO_REACH, slam,
                slam ? OWAttacksConstants.Buffalo.SLAM_KNOCKBACK : OWAttacksConstants.Buffalo.COMBO_KNOCKBACK);

        if (isPauseCombo() && slam) {
            resetCombo(0);
            actualAttackNumber = 0;
        }
        setTamingPercentage(this.foodGiven, this.foodWanted);

        if (this.level().isClientSide()) setupAnimationState();
        if (this.isInResurrection()) this.setSleeping(true);

        // ------------ FONCTIONNEMENT PROPRE ------------

        if (this.level().isClientSide()) tickGait();
    }

    private void tickGait() {
        runBlendO = runBlend;
        runBlend = Mth.approach(runBlend, this.isRunning() || this.getState() == 2 ? 1f : 0f, RUN_BLEND_STEP);
        gaitO = gait;

        double dx = this.getX() - this.xo;
        double dz = this.getZ() - this.zo;
        double distance = Math.min(1.0, Math.sqrt(dx * dx + dz * dz));
        if (distance < 1.0E-4) return;

        Vec3 forward = Vec3.directionFromRotation(0f, this.yBodyRot);
        gait += dx * forward.x + dz * forward.z < -0.3 * distance ? -distance : distance;
        if (this.onGround() && !this.isInWater()) tickLegSteps();
    }

    private void tickLegSteps() {
        boolean run = runBlend > 0.5f;
        double perBlock = run ? RUN_MS_PER_BLOCK : WALK_MS_PER_BLOCK;
        int cycle = run ? RUN_CYCLE_MS : WALK_CYCLE_MS;
        double from = Math.min(gaitO, gait) * perBlock;
        double to = Math.max(gaitO, gait) * perBlock;
        for (int contact : run ? RUN_CONTACTS_MS : WALK_CONTACTS_MS) {
            if (Math.floor((to - contact) / cycle) > Math.floor((from - contact) / cycle)) {
                playHoofStep(run);
                return;
            }
        }
    }

    private int comboHitTick() {
        return switch (this.getComboAttack()) {
            case 2 -> OWAttacksConstants.Buffalo.COMBO_HIT_TICK_2;
            case 3 -> OWAttacksConstants.Buffalo.SLAM_HIT_TICK;
            default -> OWAttacksConstants.Buffalo.COMBO_HIT_TICK_1;
        };
    }

    @Override
    public int getComboPauseDelay() {
        return getComboAttack() == 3 ? OWAttacksConstants.Buffalo.SLAM_RECOVERY : super.getComboPauseDelay();
    }

    @Override
    public int comboCardMaxTimer() {
        return comboHitTick() + getComboPauseDelay();
    }

    @Override
    public void applyComboModification(int timeToHit) {
        super.applyComboModification(timeToHit);
        if (attackTimer != timeToHit || !(this.level() instanceof ServerLevel level)) return;

        Vec3 forward = Vec3.directionFromRotation(0f, this.getYRot());
        double reach = (this.getComboAttack() == 3 ? 1.6 : 2.6) * this.getScale();
        double x = this.getX() + forward.x * reach;
        double z = this.getZ() + forward.z * reach;

        if (this.getComboAttack() == 3) {
            BlockState ground = this.getBlockStateOn();
            if (this.onGround() && !ground.isAir()) {
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), x, this.getY() + 0.1, z, 30, 0.6, 0.1, 0.6, 0.15);
            }
            level.playSound(null, x, this.getY(), z, SoundEvents.RAVAGER_STEP, SoundSource.NEUTRAL, 1.2f, 0.7f);
        } else {
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.CRIT), x, this.getY() + 1.1, z, 7, 0.4, 0.3, 0.4, 0.25);
        }
    }

    @Override
    public void attackEntitiesInFront(float attackDamage, SoundEvent sound, double width, double height, double reach, float knockback) {
        float damage = this.getComboAttack() == 3 ? attackDamage * OWAttacksConstants.Buffalo.SLAM_DAMAGE_FACTOR : attackDamage;
        super.attackEntitiesInFront(damage, sound, width, height, reach, knockback);
    }

    private double swimDepth() {
        return SWIM_DEPTH_RATIO * this.getBbHeight();
    }

    @Override
    public double getFluidJumpThreshold() {
        return Math.max(super.getFluidJumpThreshold(), swimDepth());
    }

    @Override
    protected double riddenBuoyancy() {
        double sunk = this.getFluidHeight(FluidTags.WATER) - swimDepth();
        return Mth.clamp(sunk * SWIM_BUOYANCY, -SWIM_MAX_RISE, SWIM_MAX_RISE);
    }

    @Override
    protected float getJumpPower() {
        if (this.getControllingPassenger() != null) return super.getJumpPower();
        return super.getJumpPower() * AI_STEP_JUMP_FACTOR;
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
        if (entity instanceof BuffaloEntity other && !other.isTame() && !this.isTame()) return true;
        return super.isAlliedTo(entity);
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction function) {
        if (!this.hasPassenger(passenger) || this.touchingUnloadedChunk()) return;

        int seat = Mth.clamp(this.getPassengers().indexOf(passenger), 0, SEATS - 1);
        Matrix4f bones = this.level().isClientSide() ? this.boneMatrix : null;
        Vector3f feet = bones != null
                ? bones.transformPosition(new Vector3f(RIDER_FEET_IN_BODY[seat]))
                : new Vector3f(REST_RIDER_FEET_MODEL[seat]);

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
    public AABB getBoundingBoxForCulling() {
        return super.getBoundingBoxForCulling().inflate(CULLING_MARGIN);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().size() < SEATS;
    }

    @Override
    public boolean isControlledByLocalInstance() {
        Entity controlling = this.getControllingPassenger();
        if (controlling == null) return super.isControlledByLocalInstance();
        return this.getPassengers().indexOf(controlling) == 0 && super.isControlledByLocalInstance();
    }

    private BuffaloVariant chooseBuffaloVariant() {
        int roll = this.random.nextInt(100);
        if (roll < 15) return BuffaloVariant.RUSSET;
        if (roll < 35) return BuffaloVariant.GREY;
        if (roll < 60) return BuffaloVariant.BROWN;
        return BuffaloVariant.DEFAULT;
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

            this.setVariant(chooseBuffaloVariant());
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
        createTransitionAnimation("buffaloNapIn", napInState, napPose, NAP_IN_TICKS);
        createTransitionAnimation("buffaloNapOut", napOutState, !napPose, NAP_OUT_TICKS);

        handleIdleGestures();
        setupComboAnimations();
    }

    private void handleIdleGestures() {
        if (idleGestureTicks > 0 && --idleGestureTicks <= 0) this.idleGestureAnimationState.stop();
        if (bellowGestureTicks > 0 && --bellowGestureTicks <= 0) this.bellowAnimationState.stop();
        if (bellowGestureTicks == BELLOW_GESTURE_TICKS - BELLOW_SOUND_TICK) {
            this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.COW_AMBIENT, SoundSource.NEUTRAL,
                    1.4f, 0.36f + this.random.nextFloat() * 0.06f, false);
        }
        if (!canPlayIdleGesture()) {
            stopIdleGestures();
            return;
        }
        if (idleGestureTicks > 0 || bellowGestureTicks > 0 || --idleGestureCooldown > 0) return;

        idleGestureCooldown = IDLE_GESTURE_MIN_DELAY + this.random.nextInt(IDLE_GESTURE_MAX_DELAY - IDLE_GESTURE_MIN_DELAY);
        if (this.random.nextInt(3) == 0) {
            this.bellowAnimationState.start(this.tickCount);
            bellowGestureTicks = BELLOW_GESTURE_TICKS;
        } else {
            this.idleGestureAnimationState.start(this.tickCount);
            idleGestureTicks = IDLE_GESTURE_TICKS;
        }
    }

    private void stopIdleGestures() {
        if (idleGestureTicks > 0) {
            idleGestureTicks = 0;
            this.idleGestureAnimationState.stop();
        }
        if (bellowGestureTicks > 0) {
            bellowGestureTicks = 0;
            this.bellowAnimationState.stop();
        }
    }

    public boolean canPlayIdleGesture() {
        return this.getTarget() == null && !this.isNapping() && !this.isSleeping() && !this.isSitting() && !this.isMoving()
                && !this.isInWater() && !this.isCombo() && !isKnockedOut() && !this.isVehicle();
    }

    private void setupComboAnimations() {
        setupComboAnimation(1, attack1Combo, attack1ComboTimer, (int) (26 / comboSpeedMultiplier));
        setupComboAnimation(2, attack2Combo, attack2ComboTimer, (int) (26 / comboSpeedMultiplier));
        setupComboAnimation(3, attack3Combo, attack3ComboTimer, (int) (33 / comboSpeedMultiplier));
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
        if (entity instanceof BuffaloEntity buffalo) {
            buffalo.setVariant(BuffaloVariant.byId(variant));
            buffalo.setInitialVariant(BuffaloVariant.byId(variant));
        }
    }

    public BuffaloVariant getVariant() {
        return BuffaloVariant.byId(this.getTypeVariant() & 255);
    }

    public void setVariant(BuffaloVariant variant) {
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

    public BuffaloVariant getInitialVariant() {
        return BuffaloVariant.byId(this.entityData.get(DATA_INITIAL_VARIANT));
    }

    public void setInitialVariant(BuffaloVariant variant) {
        this.entityData.set(DATA_INITIAL_VARIANT, variant.getId());
    }

    public float runBlend(float partialTick) { return Mth.lerp(partialTick, runBlendO, runBlend); }

    public double gait(float partialTick) { return Mth.lerp(partialTick, gaitO, gait); }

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
            new OWSedationImpact(19, 0f, 8f, 1.0f),
            new OWSedationImpact(26, 9f, 0f, 0.7f)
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

    @Override
    public int getMaxSpawnClusterSize() {
        return 5;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return !this.isTame() && !this.isBaby() && !this.isKnockedOut() && !this.isSleeping() && this.foodGiven == 0 && !this.hasCustomName();
    }

    class BuffaloMeleeAttackGoal extends MeleeAttackGoal {

        public BuffaloMeleeAttackGoal() {
            super(BuffaloEntity.this, CHASE_SPEED_MODIFIER, true);
        }

        @Override
        public boolean canUse() {
            if (BuffaloEntity.this.isSedatedFleeing()) return false;
            return super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            if (BuffaloEntity.this.isSedatedFleeing()) return false;
            return super.canContinueToUse();
        }

        @Override
        public void start() {
            super.start();
            BuffaloEntity.this.setRunning(true);
        }

        @Override
        public void stop() {
            super.stop();
            BuffaloEntity.this.setRunning(false);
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

            if (!BuffaloEntity.this.isCombo()) {
                BuffaloEntity.this.setCombo(true, 1);
            } else if (BuffaloEntity.this.isPauseCombo()) {
                BuffaloEntity.this.playerContinueCombo = true;
            }
        }
    }
}
