package net.tiew.operationWild.entity.animals.flying;

import net.tiew.operationWild.advancements.OWAdvancementAwards;
import com.mojang.math.Axis;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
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
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.client.OWClientHooks;
import net.tiew.operationWild.core.OWTags;
import net.tiew.operationWild.core.OWUtils;
import net.tiew.operationWild.effect.OWEffects;
import net.tiew.operationWild.entity.IOWCarriedCompanion;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.OWRemotePilots;
import net.tiew.operationWild.entity.OWSemiFlyingEntity;
import net.tiew.operationWild.entity.animals.terrestrial.ChameleonEntity;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants.Vulture;
import net.tiew.operationWild.entity.attacks.OWPistePassives;
import net.tiew.operationWild.entity.breakout.OWBreakLevel;
import net.tiew.operationWild.entity.config.IOWEntity;
import net.tiew.operationWild.entity.config.IOWTamable;
import net.tiew.operationWild.entity.config.OWEntityConfig;
import net.tiew.operationWild.entity.config.OWTargetLists;
import net.tiew.operationWild.entity.goals.NapGoal;
import net.tiew.operationWild.entity.goals.global.OWBreedGoal;
import net.tiew.operationWild.entity.goals.global.OWRandomLookAroundGoal;
import net.tiew.operationWild.entity.taming.OWSedationImpact;
import net.tiew.operationWild.entity.variants.VultureVariant;
import net.tiew.operationWild.networking.OWNetworkHandler;
import net.tiew.operationWild.networking.packets.to_client.RemotePilotPacket;
import net.tiew.operationWild.particle.OWParticles;
import net.tiew.operationWild.team.OWTribePermission;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.List;
import java.util.UUID;
import net.tiew.operationWild.entity.skin.OWSkinFx;

public class VultureEntity extends OWSemiFlyingEntity implements IOWEntity, IOWTamable, IOWCarriedCompanion {
    // ==================================================
    //              CONSTANTES PRINCIPALES
    // ==================================================

    public static final double TAMING_EXPERIENCE = 70.0;
    public static final int MAX_SOMNOLENCE = 400;
    public static final int SOMNOLENCE_LOSS_INTERVAL = 1;
    public static final int SOMNOLENCE_LOSS_INTERVAL_ASLEEP = 6;
    public static final int FOOD_WANTED_MIN = 4;
    public static final int FOOD_WANTED_MAX = 7;
    public static final int ENTITY_COLOR = 0x694235;
    public static final int DEFAULT_SKIN_INDEX = 0;

    public static final double BASE_HEALTH = 20.0;
    public static final double BASE_DAMAGE = 4.0;
    public static final double BASE_SPEED = 0.17;

    public static final float PERCH_SCALE = 0.82f;

    private static final float MAX_VITAL_ENERGY = 260f;
    private static final int SEDATION_WAKE_TICKS = 50;
    private static final int GRIFFON_VARIANT_CHANCE = 25;
    private static final int CINEREOUS_VARIANT_CHANCE = 15;
    private static final float RUN_BLEND_RATE = 0.2f;
    private static final float SIT_BLEND_RATE = 0.1f;
    private static final float REST_BLEND_RATE = 0.07f;
    private static final float PERCH_BLEND_RATE = 0.12f;
    private static final float DIVE_BLEND_RATE = 0.12f;
    private static final float LAUNCH_BLEND_RATE = 1f / 6f;
    private static final float LAUNCH_FADE_RATE = 0.25f;
    private static final int IDLE_GESTURE_MIN_DELAY = 300;
    private static final int IDLE_GESTURE_MAX_DELAY = 760;
    private static final int GESTURE_TICKS = 60;
    private static final float VOICE_PITCH = 0.7f;
    private static final float FLAP_CYCLE_SECONDS = 0.75f;
    private static final float FAST_FLAP_CYCLE_SECONDS = 0.5f;
    private static final float WING_FLAP_PITCH = 1.4f;
    private static final double WATER_EXIT_LIFT = 0.4;
    private static final double WATER_EXIT_CLEARANCE = 1.2;
    private static final double WATER_FLOAT_SPEED = 0.05;
    private static final float WATER_FLOAT_FRACTION = 0.4f;

    private static final double SHOULDER_SIDE = 0.45;
    private static final double SHOULDER_FORWARD = -0.02;
    private static final float CROUCH_PITCH = 9f;
    private static final float CROUCH_BLEND = 0.35f;
    private static final double BALANCE_FALL_GAIN = 2.2;
    private static final double BALANCE_DEAD_ZONE = 0.12;
    private static final int CARRY_TOGGLE_COOLDOWN = 10;
    private static final int NAP_COOLDOWN_AFTER_DISMOUNT = 200;
    private static final double CARRIER_RESTORE_RANGE = 8.0;
    private static final double HUNTER_RELEASE_RANGE = 24.0;
    private static final double[] LAUNCH_LIFTS = {0.1, 0.45, 0.8, 1.2};
    private static final double SERVER_COLLISION_SLACK = 0.0625;
    private static final double TARGET_MIN_DISTANCE = 1.0E-4;

    private static final TicketType<Integer> LINK_TICKET = TicketType.create("ow_vulture_link", Integer::compareTo);

