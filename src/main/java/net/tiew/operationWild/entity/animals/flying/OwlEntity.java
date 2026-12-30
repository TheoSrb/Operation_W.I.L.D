package net.tiew.operationWild.entity.animals.flying;

import com.mojang.math.Axis;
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
import net.minecraft.tags.BlockTags;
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
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.core.OWTags;
import net.tiew.operationWild.core.OWUtils;
import net.tiew.operationWild.entity.IOWCarriedCompanion;
import net.tiew.operationWild.entity.IOWHealPower;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.OWSemiFlyingEntity;
import net.tiew.operationWild.entity.OWSpawnConditions;
import net.tiew.operationWild.entity.animals.terrestrial.ChameleonEntity;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants.Owl;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants.Vulture;
import net.tiew.operationWild.entity.breakout.OWBreakLevel;
import net.tiew.operationWild.entity.config.IOWEntity;
import net.tiew.operationWild.entity.config.IOWTamable;
import net.tiew.operationWild.entity.config.OWEntityConfig;
import net.tiew.operationWild.entity.goals.flying.OWAerialWanderGoal;
import net.tiew.operationWild.entity.goals.global.OWBreedGoal;
import net.tiew.operationWild.entity.goals.global.OWPanicGoal;
import net.tiew.operationWild.entity.goals.global.OWRandomLookAroundGoal;
import net.tiew.operationWild.entity.goals.owl.OwlRoostGoal;
import net.tiew.operationWild.entity.goals.owl.OwlTreeFlightGoal;
import net.tiew.operationWild.entity.skin.OWSkinFx;
import net.tiew.operationWild.entity.taming.OWSedationImpact;
import net.tiew.operationWild.entity.variants.OwlVariant;
import net.tiew.operationWild.sound.OWSounds;
import net.tiew.operationWild.team.OWTribePermission;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.List;
import java.util.UUID;

public class OwlEntity extends OWSemiFlyingEntity implements IOWEntity, IOWTamable, IOWCarriedCompanion, IOWHealPower {
    // ==================================================
    //              CONSTANTES PRINCIPALES
    // ==================================================

    public static final double TAMING_EXPERIENCE = 40.0;
    public static final int MAX_SOMNOLENCE = 120;
    public static final int SOMNOLENCE_LOSS_INTERVAL = 1;
    public static final int SOMNOLENCE_LOSS_INTERVAL_ASLEEP = 5;
    public static final int FOOD_WANTED_MIN = 3;
    public static final int FOOD_WANTED_MAX = 5;
    public static final int ENTITY_COLOR = 0x875638;
    public static final int DEFAULT_SKIN_INDEX = 0;

    public static final double BASE_HEALTH = 12.0;
    public static final double BASE_DAMAGE = 0.0;
    public static final double BASE_SPEED = 0.19;

    public static final float PERCH_SCALE = 0.78f;
    public static final float MAX_HEAD_YAW = 110f;

    private static final float MAX_VITAL_ENERGY = 250f;
    private static final int SEDATION_WAKE_TICKS = 48;
    private static final float RUN_BLEND_RATE = 0.2f;
    private static final float SIT_BLEND_RATE = 0.1f;
    private static final float REST_BLEND_RATE = 0.07f;
    private static final float PERCH_BLEND_RATE = 0.14f;
    private static final float BALANCE_BLEND_RATE = 0.15f;
    private static final float DIVE_BLEND_RATE = 0.12f;
    private static final double DIVE_FALL_SPEED = 0.24;
    private static final double BALANCE_FALL_SPEED = 0.45;
    private static final int IDLE_GESTURE_MIN_DELAY = 260;
    private static final int IDLE_GESTURE_MAX_DELAY = 700;
    private static final float FLAP_CYCLE_SECONDS = 0.75f;
    private static final float FAST_FLAP_CYCLE_SECONDS = 0.52f;

    private static final float HEAL_POWER_ROLL_MIN = 0.9f;
    private static final float HEAL_POWER_ROLL_MAX = 1.1f;
    private static final float HEAL_POWER_MAX = 1.85f;
    private static final float HEAL_POWER_STEP = 0.02f;

    private static final double SHOULDER_SIDE = 0.46;
    private static final double SHOULDER_FORWARD = -0.02;
    private static final float CROUCH_PITCH = 9f;
    private static final float CROUCH_BLEND = 0.35f;
    private static final int CARRY_TOGGLE_COOLDOWN = 10;
    private static final double CARRIER_RESTORE_RANGE = 8.0;
    private static final double HUNTER_RELEASE_RANGE = 24.0;
    private static final double TARGET_MIN_DISTANCE = 1.0E-4;

    private static final int ROOST_SAMPLES = 48;
    private static final int ROOST_MIN_HEIGHT = 3;
    private static final double LANDING_ROOST_DISTANCE = 28.0;
    private static final double FOLIAGE_FALL_STEP = 0.25;
    private static final int[] HOOT_TICKS = {13, 23, 29, 41};
    private static final float[] HOOT_PITCHES = {0.56f, 0.53f, 0.53f, 0.5f};
    private static final int HOOT_LENGTH = 77;

