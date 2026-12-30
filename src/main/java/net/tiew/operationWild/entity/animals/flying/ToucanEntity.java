package net.tiew.operationWild.entity.animals.flying;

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
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.advancements.OWAdvancementAwards;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.core.OWTags;
import net.tiew.operationWild.effect.OWTrance;
import net.tiew.operationWild.entity.IOWCarriedCompanion;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.OWSemiFlyingEntity;
import net.tiew.operationWild.entity.animals.terrestrial.ChameleonEntity;
import net.tiew.operationWild.entity.attacks.OWAttackIds;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants.Toucan;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants.Vulture;
import net.tiew.operationWild.entity.attacks.OWPistePassives;
import net.tiew.operationWild.entity.breakout.OWBreakLevel;
import net.tiew.operationWild.entity.config.IOWEntity;
import net.tiew.operationWild.entity.config.IOWTamable;
import net.tiew.operationWild.entity.config.OWEntityConfig;
import net.tiew.operationWild.entity.goals.NapGoal;
import net.tiew.operationWild.entity.goals.global.OWBreedGoal;
import net.tiew.operationWild.entity.goals.global.OWPanicGoal;
import net.tiew.operationWild.entity.goals.global.OWRandomLookAroundGoal;
import net.tiew.operationWild.entity.passives.OWAllies;
import net.tiew.operationWild.entity.taming.OWSedationImpact;
import net.tiew.operationWild.entity.variants.ToucanVariant;
import net.tiew.operationWild.team.OWTribePermission;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;
import net.tiew.operationWild.entity.skin.OWSkinFx;

public class ToucanEntity extends OWSemiFlyingEntity implements IOWEntity, IOWTamable, IOWCarriedCompanion {
    // ==================================================
    //              CONSTANTES PRINCIPALES
    // ==================================================

    public static final double TAMING_EXPERIENCE = 40.0;
    public static final int MAX_SOMNOLENCE = 120;
    public static final int SOMNOLENCE_LOSS_INTERVAL = 1;
    public static final int SOMNOLENCE_LOSS_INTERVAL_ASLEEP = 5;
    public static final int FOOD_WANTED_MIN = 3;
    public static final int FOOD_WANTED_MAX = 5;
    public static final int ENTITY_COLOR = 0x3B465E;
    public static final int DEFAULT_SKIN_INDEX = 0;

    public static final double BASE_HEALTH = 14.0;
    public static final double BASE_DAMAGE = 3.0;
    public static final double BASE_SPEED = 0.19;

    public static final float HEAD_SCALE = 0.82f;

    public static final int LIFT_NONE = 0;
    public static final int LIFT_CHARGING = 1;
    public static final int LIFT_RISING = 2;
    public static final int LIFT_HOVER = 3;

    private static final float MAX_VITAL_ENERGY = 250f;
    private static final int SEDATION_WAKE_TICKS = 40;
    private static final float RUN_BLEND_RATE = 0.2f;
    private static final float SIT_BLEND_RATE = 0.1f;
    private static final float REST_BLEND_RATE = 0.07f;
    private static final float PERCH_BLEND_RATE = 0.14f;
    private static final float LIFT_BLEND_RATE = 0.2f;
    private static final float GLIDE_BLEND_RATE = 0.12f;
    private static final float CHARGE_BLEND_RATE = 0.25f;
    private static final int IDLE_GESTURE_MIN_DELAY = 260;
    private static final int IDLE_GESTURE_MAX_DELAY = 700;
    private static final int GESTURE_TICKS = 80;
    private static final float VOICE_PITCH = 1.15f;
    private static final float FLAP_CYCLE_SECONDS = 0.5f;
    private static final float FAST_FLAP_CYCLE_SECONDS = 0.36f;
    private static final float WING_FLAP_PITCH = 1.7f;

    private static final float CROUCH_BLEND = 0.35f;
    private static final int CARRY_TOGGLE_COOLDOWN = 10;
    private static final int NAP_COOLDOWN_AFTER_DISMOUNT = 200;
    private static final double CARRIER_RESTORE_RANGE = 8.0;
    private static final double HUNTER_RELEASE_RANGE = 24.0;
    private static final double TARGET_MIN_DISTANCE = 1.0E-4;
    private static final int GLIDE_GROUND_TIMEOUT = 6;
    private static final float SPIN_SETTLE_GAIN = 0.2f;
    private static final float SPIN_SETTLE_DRAG = 0.94f;
    private static final float SPIN_SETTLE_CRUISE = 6f;
    private static final int[] SERENADE_NOTE_START = serenadeNoteStarts();
    private static final int[] SERENADE_NOTE_AT = serenadeNoteTimeline();
    private static final int SERENADE_BAR_STEPS = 8;
    private static final int DANCE_FLOOR = 4;
    private static final float SERENADE_CHIRP_PITCH = 1.2f;
    private static final int SERENADE_RING_TICKS = 10;
    private static final int SERENADE_RING_NOTES = 18;

