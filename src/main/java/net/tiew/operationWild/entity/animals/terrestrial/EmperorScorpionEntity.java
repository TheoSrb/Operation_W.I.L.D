package net.tiew.operationWild.entity.animals.terrestrial;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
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
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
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
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.core.OWTags;
import net.tiew.operationWild.effect.OWEffects;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.OWSpawnConditions;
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
import net.tiew.operationWild.entity.insect.OWInsect;
import net.tiew.operationWild.entity.skin.OWSkinFx;
import net.tiew.operationWild.entity.taming.OWSedationImpact;
import net.tiew.operationWild.entity.variants.EmperorScorpionVariant;
import net.tiew.operationWild.item.OWItems;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.List;

public class EmperorScorpionEntity extends OWEntity implements IOWEntity, IOWTamable, IOWRideable, OWInsect {
    // ==================================================
    //              CONSTANTES PRINCIPALES
    // ==================================================

    public static final double TAMING_EXPERIENCE = 180.0;
    public static final int MAX_SOMNOLENCE = 5000;
    public static final int SOMNOLENCE_LOSS_INTERVAL = 2;
    public static final int SOMNOLENCE_LOSS_INTERVAL_ASLEEP = 3;
    public static final int FOOD_WANTED_MIN = 9;
    public static final int FOOD_WANTED_MAX = 14;
    public static final int ENTITY_COLOR = 0x3B3545;
    public static final int DEFAULT_SKIN_INDEX = 1;
    public static final int NAP_IN_TICKS = 35;
    public static final int NAP_OUT_TICKS = 32;

    public static final double BASE_HEALTH = 40.0;
    public static final double BASE_DAMAGE = 9.0;
    public static final double BASE_SPEED = 0.17;

    public static final double WALK_MS_PER_BLOCK = 945.0;
    public static final double RUN_MS_PER_BLOCK = 230.0;

    private static final float MAX_VITAL_ENERGY = 300f;
    private static final float ROTATION_SPEED = 0.25f;
    private static final float AI_STEP_JUMP_FACTOR = 0.5f;
    private static final double CHASE_SPEED_MODIFIER = 4.0;
    private static final double STRIKE_REACH = 3.0;
    private static final float SAND_SPEED_BONUS = 0.15f;
    private static final float FULL_CHARGE_SPEED_BONUS = 0.2f;
    private static final float RUN_BLEND_STEP = 0.2f;
    private static final float TAIL_LIFT_STEP = 0.1f;
    private static final int WALK_CYCLE_MS = 1333;
    private static final int RUN_CYCLE_MS = 667;
    private static final int[] WALK_CONTACTS_MS = {0, 160, 667, 827};
    private static final int[] RUN_CONTACTS_MS = {0, 333};
    private static final float MODEL_ORIGIN_Y = 1.501f;
    private static final Vector3f RIDER_FEET_IN_BODY = new Vector3f(0f, 3.5f / 16f, 1.5f / 16f);
    private static final Vector3f REST_RIDER_FEET_MODEL = new Vector3f(0f, 19.5f / 16f, 1.5f / 16f);
    private static final double CULLING_MARGIN = 2.5;
    private static final int SEDATION_WAKE_TICKS = 48;
    private static final int SIT_TRANSITION_TICKS = 26;
    private static final int IDLE_GESTURE_MIN_DELAY = 360;
    private static final int IDLE_GESTURE_MAX_DELAY = 820;
    private static final int GROOM_GESTURE_TICKS = 110;
    private static final int THREAT_GESTURE_TICKS = 77;
    private static final double SPAWN_ROOM_RADIUS = 64.0;
    private static final int SPAWN_ROOM_LIMIT = 3;
    private static final int SPAWN_MIN_DEPTH = 8;
    private static final int SPAWN_COMMON_CAVE_ODDS = 150;

    private static final EntityDataAccessor<Integer> DATA_INITIAL_VARIANT = SynchedEntityData.defineId(EmperorScorpionEntity.class, EntityDataSerializers.INT);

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