    private static final EntityDataAccessor<Float> HEAL_POWER = SynchedEntityData.defineId(OwlEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> PERCH_FLIGHT = SynchedEntityData.defineId(OwlEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> PERCH_MOUNTING = SynchedEntityData.defineId(OwlEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> HOOT_TIMER = SynchedEntityData.defineId(OwlEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> THREAT_TIMER = SynchedEntityData.defineId(OwlEntity.class, EntityDataSerializers.INT);

    // ==================================================
    //             COMPTEURS ET ANIMATIONS
    // ==================================================

    public final AnimationState lookAnimationState = new AnimationState();
    public final AnimationState preenAnimationState = new AnimationState();
    public final AnimationState shakeAnimationState = new AnimationState();
    public final AnimationState pelletAnimationState = new AnimationState();
    public final AnimationState hootAnimationState = new AnimationState();
    public final AnimationState threatAnimationState = new AnimationState();

    private int idleGestureCooldown = IDLE_GESTURE_MIN_DELAY;
    private int idleGestureTicks = 0;

    // ==================================================
    //                VARIABLES PROPRES
    // ==================================================

    private float runBlend, runBlendO;
    private float sitBlend, sitBlendO;
    private float restBlend, restBlendO;
    private float perchBlend, perchBlendO;
    private float balanceBlend, balanceBlendO;
    private float diveBlend, diveBlendO;
    private long lastStepSoundMs = 0L;
    public float crouchAmount, crouchAmountO;

    public float perchLastAge = Float.NaN;
    public float perchLastCarrierYaw = Float.NaN;
    public float perchTurnRate = 0f;
    public float perchRoll = 0f;
    public float perchTailSwing = 0f;
    public float perchTailSwingVelocity = 0f;
    public float perchPitch = 0f;
    public float perchPitchVelocity = 0f;
    public float perchSquash = 0f;
    public float perchSquashVelocity = 0f;
    public float perchLastVerticalSpeed = 0f;
    public boolean perchWasAirborne = false;

    private int carryCooldown = 0;
    private int napCooldown = 0;
    private UUID pendingCarrier = null;
    private int perchFlightTotal = 0;
    private int perchCarrierId = -1;
    private Vec3 perchFrom = null;
    private Vec3 perchTo = null;

    private Vec3 noisePosition = null;
    private int startleDelay = 0;
    private int alarmTicks = 0;
    private int hootCooldown = Owl.HOOT_MIN_INTERVAL;

    // ==================================================
    //            INTELLIGENCE ARTIFICIELLE
    // ==================================================

    public OwlEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, BASE_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, BASE_SPEED)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.ATTACK_DAMAGE, BASE_DAMAGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.05D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.removeAllGoals(goal -> goal instanceof OWAerialWanderGoal);

        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new OWPanicGoal(this, 2.0f, 1.0, 0) {
            @Override
            protected boolean shouldPanic() {
                if (OwlEntity.this.isTame() || OwlEntity.this.isCarried() || OwlEntity.this.isAirborneFlight()) return false;
                return OwlEntity.this.isAlarmed() && !(OwlEntity.this.canFlyNow() && OwlEntity.this.canTakeoffFromHere());
            }
        });
        this.goalSelector.addGoal(5, new OwlRoostGoal(this));
        this.goalSelector.addGoal(8, new OwlTreeFlightGoal(this));
        this.goalSelector.addGoal(9, new OWAerialWanderGoal(this) {
            @Override
            public boolean canUse() {
                return OwlEntity.this.isTame() && !OwlEntity.this.isCarried() && super.canUse();
            }
        });
        this.goalSelector.addGoal(10, new OWBreedGoal(this, 1.0D));
        this.goalSelector.addGoal(10, new OwlGroundStrollGoal());
        this.goalSelector.addGoal(11, new OWRandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(HEAL_POWER, HEAL_POWER_REFERENCE);
        builder.define(PERCH_FLIGHT, 0);
        builder.define(PERCH_MOUNTING, false);
        builder.define(HOOT_TIMER, 0);
        builder.define(THREAT_TIMER, 0);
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
    public boolean usesAggressiveTaming() {
        return true;
    }

    @Override
    public List<EntityType<?>> getValidTamingProjectiles() {
        return List.of(OWEntityRegistry.TRANQUILIZER_ARROW.get(), OWEntityRegistry.TRANQUILIZER_WOODEN_STINGER.get(),
                OWEntityRegistry.SLINGSHOT_PROJECTILE.get());
    }

    @Override
    public float sedatedFleeSpeed() {
        return 4.6f;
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
        return OWEntityConfig.Archetypes.HEALER;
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
    public float vehicleRunSpeedMultiplier() {
        return 2.2f;
    }

    @Override
    public float vehicleWalkSpeedMultiplier() {
        return 3.0f;
    }

    @Override
    public float vehicleComboSpeedMultiplier() {
        return 1f;
    }

    @Override
    public float vehicleWaterSpeedDivider() {
        return 2.2f;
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
    public boolean requiresSaddleToRide() {
        return false;
    }

    @Override
    public Item acceptSaddle() {
        return Items.AIR;
    }

    @Override
    public ResourceLocation getTamingAdvancement() {
        return OWAdvancements.OWL_TAMED_ADVANCEMENT;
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
        return 0.30f;
    }

    @Override
    public double vehicleFlySpeed() {
        return 0.24;
    }

    @Override
    public double vehicleFlyRunSpeed() {
        return 0.38;
    }

    @Override
    public boolean canGlideInFlight() {
        return true;
    }

    @Override
    public int vehicleTakeoffDuration() {
        return 10;
    }

    @Override
    public double wingSpan() {
        return 0.8 * this.getScale();
    }

    @Override
    public @Nullable SoundEvent wingFlapSound() {
        return null;
    }

    @Override
    public float flapCycleSeconds(int state) {
        return state == FLIGHT_FAST ? FAST_FLAP_CYCLE_SECONDS : FLAP_CYCLE_SECONDS;
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
        return OWEntityRegistry.OWL.get().create(serverLevel);
    }

    @Override
    public boolean isFood(ItemStack itemStack) {
        return itemStack.is(OWTags.Items.OWL_FOOD);
    }

    @Override
    public float getScale() {
        return super.getScale() <= 0 ? 1f : super.getScale();
    }

    @Override
    protected double followOwnerSpeedFactor() {
        return 6;
    }

    @Override
    public int getMaxHeadYRot() {
        return (int) MAX_HEAD_YAW;
    }

    @Override
    public double napParticleHeight() {
        return 0.9;
    }

    @Override
    public double napParticleForward() {
        return 0.35;
    }

    @Override
    public int getMaxSpawnClusterSize() {
        return 1;
    }

    @Override
    protected boolean absorbsFallDamage() {
        return true;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource damageSource) {
        return OWSounds.OWL_HURT.get();
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return OWSounds.OWL_DEATH.get();
    }

    @Override
    public void playStepSound(BlockPos blockPos, BlockState blockState) {
    }

    private void playStepSoundFromAnimation(float pitchMod) {
        if (!this.level().isClientSide()) return;
        if (!this.onGround() || this.isInWater() || this.isAirborneFlight() || this.isCarried()) return;

        long now = this.stepClockMs;
        if (now - lastStepSoundMs < 120L) return;
        lastStepSoundMs = now;

        BlockState blockState = this.getBlockStateOn();
        if (blockState.isAir()) return;

        SoundType soundtype = blockState.getSoundType(this.level(), this.blockPosition(), this);
        this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), soundtype.getStepSound(), this.getSoundSource(),
                soundtype.getVolume() * 0.08F, soundtype.getPitch() * pitchMod, false);
    }

    public void onLeftFootDown() {
        playStepSoundFromAnimation(1.3f);
    }

    public void onRightFootDown() {
        playStepSoundFromAnimation(1.4f);
    }

    // ==================================================
    //             CORPS DU FONCTIONNEMENT
    // ==================================================

    @Override
    public void tick() {
        super.tick();

        // ------------ FONCTIONNEMENT GLOBAL ------------

        setTamingPercentage(this.foodGiven, this.foodWanted);

        if (this.level().isClientSide()) setupAnimationState();
        if (this.isInResurrection()) this.setSleeping(true);

        // ------------ FONCTIONNEMENT PROPRE ------------

        if (this.level().isClientSide()) {
            tickAnimationBlends();
            return;
        }

        if (carryCooldown > 0) carryCooldown--;
        if (napCooldown > 0) napCooldown--;

        tickPerchFlight();
        tickCarrierRestore();
        tickHearing();
        tickThreat();
        tickHoot();
        tickFoliageFall();

        if (isCarried() && (!this.isTame() || this.isInResurrection())) dismountFromCarrier();
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        super.setTarget(null);
    }

    @Override
    public boolean hurt(DamageSource damageSource, float amount) {
        if (isCarried() && isShieldedWhileCarried(damageSource)) return false;
        if (!this.isTame() && this.isSitting()) this.setSitting(false);
        boolean hurt = super.hurt(damageSource, amount);
        Entity attacker = damageSource.getEntity();
        if (hurt && attacker != null && isListening()) startle(attacker.position());
        return hurt;
    }

    private boolean isShieldedWhileCarried(DamageSource source) {
        if (source.is(DamageTypeTags.IS_EXPLOSION) || source.is(DamageTypeTags.IS_PROJECTILE)) return false;
        return source.getDirectEntity() instanceof LivingEntity || source.is(DamageTypeTags.IS_FALL);
    }

    @Override
    public void die(DamageSource damageSource) {
        if (isCarried()) this.stopRiding();
        super.die(damageSource);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return false;
    }

    @Override
    public boolean isEffectiveAi() {
        return super.isEffectiveAi() && !isPerchFlying();
    }

    @Override
    public boolean canUsePortal(boolean allowPassengers) {
        return !isPerchFlying() && super.canUsePortal(allowPassengers);
    }

    @Override
    public int getFlightState() {
        if (this.entityData != null && isPerchFlying()) return FLIGHT_FLAP;
        return super.getFlightState();
    }

    @Override
    public boolean canFlyNow() {
        return !isPerchFlying() && super.canFlyNow();
    }

    @Override
    public boolean canStartNap() {
        return napCooldown <= 0 && !isAlarmed() && startleDelay <= 0 && !isThreatening() && !isCarried() && !isPerchFlying();
    }

    @Override
    public boolean canUseUltimate() {
        return super.canUseUltimate() && isCarried();
    }

    // ==================================================
    //                  OUÏE CRAINTIVE
    // ==================================================

    public boolean isListening() {
        return this.isAlive() && !this.isTame() && !this.isKnockedOut() && !this.isSleeping() && !this.isInResurrection()
                && !this.isNoAi() && !this.isPassenger();
    }

    public void hearNoise(Vec3 origin) {
        if (isAlarmed()) {
            this.noisePosition = origin;
            this.alarmTicks = Math.max(this.alarmTicks, Owl.ALARM_REFRESH_TICKS);
            return;
        }
        if (this.startleDelay > 0) return;
        this.noisePosition = origin;
        this.startleDelay = Mth.clamp((int) Math.sqrt(this.distanceToSqr(origin)), Owl.STARTLE_MIN_TICKS, Owl.STARTLE_MAX_TICKS);
    }

    private void startle(Vec3 origin) {
        this.noisePosition = origin;
        this.startleDelay = 0;
        this.alarmTicks = Owl.ALARM_MIN_TICKS + this.random.nextInt(Owl.ALARM_EXTRA_TICKS);
        this.napCooldown = Owl.ROOST_CALM_TICKS + this.alarmTicks;
        this.entityData.set(HOOT_TIMER, 0);
        this.entityData.set(THREAT_TIMER, 0);
        this.setNap(false);
        this.setSitting(false);
    }

    private void tickHearing() {
        if (!isListening()) {
            this.startleDelay = 0;
            this.alarmTicks = 0;
            return;
        }
        if (this.alarmTicks > 0) this.alarmTicks--;
        if (this.startleDelay <= 0) return;
        if (!this.isNapping()) this.getLookControl().setLookAt(this.noisePosition.x, this.noisePosition.y + 1.0, this.noisePosition.z, 30f, 30f);
        if (--this.startleDelay == 0) startle(this.noisePosition);
    }

    private void tickThreat() {
        int timer = this.entityData.get(THREAT_TIMER);
        if (timer > 0) {
            this.getNavigation().stop();
            Player intruder = this.level().getNearestPlayer(this, Owl.THREAT_RADIUS * 3);
            if (intruder != null) this.getLookControl().setLookAt(intruder, 30f, 30f);
            this.entityData.set(THREAT_TIMER, --timer);
            if (!isListening()) this.entityData.set(THREAT_TIMER, 0);
            else if (timer == 0) startle(intruder == null ? this.position() : intruder.position());
            return;
        }
        if (this.tickCount % 5 != 0 || !isListening() || isAlarmed() || this.isNapping() || this.isAirborneFlight() || this.isSedatedFleeing()) return;
        Player intruder = this.level().getNearestPlayer(this, Owl.THREAT_RADIUS);
        if (intruder == null || intruder.isCreative() || !this.hasLineOfSight(intruder)) return;
        this.entityData.set(HOOT_TIMER, 0);
        this.entityData.set(THREAT_TIMER, Owl.THREAT_TICKS);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), OWSounds.OWL_HISS.get(), SoundSource.NEUTRAL, 0.8f,
                0.95f + this.random.nextFloat() * 0.1f);
    }

    public boolean isAlarmed() {
        return this.alarmTicks > 0;
    }

    public boolean isThreatening() {
        return this.entityData.get(THREAT_TIMER) > 0;
    }

    @Override
    protected @Nullable Vec3 fleeThreatPosition() {
        Vec3 threat = super.fleeThreatPosition();
        return threat == null && isAlarmed() ? this.noisePosition : threat;
    }

    @Override
    protected double fleeHeight(int x, int z) {
        return this.level().getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) + Owl.FLEE_CANOPY_HEIGHT;
    }

