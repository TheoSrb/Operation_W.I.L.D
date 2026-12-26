package net.tiew.operationWild.entity.animals.terrestrial;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.DustParticleOptions;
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
import net.minecraft.world.entity.projectile.ProjectileUtil;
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
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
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
import net.tiew.operationWild.entity.config.OWTargetLists;
import net.tiew.operationWild.entity.goals.NapGoal;
import net.tiew.operationWild.entity.goals.global.OWBreedGoal;
import net.tiew.operationWild.entity.goals.global.OWRandomLookAroundGoal;
import net.tiew.operationWild.entity.misc.KomodoAcidBallEntity;
import net.tiew.operationWild.entity.taming.OWSedationImpact;
import net.tiew.operationWild.entity.variants.KomodoDragonVariant;
import net.tiew.operationWild.item.OWItems;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.List;
import net.tiew.operationWild.entity.skin.OWSkinFx;

public class KomodoDragonEntity extends OWEntity implements IOWEntity, IOWTamable, IOWRideable {
    // ==================================================
    //              CONSTANTES PRINCIPALES
    // ==================================================

    public static final double TAMING_EXPERIENCE = 140.0;
    public static final int MAX_SOMNOLENCE = 1900;
    public static final int SOMNOLENCE_LOSS_INTERVAL = 2;
    public static final int SOMNOLENCE_LOSS_INTERVAL_ASLEEP = 3;
    public static final int FOOD_WANTED_MIN = 8;
    public static final int FOOD_WANTED_MAX = 13;
    public static final int ENTITY_COLOR = 0x706964;
    public static final int DEFAULT_SKIN_INDEX = 1;
    public static final int NAP_TRANSITION_TICKS = 25;

    public static final double BASE_HEALTH = 30.0;
    public static final double BASE_DAMAGE = 7.0;
    public static final double BASE_SPEED = 0.185;

