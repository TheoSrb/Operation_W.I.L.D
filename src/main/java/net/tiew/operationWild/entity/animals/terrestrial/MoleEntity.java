package net.tiew.operationWild.entity.animals.terrestrial;

import net.tiew.operationWild.advancements.OWAdvancementAwards;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.tags.BlockTags;
import net.tiew.operationWild.entity.attacks.OWPistePassives;
import net.minecraft.core.particles.BlockParticleOption;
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
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.core.OWTags;
import net.tiew.operationWild.core.OWUtils;
import net.tiew.operationWild.effect.OWEffects;
import net.tiew.operationWild.entity.IOWCarriedCompanion;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants.Mole;
import net.tiew.operationWild.entity.breakout.OWBreakLevel;
import net.tiew.operationWild.entity.config.IOWEntity;
import net.tiew.operationWild.entity.config.IOWTamable;
import net.tiew.operationWild.entity.config.OWEntityConfig;
import net.tiew.operationWild.entity.goals.NapGoal;
import net.tiew.operationWild.entity.goals.global.OWBreedGoal;
import net.tiew.operationWild.entity.goals.global.OWHurtByTargetGoal;
import net.tiew.operationWild.entity.goals.global.OWPanicGoal;
import net.tiew.operationWild.entity.goals.global.OWRandomLookAroundGoal;
import net.tiew.operationWild.entity.goals.mole.MoleBurrowTravelGoal;
import net.tiew.operationWild.entity.goals.mole.MoleEscapeBurrowGoal;
import net.tiew.operationWild.entity.goals.mole.MoleProspectGoal;
import net.tiew.operationWild.entity.misc.MoleFinds;
import net.tiew.operationWild.entity.misc.MoleHillEntity;
import net.tiew.operationWild.entity.misc.MoleToss;
import net.tiew.operationWild.entity.taming.OWSedationImpact;
import net.tiew.operationWild.entity.variants.MoleVariant;
import net.tiew.operationWild.sound.OWSounds;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.List;
import java.util.UUID;
import net.tiew.operationWild.entity.skin.OWSkinFx;

public class MoleEntity extends OWEntity implements IOWEntity, IOWTamable, IOWCarriedCompanion {

    // ==================================================
    //              CONSTANTES PRINCIPALES
    // ==================================================

    public static final double TAMING_EXPERIENCE = 20.0;
    public static final int MAX_SOMNOLENCE = 90;
    public static final int SOMNOLENCE_LOSS_INTERVAL = 3;
    public static final int ENTITY_COLOR = 0x5f626d;
    public static final int DEFAULT_SKIN_INDEX = 0;
    public static final int ULTIMATE_KILLS_REQUIRED = 5;

    public static final int BURROW_NONE = 0;
    public static final int BURROW_DIGGING = 1;
    public static final int BURROW_HIDDEN = 2;
    public static final int BURROW_EMERGING = 3;

    public static final int DIG_TICKS = 40;
    public static final int DIG_TICKS_FAST = 18;
    public static final int EMERGE_TICKS = 40;
    public static final float DIG_ANIM_SPEED = 2.5f * 20f / DIG_TICKS;
    public static final float DIG_ANIM_SPEED_FAST = 2.5f * 20f / DIG_TICKS_FAST;
    public static final int HELD_FIND_TICKS = 26;

    public static final int CLIMB_TICKS = 26;
    public static final int HOP_TICKS = 16;
    public static final float CARRIED_SCALE = 0.72f;
    public static final float CROUCH_PITCH_DEGREES = 10f;

    public static final int SNIFF_TICKS = 48;
    public static final float ESCAPE_HEALTH_RATIO = 0.6f;

    public static final int TOSS_NONE = 0;
    public static final int TOSS_CHARGING = 1;
    public static final int TOSS_FLIGHT = 2;
    public static final int TOSS_DRILL = 3;
    public static final int TOSS_LATCH = 4;
    public static final int TOSS_RETURN = 5;
    public static final int TOSS_DIVE = 6;
    public static final int TOSS_BURROW = 7;

    private static final int SEDATION_WAKE_TICKS = 47;
    private static final int SOMNOLENCE_LOSS_INTERVAL_ASLEEP = 30;
    public static final int FOOD_WANTED_MIN = 3;
    public static final int FOOD_WANTED_MAX = 5;
    private static final float MAX_VITAL_ENERGY = 200f;

    private static final double SHOULDER_SIDE_OFFSET = 0.36;
    private static final double SHOULDER_HEIGHT_OFFSET = 1.38;
    private static final double SHOULDER_FORWARD_OFFSET = -0.02;
    private static final double CROUCH_DROP = 0.3;
    private static final double CROUCH_FORWARD = 0.1;
    private static final float CROUCH_BLEND = 0.35f;

    private static final int CARRY_TOGGLE_COOLDOWN = 10;
    private static final double HUNTER_RELEASE_RANGE = 24.0;
    private static final int NAP_COOLDOWN_AFTER_DISMOUNT = 200;
    private static final int CARRIER_RESTORE_TIMEOUT = 600;
    private static final double CARRIER_RESTORE_RANGE = 8.0;
    private static final double HOP_DISTANCE = 1.4;

    private static final int SNIFF_SCAN_INTERVAL = 40;
    private static final int SNIFF_COOLDOWN = 600;
    private static final int SNIFF_RADIUS = 12;
    private static final int SNIFF_MEMORY = 6;

    private static final float PANIC_HEALTH_RATIO = 0.35f;
    private static final float WILD_FIND_CHANCE = 0.25f;
    private static final float WILD_HILL_CHANCE = 0.4f;
    private static final int HILL_CROWD_LIMIT = 4;
    private static final double HILL_CROWD_RADIUS = 8.0;

    private static final int PROSPECT_DAILY_CAP = 16;
    private static final float PROSPECT_BASE_CHANCE = 0.3f;
    private static final float PROSPECT_LEVEL_CHANCE = 0.006f;

    private static final int TOSS_CHARGE_TIMEOUT = 600;
    private static final float TOSS_SPIN_PER_TICK = 34f;

    private static final int IDLE_GESTURE_TICKS = 80;
    private static final int IDLE_GESTURE_MIN_DELAY = 400;
    private static final int IDLE_GESTURE_MAX_DELAY = 900;