    private static final EntityDataAccessor<Integer> DATA_INITIAL_VARIANT = SynchedEntityData.defineId(VultureEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> IS_MAD = SynchedEntityData.defineId(VultureEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> PILOT_ID = SynchedEntityData.defineId(VultureEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> PERCH_FLIGHT = SynchedEntityData.defineId(VultureEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> PERCH_MOUNTING = SynchedEntityData.defineId(VultureEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> GUST_COUNT = SynchedEntityData.defineId(VultureEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> GUST_COOLDOWN = SynchedEntityData.defineId(VultureEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> LAUNCHING = SynchedEntityData.defineId(VultureEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<ItemStack> HELD_ITEM = SynchedEntityData.defineId(VultureEntity.class, EntityDataSerializers.ITEM_STACK);

    // ==================================================
    //             COMPTEURS ET ANIMATIONS
    // ==================================================

    public final AnimationState eatAnimationState = new AnimationState();
    public final AnimationState threatAnimationState = new AnimationState();

    private int idleGestureCooldown = IDLE_GESTURE_MIN_DELAY;
    private int idleGestureTicks = 0;
    private boolean wasMad = false;

    // ==================================================
    //                VARIABLES PROPRES
    // ==================================================

    private float runBlend, runBlendO;
    private float sitBlend, sitBlendO;
    private float restBlend, restBlendO;
    private float perchBlend, perchBlendO;
    private float perchBalance, perchBalanceO;
    private float diveBlend, diveBlendO;
    private float launchBlend, launchBlendO;
    public float crouchAmount, crouchAmountO;
    private long lastStepSoundMs = 0L;
    private int seenGustCount = 0;
    private int gustStartTick = -1000;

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
    public boolean perchWasLaunching = false;

    private int carryCooldown = 0;
    private int napCooldown = 0;
    private UUID pendingCarrier = null;
    private int perchFlightTotal = 0;
    private int perchCarrierId = -1;
    private Vec3 perchFrom = null;
    private Vec3 perchTo = null;
    private Vec3 perchVelocity = Vec3.ZERO;

    private UUID pilotUuid = null;
    private ChunkPos linkChunk = null;
    private int linkRadius = 0;
    private boolean returnArmed = false;
    private int gustTicks = 0;
    private int inputAge = 0;
    private double linkRange = Vulture.LINK_RANGE;
    private int launchTicks = 0;
    private Vec3 lastPilotStep = Vec3.ZERO;

    private float pilotForward = 0f;
    private float pilotStrafe = 0f;
    private float pilotYaw = 0f;
    private float pilotPitch = 0f;

    // ==================================================
    //            INTELLIGENCE ARTIFICIELLE
    // ==================================================

    public VultureEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, BASE_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, BASE_SPEED)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.ATTACK_DAMAGE, BASE_DAMAGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.1D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();

        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(3, new VultureMeleeAttackGoal());
        this.goalSelector.addGoal(5, new NapGoal(this, 1f, 900, true));
        this.goalSelector.addGoal(10, new OWBreedGoal(this, 1.0D));
        this.goalSelector.addGoal(10, new VultureGroundStrollGoal());
        this.goalSelector.addGoal(11, new OWRandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_INITIAL_VARIANT, -1);
        builder.define(IS_MAD, false);
        builder.define(PILOT_ID, -1);
        builder.define(PERCH_FLIGHT, 0);
        builder.define(PERCH_MOUNTING, false);
        builder.define(GUST_COUNT, 0);
        builder.define(GUST_COOLDOWN, 0);
        builder.define(LAUNCHING, false);
        builder.define(HELD_ITEM, ItemStack.EMPTY);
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
        return 3f;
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
        return 4.4f;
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
        return OWEntityConfig.Archetypes.ASSASSIN;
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
    public List<Class<?>> getFavoriteTargetsByBeingNonTame() {
        return OWTargetLists.VULTURE;
    }

    @Override
    public float vehicleRunSpeedMultiplier() {
        return 2.4f;
    }

    @Override
    public float vehicleWalkSpeedMultiplier() {
        return 3.4f;
    }

    @Override
    public float vehicleComboSpeedMultiplier() {
        return 2f;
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
        return OWAdvancements.VULTURE_TAMED_ADVANCEMENT;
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
        return 0.24f;
    }

    @Override
    public double vehicleFlySpeed() {
        return 0.26;
    }

    @Override
    public double vehicleFlyRunSpeed() {
        return 0.42;
    }

    @Override
    public boolean canGlideInFlight() {
        return true;
    }

    @Override
    public int vehicleTakeoffDuration() {
        return 16;
    }

    @Override
    public double vehicleDiveSpeed() {
        return 1.25;
    }

    @Override
    public float vehicleGlideEntryPitch() {
        return 22f;
    }

    @Override
    public double vehicleClimbSpeed() {
        return 0.22;
    }

    @Override
    public double vehicleGlideExitSpeed() {
        return 0.45;
    }

    @Override
    public double vehicleGlideDiveGain() {
        return 0.042;
    }

    @Override
    public double vehicleGlideDrag() {
        return 0.0045;
    }

    @Override
    public double vehicleFlyAcceleration() {
        return 0.13;
    }

    @Override
    public double vehicleFlyDeceleration() {
        return 0.1;
    }

    @Override
    public float vehicleFlyTurnSpeed() {
        return 7.0f;
    }

    @Override
    public float vehicleFlyRunTurnSpeed() {
        return 5.4f;
    }

    @Override
    public float vehicleGlideTurnSpeed() {
        return 5.8f;
    }

    @Override
    public float takeoffEnergyCost() {
        return 5f;
    }

    @Override
    public float flyEnergyCost() {
        return 0.045f;
    }

    @Override
    public float flyRunEnergyCost() {
        return 0.09f;
    }

    @Override
    public float hoverEnergyCost() {
        return 0.06f;
    }

    @Override
    public float climbEnergyCost() {
        return 0.1f;
    }

    @Override
    public float glideEnergyCost() {
        return 0f;
    }

    @Override
    public double wingSpan() {
        return 1.15 * this.getScale();
    }

    @Override
    public @Nullable SoundEvent wingFlapSound() {
        return SoundEvents.ENDER_DRAGON_FLAP;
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
        return OWEntityRegistry.VULTURE.get().create(serverLevel);
    }

    @Override
    public boolean isFood(ItemStack itemStack) {
        return itemStack.is(OWTags.Items.VULTURE_FOOD);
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
        return VOICE_PITCH + (this.random.nextFloat() - 0.5f) * 0.1f;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 320;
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
                soundtype.getVolume() * 0.1F, soundtype.getPitch() * pitchMod, false);
    }

    public void onLeftFootDown() {
        playStepSoundFromAnimation(1.15f);
    }

    public void onRightFootDown() {
        playStepSoundFromAnimation(1.25f);
    }

    // ==================================================
    //             CORPS DU FONCTIONNEMENT
    // ==================================================

    @Override
    public void tick() {
        tickThroughPilot();

        // ------------ FONCTIONNEMENT GLOBAL ------------

        boolean finisher = this.getComboAttack() == 3;
        createCombo(finisher ? Vulture.FINISHER_TIME_MAX : Vulture.COMBO_TIME_MAX,
                finisher ? Vulture.FINISHER_TIME_TO_HIT : Vulture.COMBO_TIME_TO_HIT,
                finisher ? SoundEvents.PLAYER_ATTACK_CRIT : SoundEvents.PLAYER_ATTACK_SWEEP,
                Vulture.COMBO_WIDTH, Vulture.COMBO_HEIGHT, Vulture.COMBO_REACH, finisher,
                finisher ? Vulture.FINISHER_KNOCKBACK : Vulture.COMBO_KNOCKBACK);
        setTamingPercentage(this.foodGiven, this.foodWanted);

        if (this.level().isClientSide()) setupAnimationState();
        if (this.isInResurrection()) this.setSleeping(true);

        // ------------ FONCTIONNEMENT PROPRE ------------

        if (this.level().isClientSide()) {
            tickAnimationBlends();
            tickGustVisuals();
            if (isLocallyPiloted()) OWClientHooks.tickRemotePilot(this);
            return;
        }

        if (carryCooldown > 0) carryCooldown--;
        if (napCooldown > 0) napCooldown--;
        int cooldown = this.entityData.get(GUST_COOLDOWN);
        if (cooldown > 0) this.entityData.set(GUST_COOLDOWN, cooldown - 1);

        tickPerchFlight();
        tickCarrierRestore();
        tickRemoteLaunch();
        tickRemoteLink();
        tickItemPickup();
        tickGust();
    }

    private void tickThroughPilot() {
        Player pilot = this.getControllingPassenger() instanceof Player player ? player : null;
        if (pilot == null) {
            super.tick();
            return;
        }

        float zza = pilot.zza;
        float xxa = pilot.xxa;
        float yaw = pilot.getYRot();
        float pitch = pilot.getXRot();
        float fall = pilot.fallDistance;
        pilot.zza = pilotForward;
        pilot.xxa = pilotStrafe;
        pilot.setYRot(pilotYaw);
        pilot.setXRot(pilotPitch);
        try {
            super.tick();
        } finally {
            pilot.zza = zza;
            pilot.xxa = xxa;
            pilot.setYRot(yaw);
            pilot.setXRot(pitch);
            pilot.fallDistance = fall;
        }
    }

    @Override
    public void applyComboModification(int timeToHit) {
        super.applyComboModification(timeToHit);
        if (attackTimer != timeToHit || !(this.level() instanceof ServerLevel level)) return;

        Vec3 forward = Vec3.directionFromRotation(0f, this.getYRot());
        double reach = 0.75 * this.getScale();
        double x = this.getX() + forward.x * reach;
        double y = this.getY() + this.getBbHeight() * 0.55;
        double z = this.getZ() + forward.z * reach;

        boolean finisher = this.getComboAttack() == 3;
        level.sendParticles(OWSkinFx.tint(this, ParticleTypes.CRIT), x, y, z, finisher ? 9 : 4, 0.2, 0.15, 0.2, finisher ? 0.3 : 0.15);
        if (finisher) level.sendParticles(ParticleTypes.SWEEP_ATTACK, x, y, z, 1, 0, 0, 0, 0);
        level.playSound(null, x, y, z, SoundEvents.PARROT_IMITATE_PHANTOM, SoundSource.NEUTRAL, 0.35f, finisher ? 0.7f : 0.95f + this.random.nextFloat() * 0.15f);
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target != null && (isSedatedFleeing() || isNapping() || isCarried() || isPiloted() || isPerchFlying())) return;
        if (!isTame()) setMad(!isBaby() && target != null && !this.isSitting());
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
        return source.getDirectEntity() instanceof LivingEntity;
    }

    @Override
    public void die(DamageSource damageSource) {
        if (!this.level().isClientSide() && isPiloted()) endRemoteFlight(RemotePilotPacket.END_VULTURE_DEAD);
        dropHeldItem(Vec3.ZERO);
        if (isCarried()) this.stopRiding();
        super.die(damageSource);
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!this.level().isClientSide()) {
            if (isPiloted()) endRemoteFlight(RemotePilotPacket.END_LINK_BROKEN);
            releaseLinkTicket();
        }
        super.remove(reason);
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        if (entity instanceof VultureEntity other && !other.isTame() && !this.isTame()) return true;
        return super.isAlliedTo(entity);
    }

    @Override
    protected double riddenBuoyancy() {
        if (!this.isInWater()) return super.riddenBuoyancy();
        boolean pushing = this.getControllingPassenger() instanceof Player && pilotForward > 0;
        if (pushing && this.horizontalCollision && hasRoomToClimbOut()) return WATER_EXIT_LIFT;
        return this.getFluidHeight(FluidTags.WATER) > this.getBbHeight() * WATER_FLOAT_FRACTION ? WATER_FLOAT_SPEED : 0.0;
    }

    private boolean hasRoomToClimbOut() {
        Vec3 forward = Vec3.directionFromRotation(0f, this.getYRot()).scale(0.4);
        return this.level().noCollision(this, this.getBoundingBox().move(forward.x, WATER_EXIT_CLEARANCE, forward.z));
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return false;
    }

    @Override
    public boolean isEffectiveAi() {
        return super.isEffectiveAi() && !isPiloted() && !isPerchFlying();
    }

    @Override
    public boolean canUsePortal(boolean allowPassengers) {
        return !isPiloted() && !isPerchFlying() && super.canUsePortal(allowPassengers);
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
        return napCooldown <= 0 && !isCarried() && !isPiloted() && !isPerchFlying();
    }

    // ==================================================
    //                  PERCHOIR D'ÉPAULE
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
        if (!getHeldItem().isEmpty() && !isPerchFlying() && !isPiloted() && this.hasTribePermission(player, OWTribePermission.CONTROL)) {
            player.setItemInHand(hand, takeHeldItem());
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.NEUTRAL, 0.3f, 1.2f);
            return InteractionResult.SUCCESS;
        }
        if (carryCooldown > 0 || isPerchFlying() || isPiloted()) return InteractionResult.PASS;
        if (!this.hasTribePermission(player, OWTribePermission.CONTROL)) return InteractionResult.PASS;
        if (!player.getPassengers().isEmpty()) return InteractionResult.PASS;

        if (isNapping() || isSleeping()) {
            setNap(false);
            setSleeping(false);
        }
        flyToShoulder(player, Vec3.ZERO);
        return InteractionResult.SUCCESS;
    }

    private void flyToShoulder(Player carrier, Vec3 velocity) {
        this.setSitting(false);
        beginPerchFlight(carrier, true, this.position(), shoulderPose(carrier, carrier.isCrouching() ? 1f : 0f, 1f).position(), velocity);
    }

    private void beginPerchFlight(Player carrier, boolean mounting, Vec3 from, Vec3 to, Vec3 velocity) {
        this.getNavigation().stop();
        super.setTarget(null);
        resetCombo(0);
        setRunning(false);
        this.setDeltaMovement(Vec3.ZERO);
        this.setFlightState(FLIGHT_GROUND);
        this.noPhysics = true;
        this.perchCarrierId = carrier.getId();
        this.perchFrom = from;
        this.perchTo = to;
        this.perchVelocity = velocity;
        this.perchFlightTotal = Mth.clamp((int) Math.ceil(from.distanceTo(to) / Vulture.PERCH_FLIGHT_SPEED),
                Vulture.PERCH_FLIGHT_MIN_TICKS, Vulture.PERCH_FLIGHT_MAX_TICKS);
        this.entityData.set(PERCH_MOUNTING, mounting);
        this.entityData.set(PERCH_FLIGHT, perchFlightTotal);
        this.carryCooldown = CARRY_TOGGLE_COOLDOWN + perchFlightTotal;
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.NEUTRAL, 0.7f,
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
        if (mounting) perchTo = shoulderPose(carrier, carrier.isCrouching() ? 1f : 0f, 1f).position();

        Vec3 before = this.position();
        this.setPos(perchFlightPoint(perchFrom, perchTo, perchVelocity, progress, perchFlightTotal, mounting));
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

    private static Vec3 perchFlightPoint(Vec3 from, Vec3 to, Vec3 velocity, float progress, int total, boolean mounting) {
        double distance = from.distanceTo(to);
        double lift = Math.min(Vulture.PERCH_FLIGHT_LIFT, 0.3 + distance * 0.12);
        Vec3 leave = from.add(velocity.scale(total / 3.0)).add(0, mounting ? lift : lift * 0.35, 0);
        Vec3 arrive = to.add(0, mounting ? lift * 0.9 : lift * 1.2, 0);
        double t = mounting ? progress * progress * (3 - 2 * progress) : 1 - (1 - progress) * (1 - progress);
        if (velocity.lengthSqr() > TARGET_MIN_DISTANCE) t = 1 - Math.pow(1 - progress, 1.6);
        double u = 1 - t;
        return from.scale(u * u * u).add(leave.scale(3 * u * u * t)).add(arrive.scale(3 * u * t * t)).add(to.scale(t * t * t));
    }

    private void stopPerchFlight() {
        this.entityData.set(PERCH_FLIGHT, 0);
        this.noPhysics = false;
        this.perchFrom = null;
        this.perchTo = null;
        this.perchVelocity = Vec3.ZERO;
        this.perchCarrierId = -1;
        this.setDeltaMovement(Vec3.ZERO);
    }

    private void settleOnShoulder(Player carrier) {
        syncPassengersToCarrier(carrier);
        shakeOffHunters();
        deliverHeldItem(carrier);
        this.pendingCarrier = null;
        this.level().playSound(null, carrier.getX(), carrier.getY(), carrier.getZ(), SoundEvents.ARMOR_EQUIP_LEATHER.value(),
                SoundSource.NEUTRAL, 0.8f, 1.1f + this.random.nextFloat() * 0.15f);
        if (this.level() instanceof ServerLevel server) {
            Vec3 at = this.position();
            server.sendParticles(OWSkinFx.tint(this, ParticleTypes.POOF), at.x, at.y + 0.1, at.z, 3, 0.15, 0.05, 0.15, 0.01);
        }
    }

    private void tickCarrierRestore() {
        if (pendingCarrier == null || isCarried() || isPiloted() || isPerchFlying()) return;
        Player carrier = this.level().getPlayerByUUID(pendingCarrier);
        if (carrier == null || carrier.isRemoved() || !carrier.isAlive()) return;
        if (this.distanceTo(carrier) > CARRIER_RESTORE_RANGE || !carrier.getPassengers().isEmpty()) return;

        pendingCarrier = null;
        this.setSitting(false);
        if (this.startRiding(carrier, true)) {
            syncPassengersToCarrier(carrier);
            shakeOffHunters();
            deliverHeldItem(carrier);
        }
    }

    @Override
    public void dismountFromCarrier() {
        Player carrier = getCarrier();
        Vec3 start = carrier == null ? this.position() : shoulderPose(carrier, this.crouchAmount, 1f).position();
        this.stopRiding();
        napCooldown = NAP_COOLDOWN_AFTER_DISMOUNT;
        if (carrier == null) return;
        syncPassengersToCarrier(carrier);
        this.setPos(start);
        beginPerchFlight(carrier, false, start, landingSpotBeside(carrier), Vec3.ZERO);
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
        Vector3f offset = torso.transform(new Vector3f((float) SHOULDER_SIDE * scale,
                (float) ChameleonEntity.BACK_DROP * scale,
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
    //                 VOL DU VAUTOUR
    // ==================================================

    public int getPilotId() {
        return this.entityData.get(PILOT_ID);
    }

    public void setClientPilot(int pilotId) {
        this.entityData.set(PILOT_ID, pilotId);
    }

    public boolean isPiloted() {
        return getPilotId() >= 0;
    }

    public boolean isLocallyPiloted() {
        return this.level().isClientSide() && this.getControllingPassenger() instanceof Player;
    }

    @Override
    public @Nullable LivingEntity getControllingPassenger() {
        if (!isPiloted() || this.hasEffect(OWEffects.FEAR_EFFECT.getDelegate())) return null;
        if (!(this.level().getEntity(getPilotId()) instanceof Player pilot)) return null;
        if (this.level().isClientSide() && !pilot.isLocalPlayer()) return null;
        return pilot;
    }

    @Override
    public boolean isFlownBy(Player player) {
        return isPiloted() && getPilotId() == player.getId();
    }

    @Override
    protected boolean staysAboveWater() {
        return isPiloted() && canFlyNow();
    }

    @Override
    public float maxUpStep() {
        return isPiloted() ? 1.0f : super.maxUpStep();
    }

    @Override
    public float getViewYRot(float partialTicks) {
        return isLocallyPiloted() ? pilotYaw : super.getViewYRot(partialTicks);
    }

    @Override
    public float getViewXRot(float partialTicks) {
        return isLocallyPiloted() ? pilotPitch : super.getViewXRot(partialTicks);
    }

    public void setPilotInput(float forward, float strafe, float yaw, float pitch) {
        this.pilotForward = forward;
        this.pilotStrafe = strafe;
        this.pilotYaw = yaw;
        this.pilotPitch = pitch;
        this.inputAge = 0;
    }

    public void setPilotLook(float yaw, float pitch) {
        this.pilotYaw = yaw;
        this.pilotPitch = pitch;
    }

    public float getPilotForward() {
        return pilotForward;
    }

    public float getPilotStrafe() {
        return pilotStrafe;
    }

    public float getPilotYaw() {
        return pilotYaw;
    }

    public float getPilotPitch() {
        return pilotPitch;
    }

    public double getLinkRange() {
        return linkRange;
    }

    public void setLinkRange(double range) {
        this.linkRange = range;
    }

    public double linkReach() {
        return OWPistePassives.has(this, OWPistePassives.FAR_LINK) ? Vulture.FAR_LINK_RANGE : Vulture.LINK_RANGE;
    }

    public boolean isLaunching() {
        return this.entityData.get(LAUNCHING);
    }

    private boolean canLaunchFrom(ServerPlayer player) {
        if (isPiloted() || getCarrier() != player || !this.isAlive() || !player.isAlive()) return false;
        return !player.isPassenger() && !player.isSleeping() && !player.isFallFlying() && !this.isKnockedOut() && !this.isBaby();
    }

    public void startRemoteLaunch(ServerPlayer player) {
        if (this.level().isClientSide() || launchTicks > 0 || !canLaunchFrom(player)) return;
        if (this.getVitalEnergy() > this.getVitalEnergyCapacity() - takeoffEnergy()) {
            this.canShowVitalEnergyLack = true;
            OWUtils.showMessage(player, Component.translatable("tooltip.entityIsTired", this.getType().getDescription()), 0xd2c7e8, false);
            return;
        }
        if (launchPoint(player) == null) {
            OWUtils.showMessage(player, Component.translatable("tooltip.vultureNoRoom"), 0xd2c7e8, false);
            return;
        }
        launchTicks = Vulture.LAUNCH_WINDUP_TICKS;
        this.entityData.set(LAUNCHING, true);
        this.level().playSound(null, player.getX(), player.getY() + 1, player.getZ(), SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.PLAYERS, 0.7f, 0.85f);
    }

    private void tickRemoteLaunch() {
        if (launchTicks <= 0) return;
        ServerPlayer carrier = getCarrier() instanceof ServerPlayer player ? player : null;
        if (carrier != null && --launchTicks > 0) return;
        launchTicks = 0;
        this.entityData.set(LAUNCHING, false);
        if (carrier != null) beginRemoteFlight(carrier);
    }

    private void beginRemoteFlight(ServerPlayer player) {
        if (!canLaunchFrom(player)) return;
        Vec3 launch = launchPoint(player);
        if (launch == null) {
            OWUtils.showMessage(player, Component.translatable("tooltip.vultureNoRoom"), 0xd2c7e8, false);
            return;
        }

        this.stopRiding();
        syncPassengersToCarrier(player);
        this.noPhysics = false;
        this.moveTo(launch.x, launch.y, launch.z, player.getYRot(), 0f);
        this.yBodyRot = player.getYRot();
        this.setYHeadRot(player.getYRot());
        this.setOnGround(false);
        this.setSitting(false);
        this.getNavigation().stop();
        super.setTarget(null);
        resetCombo(0);

        this.returnArmed = false;
        this.pilotUuid = player.getUUID();
        this.lastPilotStep = Vec3.ZERO;
        this.linkRange = OWRemotePilots.linkRange(this, viewDistanceOf(player));
        this.entityData.set(PILOT_ID, player.getId());
        setPilotInput(0f, 0f, player.getYRot(), player.getXRot());
        OWRemotePilots.begin(player, this);
        this.setVitalEnergy(Math.min(this.getVitalEnergyCapacity(), this.getVitalEnergy() + takeoffEnergy()));
        beginServerTakeoff(player);
        updateLinkTicket(player);

        OWNetworkHandler.sendToClient(RemotePilotPacket.start(this, (float) linkRange), player);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PARROT_IMITATE_PHANTOM, SoundSource.NEUTRAL, 0.8f, 0.75f);
    }

    private @Nullable Vec3 launchPoint(Player player) {
        Vec3 shoulder = shoulderPose(player, player.isCrouching() ? 1f : 0f, 1f).position();
        Vec3 ahead = Vec3.directionFromRotation(0f, player.getYRot()).scale(0.5);
        for (double lift : LAUNCH_LIFTS) {
            Vec3[] spots = {shoulder.add(0, lift, 0), shoulder.add(ahead.x, lift, ahead.z), player.position().add(0, player.getBbHeight() + lift - 0.1, 0)};
            for (Vec3 spot : spots) {
                if (this.level().noCollision(this, this.getDimensions(this.getPose()).makeBoundingBox(spot))) return spot;
            }
        }
        return null;
    }

    private static int viewDistanceOf(ServerPlayer player) {
        return Mth.clamp(player.requestedViewDistance(), 2, player.server.getPlayerList().getViewDistance());
    }

    private void updateLinkTicket(ServerPlayer player) {
        if (!(this.level() instanceof ServerLevel server)) return;
        ChunkPos chunk = this.chunkPosition();
        int radius = Math.min(viewDistanceOf(player) + 1, Vulture.LINK_TICKET_MAX);
        if (chunk.equals(linkChunk) && radius == linkRadius) return;
        ChunkPos previous = linkChunk;
        int previousRadius = linkRadius;
        server.getChunkSource().addRegionTicket(LINK_TICKET, chunk, radius, this.getId());
        linkChunk = chunk;
        linkRadius = radius;
        if (previous != null) server.getChunkSource().removeRegionTicket(LINK_TICKET, previous, previousRadius, this.getId());
    }

    private static void refreshView(ServerPlayer player) {
        player.serverLevel().getChunkSource().move(player);
    }

    private void releaseLinkTicket() {
        if (linkChunk == null || !(this.level() instanceof ServerLevel server)) return;
        server.getChunkSource().removeRegionTicket(LINK_TICKET, linkChunk, linkRadius, this.getId());
        linkChunk = null;
    }

    public void acceptPilotMove(ServerPlayer player, Vec3 position, float yaw, float headYaw, float pitch, boolean onGround,
                                float forward, float strafe, float lookYaw, float lookPitch) {
        if (!isFlownBy(player) || !this.isAlive()) return;
        setPilotInput(Mth.clamp(forward, -1f, 1f), Mth.clamp(strafe, -1f, 1f), lookYaw, Mth.clamp(lookPitch, -90f, 90f));

        if (!isAcceptableMove(position)) {
            OWNetworkHandler.sendToClient(RemotePilotPacket.correction(this), player);
            return;
        }
        this.lastPilotStep = position.subtract(this.position());
        this.absMoveTo(position.x, position.y, position.z, yaw, Mth.clamp(pitch, -90f, 90f));
        this.yBodyRot = yaw;
        this.setYHeadRot(headYaw);
        this.setOnGround(onGround);
        this.resetFallDistance();
    }

    private boolean isAcceptableMove(Vec3 position) {
        if (!Double.isFinite(position.x) || !Double.isFinite(position.y) || !Double.isFinite(position.z)) return false;
        Vec3 step = position.subtract(this.position());
        if (step.lengthSqr() > Vulture.MOVE_MAX_STEP * Vulture.MOVE_MAX_STEP) return false;
        if (!this.level().hasChunkAt(BlockPos.containing(position))) return false;
        AABB here = this.getBoundingBox().deflate(SERVER_COLLISION_SLACK);
        return this.level().noBlockCollision(this, here.move(step)) || !this.level().noBlockCollision(this, here);
    }

    private static final double FAR_FLIGHT_DISTANCE = 100.0;

    private void tickRemoteLink() {
        if (!isPiloted()) {
            if (linkChunk != null) releaseLinkTicket();
            return;
        }
        if (!(this.level().getEntity(getPilotId()) instanceof ServerPlayer pilot) || pilot.isRemoved() || pilot.hasDisconnected()) {
            endRemoteFlight(RemotePilotPacket.END_LINK_BROKEN);
            return;
        }
        if (!pilot.isAlive()) {
            endRemoteFlight(RemotePilotPacket.END_BODY_DEAD);
            return;
        }
        if (this.isKnockedOut() || this.isSleeping() || this.hasEffect(OWEffects.FEAR_EFFECT.getDelegate()) || pilot.isPassenger()) {
            endRemoteFlight(RemotePilotPacket.END_LINK_BROKEN);
            return;
        }

        if (++inputAge > Vulture.INPUT_TIMEOUT_TICKS) {
            pilotForward = 0f;
            pilotStrafe = 0f;
        }

        double range = OWRemotePilots.linkRange(this, viewDistanceOf(pilot));
        double distance = this.distanceTo(pilot);
        if (distance > range + 1.0) {
            endRemoteFlight(RemotePilotPacket.END_LINK_BROKEN);
            return;
        }
        if (distance >= FAR_FLIGHT_DISTANCE) OWAdvancementAwards.grant(pilot, OWAdvancements.BIRDS_EYE_VIEW);
        updateLinkTicket(pilot);
        if (this.tickCount % Vulture.LINK_TRACK_INTERVAL == 0) refreshView(pilot);

        Vec3 shoulder = shoulderPose(pilot, pilot.isCrouching() ? 1f : 0f, 1f).position();
        double toShoulder = this.position().distanceTo(shoulder);
        if (toShoulder > Vulture.RETURN_ARM_DISTANCE) returnArmed = true;
        if (returnArmed && toShoulder < Vulture.RETURN_DISTANCE && pilot.getPassengers().isEmpty()) {
            endRemoteFlight(RemotePilotPacket.END_RETURN);
        }
    }

    public void endRemoteFlight(int reason) {
        if (this.level().isClientSide() || !isPiloted()) return;
        ServerPlayer pilot = this.level().getEntity(getPilotId()) instanceof ServerPlayer player ? player : null;
        Vec3 velocity = Vec3.directionFromRotation(0f, this.getYRot()).scale(isAirborneFlight() ? 0.18 : 0.0);

        this.entityData.set(PILOT_ID, -1);
        if (pilotUuid != null) OWRemotePilots.end(pilotUuid, this);
        pilotUuid = null;
        releaseLinkTicket();
        pilotForward = 0f;
        pilotStrafe = 0f;
        gustTicks = 0;
        setRunning(false);
        resetCombo(0);

        if (pilot != null && !pilot.hasDisconnected()) {
            OWNetworkHandler.sendToClient(RemotePilotPacket.end(this, reason), pilot);
            refreshView(pilot);
        }
        boolean recalled = reason == RemotePilotPacket.END_RECALL && pilot != null && pilot.getPassengers().isEmpty()
                && this.distanceTo(pilot) <= Vulture.RECALL_FLIGHT_RANGE;
        if (recalled || (reason == RemotePilotPacket.END_RETURN && pilot != null)) {
            flyToShoulder(pilot, velocity);
            return;
        }
        if (reason == RemotePilotPacket.END_VULTURE_DEAD) return;

        this.getNavigation().stop();
        super.setTarget(null);
        this.setSitting(true);
        if (reason == RemotePilotPacket.END_RECALL) return;
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PARROT_HURT, SoundSource.NEUTRAL, 0.9f, 0.6f);
    }

    public void cutRemoteFlight(ServerPlayer player) {
        if (isFlownBy(player)) endRemoteFlight(RemotePilotPacket.END_RECALL);
    }

    @Override
    public boolean isDriven() {
        return super.isDriven() || this.isPiloted();
    }

    public void recallAfterLogout(ServerPlayer player) {
        if (!isPiloted() || getPilotId() != player.getId()) return;
        endRemoteFlight(RemotePilotPacket.END_LINK_BROKEN);
        this.setFlightState(FLIGHT_GROUND);
        this.moveTo(player.getX(), player.getY(), player.getZ(), player.getYRot(), 0f);
        this.pendingCarrier = player.getUUID();
    }

    // ==================================================
    //              OBJET DANS LES PATTES
    // ==================================================

    public ItemStack getHeldItem() {
        return this.entityData.get(HELD_ITEM);
    }

    private void setHeldItem(ItemStack stack) {
        this.entityData.set(HELD_ITEM, stack);
    }

    private ItemStack takeHeldItem() {
        ItemStack held = getHeldItem().copy();
        setHeldItem(ItemStack.EMPTY);
        return held;
    }

    private void tickItemPickup() {
        if (!isPiloted() || !this.isAlive() || !getHeldItem().isEmpty()) return;
        AABB reach = this.getBoundingBox().inflate(Vulture.PICKUP_REACH, 0, Vulture.PICKUP_REACH)
                .expandTowards(0, -Vulture.PICKUP_REACH_BELOW, 0).expandTowards(lastPilotStep.scale(-1));
        for (ItemEntity item : this.level().getEntitiesOfClass(ItemEntity.class, reach)) {
            if (!item.isAlive() || item.hasPickUpDelay() || item.getItem().isEmpty()) continue;
            ItemStack stack = item.getItem().copy();
            setHeldItem(stack);
            this.take(item, stack.getCount());
            item.discard();
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.NEUTRAL, 0.35f, 0.9f + this.random.nextFloat() * 0.3f);
            return;
        }
    }

    private void deliverHeldItem(Player carrier) {
        ItemStack held = takeHeldItem();
        if (held.isEmpty()) return;
        carrier.getInventory().placeItemBackInInventory(held);
        this.level().playSound(null, carrier.getX(), carrier.getY(), carrier.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.3f, 1.3f);
    }

    public void releaseHeldItem(ServerPlayer player) {
        if (isFlownBy(player)) dropHeldItem(lastPilotStep.scale(Vulture.DROP_MOMENTUM));
    }

    private void dropHeldItem(Vec3 momentum) {
        if (this.level().isClientSide() || getHeldItem().isEmpty()) return;
        ItemEntity dropped = new ItemEntity(this.level(), this.getX(), this.getY(), this.getZ(), takeHeldItem(), momentum.x, momentum.y, momentum.z);
        dropped.setPickUpDelay(Vulture.DROP_PICKUP_DELAY);
        this.level().addFreshEntity(dropped);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.BUNDLE_DROP_CONTENTS, SoundSource.NEUTRAL, 0.6f, 1.1f);
    }

    // ==================================================
    //              BOURRASQUE (SECONDAIRE)
    // ==================================================

    public int getGustCooldownTicks() {
        return this.entityData.get(GUST_COOLDOWN);
    }

    public boolean canUseGust() {
        return getGustCooldownTicks() <= 0 && this.isAirborneFlight() && !this.isCombo() && !this.isAttackLocked();
    }

    public void useGust() {
        if (this.level().isClientSide() || !isPiloted() || gustTicks > 0 || !canUseGust()) return;
        if (this.getVitalEnergy() > this.getVitalEnergyCapacity() - Vulture.GUST_ENERGY) {
            this.canShowVitalEnergyLack = true;
            return;
        }
        this.setVitalEnergy(this.getVitalEnergy() + Vulture.GUST_ENERGY);
        this.entityData.set(GUST_COUNT, this.entityData.get(GUST_COUNT) + 1);
        this.entityData.set(GUST_COOLDOWN, Vulture.GUST_COOLDOWN_TICKS);
        gustTicks = 1;
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.NEUTRAL, 0.8f, 0.75f * WING_FLAP_PITCH);
    }

    private void tickGust() {
        if (gustTicks <= 0) return;
        if (gustTicks == Vulture.GUST_IMPACT_TICK && this.level() instanceof ServerLevel server) blowGust(server);
        if (++gustTicks > Vulture.GUST_TICKS) gustTicks = 0;
    }

    private Vec3 gustDirection() {
        Vec3 look = isPiloted() ? Vec3.directionFromRotation(pilotPitch, pilotYaw) : Vec3.directionFromRotation(this.getXRot(), this.yBodyRot);
        Vec3 body = Vec3.directionFromRotation(0f, this.yBodyRot);
        double ahead = look.x * body.x + look.z * body.z;
        if (ahead >= 0.2) return look;
        return body.add(0, look.y * 0.5, 0).normalize();
    }

    private void blowGust(ServerLevel server) {
        Vec3 origin = this.position().add(0, this.getBbHeight() * 0.5, 0);
        Vec3 direction = gustDirection();
        double range = Vulture.GUST_RANGE * this.getScale();

        for (LivingEntity target : server.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(range))) {
            if (!isGustTarget(target)) continue;
            Vec3 toTarget = target.getBoundingBox().getCenter().subtract(origin);
            double distance = toTarget.length();
            if (distance > range + target.getBbWidth() * 0.5) continue;
            Vec3 away = distance < 0.2 ? direction : toTarget.scale(1.0 / distance);
            if (distance > 1.2 && away.dot(direction) < Vulture.GUST_CONE_COS) continue;
            if (!this.hasLineOfSight(target)) continue;

            double force = Mth.lerp(Mth.clamp(distance / range, 0.0, 1.0), Vulture.GUST_PUSH_NEAR, Vulture.GUST_PUSH_FAR);
            Vec3 push = away.add(direction).normalize().scale(force);
            OWUtils.addVelocityResisted(this, target, push.x, Math.max(push.y * 0.4, 0) + Vulture.GUST_LIFT, push.z);
            target.hurtMarked = true;
            server.sendParticles(OWSkinFx.tint(this, ParticleTypes.CLOUD), target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ(), 4, 0.2, 0.2, 0.2, 0.04);
        }

        Vec3 side = new Vec3(-direction.z, 0, direction.x);
        side = side.lengthSqr() < TARGET_MIN_DISTANCE ? new Vec3(1, 0, 0) : side.normalize();
        Vec3 up = side.cross(direction).normalize();
        for (int ring = 1; ring <= 4; ring++) {
            double reach = range * ring / 4.5;
            double spread = 0.35 + reach * 0.42;
            for (int i = 0; i < 5 + ring * 2; i++) {
                double angle = this.random.nextDouble() * Math.PI * 2.0;
                double radius = Math.sqrt(this.random.nextDouble()) * spread;
                Vec3 at = origin.add(direction.scale(reach * (0.7 + this.random.nextDouble() * 0.5)))
                        .add(side.scale(Math.cos(angle) * radius)).add(up.scale(Math.sin(angle) * radius * 0.6));
                Vec3 drift = direction.scale(0.35 + this.random.nextDouble() * 0.25);
                server.sendParticles(OWParticles.WIND_TRAIL.get(), at.x, at.y, at.z, 0, drift.x, drift.y, drift.z, 1.0);
            }
        }
        Vec3 puff = origin.add(direction.scale(1.1));
        server.sendParticles(OWSkinFx.tint(this, ParticleTypes.CLOUD), puff.x, puff.y, puff.z, 7, 0.4, 0.25, 0.4, 0.06);
        server.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.BREEZE_SHOOT, SoundSource.NEUTRAL, 0.9f, 1.15f + this.random.nextFloat() * 0.1f);
        server.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ENDER_DRAGON_FLAP, SoundSource.NEUTRAL, 0.5f, 1.3f);
    }

    private boolean isGustTarget(LivingEntity target) {
        if (target == this || !target.isAlive() || target.isSpectator() || target instanceof ArmorStand) return false;
        if (this.isAlliedTo(target) || this.isTameGrabAlly(target)) return false;
        if (target == this.getOwner() || target.getId() == getPilotId()) return false;
        return !(target instanceof TamableAnimal pet && pet.getOwnerUUID() != null && pet.getOwnerUUID().equals(this.getOwnerUUID()));
    }

    private void tickGustVisuals() {
        int count = this.entityData.get(GUST_COUNT);
        if (count != seenGustCount) {
            if (this.tickCount > 5) gustStartTick = this.tickCount;
            seenGustCount = count;
        }
        if (isLocallyPiloted() && this.tickCount - gustStartTick == Vulture.GUST_IMPACT_TICK) {
            Vec3 recoil = gustDirection().scale(-Vulture.GUST_RECOIL);
            addFlightImpulse(recoil.x, Math.max(recoil.y, 0) + Vulture.GUST_RECOIL_LIFT, recoil.z);
        }
    }

    public float gustSeconds(float partialTick) {
        int age = this.tickCount - gustStartTick;
        return age > Vulture.GUST_TICKS + 2 ? -1f : (age + partialTick) / 20f;
    }

    private static final int SPAWN_SKY_MIN_LIFT = 16;
    private static final int SPAWN_SKY_MAX_LIFT = 32;
    private static final int SPAWN_SKY_AIR_TICKS = 600;

    private void liftIntoSky(ServerLevelAccessor level) {
        int lift = SPAWN_SKY_MIN_LIFT + this.random.nextInt(SPAWN_SKY_MAX_LIFT - SPAWN_SKY_MIN_LIFT + 1);
        for (int y = lift; y >= SPAWN_SKY_MIN_LIFT / 2; y--) {
            net.minecraft.world.phys.AABB box = this.getBoundingBox().move(0, y, 0);
            if (this.getY() + y >= level.getMaxBuildHeight() - 2) continue;
            if (!level.noCollision(this, box) || level.containsAnyLiquid(box)) continue;
            this.moveTo(this.getX(), this.getY() + y, this.getZ(), this.getYRot(), 0f);
            this.beginSpawnFlight(SPAWN_SKY_AIR_TICKS);
            return;
        }
    }

    public static boolean checkVultureSpawnRules(EntityType<? extends net.minecraft.world.entity.animal.Animal> type, net.minecraft.world.level.LevelAccessor level, MobSpawnType spawnType, net.minecraft.core.BlockPos pos, net.minecraft.util.RandomSource random) {
        return net.tiew.operationWild.entity.OWSpawnConditions.openGround(level, pos) && level.canSeeSky(pos);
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

            this.setVariant(chooseVultureVariant());
            this.setInitialVariant(this.getVariant());
        }
        if (mobSpawnType == MobSpawnType.NATURAL || mobSpawnType == MobSpawnType.CHUNK_GENERATION) liftIntoSky(levelAccessor);
        this.foodWanted = FOOD_WANTED_MIN + this.random.nextInt(FOOD_WANTED_MAX - FOOD_WANTED_MIN + 1);
        return data;
    }

    private VultureVariant chooseVultureVariant() {
        int roll = this.random.nextInt(100);
        if (roll < CINEREOUS_VARIANT_CHANCE) return VultureVariant.CINEREOUS;
        return roll < CINEREOUS_VARIANT_CHANCE + GRIFFON_VARIANT_CHANCE ? VultureVariant.GRIFFON : VultureVariant.DEFAULT;
    }

    // ==================================================
    //                    ANIMATIONS
    // ==================================================

    private void setupAnimationState() {
        createIdleAnimation(true);
        createSitAnimation(true);

        handleIdleGestures();
        setupComboAnimations();
    }

    private void handleIdleGestures() {
        if (idleGestureTicks > 0 && --idleGestureTicks <= 0) stopIdleGestures();

        boolean mad = this.isMad();
        if (mad && !wasMad && canPlayIdleGesture()) playGesture(threatAnimationState);
        wasMad = mad;

        if (!canPlayIdleGesture()) {
            if (idleGestureTicks > 0) {
                idleGestureTicks = 0;
                stopIdleGestures();
            }
            return;
        }
        if (idleGestureTicks > 0 || --idleGestureCooldown > 0) return;
        idleGestureCooldown = IDLE_GESTURE_MIN_DELAY + this.random.nextInt(IDLE_GESTURE_MAX_DELAY - IDLE_GESTURE_MIN_DELAY);
        playGesture(this.random.nextInt(4) == 0 ? threatAnimationState : eatAnimationState);
    }

    private void playGesture(AnimationState state) {
        stopIdleGestures();
        state.start(this.tickCount);
        idleGestureTicks = GESTURE_TICKS;
    }

    private void stopIdleGestures() {
        this.eatAnimationState.stop();
        this.threatAnimationState.stop();
    }

    public boolean canPlayIdleGesture() {
        return !this.isNapping() && !this.isSitting() && !this.isMoving() && !this.isCarried() && !this.isPiloted()
                && !this.isInWater() && !this.isCombo() && !isKnockedOut() && !isAirborneFlight();
    }

    private void setupComboAnimations() {
        setupComboAnimation(1, attack1Combo, attack1ComboTimer, (int) (19 / comboSpeedMultiplier));
        setupComboAnimation(2, attack2Combo, attack2ComboTimer, (int) (19 / comboSpeedMultiplier));
        setupComboAnimation(3, attack3Combo, attack3ComboTimer, (int) (25 / comboSpeedMultiplier));
    }

    private void setupComboAnimation(int comboNumber, AnimationState animationState, int timer, int maxTimer) {
        timer = tickComboAnimation(comboNumber, animationState, timer, maxTimer, this.isCombo(comboNumber));

        switch (comboNumber) {
            case 1: attack1ComboTimer = timer; break;
            case 2: attack2ComboTimer = timer; break;
            case 3: attack3ComboTimer = timer; break;
        }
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

        diveBlendO = diveBlend;
        boolean diving = getFlightState() == FLIGHT_GLIDE && this.getY() - this.yo < -0.25;
        diveBlend = approach(diveBlend, diving ? 1f : 0f, DIVE_BLEND_RATE);

        launchBlendO = launchBlend;
        launchBlend = this.isCarried() && this.isLaunching() ? Math.min(launchBlend + LAUNCH_BLEND_RATE, 1f) : Math.max(launchBlend - LAUNCH_FADE_RATE, 0f);

        Player carrier = getCarrier();
        double drop = carrier == null ? 0 : Math.abs(carrier.getY() - carrier.yo) - BALANCE_DEAD_ZONE;
        perchBalanceO = perchBalance;
        perchBalance += ((float) Mth.clamp(drop * BALANCE_FALL_GAIN, 0.0, 1.0) - perchBalance) * 0.2f;
    }

    private static float approach(float value, float target, float step) {
        return value < target ? Math.min(value + step, target) : Math.max(value - step, target);
    }

    public float runBlend(float partialTick) { return Mth.lerp(partialTick, runBlendO, runBlend); }

    public float sitBlend(float partialTick) { return Mth.lerp(partialTick, sitBlendO, sitBlend); }

    public float restBlend(float partialTick) { return Mth.lerp(partialTick, restBlendO, restBlend); }

    public float perchBlend(float partialTick) { return Mth.lerp(partialTick, perchBlendO, perchBlend); }

    public float perchBalance(float partialTick) { return Mth.lerp(partialTick, perchBalanceO, perchBalance); }

    public float launchBlend(float partialTick) { return Mth.lerp(partialTick, launchBlendO, launchBlend); }

    public float diveBlend(float partialTick) { return Mth.lerp(partialTick, diveBlendO, diveBlend); }

    // ==================================================
    //                    ACCESSEURS
    // ==================================================

    @Override
    public void setVariant(OWEntity entity, int variant) {
        if (entity instanceof VultureEntity vulture) {
            vulture.setVariant(VultureVariant.byId(variant));
            vulture.setInitialVariant(VultureVariant.byId(variant));
        }
    }

    public VultureVariant getVariant() {
        return VultureVariant.byId(this.getTypeVariant() & 255);
    }

    public void setVariant(VultureVariant variant) {
        this.entityData.set(VARIANT, variant.getId() & 255);
    }

    public void setSkin(VultureVariant skin) {
        this.setVariant(skin);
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

    public VultureVariant getInitialVariant() {
        return VultureVariant.byId(this.entityData.get(DATA_INITIAL_VARIANT));
    }

    public void setInitialVariant(VultureVariant variant) {
        this.entityData.set(DATA_INITIAL_VARIANT, variant.getId());
    }

    public void setMad(boolean isMad) {
        if (isMad) if (this.getCurrentMode() == Mode.Passive) return;
        this.entityData.set(IS_MAD, isMad);
    }

    public boolean isMad() { return this.entityData.get(IS_MAD) || this.isTamingFury(); }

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
        if (carrierId != null) tag.putUUID("shoulderCarrier", carrierId);
        if (!getHeldItem().isEmpty()) tag.put("heldItem", getHeldItem().save(this.registryAccess()));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(DATA_INITIAL_VARIANT, tag.getInt("getInitialVariant"));
        this.entityData.set(VARIANT, tag.getInt("Variant"));
        this.foodGiven = tag.getInt("foodGiven");
        this.foodWanted = tag.getInt("foodWanted");
        if (tag.hasUUID("shoulderCarrier")) this.pendingCarrier = tag.getUUID("shoulderCarrier");
        setHeldItem(tag.contains("heldItem") ? ItemStack.parseOptional(this.registryAccess(), tag.getCompound("heldItem")) : ItemStack.EMPTY);
        if (this.getSkinIndex() != 0) { this.nbtRestoring = true; this.changeSkin(this.getSkinIndex(), false); this.nbtRestoring = false; }
    }

    @Override
    protected int getDefaultSkinIndex() { return DEFAULT_SKIN_INDEX; }

    private static final List<OWSedationImpact> SEDATION_IMPACTS = List.of(
            new OWSedationImpact(18, 1.2f, 0.4f, 0.4f)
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
        return 4;
    }

    class VultureMeleeAttackGoal extends MeleeAttackGoal {

        public VultureMeleeAttackGoal() {
            super(VultureEntity.this, 1.25, true);
        }

        @Override
        public boolean canUse() {
            if (VultureEntity.this.isSedatedFleeing() || VultureEntity.this.isCarried()) return false;
            return super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            if (VultureEntity.this.isSedatedFleeing() || VultureEntity.this.isCarried()) return false;
            return super.canContinueToUse();
        }

        @Override
        public void start() {
            super.start();
            VultureEntity.this.setMad(true);
            VultureEntity.this.setRunning(true);
        }

        @Override
        public void stop() {
            super.stop();
            VultureEntity.this.setMad(false);
            VultureEntity.this.setRunning(false);
        }

        @Override
        protected boolean canPerformAttack(LivingEntity entity) {
            double reach = Vulture.MELEE_REACH * VultureEntity.this.getScale() + entity.getBbWidth() * 0.5;
            return this.isTimeToAttack()
                    && this.mob.distanceToSqr(entity) <= reach * reach
                    && this.mob.getSensing().hasLineOfSight(entity);
        }

        @Override
        protected void checkAndPerformAttack(LivingEntity target) {
            if (this.mob.hasEffect(OWEffects.FRACTURE.getDelegate())) return;
            if (!this.canPerformAttack(target)) return;

            if (!VultureEntity.this.isCombo()) {
                VultureEntity.this.setCombo(true, 1);
            } else if (VultureEntity.this.isPauseCombo()) {
                VultureEntity.this.playerContinueCombo = true;
            }
        }
    }

    class VultureGroundStrollGoal extends RandomStrollGoal {

        public VultureGroundStrollGoal() {
            super(VultureEntity.this, 0.8D);
        }

        @Override
        public boolean canUse() {
            return !VultureEntity.this.isAirborneFlight() && !VultureEntity.this.isCarried() && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            return !VultureEntity.this.isAirborneFlight() && !VultureEntity.this.isCarried() && super.canContinueToUse();
        }
    }
}