    private static final float MAX_VITAL_ENERGY = 300f;
    private static final float ROTATION_SPEED = 0.22f;
    private static final double RIDER_HEIGHT_FACTOR = 0.5;
    private static final double PILOT_SEAT_FORWARD = 6.5 / 16.0;
    private static final double PASSENGER_SEAT_FORWARD = -6.5 / 16.0;
    private static final int MAX_RIDERS = 2;
    private static final int SEDATION_WAKE_TICKS = 50;
    private static final int SIT_TRANSITION_TICKS = 15;
    private static final int IDLE_GESTURE_MIN_DELAY = 400;
    private static final int IDLE_GESTURE_MAX_DELAY = 900;
    private static final int IDLE_GESTURE_TICKS = 80;
    private static final double ACID_AIM_DISTANCE = 16.0;
    private static final double ACID_MOUTH_FORWARD = 2.0;
    private static final double ACID_MOUTH_UP = 0.8;
    private static final DustParticleOptions ACID_DUST = new DustParticleOptions(new Vector3f(0.55f, 0.85f, 0.18f), 1.0f);
    private static final DustColorTransitionOptions FANG_FLASH = new DustColorTransitionOptions(new Vector3f(0.95f, 0.98f, 0.8f), new Vector3f(0.45f, 0.9f, 0.2f), 0.9f);
    private static final DustColorTransitionOptions VENOM_SPLASH = new DustColorTransitionOptions(new Vector3f(0.62f, 0.98f, 0.18f), new Vector3f(0.28f, 0.06f, 0.34f), 1.4f);
    private static final DustColorTransitionOptions VENOM_SPLASH_DARK = new DustColorTransitionOptions(new Vector3f(0.36f, 0.72f, 0.12f), new Vector3f(0.12f, 0.02f, 0.16f), 1.8f);
    private static final ColorParticleOption VENOM_SWIRL = ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, 0.45f, 0.85f, 0.15f);
    private static final int JAW_ARC_POINTS = 6;
    private static final int VENOM_BURST_POINTS = 18;
    private static final int VENOM_HELIX_STEPS = 14;

    private static final EntityDataAccessor<Integer> DATA_INITIAL_VARIANT = SynchedEntityData.defineId(KomodoDragonEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ACID_STOCK = SynchedEntityData.defineId(KomodoDragonEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ACID_SHOT = SynchedEntityData.defineId(KomodoDragonEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> GAZE_TARGET = SynchedEntityData.defineId(KomodoDragonEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ERUPTION_TICKS = SynchedEntityData.defineId(KomodoDragonEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ULTIMATE_KILLS = SynchedEntityData.defineId(KomodoDragonEntity.class, EntityDataSerializers.INT);

    // ==================================================
    //             COMPTEURS ET ANIMATIONS
    // ==================================================

    public final AnimationState acidSpitAnimationState = new AnimationState();
    public final AnimationState idleGestureAnimationState = new AnimationState();
    public final AnimationState napInState = new AnimationState();
    public final AnimationState napOutState = new AnimationState();
    public final AnimationState eruptionAnimationState = new AnimationState();

    private int acidSpitAnimationTicks = 0;
    private int idleGestureCooldown = IDLE_GESTURE_MIN_DELAY;
    private int idleGestureTicks = 0;

    // ==================================================
    //                VARIABLES PROPRES
    // ==================================================

    public volatile float bodyAnimY = 0f;

    private int acidCadenceTimer = 0;
    private int acidReleaseTimer = 0;
    private int acidRegenTimer = 0;
    private int clientAcidRegen = 0;
    private int clientLastStock = -1;
    private int clientSeenShot = 0;
    public long biteAnimMs = -1L;
    private int eruptionRainSpawned = 0;
    private float gazeYaw, gazeYawO, gazePitch, gazePitchO, gazeWeight, gazeWeightO;

    // ==================================================
    //            INTELLIGENCE ARTIFICIELLE
    // ==================================================

    public KomodoDragonEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, BASE_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, BASE_SPEED)
                .add(Attributes.FOLLOW_RANGE, 28.0D)
                .add(Attributes.ATTACK_DAMAGE, BASE_DAMAGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5D)
                .add(Attributes.ARMOR, 1.0D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();

        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new KomodoDragonMeleeAttackGoal());
        this.goalSelector.addGoal(5, new NapGoal(this, 1f, 800, true));
        this.goalSelector.addGoal(10, new OWBreedGoal(this, 1.0D));
        this.goalSelector.addGoal(10, new RandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(11, new OWRandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_INITIAL_VARIANT, -1);
        builder.define(ACID_STOCK, OWAttacksConstants.KomodoDragon.ACID_MAX_STOCK);
        builder.define(ACID_SHOT, 0);
        builder.define(GAZE_TARGET, -1);
        builder.define(ERUPTION_TICKS, 0);
        builder.define(ULTIMATE_KILLS, 0);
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
        return 8f;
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
        return !isAcidSpitting();
    }

    @Override
    public List<EntityType<?>> getValidTamingProjectiles() {
        return List.of(OWEntityRegistry.TRANQUILIZER_ARROW.get(), OWEntityRegistry.TRANQUILIZER_WOODEN_STINGER.get(),
                OWEntityRegistry.SLINGSHOT_PROJECTILE.get(), OWEntityRegistry.TRANQUILIZER_DART.get());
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
    public void onSedationKnockOut() {
        acidReleaseTimer = 0;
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
        return OWTargetLists.KOMODO_DRAGON;
    }

    @Override
    public float vehicleRunSpeedMultiplier() {
        return 3.8f;
    }

    @Override
    public float vehicleWalkSpeedMultiplier() {
        return 1.75f;
    }

    @Override
    public float vehicleComboSpeedMultiplier() {
        return 2f;
    }

    @Override
    public float vehicleWaterSpeedDivider() {
        return 2.5f;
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
        return OWItems.KOMODO_DRAGON_SADDLE.get();
    }

    private static final List<OWSaddleShield> SADDLE_SHIELDS = List.of(
            OWSaddleShield.modelPanel("body", 0f, 14f, 0f, 0f, 0f, 0f, 8.25f, -11f, -5f, 1f, 12f, 11f),
            OWSaddleShield.modelPanel("body", 0f, 14f, 0f, 0f, 0f, 0f, -9.25f, -11f, -5f, 1f, 12f, 11f));

    @Override
    public List<OWSaddleShield> saddleShields() {
        return SADDLE_SHIELDS;
    }

    @Override
    public ResourceLocation getTamingAdvancement() {
        return OWAdvancements.KOMODO_DRAGON_TAMED_ADVANCEMENT;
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
    public float getRotationSpeed() {
        return ROTATION_SPEED;
    }

    @Override
    protected int sitTransitionTicks() {
        return SIT_TRANSITION_TICKS;
    }

    @Override
    public int getSecondaryAttackCount() {
        return 2;
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
        return OWEntityRegistry.KOMODO_DRAGON.get().create(serverLevel);
    }

    @Override
    public boolean isFood(ItemStack itemStack) {
        return itemStack.is(OWTags.Items.KOMODO_DRAGON_FOOD);
    }

    @Override
    public Item favoriteFoodTier2() {
        return Items.PORKCHOP;
    }

    @Override
    public Item favoriteFoodTier3() {
        return Items.ROTTEN_FLESH;
    }

    @Override
    public float getScale() {
        return super.getScale() <= 0 ? 1f : super.getScale();
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        if (isNapping() || isSleeping()) return null;
        return SoundEvents.HOGLIN_AMBIENT;
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.HOGLIN_HURT;
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return SoundEvents.HOGLIN_DEATH;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 360;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.7f;
    }

    private long lastStepSoundMs = 0L;

    @Override
    public void playStepSound(BlockPos blockPos, BlockState blockState) {
    }

    private void playStepSoundFromAnimation(float pitchMod) {
        if (!this.level().isClientSide()) return;
        if (!this.onGround()) return;
        if (this.isInWater()) return;
        if (this.getDeltaMovement().horizontalDistanceSqr() < 0.0001) return;

        long now = this.stepClockMs;
        if (now - lastStepSoundMs < 150L) return;
        lastStepSoundMs = now;

        BlockState blockState = this.getBlockStateOn();
        if (blockState.isAir()) return;

        BlockPos pos = this.blockPosition();
        SoundType soundtype = blockState.getSoundType(this.level(), pos, this);
        this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), soundtype.getStepSound(), this.getSoundSource(),
                soundtype.getVolume() * 0.42F, soundtype.getPitch() * pitchMod, false);
    }

    public void onLeftFootDown() {
        playStepSoundFromAnimation(0.85f);
    }

    public void onRightFootDown() {
        playStepSoundFromAnimation(1.0f);
    }

    // ==================================================
    //             CORPS DU FONCTIONNEMENT
    // ==================================================

    @Override
    public void tick() {
        super.tick();

        // ------------ FONCTIONNEMENT GLOBAL ------------

        boolean slam = this.getComboAttack() == 3;
        createCombo(slam ? OWAttacksConstants.KomodoDragon.SLAM_TIME_MAX : OWAttacksConstants.KomodoDragon.COMBO_TIME_MAX,
                slam ? OWAttacksConstants.KomodoDragon.SLAM_TIME_TO_HIT : OWAttacksConstants.KomodoDragon.COMBO_TIME_TO_HIT,
                slam ? SoundEvents.PLAYER_ATTACK_KNOCKBACK : this.getComboAttack() == 2 ? SoundEvents.PLAYER_ATTACK_STRONG : SoundEvents.PLAYER_ATTACK_SWEEP,
                OWAttacksConstants.KomodoDragon.COMBO_WIDTH, OWAttacksConstants.KomodoDragon.COMBO_HEIGHT,
                OWAttacksConstants.KomodoDragon.COMBO_REACH, this.getComboAttack() == 1,
                slam ? OWAttacksConstants.KomodoDragon.SLAM_KNOCKBACK : OWAttacksConstants.KomodoDragon.COMBO_KNOCKBACK);

        if (isPauseCombo() && slam) {
            resetCombo(0);
            actualAttackNumber = 0;
        }
        setTamingPercentage(this.foodGiven, this.foodWanted);

        if (this.level().isClientSide()) setupAnimationState();
        if (this.isInResurrection()) this.setSleeping(true);

        // ------------ FONCTIONNEMENT PROPRE ------------

        if (this.level() instanceof ServerLevel serverLevel) {
            tickAcid(serverLevel);
            tickGaze();
            tickEruption(serverLevel);
        } else {
            tickClientAcid();
            tickClientGaze();
        }
    }

    public @Nullable LivingEntity getGazeTarget() {
        int id = this.entityData.get(GAZE_TARGET);
        if (id < 0) return null;
        return this.level().getEntity(id) instanceof LivingEntity living && living.isAlive() ? living : null;
    }

    @Override
    public net.minecraft.world.phys.Vec2 getRiddenRotation(LivingEntity rider) {
        net.minecraft.world.phys.Vec2 base = super.getRiddenRotation(rider);
        LivingEntity target = getGazeTarget();
        if (target == null || isEruptionLocked()) return base;
        Vec3 to = target.position().subtract(this.position());
        if (to.horizontalDistanceSqr() < 0.25) return base;
        return new net.minecraft.world.phys.Vec2(base.x, (float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90f);
    }

    @Override
    protected boolean forceRiderLookBodyRotation() {
        return hasGazeLock() || super.forceRiderLookBodyRotation();
    }

    public boolean hasGazeLock() {
        return this.entityData.get(GAZE_TARGET) >= 0;
    }

    public boolean isGazeCandidate(@Nullable Entity entity) {
        if (!(entity instanceof LivingEntity living) || !living.isAlive() || living.isSpectator()) return false;
        if (living instanceof Player player && player.isCreative()) return false;
        return !isAcidAlly(living) && living.distanceToSqr(this) <= OWAttacksConstants.KomodoDragon.GAZE_RANGE * OWAttacksConstants.KomodoDragon.GAZE_RANGE;
    }

    public void toggleGaze(int targetId) {
        if (!(this.getControllingPassenger() instanceof Player)) return;
        Entity picked = targetId >= 0 ? this.level().getEntity(targetId) : null;
        int current = this.entityData.get(GAZE_TARGET);
        if (picked != null && isGazeCandidate(picked) && picked.getId() != current) {
            this.entityData.set(GAZE_TARGET, picked.getId());
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.HOGLIN_ANGRY, SoundSource.NEUTRAL, 0.6f, 1.6f);
            if (this.level() instanceof ServerLevel level) {
                level.sendParticles(OWSkinFx.tint(this, ACID_DUST), picked.getX(), picked.getY() + picked.getBbHeight() + 0.3, picked.getZ(), 8, 0.2, 0.1, 0.2, 0.01);
            }
            return;
        }
        if (current >= 0) {
            this.entityData.set(GAZE_TARGET, -1);
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.HOGLIN_STEP, SoundSource.NEUTRAL, 0.6f, 1.3f);
        }
    }

    private void tickGaze() {
        int id = this.entityData.get(GAZE_TARGET);
        if (id < 0) return;
        Entity target = this.level().getEntity(id);
        double limit = OWAttacksConstants.KomodoDragon.GAZE_BREAK_RANGE;
        if (!(this.getControllingPassenger() instanceof Player) || !(target instanceof LivingEntity living) || !living.isAlive()
                || living.isRemoved() || living.distanceToSqr(this) > limit * limit || isKnockedOut()) {
            this.entityData.set(GAZE_TARGET, -1);
        }
    }

    private void tickClientGaze() {
        gazeYawO = gazeYaw;
        gazePitchO = gazePitch;
        gazeWeightO = gazeWeight;
        LivingEntity target = getGazeTarget();
        float wanted = target != null ? 1f : 0f;
        gazeWeight += (wanted - gazeWeight) * 0.35f;
        if (target == null) return;
        Vec3 eye = mouthPosition();
        Vec3 to = target.position().add(0, target.getBbHeight() * 0.6, 0).subtract(eye);
        float yaw = (float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90f;
        float pitch = (float) (Mth.atan2(to.y, to.horizontalDistance()) * Mth.RAD_TO_DEG);
        gazeYaw = Mth.wrapDegrees(yaw - this.yBodyRot);
        gazePitch = pitch;
    }

    public float gazeWeight(float partialTick) { return Mth.lerp(partialTick, gazeWeightO, gazeWeight); }

    public float gazeYaw(float partialTick) { return Mth.rotLerp(partialTick, gazeYawO, gazeYaw); }

    public float gazePitch(float partialTick) { return Mth.lerp(partialTick, gazePitchO, gazePitch); }

    public int getUltimateKillCount() { return this.entityData.get(ULTIMATE_KILLS); }

    private void setUltimateKillCount(int count) {
        this.entityData.set(ULTIMATE_KILLS, Mth.clamp(count, 0, OWAttacksConstants.KomodoDragon.ERUPTION_KILLS_REQUIRED));
    }

    @Override
    public boolean killedEntity(ServerLevel level, LivingEntity target) {
        if (this.isTame()) setUltimateKillCount(getUltimateKillCount() + 1);
        return super.killedEntity(level, target);
    }

    public int getEruptionTicks() { return this.entityData.get(ERUPTION_TICKS); }

    public boolean isErupting() { return getEruptionTicks() > 0; }

    public boolean isEruptionLocked() {
        int ticks = getEruptionTicks();
        return ticks > 0 && OWAttacksConstants.KomodoDragon.ERUPTION_TICKS - ticks < OWAttacksConstants.KomodoDragon.ERUPTION_LOCK_TICKS;
    }

    public boolean canStartEruption() {
        return !isErupting() && !this.isUnderWater() && !this.isInWater() && !isKnockedOut() && !isSitting() && !isSleeping();
    }

    public boolean activateEruption() {
        if (this.level().isClientSide() || !canStartEruption()) return false;
        if (getUltimateKillCount() < OWAttacksConstants.KomodoDragon.ERUPTION_KILLS_REQUIRED) return false;
        setUltimateKillCount(0);
        this.resetCombo(0);
        this.actualAttackNumber = 0;
        this.acidReleaseTimer = 0;
        this.eruptionRainSpawned = 0;
        this.getNavigation().stop();
        this.entityData.set(ERUPTION_TICKS, OWAttacksConstants.KomodoDragon.ERUPTION_TICKS);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.HOGLIN_ANGRY, SoundSource.NEUTRAL, 1.6f, 0.5f);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.RAVAGER_STUNNED, SoundSource.NEUTRAL, 1.0f, 0.7f);
        return true;
    }

    private void tickEruption(ServerLevel level) {
        int ticks = getEruptionTicks();
        if (ticks <= 0) return;
        if (isKnockedOut() || !this.isAlive()) {
            this.entityData.set(ERUPTION_TICKS, 0);
            return;
        }
        this.entityData.set(ERUPTION_TICKS, ticks - 1);
        int elapsed = OWAttacksConstants.KomodoDragon.ERUPTION_TICKS - ticks;
        Vec3 mouth = eruptionMouth();

        if (elapsed >= 8 && elapsed < OWAttacksConstants.KomodoDragon.ERUPTION_IMPACT_TICK && elapsed % 2 == 0) {
            level.sendParticles(OWSkinFx.tint(this, ACID_DUST), mouth.x, mouth.y, mouth.z, 3, 0.15, 0.1, 0.15, 0.02);
        }
        for (int heave : OWAttacksConstants.KomodoDragon.ERUPTION_HEAVE_TICKS) {
            if (heave != elapsed) continue;
            for (int i = 0; i < OWAttacksConstants.KomodoDragon.ERUPTION_BALLS_PER_HEAVE; i++) {
                Vec3 up = new Vec3((this.random.nextDouble() - 0.5) * 0.35, 1.0, (this.random.nextDouble() - 0.5) * 0.35).normalize();
                KomodoAcidBallEntity.launchSkyward(level, this, mouth, up.scale(OWAttacksConstants.KomodoDragon.ERUPTION_SKY_SPEED),
                        OWAttacksConstants.KomodoDragon.ERUPTION_SKY_TICKS);
            }
            level.sendParticles(OWSkinFx.tint(this, ACID_DUST), mouth.x, mouth.y, mouth.z, 14, 0.2, 0.3, 0.2, 0.08);
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.ITEM_SLIME), mouth.x, mouth.y, mouth.z, 8, 0.15, 0.2, 0.15, 0.15);
            level.playSound(null, mouth.x, mouth.y, mouth.z, SoundEvents.LLAMA_SPIT, SoundSource.NEUTRAL, 1.3f, 0.55f + this.random.nextFloat() * 0.1f);
            level.playSound(null, mouth.x, mouth.y, mouth.z, SoundEvents.PLAYER_BURP, SoundSource.NEUTRAL, 0.9f, 0.5f);
        }

        if (elapsed == OWAttacksConstants.KomodoDragon.ERUPTION_IMPACT_TICK) eruptionImpact(level);

        int rainTicks = elapsed - OWAttacksConstants.KomodoDragon.ERUPTION_RAIN_START;
        if (rainTicks >= 0 && rainTicks % OWAttacksConstants.KomodoDragon.ERUPTION_RAIN_INTERVAL == 0
                && eruptionRainSpawned < OWAttacksConstants.KomodoDragon.ERUPTION_RAIN_BALLS) {
            spawnAcidRain(level);
            if (eruptionRainSpawned < OWAttacksConstants.KomodoDragon.ERUPTION_RAIN_BALLS && this.random.nextInt(3) == 0) spawnAcidRain(level);
        }
    }

    private Vec3 eruptionMouth() {
        return this.position().add(0, (ACID_MOUTH_UP + 0.9) * this.getScale(), 0)
                .add(Vec3.directionFromRotation(0f, this.yBodyRot).scale(ACID_MOUTH_FORWARD * 0.75 * this.getScale()));
    }

    private void eruptionImpact(ServerLevel level) {
        double radius = OWAttacksConstants.KomodoDragon.ERUPTION_IMPACT_RADIUS;
        Vec3 center = this.position();
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntityAndSelf(this,
                new net.tiew.operationWild.networking.packets.to_client.OrangutanQuakePacket(center.x, center.y, center.z,
                        0f, 0f, (float) radius, net.tiew.operationWild.networking.packets.to_client.OrangutanQuakePacket.RING));
        for (int i = 0; i < 24; i++) {
            double angle = Math.PI * 2.0 * i / 24;
            double cos = Math.cos(angle);
            double sin = Math.sin(angle);
            level.sendParticles(OWSkinFx.tint(this, ACID_DUST), center.x + cos * 1.2, center.y + 0.2, center.z + sin * 1.2, 0, cos, 0.45, sin, 0.55);
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.ITEM_SLIME), center.x + cos * radius * 0.6, center.y + 0.3, center.z + sin * radius * 0.6, 2, 0.2, 0.2, 0.2, 0.15);
        }
        level.sendParticles(ParticleTypes.EXPLOSION, center.x, center.y + 0.5, center.z, 2, 0.6, 0.2, 0.6, 0.0);
        level.sendParticles(OWSkinFx.tint(this, ACID_DUST), center.x, center.y + 1.0, center.z, 60, 0.6, 1.6, 0.6, 0.12);
        net.tiew.operationWild.particle.EmpressFx.wave(level, new Vec3(center.x, center.y + 0.05, center.z),
                radius, net.tiew.operationWild.particle.EmpressFx.TOXIC, 24);
        level.playSound(null, center.x, center.y, center.z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.NEUTRAL, 1.0f, 0.6f);
        level.playSound(null, center.x, center.y, center.z, SoundEvents.SLIME_SQUISH, SoundSource.NEUTRAL, 2.0f, 0.4f);
        level.playSound(null, center.x, center.y, center.z, SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 1.2f, 0.6f);

        AABB area = this.getBoundingBox().inflate(radius, 2.0, radius);
        for (LivingEntity living : level.getEntitiesOfClass(LivingEntity.class, area, this::isUltimateFoe)) {
            double distance = living.position().distanceTo(center);
            if (distance > radius) continue;
            float falloff = (float) Mth.clamp(1.0 - distance / (radius * 1.4), 0.35, 1.0);
            living.hurt(this.damageSources().mobAttack(this), this.getCombatDamage() * OWAttacksConstants.KomodoDragon.ERUPTION_IMPACT_DAMAGE * falloff);
            Vec3 away = living.position().subtract(center).multiply(1, 0, 1);
            away = away.lengthSqr() > 1.0E-4 ? away.normalize() : Vec3.directionFromRotation(0, this.yBodyRot);
            net.tiew.operationWild.core.OWUtils.launchResisted(this, living, away.x * OWAttacksConstants.KomodoDragon.ERUPTION_IMPACT_PUSH * falloff,
                    OWAttacksConstants.KomodoDragon.ERUPTION_IMPACT_LIFT * falloff, away.z * OWAttacksConstants.KomodoDragon.ERUPTION_IMPACT_PUSH * falloff);
            living.addEffect(new MobEffectInstance(MobEffects.POISON, OWAttacksConstants.KomodoDragon.POOL_POISON_TICKS,
                    OWAttacksConstants.KomodoDragon.ACID_HIT_POISON_AMPLIFIER), this);
        }
    }

    private void spawnAcidRain(ServerLevel level) {
        eruptionRainSpawned++;
        double angle = this.random.nextDouble() * Math.PI * 2.0;
        double min = OWAttacksConstants.KomodoDragon.ERUPTION_RAIN_MIN_RADIUS;
        double max = OWAttacksConstants.KomodoDragon.ERUPTION_RAIN_MAX_RADIUS;
        double radius = Math.sqrt(min * min + this.random.nextDouble() * (max * max - min * min));
        double x = this.getX() + Math.cos(angle) * radius;
        double z = this.getZ() + Math.sin(angle) * radius;
        double top = this.getY() + OWAttacksConstants.KomodoDragon.ERUPTION_RAIN_HEIGHT;
        BlockHitResult ground = level.clip(new ClipContext(new Vec3(x, top, z), new Vec3(x, this.getY() - 8, z),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, this));
        Vec3 landing = ground.getType() == HitResult.Type.MISS ? new Vec3(x, this.getY(), z) : ground.getLocation();
        Vec3 start = new Vec3(x + (this.random.nextDouble() - 0.5) * 2.0, Math.min(top, landing.y + OWAttacksConstants.KomodoDragon.ERUPTION_RAIN_HEIGHT), z + (this.random.nextDouble() - 0.5) * 2.0);
        Vec3 velocity = landing.subtract(start).normalize().scale(OWAttacksConstants.KomodoDragon.ERUPTION_RAIN_SPEED);
        boolean pool = this.random.nextInt(OWAttacksConstants.KomodoDragon.ERUPTION_RAIN_POOL_ONE_IN) == 0;
        KomodoAcidBallEntity.launchRain(level, this, start, velocity, pool);
        level.sendParticles(OWSkinFx.tint(this, ACID_DUST), landing.x, landing.y + 0.05, landing.z, 6, 0.35, 0.0, 0.35, 0.0);
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || isEruptionLocked();
    }

    @Override
    public boolean canStartCombo() {
        return super.canStartCombo() && !isEruptionLocked();
    }

    @Override
    public boolean canUseUltimate() {
        return super.canUseUltimate() && !isErupting();
    }

    @Override
    public float getRiddenSpeedVehicle(Player player) {
        if (isEruptionLocked()) return 0f;
        return super.getRiddenSpeedVehicle(player);
    }

    @Override
    public int getComboPauseDelay() {
        return getComboAttack() == 3 ? OWAttacksConstants.KomodoDragon.SLAM_RECOVERY : super.getComboPauseDelay();
    }

    @Override
    public int comboCardMaxTimer() {
        return getComboAttack() == 3
                ? OWAttacksConstants.KomodoDragon.SLAM_TIME_TO_HIT + OWAttacksConstants.KomodoDragon.SLAM_RECOVERY
                : super.comboCardMaxTimer();
    }

    @Override
    public void applyComboModification(int timeToHit) {
        super.applyComboModification(timeToHit);
        if (attackTimer != timeToHit || !(this.level() instanceof ServerLevel level)) return;

        Vec3 forward = Vec3.directionFromRotation(0f, this.getYRot());
        double reach = 1.7 * this.getScale();
        double x = this.getX() + forward.x * reach;
        double z = this.getZ() + forward.z * reach;

        if (this.getComboAttack() == 3) {
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.POOF), x, this.getY() + 0.15, z, 14, 0.6, 0.05, 0.6, 0.05);
            level.playSound(null, x, this.getY(), z, SoundEvents.GENERIC_SMALL_FALL, SoundSource.HOSTILE, 1.2f, 0.6f);
        } else if (this.getComboAttack() == 2) {
            spawnJawSnap(level, new Vec3(x, this.getY() + 0.65 * this.getScale(), z), forward);
        } else {
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.CRIT), x, this.getY() + 0.5, z, 5, 0.3, 0.2, 0.3, 0.2);
        }
    }

    @Override
    protected void onSuccessfulHit(LivingEntity entity) {
        if (this.level().isClientSide() || entity == null || this.getComboAttack() != 2) return;
        entity.addEffect(new MobEffectInstance(MobEffects.POISON, OWAttacksConstants.KomodoDragon.BITE_POISON_TICKS,
                OWAttacksConstants.KomodoDragon.BITE_POISON_AMPLIFIER), this);
        if (this.level() instanceof ServerLevel level) spawnVenomBurst(level, entity);
    }

    private void spawnJawSnap(ServerLevel level, Vec3 center, Vec3 forward) {
        Vec3 side = new Vec3(-forward.z, 0, forward.x);
        double radius = 0.7 * this.getScale();
        for (int i = 0; i < JAW_ARC_POINTS; i++) {
            double angle = Math.PI * (0.12 + 0.76 * i / (JAW_ARC_POINTS - 1));
            double across = Math.cos(angle) * radius;
            double lift = Math.sin(angle) * radius * 0.8;
            for (int jaw = -1; jaw <= 1; jaw += 2) {
                Vec3 point = center.add(side.scale(across)).add(0, lift * jaw, 0);
                Vec3 pull = center.subtract(point);
                level.sendParticles(OWSkinFx.tint(this, FANG_FLASH), point.x, point.y, point.z, 0, pull.x, pull.y, pull.z, 0.35);
            }
        }
        level.sendParticles(OWSkinFx.tint(this, ParticleTypes.CRIT), center.x, center.y, center.z, 6, 0.15, 0.1, 0.15, 0.25);
    }

    private void spawnVenomBurst(ServerLevel level, LivingEntity target) {
        double height = target.getBbHeight();
        double width = Math.max(0.4, target.getBbWidth() * 0.6);
        Vec3 core = new Vec3(target.getX(), target.getY() + height * 0.55, target.getZ());

        for (int i = 0; i < VENOM_BURST_POINTS; i++) {
            double yaw = Math.PI * 2.0 * i / VENOM_BURST_POINTS;
            double pitch = (this.random.nextDouble() - 0.35) * 1.2;
            double dx = Math.cos(yaw) * Math.cos(pitch);
            double dz = Math.sin(yaw) * Math.cos(pitch);
            double dy = Math.sin(pitch);
            level.sendParticles(OWSkinFx.tint(this, i % 3 == 0 ? VENOM_SPLASH_DARK : VENOM_SPLASH), core.x, core.y, core.z, 0, dx, dy, dz, 0.28 + this.random.nextDouble() * 0.12);
        }

        for (int i = 0; i < VENOM_HELIX_STEPS; i++) {
            double t = (double) i / VENOM_HELIX_STEPS;
            double turn = t * Math.PI * 4.0;
            double y = target.getY() + t * height * 1.1;
            for (int strand = 0; strand < 2; strand++) {
                double a = turn + strand * Math.PI;
                level.sendParticles(OWSkinFx.tint(this, VENOM_SWIRL), target.getX() + Math.cos(a) * width, y, target.getZ() + Math.sin(a) * width,
                        1, 0.0, 0.0, 0.0, 0.0);
            }
        }

        level.sendParticles(ParticleTypes.SNEEZE, core.x, core.y, core.z, 8, width * 0.4, height * 0.25, width * 0.4, 0.02);
        net.tiew.operationWild.particle.EmpressFx.wave(level, new Vec3(target.getX(), target.getY() + 0.05, target.getZ()),
                width * 2.6, net.tiew.operationWild.particle.EmpressFx.TOXIC, 12);
        level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.SLIME_SQUISH_SMALL, SoundSource.HOSTILE, 1.0f, 0.55f);
        level.playSound(null, target.getX(), target.getY(), target.getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.HOSTILE, 0.35f, 1.7f);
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
        acidReleaseTimer = 0;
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
        if (entity instanceof KomodoDragonEntity other && !other.isTame() && !this.isTame()) return true;
        return super.isAlliedTo(entity);
    }

    public boolean isAcidAlly(@Nullable Entity target) {
        if (target == null || target == this) return true;
        if (this.isTame() && target instanceof LivingEntity living && this.isUltimateAlly(living)) return true;
        if (this.hasPassenger(target) || target.getRootVehicle() == this) return true;
        if (this.isAlliedTo(target)) return true;
        if (target instanceof OWEntity other && this.getOwnerUUID() != null && this.getOwnerUUID().equals(other.getOwnerUUID())) return true;
        return target instanceof Player player && this.getOwnerUUID() != null && this.getOwnerUUID().equals(player.getUUID());
    }

    public boolean canSpitAcid() {
        return getAcidStock() > 0 && !isAttackLocked() && !isEruptionLocked() && !isKnockedOut() && !isSitting() && !isSleeping()
                && !this.isUnderWater();
    }

    public boolean spitAcid() {
        if (this.level().isClientSide()) return false;
        if (!canSpitAcid() || !(this.getControllingPassenger() instanceof Player)) return false;
        if (acidCadenceTimer > OWAttacksConstants.KomodoDragon.ACID_CADENCE_SLACK_TICKS || acidReleaseTimer > 0) return false;
        float cost = OWAttacksConstants.KomodoDragon.ACID_ENERGY;
        if (getVitalEnergy() > getVitalEnergyCapacity() - cost) {
            canShowVitalEnergyLack = true;
            return false;
        }
        if (isCombo()) {
            resetCombo(0);
            actualAttackNumber = 0;
        }

        setVitalEnergy(getVitalEnergy() + cost);
        this.entityData.set(ACID_STOCK, getAcidStock() - 1);
        this.entityData.set(ACID_SHOT, getAcidShot() + 1);
        acidCadenceTimer = OWAttacksConstants.KomodoDragon.ACID_CADENCE_TICKS;
        acidReleaseTimer = OWAttacksConstants.KomodoDragon.ACID_RELEASE_TICKS;
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.HOGLIN_ANGRY, SoundSource.NEUTRAL, 0.7f, 1.3f);
        return true;
    }

    private void tickAcid(ServerLevel level) {
        if (acidCadenceTimer > 0) acidCadenceTimer--;

        if (acidReleaseTimer > 0) {
            if (isKnockedOut() || !this.isAlive()) {
                acidReleaseTimer = 0;
            } else {
                Vec3 mouth = mouthPosition();
                level.sendParticles(OWSkinFx.tint(this, ACID_DUST), mouth.x, mouth.y, mouth.z, 2, 0.12, 0.08, 0.12, 0.01);
                if (--acidReleaseTimer == 0) releaseAcid(level);
            }
        }

        int stock = getAcidStock();
        if (stock >= OWAttacksConstants.KomodoDragon.ACID_MAX_STOCK) {
            acidRegenTimer = 0;
            return;
        }
        if (++acidRegenTimer >= OWAttacksConstants.KomodoDragon.ACID_REGEN_TICKS) {
            acidRegenTimer = 0;
            this.entityData.set(ACID_STOCK, stock + 1);
        }
    }

    private void releaseAcid(ServerLevel level) {
        Vec3 origin = mouthPosition();
        Vec3 forward = Vec3.directionFromRotation(0f, this.yBodyRot);
        Vec3 direction = acidAimDirection(origin, forward);
        KomodoAcidBallEntity.launch(level, this, origin, direction);

        level.playSound(null, origin.x, origin.y, origin.z, SoundEvents.LLAMA_SPIT, SoundSource.NEUTRAL, 1.0f, 0.7f + this.random.nextFloat() * 0.15f);
        level.playSound(null, origin.x, origin.y, origin.z, SoundEvents.SLIME_SQUISH, SoundSource.NEUTRAL, 0.6f, 0.8f);
        level.sendParticles(OWSkinFx.tint(this, ACID_DUST), origin.x, origin.y, origin.z, 10, 0.15, 0.1, 0.15, 0.04);
        level.sendParticles(OWSkinFx.tint(this, ParticleTypes.ITEM_SLIME), origin.x, origin.y, origin.z, 6, 0.1, 0.1, 0.1, 0.05);
    }

    public Vec3 mouthPosition() {
        Vec3 forward = Vec3.directionFromRotation(0f, this.yBodyRot);
        double scale = this.getScale();
        return this.position()
                .add(0, ACID_MOUTH_UP * scale, 0)
                .add(forward.scale(ACID_MOUTH_FORWARD * scale));
    }

    private Vec3 acidAimDirection(Vec3 origin, Vec3 fallback) {
        LivingEntity locked = getGazeTarget();
        if (locked != null) {
            Vec3 aim = locked.position().add(0, locked.getBbHeight() * 0.5, 0)
                    .add(locked.getDeltaMovement().multiply(1, 0, 1).scale(origin.distanceTo(locked.position()) / OWAttacksConstants.KomodoDragon.ACID_SPEED * OWAttacksConstants.KomodoDragon.GAZE_AIM_LEAD));
            Vec3 toTarget = aim.subtract(origin);
            if (toTarget.lengthSqr() > 1.0) {
                double drop = toTarget.horizontalDistance() / OWAttacksConstants.KomodoDragon.ACID_SPEED;
                return toTarget.add(0, 0.5 * OWAttacksConstants.KomodoDragon.ACID_GRAVITY * drop * drop - OWAttacksConstants.KomodoDragon.ACID_UPWARD_BOOST * drop, 0).normalize();
            }
        }
        if (!(this.getControllingPassenger() instanceof Player rider)) return fallback;

        Vec3 eye = rider.getEyePosition();
        Vec3 look = rider.getLookAngle();
        Vec3 end = eye.add(look.scale(ACID_AIM_DISTANCE));

        HitResult block = this.level().clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, rider));
        Vec3 target = block.getType() == HitResult.Type.MISS ? end : block.getLocation();

        AABB sweep = rider.getBoundingBox().expandTowards(look.scale(ACID_AIM_DISTANCE)).inflate(1.0);
        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(this.level(), rider, eye, target, sweep,
                e -> e instanceof LivingEntity && e.isAlive() && !e.isSpectator() && !isAcidAlly(e));
        if (entityHit != null) {
            Entity hit = entityHit.getEntity();
            target = hit.position().add(0, hit.getBbHeight() * 0.5, 0);
        }

        Vec3 direction = target.subtract(origin);
        if (direction.lengthSqr() < 4.0) return look;
        return direction.normalize();
    }

    private void tickClientAcid() {
        int stock = getAcidStock();
        if (clientLastStock >= 0 && stock > clientLastStock) clientAcidRegen = 0;
        clientLastStock = stock;
        if (stock < OWAttacksConstants.KomodoDragon.ACID_MAX_STOCK) {
            clientAcidRegen = Math.min(clientAcidRegen + 1, OWAttacksConstants.KomodoDragon.ACID_REGEN_TICKS);
        } else {
            clientAcidRegen = 0;
        }

        int shot = getAcidShot();
        if (shot != clientSeenShot) {
            boolean first = clientSeenShot == 0 && this.tickCount < 5;
            clientSeenShot = shot;
            if (!first) {
                this.acidSpitAnimationState.start(this.tickCount);
                acidSpitAnimationTicks = OWAttacksConstants.KomodoDragon.ACID_SPIT_ANIMATION_TICKS;
            }
        }
    }

    public void onBiteSnap() {
        if (!this.level().isClientSide()) return;
        Vec3 mouth = mouthPosition();
        this.level().playLocalSound(mouth.x, mouth.y, mouth.z, SoundEvents.EVOKER_FANGS_ATTACK, SoundSource.HOSTILE, 0.9f, 1.0f, false);
        this.level().playLocalSound(mouth.x, mouth.y, mouth.z, SoundEvents.FOX_BITE, SoundSource.HOSTILE, 1.0f, 0.6f, false);
    }

    public float acidRegenProgress() {
        return (float) clientAcidRegen / OWAttacksConstants.KomodoDragon.ACID_REGEN_TICKS;
    }

    @Override
    protected double getBaseRiderYOffset() {
        return this.getBbHeight() * RIDER_HEIGHT_FACTOR * this.getScale();
    }

    @Override
    protected float getRiderAnimYOffset() {
        return -bodyAnimY / 16.0f * this.getScale();
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction function) {
        if (!this.hasPassenger(passenger) || this.touchingUnloadedChunk()) return;

        int seat = this.getPassengers().indexOf(passenger);
        double forward = (seat == 0 ? PILOT_SEAT_FORWARD : PASSENGER_SEAT_FORWARD) * this.getScale();
        double yaw = Math.toRadians(this.yBodyRot);
        double tilt = Math.sin(Math.toRadians(this.getBodyXRot())) * forward;
        double riderY = this.getY() + getBaseRiderYOffset() + getRiderAnimYOffset() + tilt;

        passenger.fallDistance = 0f;
        function.accept(passenger, this.getX() - Math.sin(yaw) * forward, riderY, this.getZ() + Math.cos(yaw) * forward);
        if (seat == 0 && passenger instanceof LivingEntity living) living.yBodyRot = this.yBodyRot;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().size() < MAX_RIDERS;
    }

    @Override
    public boolean isControlledByLocalInstance() {
        Entity controlling = this.getControllingPassenger();
        if (controlling == null) return super.isControlledByLocalInstance();
        return this.getPassengers().indexOf(controlling) == 0 && super.isControlledByLocalInstance();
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

            this.setVariant(chooseKomodoDragonVariant());
            this.setInitialVariant(this.getVariant());
        }
        this.foodWanted = FOOD_WANTED_MIN + this.random.nextInt(FOOD_WANTED_MAX - FOOD_WANTED_MIN + 1);
        return data;
    }

    private KomodoDragonVariant chooseKomodoDragonVariant() {
        int roll = this.random.nextInt(100);
        if (roll < 15) return KomodoDragonVariant.RED;
        if (roll < 40) return KomodoDragonVariant.GREEN;
        return KomodoDragonVariant.DEFAULT;
    }

    // ==================================================
    //                    ANIMATIONS
    // ==================================================

    private void setupAnimationState() {
        createIdleAnimation(true);
        createSitAnimation(true);

        boolean napPose = this.isNapping() || (this.isSleeping() && !this.hasSedationAnimations());
        createTransitionAnimation("komodoNapIn", napInState, napPose, NAP_TRANSITION_TICKS);
        createTransitionAnimation("komodoNapOut", napOutState, !napPose, NAP_TRANSITION_TICKS);

        int eruption = getEruptionTicks();
        if (eruption > 0 && !eruptionAnimationState.isStarted()) {
            eruptionAnimationState.start(this.tickCount - (OWAttacksConstants.KomodoDragon.ERUPTION_TICKS - eruption));
        } else if (eruption <= 0 && eruptionAnimationState.isStarted()) {
            eruptionAnimationState.stop();
        }

        if (acidSpitAnimationTicks > 0 && --acidSpitAnimationTicks <= 0) this.acidSpitAnimationState.stop();
        if (isKnockedOut() && this.acidSpitAnimationState.isStarted()) {
            acidSpitAnimationTicks = 0;
            this.acidSpitAnimationState.stop();
        }

        handleIdleGestures();
        setupComboAnimations();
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
                && !this.isInWater() && !this.isCombo() && !isAcidSpitting() && !isKnockedOut() && !isErupting();
    }

    private void setupComboAnimations() {
        setupComboAnimation(1, attack1Combo, attack1ComboTimer, (int) (30 / comboSpeedMultiplier));
        setupComboAnimation(2, attack2Combo, attack2ComboTimer, (int) (28 / comboSpeedMultiplier));
        setupComboAnimation(3, attack3Combo, attack3ComboTimer, (int) (39 / comboSpeedMultiplier));
    }

    private void setupComboAnimation(int comboNumber, AnimationState animationState, int timer, int maxTimer) {
        timer = tickComboAnimation(comboNumber, animationState, timer, maxTimer, this.isCombo(comboNumber));

        switch (comboNumber) {
            case 1: attack1ComboTimer = timer; break;
            case 2: attack2ComboTimer = timer; break;
            case 3: attack3ComboTimer = timer; break;
        }
    }

    public boolean isAcidSpitting() {
        return this.acidSpitAnimationState.isStarted();
    }

    // ==================================================
    //                    ACCESSEURS
    // ==================================================

    @Override
    public void setVariant(OWEntity entity, int variant) {
        if (entity instanceof KomodoDragonEntity komodo) {
            komodo.setVariant(KomodoDragonVariant.byId(variant));
            komodo.setInitialVariant(KomodoDragonVariant.byId(variant));
        }
    }

    public KomodoDragonVariant getVariant() {
        return KomodoDragonVariant.byId(this.getTypeVariant() & 255);
    }

    public void setVariant(KomodoDragonVariant variant) {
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

    public KomodoDragonVariant getInitialVariant() {
        return KomodoDragonVariant.byId(this.entityData.get(DATA_INITIAL_VARIANT));
    }

    public void setInitialVariant(KomodoDragonVariant variant) {
        this.entityData.set(DATA_INITIAL_VARIANT, variant.getId());
    }

    public int getAcidStock() { return this.entityData.get(ACID_STOCK); }

    public int getAcidShot() { return this.entityData.get(ACID_SHOT); }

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
        tag.putInt("acidStock", this.getAcidStock());
        tag.putInt("ultimateKillCount", this.getUltimateKillCount());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(DATA_INITIAL_VARIANT, tag.getInt("getInitialVariant"));
        this.entityData.set(VARIANT, tag.getInt("Variant"));
        this.foodGiven = tag.getInt("foodGiven");
        this.foodWanted = tag.getInt("foodWanted");
        if (tag.contains("acidStock")) {
            this.entityData.set(ACID_STOCK, Mth.clamp(tag.getInt("acidStock"), 0, OWAttacksConstants.KomodoDragon.ACID_MAX_STOCK));
        }
        setUltimateKillCount(tag.getInt("ultimateKillCount"));
        if (this.getSkinIndex() != 0) { this.nbtRestoring = true; this.changeSkin(this.getSkinIndex(), false); this.nbtRestoring = false; }
    }

    @Override
    protected int getDefaultSkinIndex() { return DEFAULT_SKIN_INDEX; }

    private static final List<OWSedationImpact> SEDATION_IMPACTS = List.of(
            new OWSedationImpact(18, 0f, 2f, 1.0f)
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

    class KomodoDragonMeleeAttackGoal extends MeleeAttackGoal {

        public KomodoDragonMeleeAttackGoal() {
            super(KomodoDragonEntity.this, 1.4, true);
        }

        @Override
        public boolean canUse() {
            if (KomodoDragonEntity.this.isSedatedFleeing() || KomodoDragonEntity.this.isAcidSpitting()) return false;
            return super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            if (KomodoDragonEntity.this.isSedatedFleeing()) return false;
            return super.canContinueToUse();
        }

        @Override
        public void start() {
            super.start();
            KomodoDragonEntity.this.setRunning(true);
        }

        @Override
        public void stop() {
            super.stop();
            KomodoDragonEntity.this.setRunning(false);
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

            if (!KomodoDragonEntity.this.isCombo()) {
                KomodoDragonEntity.this.setCombo(true, 1);
            } else if (KomodoDragonEntity.this.isPauseCombo()) {
                KomodoDragonEntity.this.playerContinueCombo = true;
            }
        }
    }

    public static boolean checkKomodoSpawnRules(net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.animal.Animal> type, net.minecraft.world.level.LevelAccessor level, net.minecraft.world.entity.MobSpawnType spawnType, net.minecraft.core.BlockPos pos, net.minecraft.util.RandomSource random) {
        net.minecraft.core.BlockPos below = pos.below();
        net.minecraft.world.level.block.state.BlockState ground = level.getBlockState(below);
        boolean valid = ground.is(net.minecraft.tags.BlockTags.ANIMALS_SPAWNABLE_ON) || ground.is(net.minecraft.tags.BlockTags.SAND)
                || ground.is(net.minecraft.world.level.block.Blocks.COARSE_DIRT);
        return valid && level.getFluidState(pos).isEmpty() && isBrightEnoughToSpawn(level, pos);
    }

    @Override
    public boolean checkSpawnRules(net.minecraft.world.level.LevelAccessor level, net.minecraft.world.entity.MobSpawnType spawnType) {
        return true;
    }
}