    private static final EntityDataAccessor<Integer> DATA_INITIAL_VARIANT = SynchedEntityData.defineId(ToucanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> PERCH_FLIGHT = SynchedEntityData.defineId(ToucanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> PERCH_MOUNTING = SynchedEntityData.defineId(ToucanEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> LIFT_PHASE = SynchedEntityData.defineId(ToucanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> LIFT_SERIAL = SynchedEntityData.defineId(ToucanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> LIFT_TARGET_Y = SynchedEntityData.defineId(ToucanEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> LIFT_HOVER_TICKS = SynchedEntityData.defineId(ToucanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SING_TIMER = SynchedEntityData.defineId(ToucanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SING_STEP_TICKS = SynchedEntityData.defineId(ToucanEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CARRIER_GLIDING = SynchedEntityData.defineId(ToucanEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> GLIDE_FLAPS = SynchedEntityData.defineId(ToucanEntity.class, EntityDataSerializers.INT);

    // ==================================================
    //             COMPTEURS ET ANIMATIONS
    // ==================================================

    public final net.minecraft.world.entity.AnimationState preenAnimationState = new net.minecraft.world.entity.AnimationState();
    public final net.minecraft.world.entity.AnimationState fruitTossAnimationState = new net.minecraft.world.entity.AnimationState();

    private int idleGestureCooldown = IDLE_GESTURE_MIN_DELAY;
    private int idleGestureTicks = 0;

    // ==================================================
    //                VARIABLES PROPRES
    // ==================================================

    private float runBlend, runBlendO;
    private float sitBlend, sitBlendO;
    private float restBlend, restBlendO;
    private float perchBlend, perchBlendO;
    private float liftBlend, liftBlendO;
    private float chargeBlend, chargeBlendO;
    private float glideBlend, glideBlendO;
    private float liftSpin, liftSpinO;
    private float liftSpinSpeed = 0f;
    private float liftSpinTarget = -1f;
    private int singPitch = 0;
    private boolean localLifting, localRising, localGliding;
    private int localFlightTick = -100;
    private int singStartTick = -1000;
    private int seenSingTimer = 0;
    private int flapStartTick = -1000;
    private int seenGlideFlaps = 0;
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
    public boolean perchWasLifting = false;

    private int carryCooldown = 0;
    private int napCooldown = 0;
    private UUID pendingCarrier = null;
    private int perchFlightTotal = 0;
    private int perchCarrierId = -1;
    private Vec3 perchFrom = null;
    private Vec3 perchTo = null;

    private int liftRiseTicks = 0;
    private int liftHoverLeft = 0;
    private int liftStuckTicks = 0;
    private double liftLastY = 0;
    private int fallGraceTicks = 0;
    private int glideGroundTicks = 0;
    private int glideFlapCooldown = 0;
    private int choirTicks = 0;

    // ==================================================
    //            INTELLIGENCE ARTIFICIELLE
    // ==================================================

    public ToucanEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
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

        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new OWPanicGoal(this, 2.0f, 1.0, 0) {
            @Override
            protected boolean shouldPanic() {
                return !ToucanEntity.this.isTame() && ToucanEntity.this.getLastHurtByMob() != null && !ToucanEntity.this.isCarried();
            }
        });
        this.goalSelector.addGoal(5, new NapGoal(this, 1f, 900, true));
        this.goalSelector.addGoal(10, new OWBreedGoal(this, 1.0D));
        this.goalSelector.addGoal(10, new ToucanGroundStrollGoal());
        this.goalSelector.addGoal(11, new OWRandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_INITIAL_VARIANT, -1);
        builder.define(PERCH_FLIGHT, 0);
        builder.define(PERCH_MOUNTING, false);
        builder.define(LIFT_PHASE, LIFT_NONE);
        builder.define(LIFT_SERIAL, 0);
        builder.define(LIFT_TARGET_Y, 0f);
        builder.define(LIFT_HOVER_TICKS, Toucan.LIFT_HOVER_TICKS);
        builder.define(SING_TIMER, 0);
        builder.define(SING_STEP_TICKS, Toucan.SERENADE_STEP_TICKS_MAX);
        builder.define(CARRIER_GLIDING, false);
        builder.define(GLIDE_FLAPS, 0);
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
        return OWEntityConfig.Archetypes.MARAUDER;
    }

    @Override
    public OWEntityConfig.Diet getDiet() {
        return OWEntityConfig.Diet.VEGETARIAN;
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
        return OWAdvancements.TOUCAN_TAMED_ADVANCEMENT;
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
        return SoundEvents.PARROT_FLY;
    }

    @Override
    public float wingFlapPitch() {
        return WING_FLAP_PITCH;
    }

    @Override
    public float flapCycleSeconds(int state) {
        return state == FLIGHT_FAST ? FAST_FLAP_CYCLE_SECONDS : FLAP_CYCLE_SECONDS;
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
        return OWEntityRegistry.TOUCAN.get().create(serverLevel);
    }

    @Override
    public boolean isFood(ItemStack itemStack) {
        return itemStack.is(OWTags.Items.TOUCAN_FOOD);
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
    protected @Nullable SoundEvent getAmbientSound() {
        if (isNapping() || isSleeping()) return null;
        return SoundEvents.PARROT_AMBIENT;
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.PARROT_HURT;
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return SoundEvents.PARROT_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return VOICE_PITCH + (this.random.nextFloat() - 0.5f) * 0.12f;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 280;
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
        if (glideFlapCooldown > 0) glideFlapCooldown--;

        tickPerchFlight();
        tickCarrierRestore();
        tickLift();
        tickCarrierGlide();
        tickSerenade();

        if (isCarried() && (!this.isTame() || this.isInResurrection())) dismountFromCarrier();
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target != null && (isSedatedFleeing() || isNapping() || isCarried() || isPerchFlying())) return;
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
        return source.getDirectEntity() instanceof LivingEntity || source.is(DamageTypeTags.IS_FALL);
    }

    @Override
    public void die(DamageSource damageSource) {
        endLift();
        if (isCarried()) this.stopRiding();
        super.die(damageSource);
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        if (entity instanceof ToucanEntity other && !other.isTame() && !this.isTame()) return true;
        return super.isAlliedTo(entity);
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
        return napCooldown <= 0 && !isCarried() && !isPerchFlying();
    }

    @Override
    public boolean canUseUltimate() {
        return super.canUseUltimate() && isCarried() && !isSinging();
    }

    @Override
    protected boolean pausesEnergyRecovery() {
        if (super.pausesEnergyRecovery() || isLifting() || isCarrierGliding()) return true;
        Player carrier = getCarrier();
        return carrier != null && !carrier.onGround() && !carrier.isInWater() && !carrier.isPassenger();
    }

    // ==================================================
    //                  PERCHOIR DE TÊTE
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
        beginPerchFlight(player, true, this.position(), headPose(player, player.isCrouching() ? 1f : 0f, 1f).position());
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
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PARROT_FLY, SoundSource.NEUTRAL, 0.8f,
                (0.95f + this.random.nextFloat() * 0.15f) * WING_FLAP_PITCH);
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
        if (mounting) perchTo = headPose(carrier, carrier.isCrouching() ? 1f : 0f, 1f).position();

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
        settleOnHead(carrier);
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

    private void settleOnHead(Player carrier) {
        syncPassengersToCarrier(carrier);
        shakeOffHunters();
        this.pendingCarrier = null;
        this.level().playSound(null, carrier.getX(), carrier.getY(), carrier.getZ(), SoundEvents.PARROT_AMBIENT,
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
        Vec3 start = carrier == null ? this.position() : headPose(carrier, this.crouchAmount, 1f).position();
        endLift();
        setCarrierGliding(false);
        this.entityData.set(SING_TIMER, 0);
        choirTicks = 0;
        this.stopRiding();
        napCooldown = NAP_COOLDOWN_AFTER_DISMOUNT;
        if (carrier == null) return;
        fallGraceTicks = 0;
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

    public static ChameleonEntity.PerchPose headPose(Player carrier, float crouch, float partialTicks) {
        return ChameleonEntity.perchPose(carrier, 1f, crouch, partialTicks);
    }

    public ChameleonEntity.PerchPose currentHeadPose(Player carrier, float partialTicks) {
        return headPose(carrier, Mth.lerp(partialTicks, crouchAmountO, crouchAmount), partialTicks);
    }

    @Override
    public void rideTick() {
        super.rideTick();

        Player carrier = getCarrier();
        if (carrier == null) return;

        this.getNavigation().stop();
        this.crouchAmountO = this.crouchAmount;
        this.crouchAmount += ((carrier.isCrouching() ? 1f : 0f) - this.crouchAmount) * CROUCH_BLEND;

        ChameleonEntity.PerchPose pose = headPose(carrier, this.crouchAmount, 1f);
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

    public static @Nullable ToucanEntity carriedOn(@Nullable Player player) {
        if (player == null) return null;
        for (Entity passenger : player.getPassengers()) {
            if (passenger instanceof ToucanEntity toucan) return toucan;
        }
        return null;
    }

    // ==================================================
    //                ENVOL TOURNOYANT
    // ==================================================

    public boolean canStartLift() {
        Player carrier = getCarrier();
        if (carrier == null || carrier.isPassenger() || carrier.isFallFlying() || carrier.getAbilities().flying) return false;
        int phase = getLiftPhase();
        if ((phase != LIFT_NONE && phase != LIFT_CHARGING) || isCarrierGliding() || isSinging()) return false;
        return carrier.onGround() || carrier.isInWater() || carrier.fallDistance < 1.5f;
    }

    public int liftBlocks(float factor) {
        int max = hasThermalColumn() ? Toucan.LIFT_BLOCKS_THERMAL : Toucan.LIFT_BLOCKS_MAX;
        return Math.round(Mth.lerp(Mth.clamp(factor, 0f, 1f), Toucan.LIFT_BLOCKS_MIN, max));
    }

    public int liftHoverTicks() {
        return hasThermalColumn() ? Toucan.LIFT_THERMAL_HOVER_TICKS : Toucan.LIFT_HOVER_TICKS;
    }

    public boolean hasThermalColumn() {
        return OWPistePassives.has(this, OWPistePassives.THERMAL_COLUMN);
    }

    public boolean hasContagiousChoir() {
        return OWPistePassives.has(this, OWPistePassives.CONTAGIOUS_CHOIR);
    }

    public void startLiftCharge() {
        if (this.level().isClientSide()) return;
        if (!canStartLift() || isServerAttackOnCooldown(OWAttackIds.TOUCAN_LIFT)) return;
        this.entityData.set(LIFT_PHASE, LIFT_CHARGING);
    }

    public void cancelLiftCharge() {
        if (getLiftPhase() == LIFT_CHARGING) this.entityData.set(LIFT_PHASE, LIFT_NONE);
    }

    public boolean performLift(float factor) {
        if (this.level().isClientSide()) return false;
        Player carrier = getCarrier();
        if (getLiftPhase() == LIFT_CHARGING) this.entityData.set(LIFT_PHASE, LIFT_NONE);
        if (carrier == null || !canStartLift()) return false;

        this.setVitalEnergy(this.getVitalEnergy() + Toucan.LIFT_ENERGY);
        this.startServerAttackCooldown(OWAttackIds.TOUCAN_LIFT, Toucan.LIFT_COOLDOWN_TICKS);

        liftRiseTicks = 0;
        liftStuckTicks = 0;
        liftLastY = carrier.getY();
        liftHoverLeft = liftHoverTicks();
        this.entityData.set(LIFT_TARGET_Y, (float) (carrier.getY() + liftBlocks(factor)));
        this.entityData.set(LIFT_HOVER_TICKS, liftHoverLeft);
        this.entityData.set(LIFT_SERIAL, this.entityData.get(LIFT_SERIAL) + 1);
        this.entityData.set(LIFT_PHASE, LIFT_RISING);
        carrier.resetFallDistance();

        this.level().playSound(null, carrier.getX(), carrier.getY(), carrier.getZ(), SoundEvents.PARROT_FLY, SoundSource.PLAYERS, 1.2f, 0.9f + factor * 0.3f);
        this.level().playSound(null, carrier.getX(), carrier.getY(), carrier.getZ(), SoundEvents.BREEZE_JUMP, SoundSource.PLAYERS, 0.8f, 1.3f);
        this.level().playSound(null, carrier.getX(), carrier.getY(), carrier.getZ(), SoundEvents.PARROT_AMBIENT, SoundSource.NEUTRAL, 1.0f, 1.45f);
        if (this.level() instanceof ServerLevel server) {
            server.sendParticles(OWSkinFx.tint(this, ParticleTypes.CLOUD), carrier.getX(), carrier.getY() + 0.1, carrier.getZ(), 14, 0.45, 0.05, 0.45, 0.06);
            BlockState under = carrier.getBlockStateOn();
            if (!under.isAir()) {
                server.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, under),
                        carrier.getX(), carrier.getY() + 0.05, carrier.getZ(), 18, 0.5, 0.02, 0.5, 0.15);
            }
        }
        return true;
    }

    private void tickLift() {
        Player carrier = getCarrier();
        int phase = getLiftPhase();
        if (carrier == null) {
            if (phase != LIFT_NONE) endLift();
            if (fallGraceTicks > 0) fallGraceTicks--;
            return;
        }

        if (phase == LIFT_RISING) {
            carrier.resetFallDistance();
            liftRiseTicks++;
            double y = carrier.getY();
            boolean arrived = y >= getLiftTargetY() - 0.35;
            liftStuckTicks = liftRiseTicks > Toucan.LIFT_RAMP_TICKS + 2 && y - liftLastY < 0.02 ? liftStuckTicks + 1 : 0;
            liftLastY = y;
            if (liftRiseTicks % 3 == 0) {
                this.level().playSound(null, carrier.getX(), carrier.getY() + 1.8, carrier.getZ(), SoundEvents.PARROT_FLY, SoundSource.PLAYERS,
                        0.7f, 1.4f + this.random.nextFloat() * 0.3f);
            }
            if (this.level() instanceof ServerLevel server && liftRiseTicks % 2 == 0) {
                server.sendParticles(OWSkinFx.tint(this, ParticleTypes.CLOUD), carrier.getX(), carrier.getY() - 0.2, carrier.getZ(), 2, 0.25, 0.05, 0.25, 0.01);
            }
            if (arrived || liftStuckTicks >= Toucan.LIFT_STUCK_TICKS || liftRiseTicks >= Toucan.LIFT_MAX_RISE_TICKS) {
                this.entityData.set(LIFT_PHASE, LIFT_HOVER);
                if (this.level() instanceof ServerLevel server) {
                    server.sendParticles(OWSkinFx.tint(this, ParticleTypes.CLOUD), carrier.getX(), carrier.getY() + 1.9, carrier.getZ(), 10, 0.6, 0.1, 0.6, 0.04);
                }
                this.level().playSound(null, carrier.getX(), carrier.getY() + 1.8, carrier.getZ(), SoundEvents.PARROT_AMBIENT, SoundSource.NEUTRAL, 1.0f, 1.6f);
            }
        } else if (phase == LIFT_HOVER) {
            carrier.resetFallDistance();
            if (--liftHoverLeft <= 0) endLift();
        }

        if (fallGraceTicks > 0) {
            fallGraceTicks--;
            carrier.resetFallDistance();
        }
    }

    private void endLift() {
        if (getLiftPhase() == LIFT_RISING || getLiftPhase() == LIFT_HOVER) fallGraceTicks = Toucan.LIFT_SERVER_GRACE_TICKS;
        this.entityData.set(LIFT_PHASE, LIFT_NONE);
        liftRiseTicks = 0;
        liftHoverLeft = 0;
        liftStuckTicks = 0;
    }

    public int getLiftPhase() {
        return this.entityData.get(LIFT_PHASE);
    }

    public void reportLocalFlight(boolean lifting, boolean rising, boolean gliding) {
        this.localLifting = lifting;
        this.localRising = rising;
        this.localGliding = gliding;
        this.localFlightTick = this.tickCount;
    }

    private boolean hasLocalFlight() {
        return this.tickCount - localFlightTick <= 2;
    }

    public boolean visuallyLifting() {
        return hasLocalFlight() ? localLifting : isLifting();
    }

    public boolean visuallyGliding() {
        return hasLocalFlight() ? localGliding : isCarrierGliding();
    }

    private boolean visuallyRising() {
        return hasLocalFlight() ? localRising : getLiftPhase() == LIFT_RISING;
    }

    public boolean isLifting() {
        int phase = getLiftPhase();
        return phase == LIFT_RISING || phase == LIFT_HOVER;
    }

    public boolean isLiftCharging() {
        return getLiftPhase() == LIFT_CHARGING;
    }

    public double getLiftTargetY() {
        return this.entityData.get(LIFT_TARGET_Y);
    }

    public int getLiftSerial() {
        return this.entityData.get(LIFT_SERIAL);
    }

    public int getSyncedLiftHoverTicks() {
        return this.entityData.get(LIFT_HOVER_TICKS);
    }

    // ==================================================
    //                 AILES PORTANTES
    // ==================================================

    public void setCarrierGliding(boolean gliding) {
        if (this.level().isClientSide()) return;
        boolean was = isCarrierGliding();
        if (gliding && (getCarrier() == null || isLifting())) return;
        if (was && !gliding) fallGraceTicks = Math.max(fallGraceTicks, Toucan.GLIDE_FALL_GRACE_TICKS);
        glideGroundTicks = 0;
        this.entityData.set(CARRIER_GLIDING, gliding);
        Player carrier = getCarrier();
        if (gliding && carrier != null) {
            carrier.resetFallDistance();
            this.level().playSound(null, carrier.getX(), carrier.getY() + 1.8, carrier.getZ(), SoundEvents.PARROT_FLY, SoundSource.PLAYERS, 0.8f, 1.2f);
        }
    }

    public boolean tryGlideFlap() {
        if (this.level().isClientSide() || !isCarrierGliding() || glideFlapCooldown > 0) return false;
        if (lacksVitalEnergyFor(Toucan.GLIDE_FLAP_ENERGY)) {
            this.canShowVitalEnergyLack = true;
            return false;
        }
        Player carrier = getCarrier();
        if (carrier == null) return false;
        this.setVitalEnergy(this.getVitalEnergy() + Toucan.GLIDE_FLAP_ENERGY);
        glideFlapCooldown = Toucan.GLIDE_FLAP_COOLDOWN_TICKS - 2;
        this.entityData.set(GLIDE_FLAPS, this.entityData.get(GLIDE_FLAPS) + 1);
        carrier.resetFallDistance();
        this.level().playSound(null, carrier.getX(), carrier.getY() + 1.8, carrier.getZ(), SoundEvents.PARROT_FLY, SoundSource.PLAYERS, 1.1f, 1.0f);
        this.level().playSound(null, carrier.getX(), carrier.getY() + 1.8, carrier.getZ(), SoundEvents.PHANTOM_FLAP, SoundSource.PLAYERS, 0.5f, 1.6f);
        if (this.level() instanceof ServerLevel server) {
            server.sendParticles(OWSkinFx.tint(this, ParticleTypes.CLOUD), carrier.getX(), carrier.getY() + 1.4, carrier.getZ(), 6, 0.5, 0.1, 0.5, 0.02);
        }
        return true;
    }

    private void tickCarrierGlide() {
        if (!isCarrierGliding()) return;
        Player carrier = getCarrier();
        if (carrier == null) {
            this.entityData.set(CARRIER_GLIDING, false);
            return;
        }
        carrier.resetFallDistance();
        boolean grounded = carrier.onGround() || carrier.isInWater() || carrier.isPassenger();
        glideGroundTicks = grounded ? glideGroundTicks + 1 : 0;
        if (glideGroundTicks > GLIDE_GROUND_TIMEOUT) setCarrierGliding(false);
    }

    public boolean isCarrierGliding() {
        return this.entityData.get(CARRIER_GLIDING);
    }

    public boolean protectsCarrierFromFall() {
        return isLifting() || isCarrierGliding() || fallGraceTicks > 0;
    }

    public static boolean protectsFall(Player player) {
        ToucanEntity toucan = carriedOn(player);
        return toucan != null && toucan.protectsCarrierFromFall();
    }

    public int getGlideFlaps() {
        return this.entityData.get(GLIDE_FLAPS);
    }

    // ==================================================
    //               SÉRÉNADE TROPICALE
    // ==================================================

    public boolean activateSerenade() {
        if (this.level().isClientSide()) return false;
        Player carrier = getCarrier();
        if (carrier == null || !this.isTame() || this.isInResurrection() || isSinging()) return false;
        if (isServerAttackOnCooldown(OWAttackIds.TOUCAN_SERENADE)) return false;
        if (lacksVitalEnergyFor(Toucan.SERENADE_ENERGY)) {
            this.canShowVitalEnergyLack = true;
            return false;
        }
        if (getLiftPhase() == LIFT_CHARGING) cancelLiftCharge();

        this.setVitalEnergy(this.getVitalEnergy() + Toucan.SERENADE_ENERGY);
        this.startServerAttackCooldown(OWAttackIds.TOUCAN_SERENADE, Toucan.SERENADE_COOLDOWN_TICKS);
        singPitch = Mth.randomBetweenInclusive(this.random, Toucan.SERENADE_PITCH_MIN, Toucan.SERENADE_PITCH_MAX);
        this.entityData.set(SING_STEP_TICKS, Mth.randomBetweenInclusive(this.random, Toucan.SERENADE_STEP_TICKS_MIN, Toucan.SERENADE_STEP_TICKS_MAX));
        this.entityData.set(SING_TIMER, singTicks());
        choirTicks = 0;
        this.level().playSound(null, carrier.getX(), carrier.getY() + 2, carrier.getZ(), SoundEvents.PARROT_AMBIENT, SoundSource.NEUTRAL, 1.4f, 1.5f);
        return true;
    }

    private void tickSerenade() {
        int timer = this.entityData.get(SING_TIMER);
        Player carrier = getCarrier();
        if (timer > 0) {
            if (carrier == null) {
                this.entityData.set(SING_TIMER, 0);
                return;
            }
            int age = singTicks() - timer;
            this.entityData.set(SING_TIMER, timer - 1);
            singTick(carrier, age);
        }

        if (choirTicks > 0) {
            choirTicks--;
            if (carrier != null && choirTicks > 0 && choirTicks % Toucan.CHOIR_INTERVAL_TICKS == 0) {
                for (LivingEntity target : serenadeTargets(carrier)) {
                    if (OWTrance.entrance(target, choirTicks)) noteBurst(target);
                }
            }
        }
    }

    private static int[] serenadeNoteStarts() {
        int[] starts = new int[Toucan.SERENADE_STEPS.length];
        int tick = 0;
        for (int i = 0; i < starts.length; i++) {
            starts[i] = tick;
            tick += Toucan.SERENADE_STEPS[i];
        }
        return starts;
    }

    private static int[] serenadeNoteTimeline() {
        int[] timeline = new int[Toucan.SERENADE_SONG_STEPS];
        int tick = 0;
        for (int i = 0; i < Toucan.SERENADE_STEPS.length; i++) {
            int length = Toucan.SERENADE_STEPS[i];
            for (int j = 0; j < length && tick < timeline.length; j++) timeline[tick++] = i;
        }
        return timeline;
    }

    private int serenadeSemitone(int note) {
        return Toucan.SERENADE_NOTES[note] + singPitch;
    }

    private float serenadePitch(int note) {
        return (float) Math.pow(2.0, serenadeSemitone(note) / 12.0);
    }

    private void playSerenadeNote(Vec3 beak, int note) {
        float pitch = serenadePitch(note);
        int steps = Toucan.SERENADE_STEPS[note];
        boolean accent = steps >= 2 || SERENADE_NOTE_START[note] % SERENADE_BAR_STEPS == 0;
        this.level().playSound(null, beak.x, beak.y, beak.z, SoundEvents.NOTE_BLOCK_FLUTE.value(), SoundSource.NEUTRAL, 1.2f, pitch);
        if (accent) this.level().playSound(null, beak.x, beak.y, beak.z, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.NEUTRAL, 0.55f, pitch);
        playSerenadeChirp(beak, pitch, steps >= 2 ? 0.7f : 0.5f);
        if (this.level() instanceof ServerLevel server) {
            double color = Mth.clamp((serenadeSemitone(note) + 12) / 24.0, 0.0, 1.0);
            server.sendParticles(OWSkinFx.tint(this, ParticleTypes.NOTE), beak.x, beak.y + 0.3, beak.z, 0, color, 0.0, 0.0, 1.0);
        }
    }

    private void playSerenadeChirp(Vec3 beak, float pitch, float volume) {
        float chirp = Mth.clamp(pitch * SERENADE_CHIRP_PITCH * (0.97f + this.random.nextFloat() * 0.06f), 0.5f, 2.0f);
        this.level().playSound(null, beak.x, beak.y, beak.z, SoundEvents.PARROT_AMBIENT, SoundSource.NEUTRAL, volume, chirp);
    }

    private void singTick(Player carrier, int age) {
        Vec3 beak = this.position().add(0, 0.5, 0);
        int stepTicks = getSingStepTicks();
        int step = age / stepTicks;
        int note = age >= 0 && age % stepTicks == 0 && step < SERENADE_NOTE_AT.length ? SERENADE_NOTE_AT[step] : -1;
        if (note >= 0) {
            int held = step - SERENADE_NOTE_START[note];
            if (held == 0) playSerenadeNote(beak, note);
            else if (Toucan.SERENADE_STEPS[note] >= 2 && held % 2 == 1) {
                playSerenadeChirp(beak, serenadePitch(note), 0.35f);
            }
        }
        if (this.level() instanceof ServerLevel server && age % 3 == 1) {
            server.sendParticles(OWSkinFx.tint(this, ParticleTypes.NOTE), beak.x + (this.random.nextDouble() - 0.5) * 0.6, beak.y + 0.4,
                    beak.z + (this.random.nextDouble() - 0.5) * 0.6, 0, this.random.nextInt(25) / 24.0, 0.0, 0.0, 1.0);
        }

        if (age == Toucan.SERENADE_WAVE_TICK) releaseSerenadeWave(carrier);
        if (age > Toucan.SERENADE_WAVE_TICK && age <= Toucan.SERENADE_WAVE_TICK + SERENADE_RING_TICKS && this.level() instanceof ServerLevel server) {
            double radius = (age - Toucan.SERENADE_WAVE_TICK) / (double) SERENADE_RING_TICKS * Toucan.SERENADE_RADIUS;
            for (int i = 0; i < SERENADE_RING_NOTES; i++) {
                double angle = i / (double) SERENADE_RING_NOTES * Math.PI * 2.0 + age * 0.2;
                server.sendParticles(OWSkinFx.tint(this, ParticleTypes.NOTE), carrier.getX() + Math.cos(angle) * radius, carrier.getY() + 1.0,
                        carrier.getZ() + Math.sin(angle) * radius, 0, (i % 25) / 24.0, 0.0, 0.0, 1.0);
            }
        }
    }

    private void releaseSerenadeWave(Player carrier) {
        this.level().playSound(null, carrier.getX(), carrier.getY() + 1, carrier.getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.6f, 1.2f);
        this.level().playSound(null, carrier.getX(), carrier.getY() + 1, carrier.getZ(), SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 1.4f, 1.0f);
        int dancers = 0;
        for (LivingEntity target : serenadeTargets(carrier)) {
            if (!OWTrance.entrance(target, Toucan.TRANCE_TICKS)) continue;
            noteBurst(target);
            dancers++;
        }
        if (dancers >= DANCE_FLOOR) OWAdvancementAwards.grant(carrier, OWAdvancements.DANCE_PARTY);
        choirTicks = hasContagiousChoir() ? Toucan.TRANCE_TICKS : 0;
    }

    private void noteBurst(LivingEntity target) {
        if (!(this.level() instanceof ServerLevel server)) return;
        server.sendParticles(OWSkinFx.tint(this, ParticleTypes.NOTE), target.getX(), target.getY() + target.getBbHeight() + 0.4, target.getZ(),
                0, this.random.nextInt(25) / 24.0, 0.0, 0.0, 1.0);
    }

    private List<LivingEntity> serenadeTargets(Player carrier) {
        double radius = Toucan.SERENADE_RADIUS;
        AABB area = carrier.getBoundingBox().inflate(radius, 4.0, radius);
        return this.level().getEntitiesOfClass(LivingEntity.class, area,
                candidate -> candidate.distanceToSqr(carrier) <= radius * radius && isSerenadeTarget(candidate, carrier));
    }

    private boolean isSerenadeTarget(LivingEntity candidate, Player carrier) {
        if (!OWTrance.canBeEntranced(candidate) || !(candidate instanceof Mob mob)) return false;
        if (candidate == this || candidate.isPassengerOfSameVehicle(carrier)) return false;
        if (OWAllies.areAllies(carrier, candidate) || carrier.isAlliedTo(candidate) || this.isAlliedTo(candidate)) return false;
        if (candidate instanceof Enemy) return true;
        LivingEntity target = mob.getTarget();
        if (target != null && (target == carrier || target == this || OWAllies.areAllies(carrier, target))) return true;
        if (candidate instanceof OWEntity owEntity && !owEntity.isTame()
                && owEntity.getTemperament() == OWEntityConfig.Temperament.AGGRESSIVE) return true;
        return candidate == carrier.getLastHurtMob() || candidate.getLastHurtByMob() == carrier;
    }

    public boolean isSinging() {
        return this.entityData.get(SING_TIMER) > 0;
    }

    public int getSingStepTicks() {
        return Math.max(1, this.entityData.get(SING_STEP_TICKS));
    }

    public int singTicks() {
        return Toucan.SERENADE_SONG_STEPS * getSingStepTicks();
    }

    public float singSeconds(float partialTick) {
        int age = this.tickCount - singStartTick;
        return age > singTicks() + 4 ? -1f : (age + partialTick) / 20f;
    }

    public float glideFlapSeconds(float partialTick) {
        int age = this.tickCount - flapStartTick;
        return age > 14 ? -1f : (age + partialTick) / 20f;
    }

    public void playLocalFlap() {
        flapStartTick = this.tickCount;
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

            this.setVariant(ToucanVariant.byId(this.random.nextInt(ToucanVariant.BY_ID.length)));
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
        handleIdleGestures();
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
        stopIdleGestures();
        (this.random.nextInt(3) == 0 ? fruitTossAnimationState : preenAnimationState).start(this.tickCount);
        idleGestureTicks = GESTURE_TICKS;
    }

    private void stopIdleGestures() {
        this.preenAnimationState.stop();
        this.fruitTossAnimationState.stop();
    }

    public boolean canPlayIdleGesture() {
        return !this.isNapping() && !this.isSitting() && !this.isMoving() && !this.isCarried()
                && !this.isInWater() && !isKnockedOut() && !isAirborneFlight();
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

        boolean carried = this.isCarried();
        chargeBlendO = chargeBlend;
        chargeBlend = approach(chargeBlend, carried && this.isLiftCharging() ? 1f : 0f, CHARGE_BLEND_RATE);

        liftBlendO = liftBlend;
        liftBlend = approach(liftBlend, carried && this.visuallyLifting() ? 1f : 0f, LIFT_BLEND_RATE);

        glideBlendO = glideBlend;
        glideBlend = approach(glideBlend, carried && this.visuallyGliding() && !this.visuallyLifting() ? 1f : 0f, GLIDE_BLEND_RATE);

        liftSpinO = liftSpin;
        if (carried && visuallyRising()) {
            liftSpinTarget = -1f;
            liftSpinSpeed = Math.min(Toucan.LIFT_SPIN_MAX_SPEED, liftSpinSpeed + Toucan.LIFT_SPIN_RAMP);
            liftSpin += liftSpinSpeed;
        } else if (liftSpin != 0f) {
            if (liftSpinTarget < 0f) {
                float stopping = liftSpinSpeed / SPIN_SETTLE_GAIN;
                liftSpinTarget = (float) Math.ceil((liftSpin + stopping) / 360f) * 360f;
            }
            float remaining = liftSpinTarget - liftSpin;
            liftSpinSpeed = Math.min(remaining * SPIN_SETTLE_GAIN, Math.max(liftSpinSpeed * SPIN_SETTLE_DRAG, SPIN_SETTLE_CRUISE));
            liftSpin += liftSpinSpeed;
            if (remaining - liftSpinSpeed < 0.3f) {
                liftSpin = 0f;
                liftSpinO = 0f;
                liftSpinSpeed = 0f;
                liftSpinTarget = -1f;
            }
        }

        int timer = this.entityData.get(SING_TIMER);
        if (timer > seenSingTimer) singStartTick = this.tickCount - (singTicks() - timer);
        seenSingTimer = timer;

        int flaps = getGlideFlaps();
        if (flaps != seenGlideFlaps) {
            if (this.tickCount - flapStartTick > 8) flapStartTick = this.tickCount;
            seenGlideFlaps = flaps;
        }
    }

    private static float approach(float value, float target, float step) {
        return value < target ? Math.min(value + step, target) : Math.max(value - step, target);
    }

    public float runBlend(float partialTick) { return Mth.lerp(partialTick, runBlendO, runBlend); }

    public float sitBlend(float partialTick) { return Mth.lerp(partialTick, sitBlendO, sitBlend); }

    public float restBlend(float partialTick) { return Mth.lerp(partialTick, restBlendO, restBlend); }

    public float perchBlend(float partialTick) { return Mth.lerp(partialTick, perchBlendO, perchBlend); }

    public float liftBlend(float partialTick) { return Mth.lerp(partialTick, liftBlendO, liftBlend); }

    public float chargeBlend(float partialTick) { return Mth.lerp(partialTick, chargeBlendO, chargeBlend); }

    public float glideBlend(float partialTick) { return Mth.lerp(partialTick, glideBlendO, glideBlend); }

    public float liftSpin(float partialTick) { return Mth.lerp(partialTick, liftSpinO, liftSpin); }

    // ==================================================
    //                    ACCESSEURS
    // ==================================================

    @Override
    public void setVariant(OWEntity entity, int variant) {
        if (entity instanceof ToucanEntity toucan) {
            toucan.setVariant(ToucanVariant.byId(variant));
            toucan.setInitialVariant(ToucanVariant.byId(variant));
        }
    }

    public ToucanVariant getVariant() {
        return ToucanVariant.byId(this.getTypeVariant() & 255);
    }

    public void setVariant(ToucanVariant variant) {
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

    public ToucanVariant getInitialVariant() {
        return ToucanVariant.byId(this.entityData.get(DATA_INITIAL_VARIANT));
    }

    public void setInitialVariant(ToucanVariant variant) {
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
        Player carrier = getCarrier();
        UUID carrierId = carrier != null ? carrier.getUUID() : pendingCarrier;
        if (carrierId != null) tag.putUUID("headCarrier", carrierId);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(DATA_INITIAL_VARIANT, tag.getInt("getInitialVariant"));
        this.entityData.set(VARIANT, tag.getInt("Variant"));
        this.foodGiven = tag.getInt("foodGiven");
        this.foodWanted = tag.getInt("foodWanted");
        if (tag.hasUUID("headCarrier")) this.pendingCarrier = tag.getUUID("headCarrier");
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

    class ToucanGroundStrollGoal extends RandomStrollGoal {

        public ToucanGroundStrollGoal() {
            super(ToucanEntity.this, 0.8D);
        }

        @Override
        public boolean canUse() {
            return !ToucanEntity.this.isAirborneFlight() && !ToucanEntity.this.isCarried() && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return !ToucanEntity.this.isAirborneFlight() && !ToucanEntity.this.isCarried() && super.canContinueToUse();
        }
    }
}
