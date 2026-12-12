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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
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
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.core.OWPlacedBlocks;
import net.tiew.operationWild.core.OWTags;
import net.tiew.operationWild.core.OWUtils;
import net.tiew.operationWild.effect.OWEffects;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.OWSemiWaterEntity;
import net.tiew.operationWild.entity.attacks.OWAttackIds;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import net.tiew.operationWild.entity.blubber.WalrusBlubber;
import net.tiew.operationWild.entity.blubber.WalrusStuckProjectile;
import net.tiew.operationWild.entity.breakout.OWBreakLevel;
import net.tiew.operationWild.entity.config.IOWEntity;
import net.tiew.operationWild.entity.config.IOWRideable;
import net.tiew.operationWild.entity.config.IOWTamable;
import net.tiew.operationWild.entity.config.OWEntityConfig;
import net.tiew.operationWild.entity.goals.NapGoal;
import net.tiew.operationWild.entity.goals.global.OWBreedGoal;
import net.tiew.operationWild.entity.goals.global.OWRandomLookAroundGoal;
import net.tiew.operationWild.entity.misc.WalrusIceSpikeEntity;
import net.tiew.operationWild.entity.taming.OWSedationImpact;
import net.tiew.operationWild.entity.variants.WalrusVariant;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.networking.packets.to_client.OWAttackRejectedPacket;
import net.tiew.operationWild.particle.EmpressFx;
import net.tiew.operationWild.particle.OWParticles;
import net.tiew.operationWild.team.OWArenaManager;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class WalrusEntity extends OWSemiWaterEntity implements IOWEntity, IOWTamable, IOWRideable {
    // ==================================================
    //              CONSTANTES PRINCIPALES
    // ==================================================

    public static final double TAMING_EXPERIENCE = 170.0;
    public static final int MAX_SOMNOLENCE = 3400;
    public static final int SOMNOLENCE_LOSS_INTERVAL = 3;
    public static final int SOMNOLENCE_LOSS_INTERVAL_ASLEEP = 6;
    public static final int FOOD_WANTED_MIN = 8;
    public static final int FOOD_WANTED_MAX = 14;
    public static final int ENTITY_COLOR = 0x915C48;
    public static final int DEFAULT_SKIN_INDEX = 1;
    public static final int NAP_TRANSITION_TICKS = 25;

    public static final double BASE_HEALTH = 45.0;
    public static final double BASE_DAMAGE = 8.0;
    public static final double BASE_SPEED = 0.155;

    public static final int BLUBBER_NONE = 0;
    public static final int BLUBBER_HOLD = 1;
    public static final int BLUBBER_RELEASE = 2;

    private static final float MAX_VITAL_ENERGY = 380f;
    private static final float ROTATION_SPEED_LAND = 0.10f;
    private static final float ROTATION_SPEED_WATER = 0.13f;
    private static final float ROTATION_SPEED_BLUBBER = 0.06f;
    private static final float WILD_SWIM_CAP = 0.17f;
    private static final float WILD_SWIM_CHASE_BONUS = 1.2f;
    private static final double RIDER_HEIGHT_FACTOR = 0.8;
    private static final float BANK_MAX_ANGLE_LAND = 14f;
    private static final float BANK_MAX_ANGLE_WATER = 40f;
    private static final float MODEL_ORIGIN_Y = 1.501f;
    private static final Vector3f RIDER_FEET_IN_CHEST = new Vector3f(0f, -4f / 16f, 0f);
    private static final Vector3f REST_RIDER_FEET_MODEL = new Vector3f(0f, 8f / 16f, 0f);
    private static final float MODEL_CENTRE_Y = 12f;
    private static final int SEDATION_WAKE_TICKS = 50;
    private static final int SIT_TRANSITION_TICKS = 15;
    private static final int IDLE_GESTURE_MIN_DELAY = 360;
    private static final int IDLE_GESTURE_MAX_DELAY = 900;
    private static final int IDLE_GESTURES = 4;
    private static final int[] IDLE_GESTURE_TICKS = {60, 60, 70, 60};
    private static final double ICE_BREAK_MIN_SPEED = 0.06;
    private static final int ICE_BREAK_MAX_PER_TICK = 10;
    private static final float JIGGLE_SPRING = 0.34f;
    private static final float JIGGLE_DAMPING = 0.2f;
    private static final float JIGGLE_CATCH_KICK = 0.16f;
    private static final float JIGGLE_RELEASE_KICK = 0.34f;

    private static final EntityDataAccessor<Integer> DATA_INITIAL_VARIANT = SynchedEntityData.defineId(WalrusEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ULTIMATE_KILL_COUNT = SynchedEntityData.defineId(WalrusEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BLUBBER_PHASE = SynchedEntityData.defineId(WalrusEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BLUBBER_COUNT = SynchedEntityData.defineId(WalrusEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> WALL_TICK = SynchedEntityData.defineId(WalrusEntity.class, EntityDataSerializers.INT);

    // ==================================================
    //             COMPTEURS ET ANIMATIONS
    // ==================================================

    public final AnimationState bellowAnimationState = new AnimationState();
    public final AnimationState scratchAnimationState = new AnimationState();
    public final AnimationState stretchAnimationState = new AnimationState();
    public final AnimationState clapAnimationState = new AnimationState();
    public final AnimationState blubberBraceAnimationState = new AnimationState();
    public final AnimationState blubberHoldAnimationState = new AnimationState();
    public final AnimationState blubberReleaseAnimationState = new AnimationState();
    public final AnimationState tuskWallAnimationState = new AnimationState();
    public final AnimationState napInState = new AnimationState();
    public final AnimationState napOutState = new AnimationState();

    private int idleGestureCooldown = IDLE_GESTURE_MIN_DELAY;
    private int idleGestureTicks = 0;
    private int idleGestureIndex = -1;

    // ==================================================
    //                VARIABLES PROPRES
    // ==================================================

    public volatile Matrix4f boneMatrix = null;

    private final WalrusBlubber blubber = new WalrusBlubber(this);
    private int blubberTicks = 0;

    private final List<WalrusIceSpikeEntity> spikes = new ArrayList<>();
    private Vec3 wallForward = new Vec3(0, 0, 1);
    private Vec3 wallCentre = Vec3.ZERO;

    private double lastTickX = Double.NaN;
    private double lastTickY = Double.NaN;
    private double lastTickZ = Double.NaN;
    private double measuredSpeed = 0.0;

    public final List<WalrusStuckProjectile> stuckProjectiles = new ArrayList<>();
    private int clientBlubberPhase = BLUBBER_NONE;
    private int clientBlubberTicks = 0;
    private int clientBlubberCount = 0;
    private int clientWallTick = 0;
    private float holdBlend, holdBlendO;
    private float runBlend, runBlendO;
    private float jiggle, jiggleO;
    private float jiggleVelocity = 0f;
    private float blubberShake = 0f;

    // ==================================================
    //            INTELLIGENCE ARTIFICIELLE
    // ==================================================

    public WalrusEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, BASE_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, BASE_SPEED)
                .add(Attributes.FOLLOW_RANGE, 24.0D)
                .add(Attributes.ATTACK_DAMAGE, BASE_DAMAGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8D)
                .add(Attributes.ARMOR, 2.0D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();

        this.goalSelector.addGoal(2, new WalrusMeleeAttackGoal());
        this.goalSelector.addGoal(5, new NapGoal(this, 1f, 800, true));
        this.goalSelector.addGoal(10, new OWBreedGoal(this, 1.0D));
        this.goalSelector.addGoal(10, new RandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(11, new OWRandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_INITIAL_VARIANT, -1);
        builder.define(ULTIMATE_KILL_COUNT, 0);
        builder.define(BLUBBER_PHASE, BLUBBER_NONE);
        builder.define(BLUBBER_COUNT, 0);
        builder.define(WALL_TICK, 0);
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
    public boolean hasStandardHeadPose() {
        return getBlubberPhase() == BLUBBER_NONE && !isWallWindup();
    }

    @Override
    public float headHitboxRootPitch() {
        return this.isTame() ? 0f : Mth.clamp(this.getTargetPitch(), -30f, 30f);
    }

    @Override
    public List<EntityType<?>> getValidTamingProjectiles() {
        return List.of(OWEntityRegistry.TRANQUILIZER_ARROW.get(), OWEntityRegistry.TRANQUILIZER_WOODEN_STINGER.get(),
                OWEntityRegistry.SLINGSHOT_PROJECTILE.get(), OWEntityRegistry.TRANQUILIZER_DART.get());
    }

    @Override
    public float sedatedFleeSpeed() {
        return 3.2f;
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
        resetAttacks();
    }

    @Override
    public OWEntityConfig.Archetypes getArchetype() {
        return OWEntityConfig.Archetypes.TANK;
    }

    @Override
    public OWEntityConfig.Diet getDiet() {
        return OWEntityConfig.Diet.CARNIVOROUS;
    }

    @Override
    public OWEntityConfig.Temperament getTemperament() {
        return OWEntityConfig.Temperament.NEUTRAL;
    }

    @Override
    public float vehicleRunSpeedMultiplier() {
        return 2.9f;
    }

    @Override
    public float vehicleWalkSpeedMultiplier() {
        return 1.6f;
    }

    @Override
    public float vehicleComboSpeedMultiplier() {
        return 1.5f;
    }

    @Override
    public float vehicleWaterSpeedDivider() {
        return 0.6f;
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
        return OWItems.KODIAK_SADDLE.get();
    }

    @Override
    public ResourceLocation getTamingAdvancement() {
        return OWAdvancements.WALRUS_TAMED_ADVANCEMENT;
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
    protected float runningEnergyCost() {
        return this.isInWater() ? 0.4f : super.runningEnergyCost();
    }

    @Override
    protected boolean pausesEnergyRecovery() {
        return super.pausesEnergyRecovery() || isBlubberHolding();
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
        return true;
    }

    @Override
    public Matrix4f riderBoneMatrix() {
        return this.boneMatrix;
    }

    @Override
    public float getRotationSpeed() {
        if (isWallWindup()) return 0f;
        if (isBlubberActive()) return ROTATION_SPEED_BLUBBER;
        return this.isInWater() ? ROTATION_SPEED_WATER : ROTATION_SPEED_LAND;
    }

    @Override
    protected boolean canLean() {
        return !this.isSitting() && !this.isSleeping() && !this.isNapping() && !isWallWindup();
    }

    @Override
    protected float swimPitchLimit() {
        return 35f;
    }

    @Override
    protected float bankMaxAngle() {
        return this.isVisuallyInWater() ? BANK_MAX_ANGLE_WATER : BANK_MAX_ANGLE_LAND;
    }

    @Override
    protected float bankReferenceYawRate(boolean ridden) {
        if (this.isVisuallyInWater()) return super.bankReferenceYawRate(ridden);
        return ridden ? 7.0f : 3.0f;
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
        return OWAttacksConstants.Walrus.BLUBBER_COOLDOWN_TICKS;
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
        return OWEntityRegistry.WALRUS.get().create(serverLevel);
    }

    @Override
    public boolean isFood(ItemStack itemStack) {
        return itemStack.is(OWTags.Items.WALRUS_FOOD);
    }

    @Override
    public float getScale() {
        return super.getScale() <= 0 ? 1f : super.getScale();
    }

    @Override
    public int getMaxDepth() {
        return this.isTame() ? 40 : 14;
    }

    @Override
    public float getSwimSpeed() {
        return this.getSpeed() * 5;
    }

    @Override
    public float wildSwimSpeedCap() {
        return this.getTarget() != null ? WILD_SWIM_CAP * WILD_SWIM_CHASE_BONUS : WILD_SWIM_CAP;
    }

    @Override
    public int getMaxAirSupply() {
        return 300 * 8;
    }

    @Override
    protected int increaseAirSupply(int currentAir) {
        return currentAir + 12;
    }

    @Override
    public boolean canFreeze() {
        return false;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        if (isNapping() || isSleeping()) return null;
        return SoundEvents.POLAR_BEAR_AMBIENT;
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.POLAR_BEAR_HURT;
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return SoundEvents.POLAR_BEAR_DEATH;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 320;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.6f;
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
        this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.SLIME_BLOCK_STEP, this.getSoundSource(),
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

        boolean belly = this.getComboAttack() == 3;
        createCombo(belly ? OWAttacksConstants.Walrus.BELLY_TIME_MAX : OWAttacksConstants.Walrus.COMBO_TIME_MAX,
                belly ? OWAttacksConstants.Walrus.BELLY_TIME_TO_HIT : OWAttacksConstants.Walrus.COMBO_TIME_TO_HIT,
                belly ? SoundEvents.SLIME_ATTACK : SoundEvents.PLAYER_ATTACK_STRONG,
                OWAttacksConstants.Walrus.COMBO_WIDTH, OWAttacksConstants.Walrus.COMBO_HEIGHT,
                OWAttacksConstants.Walrus.COMBO_REACH, belly,
                belly ? OWAttacksConstants.Walrus.BELLY_KNOCKBACK : OWAttacksConstants.Walrus.COMBO_KNOCKBACK);

        if (isPauseCombo() && belly) {
            resetCombo(0);
            actualAttackNumber = 0;
        }
        setTamingPercentage(this.foodGiven, this.foodWanted);

        if (this.level().isClientSide()) setupAnimationState();
        if (this.isInResurrection()) this.setSleeping(true);

        // ------------ FONCTIONNEMENT PROPRE ------------

        if (this.level() instanceof ServerLevel serverLevel) {
            if (!this.isVehicle()) {
                if (this.getState() == 2) this.setRunning(true);
                else if (this.getTarget() == null) this.setRunning(false);
            }
            measureSpeed();
            tickBlubber(serverLevel);
            tickWall(serverLevel);
            tickIceBreaking(serverLevel);
        } else {
            tickClientBlubber();
            tickClientWall();
        }
    }

    @Override
    public int getComboPauseDelay() {
        return getComboAttack() == 3 ? OWAttacksConstants.Walrus.BELLY_RECOVERY : super.getComboPauseDelay();
    }

    @Override
    public int comboCardMaxTimer() {
        return getComboAttack() == 3
                ? OWAttacksConstants.Walrus.BELLY_TIME_TO_HIT + OWAttacksConstants.Walrus.BELLY_RECOVERY
                : super.comboCardMaxTimer();
    }

    @Override
    public void applyComboModification(int timeToHit) {
        super.applyComboModification(timeToHit);
        if (attackTimer != timeToHit || !(this.level() instanceof ServerLevel level)) return;

        Vec3 forward = Vec3.directionFromRotation(0f, this.getYRot());
        double reach = 1.8 * this.getScale();
        double x = this.getX() + forward.x * reach;
        double z = this.getZ() + forward.z * reach;

        if (this.getComboAttack() == 3) {
            level.sendParticles(ParticleTypes.POOF, x, this.getY() + 0.5, z, 12, 0.5, 0.3, 0.5, 0.06);
        } else {
            level.sendParticles(ParticleTypes.CRIT, x, this.getY() + 0.8, z, 7, 0.4, 0.3, 0.4, 0.2);
        }
        level.playSound(null, x, this.getY(), z, SoundEvents.POLAR_BEAR_WARNING, SoundSource.NEUTRAL, 0.6f, 0.7f + this.random.nextFloat() * 0.15f);
    }

    @Override
    public void attackEntitiesInFront(float attackDamage, SoundEvent sound, double width, double height, double reach, float knockback) {
        float damage = this.getComboAttack() == 3
                ? attackDamage * (1f + OWAttacksConstants.Walrus.BELLY_DAMAGE_BONUS)
                : attackDamage;
        super.attackEntitiesInFront(damage, sound, width, height, reach, knockback);
    }

    @Override
    public void hurtAfterCombo(LivingEntity entity, int comboAttack) {
        if (this.level().isClientSide() || entity == null || comboAttack != 3) return;
        if (entity == this.getControllingPassenger()) return;
        if (entity instanceof Player player && player.isCreative()) return;

        OWUtils.pushResisted(this, entity, 0, OWAttacksConstants.Walrus.BELLY_LIFT, 0);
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
    public boolean killedEntity(ServerLevel level, LivingEntity target) {
        int kills = getUltimateKillCount();
        if (kills < OWAttacksConstants.Walrus.WALL_KILLS_REQUIRED) setUltimateKillCount(kills + 1);
        return super.killedEntity(level, target);
    }

    @Override
    public void die(DamageSource damageSource) {
        resetAttacks();
        super.die(damageSource);
        if (!this.level().isClientSide() && this.isSaddled()) {
            this.spawnAtLocation(acceptSaddle());
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (reason.shouldDestroy()) resetAttacks();
        super.remove(reason);
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        if (entity instanceof WalrusEntity other && !other.isTame() && !this.isTame()) return true;
        return super.isAlliedTo(entity);
    }

    public boolean isWallAlly(@Nullable Entity entity) {
        if (entity == null || entity == this) return true;
        if (this.hasPassenger(entity) || entity.getRootVehicle() == this) return true;
        if (this.isAlliedTo(entity)) return true;
        return this.getOwnerUUID() != null && this.getOwnerUUID().equals(entity.getUUID());
    }

    @Override
    public void knockback(double strength, double x, double z) {
        if (isBlubberActive() || isWallWindup()) return;
        super.knockback(strength, x, z);
    }

    @Override
    public void onStunned() {
        super.onStunned();
        releaseBlubber();
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || isWallWindup();
    }

    @Override
    public boolean canStartCombo() {
        return super.canStartCombo() && !isBlubberActive() && !isWallWindup();
    }

    @Override
    public boolean canUseUltimate() {
        return super.canUseUltimate() && !isBlubberActive() && !isWallWindup() && !isWallDrowned();
    }

    @Override
    public void setCombo(boolean isCombo, int numberOfAttacks) {
        if (isCombo && !canStartCombo()) return;
        super.setCombo(isCombo, numberOfAttacks);
    }

    @Override
    public float getRiddenSpeedVehicle(Player player) {
        if (isWallWindup()) {
            resetRiddenSpeed();
            return 0f;
        }
        float speed = super.getRiddenSpeedVehicle(player);
        return isBlubberActive() ? speed * OWAttacksConstants.Walrus.BLUBBER_SPEED_FACTOR : speed;
    }

    private void measureSpeed() {
        double speed = 0.0;
        if (!Double.isNaN(lastTickX)) {
            double dx = this.getX() - lastTickX;
            double dy = this.getY() - lastTickY;
            double dz = this.getZ() - lastTickZ;
            speed = Math.min(Math.sqrt(dx * dx + dy * dy + dz * dz), 2.0);
        }
        lastTickX = this.getX();
        lastTickY = this.getY();
        lastTickZ = this.getZ();
        measuredSpeed = speed;
    }

    private void resetAttacks() {
        if (!(this.level() instanceof ServerLevel serverLevel)) return;
        blubber.spill(serverLevel);
        if (getBlubberPhase() != BLUBBER_NONE) setBlubberPhase(BLUBBER_NONE);
        meltWall();
        setWallTick(0);
    }

    // ------------ RANCUNE DE GRAISSE ------------

    public boolean canBraceBlubber() {
        return getBlubberPhase() == BLUBBER_NONE
                && !isWallWindup()
                && !this.isSitting()
                && !this.isKnockedOut()
                && !this.isSleeping()
                && !this.isAttackLocked();
    }

    public boolean hasBlubberEnergy() {
        return getVitalEnergy() <= getVitalEnergyCapacity() - OWAttacksConstants.Walrus.BLUBBER_ENERGY;
    }

    public void startBlubber() {
        if (!(this.level() instanceof ServerLevel serverLevel)) return;
        if (!canBraceBlubber() || isSecondaryOnCooldown() || this.isCombo()
                || !(this.getControllingPassenger() instanceof Player)) {
            rejectBlubber();
            return;
        }
        if (!hasBlubberEnergy()) {
            canShowVitalEnergyLack = true;
            rejectBlubber();
            return;
        }

        setVitalEnergy(getVitalEnergy() + OWAttacksConstants.Walrus.BLUBBER_ENERGY);
        endSlide();
        setBlubberPhase(BLUBBER_HOLD);
        serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PUFFER_FISH_BLOW_UP, SoundSource.NEUTRAL, 1.4f, 0.5f);
        serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.POLAR_BEAR_AMBIENT, SoundSource.NEUTRAL, 1.0f, 0.5f);
    }

    public void releaseBlubber() {
        if (this.level().isClientSide() || getBlubberPhase() != BLUBBER_HOLD) return;
        setBlubberPhase(BLUBBER_RELEASE);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.SLIME_SQUISH, SoundSource.NEUTRAL, 1.2f, 0.45f);
    }

    private void rejectBlubber() {
        if (this.getControllingPassenger() instanceof ServerPlayer player) {
            PacketDistributor.sendToPlayer(player, new OWAttackRejectedPacket(this.getId(), OWAttackIds.WALRUS_BLUBBER));
        }
    }

    private void setBlubberPhase(int phase) {
        blubberTicks = 0;
        this.entityData.set(BLUBBER_PHASE, phase);
    }

    private void tickBlubber(ServerLevel level) {
        blubber.tickSpill(level);

        int phase = getBlubberPhase();
        if (phase == BLUBBER_NONE) return;
        blubberTicks++;

        if (this.isKnockedOut() || this.isSleeping() || !this.isAlive()) {
            blubber.spill(level);
            setBlubberPhase(BLUBBER_NONE);
            return;
        }

        if (phase == BLUBBER_HOLD) tickBlubberHold(level);
        else tickBlubberRelease(level);
    }

    private void tickBlubberHold(ServerLevel level) {
        blubber.scan(level);

        setVitalEnergy(Math.min(getVitalEnergyCapacity(), getVitalEnergy() + OWAttacksConstants.Walrus.BLUBBER_ENERGY_PER_TICK));
        boolean drained = getVitalEnergy() >= getVitalEnergyCapacity();
        if (drained) canShowVitalEnergyLack = true;

        if (blubberTicks % 14 == 0) {
            level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.SLIME_BLOCK_STEP, SoundSource.NEUTRAL, 0.6f, 0.5f);
        }
        boolean riderless = !(this.getControllingPassenger() instanceof Player) || this.isSitting();
        if (drained || riderless || blubberTicks >= OWAttacksConstants.Walrus.BLUBBER_MAX_TICKS) releaseBlubber();
    }

    private void tickBlubberRelease(ServerLevel level) {
        if (blubberTicks < OWAttacksConstants.Walrus.RELEASE_IMPACT_TICK) {
            blubber.scan(level);
        } else if (blubberTicks == OWAttacksConstants.Walrus.RELEASE_IMPACT_TICK) {
            burstBlubber(level);
        }
        if (blubberTicks >= OWAttacksConstants.Walrus.RELEASE_TICKS) setBlubberPhase(BLUBBER_NONE);
    }

    private void burstBlubber(ServerLevel level) {
        int released = blubber.release(level);
        float force = Mth.clamp((float) released / OWAttacksConstants.Walrus.BLUBBER_FULL_FORCE_COUNT, 0f, 1f);

        if (released > 0) startSecondaryCooldown();
        else setSecondaryCooldown(OWAttacksConstants.Walrus.BLUBBER_EMPTY_COOLDOWN_TICKS);

        Vec3 centre = this.getBoundingBox().getCenter();
        level.playSound(null, centre.x, centre.y, centre.z, SoundEvents.SLIME_ATTACK, SoundSource.NEUTRAL, Mth.lerp(force, 1.0f, 2.0f), 0.5f);
        level.playSound(null, centre.x, centre.y, centre.z, SoundEvents.POLAR_BEAR_WARNING, SoundSource.NEUTRAL, 1.4f, 0.55f);
        if (released > 0) {
            level.playSound(null, centre.x, centre.y, centre.z, SoundEvents.CROSSBOW_SHOOT, SoundSource.NEUTRAL, 1.2f, 0.6f);
            level.playSound(null, centre.x, centre.y, centre.z, SoundEvents.BREEZE_WIND_CHARGE_BURST, SoundSource.NEUTRAL, Mth.lerp(force, 0.5f, 1.2f), 0.8f);
        }
        level.sendParticles(ParticleTypes.POOF, centre.x, centre.y, centre.z, 14 + (int) (20 * force), 1.1, 0.7, 1.1, 0.12);
        if (released > 0) EmpressFx.wave(level, this.position().add(0, 0.15, 0), Mth.lerp(force, 3.0f, 5.0f), WAVE_BLUBBER_COLOR, 10);

        repelAround(level, force);
    }

    private static final int WAVE_BLUBBER_COLOR = 0xE8C9A4;

    private void repelAround(ServerLevel level, float force) {
        double reach = OWAttacksConstants.Walrus.BURST_REACH;
        double push = Mth.lerp(force, OWAttacksConstants.Walrus.BURST_PUSH_MIN, OWAttacksConstants.Walrus.BURST_PUSH_MAX);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(reach, 1.0, reach))) {
            if (isWallAlly(target) || !target.isAlive() || target.isSpectator()) continue;
            if (target instanceof Player player && player.isCreative()) continue;
            Vec3 away = target.position().subtract(this.position()).multiply(1, 0, 1);
            away = away.lengthSqr() < 1.0e-4 ? Vec3.directionFromRotation(0f, this.getYRot()) : away.normalize();
            OWUtils.pushResisted(this, target, away.x * push, 0.25 + 0.2 * force, away.z * push);
            target.hurtMarked = true;
        }
    }

    public void onBlubberCatch(int count) {
        setBlubberCount(count);
        this.setFighting(true);
    }

    public boolean canStickOnClient(Projectile projectile) {
        return getBlubberCount() < OWAttacksConstants.Walrus.BLUBBER_CAPACITY && WalrusBlubber.isCatchable(this, projectile);
    }

    public void onProjectileStuck(WalrusStuckProjectile projectile) {
        if (stuckProjectiles.size() >= OWAttacksConstants.Walrus.BLUBBER_CAPACITY) return;
        stuckProjectiles.add(projectile);
    }

    public void clearStuckProjectiles() {
        stuckProjectiles.clear();
    }

    public Vector3f worldToModel(Vec3 world) {
        Vector3f direction = rotateToModel(world.subtract(this.position()));
        float scale = this.modelRenderScale();
        return new Vector3f(direction.x / scale * 16f, (MODEL_ORIGIN_Y + direction.y / scale) * 16f - MODEL_CENTRE_Y, direction.z / scale * 16f);
    }

    public Vector3f worldToModelDirection(Vec3 world) {
        return rotateToModel(world).normalize();
    }

    private Vector3f rotateToModel(Vec3 world) {
        double yaw = Math.toRadians(this.yBodyRot);
        double cos = Math.cos(yaw);
        double sin = Math.sin(yaw);
        return new Vector3f((float) (world.x * cos + world.z * sin), (float) -world.y, (float) (world.x * sin - world.z * cos));
    }

    public Vec3 modelToWorld(Vector3f model) {
        double scale = this.modelRenderScale() / 16.0;
        double yaw = Math.toRadians(this.yBodyRot);
        double cos = Math.cos(yaw);
        double sin = Math.sin(yaw);
        return new Vec3(this.getX() + (model.x * cos + model.z * sin) * scale,
                this.getY() + (MODEL_ORIGIN_Y * 16f - (model.y + MODEL_CENTRE_Y)) * scale,
                this.getZ() + (model.x * sin - model.z * cos) * scale);
    }

    private void tickClientBlubber() {
        int phase = getBlubberPhase();
        if (phase != clientBlubberPhase) {
            onClientBlubberPhase(phase);
            clientBlubberPhase = phase;
            clientBlubberTicks = 0;
        } else {
            clientBlubberTicks++;
        }
        if (phase == BLUBBER_NONE && clientBlubberTicks > 10 && !stuckProjectiles.isEmpty()) clearStuckProjectiles();

        holdBlendO = holdBlend;
        holdBlend = approach(holdBlend, phase == BLUBBER_HOLD ? 1f : 0f, phase == BLUBBER_HOLD ? 1f / 9f : 1f / 4f);
        if (holdBlend <= 0f && phase != BLUBBER_HOLD) this.blubberHoldAnimationState.stop();

        runBlendO = runBlend;
        runBlend = approach(runBlend, this.isRunning() || this.getState() == 2 ? 1f : 0f, 0.2f);

        int count = getBlubberCount();
        if (count > clientBlubberCount) {
            jiggleVelocity -= JIGGLE_CATCH_KICK;
            blubberShake = Math.max(blubberShake, 0.3f);
        }
        clientBlubberCount = count;

        if (phase == BLUBBER_RELEASE && clientBlubberTicks == OWAttacksConstants.Walrus.RELEASE_IMPACT_TICK) {
            jiggleVelocity += JIGGLE_RELEASE_KICK;
            blubberShake = Math.max(blubberShake, 0.8f);
        }

        jiggleO = jiggle;
        jiggleVelocity += -jiggle * JIGGLE_SPRING - jiggleVelocity * JIGGLE_DAMPING;
        jiggle = Mth.clamp(jiggle + jiggleVelocity, -0.3f, 0.3f);

        blubberShake *= 0.84f;
        if (blubberShake < 0.01f) blubberShake = 0f;

        for (WalrusStuckProjectile stuck : stuckProjectiles) stuck.tick();
    }

    private void onClientBlubberPhase(int phase) {
        switch (phase) {
            case BLUBBER_HOLD -> {
                this.blubberReleaseAnimationState.stop();
                this.blubberBraceAnimationState.start(this.tickCount);
                this.blubberHoldAnimationState.start(this.tickCount);
                clientBlubberCount = getBlubberCount();
            }
            case BLUBBER_RELEASE -> {
                this.blubberBraceAnimationState.stop();
                this.blubberReleaseAnimationState.start(this.tickCount);
            }
            default -> this.blubberBraceAnimationState.stop();
        }
    }

    // ------------ MURAILLE DE DÉFENSES ------------

    public boolean activateTuskWall() {
        if (!(this.level() instanceof ServerLevel serverLevel)) return false;
        if (isWallActive()) return shatterWall(serverLevel);
        if (getUltimateKillCount() < OWAttacksConstants.Walrus.WALL_KILLS_REQUIRED) return false;
        if (isWallDrowned() || isBlubberActive() || this.isSitting() || this.isKnockedOut()) return false;

        setUltimateKillCount(0);
        resetCombo(0);
        actualAttackNumber = 0;
        endSlide();
        this.getNavigation().stop();

        spikes.clear();
        setWallTick(1);
        serverLevel.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.POLAR_BEAR_WARNING, SoundSource.NEUTRAL, 2.2f, 0.45f);
        return true;
    }

    private void tickWall(ServerLevel level) {
        int tick = getWallTick();
        if (tick <= 0) return;

        int impact = OWAttacksConstants.Walrus.WALL_IMPACT_TICK;
        if (tick < impact) tickWallWindup(level, tick);
        if (tick == impact) plantTusks(level);
        if (tick > impact) raiseSpikes(level, tick - impact);

        spikes.removeIf(Entity::isRemoved);
        boolean raised = tick > impact + OWAttacksConstants.Walrus.WALL_SPREAD_TICKS;
        if (raised && spikes.isEmpty() && tick > OWAttacksConstants.Walrus.WALL_WINDUP_TICKS) {
            setWallTick(0);
            return;
        }
        setWallTick(tick + 1);
    }

    private void tickWallWindup(ServerLevel level, int tick) {
        if (tick % 2 != 0) return;
        Vec3 forward = Vec3.directionFromRotation(0f, this.yBodyRot);
        double lift = Mth.lerp(Math.min(1f, tick / 12f), 0.9, 2.6);
        Vec3 tusks = this.position().add(forward.scale(1.1)).add(0, lift, 0);
        level.sendParticles(ParticleTypes.SNOWFLAKE, tusks.x, tusks.y, tusks.z, 4, 0.3, 0.25, 0.3, 0.02);
        if (tick == 8) level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_HURT_FREEZE, SoundSource.NEUTRAL, 1.0f, 0.5f);
    }

    private void plantTusks(ServerLevel level) {
        wallForward = Vec3.directionFromRotation(0f, this.yBodyRot);
        wallCentre = this.position();
        Vec3 at = wallCentre.add(wallForward.scale(1.5));

        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState()),
                at.x, at.y + 0.2, at.z, 40, 0.6, 0.1, 0.6, 0.3);
        level.sendParticles(ParticleTypes.POOF, at.x, at.y + 0.1, at.z, 14, 0.7, 0.05, 0.7, 0.08);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.NEUTRAL, 1.4f, 0.8f);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.GLASS_BREAK, SoundSource.NEUTRAL, 1.2f, 0.4f);
        EmpressFx.wave(level, at.add(0, 0.15, 0), OWAttacksConstants.Walrus.WALL_RADIUS + 1.0, WAVE_ICE_COLOR, 14);

        Vec3 ground = findSpikeGround(level, at, 1, OWAttacksConstants.Walrus.SPIKE_SEARCH_DOWN);
        if (ground == null) return;
        spawnFrost(level, ground, 0.8, frostLifetime(), this.random.nextDouble() * Math.PI * 2.0);
        scatterFrost(level, ground, 0.7, 8);
    }

    private static final int WAVE_ICE_COLOR = 0x9FDCF5;

    private void raiseSpikes(ServerLevel level, int sinceImpact) {
        int count = OWAttacksConstants.Walrus.WALL_SPIKES;
        int middle = count / 2;
        for (int i = 0; i < count; i++) {
            int ring = Math.abs(i - middle);
            int due = OWAttacksConstants.Walrus.WALL_FIRST_SPIKE_TICK + ring * OWAttacksConstants.Walrus.WALL_RING_DELAY;
            Vec3 outward = wallDirection(i - middle);
            int arrival = due - 1;
            if (sinceImpact <= arrival) runFrost(level, i, outward, sinceImpact, arrival);
            if (sinceImpact == arrival) freezeSpot(level, i, outward);
            if (sinceImpact == due) raiseSpike(level, outward, ring, middle);
        }
    }

    private Vec3 wallDirection(int slot) {
        return wallForward.yRot((float) Math.toRadians(-slot * OWAttacksConstants.Walrus.WALL_STEP_DEGREES));
    }

    private void runFrost(ServerLevel level, int slot, Vec3 outward, int tick, int arrival) {
        double start = OWAttacksConstants.Walrus.FROST_START;
        double run = OWAttacksConstants.Walrus.WALL_RADIUS - start;
        double from = start + run * (tick - 1) / arrival;
        double to = start + run * tick / arrival;
        double spacing = OWAttacksConstants.Walrus.FROST_SPACING;

        for (double d = start + Math.ceil((from - start) / spacing) * spacing; d < to; d += spacing) {
            Vec3 at = frostPoint(level, slot, outward, d);
            if (at == null) continue;
            double size = Mth.lerp(this.random.nextDouble(), OWAttacksConstants.Walrus.FROST_SIZE_MIN, OWAttacksConstants.Walrus.FROST_SIZE_MAX);
            spawnFrost(level, at, size, frostLifetime(), this.random.nextDouble() * Math.PI * 2.0);
        }

        Vec3 head = frostPoint(level, slot, outward, to);
        if (head == null) return;
        level.sendParticles(ParticleTypes.SNOWFLAKE, head.x, head.y + 0.12, head.z, 3, 0.12, 0.06, 0.12, 0.03);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_ICE.defaultBlockState()),
                head.x, head.y + 0.1, head.z, 3, 0.12, 0.03, 0.12, 0.1);
        if (tick % 3 == slot % 3) {
            level.playSound(null, head.x, head.y, head.z, SoundEvents.POWDER_SNOW_STEP, SoundSource.NEUTRAL, 0.7f, 0.7f + 0.06f * tick);
        }
    }

    private void freezeSpot(ServerLevel level, int slot, Vec3 outward) {
        Vec3 centre = frostPoint(level, slot, outward, OWAttacksConstants.Walrus.WALL_RADIUS);
        if (centre == null) return;
        spawnFrost(level, centre, OWAttacksConstants.Walrus.FROST_SPOT_RADIUS, frostLifetime(), this.random.nextDouble() * Math.PI * 2.0);
        scatterFrost(level, centre, OWAttacksConstants.Walrus.FROST_SPOT_RADIUS, OWAttacksConstants.Walrus.FROST_SPOT_PATCHES);
        level.sendParticles(ParticleTypes.SNOWFLAKE, centre.x, centre.y + 0.15, centre.z, 8, 0.4, 0.05, 0.4, 0.05);
        level.playSound(null, centre.x, centre.y, centre.z, SoundEvents.PLAYER_HURT_FREEZE, SoundSource.NEUTRAL, 0.35f, 1.3f);
    }

    private void scatterFrost(ServerLevel level, Vec3 centre, double radius, int patches) {
        double turn = this.random.nextDouble() * Math.PI * 2.0;
        for (int i = 0; i < patches; i++) {
            double angle = turn + Math.PI * 2.0 * i / patches;
            double distance = radius * (0.75 + this.random.nextDouble() * 0.45);
            Vec3 ground = findSpikeGround(level, centre.add(Math.cos(angle) * distance, 0, Math.sin(angle) * distance), 1, 1);
            if (ground == null) continue;
            double size = Mth.lerp(this.random.nextDouble(), OWAttacksConstants.Walrus.FROST_SIZE_MIN, OWAttacksConstants.Walrus.FROST_SIZE_MAX);
            spawnFrost(level, ground, size, frostLifetime(), this.random.nextDouble() * Math.PI * 2.0);
        }
    }

    private void spawnFrost(ServerLevel level, Vec3 at, double size, int lifetime, double yaw) {
        level.sendParticles(OWParticles.FROST_PATCH.get(), at.x, at.y, at.z, 0, size, lifetime, yaw, 1.0);
    }

    private int frostLifetime() {
        return OWAttacksConstants.Walrus.FROST_TRAIL_TICKS + this.random.nextInt(50);
    }

    private @Nullable Vec3 frostPoint(ServerLevel level, int slot, Vec3 outward, double distance) {
        double progress = (distance - OWAttacksConstants.Walrus.FROST_START)
                / (OWAttacksConstants.Walrus.WALL_RADIUS - OWAttacksConstants.Walrus.FROST_START);
        double sway = Math.sin(distance * 4.6 + slot * 2.1) * Math.sin(Mth.clamp(progress, 0.0, 1.0) * Math.PI) * OWAttacksConstants.Walrus.FROST_SWAY;
        Vec3 at = wallCentre.add(outward.x * distance - outward.z * sway, 0, outward.z * distance + outward.x * sway);
        return findSpikeGround(level, at, OWAttacksConstants.Walrus.SPIKE_SEARCH_UP, OWAttacksConstants.Walrus.SPIKE_SEARCH_DOWN);
    }

    private void raiseSpike(ServerLevel level, Vec3 outward, int ring, int middle) {
        Vec3 at = wallCentre.add(outward.scale(OWAttacksConstants.Walrus.WALL_RADIUS));
        Vec3 ground = findSpikeGround(level, at, OWAttacksConstants.Walrus.SPIKE_SEARCH_UP, OWAttacksConstants.Walrus.SPIKE_SEARCH_DOWN);
        if (ground == null) return;
        float height = Mth.lerp((float) ring / middle, OWAttacksConstants.Walrus.SPIKE_HEIGHT_CENTRE, OWAttacksConstants.Walrus.SPIKE_HEIGHT_EDGE);
        height += (this.random.nextFloat() - 0.5f) * 0.4f;
        spikes.add(WalrusIceSpikeEntity.spawn(level, this, ground, outward, height));
    }

    private @Nullable Vec3 findSpikeGround(ServerLevel level, Vec3 at, int searchUp, int searchDown) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int x = Mth.floor(at.x);
        int z = Mth.floor(at.z);
        int top = Mth.floor(at.y) + searchUp;
        int bottom = Mth.floor(at.y) - searchDown;
        for (int y = top; y >= bottom; y--) {
            pos.set(x, y, z);
            double floor = level.getBlockState(pos).getCollisionShape(level, pos).max(net.minecraft.core.Direction.Axis.Y);
            if (floor <= 0.0 || Double.isInfinite(floor)) continue;
            pos.set(x, y + 1, z);
            if (!level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()) continue;
            return new Vec3(at.x, y + floor, at.z);
        }
        return null;
    }

    private boolean shatterWall(ServerLevel level) {
        if (!isWallShatterable()) return false;
        Set<Integer> struck = new HashSet<>();
        boolean any = false;
        for (WalrusIceSpikeEntity spike : spikes) {
            if (!spike.isStanding()) continue;
            Vec3 outward = spike.position().subtract(wallCentre).multiply(1, 0, 1).normalize();
            double angle = Math.toDegrees(Math.acos(Mth.clamp(outward.dot(wallForward), -1.0, 1.0)));
            int ring = (int) Math.round(angle / OWAttacksConstants.Walrus.WALL_STEP_DEGREES);
            spike.prime(OWAttacksConstants.Walrus.SHATTER_FIRST_TICK + ring * OWAttacksConstants.Walrus.SHATTER_RING_DELAY, struck);
            any = true;
        }
        if (!any) return false;
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.POLAR_BEAR_WARNING, SoundSource.NEUTRAL, 2.0f, 0.5f);
        level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.NEUTRAL, 1.5f, 1.4f);
        return true;
    }

    private void meltWall() {
        for (WalrusIceSpikeEntity spike : spikes) spike.melt();
        spikes.clear();
    }

    public float shareDamageWithWall(DamageSource source, float amount) {
        if (spikes.isEmpty() || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || source.is(DamageTypeTags.IS_DROWNING)) return amount;

        WalrusIceSpikeEntity shield = null;
        double best = OWAttacksConstants.Walrus.WALL_SHARE_RANGE * OWAttacksConstants.Walrus.WALL_SHARE_RANGE;
        Vec3 threat = source.getSourcePosition();
        for (WalrusIceSpikeEntity spike : spikes) {
            if (!spike.isStanding() || spike.distanceToSqr(this) > best) continue;
            if (shield == null || threat == null || spike.distanceToSqr(threat) < shield.distanceToSqr(threat)) shield = spike;
        }
        if (shield == null) return amount;

        float shared = amount * OWAttacksConstants.Walrus.WALL_DAMAGE_SHARE;
        if (this.level() instanceof ServerLevel level) linkToSpike(level, shield);
        shield.absorb(shared);
        return amount - shared;
    }

    private void linkToSpike(ServerLevel level, WalrusIceSpikeEntity spike) {
        Vec3 from = this.getBoundingBox().getCenter();
        Vec3 to = spike.position().add(0, spike.getSpikeHeight() * 0.5, 0);
        for (int i = 1; i <= 6; i++) {
            Vec3 at = from.lerp(to, i / 6.0);
            level.sendParticles(ParticleTypes.SNOWFLAKE, at.x, at.y, at.z, 1, 0.05, 0.05, 0.05, 0.0);
        }
    }

    private void tickClientWall() {
        int tick = getWallTick();
        if (tick > 0 && clientWallTick == 0 && tick <= 4) {
            this.tuskWallAnimationState.start(this.tickCount);
        }
        if (clientWallTick < OWAttacksConstants.Walrus.WALL_IMPACT_TICK && tick >= OWAttacksConstants.Walrus.WALL_IMPACT_TICK
                && clientWallTick > 0) {
            blubberShake = Math.max(blubberShake, 1.3f);
            jiggleVelocity -= JIGGLE_RELEASE_KICK * 0.6f;
            net.tiew.operationWild.event.ClientEvents.addGroundShake(this, true);
        }
        clientWallTick = tick;
        if (this.tuskWallAnimationState.isStarted()
                && this.tuskWallAnimationState.getAccumulatedTime() > OWAttacksConstants.Walrus.WALL_ANIMATION_MS) {
            this.tuskWallAnimationState.stop();
        }
        if (this.blubberReleaseAnimationState.isStarted()
                && this.blubberReleaseAnimationState.getAccumulatedTime() > OWAttacksConstants.Walrus.RELEASE_ANIMATION_MS) {
            this.blubberReleaseAnimationState.stop();
        }
    }

    // ------------ BRISE-GLACE ------------

    private void tickIceBreaking(ServerLevel level) {
        if (!this.isInWater() || measuredSpeed < ICE_BREAK_MIN_SPEED || this.isBaby()) return;
        if (!(this.getControllingPassenger() instanceof Player rider)) return;
        if (OWArenaManager.isArena(level) || !level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return;

        Vec3 forward = this.getLookAngle();
        AABB zone = this.getBoundingBox().inflate(0.35, 0.25, 0.35).expandTowards(forward.x * 0.9, Math.max(0.6, forward.y * 1.4), forward.z * 0.9);
        OWPlacedBlocks placed = OWPlacedBlocks.get(level);
        int broken = 0;
        for (BlockPos cursor : BlockPos.betweenClosed(BlockPos.containing(zone.minX, zone.minY, zone.minZ), BlockPos.containing(zone.maxX, zone.maxY, zone.maxZ))) {
            if (!OrcaEntity.isThinIce(level.getBlockState(cursor))) continue;
            BlockPos pos = cursor.immutable();
            if (OWPlacedBlocks.isProtectedFrom(level, pos, rider.getUUID())) continue;
            level.destroyBlock(pos, false, this);
            if (level.getFluidState(pos.below()).is(FluidTags.WATER)) level.setBlockAndUpdate(pos, Blocks.WATER.defaultBlockState());
            placed.forget(pos);
            if (++broken >= ICE_BREAK_MAX_PER_TICK) break;
        }
        if (broken > 0) level.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.GLASS_BREAK, SoundSource.NEUTRAL, 0.9f, 0.55f);
    }

    private static float approach(float value, float target, float step) {
        return value < target ? Math.min(target, value + step) : Math.max(target, value - step);
    }

    public static float smoothStep(float value) {
        float t = Mth.clamp(value, 0f, 1f);
        return t * t * (3f - 2f * t);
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
                ? bones.transformPosition(new Vector3f(RIDER_FEET_IN_CHEST))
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

            this.setVariant(this.random.nextInt(100) < 30 ? WalrusVariant.DARK : WalrusVariant.DEFAULT);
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
        createTransitionAnimation("walrusNapIn", napInState, napPose, NAP_TRANSITION_TICKS);
        createTransitionAnimation("walrusNapOut", napOutState, !napPose, NAP_TRANSITION_TICKS);

        handleIdleGestures();
        setupComboAnimations();
    }

    private void handleIdleGestures() {
        if (idleGestureTicks > 0 && --idleGestureTicks <= 0) stopIdleGesture();
        if (!canPlayIdleGesture()) {
            if (idleGestureTicks > 0) stopIdleGesture();
            return;
        }
        if (idleGestureTicks > 0 || --idleGestureCooldown > 0) return;

        idleGestureCooldown = IDLE_GESTURE_MIN_DELAY + this.random.nextInt(IDLE_GESTURE_MAX_DELAY - IDLE_GESTURE_MIN_DELAY);
        idleGestureIndex = this.random.nextInt(IDLE_GESTURES);
        idleGestureTicks = IDLE_GESTURE_TICKS[idleGestureIndex];
        idleGestureState(idleGestureIndex).start(this.tickCount);
    }

    private void stopIdleGesture() {
        idleGestureTicks = 0;
        for (int i = 0; i < IDLE_GESTURES; i++) idleGestureState(i).stop();
    }

    private AnimationState idleGestureState(int index) {
        return switch (index) {
            case 0 -> bellowAnimationState;
            case 1 -> scratchAnimationState;
            case 2 -> stretchAnimationState;
            default -> clapAnimationState;
        };
    }

    public boolean canPlayIdleGesture() {
        return this.getTarget() == null && !this.isNapping() && !this.isSleeping() && !this.isSitting() && !this.isMoving()
                && !this.isInWater() && !this.isCombo() && !this.isVehicle() && !isBlubberActive() && !isWallWindup() && !isKnockedOut();
    }

    private void setupComboAnimations() {
        setupComboAnimation(1, attack1Combo, attack1ComboTimer, (int) (39 / comboSpeedMultiplier));
        setupComboAnimation(2, attack2Combo, attack2ComboTimer, (int) (39 / comboSpeedMultiplier));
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

    public float holdBlend(float partialTick) { return smoothStep(Mth.lerp(partialTick, holdBlendO, holdBlend)); }

    public float runBlend(float partialTick) { return smoothStep(Mth.lerp(partialTick, runBlendO, runBlend)); }

    public float jiggle(float partialTick) { return Mth.lerp(partialTick, jiggleO, jiggle); }

    // ==================================================
    //                    ACCESSEURS
    // ==================================================

    @Override
    public void setVariant(OWEntity entity, int variant) {
        if (entity instanceof WalrusEntity walrus) {
            walrus.setVariant(WalrusVariant.byId(variant));
            walrus.setInitialVariant(WalrusVariant.byId(variant));
        }
    }

    public WalrusVariant getVariant() {
        return WalrusVariant.byId(this.getTypeVariant() & 255);
    }

    public void setVariant(WalrusVariant variant) {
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

    public WalrusVariant getInitialVariant() {
        return WalrusVariant.byId(this.entityData.get(DATA_INITIAL_VARIANT));
    }

    public void setInitialVariant(WalrusVariant variant) {
        this.entityData.set(DATA_INITIAL_VARIANT, variant.getId());
    }

    public WalrusBlubber getBlubber() { return blubber; }

    public int getBlubberPhase() { return this.entityData.get(BLUBBER_PHASE); }

    public int getBlubberCount() { return this.entityData.get(BLUBBER_COUNT); }

    public void setBlubberCount(int count) { this.entityData.set(BLUBBER_COUNT, count); }

    public boolean isBlubberHolding() { return getBlubberPhase() == BLUBBER_HOLD; }

    public boolean isBlubberActive() { return getBlubberPhase() != BLUBBER_NONE; }

    public boolean isBlubberCatching() {
        int phase = getBlubberPhase();
        if (phase == BLUBBER_HOLD) return true;
        return phase == BLUBBER_RELEASE && !this.level().isClientSide() && blubberTicks < OWAttacksConstants.Walrus.RELEASE_IMPACT_TICK;
    }

    public float getBlubberRemaining(float partialTick) {
        if (!isBlubberHolding()) return 0f;
        return 1f - Mth.clamp((clientBlubberTicks + partialTick) / OWAttacksConstants.Walrus.BLUBBER_MAX_TICKS, 0f, 1f);
    }

    public float getBlubberShake() { return blubberShake; }

    public int getWallTick() { return this.entityData.get(WALL_TICK); }

    private void setWallTick(int tick) { this.entityData.set(WALL_TICK, tick); }

    public boolean isWallActive() { return getWallTick() > 0; }

    public boolean isWallWindup() {
        int tick = getWallTick();
        return tick > 0 && tick <= OWAttacksConstants.Walrus.WALL_WINDUP_TICKS;
    }

    public boolean isWallDrowned() { return this.isInWater() && !isWallActive(); }

    public boolean isWallShatterable() { return getWallTick() > OWAttacksConstants.Walrus.WALL_WINDUP_TICKS; }

    public List<WalrusIceSpikeEntity> getSpikes() { return spikes; }

    public int getUltimateKillCount() { return this.entityData.get(ULTIMATE_KILL_COUNT); }

    public void setUltimateKillCount(int count) { this.entityData.set(ULTIMATE_KILL_COUNT, count); }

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
        blubber.save(tag);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(DATA_INITIAL_VARIANT, tag.getInt("getInitialVariant"));
        this.entityData.set(VARIANT, tag.getInt("Variant"));
        this.foodGiven = tag.getInt("foodGiven");
        this.foodWanted = tag.getInt("foodWanted");
        this.setUltimateKillCount(tag.getInt("ultimateKillCount"));
        blubber.load(tag);
        if (this.getSkinIndex() != 0) { this.nbtRestoring = true; this.changeSkin(this.getSkinIndex(), false); this.nbtRestoring = false; }
    }

    @Override
    protected int getDefaultSkinIndex() { return DEFAULT_SKIN_INDEX; }

    private static final List<OWSedationImpact> SEDATION_IMPACTS = List.of(
            new OWSedationImpact(18, -13f, 0f, 1.0f),
            new OWSedationImpact(24, -13f, 14f, 0.4f)
    );

    @Override
    public List<OWSedationImpact> sedationImpacts() {
        return SEDATION_IMPACTS;
    }

    @Override
    protected int experienceRewardMin() {
        return 7;
    }

    @Override
    protected int experienceRewardMax() {
        return 11;
    }

    class WalrusMeleeAttackGoal extends MeleeAttackGoal {

        public WalrusMeleeAttackGoal() {
            super(WalrusEntity.this, 1.4, true);
        }

        @Override
        public boolean canUse() {
            if (WalrusEntity.this.isSedatedFleeing()) return false;
            return super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            if (WalrusEntity.this.isSedatedFleeing()) return false;
            return super.canContinueToUse();
        }

        @Override
        public void start() {
            super.start();
            WalrusEntity.this.setRunning(true);
        }

        @Override
        public void stop() {
            super.stop();
            WalrusEntity.this.setRunning(false);
        }

        @Override
        protected boolean canPerformAttack(LivingEntity entity) {
            double reach = OWAttacksConstants.Walrus.MELEE_REACH;
            return this.isTimeToAttack()
                    && this.mob.distanceToSqr(entity) <= reach * reach
                    && this.mob.getSensing().hasLineOfSight(entity);
        }

        @Override
        protected void checkAndPerformAttack(LivingEntity target) {
            if (this.mob.hasEffect(OWEffects.FRACTURE.getDelegate())) return;
            if (!this.canPerformAttack(target)) return;

            if (!WalrusEntity.this.isCombo()) {
                WalrusEntity.this.setCombo(true, 1);
            } else if (WalrusEntity.this.isPauseCombo()) {
                WalrusEntity.this.playerContinueCombo = true;
            }
        }
    }

    public static final int SPAWN_CHUNK_ONE_IN = 3;
    private static final long SPAWN_CHUNK_SALT = 402918377L;

    public static boolean checkWalrusSpawnRules(net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.animal.Animal> type, net.minecraft.world.level.ServerLevelAccessor level, net.minecraft.world.entity.MobSpawnType spawnType, net.minecraft.core.BlockPos pos, net.minecraft.util.RandomSource random) {
        net.minecraft.world.level.ChunkPos chunk = new net.minecraft.world.level.ChunkPos(pos);
        if (net.minecraft.world.level.levelgen.WorldgenRandom.seedSlimeChunk(chunk.x, chunk.z, level.getLevel().getSeed(), SPAWN_CHUNK_SALT).nextInt(SPAWN_CHUNK_ONE_IN) != 0) return false;
        net.minecraft.core.BlockPos below = pos.below();
        net.minecraft.world.level.block.state.BlockState ground = level.getBlockState(below);
        boolean shore = ground.is(net.minecraft.tags.BlockTags.SAND) || ground.is(net.minecraft.tags.BlockTags.ICE)
                || ground.is(net.minecraft.world.level.block.Blocks.SNOW_BLOCK) || ground.is(net.minecraft.world.level.block.Blocks.GRAVEL)
                || ground.is(net.minecraft.world.level.block.Blocks.GRASS_BLOCK) || ground.is(net.minecraft.world.level.block.Blocks.STONE);
        if (!shore || !ground.isFaceSturdy(level, below, net.minecraft.core.Direction.UP)) return false;
        return level.getFluidState(pos).isEmpty() && isBrightEnoughToSpawn(level, pos);
    }

    @Override
    public boolean checkSpawnRules(net.minecraft.world.level.LevelAccessor level, net.minecraft.world.entity.MobSpawnType spawnType) {
        return true;
    }
}