    // ==================================================
    //               VIE DANS LES ARBRES
    // ==================================================

    public boolean isNightActive() {
        return !this.level().isDay();
    }

    public boolean wantsToRoost() {
        return !this.isTame() && this.level().isDay() && !isAlarmed();
    }

    public boolean isPerched() {
        return this.onGround() && !this.isInWater() && isPerchBlock(this.getBlockStateOn());
    }

    private static boolean isPerchBlock(BlockState state) {
        return state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS);
    }

    public @Nullable Vec3 findRoost(double minDistance, double maxDistance) {
        Vec3 best = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < ROOST_SAMPLES; i++) {
            double angle = this.random.nextDouble() * Math.PI * 2.0;
            double distance = Mth.lerp(this.random.nextDouble(), minDistance, maxDistance);
            int x = Mth.floor(this.getX() + Math.cos(angle) * distance);
            int z = Mth.floor(this.getZ() + Math.sin(angle) * distance);
            int y = this.level().getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
            BlockPos perch = new BlockPos(x, y - 1, z);
            if (!isPerchBlock(this.level().getBlockState(perch))) continue;
            if (OWSpawnConditions.heightAboveForestFloor(this.level(), perch) < ROOST_MIN_HEIGHT) continue;

            Vec3 spot = new Vec3(x + 0.5, y, z + 0.5);
            double score = this.random.nextDouble() * 10.0 - distance * 0.3;
            if (this.noisePosition != null) score += Math.min(Owl.HEARING_SPRINT, Math.sqrt(spot.distanceToSqr(this.noisePosition)));
            if (score <= bestScore) continue;
            best = spot;
            bestScore = score;
        }
        return best;
    }

    @Override
    public Vec3 findLandingSpot(boolean preferHigh) {
        Vec3 roost = this.isTame() ? null : findRoost(0, LANDING_ROOST_DISTANCE);
        return roost != null ? roost : super.findLandingSpot(preferHigh);
    }

    private boolean canHoot() {
        return this.isAlive() && isNightActive() && this.onGround() && !this.isInWater() && !this.isAirborneFlight() && !this.isBaby()
                && !this.isNapping() && !this.isSleeping() && !this.isKnockedOut() && !this.isPassenger() && !isPerchFlying()
                && !isAlarmed() && this.startleDelay <= 0 && !isThreatening() && !this.isMoving();
    }

    private void tickHoot() {
        int timer = this.entityData.get(HOOT_TIMER);
        if (timer > 0) {
            if (!canHoot()) timer = 1;
            int age = HOOT_LENGTH - timer;
            for (int i = 0; i < HOOT_TICKS.length; i++) {
                if (HOOT_TICKS[i] == age) {
                    this.level().playSound(null, this.getX(), this.getEyeY(), this.getZ(), OWSounds.OWL_HOOT.get(), SoundSource.NEUTRAL,
                            i == HOOT_TICKS.length - 1 ? Owl.HOOT_VOLUME : Owl.HOOT_VOLUME * 0.75f, HOOT_PITCHES[i]);
                }
            }
            this.entityData.set(HOOT_TIMER, timer - 1);
            return;
        }
        if (this.hootCooldown > 0) {
            this.hootCooldown--;
            return;
        }
        if (!canHoot()) return;
        this.hootCooldown = Owl.HOOT_MIN_INTERVAL + this.random.nextInt(Owl.HOOT_EXTRA_INTERVAL);
        this.entityData.set(HOOT_TIMER, HOOT_LENGTH);
    }

    private void tickFoliageFall() {
        if (this.isTame() || !this.isKnockedOut() || this.isPassenger()) return;
        AABB lower = this.getBoundingBox().move(0, -FOLIAGE_FALL_STEP, 0);
        boolean foliage = false;
        Vec3 aside = Vec3.ZERO;
        for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(lower.minX, lower.minY, lower.minZ), BlockPos.containing(lower.maxX, lower.maxY, lower.maxZ))) {
            BlockState state = this.level().getBlockState(pos);
            if (state.getCollisionShape(this.level(), pos).isEmpty()) continue;
            if (state.is(BlockTags.LEAVES)) foliage = true;
            else if (state.is(BlockTags.LOGS)) aside = new Vec3(this.getX() - pos.getX() - 0.5, 0, this.getZ() - pos.getZ() - 0.5);
            else return;
        }
        if (aside != Vec3.ZERO) {
            Vec3 slide = aside.lengthSqr() < TARGET_MIN_DISTANCE ? new Vec3(FOLIAGE_FALL_STEP, 0, 0) : aside.normalize().scale(FOLIAGE_FALL_STEP);
            this.setPos(this.position().add(slide));
        } else if (foliage) {
            this.setPos(this.getX(), this.getY() - FOLIAGE_FALL_STEP, this.getZ());
        }
        this.resetFallDistance();
    }

    public static boolean checkOwlSpawnRules(EntityType<? extends Animal> type, LevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        if (!level.getBlockState(pos.below()).is(BlockTags.LEAVES)) return false;
        return OWSpawnConditions.isDry(level, pos) && level.canSeeSky(pos)
                && OWSpawnConditions.heightAboveForestFloor(level, pos.below()) >= ROOST_MIN_HEIGHT;
    }

    private OwlVariant chooseOwlVariant() {
        int roll = this.random.nextInt(100);
        if (roll < 10) return OwlVariant.WHITE;
        if (roll < 25) return OwlVariant.SAND;
        if (roll < 45) return OwlVariant.GREY;
        if (roll < 70) return OwlVariant.BROWN;
        return OwlVariant.DEFAULT;
    }

    @Override
    public void setVariant(OWEntity entity, int variant) {
        if (entity instanceof OwlEntity owl) owl.setVariant(OwlVariant.byId(variant));
    }

    public OwlVariant getVariant() {
        return OwlVariant.byId(this.getTypeVariant());
    }

    public void setVariant(OwlVariant variant) {
        this.entityData.set(VARIANT, variant.getId());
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
            this.setVariant(chooseOwlVariant());
            this.setHealPower((float) OWUtils.generateRandomInterval(HEAL_POWER_ROLL_MIN, HEAL_POWER_ROLL_MAX));
        }
        this.hootCooldown = this.random.nextInt(Owl.HOOT_EXTRA_INTERVAL);
        this.foodWanted = FOOD_WANTED_MIN + this.random.nextInt(FOOD_WANTED_MAX - FOOD_WANTED_MIN + 1);
        return data;
    }

    // ==================================================
    //                PERCHOIR D'ÉPAULE
    // ==================================================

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

        if (player.isSteppingCarefully() || !stack.isEmpty()) return super.mobInteract(player, hand);
        if (carryCooldown > 0 || isPerchFlying()) return InteractionResult.PASS;
        if (!this.hasTribePermission(player, OWTribePermission.CONTROL)) return InteractionResult.PASS;
        if (!player.getPassengers().isEmpty()) return InteractionResult.PASS;

        if (isNapping() || isSleeping()) {
            setNap(false);
            setSleeping(false);
        }
        this.setSitting(false);
        beginPerchFlight(player, true, this.position(), shoulderPose(player, player.isCrouching() ? 1f : 0f, 1f).position());
        return InteractionResult.SUCCESS;
    }

    private void beginPerchFlight(Player carrier, boolean mounting, Vec3 from, Vec3 to) {
        this.getNavigation().stop();
        super.setTarget(null);
        setRunning(false);
        this.setDeltaMovement(Vec3.ZERO);
        this.setFlightState(FLIGHT_GROUND);
        this.noPhysics = true;
        this.perchCarrierId = carrier.getId();
        this.perchFrom = from;
        this.perchTo = to;
        this.perchFlightTotal = Mth.clamp((int) Math.ceil(from.distanceTo(to) / Vulture.PERCH_FLIGHT_SPEED),
                Vulture.PERCH_FLIGHT_MIN_TICKS, Vulture.PERCH_FLIGHT_MAX_TICKS);
        this.entityData.set(PERCH_MOUNTING, mounting);
        this.entityData.set(PERCH_FLIGHT, perchFlightTotal);
        this.carryCooldown = CARRY_TOGGLE_COOLDOWN + perchFlightTotal;
    }

    private void tickPerchFlight() {
        int remaining = this.entityData.get(PERCH_FLIGHT);
        if (remaining <= 0) return;

        boolean mounting = this.entityData.get(PERCH_MOUNTING);
        Player carrier = this.level().getEntity(perchCarrierId) instanceof Player player && player.isAlive() ? player : null;
        if (perchFrom == null || perchTo == null || !this.isAlive() || (mounting && carrier == null)) {
            stopPerchFlight();
            return;
        }

        this.entityData.set(PERCH_FLIGHT, --remaining);
        float progress = 1f - remaining / (float) perchFlightTotal;
        if (mounting) perchTo = shoulderPose(carrier, carrier.isCrouching() ? 1f : 0f, 1f).position();

        Vec3 before = this.position();
        this.setPos(perchFlightPoint(perchFrom, perchTo, progress, mounting));
        Vec3 step = this.position().subtract(before);

        float heading = step.horizontalDistanceSqr() > TARGET_MIN_DISTANCE
                ? (float) (Mth.atan2(step.z, step.x) * Mth.RAD_TO_DEG) - 90f : this.getYRot();
        float yaw = Mth.approachDegrees(this.getYRot(), heading, 30f);
        if (mounting) yaw = Mth.rotLerp(Mth.clamp((progress - 0.55f) / 0.45f, 0f, 1f), yaw, carrier.yBodyRot);
        this.setYRot(yaw);
        this.yBodyRot = yaw;
        this.setYHeadRot(yaw);
        this.resetFallDistance();

        if (remaining > 0) return;

        stopPerchFlight();
        if (!mounting) return;
        if (!carrier.getPassengers().isEmpty() || !this.startRiding(carrier, true)) return;
        settleOnShoulder(carrier);
    }

    private static Vec3 perchFlightPoint(Vec3 from, Vec3 to, float progress, boolean mounting) {
        double distance = from.distanceTo(to);
        double lift = Math.min(Vulture.PERCH_FLIGHT_LIFT, 0.4 + distance * 0.14);
        Vec3 leave = from.add(0, mounting ? lift : lift * 0.35, 0);
        Vec3 arrive = to.add(0, mounting ? lift * 1.1 : lift * 1.2, 0);
        double t = mounting ? progress * progress * (3 - 2 * progress) : 1 - (1 - progress) * (1 - progress);
        double u = 1 - t;
        return from.scale(u * u * u).add(leave.scale(3 * u * u * t)).add(arrive.scale(3 * u * t * t)).add(to.scale(t * t * t));
    }

    private void stopPerchFlight() {
        this.entityData.set(PERCH_FLIGHT, 0);
        this.noPhysics = false;
        this.perchFrom = null;
        this.perchTo = null;
        this.perchCarrierId = -1;
        this.setDeltaMovement(Vec3.ZERO);
    }

    private void settleOnShoulder(Player carrier) {
        syncPassengersToCarrier(carrier);
        shakeOffHunters();
        this.pendingCarrier = null;
        this.level().playSound(null, carrier.getX(), carrier.getY(), carrier.getZ(), SoundEvents.ARMOR_EQUIP_LEATHER.value(),
                SoundSource.NEUTRAL, 0.7f, 1.2f + this.random.nextFloat() * 0.15f);
        if (this.level() instanceof ServerLevel server) {
            Vec3 at = this.position();
            server.sendParticles(OWSkinFx.tint(this, ParticleTypes.POOF), at.x, at.y + 0.1, at.z, 3, 0.15, 0.05, 0.15, 0.01);
        }
    }

    private void tickCarrierRestore() {
        if (pendingCarrier == null || isCarried() || isPerchFlying()) return;
        Player carrier = this.level().getPlayerByUUID(pendingCarrier);
        if (carrier == null || carrier.isRemoved() || !carrier.isAlive()) return;
        if (this.distanceTo(carrier) > CARRIER_RESTORE_RANGE || !carrier.getPassengers().isEmpty()) return;

        pendingCarrier = null;
        this.setSitting(false);
        if (this.startRiding(carrier, true)) {
            syncPassengersToCarrier(carrier);
            shakeOffHunters();
        }
    }

    @Override
    public void dismountFromCarrier() {
        Player carrier = getCarrier();
        Vec3 start = carrier == null ? this.position() : shoulderPose(carrier, this.crouchAmount, 1f).position();
        this.stopRiding();
        if (carrier == null) return;
        syncPassengersToCarrier(carrier);
        this.setPos(start);
        beginPerchFlight(carrier, false, start, landingSpotBeside(carrier));
    }

    private Vec3 landingSpotBeside(Player carrier) {
        for (float turn : new float[]{60f, 0f, 120f, -60f, 180f}) {
            Vec3 side = Vec3.directionFromRotation(0f, carrier.yBodyRot + turn).scale(Vulture.DISMOUNT_DISTANCE);
            for (double lift : new double[]{0, 1, -1, -2}) {
                Vec3 spot = carrier.position().add(side.x, lift, side.z);
                AABB box = this.getDimensions(this.getPose()).makeBoundingBox(spot);
                if (!this.level().noCollision(this, box)) continue;
                if (this.level().noCollision(this, box.move(0, -0.6, 0)) && lift > -2) continue;
                return spot;
            }
        }
        return carrier.position();
    }

    private static void syncPassengersToCarrier(Player carrier) {
        if (carrier instanceof ServerPlayer serverPlayer) {
            serverPlayer.connection.send(new ClientboundSetPassengersPacket(serverPlayer));
        }
    }

    private void shakeOffHunters() {
        for (Mob hunter : this.level().getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(HUNTER_RELEASE_RANGE))) {
            if (hunter.getTarget() == this) hunter.setTarget(null);
        }
    }

    public static ChameleonEntity.PerchPose shoulderPose(Player carrier, float crouch, float partialTicks) {
        ChameleonEntity.PerchPose back = ChameleonEntity.perchPose(carrier, 0f, crouch, partialTicks);
        Quaternionf torso = new Quaternionf(back.rotation()).mul(Axis.XP.rotationDegrees(90f));
        float scale = carrier.getScale();
        Vector3f offset = torso.transform(new Vector3f((float) SHOULDER_SIDE * scale, (float) ChameleonEntity.BACK_DROP * scale,
                (float) (ChameleonEntity.BACK_SURFACE + ChameleonEntity.BACK_GAP + SHOULDER_FORWARD) * scale));
        float yaw = ChameleonEntity.renderedBodyYaw(carrier, partialTicks);
        Quaternionf upright = Axis.YP.rotationDegrees(-yaw).mul(Axis.XP.rotationDegrees(CROUCH_PITCH * crouch));
        return new ChameleonEntity.PerchPose(back.position().add(offset.x, offset.y, offset.z), upright, yaw);
    }

    public ChameleonEntity.PerchPose currentShoulderPose(Player carrier, float partialTicks) {
        return shoulderPose(carrier, Mth.lerp(partialTicks, crouchAmountO, crouchAmount), partialTicks);
    }

    @Override
    public void rideTick() {
        super.rideTick();

        Player carrier = getCarrier();
        if (carrier == null) return;

        this.getNavigation().stop();
        this.crouchAmountO = this.crouchAmount;
        this.crouchAmount += ((carrier.isCrouching() ? 1f : 0f) - this.crouchAmount) * CROUCH_BLEND;

        ChameleonEntity.PerchPose pose = shoulderPose(carrier, this.crouchAmount, 1f);
        this.setPos(pose.position());
        this.setYRot(pose.yaw());
        this.yBodyRot = pose.yaw();
        this.setYHeadRot(pose.yaw());
        this.fallDistance = 0f;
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
        return !isCarried() && !isPerchFlying() && super.isPushable();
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

    @Override
    public boolean isCarried() {
        return this.getVehicle() instanceof Player;
    }

    public @Nullable Player getCarrier() {
        return this.getVehicle() instanceof Player player ? player : null;
    }

    public boolean isPerchFlying() {
        return this.entityData.get(PERCH_FLIGHT) > 0;
    }

    // ==================================================
    //                    ANIMATIONS
    // ==================================================

    private void setupAnimationState() {
        createIdleAnimation(true);
        createSitAnimation(true);
        handleIdleGestures();
        this.hootAnimationState.animateWhen(this.entityData.get(HOOT_TIMER) > 0, this.tickCount);
        this.threatAnimationState.animateWhen(isThreatening(), this.tickCount);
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
        switch (this.random.nextInt(8)) {
            case 0 -> startIdleGesture(this.pelletAnimationState, 70);
            case 1, 2 -> startIdleGesture(this.shakeAnimationState, 37);
            case 3, 4 -> startIdleGesture(this.preenAnimationState, 87);
            default -> startIdleGesture(this.lookAnimationState, 130);
        }
    }

    private void startIdleGesture(AnimationState state, int ticks) {
        stopIdleGestures();
        state.start(this.tickCount);
        this.idleGestureTicks = ticks;
    }

    private void stopIdleGestures() {
        this.lookAnimationState.stop();
        this.preenAnimationState.stop();
        this.shakeAnimationState.stop();
        this.pelletAnimationState.stop();
    }

    public boolean canPlayIdleGesture() {
        return !this.isNapping() && !this.isSitting() && !this.isMoving() && !this.isCarried() && !this.isInWater()
                && !this.isKnockedOut() && !this.isAirborneFlight() && !isThreatening() && this.entityData.get(HOOT_TIMER) <= 0;
    }

    private void tickAnimationBlends() {
        runBlendO = runBlend;
        runBlend = approach(runBlend, this.isRunning() || this.getState() == 2 ? 1f : 0f, RUN_BLEND_RATE);

        sitBlendO = sitBlend;
        sitBlend = approach(sitBlend, this.isSitting() && !this.isAirborneFlight() ? 1f : 0f, SIT_BLEND_RATE);

        restBlendO = restBlend;
        restBlend = approach(restBlend, this.isRestPosed() ? 1f : 0f, REST_BLEND_RATE);

        perchBlendO = perchBlend;
        perchBlend = approach(perchBlend, this.isCarried() ? 1f : 0f, PERCH_BLEND_RATE);

        Player carrier = getCarrier();
        boolean falling = carrier != null && !carrier.onGround() && !carrier.isPassenger() && carrier.yo - carrier.getY() > BALANCE_FALL_SPEED;
        balanceBlendO = balanceBlend;
        balanceBlend = approach(balanceBlend, falling ? 1f : 0f, BALANCE_BLEND_RATE);

        diveBlendO = diveBlend;
        diveBlend = approach(diveBlend, this.isAirborneFlight() && this.yo - this.getY() > DIVE_FALL_SPEED ? 1f : 0f, DIVE_BLEND_RATE);
    }

    private static float approach(float value, float target, float step) {
        return value < target ? Math.min(value + step, target) : Math.max(value - step, target);
    }

    public float runBlend(float partialTick) { return Mth.lerp(partialTick, runBlendO, runBlend); }

    public float sitBlend(float partialTick) { return Mth.lerp(partialTick, sitBlendO, sitBlend); }

    public float restBlend(float partialTick) { return Mth.lerp(partialTick, restBlendO, restBlend); }

    public float perchBlend(float partialTick) { return Mth.lerp(partialTick, perchBlendO, perchBlend); }

    public float balanceBlend(float partialTick) { return Mth.lerp(partialTick, balanceBlendO, balanceBlend); }

    public float diveBlend(float partialTick) { return Mth.lerp(partialTick, diveBlendO, diveBlend); }

    // ==================================================
    //                    ACCESSEURS
    // ==================================================

    @Override
    public float getHealPower() {
        return this.entityData.get(HEAL_POWER);
    }

    public void setHealPower(float power) {
        this.entityData.set(HEAL_POWER, Mth.clamp(power, HEAL_POWER_ROLL_MIN, getHealPowerCap()));
    }

    @Override
    public float getHealPowerCap() {
        return HEAL_POWER_MAX;
    }

    @Override
    public boolean upgradeHealPower() {
        float current = getHealPower();
        if (current >= getHealPowerCap()) return false;
        setHealPower(current + HEAL_POWER_STEP);
        return true;
    }

    @Override
    public void changeSkinSilent(int skinIndex) {
        changeSkin(skinIndex, false);
    }

    // ==================================================
    //               DONNÉES SAUVEGARDÉES
    // ==================================================

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Variant", this.getTypeVariant());
        tag.putFloat("healPower", this.getHealPower());
        tag.putInt("foodGiven", this.foodGiven);
        tag.putInt("foodWanted", this.foodWanted);
        Player carrier = getCarrier();
        UUID carrierId = carrier != null ? carrier.getUUID() : pendingCarrier;
        if (carrierId != null) tag.putUUID("shoulderCarrier", carrierId);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(VARIANT, tag.getInt("Variant"));
        if (tag.contains("healPower")) this.setHealPower(tag.getFloat("healPower"));
        this.foodGiven = tag.getInt("foodGiven");
        this.foodWanted = tag.getInt("foodWanted");
        if (tag.hasUUID("shoulderCarrier")) this.pendingCarrier = tag.getUUID("shoulderCarrier");
        if (this.getSkinIndex() != 0) { this.nbtRestoring = true; this.changeSkin(this.getSkinIndex(), false); this.nbtRestoring = false; }
    }

    @Override
    protected int getDefaultSkinIndex() { return DEFAULT_SKIN_INDEX; }

    private static final List<OWSedationImpact> SEDATION_IMPACTS = List.of(
            new OWSedationImpact(16, 1.0f, 0.3f, 0.35f)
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

    class OwlGroundStrollGoal extends RandomStrollGoal {

        public OwlGroundStrollGoal() {
            super(OwlEntity.this, 0.8D);
        }

        @Override
        public boolean canUse() {
            return OwlEntity.this.isTame() && !OwlEntity.this.isAirborneFlight() && !OwlEntity.this.isCarried() && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return !OwlEntity.this.isAirborneFlight() && !OwlEntity.this.isCarried() && super.canContinueToUse();
        }
    }
}