    private float runBlend = 0f;
    private float runBlendO = 0f;
    private float tailLift = 0f;
    private float tailLiftO = 0f;
    private double gait = 0.0;
    private double gaitO = 0.0;

    // ==================================================
    //            INTELLIGENCE ARTIFICIELLE
    // ==================================================

    public EmperorScorpionEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, BASE_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, BASE_SPEED)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.ATTACK_DAMAGE, BASE_DAMAGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6D)
                .add(Attributes.JUMP_STRENGTH, 0.9D)
                .add(Attributes.STEP_HEIGHT, 1.0D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();

        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new EmperorScorpionMeleeAttackGoal());
        this.goalSelector.addGoal(5, new NapGoal(this, 1f, 800, true));
        this.goalSelector.addGoal(10, new OWBreedGoal(this, 1.0D));
        this.goalSelector.addGoal(10, new RandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(11, new OWRandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_INITIAL_VARIANT, EmperorScorpionVariant.DEFAULT.getId());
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
        return 8.5f;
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
        return OWEntityConfig.Archetypes.BERSERKER;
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
        return OWTargetLists.EMPEROR_SCORPION;
    }

    @Override
    public float vehicleRunSpeedMultiplier() {
        return 3.9f;
    }

    @Override
    public float vehicleWalkSpeedMultiplier() {
        return 2.0f;
    }

    @Override
    public float vehicleComboSpeedMultiplier() {
        return 3f;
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
    public boolean isChangeSpeedDuringCombo() {
        return false;
    }

    @Override
    public Item acceptSaddle() {
        return OWItems.EMPEROR_SCORPION_SADDLE.get();
    }

    @Override
    public ResourceLocation getTamingAdvancement() {
        return OWAdvancements.EMPEROR_SCORPION_TAMED_ADVANCEMENT;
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
        return OWEntityRegistry.EMPEROR_SCORPION.get().create(serverLevel);
    }

    @Override
    public boolean isFood(ItemStack itemStack) {
        return itemStack.is(OWTags.Items.EMPEROR_SCORPION_FOOD);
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
        return super.getVoicePitch() * 0.6f;
    }

    @Override
    public void playStepSound(BlockPos blockPos, BlockState blockState) {
    }

    private void playLegStep(float pitchMod) {
        BlockState blockState = this.getBlockStateOn();
        if (blockState.isAir()) return;

        SoundType soundtype = blockState.getSoundType(this.level(), this.getOnPos(), this);
        this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), soundtype.getStepSound(), this.getSoundSource(),
                soundtype.getVolume() * 0.22F, soundtype.getPitch() * pitchMod, false);
    }

    // ==================================================
    //             CORPS DU FONCTIONNEMENT
    // ==================================================

    @Override
    public void tick() {
        super.tick();

        // ------------ FONCTIONNEMENT GLOBAL ------------

        boolean sting = this.getComboAttack() == 3;
        createCombo(sting ? OWAttacksConstants.EmperorScorpion.STING_TIME_MAX : OWAttacksConstants.EmperorScorpion.COMBO_TIME_MAX,
                comboHitTick(),
                sting ? SoundEvents.PLAYER_ATTACK_STRONG : SoundEvents.PLAYER_ATTACK_SWEEP,
                OWAttacksConstants.EmperorScorpion.COMBO_WIDTH, OWAttacksConstants.EmperorScorpion.COMBO_HEIGHT,
                OWAttacksConstants.EmperorScorpion.COMBO_REACH, this.getComboAttack() == 2,
                sting ? OWAttacksConstants.EmperorScorpion.STING_KNOCKBACK : OWAttacksConstants.EmperorScorpion.COMBO_KNOCKBACK);

        if (isPauseCombo() && sting) {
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
        tailLiftO = tailLift;
        tailLift = Mth.approach(tailLift, this.isVehicle() ? 1f : 0f, TAIL_LIFT_STEP);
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
                playLegStep(1.45f + this.random.nextFloat() * 0.25f);
                return;
            }
        }
    }

    private int comboHitTick() {
        return switch (this.getComboAttack()) {
            case 2 -> OWAttacksConstants.EmperorScorpion.COMBO_HIT_TICK_2;
            case 3 -> OWAttacksConstants.EmperorScorpion.STING_HIT_TICK;
            default -> OWAttacksConstants.EmperorScorpion.COMBO_HIT_TICK_1;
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

        Vec3 forward = Vec3.directionFromRotation(0f, this.getYRot());
        double reach = 2.4 * this.getScale();
        double x = this.getX() + forward.x * reach;
        double z = this.getZ() + forward.z * reach;

        if (this.getComboAttack() == 3) {
            level.sendParticles(ParticleTypes.ITEM_SLIME, x, this.getY() + 0.7, z, 9, 0.25, 0.25, 0.25, 0.05);
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.CRIT), x, this.getY() + 0.7, z, 8, 0.2, 0.3, 0.2, 0.3);
            level.playSound(null, x, this.getY(), z, SoundEvents.BEE_STING, SoundSource.HOSTILE, 1.0f, 0.6f);
        } else {
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.CRIT), x, this.getY() + 0.4, z, 6, 0.3, 0.15, 0.3, 0.25);
        }
    }

    @Override
    public void attackEntitiesInFront(float attackDamage, SoundEvent sound, double width, double height, double reach, float knockback) {
        float damage = this.getComboAttack() == 3 ? attackDamage * OWAttacksConstants.EmperorScorpion.STING_DAMAGE_FACTOR : attackDamage;
        super.attackEntitiesInFront(damage, sound, width, height, reach, knockback);
    }

    @Override
    protected void onSuccessfulHit(LivingEntity entity) {
        super.onSuccessfulHit(entity);
        if (this.level().isClientSide() || entity == null || this.getComboAttack() != 3) return;
        entity.addEffect(new MobEffectInstance(MobEffects.POISON, OWAttacksConstants.EmperorScorpion.STING_POISON_TICKS, 0), this);
    }

    private boolean isOnSand() {
        return this.onGround() && this.getBlockStateOn().is(BlockTags.SAND);
    }

    @Override
    public float getRiddenSpeedVehicle(Player player) {
        float speed = super.getRiddenSpeedVehicle(player);
        return this.isOnSand() ? speed * (1f + SAND_SPEED_BONUS) : speed;
    }

    @Override
    public void setSpeed(float speed) {
        boolean wandering = this.getControllingPassenger() == null && this.isOnSand();
        super.setSpeed(wandering ? speed * (1f + SAND_SPEED_BONUS) : speed);
    }

    @Override
    protected float acceleratedRunSpeed() {
        float speed = this.getSpeed() * (vehicleRunSpeedMultiplier() / 1.75f);
        return this.isChargeBarFull() ? speed * (1f + FULL_CHARGE_SPEED_BONUS) : speed;
    }

    @Override
    protected boolean keepsRunInertia() {
        return true;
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
        if (entity instanceof EmperorScorpionEntity other && !other.isTame() && !this.isTame()) return true;
        return super.isAlliedTo(entity);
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
    public AABB getBoundingBoxForCulling() {
        return super.getBoundingBoxForCulling().inflate(CULLING_MARGIN);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().isEmpty();
    }

    private EmperorScorpionVariant chooseEmperorScorpionVariant() {
        int roll = this.random.nextInt(100);
        if (roll < 20) return EmperorScorpionVariant.RED;
        if (roll < 40) return EmperorScorpionVariant.BLUE;
        if (roll < 60) return EmperorScorpionVariant.BROWN;
        return EmperorScorpionVariant.DEFAULT;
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

            this.setVariant(chooseEmperorScorpionVariant());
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
        createTransitionAnimation("emperorScorpionNapIn", napInState, napPose, NAP_IN_TICKS);
        createTransitionAnimation("emperorScorpionNapOut", napOutState, !napPose, NAP_OUT_TICKS);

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
                    0.8f, 0.5f + this.random.nextFloat() * 0.08f, false);
        } else {
            this.groomAnimationState.start(this.tickCount);
            groomGestureTicks = GROOM_GESTURE_TICKS;
        }
    }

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
        setupComboAnimation(1, attack1Combo, attack1ComboTimer, (int) (24 / comboSpeedMultiplier));
        setupComboAnimation(2, attack2Combo, attack2ComboTimer, (int) (24 / comboSpeedMultiplier));
        setupComboAnimation(3, attack3Combo, attack3ComboTimer, (int) (36 / comboSpeedMultiplier));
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
        if (entity instanceof EmperorScorpionEntity emperorScorpion) {
            emperorScorpion.setVariant(EmperorScorpionVariant.byId(variant));
            emperorScorpion.setInitialVariant(EmperorScorpionVariant.byId(variant));
        }
    }

    public EmperorScorpionVariant getVariant() {
        return EmperorScorpionVariant.byId(this.getTypeVariant() & 255);
    }

    public void setVariant(EmperorScorpionVariant variant) {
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

    public EmperorScorpionVariant getInitialVariant() {
        return EmperorScorpionVariant.byId(this.entityData.get(DATA_INITIAL_VARIANT));
    }

    public void setInitialVariant(EmperorScorpionVariant variant) {
        this.entityData.set(DATA_INITIAL_VARIANT, variant.getId());
    }

    public float runBlend(float partialTick) { return Mth.lerp(partialTick, runBlendO, runBlend); }

    public float tailLift(float partialTick) { return Mth.lerp(partialTick, tailLiftO, tailLift); }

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

    // ==================================================
    //                    APPARITION
    // ==================================================

    public static boolean checkEmperorScorpionSpawnRules(EntityType<EmperorScorpionEntity> type, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        if (!OWSpawnConditions.onSturdyGround(level, pos) || !OWSpawnConditions.isDry(level, pos)) return false;
        if (spawnType != MobSpawnType.NATURAL && spawnType != MobSpawnType.CHUNK_GENERATION) return true;
        if (!OWSpawnConditions.hasRoom(level, spawnType, pos, EmperorScorpionEntity.class, SPAWN_ROOM_RADIUS, SPAWN_ROOM_LIMIT)) return false;

        boolean open = level.canSeeSky(pos);
        if (open) return level.getBiome(pos).is(Biomes.DESERT) && OWSpawnConditions.isNight(level);
        if (level.getMaxLocalRawBrightness(pos) > 0) return false;
        if (pos.getY() > level.getHeight(Heightmap.Types.WORLD_SURFACE, pos.getX(), pos.getZ()) - SPAWN_MIN_DEPTH) return false;
        return isAridBiome(level.getBiome(pos)) || random.nextInt(SPAWN_COMMON_CAVE_ODDS) == 0;
    }

    private static boolean isAridBiome(Holder<Biome> biome) {
        return biome.is(Biomes.DESERT) || biome.is(Biomes.BADLANDS) || biome.is(Biomes.ERODED_BADLANDS) || biome.is(Biomes.WOODED_BADLANDS);
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, MobSpawnType spawnType) {
        return true;
    }

    @Override
    public int getMaxSpawnClusterSize() {
        return 1;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return !this.isTame() && !this.isBaby() && !this.isKnockedOut() && !this.isSleeping() && this.foodGiven == 0 && !this.hasCustomName();
    }

    class EmperorScorpionMeleeAttackGoal extends MeleeAttackGoal {

        public EmperorScorpionMeleeAttackGoal() {
            super(EmperorScorpionEntity.this, CHASE_SPEED_MODIFIER, true);
        }

        @Override
        public boolean canUse() {
            if (EmperorScorpionEntity.this.isSedatedFleeing()) return false;
            return super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            if (EmperorScorpionEntity.this.isSedatedFleeing()) return false;
            return super.canContinueToUse();
        }

        @Override
        public void start() {
            super.start();
            EmperorScorpionEntity.this.setRunning(true);
        }

        @Override
        public void stop() {
            super.stop();
            EmperorScorpionEntity.this.setRunning(false);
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

            if (!EmperorScorpionEntity.this.isCombo()) {
                EmperorScorpionEntity.this.setCombo(true, 1);
            } else if (EmperorScorpionEntity.this.isPauseCombo()) {
                EmperorScorpionEntity.this.playerContinueCombo = true;
            }
        }
    }
}