    private static final EntityDataAccessor<Integer> DATA_INITIAL_VARIANT = SynchedEntityData.defineId(MoleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BURROW_PHASE = SynchedEntityData.defineId(MoleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BURROW_TIMER = SynchedEntityData.defineId(MoleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> BURROW_FAST = SynchedEntityData.defineId(MoleEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<ItemStack> HELD_FIND = SynchedEntityData.defineId(MoleEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<Integer> CLIMB_TIMER = SynchedEntityData.defineId(MoleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CLIMB_MOUNTING = SynchedEntityData.defineId(MoleEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> SNIFF_TIMER = SynchedEntityData.defineId(MoleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<BlockPos> SNIFF_TARGET = SynchedEntityData.defineId(MoleEntity.class, EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Integer> ULTIMATE_KILL_COUNT = SynchedEntityData.defineId(MoleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TOSS_PHASE = SynchedEntityData.defineId(MoleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TOSS_CARRIER = SynchedEntityData.defineId(MoleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TOSS_TARGET = SynchedEntityData.defineId(MoleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TOSS_DURATION = SynchedEntityData.defineId(MoleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TOSS_COOLDOWN = SynchedEntityData.defineId(MoleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Vector3f> TOSS_ORIGIN = SynchedEntityData.defineId(MoleEntity.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Integer> TOSS_SURFACE = SynchedEntityData.defineId(MoleEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Vector3f> TOSS_VELOCITY = SynchedEntityData.defineId(MoleEntity.class, EntityDataSerializers.VECTOR3);

    // ==================================================
    //             COMPTEURS ET ANIMATIONS
    // ==================================================

    public final AnimationState shoulderIdleAnimationState = new AnimationState();
    public final AnimationState shoulderSniffAnimationState = new AnimationState();
    public final AnimationState climbOnAnimationState = new AnimationState();
    public final AnimationState jumpOffAnimationState = new AnimationState();
    public final AnimationState digAnimationState = new AnimationState();
    public final AnimationState burrowedAnimationState = new AnimationState();
    public final AnimationState emergeAnimationState = new AnimationState();
    public final AnimationState sniffAnimationState = new AnimationState();
    public final AnimationState napInState = new AnimationState();
    public final AnimationState napOutState = new AnimationState();
    public final AnimationState tossCurlAnimationState = new AnimationState();
    public final AnimationState tossDrillAnimationState = new AnimationState();
    public final AnimationState tossLatchAnimationState = new AnimationState();

    private int idleGestureTicks = 0;
    private int idleGestureCooldown = IDLE_GESTURE_MIN_DELAY;

    // ==================================================
    //                VARIABLES PROPRES
    // ==================================================

    public float crouchAmount = 0f;
    public float crouchAmountO = 0f;

    public float perchLastAge = Float.NaN;
    public float perchLastCarrierYaw = Float.NaN;
    public float perchTurnRate = 0f;
    public float perchRoll = 0f;
    public float perchSway = 0f;
    public float perchSwayVelocity = 0f;
    public float perchPitch = 0f;
    public float perchPitchVelocity = 0f;
    public float perchSquash = 0f;
    public float perchSquashVelocity = 0f;
    public float perchLastVerticalSpeed = 0f;
    public boolean perchWasAirborne = false;
    public float sniffLook = 0f;

    private int lastClimbTimer = 0;
    private int lastBurrowPhase = BURROW_NONE;
    private int lastSniffTimer = 0;
    private boolean lastCarried = false;

    private int carryCooldown = 0;
    private int napCooldown = 0;
    private Vec3 climbStart = null;
    private Vec3 hopTarget = null;
    private int climbCarrierId = -1;
    private int climbAfterEmergeCarrierId = -1;
    private UUID pendingCarrier = null;
    private int pendingCarrierTicks = 0;
    private boolean findOnEmerge = false;
    private boolean prospectOnEmerge = false;
    private boolean hillOnEmerge = false;
    private int heldFindTimer = 0;
    private int sniffScanTimer = SNIFF_SCAN_INTERVAL;
    private int sniffCooldown = 0;
    private final java.util.ArrayDeque<BlockPos> sniffedOres = new java.util.ArrayDeque<>();
    private int prospectFinds = 0;
    private long prospectDay = -1L;

    private int tossChargeStartTick = -1;
    private int tossXp = 0;
    private final List<BlockPos> tossDug = new java.util.ArrayList<>();
    private float clientSpinFrom = 0f;
    private float clientSpinTo = 0f;
    private int tossTicks = 0;
    private float tossCharge = 0f;
    private Vec3 tossVelocity = Vec3.ZERO;
    private Vec3 tossDirection = Vec3.ZERO;
    private final java.util.ArrayDeque<MoleToss.Cell> tossCells = new java.util.ArrayDeque<>();
    private Vec3 drillFrom = null;
    private int drillProgress = 0;
    private int drillTotalTicks = 0;
    private int drillCellTicks = 0;
    private Vec3 latchOffset = Vec3.ZERO;
    private Vec3 returnStart = null;
    private final List<ItemStack> tossLoot = new java.util.ArrayList<>();
    private int lastTossPhase = TOSS_NONE;
    private int clientTossTicks = 0;
    private int moundsTicks = 0;
    private int moundTargetId = -1;
    private int moundChaseTicks = 0;
    private int moundIdleTicks = 0;
    private int moundSurfaceTicks = 0;
    private Vec3 diveStart = null;
    private Vec3 diveEnd = null;
    private final java.util.Map<Integer, Integer> moundHits = new java.util.HashMap<>();
    private int lastSurfaceCount = 0;
    private int surfaceClientTicks = Mole.MOUNDS_SURFACE_TICKS;
    private Vec3 clientFlightPos = null;
    private Vec3 clientFlightVel = null;
    private boolean clientFlightStopped = false;
    public float tossSpin = 0f;
    public float tossSpinO = 0f;
    public int tossChargeTicksClient = 0;

    public MoleEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
    }

    // ==================================================
    //            INTELLIGENCE ARTIFICIELLE
    // ==================================================

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 12.0)
                .add(Attributes.MOVEMENT_SPEED, 0.2D)
                .add(Attributes.FOLLOW_RANGE, 16.0D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();

        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MoleEscapeBurrowGoal(this));
        this.goalSelector.addGoal(1, new OWPanicGoal(this, 1.6f, 1.0, 0) {
            @Override
            protected boolean shouldPanic() {
                return !MoleEntity.this.isTame() && !MoleEntity.this.isBurrowBusy() && MoleEntity.this.getLastHurtByMob() != null
                        && MoleEntity.this.getHealth() < MoleEntity.this.getMaxHealth() * PANIC_HEALTH_RATIO;
            }
        });
        this.goalSelector.addGoal(2, new MoleProspectGoal(this));
        this.goalSelector.addGoal(3, new MoleMeleeAttackGoal());
        this.goalSelector.addGoal(5, new NapGoal(this, 1.2f, 1200, true, true));
        this.goalSelector.addGoal(7, new MoleBurrowTravelGoal(this));
        this.goalSelector.addGoal(10, new OWBreedGoal(this, 1.0D));
        this.goalSelector.addGoal(10, new RandomStrollGoal(this, 0.8D) {
            @Override
            public boolean canUse() {
                return !MoleEntity.this.isCarried() && !MoleEntity.this.isClimbing() && !MoleEntity.this.isBurrowBusy() && !MoleEntity.this.isTossing() && super.canUse();
            }
        });
        this.goalSelector.addGoal(11, new OWRandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new OWHurtByTargetGoal(this) {
            @Override
            public boolean canUse() {
                return MoleEntity.this.isTame() && !MoleEntity.this.isCarried() && super.canUse();
            }
        });
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_INITIAL_VARIANT, -1);
        builder.define(BURROW_PHASE, BURROW_NONE);
        builder.define(BURROW_TIMER, 0);
        builder.define(BURROW_FAST, false);
        builder.define(HELD_FIND, ItemStack.EMPTY);
        builder.define(CLIMB_TIMER, 0);
        builder.define(CLIMB_MOUNTING, true);
        builder.define(SNIFF_TIMER, 0);
        builder.define(SNIFF_TARGET, BlockPos.ZERO);
        builder.define(ULTIMATE_KILL_COUNT, 0);
        builder.define(TOSS_PHASE, TOSS_NONE);
        builder.define(TOSS_CARRIER, -1);
        builder.define(TOSS_TARGET, -1);
        builder.define(TOSS_DURATION, 0);
        builder.define(TOSS_COOLDOWN, 0);
        builder.define(TOSS_ORIGIN, new Vector3f());
        builder.define(TOSS_VELOCITY, new Vector3f());
        builder.define(TOSS_SURFACE, 0);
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
    public double napParticleHeight() { return 0.25; }

    @Override
    public double napParticleForward() { return 0.45; }

    @Override
    public double getTamingExperience() {
        return TAMING_EXPERIENCE;
    }

    @Override
    public boolean hasStandardHeadPose() {
        return !this.isClimbing() && !this.isCarried() && !this.isBurrowBusy();
    }

    @Override
    public boolean usesAggressiveTaming() {
        return true;
    }

    @Override
    public List<EntityType<?>> getValidTamingProjectiles() {
        return List.of(OWEntityRegistry.TRANQUILIZER_ARROW.get(), OWEntityRegistry.TRANQUILIZER_WOODEN_STINGER.get(),
                OWEntityRegistry.SLINGSHOT_PROJECTILE.get(), OWEntityRegistry.TRANQUILIZER_DART.get());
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
    public float sedatedFleeSpeed() {
        return 1.5f;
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
        return OWEntityConfig.Diet.CARNIVOROUS;
    }

    @Override
    public OWEntityConfig.Temperament getTemperament() {
        return OWEntityConfig.Temperament.NEUTRAL;
    }

    @Override
    public ResourceLocation getTamingAdvancement() {
        return OWAdvancements.MOLE_TAMED_ADVANCEMENT;
    }

    @Override
    public float getMaxVitalEnergy() {
        return MAX_VITAL_ENERGY * (1f + this.getLevel() / 100f);
    }

    @Override
    public float getVitalEnergyRecuperation() {
        return 0.3f * (1 + ((float) this.getLevel() / 50));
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
        return 0.3f;
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
        return OWEntityRegistry.MOLE.get().create(serverLevel);
    }

    @Override
    public boolean isFood(ItemStack itemStack) {
        return itemStack.is(OWTags.Items.MOLE_FOOD);
    }

    @Override
    public Item favoriteFoodTier2() {
        return Items.ROTTEN_FLESH;
    }

    @Override
    public Item favoriteFoodTier3() {
        return Items.SPIDER_EYE;
    }

    @Override
    public float getScale() {
        return super.getScale() <= 0 ? 1f : super.getScale();
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        if (isNapping() || isSleeping() || isBurrowed()) return null;
        return OWSounds.MOLE_AMBIENT.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 320;
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource damageSource) {
        return OWSounds.MOLE_HURT.get();
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return OWSounds.MOLE_DEATH.get();
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 1.1f;
    }

    private long lastStepSoundMs = 0L;

    @Override
    public void playStepSound(BlockPos blockPos, BlockState blockState) {
    }

    private void playStepSoundFromAnimation(float pitchMod) {
        if (!this.level().isClientSide()) return;
        if (!this.onGround() || this.isInWater() || this.isPassenger() || isBurrowBusy()) return;
        if (this.getDeltaMovement().horizontalDistanceSqr() < 0.0001) return;

        long now = this.stepClockMs;
        if (now - lastStepSoundMs < 160L) return;
        lastStepSoundMs = now;

        BlockState blockState = this.getBlockStateOn();
        if (blockState.isAir()) return;

        SoundType soundtype = blockState.getSoundType(this.level(), this.blockPosition(), this);
        this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), soundtype.getStepSound(),
                this.getSoundSource(), soundtype.getVolume() * 0.06F, soundtype.getPitch() * pitchMod * 1.3f, false);
    }

    public void onLeftFootDown() {
        playStepSoundFromAnimation(0.95f);
    }

    public void onRightFootDown() {
        playStepSoundFromAnimation(1.05f);
    }

    // ==================================================
    //             CORPS DU FONCTIONNEMENT
    // ==================================================

    @Override
    public void tick() {
        super.tick();

        // ------------ FONCTIONNEMENT GLOBAL ------------

        boolean finisher = this.getComboAttack() == 3;
        createCombo(finisher ? Mole.FINISHER_TIME_MAX : Mole.COMBO_TIME_MAX,
                finisher ? Mole.FINISHER_TIME_TO_HIT : Mole.COMBO_TIME_TO_HIT,
                finisher ? SoundEvents.PLAYER_ATTACK_KNOCKBACK : SoundEvents.PLAYER_ATTACK_WEAK,
                Mole.COMBO_WIDTH, Mole.COMBO_HEIGHT, Mole.COMBO_REACH, finisher,
                finisher ? Mole.FINISHER_KNOCKBACK : Mole.COMBO_KNOCKBACK);
        if (isPauseCombo() && getComboAttack() == 3) {
            resetCombo(0);
            actualAttackNumber = 0;
        }

        if (carryCooldown > 0) carryCooldown--;
        if (napCooldown > 0) napCooldown--;

        setTamingPercentage(this.foodGiven, this.foodWanted);

        if (this.level().isClientSide()) {
            tickTossClient();
            setupAnimationState();
            tickClientEffects();
        }
        if (this.isInResurrection()) this.setSleeping(true);

        // ------------ FONCTIONNEMENT PROPRE ------------

        if (!this.level().isClientSide()) {
            int tossCooldown = this.entityData.get(TOSS_COOLDOWN);
            if (tossCooldown > 0) this.entityData.set(TOSS_COOLDOWN, tossCooldown - 1);
            if (isTossing()) {
                tickToss();
                return;
            }
            if (getTossPhase() == TOSS_CHARGING) tickTossCharge();
            handleBurrow();
            handleHeldFind();
            handleCarrierClimb();
            handleCarrierRestore();
            handleClimbAfterEmerge();
            handleOreSniff();

            if (isCarried() && (!this.isTame() || this.isInResurrection())) dismountFromCarrier();
        }
    }

    private void tickClientEffects() {
        int phase = getBurrowPhase();
        BlockState ground = groundState();
        if (phase != BURROW_NONE && !ground.isAir()) {
            BlockParticleOption dust = new BlockParticleOption(ParticleTypes.BLOCK, ground);
            boolean moving = this.getDeltaMovement().horizontalDistanceSqr() > 1.0e-4;
            int count = phase == BURROW_HIDDEN ? (moving ? 3 : (this.random.nextInt(6) == 0 ? 1 : 0)) : 2 + this.random.nextInt(2);
            double spread = phase == BURROW_HIDDEN ? 0.25 : 0.35;
            for (int i = 0; i < count; i++) {
                this.level().addParticle(OWSkinFx.tint(this, dust),
                        this.getX() + (this.random.nextDouble() - 0.5) * spread,
                        this.getY() + 0.05,
                        this.getZ() + (this.random.nextDouble() - 0.5) * spread,
                        (this.random.nextDouble() - 0.5) * 0.15, 0.08 + this.random.nextDouble() * 0.12, (this.random.nextDouble() - 0.5) * 0.15);
            }
            if (phase == BURROW_HIDDEN && moving && this.tickCount % 7 == 0) {
                SoundType sound = ground.getSoundType(this.level(), this.blockPosition().below(), this);
                this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), sound.getHitSound(), SoundSource.NEUTRAL,
                        sound.getVolume() * 0.35f, sound.getPitch() * 0.8f, false);
            }
        }

        int sniff = getSniffTimer();
        if (sniff > 0 && isCarried()) tickSniffTrail(sniff);

        int climb = this.entityData.get(CLIMB_TIMER);
        if (climb > 0 && isClimbMounting() && climb % 3 == 0) {
            Player carrier = this.level().getEntity(climbCarrierIdClient()) instanceof Player p ? p : null;
            BlockState under = carrier != null ? carrier.getBlockStateOn() : groundState();
            if (!under.isAir()) {
                BlockParticleOption dust = new BlockParticleOption(ParticleTypes.BLOCK, under);
                for (int i = 0; i < 2; i++) {
                    this.level().addParticle(OWSkinFx.tint(this, dust), this.getX(), this.getY() + 0.1, this.getZ(),
                            (this.random.nextDouble() - 0.5) * 0.2, -0.05, (this.random.nextDouble() - 0.5) * 0.2);
                }
            }
        }
    }

    private int climbCarrierIdClient() {
        Player nearest = this.level().getNearestPlayer(this, 4.0);
        return nearest == null ? -1 : nearest.getId();
    }

    private void tickSniffTrail(int sniff) {
        BlockPos target = getSniffTarget();
        BlockState ore = this.level().getBlockState(target);
        if (ore.isAir()) return;
        int elapsed = SNIFF_TICKS - sniff;
        if (elapsed < 10) return;
        Vec3 from = this.position().add(0, 0.25, 0);
        Vec3 to = Vec3.atCenterOf(target);
        Vec3 dir = to.subtract(from);
        double length = dir.length();
        if (length < 1.0e-3) return;
        Vec3 unit = dir.scale(1.0 / length);
        double reach = Math.min(length, 1.0 + (elapsed - 10) * 0.18);
        BlockParticleOption dust = new BlockParticleOption(ParticleTypes.BLOCK, ore);
        for (int i = 0; i < 2; i++) {
            double t = this.random.nextDouble() * reach;
            Vec3 p = from.add(unit.scale(t));
            this.level().addParticle(OWSkinFx.tint(this, dust), p.x, p.y, p.z, unit.x * 0.02, 0.01, unit.z * 0.02);
        }
        if (elapsed == 12 && this.getCarrier() == net.minecraft.client.Minecraft.getInstance().player) {
            this.level().playLocalSound(to.x, to.y, to.z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.NEUTRAL, 1.2f, 0.7f, false);
        }
    }

    private BlockState groundState() {
        return this.level().getBlockState(BlockPos.containing(this.getX(), this.getY() - 0.2, this.getZ()));
    }

    public boolean isOnDiggableGround() {
        if (!this.onGround() || this.isInWater() || this.isInLava()) return false;
        return groundState().is(OWTags.Blocks.MOLE_DIGGABLE);
    }

    // ------------ ENFOUISSEMENT ------------

    public boolean beginBurrow(boolean fast) {
        if (getBurrowPhase() != BURROW_NONE || isCarried() || isClimbing() || !isOnDiggableGround()) return false;
        if (this.isCombo()) {
            resetCombo(0);
            actualAttackNumber = 0;
        }
        this.getNavigation().stop();
        this.setTarget(null);
        this.entityData.set(BURROW_FAST, fast);
        this.entityData.set(BURROW_TIMER, fast ? DIG_TICKS_FAST : DIG_TICKS);
        this.entityData.set(BURROW_PHASE, BURROW_DIGGING);
        playGroundSound(OWSounds.MOLE_DIG.get(), fast ? 1.0f : 0.8f, fast ? 1.25f : 1.0f);
        return true;
    }

    public void surface(boolean withFind, boolean prospect, boolean molehill) {
        int phase = getBurrowPhase();
        if (phase == BURROW_NONE || phase == BURROW_EMERGING) return;
        this.getNavigation().stop();
        this.findOnEmerge = withFind;
        this.prospectOnEmerge = prospect;
        this.hillOnEmerge = molehill;
        this.entityData.set(BURROW_FAST, false);
        this.entityData.set(BURROW_TIMER, EMERGE_TICKS);
        this.entityData.set(BURROW_PHASE, BURROW_EMERGING);
        playGroundSound(OWSounds.MOLE_EMERGE.get(), 0.9f, 1.0f);
    }

    public void surfaceWild() {
        surface(this.random.nextFloat() < WILD_FIND_CHANCE, false, this.random.nextFloat() < WILD_HILL_CHANCE);
    }

    private void handleBurrow() {
        int phase = getBurrowPhase();
        if (phase == BURROW_NONE) return;

        if (isCarried() || isClimbing() || this.isKnockedOut()) {
            resetBurrow();
            return;
        }

        if (phase == BURROW_HIDDEN) {
            if (!isOnDiggableGround() && this.onGround()) surface(false, false, false);
            return;
        }

        this.getNavigation().stop();
        this.setDeltaMovement(this.getDeltaMovement().multiply(0, 1, 0));
        int timer = this.entityData.get(BURROW_TIMER) - 1;
        this.entityData.set(BURROW_TIMER, Math.max(0, timer));
        if (timer > 0) return;

        if (phase == BURROW_DIGGING) {
            this.entityData.set(BURROW_PHASE, BURROW_HIDDEN);
            return;
        }

        this.entityData.set(BURROW_PHASE, BURROW_NONE);
        if (hillOnEmerge) spawnMoleHill();
        if (findOnEmerge) {
            ItemStack find = prospectOnEmerge ? MoleFinds.rollProspect(this.random, this.getLevel()) : MoleFinds.rollWild(this.random);
            if (!find.isEmpty()) {
                this.entityData.set(HELD_FIND, find);
                heldFindTimer = HELD_FIND_TICKS;
                if (prospectOnEmerge) prospectFinds++;
                if (this.isTame() && find.is(net.tiew.operationWild.core.OWTags.Items.MOLE_PRECIOUS_FINDS)) {
                    OWAdvancementAwards.grant(this.getOwner(), OWAdvancements.NOSE_FOR_TREASURE);
                }
            }
        }
        findOnEmerge = false;
        prospectOnEmerge = false;
        hillOnEmerge = false;
    }

    private void resetBurrow() {
        this.entityData.set(BURROW_PHASE, BURROW_NONE);
        this.entityData.set(BURROW_TIMER, 0);
        this.entityData.set(BURROW_FAST, false);
        findOnEmerge = false;
        prospectOnEmerge = false;
        hillOnEmerge = false;
    }

    private void handleHeldFind() {
        if (heldFindTimer <= 0) return;
        if (--heldFindTimer == HELD_FIND_TICKS / 2) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), OWSounds.MOLE_FIND.get(), SoundSource.NEUTRAL, 0.8f,
                    (float) OWUtils.generateRandomInterval(1.0, 1.2));
        }
        if (heldFindTimer > 0) return;
        dropHeldFind();
    }

    private void dropHeldFind() {
        ItemStack find = getHeldFind();
        heldFindTimer = 0;
        if (find.isEmpty()) return;
        this.entityData.set(HELD_FIND, ItemStack.EMPTY);
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        Vec3 mouth = this.position().add(-Mth.sin(yaw) * 0.45, 0.15, Mth.cos(yaw) * 0.45);
        ItemEntity item = new ItemEntity(this.level(), mouth.x, mouth.y, mouth.z, find);
        item.setDeltaMovement(-Mth.sin(yaw) * 0.12, 0.22, Mth.cos(yaw) * 0.12);
        item.setDefaultPickUpDelay();
        this.level().addFreshEntity(item);
        this.level().playSound(null, mouth.x, mouth.y, mouth.z, SoundEvents.ITEM_PICKUP, SoundSource.NEUTRAL, 0.4f, 0.7f);
    }

    private void spawnMoleHill() {
        BlockState ground = groundState();
        if (!ground.is(OWTags.Blocks.MOLE_DIGGABLE)) return;
        int nearby = this.level().getEntitiesOfClass(MoleHillEntity.class, this.getBoundingBox().inflate(HILL_CROWD_RADIUS)).size();
        if (nearby >= HILL_CROWD_LIMIT) return;
        MoleHillEntity.spawn(this.level(), this.position(), ground, this.random);
    }

    private void playGroundSound(SoundEvent sound, float volume, float pitch) {
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), sound, SoundSource.NEUTRAL, volume,
                pitch * (float) OWUtils.generateRandomInterval(0.92, 1.08));
    }

    public boolean canProspectToday() {
        long day = this.level().getDayTime() / 24000L;
        if (day != prospectDay) {
            prospectDay = day;
            prospectFinds = 0;
        }
        return prospectFinds < PROSPECT_DAILY_CAP;
    }

    public float prospectChance() {
        return Math.min(0.6f, PROSPECT_BASE_CHANCE + this.getLevel() * PROSPECT_LEVEL_CHANCE);
    }

    // ------------ FLAIR ------------

    private void handleOreSniff() {
        int sniff = getSniffTimer();
        if (sniff > 0) this.entityData.set(SNIFF_TIMER, sniff - 1);
        if (sniffCooldown > 0) sniffCooldown--;

        if (!isCarried() || isClimbing()) return;
        if (--sniffScanTimer > 0) return;
        sniffScanTimer = SNIFF_SCAN_INTERVAL;
        if (sniffCooldown > 0 || sniff > 0) return;

        BlockPos ore = findNearestOre();
        if (ore == null) return;

        sniffedOres.addLast(ore.immutable());
        while (sniffedOres.size() > SNIFF_MEMORY) sniffedOres.removeFirst();
        sniffCooldown = SNIFF_COOLDOWN;
        this.entityData.set(SNIFF_TARGET, ore.immutable());
        this.entityData.set(SNIFF_TIMER, SNIFF_TICKS);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), OWSounds.MOLE_SNIFF.get(), SoundSource.NEUTRAL, 0.7f,
                (float) OWUtils.generateRandomInterval(1.0, 1.15));
    }

    private @Nullable BlockPos findNearestOre() {
        BlockPos origin = this.blockPosition();
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-SNIFF_RADIUS, -SNIFF_RADIUS, -SNIFF_RADIUS),
                origin.offset(SNIFF_RADIUS, SNIFF_RADIUS, SNIFF_RADIUS))) {
            double distance = pos.distSqr(origin);
            if (distance >= bestDistance || distance > SNIFF_RADIUS * SNIFF_RADIUS) continue;
            if (!this.level().getBlockState(pos).is(Tags.Blocks.ORES)) continue;
            if (sniffedOres.contains(pos)) continue;
            bestDistance = distance;
            best = pos.immutable();
        }
        return best;
    }

    // ------------ LANCER ------------

    public boolean canStartToss() {
        return isCarried() && getTossPhase() == TOSS_NONE && getTossCooldown() <= 0 && !isClimbing() && this.isTame() && !this.isInResurrection();
    }

    public void startTossCharge(Player sender) {
        if (getCarrier() != sender || !canStartToss()) return;
        tossChargeStartTick = this.tickCount;
        this.entityData.set(SNIFF_TIMER, 0);
        this.entityData.set(TOSS_PHASE, TOSS_CHARGING);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), OWSounds.MOLE_CLIMB.get(), SoundSource.NEUTRAL, 0.6f, 1.45f);
    }

    public void cancelTossCharge() {
        tossChargeStartTick = -1;
        if (getTossPhase() == TOSS_CHARGING) this.entityData.set(TOSS_PHASE, TOSS_NONE);
    }

    private void tickTossCharge() {
        if (getCarrier() == null || tossChargeStartTick < 0 || this.tickCount - tossChargeStartTick > TOSS_CHARGE_TIMEOUT) cancelTossCharge();
    }

    public void releaseToss(Player sender, float clientFactor) {
        if (getTossPhase() != TOSS_CHARGING || getCarrier() != sender || tossChargeStartTick < 0) {
            cancelTossCharge();
            return;
        }
        int held = this.tickCount - tossChargeStartTick;
        cancelTossCharge();
        if (held < Mole.TOSS_CHARGE_MIN_TICKS - 1 || lacksVitalEnergyFor(Mole.TOSS_ENERGY)) return;

        float serverFactor = Mth.clamp((held * 50f - Mole.TOSS_CHARGE_MIN_MS) / (float) (Mole.TOSS_CHARGE_MAX_MS - Mole.TOSS_CHARGE_MIN_MS), 0f, 1f);
        float charge = Mth.clamp(Math.min(clientFactor, serverFactor + 0.15f), 0f, 1f);
        this.setVitalEnergy(this.getVitalEnergy() + Mole.TOSS_ENERGY);

        Vec3 origin = MoleToss.origin(sender, 1f);
        Vec3 velocity = MoleToss.velocity(sender, 1f, charge);
        dropHeldFind();
        resetBurrow();
        this.stopRiding();
        syncPassengersToCarrier(sender);

        tossCharge = charge;
        tossVelocity = velocity;
        tossDirection = velocity.normalize();
        tossCells.clear();
        tossXp = 0;
        this.noPhysics = true;
        this.setNoGravity(true);
        this.setDeltaMovement(Vec3.ZERO);
        this.fallDistance = 0f;
        this.setPos(origin);
        faceAlong(velocity);
        this.entityData.set(TOSS_CARRIER, sender.getId());
        this.entityData.set(TOSS_TARGET, -1);
        this.entityData.set(TOSS_ORIGIN, origin.toVector3f());
        this.entityData.set(TOSS_VELOCITY, velocity.toVector3f());
        setTossPhase(TOSS_FLIGHT);
        net.tiew.operationWild.entity.OWCarriedCompanions.markAway(sender, this);

        this.level().playSound(null, origin.x, origin.y, origin.z, OWSounds.MOLE_TOSS.get(), SoundSource.PLAYERS, 0.9f,
                0.9f + charge * 0.35f);
    }

    public void recallToss() {
        int phase = getTossPhase();
        if (phase == TOSS_BURROW) {
            if (activeTossCarrier() == null) landToss();
            else endMolehills();
            return;
        }
        if (phase != TOSS_FLIGHT && phase != TOSS_DRILL && phase != TOSS_LATCH) return;
        if (activeTossCarrier() == null) {
            landToss();
            return;
        }
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), OWSounds.MOLE_AMBIENT.get(), SoundSource.NEUTRAL, 0.7f, 1.35f);
        beginReturn(false);
    }

    private void setTossPhase(int phase) {
        tossTicks = 0;
        this.entityData.set(TOSS_PHASE, phase);
    }

    private @Nullable Player activeTossCarrier() {
        if (!(this.level().getEntity(getTossCarrierId()) instanceof Player carrier) || !carrier.isAlive() || carrier.isSpectator()) return null;
        return this.distanceToSqr(carrier) > Mole.TOSS_RETURN_LEASH * Mole.TOSS_RETURN_LEASH ? null : carrier;
    }

    private void tickToss() {
        this.getNavigation().stop();
        this.setDeltaMovement(Vec3.ZERO);
        this.fallDistance = 0f;
        tossTicks++;

        Player carrier = activeTossCarrier();
        if (carrier == null) {
            landToss();
            return;
        }
        switch (getTossPhase()) {
            case TOSS_FLIGHT -> tickTossFlight(carrier);
            case TOSS_DRILL -> tickTossDrill(carrier);
            case TOSS_LATCH -> tickTossLatch();
            case TOSS_RETURN -> tickTossReturn(carrier);
            case TOSS_DIVE -> tickMoundDive();
            case TOSS_BURROW -> tickMoundBurrow(carrier);
            default -> { }
        }
    }

    private void tickTossFlight(Player carrier) {
        HitResult hit = MoleToss.stepHit(this.level(), this, carrier, this.position(), tossVelocity);
        if (hit instanceof EntityHitResult entityHit && entityHit.getEntity() instanceof LivingEntity target) {
            beginLatch(target, entityHit.getLocation());
            return;
        }
        if (hit instanceof BlockHitResult blockHit) {
            beginDrill(blockHit);
            return;
        }
        Vec3 next = this.position().add(tossVelocity);
        this.setPos(next);
        faceAlong(tossVelocity);
        tossVelocity = MoleToss.nextVelocity(this.level(), next, tossVelocity);
        if (tossTicks >= Mole.TOSS_MAX_FLIGHT_TICKS || next.y < this.level().getMinBuildHeight()) beginReturn(false);
    }

    private void beginDrill(BlockHitResult hit) {
        tossDirection = tossVelocity.normalize();
        tossCells.clear();
        tossDug.clear();
        tossCells.addAll(MoleToss.tunnel(this.level(), hit, tossDirection, MoleToss.blockBudget(tossCharge), this.getLevel(),
                OWPistePassives.has(this, OWPistePassives.WIDE_GALLERY)));
        this.setPos(hit.getLocation().subtract(tossDirection.scale(0.2)));

        BlockState struck = this.level().getBlockState(hit.getBlockPos());
        if (this.level() instanceof ServerLevel server && !struck.isAir()) {
            Vec3 at = hit.getLocation();
            server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, struck), at.x, at.y, at.z, 14, 0.2, 0.2, 0.2, 0.15);
            SoundType sound = struck.getSoundType(server, hit.getBlockPos(), this);
            server.playSound(null, at.x, at.y, at.z, sound.getBreakSound(), SoundSource.NEUTRAL, sound.getVolume(), sound.getPitch() * 0.9f);
        }

        MoleToss.Cell first = tossCells.peekFirst();
        if (first == null || first.tier() == MoleToss.Tier.BLOCKED) {
            bonk(hit.getBlockPos());
            return;
        }
        setTossPhase(TOSS_DRILL);
        prepareCell(first);
        playGroundSound(OWSounds.MOLE_DIG.get(), 1.0f, 1.3f);
    }

    private void prepareCell(MoleToss.Cell cell) {
        drillFrom = this.position();
        drillProgress = 0;
        BlockState state = this.level().getBlockState(cell.pos());
        int ticks = state.isAir() ? 2 : MoleToss.drillTicks(this.level(), cell.pos(), state, this.getLevel());
        for (BlockPos side : liveSides(cell)) ticks = Math.max(ticks, MoleToss.drillTicks(this.level(), side, this.level().getBlockState(side), this.getLevel()));
        drillCellTicks = ticks;
    }

    private List<BlockPos> liveSides(MoleToss.Cell cell) {
        if (cell.sides().isEmpty()) return List.of();
        List<BlockPos> live = new java.util.ArrayList<>(cell.sides().size());
        for (BlockPos side : cell.sides()) {
            BlockState state = this.level().getBlockState(side);
            if (!state.isAir() && MoleToss.canDrill(this.level(), side, state)) live.add(side);
        }
        return live;
    }

    private int sideBreakerId(int index) {
        return -(this.getId() * 4 + index + 1);
    }

    private void clearCellCracks(MoleToss.Cell cell) {
        clearCrack(cell.pos());
        for (int i = 0; i < cell.sides().size(); i++) this.level().destroyBlockProgress(sideBreakerId(i), cell.sides().get(i), -1);
    }

    private void tickTossDrill(Player carrier) {
        MoleToss.Cell cell = tossCells.peekFirst();
        if (cell == null) {
            finishDrill();
            return;
        }
        if (cell.tier() == MoleToss.Tier.BLOCKED) {
            bonk(cell.pos());
            return;
        }
        BlockPos pos = cell.pos();
        BlockState state = this.level().getBlockState(pos);
        boolean hollow = state.isAir();
        if (!hollow && !MoleToss.canDrill(this.level(), pos, state)) {
            clearCellCracks(cell);
            bonk(pos);
            return;
        }
        List<BlockPos> sides = liveSides(cell);

        drillProgress++;
        float progress = Math.min(1f, drillProgress / (float) Math.max(1, drillCellTicks));
        Vec3 center = Vec3.atCenterOf(pos);
        this.setPos(drillFrom.lerp(center, smooth(progress)));
        faceAlong(tossDirection);

        BlockPos audible = hollow ? (sides.isEmpty() ? null : sides.get(0)) : pos;
        if (audible != null && this.level() instanceof ServerLevel server) {
            int stage = Math.min(9, (int) (progress * 10f));
            if (!hollow) server.destroyBlockProgress(this.getId(), pos, stage);
            for (BlockPos side : sides) server.destroyBlockProgress(sideBreakerId(cell.sides().indexOf(side)), side, stage);
            BlockState heard = server.getBlockState(audible);
            if (drillProgress % 2 == 1) {
                Vec3 face = drillFrom.lerp(center, 0.5);
                server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, heard), face.x, face.y, face.z, 3, 0.18, 0.18, 0.18, 0.08);
            }
            if (drillProgress % 4 == 1) {
                SoundType sound = heard.getSoundType(server, audible, this);
                server.playSound(null, center.x, center.y, center.z, sound.getHitSound(), SoundSource.NEUTRAL, sound.getVolume() * 0.6f,
                        sound.getPitch() * (0.85f + this.random.nextFloat() * 0.3f));
            }
        }

        if (tossTicks > Mole.TOSS_DRILL_MAX_TICKS) {
            clearCellCracks(cell);
            beginReturn(false);
            return;
        }
        if (drillProgress < drillCellTicks) return;

        if (!hollow && !breakTossCell(carrier, pos, state)) {
            clearCellCracks(cell);
            bonk(pos);
            return;
        }
        for (BlockPos side : sides) breakTossCell(carrier, side, this.level().getBlockState(side));
        clearCellCracks(cell);
        tossCells.pollFirst();
        MoleToss.Cell next = tossCells.peekFirst();
        if (next == null) {
            finishDrill();
            return;
        }
        prepareCell(next);
    }

    private boolean breakTossCell(Player carrier, BlockPos pos, BlockState state) {
        if (!(carrier instanceof ServerPlayer player) || !(this.level() instanceof ServerLevel server)) return false;
        net.minecraft.world.level.GameType mode = player.gameMode.getGameModeForPlayer();
        if (player.blockActionRestricted(server, pos, mode) || !server.mayInteract(player, pos)) return false;
        if (net.neoforged.neoforge.common.CommonHooks.fireBlockBreak(server, mode, player, pos, state).isCanceled()) return false;

        ItemStack tool = MoleToss.virtualTool(state);
        if (!player.isCreative()) {
            for (ItemStack drop : net.minecraft.world.level.block.Block.getDrops(state, server, pos, null, this, tool)) addTossLoot(drop);
            tossXp += state.getExpDrop(server, pos, null, this, tool);
        }
        clearCrack(pos);
        server.destroyBlock(pos, false, this);
        tossDug.add(pos);
        if (state.is(Tags.Blocks.ORES)) {
            Vec3 center = Vec3.atCenterOf(pos);
            server.sendParticles(ParticleTypes.HAPPY_VILLAGER, center.x, center.y, center.z, 8, 0.35, 0.35, 0.35, 0.0);
            server.playSound(null, center.x, center.y, center.z, OWSounds.MOLE_FIND.get(), SoundSource.NEUTRAL, 0.8f, 1.1f);
        }
        return true;
    }

    private void senseOres(ServerPlayer player) {
        if (tossDug.isEmpty() || !OWPistePassives.has(this, OWPistePassives.ORE_SENSE)) return;
        int radius = OWPistePassives.ORE_SENSE_RADIUS;
        BlockPos min = tossDug.get(0);
        BlockPos max = tossDug.get(0);
        for (BlockPos pos : tossDug) {
            min = new BlockPos(Math.min(min.getX(), pos.getX()), Math.min(min.getY(), pos.getY()), Math.min(min.getZ(), pos.getZ()));
            max = new BlockPos(Math.max(max.getX(), pos.getX()), Math.max(max.getY(), pos.getY()), Math.max(max.getZ(), pos.getZ()));
        }
        List<BlockPos> found = new java.util.ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(min.offset(-radius, -radius, -radius), max.offset(radius, radius, radius))) {
            if (!this.level().getBlockState(pos).is(Tags.Blocks.ORES) || !nearTunnel(pos, radius)) continue;
            found.add(pos.immutable());
            if (found.size() >= OWPistePassives.ORE_SENSE_MAX) break;
        }
        if (found.isEmpty()) return;
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
                new net.tiew.operationWild.networking.packets.to_client.MoleOreSensePacket(found, OWPistePassives.ORE_SENSE_TICKS));
        player.playNotifySound(OWSounds.MOLE_FIND.get(), SoundSource.NEUTRAL, 0.7f, 0.8f);
    }

    private boolean nearTunnel(BlockPos pos, int radius) {
        int limit = radius * radius;
        for (BlockPos dug : tossDug) if (dug.distSqr(pos) <= limit) return true;
        return false;
    }

    private void clearCrack(BlockPos pos) {
        this.level().destroyBlockProgress(this.getId(), pos, -1);
    }

    private void finishDrill() {
        if (this.level() instanceof ServerLevel server) {
            server.sendParticles(OWSkinFx.tint(this, ParticleTypes.POOF), this.getX(), this.getY() + 0.2, this.getZ(), 4, 0.15, 0.15, 0.15, 0.02);
        }
        playGroundSound(OWSounds.MOLE_EMERGE.get(), 0.8f, 1.25f);
        beginReturn(false);
    }

    private void bonk(BlockPos pos) {
        clearCrack(pos);
        if (this.level() instanceof ServerLevel server) {
            server.sendParticles(OWSkinFx.tint(this, ParticleTypes.CRIT), this.getX(), this.getY() + 0.2, this.getZ(), 6, 0.15, 0.15, 0.15, 0.2);
            server.playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.SHIELD_BLOCK, SoundSource.NEUTRAL, 0.5f, 1.6f);
            server.playSound(null, this.getX(), this.getY(), this.getZ(), OWSounds.MOLE_HURT.get(), SoundSource.NEUTRAL, 0.6f, 1.3f);
        }
        beginReturn(true);
    }

    private void beginLatch(LivingEntity target, Vec3 hit) {
        Vec3 dir = tossVelocity.normalize();
        DamageSource source = this.damageSources().mobAttack(this);
        boolean blocked = target.isDamageSourceBlocked(source);
        float damage = this.getCombatDamage() * Mth.lerp(tossCharge, Mole.TOSS_IMPACT_DAMAGE_MIN, Mole.TOSS_IMPACT_DAMAGE_MAX);
        target.hurt(source, damage);
        this.setPos(hit);
        if (blocked || !target.isAlive()) {
            this.setPos(hit.subtract(dir.scale(0.3)));
            bonk(this.blockPosition());
            return;
        }
        OWUtils.addVelocityResisted(this, target, dir.x * 0.25, 0.12, dir.z * 0.25);
        target.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,
                Mole.TOSS_LATCH_TICKS, 1, false, true));

        Vec3 offset = hit.subtract(target.position());
        double half = target.getBbWidth() * 0.5 + 0.08;
        Vec3 flat = new Vec3(offset.x, 0, offset.z);
        if (flat.lengthSqr() < 1.0e-4) flat = dir.scale(-1).multiply(1, 0, 1);
        flat = flat.normalize().scale(half);
        double height = Mth.clamp(offset.y, target.getBbHeight() * 0.35, target.getBbHeight() * 0.85);
        latchOffset = new Vec3(flat.x, height, flat.z).yRot(target.yBodyRot * Mth.DEG_TO_RAD);

        this.entityData.set(TOSS_TARGET, target.getId());
        this.entityData.set(TOSS_ORIGIN, latchOffset.toVector3f());
        setTossPhase(TOSS_LATCH);
        this.setPos(latchPoint(target, latchOffset));
        this.level().playSound(null, hit.x, hit.y, hit.z, SoundEvents.PLAYER_ATTACK_STRONG, SoundSource.NEUTRAL, 0.9f, 1.2f);
        this.level().playSound(null, hit.x, hit.y, hit.z, OWSounds.MOLE_AMBIENT.get(), SoundSource.NEUTRAL, 0.9f, 1.4f);
    }

    private void tickTossLatch() {
        if (!(this.level().getEntity(this.entityData.get(TOSS_TARGET)) instanceof LivingEntity target) || !target.isAlive()
                || tossTicks > Mole.TOSS_LATCH_TICKS) {
            beginReturn(false);
            return;
        }
        this.setPos(latchPoint(target, latchOffset));
        Vec3 toward = target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(this.position());
        faceAlong(toward);
        if (tossTicks % Mole.TOSS_SCRATCH_INTERVAL != 0) return;

        target.invulnerableTime = 0;
        target.hurt(this.damageSources().mobAttack(this), this.getCombatDamage() * Mole.TOSS_SCRATCH_DAMAGE);
        if (this.level() instanceof ServerLevel server) {
            server.sendParticles(OWSkinFx.tint(this, ParticleTypes.CRIT), this.getX(), this.getY() + 0.15, this.getZ(), 4, 0.12, 0.12, 0.12, 0.15);
        }
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.NEUTRAL, 0.45f,
                1.5f + this.random.nextFloat() * 0.3f);
    }

    public static Vec3 latchPoint(LivingEntity target, Vec3 localOffset) {
        return target.position().add(localOffset.yRot(-target.yBodyRot * Mth.DEG_TO_RAD));
    }

    private void beginReturn(boolean bonked) {
        MoleToss.Cell cell = tossCells.peekFirst();
        if (cell != null) clearCellCracks(cell);
        tossCells.clear();
        Player carrier = activeTossCarrier();
        if (getTossPhase() == TOSS_DRILL && carrier instanceof ServerPlayer player) senseOres(player);
        tossDug.clear();
        if (carrier == null) {
            landToss();
            return;
        }
        returnStart = this.position();
        double distance = returnStart.distanceTo(returnEnd(carrier));
        int duration = Mth.clamp(Mth.ceil(6 + distance * 1.1), Mole.TOSS_RETURN_MIN_TICKS, Mole.TOSS_RETURN_MAX_TICKS);
        if (bonked) duration += Mole.TOSS_BONK_TICKS / 2;
        this.entityData.set(TOSS_TARGET, -1);
        this.entityData.set(TOSS_DURATION, duration);
        this.entityData.set(TOSS_ORIGIN, returnStart.toVector3f());
        setTossPhase(TOSS_RETURN);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), OWSounds.MOLE_HOP.get(), SoundSource.NEUTRAL, 0.8f, 1.2f);
    }

    private void tickTossReturn(Player carrier) {
        int duration = Math.max(1, this.entityData.get(TOSS_DURATION));
        float t = Math.min(1f, tossTicks / (float) duration);
        Vec3 start = returnStart == null ? this.position() : returnStart;
        Vec3 previous = this.position();
        this.setPos(returnPoint(start, carrier, t));
        faceAlong(this.position().subtract(previous));
        if (t >= 1f) finishReturn(carrier);
    }

    public static Vec3 returnEnd(Player carrier) {
        return carrier.position().add(shoulderOffset(carrier.yBodyRot, carrier.getScale(), carrier.isCrouching() ? 1f : 0f));
    }

    public static Vec3 returnPoint(Vec3 start, Player carrier, float t) {
        Vec3 end = returnEnd(carrier);
        double height = 0.7 + start.distanceTo(end) * 0.08;
        return start.lerp(end, smooth(t)).add(0, height * 4.0 * t * (1.0 - t), 0);
    }

    private void finishReturn(Player carrier) {
        endTossState(carrier);
        this.entityData.set(TOSS_COOLDOWN, Mole.TOSS_COOLDOWN_TICKS);
        if (carrier.getPassengers().isEmpty() && this.startRiding(carrier, true)) {
            syncPassengersToCarrier(carrier);
            shakeOffHunters();
            deliverTossLoot(carrier);
            this.level().playSound(null, carrier.getX(), carrier.getY(), carrier.getZ(),
                    SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.NEUTRAL, 0.7f, (float) OWUtils.generateRandomInterval(1.2, 1.4));
            return;
        }
        this.setPos(carrier.position());
        dropTossLoot(carrier.position());
    }

    private void landToss() {
        Player carrier = this.level().getEntity(getTossCarrierId()) instanceof Player player ? player : null;
        endTossState(carrier);
        this.entityData.set(TOSS_COOLDOWN, Mole.TOSS_COOLDOWN_TICKS);
        for (int i = 0; i < 8 && !this.level().noCollision(this); i++) this.setPos(this.getX(), Math.floor(this.getY()) + 1.0, this.getZ());
        this.setDeltaMovement(0, -0.1, 0);
        dropTossLoot(this.position());
    }

    private void endTossState(@Nullable Player carrier) {
        if (carrier != null) net.tiew.operationWild.entity.OWCarriedCompanions.clearAway(carrier, this);
        MoleToss.Cell cell = tossCells.peekFirst();
        if (cell != null) clearCellCracks(cell);
        tossCells.clear();
        returnStart = null;
        drillFrom = null;
        tossTicks = 0;
        this.noPhysics = false;
        this.setNoGravity(false);
        this.setXRot(0f);
        this.entityData.set(TOSS_TARGET, -1);
        this.entityData.set(TOSS_CARRIER, -1);
        this.entityData.set(TOSS_PHASE, TOSS_NONE);
        carryCooldown = CARRY_TOGGLE_COOLDOWN;
        moundsTicks = 0;
        moundTargetId = -1;
        moundSurfaceTicks = 0;
        moundHits.clear();
        diveStart = null;
        diveEnd = null;
    }

    private void addTossLoot(ItemStack drop) {
        if (drop.isEmpty()) return;
        ItemStack remaining = drop.copy();
        for (ItemStack stack : tossLoot) {
            if (!ItemStack.isSameItemSameComponents(stack, remaining) || stack.getCount() >= stack.getMaxStackSize()) continue;
            int moved = Math.min(remaining.getCount(), stack.getMaxStackSize() - stack.getCount());
            stack.grow(moved);
            remaining.shrink(moved);
            if (remaining.isEmpty()) return;
        }
        tossLoot.add(remaining);
    }

    private void deliverTossLoot(Player carrier) {
        if (tossXp > 0 && this.level() instanceof ServerLevel server) {
            net.minecraft.world.entity.ExperienceOrb.award(server, carrier.position(), tossXp);
        }
        tossXp = 0;
        if (tossLoot.isEmpty()) return;

        for (ItemStack stack : tossLoot) {
            ItemStack copy = stack.copy();
            carrier.getInventory().add(copy);
            if (!copy.isEmpty()) carrier.drop(copy, false);
        }
        tossLoot.clear();

        this.level().playSound(null, carrier.getX(), carrier.getY(), carrier.getZ(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.5f,
                (float) OWUtils.generateRandomInterval(1.1, 1.5));
    }

    private void dropTossLoot(Vec3 at) {
        if (!this.level().isClientSide() && tossXp > 0 && this.level() instanceof ServerLevel server) {
            net.minecraft.world.entity.ExperienceOrb.award(server, at, tossXp);
        }
        tossXp = 0;
        for (ItemStack stack : tossLoot) {
            if (stack.isEmpty()) continue;
            ItemEntity item = new ItemEntity(this.level(), at.x, at.y + 0.3, at.z, stack.copy());
            item.setDefaultPickUpDelay();
            this.level().addFreshEntity(item);
        }
        tossLoot.clear();
    }

    private void faceAlong(Vec3 direction) {
        double horizontal = direction.horizontalDistance();
        if (direction.lengthSqr() < 1.0e-6) return;
        float yaw = horizontal < 1.0e-4 ? this.getYRot() : (float) (Mth.atan2(direction.z, direction.x) * Mth.RAD_TO_DEG) - 90f;
        float pitch = (float) -(Mth.atan2(direction.y, horizontal) * Mth.RAD_TO_DEG);
        this.setYRot(yaw);
        this.setXRot(pitch);
        this.yBodyRot = yaw;
        this.setYHeadRot(yaw);
    }

    private boolean usesClientTossMotion() {
        int phase = getTossPhase();
        return phase == TOSS_FLIGHT || phase == TOSS_LATCH || phase == TOSS_RETURN || phase == TOSS_DIVE;
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        if (this.level().isClientSide() && usesClientTossMotion()) return;
        super.lerpTo(x, y, z, yRot, xRot, steps);
    }

    private void tickTossClient() {
        int phase = getTossPhase();
        Player carrier = this.level().getEntity(getTossCarrierId()) instanceof Player player ? player : null;
        if (phase != lastTossPhase) {
            onClientTossPhase(phase, carrier);
            lastTossPhase = phase;
        }
        if (isTossing() && carrier != null) net.tiew.operationWild.entity.OWCarriedCompanions.markAway(carrier, this);

        tossSpinO = tossSpin;
        if (!isTossing() || this.isPassenger()) {
            tossSpin = 0f;
            tossSpinO = 0f;
            return;
        }
        clientTossTicks++;
        int surfaceCount = this.entityData.get(TOSS_SURFACE);
        if (surfaceCount != lastSurfaceCount) {
            lastSurfaceCount = surfaceCount;
            surfaceClientTicks = 0;
        } else if (surfaceClientTicks < Mole.MOUNDS_SURFACE_TICKS) {
            surfaceClientTicks++;
        }

        switch (phase) {
            case TOSS_FLIGHT -> {
                tossSpin += TOSS_SPIN_PER_TICK;
                if (clientFlightPos == null || clientFlightVel == null) return;
                if (!clientFlightStopped) {
                    HitResult hit = carrier == null ? null : MoleToss.stepHit(this.level(), this, carrier, clientFlightPos, clientFlightVel);
                    if (hit != null) {
                        clientFlightPos = hit.getLocation().subtract(clientFlightVel.normalize().scale(0.2));
                        clientFlightStopped = true;
                    } else {
                        clientFlightPos = clientFlightPos.add(clientFlightVel);
                        faceAlong(clientFlightVel);
                        clientFlightVel = MoleToss.nextVelocity(this.level(), clientFlightPos, clientFlightVel);
                    }
                }
                this.setPos(clientFlightPos);
            }
            case TOSS_LATCH -> {
                if (this.level().getEntity(this.entityData.get(TOSS_TARGET)) instanceof LivingEntity target) {
                    this.setPos(latchPoint(target, new Vec3(this.entityData.get(TOSS_ORIGIN))));
                    faceAlong(target.position().add(0, target.getBbHeight() * 0.5, 0).subtract(this.position()));
                }
            }
            case TOSS_DIVE -> {
                tossSpin += TOSS_SPIN_PER_TICK;
                float t = Math.min(1f, clientTossTicks / (float) Math.max(1, this.entityData.get(TOSS_DURATION)));
                Vec3 previous = this.position();
                this.setPos(diveArc(new Vec3(this.entityData.get(TOSS_ORIGIN)), new Vec3(this.entityData.get(TOSS_VELOCITY)), t));
                faceAlong(this.position().subtract(previous));
            }
            case TOSS_RETURN -> {
                if (carrier == null) return;
                int duration = Math.max(1, this.entityData.get(TOSS_DURATION));
                float t = Math.min(1f, clientTossTicks / (float) duration);
                tossSpin = Mth.lerp(smooth(t), clientSpinFrom, clientSpinTo);
                Vec3 previous = this.position();
                this.setPos(returnPoint(new Vec3(this.entityData.get(TOSS_ORIGIN)), carrier, t));
                faceAlong(this.position().subtract(previous));
            }
            default -> { }
        }
    }

    private void onClientTossPhase(int phase, @Nullable Player carrier) {
        clientTossTicks = 0;
        if (phase == TOSS_FLIGHT) {
            clientFlightPos = new Vec3(this.entityData.get(TOSS_ORIGIN));
            clientFlightVel = new Vec3(this.entityData.get(TOSS_VELOCITY));
            clientFlightStopped = false;
            this.lerpSteps = 0;
            this.setPos(clientFlightPos);
            faceAlong(clientFlightVel);
            this.setOldPosAndRot();
            tossSpin = 0f;
            tossSpinO = 0f;
        } else if (phase == TOSS_LATCH || phase == TOSS_RETURN) {
            this.lerpSteps = 0;
        } else if (phase == TOSS_DIVE) {
            this.lerpSteps = 0;
            this.setPos(new Vec3(this.entityData.get(TOSS_ORIGIN)));
            this.setOldPosAndRot();
            tossSpin = 0f;
            tossSpinO = 0f;
        }
        if (phase == TOSS_BURROW) {
            tossSpin = 0f;
            tossSpinO = 0f;
            lastSurfaceCount = this.entityData.get(TOSS_SURFACE);
            surfaceClientTicks = Mole.MOUNDS_SURFACE_TICKS;
        }
        if (phase == TOSS_DRILL || phase == TOSS_LATCH) {
            tossSpin = 0f;
            tossSpinO = 0f;
        }
        if (phase == TOSS_RETURN) {
            clientSpinFrom = tossSpin;
            clientSpinTo = (float) Math.ceil((tossSpin + 540f) / 360f) * 360f;
        }
        if (phase == TOSS_NONE && lastTossPhase >= TOSS_FLIGHT) {
            clientFlightPos = null;
            clientFlightVel = null;
            this.setXRot(0f);
            if (carrier != null) net.tiew.operationWild.entity.OWCarriedCompanions.clearAway(carrier, this);
        }
    }

    public float tossSpin(float partialTicks) {
        return Mth.lerp(partialTicks, tossSpinO, tossSpin);
    }

    // ------------ CHAMP DE TAUPINIÈRES ------------

    public boolean activateMolehills() {
        if (this.level().isClientSide()) return false;
        Player carrier = getCarrier();
        if (carrier == null || !this.isTame() || this.isInResurrection() || isClimbing()) return false;
        if (getUltimateKillCount() < ULTIMATE_KILLS_REQUIRED) return false;
        int phase = getTossPhase();
        if (phase == TOSS_CHARGING) cancelTossCharge();
        else if (phase != TOSS_NONE) return false;
        if (pickMoundTarget(carrier) == null) return false;
        Vec3 landing = diveLanding(carrier);
        if (landing == null) return false;

        setUltimateKillCount(0);
        Vec3 origin = returnEnd(carrier);
        dropHeldFind();
        resetBurrow();
        this.stopRiding();
        syncPassengersToCarrier(carrier);

        tossCells.clear();
        tossXp = 0;
        moundsTicks = Mole.MOUNDS_DURATION_TICKS;
        moundTargetId = -1;
        moundChaseTicks = 0;
        moundIdleTicks = 0;
        moundSurfaceTicks = 0;
        moundHits.clear();
        diveStart = origin;
        diveEnd = landing;
        this.noPhysics = true;
        this.setNoGravity(true);
        this.setDeltaMovement(Vec3.ZERO);
        this.fallDistance = 0f;
        this.setPos(origin);
        faceAlong(landing.subtract(origin));
        this.entityData.set(TOSS_CARRIER, carrier.getId());
        this.entityData.set(TOSS_TARGET, -1);
        this.entityData.set(TOSS_ORIGIN, origin.toVector3f());
        this.entityData.set(TOSS_VELOCITY, landing.toVector3f());
        this.entityData.set(TOSS_DURATION, Mole.MOUNDS_DIVE_TICKS);
        setTossPhase(TOSS_DIVE);
        net.tiew.operationWild.entity.OWCarriedCompanions.markAway(carrier, this);

        this.level().playSound(null, origin.x, origin.y, origin.z, OWSounds.MOLE_TOSS.get(), SoundSource.PLAYERS, 0.8f, 1.2f);
        this.level().playSound(null, origin.x, origin.y, origin.z, OWSounds.MOLE_AMBIENT.get(), SoundSource.NEUTRAL, 1.0f, 1.45f);
        return true;
    }

    public static Vec3 diveArc(Vec3 start, Vec3 end, float t) {
        return start.lerp(end, t).add(0, 0.9 * 4.0 * t * (1.0 - t), 0);
    }

    private @Nullable Vec3 diveLanding(Player carrier) {
        float yaw = carrier.getYRot() * Mth.DEG_TO_RAD;
        Vec3 forward = new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw));
        Vec3 ahead = carrier.position().add(forward.scale(Mole.MOUNDS_DIVE_DISTANCE));
        double top = groundTop(ahead.x, ahead.z, carrier.getY());
        if (!Double.isNaN(top)) return new Vec3(ahead.x, top, ahead.z);
        top = groundTop(carrier.getX(), carrier.getZ(), carrier.getY());
        return Double.isNaN(top) ? null : new Vec3(carrier.getX(), top, carrier.getZ());
    }

    private double groundTop(double x, double z, double nearY) {
        int baseY = Mth.floor(nearY);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int y = baseY + 2; y >= baseY - 4; y--) {
            cursor.set(Mth.floor(x), y, Mth.floor(z));
            BlockState ground = this.level().getBlockState(cursor);
            if (!ground.isFaceSturdy(this.level(), cursor, Direction.UP)) continue;
            BlockPos above = cursor.above();
            BlockState air = this.level().getBlockState(above);
            if (!air.getCollisionShape(this.level(), above).isEmpty() || !air.getFluidState().isEmpty()) continue;
            return y + 1.0;
        }
        return Double.NaN;
    }

    private boolean isMoundEnemy(LivingEntity candidate, Player carrier) {
        if (!MoleToss.isTarget(this, carrier, candidate)) return false;
        if (candidate instanceof net.minecraft.world.entity.monster.Enemy) return true;
        if (candidate instanceof Mob mob && (mob.getTarget() == carrier || mob.getTarget() == this)) return true;
        return candidate == carrier.getLastHurtMob() || candidate.getLastHurtByMob() == carrier;
    }

    private boolean isMoundReachable(LivingEntity candidate, Player carrier) {
        double dx = candidate.getX() - carrier.getX();
        double dz = candidate.getZ() - carrier.getZ();
        if (dx * dx + dz * dz > Mole.MOUNDS_RADIUS * Mole.MOUNDS_RADIUS) return false;
        return !Double.isNaN(groundTop(candidate.getX(), candidate.getZ(), candidate.getY()));
    }

    private @Nullable LivingEntity pickMoundTarget(Player carrier) {
        AABB area = carrier.getBoundingBox().inflate(Mole.MOUNDS_RADIUS, 5.0, Mole.MOUNDS_RADIUS);
        LivingEntity best = null;
        int bestHits = Integer.MAX_VALUE;
        double bestDistance = Double.MAX_VALUE;
        for (LivingEntity candidate : this.level().getEntitiesOfClass(LivingEntity.class, area, e -> e.isAlive() && e != this)) {
            if (!isMoundEnemy(candidate, carrier) || !isMoundReachable(candidate, carrier)) continue;
            int hits = moundHits.getOrDefault(candidate.getId(), 0);
            double distance = candidate.distanceToSqr(this);
            if (hits < bestHits || hits == bestHits && distance < bestDistance) {
                best = candidate;
                bestHits = hits;
                bestDistance = distance;
            }
        }
        return best;
    }

    private void tickMoundDive() {
        Vec3 start = diveStart == null ? this.position() : diveStart;
        Vec3 end = diveEnd == null ? this.position() : diveEnd;
        float t = Math.min(1f, tossTicks / (float) Mole.MOUNDS_DIVE_TICKS);
        Vec3 previous = this.position();
        this.setPos(diveArc(start, end, t));
        faceAlong(this.position().subtract(previous));
        if (t >= 1f) beginMoundBurrow(end);
    }

    private void beginMoundBurrow(Vec3 at) {
        this.setPos(at);
        this.setXRot(0f);
        burstMound(at, true);
        playGroundSound(OWSounds.MOLE_DIG.get(), 1.0f, 1.2f);
        setTossPhase(TOSS_BURROW);
    }

    private void tickMoundBurrow(Player carrier) {
        moundsTicks--;
        if (moundSurfaceTicks > 0 && --moundSurfaceTicks > 0) return;
        if (moundsTicks <= 0) {
            endMolehills();
            return;
        }

        LivingEntity target = this.level().getEntity(moundTargetId) instanceof LivingEntity living
                && living.isAlive() && isMoundEnemy(living, carrier) && isMoundReachable(living, carrier) ? living : null;
        if (target == null || moundChaseTicks > Mole.MOUNDS_MAX_CHASE_TICKS) {
            LivingEntity previous = target;
            target = pickMoundTarget(carrier);
            if (target == previous && moundChaseTicks > Mole.MOUNDS_MAX_CHASE_TICKS) target = null;
            moundTargetId = target == null ? -1 : target.getId();
            moundChaseTicks = 0;
        }

        if (target == null) {
            moundIdleTicks++;
            if (moundIdleTicks > Mole.MOUNDS_IDLE_END_TICKS) {
                endMolehills();
                return;
            }
            Vec3 home = carrier.position();
            if (this.position().subtract(home).horizontalDistanceSqr() > 2.25) tunnelToward(home, carrier.getY());
            return;
        }

        moundIdleTicks = 0;
        moundChaseTicks++;
        double remaining = tunnelToward(target.position(), target.getY());
        if (remaining > 0.6 || !target.onGround()) return;
        erupt(target);
    }

    private double tunnelToward(Vec3 goal, double nearY) {
        Vec3 flat = new Vec3(goal.x - this.getX(), 0, goal.z - this.getZ());
        double distance = flat.length();
        if (distance < 1.0e-4) return 0;
        double step = Math.min(distance, Mole.MOUNDS_TUNNEL_SPEED);
        Vec3 next = this.position().add(flat.scale(step / distance));
        double top = groundTop(next.x, next.z, nearY);
        this.setPos(next.x, Double.isNaN(top) ? this.getY() : top, next.z);
        faceAlong(flat);
        this.setXRot(0f);
        tunnelTrail();
        return distance - step;
    }

    private void tunnelTrail() {
        if (!(this.level() instanceof ServerLevel server)) return;
        BlockPos below = BlockPos.containing(this.getX(), this.getY() - 0.5, this.getZ());
        BlockState ground = server.getBlockState(below);
        if (ground.isAir()) return;
        server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), this.getX(), this.getY() + 0.05, this.getZ(), 4, 0.18, 0.04, 0.18, 0.05);
        if (tossTicks % 3 == 0) {
            SoundType sound = ground.getSoundType(server, below, this);
            server.playSound(null, this.getX(), this.getY(), this.getZ(), sound.getStepSound(), SoundSource.NEUTRAL, sound.getVolume() * 0.55f,
                    sound.getPitch() * (0.7f + this.random.nextFloat() * 0.15f));
        }
    }

    private void erupt(LivingEntity target) {
        Vec3 at = this.position();
        DamageSource source = this.damageSources().mobAttack(this);
        target.hurt(source, this.getCombatDamage() * Mole.MOUNDS_DAMAGE);
        Vec3 push = target.position().subtract(at).multiply(1, 0, 1);
        if (push.lengthSqr() > 1.0e-4) push = push.normalize().scale(0.12);
        OWUtils.launchResisted(this, target, push.x, Mole.MOUNDS_LAUNCH, push.z);
        target.hurtMarked = true;
        target.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,
                Mole.MOUNDS_SLOW_TICKS, 1, false, true));
        moundHits.merge(target.getId(), 1, Integer::sum);
        moundTargetId = -1;
        moundChaseTicks = 0;

        burstMound(at, false);
        moundSurfaceTicks = Mole.MOUNDS_SURFACE_TICKS;
        this.entityData.set(TOSS_SURFACE, this.entityData.get(TOSS_SURFACE) + 1);
        faceAlong(target.position().subtract(at).multiply(1, 0, 1));
        this.setXRot(-30f);
        this.level().playSound(null, at.x, at.y, at.z, OWSounds.MOLE_AMBIENT.get(), SoundSource.NEUTRAL, 0.8f, 1.5f);
    }

    private void burstMound(Vec3 at, boolean quiet) {
        if (!(this.level() instanceof ServerLevel server)) return;
        BlockPos below = BlockPos.containing(at.x, at.y - 0.5, at.z);
        BlockState ground = server.getBlockState(below);
        BlockState mound = ground.is(BlockTags.DIRT) || ground.isAir() || !ground.isCollisionShapeFullBlock(server, below)
                ? Blocks.DIRT.defaultBlockState() : ground;
        BlockState dust = ground.isAir() ? mound : ground;
        server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, dust), at.x, at.y + 0.3, at.z, quiet ? 14 : 30, 0.3, 0.25, 0.3, 0.22);
        server.sendParticles(OWSkinFx.tint(this, ParticleTypes.POOF), at.x, at.y + 0.2, at.z, quiet ? 2 : 5, 0.25, 0.1, 0.25, 0.02);
        SoundType sound = dust.getSoundType(server, below, this);
        server.playSound(null, at.x, at.y, at.z, sound.getBreakSound(), SoundSource.NEUTRAL, sound.getVolume() * (quiet ? 0.8f : 1.1f), sound.getPitch() * 0.8f);
        if (!quiet) server.playSound(null, at.x, at.y, at.z, SoundEvents.ROOTED_DIRT_BREAK, SoundSource.NEUTRAL, 1.0f, 0.7f);
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayersTrackingEntityAndSelf(this,
                new net.tiew.operationWild.networking.packets.to_client.MoleMoundPacket(at, net.minecraft.world.level.block.Block.getId(mound)));
    }

    private void endMolehills() {
        Vec3 at = this.position();
        burstMound(at, true);
        playGroundSound(OWSounds.MOLE_EMERGE.get(), 0.9f, 1.2f);
        moundsTicks = 0;
        moundTargetId = -1;
        moundSurfaceTicks = 0;
        moundHits.clear();
        beginReturn(false);
    }

    public boolean isMoundHidden() {
        return getTossPhase() == TOSS_BURROW && surfaceClientTicks >= Mole.MOUNDS_SURFACE_TICKS;
    }

    public float moundSurfaceOffset(float partialTicks) {
        if (getTossPhase() != TOSS_BURROW) return 0f;
        float progress = Mth.clamp((surfaceClientTicks + partialTicks) / Mole.MOUNDS_SURFACE_TICKS, 0f, 1f);
        float rise = smooth(Mth.clamp(progress / 0.3f, 0f, 1f));
        float sink = smooth(Mth.clamp((progress - 0.65f) / 0.35f, 0f, 1f));
        return -0.7f * (1f - rise + sink);
    }

    // ------------ PORTAGE SUR L'ÉPAULE ------------

    @Override
    public boolean requiresSaddleToRide() {
        return false;
    }

    @Override
    public Item acceptSaddle() {
        return Items.AIR;
    }

    @Override
    protected double followOwnerSpeedFactor() {
        return 11;
    }

    @Override
    public boolean canFollowOwner(LivingEntity owner) {
        return !isBurrowBusy() && !isTossing() && super.canFollowOwner(owner);
    }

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

        if (player.isSteppingCarefully()) return super.mobInteract(player, hand);
        if (!stack.isEmpty()) return super.mobInteract(player, hand);
        if (carryCooldown > 0 || isClimbing()) return InteractionResult.PASS;
        if (!this.hasTribePermission(player, net.tiew.operationWild.team.OWTribePermission.CONTROL)) return InteractionResult.PASS;
        if (!player.getPassengers().isEmpty()) return InteractionResult.PASS;

        if (isNapping() || isSleeping()) {
            setNap(false);
            setSleeping(false);
        }

        if (isBurrowBusy()) {
            if (getBurrowPhase() != BURROW_EMERGING) surface(false, false, false);
            climbAfterEmergeCarrierId = player.getId();
            return InteractionResult.SUCCESS;
        }

        return beginClimb(player) ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    private void handleClimbAfterEmerge() {
        if (climbAfterEmergeCarrierId < 0 || isBurrowBusy()) return;
        int id = climbAfterEmergeCarrierId;
        climbAfterEmergeCarrierId = -1;
        if (!(this.level().getEntity(id) instanceof Player carrier) || !carrier.isAlive()) return;
        if (!carrier.getPassengers().isEmpty() || this.distanceTo(carrier) > CARRIER_RESTORE_RANGE) return;
        beginClimb(carrier);
    }

    private boolean beginClimb(Player carrier) {
        dropHeldFind();
        this.setSitting(false);
        this.getNavigation().stop();
        this.setTarget(null);
        if (this.isCombo()) {
            resetCombo(0);
            actualAttackNumber = 0;
        }
        this.setDeltaMovement(Vec3.ZERO);
        this.noPhysics = true;
        this.climbStart = this.position();
        this.climbCarrierId = carrier.getId();
        this.entityData.set(CLIMB_MOUNTING, true);
        this.entityData.set(CLIMB_TIMER, CLIMB_TICKS);
        carryCooldown = CARRY_TOGGLE_COOLDOWN + CLIMB_TICKS;

        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                OWSounds.MOLE_CLIMB.get(), SoundSource.NEUTRAL, 0.8f, (float) OWUtils.generateRandomInterval(1.0, 1.15));
        return true;
    }

    private void handleCarrierClimb() {
        int remaining = this.entityData.get(CLIMB_TIMER);
        if (remaining <= 0) return;

        boolean mounting = this.entityData.get(CLIMB_MOUNTING);
        Player carrier = this.level().getEntity(climbCarrierId) instanceof Player player && player.isAlive() ? player : null;
        if (mounting && carrier == null) {
            abortClimb();
            return;
        }

        int total = mounting ? CLIMB_TICKS : HOP_TICKS;
        this.entityData.set(CLIMB_TIMER, --remaining);
        float progress = 1f - remaining / (float) total;
        Vec3 from = climbStart == null ? this.position() : climbStart;

        if (mounting) {
            this.setPos(climbCurve(from, carrier, progress, this.crouchAmount));
            double dx = carrier.getX() - this.getX(), dz = carrier.getZ() - this.getZ();
            float toward = dx * dx + dz * dz > 1.0e-4 ? (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90f : this.getYRot();
            float settle = Mth.clamp((progress - 0.78f) / 0.22f, 0f, 1f);
            this.setYRot(Mth.rotLerp(settle, toward, carrier.yBodyRot));
            if (remaining % 5 == 0 && progress > 0.2f && progress < 0.85f) {
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                        OWSounds.MOLE_CLIMB.get(), SoundSource.NEUTRAL, 0.45f, (float) OWUtils.generateRandomInterval(1.15, 1.4));
            }
        } else {
            Vec3 to = hopTarget == null ? this.position() : hopTarget;
            double eased = progress * progress * (3 - 2 * progress);
            double arc = 0.55 * 4.0 * progress * (1 - progress);
            this.setPos(from.lerp(to, eased).add(0, arc * (1 - progress * 0.5), 0));
        }
        this.yBodyRot = this.getYRot();
        this.setYHeadRot(this.getYRot());

        if (remaining > 0) return;

        abortClimb();
        if (!mounting) {
            this.setDeltaMovement(0, -0.1, 0);
            BlockState ground = groundState();
            if (this.level() instanceof ServerLevel server && !ground.isAir()) {
                server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), this.getX(), this.getY() + 0.05, this.getZ(),
                        10, 0.2, 0.05, 0.2, 0.12);
            }
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(), OWSounds.MOLE_HOP.get(), SoundSource.NEUTRAL, 0.9f, 1.1f);
            return;
        }
        if (!carrier.getPassengers().isEmpty()) return;
        if (!this.startRiding(carrier, true)) return;

        syncPassengersToCarrier(carrier);
        shakeOffHunters();
        this.level().playSound(null, carrier.getX(), carrier.getY(), carrier.getZ(),
                SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.NEUTRAL, 0.7f, (float) OWUtils.generateRandomInterval(1.2, 1.4));
        this.level().playSound(null, carrier.getX(), carrier.getY(), carrier.getZ(),
                OWSounds.MOLE_AMBIENT.get(), SoundSource.NEUTRAL, 0.6f, 1.2f);
    }

    private static Vec3 climbCurve(Vec3 from, Player carrier, float progress, float crouch) {
        float yaw = carrier.yBodyRot * Mth.DEG_TO_RAD;
        Vec3 right = new Vec3(-Mth.cos(yaw), 0, -Mth.sin(yaw));
        Vec3 back = new Vec3(Mth.sin(yaw), 0, -Mth.cos(yaw));
        Vec3 foot = carrier.position().add(right.scale(0.32)).add(back.scale(0.12));
        Vec3 shoulder = carrier.position().add(shoulderOffset(carrier.yBodyRot, carrier.getScale(), crouch));

        if (progress < 0.22f) {
            float t = progress / 0.22f;
            float eased = t * t * (3f - 2f * t);
            Vec3 ground = new Vec3(foot.x, from.y, foot.z);
            return from.lerp(ground, eased).add(0, 0.12 * Mth.sin(t * Mth.PI * 3f) * (1f - t), 0);
        }
        if (progress < 0.8f) {
            float t = (progress - 0.22f) / 0.58f;
            double climbY = Mth.lerp(t * t * (3f - 2f * t), foot.y, shoulder.y - 0.25);
            double wiggle = 0.05 * Mth.sin(t * Mth.PI * 7f);
            Vec3 side = right.scale(0.32 + wiggle).add(back.scale(0.12 - 0.08 * t));
            return new Vec3(carrier.getX() + side.x, climbY, carrier.getZ() + side.z);
        }
        float t = (progress - 0.8f) / 0.2f;
        Vec3 top = carrier.position().add(right.scale(0.32)).add(back.scale(0.04)).add(0, shoulder.y - carrier.getY() - 0.25, 0);
        double hop = 0.22 * 4.0 * t * (1 - t);
        return top.lerp(shoulder, t * t * (3f - 2f * t)).add(0, hop, 0);
    }

    private void abortClimb() {
        this.entityData.set(CLIMB_TIMER, 0);
        this.noPhysics = false;
        this.climbStart = null;
        this.hopTarget = null;
        this.climbCarrierId = -1;
    }

    public float climbProgress(float partialTicks) {
        int timer = this.entityData.get(CLIMB_TIMER);
        if (timer <= 0) return 0f;
        int total = isClimbMounting() ? CLIMB_TICKS : HOP_TICKS;
        return Mth.clamp(1f - (timer - partialTicks) / total, 0f, 1f);
    }

    public float climbPitchDegrees(float partialTicks) {
        if (this.entityData.get(CLIMB_TIMER) <= 0) return 0f;
        float progress = climbProgress(partialTicks);
        if (isClimbMounting()) {
            float up = smooth(Mth.clamp((progress - 0.16f) / 0.1f, 0f, 1f));
            float down = smooth(Mth.clamp((progress - 0.78f) / 0.16f, 0f, 1f));
            return -82f * up * (1f - down);
        }
        float dive = smooth(Mth.clamp(progress / 0.45f, 0f, 1f));
        float land = smooth(Mth.clamp((progress - 0.7f) / 0.3f, 0f, 1f));
        return 58f * dive * (1f - land);
    }

    public float climbScaleBlend(float partialTicks) {
        if (isTossing()) return 1f;
        int timer = this.entityData.get(CLIMB_TIMER);
        if (timer <= 0) return isCarried() ? 1f : 0f;
        float progress = climbProgress(partialTicks);
        if (isClimbMounting()) return smooth(Mth.clamp((progress - 0.25f) / 0.75f, 0f, 1f));
        return 1f - smooth(Mth.clamp(progress / 0.8f, 0f, 1f));
    }

    private static float smooth(float t) {
        return t * t * (3f - 2f * t);
    }

    public boolean isClimbMounting() {
        return this.entityData.get(CLIMB_MOUNTING);
    }

    private void handleCarrierRestore() {
        if (pendingCarrier == null) return;

        if (isCarried() || ++pendingCarrierTicks > CARRIER_RESTORE_TIMEOUT) {
            pendingCarrier = null;
            pendingCarrierTicks = 0;
            return;
        }

        Player carrier = this.level().getPlayerByUUID(pendingCarrier);
        if (carrier == null || carrier.isRemoved()) return;
        if (this.distanceTo(carrier) > CARRIER_RESTORE_RANGE) return;
        if (!carrier.getPassengers().isEmpty()) return;

        pendingCarrier = null;
        pendingCarrierTicks = 0;
        resetBurrow();
        if (this.startRiding(carrier, true)) {
            syncPassengersToCarrier(carrier);
            shakeOffHunters();
            deliverTossLoot(carrier);
        }
    }

    @Override
    public void dismountFromCarrier() {
        if (isTossing()) {
            recallToss();
            return;
        }
        if (getTossPhase() == TOSS_CHARGING) cancelTossCharge();
        Player carrier = getCarrier();
        this.entityData.set(SNIFF_TIMER, 0);
        Vec3 start = carrier == null ? this.position()
                : carrier.position().add(shoulderOffset(carrier.yBodyRot, carrier.getScale(), this.crouchAmount));
        this.stopRiding();
        carryCooldown = CARRY_TOGGLE_COOLDOWN + HOP_TICKS;
        napCooldown = NAP_COOLDOWN_AFTER_DISMOUNT;

        if (carrier == null) return;
        syncPassengersToCarrier(carrier);

        float yaw = carrier.yBodyRot * Mth.DEG_TO_RAD;
        Vec3 ahead = new Vec3(carrier.getX() - Mth.sin(yaw) * HOP_DISTANCE - Mth.cos(yaw) * 0.5, carrier.getY(),
                carrier.getZ() + Mth.cos(yaw) * HOP_DISTANCE - Mth.sin(yaw) * 0.5);
        boolean free = this.level().noCollision(this, this.getDimensions(this.getPose()).makeBoundingBox(ahead));
        this.hopTarget = free ? ahead : carrier.position();
        this.climbStart = start;
        this.climbCarrierId = carrier.getId();
        this.setPos(start);
        this.setYRot(carrier.yBodyRot);
        this.setDeltaMovement(Vec3.ZERO);
        this.noPhysics = true;
        this.entityData.set(CLIMB_MOUNTING, false);
        this.entityData.set(CLIMB_TIMER, HOP_TICKS);

        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                OWSounds.MOLE_CLIMB.get(), SoundSource.NEUTRAL, 0.7f, 1.3f);
    }

    private static void syncPassengersToCarrier(Player carrier) {
        if (carrier instanceof ServerPlayer serverPlayer) {
            serverPlayer.connection.send(new ClientboundSetPassengersPacket(serverPlayer));
        }
    }

    public static Vec3 shoulderOffset(float yawDegrees, double scale, float crouch) {
        float yaw = yawDegrees * Mth.DEG_TO_RAD;
        double rightX = -Mth.cos(yaw);
        double rightZ = -Mth.sin(yaw);
        double forwardX = -Mth.sin(yaw);
        double forwardZ = Mth.cos(yaw);

        double side = SHOULDER_SIDE_OFFSET * scale;
        double forward = SHOULDER_FORWARD_OFFSET * scale + CROUCH_FORWARD * crouch;

        return new Vec3(
                rightX * side + forwardX * forward,
                (SHOULDER_HEIGHT_OFFSET - CROUCH_DROP * crouch) * scale,
                rightZ * side + forwardZ * forward);
    }

    @Override
    public boolean isCarried() {
        return this.getVehicle() instanceof Player;
    }

    public boolean isClimbing() {
        return this.entityData.get(CLIMB_TIMER) > 0;
    }

    public @Nullable Player getCarrier() {
        return this.getVehicle() instanceof Player player ? player : null;
    }

    @Override
    public boolean canStartNap() {
        return napCooldown <= 0 && !isClimbing() && !isCarried() && !isBurrowBusy() && !isTossing();
    }

    @Override
    public void rideTick() {
        super.rideTick();

        Player carrier = getCarrier();
        if (carrier == null) return;

        this.getNavigation().stop();

        this.crouchAmountO = this.crouchAmount;
        this.crouchAmount += ((carrier.isCrouching() ? 1f : 0f) - this.crouchAmount) * CROUCH_BLEND;

        Vec3 offset = shoulderOffset(carrier.yBodyRot, carrier.getScale(), this.crouchAmount);
        this.setPos(carrier.getX() + offset.x, carrier.getY() + offset.y, carrier.getZ() + offset.z);
        this.setYRot(carrier.yBodyRot);
        this.yBodyRot = carrier.yBodyRot;
        this.setYHeadRot(carrier.yHeadRot);
        this.fallDistance = 0f;
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target != null && (isCarried() || isClimbing() || isNapping() || isSedatedFleeing() || isBurrowBusy() || isTossing())) return;
        super.setTarget(target);
    }

    @Override
    public boolean hurt(DamageSource damageSource, float amount) {
        if (isTossing() && !damageSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        if (isCarried() && isShieldedWhileCarried(damageSource)) return false;
        if (isBurrowed() && !damageSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && !damageSource.is(DamageTypeTags.IS_EXPLOSION)) {
            if (!this.level().isClientSide() && damageSource.getEntity() instanceof LivingEntity attacker) this.setLastHurtByMob(attacker);
            return false;
        }
        if (!this.isTame() && this.isSitting()) this.setSitting(false);
        return super.hurt(damageSource, amount);
    }

    private boolean isShieldedWhileCarried(DamageSource source) {
        if (source.is(DamageTypeTags.IS_EXPLOSION) || source.is(DamageTypeTags.IS_PROJECTILE)) return false;
        return source.getDirectEntity() instanceof LivingEntity;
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
        return !isCarried() && !isBurrowed() && !isTossing() && super.isPushable();
    }

    @Override
    public boolean isPickable() {
        return !isCarried() && !isTossing() && super.isPickable();
    }

    @Override
    public boolean canBeHitByProjectile() {
        return this.isAlive() && !isCarried() && !isBurrowed() && !isTossing();
    }

    @Override
    public boolean canBeSeenAsEnemy() {
        return !isCarried() && !isBurrowed() && !isTossing() && super.canBeSeenAsEnemy();
    }

    private void shakeOffHunters() {
        for (Mob hunter : this.level().getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(HUNTER_RELEASE_RANGE))) {
            if (hunter.getTarget() == this) hunter.setTarget(null);
        }
    }

    @Override
    public boolean killedEntity(ServerLevel level, LivingEntity target) {
        int kills = getUltimateKillCount();
        if (kills < ULTIMATE_KILLS_REQUIRED) setUltimateKillCount(kills + 1);
        return super.killedEntity(level, target);
    }

    @Override
    public void die(DamageSource damageSource) {
        dropHeldFind();
        if (!this.level().isClientSide()) {
            Player tossCarrier = getTossCarrier();
            dropTossLoot(this.position());
            if (tossCarrier != null) net.tiew.operationWild.entity.OWCarriedCompanions.clearAway(tossCarrier, this);
        }
        if (isCarried()) this.stopRiding();
        super.die(damageSource);
    }

    @Override
    public int arenaTerrainMask() {
        return net.tiew.operationWild.core.OWArena.Terrain.TERRESTRIAL.bit();
    }

    // ==================================================
    //                    ANIMATIONS
    // ==================================================

    private void setupAnimationState() {
        boolean carried = isCarried();
        if (carried && !lastCarried) {
            this.perchSquashVelocity += 0.9f;
            this.perchLastAge = Float.NaN;
        }
        lastCarried = carried;

        if (carried) this.shoulderIdleAnimationState.startIfStopped(this.tickCount);
        else this.shoulderIdleAnimationState.stop();

        int climbTimer = this.entityData.get(CLIMB_TIMER);
        if (climbTimer > lastClimbTimer) {
            if (isClimbMounting()) {
                this.jumpOffAnimationState.stop();
                this.climbOnAnimationState.start(this.tickCount);
            } else {
                this.climbOnAnimationState.stop();
                this.jumpOffAnimationState.start(this.tickCount);
            }
        }
        if (climbTimer <= 0) {
            this.climbOnAnimationState.stop();
            this.jumpOffAnimationState.stop();
        }
        lastClimbTimer = climbTimer;

        int phase = getBurrowPhase();
        if (phase != lastBurrowPhase) {
            this.digAnimationState.stop();
            this.burrowedAnimationState.stop();
            this.emergeAnimationState.stop();
            if (phase == BURROW_DIGGING) this.digAnimationState.start(this.tickCount);
            if (phase == BURROW_HIDDEN) this.burrowedAnimationState.start(this.tickCount);
            if (phase == BURROW_EMERGING) this.emergeAnimationState.start(this.tickCount);
        }
        if (phase == BURROW_HIDDEN) this.burrowedAnimationState.startIfStopped(this.tickCount);
        lastBurrowPhase = phase;

        int sniff = getSniffTimer();
        if (sniff > lastSniffTimer) this.shoulderSniffAnimationState.start(this.tickCount);
        if (sniff <= 0) this.shoulderSniffAnimationState.stop();
        lastSniffTimer = sniff;

        createIdleAnimation(true);

        boolean napPose = isNapping() || (isSleeping() && !hasSedationAnimations());
        createTransitionAnimation("moleNapIn", napInState, napPose, 30);
        createTransitionAnimation("moleNapOut", napOutState, !napPose, 30);
        if (carried) {
            this.napInState.stop();
            this.napOutState.stop();
        }

        int tossPhase = getTossPhase();
        if (tossPhase == TOSS_CHARGING) tossChargeTicksClient++;
        else tossChargeTicksClient = 0;
        boolean curled = tossPhase == TOSS_CHARGING || tossPhase == TOSS_FLIGHT || tossPhase == TOSS_RETURN || tossPhase == TOSS_DIVE;
        if (curled) this.tossCurlAnimationState.startIfStopped(this.tickCount);
        else this.tossCurlAnimationState.stop();
        if (tossPhase == TOSS_DRILL) this.tossDrillAnimationState.startIfStopped(this.tickCount);
        else this.tossDrillAnimationState.stop();
        if (tossPhase == TOSS_LATCH || tossPhase == TOSS_BURROW) this.tossLatchAnimationState.startIfStopped(this.tickCount);
        else this.tossLatchAnimationState.stop();

        handleIdleGestures();
        setupComboAnimations();
    }

    private void handleIdleGestures() {
        if (idleGestureTicks > 0 && --idleGestureTicks <= 0) this.sniffAnimationState.stop();
        if (!canPlayIdleGesture()) {
            if (idleGestureTicks > 0) {
                idleGestureTicks = 0;
                this.sniffAnimationState.stop();
            }
            return;
        }
        if (idleGestureTicks > 0 || --idleGestureCooldown > 0) return;

        idleGestureCooldown = IDLE_GESTURE_MIN_DELAY + this.random.nextInt(IDLE_GESTURE_MAX_DELAY - IDLE_GESTURE_MIN_DELAY);
        this.sniffAnimationState.start(this.tickCount);
        idleGestureTicks = IDLE_GESTURE_TICKS;
    }

    public boolean canPlayIdleGesture() {
        return this.getTarget() == null && !this.isNapping() && !this.isSleeping() && !this.isMoving()
                && !this.isInWater() && !this.isCombo() && !isKnockedOut() && !isClimbing() && !isCarried() && !isBurrowBusy() && !isTossing();
    }

    private void setupComboAnimations() {
        setupComboAnimation(1, attack1Combo, attack1ComboTimer, 24);
        setupComboAnimation(2, attack2Combo, attack2ComboTimer, 24);
        setupComboAnimation(3, attack3Combo, attack3ComboTimer, 32);
    }

    private void setupComboAnimation(int comboNumber, AnimationState animationState, int timer, int maxTimer) {
        timer = tickComboAnimation(comboNumber, animationState, timer, maxTimer, this.isCombo(comboNumber));

        switch (comboNumber) {
            case 1: attack1ComboTimer = timer; break;
            case 2: attack2ComboTimer = timer; break;
            case 3: attack3ComboTimer = timer; break;
        }
    }

    public float digAnimSpeed() {
        return this.entityData.get(BURROW_FAST) ? DIG_ANIM_SPEED_FAST : DIG_ANIM_SPEED;
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor levelAccessor, DifficultyInstance difficultyInstance, MobSpawnType mobSpawnType, @Nullable SpawnGroupData spawnGroupData) {
        if (mobSpawnType != MobSpawnType.BREEDING) {
            this.setRandomAttributes(this, this.getAttributeBaseValue(Attributes.MAX_HEALTH), this.getAttributeBaseValue(Attributes.ATTACK_DAMAGE), this.getAttributeBaseValue(Attributes.MOVEMENT_SPEED));
            this.setBaseHealth((float) this.getAttributeBaseValue(Attributes.MAX_HEALTH) * 1.3f);
            this.setBaseDamage((float) this.getAttributeBaseValue(Attributes.ATTACK_DAMAGE));
            this.setBaseSpeed((float) this.getAttributeBaseValue(Attributes.MOVEMENT_SPEED));

            MoleVariant variant = chooseMoleVariant();
            this.setVariant(variant);
            this.setInitialVariant(variant);
        }
        this.foodWanted = FOOD_WANTED_MIN + this.random.nextInt(FOOD_WANTED_MAX - FOOD_WANTED_MIN + 1);
        return super.finalizeSpawn(levelAccessor, difficultyInstance, mobSpawnType, spawnGroupData);
    }

    private MoleVariant chooseMoleVariant() {
        int roll = this.random.nextInt(100);
        if (roll < 10) return MoleVariant.DARK;
        if (roll < 25) return MoleVariant.FADED;
        if (roll < 45) return MoleVariant.BROWN;
        return MoleVariant.DEFAULT;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (OWEntity.NAPPING.equals(accessor) && !isNapping() && !isSleeping() && this.level().isClientSide()) {
            this.restAnimationState.stop();
        }
    }

    // ==================================================
    //                    ACCESSEURS
    // ==================================================

    @Override
    public void setVariant(OWEntity entity, int variant) {
        if (entity instanceof MoleEntity mole) {
            mole.setVariant(MoleVariant.byId(variant));
            mole.setInitialVariant(MoleVariant.byId(variant));
        }
    }

    public MoleVariant getVariant() { return MoleVariant.byId(this.getTypeVariant() & 255); }

    public void setVariant(MoleVariant variant) { this.entityData.set(VARIANT, variant.getId() & 255); }

    @Override
    public void changeSkin(int skinIndex, boolean playingEffects) {
        super.changeSkin(skinIndex, playingEffects);
        this.setVariant(getInitialVariant());
    }

    @Override
    public void changeSkinSilent(int skinIndex) { changeSkin(skinIndex, false); }

    @Override
    public int getInitialTypeVariant() { return this.getInitialVariant().getId(); }

    public MoleVariant getInitialVariant() { return MoleVariant.byId(Math.max(0, this.entityData.get(DATA_INITIAL_VARIANT))); }

    public void setInitialVariant(MoleVariant variant) { this.entityData.set(DATA_INITIAL_VARIANT, variant.getId()); }

    public int getBurrowPhase() { return this.entityData.get(BURROW_PHASE); }

    public boolean isBurrowed() { return getBurrowPhase() == BURROW_HIDDEN; }

    public boolean isBurrowBusy() { return getBurrowPhase() != BURROW_NONE; }

    public ItemStack getHeldFind() { return this.entityData.get(HELD_FIND); }

    public int getSniffTimer() { return this.entityData.get(SNIFF_TIMER); }

    public BlockPos getSniffTarget() { return this.entityData.get(SNIFF_TARGET); }

    public int getUltimateKillCount() { return this.entityData.get(ULTIMATE_KILL_COUNT); }

    public void setUltimateKillCount(int count) { this.entityData.set(ULTIMATE_KILL_COUNT, count); }

    public int getTossPhase() { return this.entityData.get(TOSS_PHASE); }

    public boolean isTossing() {
        int phase = getTossPhase();
        return phase >= TOSS_FLIGHT;
    }

    public boolean isTossCharging() { return getTossPhase() == TOSS_CHARGING; }

    public int getTossCooldown() { return this.entityData.get(TOSS_COOLDOWN); }

    public int getTossCarrierId() { return this.entityData.get(TOSS_CARRIER); }

    public @Nullable Player getTossCarrier() {
        return isTossing() && this.level().getEntity(getTossCarrierId()) instanceof Player player ? player : null;
    }

    @Override
    public int awayCarrierId() {
        return isTossing() ? getTossCarrierId() : -1;
    }

    // ==================================================
    //               DONNÉES SAUVEGARDÉES

    @Override
    public void onStunned() {
        super.onStunned();
        cancelTossCharge();
    }

    // ==================================================

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("getInitialVariant", this.getInitialVariant().getId());
        tag.putInt("Variant", this.getTypeVariant());
        tag.putInt("foodGiven", this.foodGiven);
        tag.putInt("foodWanted", this.foodWanted);
        tag.putInt("ultimateKillCount", this.getUltimateKillCount());
        tag.putInt("prospectFinds", this.prospectFinds);
        tag.putLong("prospectDay", this.prospectDay);

        Player carrier = getCarrier() != null ? getCarrier() : getTossCarrier();
        if (carrier != null) tag.putUUID("shoulderCarrier", carrier.getUUID());
        else if (pendingCarrier != null) tag.putUUID("shoulderCarrier", pendingCarrier);

        if (!tossLoot.isEmpty()) {
            net.minecraft.nbt.ListTag loot = new net.minecraft.nbt.ListTag();
            for (ItemStack stack : tossLoot) {
                if (!stack.isEmpty()) loot.add(stack.save(this.registryAccess()));
            }
            tag.put("tossLoot", loot);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(DATA_INITIAL_VARIANT, tag.getInt("getInitialVariant"));
        this.entityData.set(VARIANT, tag.getInt("Variant"));
        this.foodGiven = tag.getInt("foodGiven");
        this.foodWanted = tag.getInt("foodWanted");
        this.setUltimateKillCount(Mth.clamp(tag.getInt("ultimateKillCount"), 0, ULTIMATE_KILLS_REQUIRED));
        this.prospectFinds = tag.getInt("prospectFinds");
        this.prospectDay = tag.contains("prospectDay") ? tag.getLong("prospectDay") : -1L;
        this.pendingCarrier = tag.hasUUID("shoulderCarrier") ? tag.getUUID("shoulderCarrier") : null;
        this.pendingCarrierTicks = 0;
        this.tossLoot.clear();
        if (tag.contains("tossLoot", net.minecraft.nbt.Tag.TAG_LIST)) {
            net.minecraft.nbt.ListTag loot = tag.getList("tossLoot", net.minecraft.nbt.Tag.TAG_COMPOUND);
            for (int i = 0; i < loot.size(); i++) {
                ItemStack.parse(this.registryAccess(), loot.getCompound(i)).ifPresent(this.tossLoot::add);
            }
        }
        this.setNoGravity(false);
        this.noPhysics = false;
        if (this.getSkinIndex() != 0) { this.nbtRestoring = true; this.changeSkin(this.getSkinIndex(), false); this.nbtRestoring = false; }
    }

    @Override
    protected int getDefaultSkinIndex() { return DEFAULT_SKIN_INDEX; }

    private static final List<OWSedationImpact> SEDATION_IMPACTS = List.of(
            new OWSedationImpact(14, -1.0f, 3.0f, 0.8f)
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

    class MoleMeleeAttackGoal extends MeleeAttackGoal {

        public MoleMeleeAttackGoal() {
            super(MoleEntity.this, 1.4, true);
        }

        @Override
        public boolean canUse() {
            if (blocked()) return false;
            return super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            if (blocked()) return false;
            return super.canContinueToUse();
        }

        private boolean blocked() {
            return MoleEntity.this.isSedatedFleeing() || MoleEntity.this.isCarried() || MoleEntity.this.isClimbing() || MoleEntity.this.isBurrowBusy()
                    || MoleEntity.this.isTossing();
        }

        @Override
        protected boolean canPerformAttack(LivingEntity entity) {
            double reach = Mole.MELEE_REACH * MoleEntity.this.getScale() + entity.getBbWidth() * 0.5;
            return this.isTimeToAttack()
                    && this.mob.distanceToSqr(entity) <= reach * reach
                    && this.mob.getSensing().hasLineOfSight(entity);
        }

        @Override
        protected void checkAndPerformAttack(LivingEntity target) {
            if (this.mob.hasEffect(OWEffects.FRACTURE.getDelegate())) return;
            if (!this.canPerformAttack(target)) return;

            if (!MoleEntity.this.isCombo()) {
                MoleEntity.this.setCombo(true, 1);
            } else if (MoleEntity.this.isPauseCombo()) {
                MoleEntity.this.playerContinueCombo = true;
            }
        }
    }
}
