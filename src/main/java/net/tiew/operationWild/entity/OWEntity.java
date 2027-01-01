package net.tiew.operationWild.entity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.network.PacketDistributor;
import net.tiew.operationWild.advancements.OWAdvancementAwards;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.entity.skin.OWSkinEffects;
import net.tiew.operationWild.component.OWDataComponentTypes;
import net.tiew.operationWild.component.SoulData;
import net.tiew.operationWild.core.OWDatasSave;
import net.tiew.operationWild.core.OWGameRules;
import net.tiew.operationWild.item.OWItems;
import net.tiew.operationWild.enchantment.OWEnchantments;
import net.tiew.operationWild.entity.animals.aquatic.*;
import net.tiew.operationWild.entity.animals.terrestrial.*;
import net.tiew.operationWild.effect.OWStun;
import net.tiew.operationWild.entity.config.IOWEntity;
import net.tiew.operationWild.entity.config.IOWRideable;
import net.tiew.operationWild.entity.config.IOWTamable;
import net.tiew.operationWild.entity.config.OWEntityConfig;
import net.tiew.operationWild.entity.goals.global.OWFollowOwnerGoal;
import net.tiew.operationWild.entity.goals.global.OWLookAtPlayerGoal;
import net.tiew.operationWild.entity.breakout.OWBreakLevel;
import net.tiew.operationWild.entity.breakout.OWBreakout;
import net.tiew.operationWild.entity.goals.global.OWBreakoutGoal;
import net.tiew.operationWild.entity.goals.global.OWSedatedFleeGoal;
import net.tiew.operationWild.entity.goals.global.OWSedationRetaliationGoal;
import net.tiew.operationWild.entity.goals.global.OWSedationRetreatGoal;
import net.tiew.operationWild.entity.taming.OWAggressiveTaming;
import net.tiew.operationWild.entity.taming.OWSedationAnimState;
import net.tiew.operationWild.entity.taming.OWSedationImpact;
import net.tiew.operationWild.entity.taming.OWSedationResponse;
import net.tiew.operationWild.particle.OWParticles;
import net.tiew.operationWild.entity.misc.*;
import net.tiew.operationWild.entity.quests.ascent.AscentMission;
import net.tiew.operationWild.entity.variants.*;
import net.tiew.operationWild.networking.packets.to_client.*;
import net.tiew.operationWild.quests.story.OWExpeditionManager;
import net.tiew.operationWild.screen.entity.OWChooseNameScreen;
import net.tiew.operationWild.team.OWTeam;
import net.tiew.operationWild.team.OWTribesSavedData;

import java.util.UUID;

import net.tiew.operationWild.team.OWTeamMosaicPattern;
import org.jetbrains.annotations.Nullable;
import org.joml.Math;
import net.tiew.operationWild.OperationWild;
import net.tiew.operationWild.effect.OWEffects;
import net.tiew.operationWild.entity.quests.daily_quests.DailyQuest;
import net.tiew.operationWild.entity.quests.daily_quests.DailyQuestRegistry;
import net.tiew.operationWild.entity.quests.daily_quests.OWDailyQuests;
import net.tiew.operationWild.event.ClientEvents;
import net.tiew.operationWild.networking.OWNetworkHandler;
import net.tiew.operationWild.networking.packets.to_server.ConsumeItemPacket;
import net.tiew.operationWild.screen.entity.OWInventoryMenu;
import net.tiew.operationWild.sound.OWSounds;
import net.tiew.operationWild.core.OWUtils;

import java.util.*;

import static net.tiew.operationWild.core.OWUtils.RANDOM;
import static net.tiew.operationWild.core.OWUtils.generateRandomInterval;

public class OWEntity extends TamableAnimal implements MenuProvider, IOWEntity, IOWTamable, IOWRideable, IOWWaypointEntity, net.tiew.operationWild.entity.platform.IOWPlatformCarrier {

    private static final org.slf4j.Logger OW_LOGGER = com.mojang.logging.LogUtils.getLogger();

    public float averageScale;
    public static final Random RANDOM = new Random();
    public LivingEntity TRAPPED_ENTITY = null;
    public int intervallNapTimer = 0;
    public int napTimer = 0;
    private float lastPlay;
    public DamageSource damageSource = this.damageSources().mobAttack(this);
    public int numberFeedsGiven = 0;
    public static final int FOOD_SLOT = 1;
    private final ItemStackHandler itemStackHandler = new ItemStackHandler(3) {
        @Override
        public void deserializeNBT(net.minecraft.core.HolderLookup.Provider provider, net.minecraft.nbt.CompoundTag nbt) {
            if (nbt.getInt("Size") < 3) {
                nbt = nbt.copy();
                nbt.putInt("Size", 3);
            }
            super.deserializeNBT(provider, nbt);
        }
    };
    public int attackTimer;
    public int comboTimer;
    private int runTime;
    private double prevTickX, prevTickZ;
    public int chance = random.nextInt(100);
    public static final int FIGHT_HOLD_TICKS = 100;
    public static final int FIGHT_DECAY_TICKS = 100;
    public static final int FIGHT_COOLDOWN_TICKS = FIGHT_HOLD_TICKS + FIGHT_DECAY_TICKS;

    public static final int FEED_INTERVAL_TICKS = 60;

    public static final int SOMNOLENCE_SPREAD_PERCENT = 20;
    public static final int SLEEPING_SOMNOLENCE_LOSS_FACTOR = 2;

    public static final float AUTO_FEED_HEAL_MULTIPLIER = 0.4f;

    public static final int PASSIVE_REGEN_INTERVAL_TICKS = 400;
    public static final float PASSIVE_REGEN_AMOUNT = 0.5f;

    private int fightingTime = 200;
    private int feedCooldown = 0;
    public boolean canAttack = true;
    private BlockPos lastPosition;
    private double lastTravelX = Double.NaN;
    private double lastTravelZ = Double.NaN;
    private double travelAccumulator = 0.0;
    public LivingEntity lastVisibleTarget = null;
    public int questsReUpdatingTimer = 10;
    private int sittingCooldown = 0;
    private int sitTransitionStartTick = -1;
    public static final float BABY_HITBOX_MIN_FACTOR = 1f / 2.25f;
    public static final float BABY_HITBOX_MIN_SIZE = 0.3f;
    private float appliedHitboxFactor = 1f;
    public boolean canShowVitalEnergyLack = false;
    public static final int SERVER_COOLDOWN_SLACK_TICKS = 10;
    public static final int SERVER_CHARGE_SLACK_TICKS = 3;
    private final Map<Integer, Long> serverChargeStartTick = new HashMap<>();
    private final Map<Integer, Long> serverAttackReadyTick = new HashMap<>();

    public void markServerChargeStart(int attackId) {
        serverChargeStartTick.put(attackId, this.level().getGameTime());
    }

    public float consumeServerChargeFactor(int attackId, long minChargeMs, long maxChargeMs) {
        Long start = serverChargeStartTick.remove(attackId);
        if (start == null) return -1f;
        long heldMs = (this.level().getGameTime() - start + SERVER_CHARGE_SLACK_TICKS) * 50L;
        if (heldMs < minChargeMs) return -1f;
        if (maxChargeMs <= minChargeMs) return 1f;
        return (float) Math.min(1.0, (double) (heldMs - minChargeMs) / (maxChargeMs - minChargeMs));
    }

    public void clearServerChargeStart(int attackId) {
        serverChargeStartTick.remove(attackId);
    }

    public boolean isServerAttackOnCooldown(int attackId) {
        Long ready = serverAttackReadyTick.get(attackId);
        return ready != null && this.level().getGameTime() + SERVER_COOLDOWN_SLACK_TICKS < ready;
    }

    public void startServerAttackCooldown(int attackId, int cooldownTicks) {
        serverAttackReadyTick.put(attackId, this.level().getGameTime() + cooldownTicks);
    }

    public boolean shortenServerAttackCooldown(int attackId, int ticks) {
        Long ready = serverAttackReadyTick.get(attackId);
        long now = this.level().getGameTime();
        if (ready == null || ready <= now) return false;
        long shortened = ready - ticks;
        serverAttackReadyTick.put(attackId, shortened < now ? now : shortened);
        return true;
    }

    public boolean lacksVitalEnergyFor(float energyRequired) {
        return getVitalEnergy() > getVitalEnergyCapacity() - energyRequired;
    }

    public float getCurrentRiddenSpeed() {
        return currentSpeed;
    }

    private final OWSlideController slide = new OWSlideController(this);
    private final OWGlideController glide = new OWGlideController(this);

    protected float seatPartialTick = 1f;
    public boolean isChargingAttack = false;
    private int noJumpDelay;
    private float currentSpeed = 0;
    private float targetSpeed = 0;

    public int continueComboMaxTimer = 0;
    public int actualAttackNumber = 0;
    public final int MAX_ATTACKS_IN_COMBO = 3;

    public final net.tiew.operationWild.entity.behavior.OWFearHandler fearHandler =
            new net.tiew.operationWild.entity.behavior.OWFearHandler(this);

    public final OWAggressiveTaming aggressiveTaming = new OWAggressiveTaming(this);
    public final OWSedationResponse sedationResponse = new OWSedationResponse(this);
    public final OWBreakout breakout = new OWBreakout(this);

    public final AnimationState sedatedCollapseAnimationState = new AnimationState();
    public final AnimationState sedatedMealAnimationState = new AnimationState();
    public final AnimationState restAnimationState = new AnimationState();
    public final OWSedationAnimState sedationAnim = new OWSedationAnimState();
    private boolean wasSleepingOnServer;
    private int sedationWakeLockTicks;

    private static final float MEAL_HEAD_LIFT = -0.25f;
    private static final float MEAL_HEAD_NOD = 0.22f;
    private static final float MEAL_HEAD_NOD_SPEED = 0.7f;

    private float tamingDisplay;
    private float tamingDisplayO;
    private float somnolenceDisplay;
    private float somnolenceDisplayO;
    private int observedSomnolence = -1;
    private int somnolenceStepTick;
    private int somnolenceRiseTick;
    private int somnolenceLossPause;
    @Nullable
    private Vec3 renderedHeadTop;
    private int renderedHeadTick;
    private float mealBob;
    private float mealBobO;
    private float swimPose;
    private float swimPoseO;
    private float swimTime;
    private float swimTimeO;
    private float swimTempo = SWIM_TEMPO_IDLE;
    private int swimAfloatTicks;
    private boolean swimAfloat;
    private float swimPoseVelocity;
    private boolean knockedOutOnClient;
    private boolean sedationDisplayPrimed;
    private int dizzyStarIndex;
    private int wakeTwitchTicks;
    private int syncedFoodGiven = -1;
    private int syncedFoodWanted = -1;

    public static final int WAKE_WARNING_PERCENT = 15;
    private static final int SOMNOLENCE_LOSS_PAUSE = 40;
    public static final float TAMING_SPEED_FACTOR = 1.15f;
    public static final float FLEE_SPEED_FACTOR = 1.3f;
    public static final float TAMING_DAMAGE_FACTOR = 1.2f;
    private static final int RENDERED_HEAD_LIFETIME = 3;
    public static final float HEADSHOT_SOMNOLENCE_FACTOR = 1.5f;
    public static final float SEDATIVE_DAMAGE_DIVISOR = 2f;
    public static final float SEDATIVE_MIN_DAMAGE = 0.5f;
    private static final int WAKE_TWITCH_DURATION = 7;
    private static final float WAKE_TWITCH_CHANCE = 0.025f;
    private static final float WAKE_TWITCH_AMPLITUDE = 0.35f;
    private static final List<OWSedationImpact> DEFAULT_SEDATION_IMPACTS = List.of(new OWSedationImpact(18, 0f, 0f, 1f));
    private static final int SWIM_SETTLE_TICKS = 6;
    private static final double SWIM_MIN_DEPTH = 0.2;
    private static final float SWIM_SPRING = 0.05f;
    private static final float SWIM_DAMPING = 0.44f;
    private static final float SWIM_TEMPO_IDLE = 0.6f;
    private static final float SWIM_TEMPO_MOVE = 1.2f;
    private static final float SWIM_DRIVE_GAIN = 3.0f;
    private static final float SWIM_TEMPO_RESPONSE = 0.15f;

    public static final float LEASH_DRAG_SLACK = 3.0f;
    public static final float LEASH_DRAG_SNAP = 10.0f;
    private static final double LEASH_DRAG_MAX_SPEED = 0.16;
    private static final double LEASH_DRAG_CLIMB = 0.42;
    private static final float LEASH_DRAG_TURN = 6.0f;

    public float comboSpeedMultiplier = 1.0f;

    public static final float VITAL_ENERGY_UPGRADE_STEP = 6f;
    public static final float VITAL_ENERGY_LEVEL_GAIN = 0.5f;

    public static final float SAVAGE_ENTITY_DAMAGE_MULTIPLIER = 1.4f;

    private static int killCounter = 0;
    private static int killCounter2 = 0;
    private static int hitCounter = 0;
    private static long lastKillTime = 0;
    private static long lastKillTime2 = 0;
    private static long lastHurtTime = 0;
    private int healAmount = 0;
    private int lastRealHealDelta = 0;
    private int hurtAmount = 0;

    public final List<LivingEntity> lastAttackHitEntities = new ArrayList<>();
    private boolean blockStrikeInProgress;
    private static final double UNDERFOOT_STRIKE_DEPTH = 2.0;
    private int sleepBarDownSpeed;
    public int maxSleepBar;
    public float maxHealthBeforeResurrection;
    public int resurrectionTimer = 0;
    public boolean skipNameSelection = false;
    public float actualMaturation = 0;
    public float maxHealth;
    public float maxMaturation;
    public static final int DELAY_BEFORE_BABY_TASK_MAX = 18000;
    public int delayBeforeBabyTask = 0;
    public boolean babyQuestIsInProgress = false;
    public int babyQuestProgressTimer = 0;
    public Item choosenFood = null;
    public int ultimateCooldown = 0;
    private float targetYRot = 0;

    public Map<Integer, String> babyQuests = new HashMap<>();
    public int choosenQuest;
    public String choosenQuestStr;

    public int foodGiven = 0;
    public int foodWanted;

    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState attackAnimationState = new AnimationState();
    public final AnimationState sittingAnimationState = new AnimationState();
    public int attackAnimationTimeout = 0;

    public AnimationState transitionIdleSit = new AnimationState();
    public AnimationState transitionSitIdle = new AnimationState();
    public AnimationState transitionIdleSleep = new AnimationState();
    public AnimationState transitionSleepIdle = new AnimationState();

    public boolean playerContinueCombo = false;
    public AnimationState attackState = new AnimationState();
    public AnimationState attackState2 = new AnimationState();
    public AnimationState attackState3 = new AnimationState();

    public OWTeam currentTeam = null;

    public static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Boolean> SITTING = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Boolean> SADDLED = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Boolean> PLATFORM_EQUIPPED = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Boolean> IS_RUNNING = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Boolean> IS_ATTACKING = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Boolean> IS_IN_FIGHT = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Float> XP = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.FLOAT);
    public static final EntityDataAccessor<Integer> STAGE = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Integer> LEVEL = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Float> ACCELERATION = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.FLOAT);
    public static final EntityDataAccessor<Integer> LEVEL_POINTS = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Float> SCALE = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.FLOAT);
    public static final EntityDataAccessor<Float> VITAL_ENERGY = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.FLOAT);
    public static final EntityDataAccessor<Float> VITAL_ENERGY_BONUS = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> COMBAT_RUSH = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> PREPARE_NAP = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Boolean> NAPPING = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Boolean> IS_COMBO = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> BODY_Z_ROT = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> BODY_X_ROT = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> SLIDE_TICK = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> GLIDING = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> GLIDE_TAKEOFF = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> BODY_Y_ROT = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> BODY_Y_OFFSET = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.FLOAT);
    public static final EntityDataAccessor<Boolean> IS_COMBO_PAUSED = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Integer> GET_COMBO_ATTACK = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> IS_FALLING = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Float> BASE_HEALTH = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.FLOAT);
    public static final EntityDataAccessor<Float> BASE_DAMAGE = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.FLOAT);
    public static final EntityDataAccessor<Float> BASE_SPEED = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.FLOAT);
    public static final EntityDataAccessor<Float> DAMAGE_TO_CLIENT = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.FLOAT);
    public static final EntityDataAccessor<Boolean> IS_FED = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Boolean> IS_FEMALE = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Boolean> IS_PASSIVE = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Integer> NECKLACE_COLOR = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<ItemStack> ITEM_FOOD = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<Integer> FOOD_COUNT = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> AUTO_PICKUP = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SHOW_TRIBE_FLAG = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> FOLLOW_OWNER = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> AUTO_HEAL = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> SECONDARY_ATTACK = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SECONDARY_COOLDOWN = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SECONDARY_COOLDOWN_TOTAL = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> QUESTS_ARE_UPDATED = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> TAMING_PERCENTAGE = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> MATURATION_PERCENTAGE = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> IS_SLEEPING = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> ULTIMATE = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> ACTUAL_SLEEPING_BAR = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> RESURRECTION_MAX_TIMER = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MAX_SLEEPING_BAR = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> RE_UPDATED_QUESTS = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> IS_IN_RESURRECTION = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> CAN_DROP_SOUL = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> IS_BABY = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> ATTACK_ANIMATION_ID = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ATTACK_ANIMATION_TICK = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> PANIC_LEVEL = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> PANIC_BUCK = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> NAME = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> CACHED_OWNER_NAME = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Integer> TAMING_HITS = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> TAMING_FURY = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<ItemStack> TAMING_MEAL = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.ITEM_STACK);

    public int quest0Progression = 0;
    public int quest1Progression = 0;
    public int quest2Progression = 0;
    public int quest3Progression = 0;
    public int quest4Progression = 0;
    public int quest5Progression = 0;
    public int quest6Progression = 0;
    public int quest7Progression = 0;
    public int quest8Progression = 0;
    public int quest9Progression = 0;
    public int quest10Progression = 0;

    public boolean quest0isLocked = false;
    public boolean quest1isLocked = false;
    public boolean quest2isLocked = false;
    public boolean quest3isLocked = false;
    public boolean quest4isLocked = false;
    public boolean quest5isLocked = false;
    public boolean quest6isLocked = false;
    public boolean quest7isLocked = false;
    public boolean quest8isLocked = false;
    public boolean quest9isLocked = false;
    public boolean quest10isLocked = false;

    private long lastQuestResetDay = Long.MIN_VALUE;

    public int activeQuest0 = -1;
    public int activeQuest1 = -1;
    public int activeQuest2 = -1;

    public int questReward0 = 0;
    public int questReward1 = 0;
    public int questReward2 = 0;

    public boolean dailyRerollAvailable = true;

    private static final float ORB_XP_VALUE = 4.0f;

    public void rerollDailyQuests() {
        int[] ids = net.tiew.operationWild.entity.quests.daily_quests.OWDailyQuests.pickRandomQuestIds(this::questAllowed);
        this.activeQuest0 = ids[0];
        this.activeQuest1 = ids[1];
        this.activeQuest2 = ids[2];
        this.questReward0 = rollQuestReward(ids[0]);
        this.questReward1 = rollQuestReward(ids[1]);
        this.questReward2 = rollQuestReward(ids[2]);
    }

    public void rerollSingleQuest(int slot) {
        if (!this.dailyRerollAvailable || slot < 0 || slot > 2) return;
        int newId = pickQuestIdExcluding(this.activeQuest0, this.activeQuest1, this.activeQuest2);
        if (newId < 0) return;
        switch (slot) {
            case 0 -> {
                this.activeQuest0 = newId;
                this.questReward0 = rollQuestReward(newId);
            }
            case 1 -> {
                this.activeQuest1 = newId;
                this.questReward1 = rollQuestReward(newId);
            }
            case 2 -> {
                this.activeQuest2 = newId;
                this.questReward2 = rollQuestReward(newId);
            }
        }
        resetQuestById(newId);
        this.dailyRerollAvailable = false;
    }

    private int pickQuestIdExcluding(int a, int b, int c) {
        int n = net.tiew.operationWild.entity.quests.daily_quests.DailyQuestRegistry.ALL.length;
        java.util.List<Integer> pool = new java.util.ArrayList<>();
        for (int id = 0; id < n; id++) {
            if (id != a && id != b && id != c && questAllowed(id)) pool.add(id);
        }
        if (pool.isEmpty()) return -1;
        return pool.get(this.getRandom().nextInt(pool.size()));
    }

    private boolean questAllowed(int id) {
        net.tiew.operationWild.entity.quests.daily_quests.DailyQuest q =
                net.tiew.operationWild.entity.quests.daily_quests.DailyQuestRegistry.getById(id);
        if (q == null) return false;
        if (q.requiresLevelUp() && (!this.canLevelUp() || this.getLevel() >= 50)) return false;
        return true;
    }

    private void resetQuestById(int id) {
        switch (id) {
            case 0 -> {
                quest0Progression = 0;
                quest0isLocked = false;
            }
            case 1 -> {
                quest1Progression = 0;
                quest1isLocked = false;
            }
            case 2 -> {
                quest2Progression = 0;
                quest2isLocked = false;
            }
            case 3 -> {
                quest3Progression = 0;
                quest3isLocked = false;
            }
            case 4 -> {
                quest4Progression = 0;
                quest4isLocked = false;
            }
            case 5 -> {
                quest5Progression = 0;
                quest5isLocked = false;
            }
            case 6 -> {
                quest6Progression = 0;
                quest6isLocked = false;
            }
            case 7 -> {
                quest7Progression = 0;
                quest7isLocked = false;
            }
            case 8 -> {
                quest8Progression = 0;
                quest8isLocked = false;
            }
            case 9 -> {
                quest9Progression = 0;
                quest9isLocked = false;
            }
            case 10 -> {
                quest10Progression = 0;
                quest10isLocked = false;
            }
        }
    }

    private int rollQuestReward(int questId) {
        net.tiew.operationWild.entity.quests.daily_quests.DailyQuest q =
                net.tiew.operationWild.entity.quests.daily_quests.DailyQuestRegistry.getById(questId);
        if (q == null || q.getTier() == null) return 0;
        return q.getTier().rollReward(this.getRandom());
    }

    private void grantQuestReward(int questId) {
        int code = 0;
        if (activeQuest0 == questId) code = questReward0;
        else if (activeQuest1 == questId) code = questReward1;
        else if (activeQuest2 == questId) code = questReward2;

        if (code > 0) {
            ServerPlayer rider = (this.getControllingPassenger() instanceof ServerPlayer sp) ? sp : null;
            ServerPlayer owner = (this.getOwner() instanceof ServerPlayer op) ? op : null;

            if (this.getLevel() >= 50) {
                int tamingGain = Math.max(1, Math.round(code / 2f));
                Player rewardPlayer = (owner != null) ? owner : rider;
                if (rewardPlayer != null) {
                    this.addTamingExperience(tamingGain, rewardPlayer);
                    ServerPlayer animTarget = (owner != null) ? owner : rider;
                    if (animTarget != null) {
                        OWNetworkHandler.sendToClient(
                                new net.tiew.operationWild.networking.packets.to_client.OWXpGainPacket(tamingGain, true),
                                animTarget);
                    }
                }
            } else if (this.canLevelUp()) {
                gainLevelXp(code * ORB_XP_VALUE);
                ServerPlayer target = (rider != null) ? rider : owner;
                if (target != null) {
                    OWNetworkHandler.sendToClient(
                            new net.tiew.operationWild.networking.packets.to_client.OWXpGainPacket(code, false),
                            target);
                }
            }
        } else if (code < 0) {
            if (this.getOwner() instanceof ServerPlayer owner) {
                net.tiew.operationWild.core.OWCurrency.grantWildCoins(owner, -code);
            }
        }
    }

    public void resetDailyQuestProgress() {
        quest0Progression = 0;
        quest1Progression = 0;
        quest2Progression = 0;
        quest3Progression = 0;
        quest4Progression = 0;
        quest5Progression = 0;
        quest6Progression = 0;
        quest7Progression = 0;
        quest8Progression = 0;
        quest9Progression = 0;
        quest10Progression = 0;

        quest0isLocked = false;
        quest1isLocked = false;
        quest2isLocked = false;
        quest3isLocked = false;
        quest4isLocked = false;
        quest5isLocked = false;
        quest6isLocked = false;
        quest7isLocked = false;
        quest8isLocked = false;
        quest9isLocked = false;
        quest10isLocked = false;
    }

    protected OWEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level);
        averageScale = scale;
        this.lastPosition = this.blockPosition();
        this.sleepBarDownSpeed = sleepBarDownSpeed;
        this.maxSleepBar = maxSleepBar;
        this.moveControl = new OWMoveControl(this);

        babyQuests.put(0, "quest.babyQuest0");
        babyQuests.put(1, "quest.babyQuest1");
        babyQuests.put(2, "quest.babyQuest2");
    }

    public static class OWMoveControl extends net.minecraft.world.entity.ai.control.MoveControl {

        private static final double STEP_PROBE_DISTANCE = 0.35;
        private static final double STEP_PROBE_LIFT = 0.02;
        private static final double STEP_CLEARANCE = 1.05;
        private static final float BLOCKED_TURN_RATE = 0.35f;
        private static final float TURN_BRAKE_START = 40f;
        private static final float TURN_BRAKE_FULL = 110f;
        private static final float TURN_BRAKE_MIN_FACTOR = 0.2f;
        private static final double TURN_BRAKE_MIN_DISTANCE_SQR = 0.25;
        private static final float TURN_RADIUS_MIN_ERROR = 15f;
        private static final float TURN_RADIUS_MIN_FACTOR = 0.1f;
        private static final double GROUND_TERMINAL_FACTOR = 1.6;
        private static final float PURSUIT_TURN_RATE = 0.4f;
        private static final float FLEE_TURN_RATE = 0.3f;
        private static final float FLEE_BRAKE_START = 70f;
        private static final float FLEE_BRAKE_MIN_FACTOR = 0.6f;
        private static final double PURSUIT_ARRIVAL_SQR = 1.0;

        private final OWEntity owner;

        public OWMoveControl(OWEntity mob) {
            super(mob);
            this.owner = mob;
        }

        @Override
        public void tick() {
            aimAtPrey();
            boolean moving = this.operation == Operation.MOVE_TO;
            super.tick();
            if (moving) brakeIntoTurn();
            if (moving && this.operation != Operation.JUMPING && this.needsStepJump()) {
                this.mob.getJumpControl().jump();
                this.operation = Operation.JUMPING;
            }
        }

        @Nullable
        private LivingEntity pursuedPrey() {
            if (this.owner.sedationResponse == null || this.owner.getControllingPassenger() != null) return null;
            return this.owner.sedationResponse.directPursuitTarget();
        }

        private void aimAtPrey() {
            LivingEntity prey = pursuedPrey();
            if (prey == null || this.owner.isCombo()) return;
            if (this.operation != Operation.MOVE_TO && this.operation != Operation.WAIT) return;
            if (prey.distanceToSqr(this.owner) <= PURSUIT_ARRIVAL_SQR) return;
            this.wantedX = prey.getX();
            this.wantedY = prey.getY();
            this.wantedZ = prey.getZ();
            if (this.operation == Operation.WAIT) {
                this.operation = Operation.MOVE_TO;
                if (this.speedModifier <= 0) this.speedModifier = 1.0;
            }
        }

        private void brakeIntoTurn() {
            if (this.owner.isTame() || this.owner.getControllingPassenger() != null || this.owner.isInWater()) return;
            double dx = this.wantedX - this.owner.getX();
            double dz = this.wantedZ - this.owner.getZ();
            if (dx * dx + dz * dz < TURN_BRAKE_MIN_DISTANCE_SQR) return;
            float wanted = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F;
            float error = Math.abs(Mth.wrapDegrees(wanted - this.owner.getYRot()));
            boolean fleeing = this.owner.isFleeingDanger();
            float start = fleeing ? FLEE_BRAKE_START : TURN_BRAKE_START;
            float factor = 1f;
            if (error > start) {
                float t = Mth.clamp((error - start) / (TURN_BRAKE_FULL - start), 0f, 1f);
                factor = Mth.lerp(t, 1f, fleeing ? FLEE_BRAKE_MIN_FACTOR : TURN_BRAKE_MIN_FACTOR);
            }
            float limit = fleeing ? Float.MAX_VALUE : turnRadiusLimit(error, Math.sqrt(dx * dx + dz * dz));
            this.mob.setZza(Math.min(this.mob.zza * factor, limit));
        }

        private float turnRadiusLimit(float error, double distance) {
            if (error <= TURN_RADIUS_MIN_ERROR) return Float.MAX_VALUE;
            float rate = Mth.clamp(this.owner.getRotationSpeed(), 0f, 1f);
            if (rate <= 0f) return Float.MAX_VALUE;
            double turn = Math.toRadians(Math.max(OWEntity.MIN_TURN_STEP, error * rate));
            double circle = distance / (2.0 * Math.sin(Math.toRadians(Math.min(error, 90f))));
            double fullSpeed = this.owner.getSpeed() * GROUND_TERMINAL_FACTOR;
            if (fullSpeed <= 1.0E-4) return Float.MAX_VALUE;
            return (float) Math.max(TURN_RADIUS_MIN_FACTOR, turn * circle / fullSpeed);
        }

        private boolean needsStepJump() {
            if (!this.owner.onGround() || !this.owner.horizontalCollision) return false;
            if (this.owner.isInWater() || this.owner.isInLava() || this.owner.getControllingPassenger() != null) return false;
            double dx = this.wantedX - this.owner.getX();
            double dz = this.wantedZ - this.owner.getZ();
            double length = Math.sqrt(dx * dx + dz * dz);
            if (length < 1.0E-3) return false;
            AABB ahead = this.owner.getBoundingBox()
                    .move(dx / length * STEP_PROBE_DISTANCE, STEP_PROBE_LIFT, dz / length * STEP_PROBE_DISTANCE);
            if (this.owner.level().noCollision(this.owner, ahead)) return false;
            return this.owner.level().noCollision(this.owner, ahead.move(0.0, STEP_CLEARANCE, 0.0));
        }

        @Override
        protected float rotlerp(float from, float to, float maxDelta) {
            if (this.owner.isTame() || this.owner.getControllingPassenger() != null) {
                return super.rotlerp(from, to, maxDelta);
            }

            float delta = Mth.wrapDegrees(to - from);
            float rate = Mth.clamp(this.owner.getRotationSpeed(), 0f, 1f);
            if (this.owner.horizontalCollision) rate = Math.max(rate, BLOCKED_TURN_RATE);
            if (pursuedPrey() != null) rate = Math.max(rate, PURSUIT_TURN_RATE);
            if (rate > 0f && this.owner.isFleeingDanger()) rate = Math.max(rate, FLEE_TURN_RATE);
            float step = delta * rate;

            float floor = Math.min(OWEntity.MIN_TURN_STEP, Math.abs(delta));
            if (Math.abs(step) < floor) step = Math.signum(delta) * floor;

            return from + Mth.clamp(step, -maxDelta, maxDelta);
        }
    }

    protected double followOwnerSpeedFactor() {
        return this instanceof OWWaterEntity ? 5 : 20;
    }

    public boolean canFollowOwner(LivingEntity owner) {
        return true;
    }

    protected void registerGoals() {
        this.registerBehaviorGoals(this);

        this.goalSelector.addGoal(0, new OWBreakoutGoal(this));
        this.goalSelector.addGoal(0, new OWSedatedFleeGoal(this));
        this.goalSelector.addGoal(0, new OWSedationRetreatGoal(this));
        this.goalSelector.addGoal(1, new net.tiew.operationWild.entity.goals.global.OWSitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(1, new net.tiew.operationWild.entity.goals.global.OWReturnToSitSpotGoal(this));
        this.goalSelector.addGoal(2, new OWFollowOwnerGoal(this, this.getSpeed() * followOwnerSpeedFactor(), 15, 3));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.25));
        this.goalSelector.addGoal(6, new OWLookAtPlayerGoal(this, Player.class, 6.0F));

        this.targetSelector.addGoal(0, new OWSedationRetaliationGoal(this));
        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));

        this.lookControl = new LookControl(this) {
            @Override
            public void tick() {
                if (this.mob.getTarget() == null) {
                    super.tick();
                }
            }
        };
    }

    public static final List<Class<?>> TANK_ENTITIES = new ArrayList<>();
    public static final List<Class<?>> ASSASSIN_ENTITIES = new ArrayList<>();

    public static final List<Object> CARNIVOROUS_ENTITIES = List.of(
            OWEntityRegistry.KODIAK.get(),
            OWEntityRegistry.CROCODILE.get()
    );

    public static final List<Object> VEGETARIAN_ENTITIES = List.of(

    );

    public float getBaseHealth() {
        return this.entityData.get(BASE_HEALTH);
    }

    public void setBaseHealth(float health) {
        this.entityData.set(BASE_HEALTH, health);
    }

    public float getBaseDamage() {
        return this.entityData.get(BASE_DAMAGE);
    }

    public void setBaseDamage(float damage) {
        this.entityData.set(BASE_DAMAGE, damage);
    }

    public float getBaseSpeed() {
        return this.entityData.get(BASE_SPEED);
    }

    public void setBaseSpeed(float speed) {
        this.entityData.set(BASE_SPEED, speed);
    }

    private void executeQuestProgression(byte id) {
        if (!this.isTame() || this.isInResurrection() || this.isBaby()) return;

        if (id == 0 && !this.quest0isLocked) {
            this.quest0Progression += (int) this.getDamage();
            if (quest0Progression >= 300) this.finishQuest((byte) 0);
        }
        if (id == 1 && !this.quest1isLocked) {
            this.quest1Progression += hurtAmount;
            if (quest1Progression >= 200) this.finishQuest((byte) 1);
        }
        if (id == 2 && !this.quest2isLocked) {
            this.quest2Progression += lastRealHealDelta;
            if (quest2Progression >= 100) this.finishQuest((byte) 2);
        }
        if (id == 3 && !this.quest3isLocked) {
            double x = this.getX(), z = this.getZ();
            if (!Double.isNaN(lastTravelX)) {
                double dx = x - lastTravelX, dz = z - lastTravelZ;
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d < 20.0) travelAccumulator += d;
                while (travelAccumulator >= 1.0 && quest3Progression < 2000) {
                    quest3Progression++;
                    travelAccumulator -= 1.0;
                }
            }
            lastTravelX = x;
            lastTravelZ = z;
            if (quest3Progression >= 2000) this.finishQuest((byte) 3);
        }
        if (id == 4 && !this.quest4isLocked) {
            this.quest4Progression++;
            if (quest4Progression >= 1) this.finishQuest((byte) 4);
        }
        if (id == 5 && !this.quest5isLocked) {
            this.quest5Progression++;
            if (quest5Progression >= 1) this.finishQuest((byte) 5);
        }
        if (id == 6 && !this.quest6isLocked) {
            this.quest6Progression++;
            if (quest6Progression >= 25) this.finishQuest((byte) 6);
        }
        if (id == 7 && !this.quest7isLocked) {
            this.quest7Progression++;
            if (quest7Progression >= 1) this.finishQuest((byte) 7);
        }
        if (id == 8 && !this.quest8isLocked) {
            this.quest8Progression++;
            if (quest8Progression >= 1) this.finishQuest((byte) 8);
        }
        if (id == 9 && !this.quest9isLocked) {
            this.quest9Progression += (int) this.getDamage();
            if (quest9Progression >= 50) this.finishQuest((byte) 9);
        }
        if (id == 10 && !this.quest10isLocked) {
            this.quest10Progression++;
            if (quest10Progression >= 8) this.finishQuest((byte) 10);
        }
    }

    private void finishQuest(byte id) {
        if (!this.isTame()) return;
        double pitch = OWUtils.generateRandomInterval(0.8, 1.3);
        float xpReward = 0;

        if (id == 0) {
            this.quest0Progression = 0;
            this.quest0isLocked = true;
            xpReward = 7.5f;
        }
        if (id == 1) {
            this.quest1Progression = 0;
            this.quest1isLocked = true;
            xpReward = 7.5f;
        }
        if (id == 2) {
            this.quest2Progression = 0;
            this.quest2isLocked = true;
            xpReward = 7.5f;
        }
        if (id == 3) {
            this.quest3Progression = 0;
            this.quest3isLocked = true;
            xpReward = 7.5f;
        }
        if (id == 4) {
            this.quest4Progression = 0;
            this.quest4isLocked = true;
            xpReward = 7.5f;
        }
        if (id == 5) {
            this.quest5Progression = 0;
            this.quest5isLocked = true;
            xpReward = 7.5f;
        }
        if (id == 6) {
            this.quest6Progression = 0;
            this.quest6isLocked = true;
            xpReward = 7.5f;
        }
        if (id == 7) {
            this.quest7Progression = 0;
            this.quest7isLocked = true;
            xpReward = 7.5f;
        }
        if (id == 8) {
            this.quest8Progression = 0;
            this.quest8isLocked = true;
            xpReward = 7.5f;
        }
        if (id == 9) {
            this.quest9Progression = 0;
            this.quest9isLocked = true;
            xpReward = 7.5f;
        }
        if (id == 10) {
            this.quest10Progression = 0;
            this.quest10isLocked = true;
            xpReward = 7.5f;
        }

        grantQuestReward(id);
        OWAdvancementAwards.grant(this.getOwner(), OWAdvancements.HOMEWORK_DONE);

        if (this.getControllingPassenger() instanceof ServerPlayer rider
                && rider.getUUID().equals(this.getOwnerUUID())) {
            rider.playNotifySound(OWSounds.TAME_SUCCESS.get(), SoundSource.PLAYERS, 1.0f, (float) pitch);
        }
    }

    public boolean isQuestInProgress(DailyQuest quest) {
        if (quest == null) return false;
        int id = quest.getId();
        return this.activeQuest0 == id || this.activeQuest1 == id || this.activeQuest2 == id;
    }

    public int getState() {
        return this.entityData.get(STATE);
    }

    public void setState(int state) {
        this.entityData.set(STATE, state);
    }

    public boolean isFalling() {
        return this.entityData.get(IS_FALLING);
    }

    public void setFalling(boolean isFalling) {
        this.entityData.set(IS_FALLING, isFalling);
    }

    public boolean isPassive() {
        return this.entityData.get(IS_PASSIVE);
    }

    public void setPassive(boolean isPassive) {
        this.entityData.set(IS_PASSIVE, isPassive);
    }

    public boolean isAutoPickup() {
        return this.entityData.get(AUTO_PICKUP);
    }

    public void setAutoPickup(boolean value) {
        this.entityData.set(AUTO_PICKUP, value);
    }

    public boolean isFollowingOwner() {
        return this.entityData.get(FOLLOW_OWNER);
    }

    public void setFollowingOwner(boolean value) {
        this.entityData.set(FOLLOW_OWNER, value);
    }

    public boolean isAutoHeal() {
        return this.entityData.get(AUTO_HEAL);
    }

    public void setAutoHeal(boolean value) {
        this.entityData.set(AUTO_HEAL, value);
    }

    public boolean isDriven() {
        return this.isVehicle();
    }

    public boolean canAutoHealNow() {
        return this.isHealer()
                && this.isAutoHeal()
                && this.isTame()
                && this.isAlive()
                && !this.isBaby()
                && !this.isSitting()
                && !this.isVehicle()
                && !this.isPassenger()
                && !this.isInResurrection()
                && !this.isKnockedOut()
                && !this.isNapping()
                && this.getOwner() != null;
    }

    public int getSecondaryAttackCount() {
        return 1;
    }

    public int getSecondaryAttackIndex() {
        return Mth.positiveModulo(this.entityData.get(SECONDARY_ATTACK), Math.max(1, getSecondaryAttackCount()));
    }

    public void setSecondaryAttackIndex(int index) {
        int resolved = Mth.positiveModulo(index, Math.max(1, getSecondaryAttackCount()));
        if (resolved == this.entityData.get(SECONDARY_ATTACK)) return;
        this.entityData.set(SECONDARY_ATTACK, resolved);
        onSecondaryAttackChanged();
    }

    public static final int SECONDARY_SWITCH_COOLDOWN_TICKS = 10;

    private static final long NO_SECONDARY_SWITCH_YET = Long.MIN_VALUE;

    private long lastSecondarySwitchGameTime = NO_SECONDARY_SWITCH_YET;

    public boolean trySwitchSecondaryAttack(int index) {
        // Une charge en cours appartient à la carte qu'on tient. Retourner la carte sous elle laisse
        // le relâchement partir sur l'attaque d'à côté, avec l'état de charge de la précédente :
        // pose figée, coût prélevé sur la mauvaise, geste qui ne se termine jamais.
        if (isChargingAttack) return false;

        long now = this.level().getGameTime();

        if (lastSecondarySwitchGameTime != NO_SECONDARY_SWITCH_YET
                && now - lastSecondarySwitchGameTime < SECONDARY_SWITCH_COOLDOWN_TICKS) {
            return false;
        }

        int before = getSecondaryAttackIndex();
        setSecondaryAttackIndex(index);
        if (getSecondaryAttackIndex() == before) return false;

        lastSecondarySwitchGameTime = now;
        return true;
    }

    protected void onSecondaryAttackChanged() {
    }

    public int getSecondaryCooldownDuration() {
        return 0;
    }

    public int getSecondaryCooldown() {
        return this.entityData.get(SECONDARY_COOLDOWN);
    }

    public boolean isSecondaryOnCooldown() {
        return getSecondaryCooldown() > 0;
    }

    public int secondaryCooldownTicksFor(int attackId) {
        return getSecondaryCooldownDuration();
    }

    public int getSecondaryCooldownTotal() {
        int total = this.entityData.get(SECONDARY_COOLDOWN_TOTAL);
        return total > 0 ? total : getSecondaryCooldownDuration();
    }

    public void startSecondaryCooldown() {
        startSecondaryCooldown(getSecondaryCooldownDuration());
    }

    public void startSecondaryCooldown(int duration) {
        if (this.level().isClientSide()) return;
        if (duration <= 0) return;
        this.entityData.set(SECONDARY_COOLDOWN_TOTAL, duration);
        this.entityData.set(SECONDARY_COOLDOWN, duration);
    }

    protected void setSecondaryCooldown(int ticks) {
        if (this.level().isClientSide()) return;
        int clamped = Math.max(0, ticks);
        if (clamped > this.entityData.get(SECONDARY_COOLDOWN_TOTAL)) this.entityData.set(SECONDARY_COOLDOWN_TOTAL, clamped);
        this.entityData.set(SECONDARY_COOLDOWN, clamped);
    }

    private void tickSecondaryCooldown() {
        int remaining = getSecondaryCooldown();
        if (remaining > 0) this.entityData.set(SECONDARY_COOLDOWN, remaining - 1);
    }

    public boolean isShowTribeFlag() {
        return this.entityData.get(SHOW_TRIBE_FLAG);
    }

    public void setShowTribeFlag(boolean value) {
        this.entityData.set(SHOW_TRIBE_FLAG, value);
    }

    public boolean carriesTribeFlag() {
        return this.canRepresentTribe() && this.currentTeam != null && this.currentTeam.isChampion(this.getUUID())
                && this.isSaddled() && this.isShowTribeFlag()
                && this.isTame() && this.isAlive()
                && !this.isInvisible() && !this.isInResurrection();
    }

    public float getAcceleration() {
        return this.entityData.get(ACCELERATION);
    }

    public void setAcceleration(float getAcceleration) {
        this.entityData.set(ACCELERATION, getAcceleration);
    }

    public int getNecklaceColor() {
        return this.entityData.get(NECKLACE_COLOR);
    }

    public void setNecklaceColor(int necklaceColor) {
        this.entityData.set(NECKLACE_COLOR, necklaceColor);
    }

    public static final EntityDataAccessor<Integer> SKIN_INDEX = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<String> SKINS_UNLOCKED = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.STRING);
    public static final EntityDataAccessor<Integer> COSMETIC_QUEST_KILLS = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<Integer> FIGHT_COOLDOWN = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.INT);
    public boolean nbtRestoring = false;

    public static final EntityDataAccessor<Integer> PISTE_NODE = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.INT);
    public static final EntityDataAccessor<String> PISTE_UNLOCKED = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.STRING);
    public static final EntityDataAccessor<String> PISTE_LOCKED = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.STRING);
    public static final EntityDataAccessor<String> PISTE_CHOICES = SynchedEntityData.defineId(OWEntity.class, EntityDataSerializers.STRING);
    public static final boolean DEBUG_RESET_PISTE = false;

    public int getSkinIndex() {
        return this.entityData.get(SKIN_INDEX);
    }

    protected int getDefaultSkinIndex() {
        return 0;
    }

    public boolean isDefaultSkin(int skinIndex) {
        return skinIndex == this.getDefaultSkinIndex();
    }

    public void changeSkin(int skinIndex, boolean playingEffects) {
        this.entityData.set(SKIN_INDEX, skinIndex);
        if (playingEffects) playSkinChangeEffect();
    }

    public void changeSkinSilent(int skinIndex) {
        this.entityData.set(SKIN_INDEX, skinIndex);
    }

    private void equipDefaultSkinIfNeeded() {
        if (!this.isTame() || this.getSkinIndex() != 0) return;
        int defaultSkin = this.getDefaultSkinIndex();
        if (defaultSkin > 0) this.changeSkinSilent(defaultSkin);
    }

    public String getUnlockedSkinsRaw() {
        return this.entityData.get(SKINS_UNLOCKED);
    }

    public void setUnlockedSkinsRaw(String csv) {
        this.entityData.set(SKINS_UNLOCKED, csv == null ? "" : csv);
    }

    public java.util.Set<Integer> getUnlockedSkins() {
        return parsePisteIds(this.entityData.get(SKINS_UNLOCKED));
    }

    public boolean isSkinUnlocked(int skinIndex) {
        return skinIndex == 0 || getUnlockedSkins().contains(skinIndex);
    }

    public int getCosmeticQuestKills() {
        return this.entityData.get(COSMETIC_QUEST_KILLS);
    }

    public void setCosmeticQuestKills(int kills) {
        this.entityData.set(COSMETIC_QUEST_KILLS, Math.max(0, kills));
    }

    public void addCosmeticQuestKill() {
        setCosmeticQuestKills(getCosmeticQuestKills() + 1);
    }

    public void unlockSkin(int skinIndex) {
        if (skinIndex == 0) return;
        java.util.Set<Integer> ids = getUnlockedSkins();
        if (ids.add(skinIndex)) this.entityData.set(SKINS_UNLOCKED, joinPisteIds(ids));
    }

    protected void playSkinChangeEffect() {
        if (nbtRestoring) return;
        double cx = this.getX();
        double cy = this.getY();
        double cz = this.getZ();
        double halfHeight = this.getBbHeight() / 2.0;
        double ringRadius = this.getBbWidth() * 1.4;

        if (this.level() instanceof ServerLevel serverWorld) {
            serverWorld.sendParticles(ParticleTypes.FLASH, cx, cy + halfHeight, cz, 1, 0, 0, 0, 0);
            serverWorld.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, cx, cy + halfHeight, cz, 200, 0.4, 0.6, 0.4, 0.35);
            for (int i = 0; i < 80; i++) {
                double angle = (2 * Math.PI * i) / 16;
                serverWorld.sendParticles(ParticleTypes.END_ROD, cx + ringRadius * Math.cos(angle), cy + 0.1, cz + ringRadius * Math.sin(angle), 4, 0.05, 0.3, 0.05, 0.02);
            }
            for (int i = 0; i < 120; i++) {
                double t = (double) i / 24;
                double angle = t * 4 * Math.PI;
                double r = ringRadius * (1.0 - t * 0.5);
                serverWorld.sendParticles(ParticleTypes.ENCHANT, cx + r * Math.cos(angle), cy + t * this.getBbHeight() * 1.5, cz + r * Math.sin(angle), 2, 0.05, 0.05, 0.05, 0.01);
            }
            float pitch = (float) OWUtils.generateRandomInterval(0.9, 1.1);
            this.level().playSound(null, cx, cy, cz, SoundEvents.SLIME_JUMP, SoundSource.NEUTRAL, 0.6f, pitch);
        } else {
            var rand = this.getRandom();
            this.level().addParticle(ParticleTypes.FLASH, cx, cy + halfHeight, cz, 0, 0, 0);
            for (int i = 0; i < 200; i++) {
                this.level().addParticle(ParticleTypes.TOTEM_OF_UNDYING, cx, cy + halfHeight, cz,
                        (rand.nextDouble() - 0.5) * 0.7, (rand.nextDouble() - 0.5) * 1.2, (rand.nextDouble() - 0.5) * 0.7);
            }
            for (int i = 0; i < 80; i++) {
                double angle = (2 * Math.PI * i) / 16;
                double rx = cx + ringRadius * Math.cos(angle);
                double rz = cz + ringRadius * Math.sin(angle);
                for (int j = 0; j < 4; j++) {
                    this.level().addParticle(ParticleTypes.END_ROD, rx, cy + 0.1, rz,
                            (rand.nextDouble() - 0.5) * 0.1, rand.nextDouble() * 0.3, (rand.nextDouble() - 0.5) * 0.1);
                }
            }
            for (int i = 0; i < 120; i++) {
                double t = (double) i / 24;
                double angle = t * 4 * Math.PI;
                double r = ringRadius * (1.0 - t * 0.5);
                for (int j = 0; j < 2; j++) {
                    this.level().addParticle(ParticleTypes.ENCHANT,
                            cx + r * Math.cos(angle), cy + t * this.getBbHeight() * 1.5, cz + r * Math.sin(angle),
                            (rand.nextDouble() - 0.5) * 0.1, (rand.nextDouble() - 0.5) * 0.1, (rand.nextDouble() - 0.5) * 0.1);
                }
            }
            float pitch = (float) OWUtils.generateRandomInterval(0.9, 1.1);
            this.level().playLocalSound(cx, cy, cz, SoundEvents.SLIME_JUMP, SoundSource.NEUTRAL, 0.6f, pitch, false);
        }
    }

    @Nullable
    public BlockPos sitReturnPos;

    public void setSitting(boolean sitting) {
        this.sitReturnPos = null;
        this.entityData.set(SITTING, sitting);
        this.setOrderedToSit(sitting);
        if (sitting) {
            this.ejectPassengers();
        }
    }

    public boolean isSitting() {
        return this.entityData.get(SITTING);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> accessor) {
        super.onSyncedDataUpdated(accessor);
        if (SITTING.equals(accessor) && !this.firstTick) {
            this.sitTransitionStartTick = this.tickCount;
        }
    }

    public boolean isInSitTransition() {
        return this.sitTransitionStartTick >= 0 && this.tickCount - this.sitTransitionStartTick < this.sitTransitionTicks();
    }

    public void setUltimate(boolean isUltimate) {
        this.entityData.set(ULTIMATE, isUltimate);
    }

    public boolean isUltimate() {
        return this.entityData.get(ULTIMATE);
    }

    public float getXp() {
        return this.entityData.get(XP);
    }

    public void setXp(float xp) {
        this.entityData.set(XP, xp);
    }

    public boolean isBaby() {
        return this.entityData.get(IS_BABY);
    }

    public void setBaby(boolean isBaby) {
        this.entityData.set(IS_BABY, isBaby);
    }

    public int getXpStage() {
        return this.entityData.get(STAGE);
    }

    public void setXpStage(int xpStage) {
        this.entityData.set(STAGE, xpStage);
    }

    public int getLevel() {
        return this.entityData.get(LEVEL);
    }

    public void setLevel(int level) {
        this.entityData.set(LEVEL, level);
    }

    public boolean canLevelUp() {
        return true;
    }

    public int getLevelPoints() {
        return this.entityData.get(LEVEL_POINTS);
    }

    public void setLevelPoints(int level) {
        this.entityData.set(LEVEL_POINTS, level);
    }

    public int getPisteCurrentNode() {
        return this.entityData.get(PISTE_NODE);
    }

    public void setPisteCurrentNode(int nodeId) {
        this.entityData.set(PISTE_NODE, nodeId);
    }

    public java.util.Set<Integer> getPisteUnlockedNodes() {
        return parsePisteIds(this.entityData.get(PISTE_UNLOCKED));
    }

    public boolean isPisteNodeUnlocked(int nodeId) {
        return getPisteUnlockedNodes().contains(nodeId);
    }

    public void addPisteUnlockedNode(int nodeId) {
        java.util.Set<Integer> ids = getPisteUnlockedNodes();
        if (ids.add(nodeId)) this.entityData.set(PISTE_UNLOCKED, joinPisteIds(ids));
    }

    public java.util.Set<Integer> getPisteLockedNodes() {
        return parsePisteIds(this.entityData.get(PISTE_LOCKED));
    }

    public boolean isPisteNodeLocked(int nodeId) {
        return getPisteLockedNodes().contains(nodeId);
    }

    public void addPisteLockedNode(int nodeId) {
        java.util.Set<Integer> ids = getPisteLockedNodes();
        if (ids.add(nodeId)) this.entityData.set(PISTE_LOCKED, joinPisteIds(ids));
    }

    public String getPisteChoicesRaw() {
        return this.entityData.get(PISTE_CHOICES);
    }

    public int getPisteChoice(int nodeId) {
        String csv = this.entityData.get(PISTE_CHOICES);
        if (csv == null || csv.isEmpty()) return -1;
        for (String part : csv.split(",")) {
            int sep = part.indexOf(':');
            if (sep <= 0) continue;
            try {
                if (Integer.parseInt(part.substring(0, sep).trim()) == nodeId) {
                    return Integer.parseInt(part.substring(sep + 1).trim());
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return -1;
    }

    public void setPisteChoice(int nodeId, int optionIndex) {
        if (getPisteChoice(nodeId) != -1) return;
        String csv = this.entityData.get(PISTE_CHOICES);
        String entry = nodeId + ":" + optionIndex;
        this.entityData.set(PISTE_CHOICES, (csv == null || csv.isEmpty()) ? entry : csv + "," + entry);
    }

    private static java.util.Set<Integer> parsePisteIds(String csv) {
        java.util.Set<Integer> ids = new java.util.LinkedHashSet<>();
        if (csv == null || csv.isEmpty()) return ids;
        for (String part : csv.split(",")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                try {
                    ids.add(Integer.parseInt(trimmed));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return ids;
    }

    private static String joinPisteIds(java.util.Set<Integer> ids) {
        StringBuilder sb = new StringBuilder();
        for (int id : ids) {
            if (sb.length() > 0) sb.append(',');
            sb.append(id);
        }
        return sb.toString();
    }

    public boolean canReUpdatedDailyQuests() {
        return this.entityData.get(RE_UPDATED_QUESTS);
    }

    public void setReUpdatedDailyQuests(boolean canReUpdatedDailyQuests) {
        this.entityData.set(RE_UPDATED_QUESTS, canReUpdatedDailyQuests);
    }

    public double getResurrectionPercentage() {
        if (this.resurrectionTimer <= 0 || this.getResurrectionMaxTimer() <= 0) return 0;
        return ((double) this.resurrectionTimer / this.getResurrectionMaxTimer()) * 100;
    }

    public int getTamingPercentage() {
        return this.entityData.get(TAMING_PERCENTAGE);
    }

    public void setTamingPercentage(int actualTaming, int maxTaming) {
        if (actualTaming <= 0 && maxTaming <= 0 && this.isTame()) return;
        this.entityData.set(TAMING_PERCENTAGE, (int) (((double) actualTaming / maxTaming) * 100));
    }

    public float getMaturationPercentage() {
        return this.entityData.get(MATURATION_PERCENTAGE);
    }

    public void setMaturationPercentage(float actualMaturation, float maxMaturation) {
        if (actualMaturation <= 0 && maxMaturation <= 0 && this.isTame()) return;
        this.entityData.set(MATURATION_PERCENTAGE, (((float) actualMaturation / maxMaturation) * 100));
    }

    public int getSleepBarPercent() {
        return (int) (((double) getActualSleepingBar() / getMaxSleepingBar()) * 100);
    }

    public void resetSleepBar() {
        setActualSleepingBarTo(0);
    }

    public boolean isInFight() {
        return this.entityData.get(IS_IN_FIGHT);
    }

    public void setFighting(boolean isInFight) {
        if (isBaby()) isInFight = false;
        if (isInFight) this.fightingTime = FIGHT_COOLDOWN_TICKS;
        else this.fightingTime = 0;
        if (!this.level().isClientSide()) this.entityData.set(FIGHT_COOLDOWN, this.fightingTime);
        this.entityData.set(IS_IN_FIGHT, isInFight);
    }

    public int getFightCooldown() {
        return this.entityData.get(FIGHT_COOLDOWN);
    }

    public float getFightCooldownFraction() {
        int t = getFightCooldown();
        if (t <= 0) return 0f;
        if (t >= FIGHT_DECAY_TICKS) return 1f;
        return t / (float) FIGHT_DECAY_TICKS;
    }

    public float getDamageToClient() {
        return this.entityData.get(DAMAGE_TO_CLIENT);
    }

    public void setDamageToClient(float damage) {
        this.entityData.set(DAMAGE_TO_CLIENT, damage);
    }

    public boolean questsAreUpdated() {
        return this.entityData.get(QUESTS_ARE_UPDATED);
    }

    public void setUpdatingQuests(boolean questsAreUpdated) {
        this.entityData.set(QUESTS_ARE_UPDATED, questsAreUpdated);
    }

    private boolean ownerHasSeenQuestPeriod(long period) {
        net.minecraft.server.MinecraftServer server = this.getServer();
        UUID owner = this.getOwnerUUID();
        if (server == null || owner == null) return false;
        ServerPlayer master = server.getPlayerList().getPlayer(owner);
        return master != null && OWDailyQuests.hasSeenPeriod(master, period);
    }

    public ItemStackHandler getInventory() {
        return this.itemStackHandler;
    }

    public void passingLevel(boolean playSound) {
        setXp(Math.max(0, this.getXp() - this.getXpStage()));
        this.setLevel(this.getLevel() + 1);
        this.setLevelPoints(this.getLevelPoints() + 1);

        if (playSound) {
            this.playSound(SoundEvents.PLAYER_LEVELUP);
        }

        if (!this.level().isClientSide() && this.getLevel() % 10 == 0
                && this.getOwner() instanceof ServerPlayer owner) {
            net.tiew.operationWild.core.OWCurrency.grantWildCoins(owner, 1);
        }

        if (this.getLevel() >= 50) OWAdvancementAwards.grant(this.getOwner(), OWAdvancements.PEAK_CONDITION);

        notifyLevelUpClient();

        int xpStage = OWUtils.xpToNextLevel(this.getLevel());
        setXpStage(xpStage);
        if (isQuestInProgress(DailyQuestRegistry.quest6) && !this.level().isClientSide()) {
            this.executeQuestProgression((byte) 5);
        }
    }

    private void notifyLevelUpClient() {
        if (this.level().isClientSide()) return;

        for (Entity passenger : this.getPassengers()) {
            if (!(passenger instanceof ServerPlayer rider)) continue;
            OWNetworkHandler.sendToClient(
                    new net.tiew.operationWild.networking.packets.to_client.OWLevelUpPacket(
                            this.getLevel(), this.getEntityColor()),
                    rider);
        }
        if (this.getVehicle() instanceof ServerPlayer carrier) {
            OWNetworkHandler.sendToClient(
                    new net.tiew.operationWild.networking.packets.to_client.OWLevelUpPacket(
                            this.getLevel(), this.getEntityColor()),
                    carrier);
        }
    }

    public void gainLevelXp(float amount) {
        if (!isTame() || !canLevelUp() || this.getLevel() >= 50 || amount <= 0) return;

        setXpStage(OWUtils.xpToNextLevel(this.getLevel()));
        boolean hasLeveledUp = false;

        while (amount > 0 && this.getLevel() < 50) {
            float rest = getXpStage() - this.getXp();
            if (amount >= rest) {
                amount -= rest;
                passingLevel(!hasLeveledUp);
                hasLeveledUp = true;
                if (this.getLevel() >= 50) {
                    this.setXp(0);
                    break;
                }
            } else {
                this.setXp(this.getXp() + amount);
                amount = 0;
            }
        }
    }

    private static final float QUEST_XP_SCALE = 6.0f;

    private static final double XP_ORB_ATTRACT_RADIUS = 8.0;
    private static final double XP_ORB_PICKUP_RADIUS = 1.25;

    private void absorbNearbyXpOrbs() {
        java.util.List<ExperienceOrb> orbs = this.level().getEntitiesOfClass(
                ExperienceOrb.class, this.getBoundingBox().inflate(XP_ORB_ATTRACT_RADIUS));
        if (orbs.isEmpty()) return;

        Vec3 center = new Vec3(this.getX(), this.getY() + this.getBbHeight() * 0.5, this.getZ());
        for (ExperienceOrb orb : orbs) {
            if (!orb.isAlive()) continue;
            Vec3 toEntity = center.subtract(orb.position());
            double dist = toEntity.length();

            if (dist <= XP_ORB_PICKUP_RADIUS) {
                int value = orb.getValue();
                if (value > 0) {
                    gainLevelXp(value);
                    this.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.15f,
                            ((this.getRandom().nextFloat() - this.getRandom().nextFloat()) * 0.35f + 1.0f) * 2.0f);
                }
                orb.discard();
                if (this.getLevel() >= 50) return;
            } else if (dist > 0.01) {
                double pull = (1.0 - dist / XP_ORB_ATTRACT_RADIUS) * 0.12;
                orb.setDeltaMovement(orb.getDeltaMovement().add(toEntity.normalize().scale(pull)));
            }
        }
    }

    public boolean causeFallDamage(float v, float v1, DamageSource damageSource) {
        if (glide.absorbsFall() || this.absorbsFallDamage()) return false;
        if (this instanceof IOWCarriedCompanion companion && (companion.isCarried() || this.getVehicle() instanceof Player)) return false;
        int i = this.calculateFallDamage(v, v1);
        if (i <= 0) {
            return false;
        } else {
            this.hurt(damageSource, (float) i);
            if (this.isVehicle()) {
                for (Entity entity : this.getIndirectPassengers()) {
                    entity.hurt(damageSource, 0);
                }
            }

            this.playBlockFallSound();
            return true;
        }
    }

    @Override
    public void heal(float amount) {
        float before = this.getHealth();
        super.heal(amount);
        this.lastRealHealDelta = Math.max(0, Math.round(this.getHealth() - before));
    }

    public boolean canEatFood(ItemStack stack) {
        return foodHealAmount(stack, preferRawMeat(), preferCookedMeat()) > 0f;
    }

    private void tickFeeding() {
        if (this.isInFight() || this.getFightCooldown() > 0) {
            feedCooldown = FEED_INTERVAL_TICKS;
            return;
        }
        if (this.getHealth() >= this.getMaxHealth() || this.isDeadOrDying()) return;
        if (feedCooldown > 0) {
            feedCooldown--;
            return;
        }

        ItemStackHandler inventory = this.getInventory();
        if (inventory == null) return;
        ItemStack food = inventory.getStackInSlot(FOOD_SLOT);
        if (!canEatFood(food)) return;

        this.setItemFood(food.copy());
        healWithFood(food, AUTO_FEED_HEAL_MULTIPLIER);
        this.playSound(SoundEvents.CAMEL_EAT, 1.0f, 1.0f);
        food.shrink(1);
        this.setFoodCount(food.getCount());
        if (food.isEmpty()) {
            this.setFed(false);
            this.setItemFood(ItemStack.EMPTY);
        }
        feedCooldown = FEED_INTERVAL_TICKS;
    }

    public float foodHealAmount(ItemStack food, boolean preferRawMeat, boolean preferCookedMeat) {
        if (food == null || food.isEmpty()) return 0f;

        boolean raw = food.is(Tags.Items.FOODS_RAW_MEAT) || food.is(Tags.Items.FOODS_RAW_FISH);
        boolean cooked = food.is(Tags.Items.FOODS_COOKED_MEAT) || food.is(Tags.Items.FOODS_COOKED_FISH);
        boolean meat = raw || cooked || food.is(ItemTags.MEAT) || food.is(ItemTags.FISHES);
        boolean plant = food.is(Tags.Items.FOODS_VEGETABLE) || food.is(Tags.Items.FOODS_FRUIT);

        if (meat && (this.isCarnivorous() || this.isOmnivorous())) {
            if (preferRawMeat) return raw ? 4f : 2f;
            if (preferCookedMeat) return cooked ? 4f : 2f;
            return 3f;
        }
        if (plant && (this.isVegetarian() || this.isOmnivorous())) return 3f;
        return 0f;
    }

    public void healWithFood(ItemStack food, float healMultiplier) {
        float base = foodHealAmount(food, preferRawMeat(), preferCookedMeat());
        if (base <= 0f) return;

        this.heal(base * healMultiplier);
        healAmount = (int) (base * healMultiplier);
        if (isQuestInProgress(DailyQuestRegistry.quest3) && !this.level().isClientSide()) {
            this.executeQuestProgression((byte) 2);
        }
    }

    protected int calculateFallDamage(float v, float v1) {
        return Mth.ceil((v * 0.5F - 3.0F) * v1);
    }

    public float getScale() {
        return this.entityData.get(SCALE);
    }

    public void setScale(float scale) {
        this.entityData.set(SCALE, scale);
    }

    public boolean isFemale() {
        return this.entityData.get(IS_FEMALE);
    }

    public boolean isMale() {
        return !isFemale();
    }

    public void setGender(int gender) {
        this.entityData.set(IS_FEMALE, gender == 0);
    }

    public void setPrepareNap(boolean prepareNap) {
        this.entityData.set(PREPARE_NAP, prepareNap);
    }

    public boolean isPreparingNapping() {
        return this.entityData.get(PREPARE_NAP);
    }

    public void setAttacking(boolean isAttacking) {
        this.entityData.set(IS_ATTACKING, isAttacking);
    }

    public boolean isAttacking() {
        return this.entityData.get(IS_ATTACKING);
    }

    public void setRunning(boolean isRunning) {
        this.entityData.set(IS_RUNNING, isRunning);
    }

    public boolean isRunning() {
        return this.entityData.get(IS_RUNNING);
    }

    public boolean isPlayerControlledDeathRoll() {
        return false;
    }

    public boolean isGrabbing() {
        return false;
    }

    public String getNickname() {
        return this.entityData.get(NAME);
    }

    public void setNickname(String getNickname) {
        this.entityData.set(NAME, getNickname);
    }

    public float getVitalEnergy() {
        return this.entityData.get(VITAL_ENERGY);
    }

    public void setVitalEnergy(float getVitalEnergy) {
        getVitalEnergy = net.tiew.operationWild.entity.passives.OWSpeciesPassives.scaleEnergyGain(this, this.entityData.get(VITAL_ENERGY), getVitalEnergy);
        this.entityData.set(VITAL_ENERGY, Math.max(0f, getVitalEnergy));
    }

    public float getVitalEnergyBonus() {
        return this.entityData.get(VITAL_ENERGY_BONUS);
    }

    public void setVitalEnergyBonus(float bonus) {
        this.entityData.set(VITAL_ENERGY_BONUS, Math.max(0f, bonus));
    }

    protected int experienceRewardMin() {
        return 1;
    }

    protected int experienceRewardMax() {
        return 3;
    }

    @Override
    protected int getBaseExperienceReward() {
        int min = Math.max(0, experienceRewardMin());
        int max = Math.max(min, experienceRewardMax());
        if (max <= 0) return 0;
        return min + this.random.nextInt(max - min + 1) + this.getLevel() / 10;
    }

    protected boolean pausesEnergyRecovery() {
        return false;
    }

    public final float getVitalEnergyCapacity() {
        return getMaxVitalEnergy() + getVitalEnergyBonus();
    }

    public void setItemFood(ItemStack food) {
        this.entityData.set(ITEM_FOOD, food);
        this.setFoodCount(food.isEmpty() ? 0 : food.getCount());
    }

    public ItemStack getItemFood() {
        return this.entityData.get(ITEM_FOOD);
    }

    public int getFoodCount() {
        return this.entityData.get(FOOD_COUNT);
    }

    public void setFoodCount(int count) {
        this.entityData.set(FOOD_COUNT, count);
    }

    public int getResurrectionMaxTimer() {
        return this.entityData.get(RESURRECTION_MAX_TIMER);
    }

    public void setResurrectionMaxTimer(int maxTimer) {
        this.entityData.set(RESURRECTION_MAX_TIMER, maxTimer);
    }

    public boolean canDropSoul() {
        return this.entityData.get(CAN_DROP_SOUL);
    }

    public void setCanDropSoul(boolean canDropSoul) {
        this.entityData.set(CAN_DROP_SOUL, canDropSoul);
    }

    public boolean isInResurrection() {
        return this.entityData.get(IS_IN_RESURRECTION);
    }

    public void setResurrection(boolean isInResurrection) {
        this.entityData.set(IS_IN_RESURRECTION, isInResurrection);
    }

    public SoulData buildSoulData() {
        ResourceLocation typeId = BuiltInRegistries.ENTITY_TYPE.getKey(this.getType());
        UUID ownerUuid = this.getOwnerUUID() != null ? this.getOwnerUUID() : SoulData.NO_UUID;
        String ownerName = this.getOwner() != null ? this.getOwner().getName().getString()
                : (this.getCachedOwnerName() != null ? this.getCachedOwnerName() : "");
        String nickname = this.getNickname() != null ? this.getNickname() : "";
        CompoundTag teamTag = new CompoundTag();
        if (this.currentTeam != null) this.writeTeamToTag(teamTag);
        return new SoulData(typeId, this.getUUID(), ownerUuid, ownerName, nickname,
                this.isMale(), this.getMaxHealth(), this.getDamage(), this.getSpeed(),
                this.getScale(), this.getLevel(), this.getTypeVariant(), this.getSkinIndex(),
                this.getUnlockedSkinsRaw(), teamTag);
    }

    public ItemStack captureSoul() {
        ItemStack soulStack = new ItemStack(OWItems.ANIMAL_SOUL.get());
        soulStack.set(OWDataComponentTypes.SOUL_DATA.get(), this.buildSoulData());
        return soulStack;
    }

    public boolean shouldDropSoulOnDeath() {
        return this.canDropSoul() && this.isTame() && !this.isInResurrection() && !this.isBaby();
    }

    public void restoreFromSoul(SoulData data) {
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(data.maxHealth());
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(data.damage());
        this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(data.speed());
        this.setDamageToClient(data.damage());
        this.setGender(data.male() ? 1 : 0);
        this.setLevel(data.level());
        this.setLevelPoints(0);
        this.setScale(data.scale());
        this.setVariant(this, data.variant());
        this.setBaseHealth((float) this.getAttributeBaseValue(Attributes.MAX_HEALTH) * 1.3f);
        this.setBaseDamage((float) this.getAttributeBaseValue(Attributes.ATTACK_DAMAGE));
        this.setBaseSpeed((float) this.getAttributeBaseValue(Attributes.MOVEMENT_SPEED));
        if (!data.nickname().isEmpty()) this.setNickname(data.nickname());
        try {
            this.setUnlockedSkinsRaw(data.skinsUnlocked());
            if (data.skinIndex() != 0) this.changeSkinSilent(data.skinIndex());
        } catch (Exception ignored) {
        }
        if (data.hasTeam()) this.applyTeamFromTag(data.teamTag());
        this.setHealth(this.getMaxHealth());
    }

    public void writeTeamToTag(CompoundTag teamTag) {
        if (this.currentTeam == null) return;
        teamTag.putInt("teamId", currentTeam.getTeamId());
        teamTag.putString("teamName", currentTeam.getTeamName());
        teamTag.putString("teamOwnerUUID", currentTeam.getTeamOwnerUUID().toString());
        teamTag.putInt("teamColor", currentTeam.getTeamColor());
        teamTag.putInt("teamSecondaryColor", currentTeam.getTeamSecondaryColor());
        teamTag.putInt("teamMosaicPatternId", currentTeam.getTeamMosaicPattern().getId());
        teamTag.putString("teamCreationDate", currentTeam.getTeamCreationDate());

        ListTag pNames = new ListTag();
        for (String n : currentTeam.getPlayerNames()) pNames.add(net.minecraft.nbt.StringTag.valueOf(n));
        teamTag.put("playerNames", pNames);

        ListTag eNames = new ListTag();
        for (String n : currentTeam.getEntityNames()) eNames.add(net.minecraft.nbt.StringTag.valueOf(n));
        teamTag.put("entityNames", eNames);

        ListTag eUUIDs = new ListTag();
        for (UUID u : currentTeam.getEntityUUIDs()) eUUIDs.add(net.minecraft.nbt.StringTag.valueOf(u.toString()));
        teamTag.put("entityUUIDs", eUUIDs);

        ListTag pUUIDs = new ListTag();
        for (UUID u : currentTeam.getPlayerUUIDs()) pUUIDs.add(net.minecraft.nbt.StringTag.valueOf(u.toString()));
        teamTag.put("playerUUIDs", pUUIDs);

        byte[] pixels = currentTeam.getPaintPixels();
        teamTag.putByteArray("paintPixels", OWTeamMosaicPattern.packPixels3(pixels != null ? pixels : new byte[0]));
    }

    public void applyTeamFromTag(CompoundTag teamTag) {
        if (teamTag == null || teamTag.isEmpty()) return;
        List<String> pNames = new ArrayList<>();
        ListTag pTag = teamTag.getList("playerNames", Tag.TAG_STRING);
        for (int i = 0; i < pTag.size(); i++) pNames.add(pTag.getString(i));

        List<String> eNames = new ArrayList<>();
        ListTag eTag = teamTag.getList("entityNames", Tag.TAG_STRING);
        for (int i = 0; i < eTag.size(); i++) eNames.add(eTag.getString(i));

        List<UUID> eUUIDs = new ArrayList<>();
        if (teamTag.contains("entityUUIDs")) {
            ListTag euTag = teamTag.getList("entityUUIDs", Tag.TAG_STRING);
            for (int i = 0; i < euTag.size(); i++) {
                try {
                    eUUIDs.add(UUID.fromString(euTag.getString(i)));
                } catch (IllegalArgumentException ignored) {
                }
            }
        }

        UUID ownerUUID = UUID.fromString(teamTag.getString("teamOwnerUUID"));
        List<UUID> pUUIDs = new ArrayList<>();
        if (teamTag.contains("playerUUIDs")) {
            ListTag puTag = teamTag.getList("playerUUIDs", Tag.TAG_STRING);
            for (int i = 0; i < puTag.size(); i++) {
                try {
                    pUUIDs.add(UUID.fromString(puTag.getString(i)));
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
        if (pUUIDs.isEmpty()) pUUIDs.add(ownerUUID);

        byte[] savedPixels = OWTeamMosaicPattern.unpackPixels3(
                teamTag.contains("paintPixels") ? teamTag.getByteArray("paintPixels") : new byte[0],
                OWTeamMosaicPattern.CUSTOM_PAINT_PIXEL_COUNT);

        this.currentTeam = new OWTeam(
                teamTag.getInt("teamId"),
                teamTag.getString("teamName"),
                ownerUUID,
                teamTag.getInt("teamColor"),
                teamTag.contains("teamSecondaryColor") ? teamTag.getInt("teamSecondaryColor") : 0xFFFFFF,
                OWTeamMosaicPattern.byId(teamTag.contains("teamMosaicPatternId") ? teamTag.getInt("teamMosaicPatternId") : 0),
                new UUID[]{}, new OWEntity[]{},
                teamTag.getString("teamCreationDate"),
                pNames, eNames, savedPixels);
        this.currentTeam.setEntityUUIDs(eUUIDs);
        this.currentTeam.setPlayerUUIDs(pUUIDs);
    }

    public void setSleeping(boolean isSleeping) {
        this.entityData.set(IS_SLEEPING, isSleeping);
    }

    public boolean isSleeping() {
        return this.entityData.get(IS_SLEEPING);
    }

    public void setMaxSleepingBarTo(int maxSleep) {
        this.entityData.set(MAX_SLEEPING_BAR, maxSleep);
    }

    public int getMaxSleepingBar() {
        return this.entityData.get(MAX_SLEEPING_BAR);
    }

    public void setActualSleepingBarTo(int actualSleepingBar) {
        int max = this.getMaxSleepingBar();
        int value = max > 0 ? Math.min(actualSleepingBar, max) : actualSleepingBar;
        if (value > this.getActualSleepingBar()) this.somnolenceLossPause = SOMNOLENCE_LOSS_PAUSE;
        this.entityData.set(ACTUAL_SLEEPING_BAR, value);
    }

    public int getActualSleepingBar() {
        return this.entityData.get(ACTUAL_SLEEPING_BAR);
    }

    public void setBodyXRot(float getBodyXRot) {
        if (this.hasEffect(OWEffects.FEAR_EFFECT.getDelegate())) this.entityData.set(BODY_X_ROT, 0.0f);
        else this.entityData.set(BODY_X_ROT, getBodyXRot);
    }

    public float getBodyXRot() {
        return this.entityData.get(BODY_X_ROT);
    }

    public void setBodyYRot(float getBodYXRot) {
        if (this.hasEffect(OWEffects.FEAR_EFFECT.getDelegate())) this.entityData.set(BODY_Y_ROT, 0.0f);
        else this.entityData.set(BODY_Y_ROT, getBodYXRot);
    }

    public float getBodyYRot() {
        return this.entityData.get(BODY_Y_ROT);
    }

    public void setBodyZRot(float getBodyZRot) {
        if (this.hasEffect(OWEffects.FEAR_EFFECT.getDelegate())) this.entityData.set(BODY_Z_ROT, 0.0f);
        else this.entityData.set(BODY_Z_ROT, getBodyZRot);
    }

    public float getBodyZRot() {
        return this.entityData.get(BODY_Z_ROT);
    }

    public void setBodyYOffset(float getBodyXRot) {
        this.entityData.set(BODY_Y_OFFSET, getBodyXRot);
    }

    public float getBodyYOffset() {
        return this.entityData.get(BODY_Y_OFFSET);
    }

    public void setPanicLevel(float panicLevel) {
        this.entityData.set(PANIC_LEVEL, panicLevel);
    }

    public float getPanicLevel() {
        return this.entityData.get(PANIC_LEVEL);
    }

    public void setPanicBuck(int signedTicks) {
        this.entityData.set(PANIC_BUCK, signedTicks);
    }

    public int getPanicBuck() {
        return this.entityData.get(PANIC_BUCK);
    }

    public int getBuckTicks() {
        return java.lang.Math.abs(this.entityData.get(PANIC_BUCK));
    }

    public int getBuckSide() {
        return Integer.signum(this.entityData.get(PANIC_BUCK));
    }

    public boolean isPanicking() {
        return this.getPanicLevel() > 0f;
    }

    public void playPanicVoice(float pitch) {
        net.minecraft.sounds.SoundEvent voice = this.getAmbientSound();
        if (voice == null) voice = this.getHurtSound(this.damageSources().generic());
        if (voice != null) this.playSound(voice, 1.3f, pitch);
    }

    public static final int COMBAT_MEMORY_TICKS = 120;
    public static final double COMBAT_RANGE = 20.0;
    public static final double COMBAT_LEASH = 32.0;
    public static final float MARAUDER_COMBAT_SPEED_FACTOR = 1.2f;
    public static final float BERSERKER_RAGE_HEALTH_RATIO = 0.25f;
    public static final float BERSERKER_RAGE_COMBO_SPEED = 1.3f;
    public static final float BERSERKER_RAGE_DAMAGE_FACTOR = 1.25f;
    private int combatTargetSince;
    @Nullable
    private LivingEntity combatTargetRef;
    private int lastCombatTick = -COMBAT_MEMORY_TICKS - 1;

    public void markCombat() {
        this.lastCombatTick = this.tickCount;
    }

    public boolean isCombatRushing() {
        return this.entityData.get(COMBAT_RUSH);
    }

    public float combatRushSpeedFactor() {
        return this.isCombatRushing() ? MARAUDER_COMBAT_SPEED_FACTOR : 1f;
    }

    public boolean isBerserkerEnraged() {
        return this.isBerserker() && this.getHealth() <= this.getMaxHealth() * BERSERKER_RAGE_HEALTH_RATIO;
    }

    private void refreshCombatRush() {
        boolean rushing = this.isMarauder() && this.isAlive()
                && (this.tickCount - this.lastCombatTick <= COMBAT_MEMORY_TICKS || this.isInCombat());
        if (rushing != this.isCombatRushing()) this.entityData.set(COMBAT_RUSH, rushing);
    }

    public boolean isInCombat() {
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || this.distanceToSqr(target) > COMBAT_RANGE * COMBAT_RANGE) return false;
        if (target != combatTargetRef) {
            combatTargetRef = target;
            combatTargetSince = this.tickCount;
        }
        int now = this.tickCount;
        return now - combatTargetSince <= COMBAT_MEMORY_TICKS
                || now - this.getLastHurtByMobTimestamp() <= COMBAT_MEMORY_TICKS
                || now - this.getLastHurtMobTimestamp() <= COMBAT_MEMORY_TICKS;
    }

    public boolean combatHoldsOwnerFollow(LivingEntity owner) {
        if (!this.isInCombat()) return false;
        if (this.distanceToSqr(owner) <= COMBAT_LEASH * COMBAT_LEASH) return true;
        this.setTarget(null);
        return false;
    }

    public boolean isPilotRiding() {
        return this.getControllingPassenger() != null;
    }

    public boolean canStartNap() {
        return true;
    }

    public boolean hidesInfoOverlay() {
        return false;
    }

    public double napParticleHeight() {
        return 1.15;
    }

    public double napParticleForward() {
        return 1.25;
    }

    public void setNap(boolean nap) {
        this.entityData.set(NAPPING, nap);
    }

    public boolean isNapping() {
        return this.entityData.get(NAPPING);
    }

    public boolean isRestPosed() {
        return this.isNapping() || OWStun.isStunned(this);
    }

    public boolean usesAggressiveTaming() {
        return true;
    }

    public float sedatedFleeSpeed() {
        return 3.0f;
    }

    public boolean canClimbTowards(LivingEntity target) {
        return false;
    }

    public boolean isClimbingTowards(LivingEntity target) {
        return false;
    }

    @Override
    protected net.minecraft.world.entity.ai.navigation.PathNavigation createNavigation(Level level) {
        return new net.tiew.operationWild.entity.navigation.OWGroundPathNavigation(this, level);
    }

    public int blockBreakLevel() {
        return OWBreakLevel.NONE;
    }

    public int effectiveBlockBreakLevel() {
        return this.isBaby() ? OWBreakLevel.NONE : this.blockBreakLevel();
    }

    public int asleepSomnolenceLossInterval() {
        return this.sleepBarDownSpeed * SLEEPING_SOMNOLENCE_LOSS_FACTOR;
    }

    public int somnolenceLossInterval() {
        return this.isSleeping() ? this.asleepSomnolenceLossInterval() : this.sleepBarDownSpeed;
    }

    private boolean losesSomnolence() {
        return this.getActualSleepingBar() > 0 && this.somnolenceLossInterval() > 0;
    }

    public boolean isTamingFood(ItemStack stack) {
        return this.isFood(stack);
    }

    @Nullable
    public Item favoriteFoodTier2() {
        return null;
    }

    @Nullable
    public Item favoriteFoodTier3() {
        return null;
    }

    public int tamingFoodTier(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        if (stack.getItem() == this.favoriteFoodTier3()) return 3;
        if (stack.getItem() == this.favoriteFoodTier2()) return 2;
        return this.isTamingFood(stack) ? 1 : 0;
    }

    public boolean isTamingMeal(ItemStack stack) {
        return this.tamingFoodTier(stack) > 0;
    }

    @Override
    public boolean handleLeashAtDistance(Entity leashHolder, float distance) {
        if (!this.isKnockedOut()) return super.handleLeashAtDistance(leashHolder, distance);
        if (distance > LEASH_DRAG_SNAP) return true;
        if (!this.aggressiveTaming.isCollapsing()) this.dragTowards(leashHolder, distance);
        return false;
    }

    private void dragTowards(Entity leashHolder, float distance) {
        Vec3 motion = this.getDeltaMovement();
        if (distance <= LEASH_DRAG_SLACK) {
            this.setDeltaMovement(0, motion.y, 0);
            return;
        }
        double tension = (distance - LEASH_DRAG_SLACK) / (LEASH_DRAG_SNAP - LEASH_DRAG_SLACK);
        double speed = LEASH_DRAG_MAX_SPEED * tension / Math.max(1.0, this.getBbWidth() * 0.8);
        Vec3 pull = new Vec3(leashHolder.getX() - this.getX(), 0, leashHolder.getZ() - this.getZ()).normalize().scale(speed);
        double rise = this.horizontalCollision && this.onGround() ? LEASH_DRAG_CLIMB : motion.y;
        this.setDeltaMovement(pull.x, rise, pull.z);
        this.hasImpulse = true;

        float wanted = (float) (Mth.atan2(pull.z, pull.x) * Mth.RAD_TO_DEG) - 90.0f;
        float yaw = Mth.approachDegrees(this.getYRot(), wanted, LEASH_DRAG_TURN);
        this.setYRot(yaw);
        this.setYBodyRot(yaw);
        this.setYHeadRot(yaw);

        if (this.onGround() && this.level() instanceof ServerLevel level && (this.tickCount + this.getId()) % 4 == 0) {
            BlockState ground = this.getBlockStateOn();
            if (!ground.isAir()) {
                double spread = this.getBbWidth() * 0.35;
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground),
                        this.getX(), this.getY() + 0.05, this.getZ(), 3, spread, 0.02, spread, 0.05);
                if ((this.tickCount + this.getId()) % 12 == 0) {
                    this.playSound(ground.getSoundType(level, this.getOnPos(), this).getStepSound(), 0.5f, 0.6f);
                }
            }
        }
    }

    public boolean isKnockedOut() {
        return this.usesAggressiveTaming() && !this.isTame() && this.isSleeping() && !this.isInResurrection();
    }

    public boolean isSedatedFleeing() {
        return this.usesAggressiveTaming() && !this.isTame() && !this.isSleeping() && !this.isInResurrection()
                && this.getMaxSleepingBar() > 0 && this.getSleepBarPercent() >= OWAggressiveTaming.FLEE_THRESHOLD;
    }

    public void onSedationKnockOut() {
    }

    public List<OWSedationImpact> sedationImpacts() {
        return DEFAULT_SEDATION_IMPACTS;
    }

    public void playSedationVoice(float pitch) {
        SoundEvent voice = this.getAmbientSound();
        if (voice == null) voice = this.getHurtSound(this.damageSources().generic());
        if (voice != null) this.playSound(voice, 1.0f, pitch);
    }

    public void setRenderedHeadTop(Vec3 top) {
        this.renderedHeadTop = top;
        this.renderedHeadTick = this.tickCount;
    }

    public Vec3 getSedationHeadPosition() {
        if (this.renderedHeadTop != null && this.level().isClientSide() && this.tickCount - this.renderedHeadTick <= RENDERED_HEAD_LIFETIME) {
            return this.renderedHeadTop;
        }
        return this.restingHeadPosition();
    }

    public Vec3 restingHeadOffset() {
        return new Vec3(0.0, this.napParticleHeight(), this.napParticleForward());
    }

    public Vec3 restingHeadPosition() {
        Vec3 offset = this.restingHeadOffset();
        float yaw = this.yBodyRot * Mth.DEG_TO_RAD;
        double sin = Mth.sin(yaw);
        double cos = Mth.cos(yaw);
        return new Vec3(this.getX() - sin * offset.z + cos * offset.x,
                this.getY() + offset.y,
                this.getZ() + cos * offset.z + sin * offset.x);
    }

    public Vec3 mealMouthPosition() {
        Vec3 head = this.restingHeadPosition();
        return new Vec3(head.x, this.getY() + 0.25, head.z);
    }

    public float getSleepBarProgress() {
        int max = this.getMaxSleepingBar();
        return max <= 0 ? 0f : Mth.clamp(this.getActualSleepingBar() / (float) max, 0f, 1f);
    }

    public boolean isSedationAgitated() {
        if (!this.usesAggressiveTaming() || this.isTame()) return false;
        return this.getActualSleepingBar() > 0 || this.sedationResponse.isAlarmed() || this.breakout.isActive();
    }

    public boolean isTamingFury() {
        return this.entityData.get(TAMING_FURY);
    }

    private boolean feelsTamingFury() {
        if (this.isTame() || this.isBaby() || this.isKnockedOut() || this.isSleeping() || this.isNapping()) return false;
        if (this.isSedatedFleeing() || this.sedationResponse.isRetreating()) return false;
        return this.sedationResponse.isAlarmed() || this.breakout.isActive() || this.getActualSleepingBar() > 0;
    }

    public int getTamingHits() {
        return this.entityData.get(TAMING_HITS);
    }

    public void setTamingHits(int hits) {
        this.entityData.set(TAMING_HITS, Mth.clamp(hits, 0, OWAggressiveTaming.MAX_BONUS_POINTS));
    }

    public ItemStack getTamingMeal() {
        return this.entityData.get(TAMING_MEAL);
    }

    public void setTamingMeal(ItemStack meal) {
        this.entityData.set(TAMING_MEAL, meal);
    }

    public float getTamingDisplay(float partialTick) {
        return Mth.lerp(partialTick, this.tamingDisplayO, this.tamingDisplay);
    }

    public float getSomnolenceDisplay(float partialTick) {
        return Mth.lerp(partialTick, this.somnolenceDisplayO, this.somnolenceDisplay);
    }

    public float getMealBob(float partialTick) {
        return Mth.lerp(partialTick, this.mealBobO, this.mealBob);
    }

    public float swimPose(float partialTick) {
        return Mth.lerp(partialTick, this.swimPoseO, this.swimPose);
    }

    public float swimTime(float partialTick) {
        return Mth.lerp(partialTick, this.swimTimeO, this.swimTime);
    }

    protected boolean canSwimPose() {
        return !this.isPassenger() && !this.isKnockedOut();
    }

    private void tickSwimPose() {
        boolean afloat = this.isInWater() && !this.onGround() && this.getFluidHeight(FluidTags.WATER) > SWIM_MIN_DEPTH;
        this.swimAfloatTicks = Mth.clamp(this.swimAfloatTicks + (afloat ? 1 : -1), 0, SWIM_SETTLE_TICKS);

        if (this.swimAfloatTicks >= SWIM_SETTLE_TICKS) this.swimAfloat = true;
        else if (this.swimAfloatTicks == 0) this.swimAfloat = false;

        // Ressort amorti plutôt qu'une approche linéaire : à la surface, l'ancienne cible suivait le
        // compteur tick par tick et le poids montait puis redescendait par paliers visibles.
        this.swimPoseO = this.swimPose;
        float target = this.canSwimPose() && this.swimAfloat ? 1f : 0f;
        this.swimPoseVelocity += (target - this.swimPose) * SWIM_SPRING - this.swimPoseVelocity * SWIM_DAMPING;
        this.swimPose += this.swimPoseVelocity;
        if (this.swimPose <= 0f || this.swimPose >= 1f) {
            this.swimPose = Mth.clamp(this.swimPose, 0f, 1f);
            this.swimPoseVelocity = 0f;
        }

        this.swimTimeO = this.swimTime;
        if (this.swimPose <= 0f) {
            this.swimTime = 0f;
            this.swimTimeO = 0f;
            this.swimTempo = SWIM_TEMPO_IDLE;
            return;
        }
        float drive = Mth.clamp(this.walkAnimation.speed() * SWIM_DRIVE_GAIN, 0f, 1f);
        this.swimTempo += (Mth.lerp(drive, SWIM_TEMPO_IDLE, SWIM_TEMPO_MOVE) - this.swimTempo) * SWIM_TEMPO_RESPONSE;
        this.swimTime += 50f * this.swimTempo;
    }

    public float getSedatedHeadNod(float ageInTicks) {
        float partialTick = Mth.clamp(ageInTicks - this.tickCount, 0f, 1f);
        float bob = this.getMealBob(partialTick);
        float nod = bob <= 0f ? 0f : bob * (MEAL_HEAD_LIFT + MEAL_HEAD_NOD * Mth.sin(ageInTicks * MEAL_HEAD_NOD_SPEED));
        return nod + this.getWakeTwitch(partialTick);
    }

    private float getWakeTwitch(float partialTick) {
        return -WAKE_TWITCH_AMPLITUDE * this.getWakeTwitchAmount(partialTick);
    }

    public float getWakeTwitchAmount(float partialTick) {
        if (this.wakeTwitchTicks <= 0) return 0f;
        float progress = Mth.clamp((WAKE_TWITCH_DURATION - this.wakeTwitchTicks + partialTick) / WAKE_TWITCH_DURATION, 0f, 1f);
        return Mth.sin(progress * Mth.PI);
    }

    public boolean hasSedationAnimations() {
        return false;
    }

    public int sedationWakeTicks() {
        return 50;
    }

    public boolean isSedationWaking() {
        return this.sedationWakeLockTicks > 0;
    }

    private void tickSedationWakeLock() {
        boolean sleeping = this.isSleeping();
        if (this.wasSleepingOnServer && !sleeping && this.hasSedationAnimations()) {
            this.sedationWakeLockTicks = this.sedationWakeTicks();
        }
        if (sleeping) this.sedationWakeLockTicks = 0;
        this.wasSleepingOnServer = sleeping;
        if (this.sedationWakeLockTicks <= 0) return;
        this.sedationWakeLockTicks--;
        this.getNavigation().stop();
        Vec3 motion = this.getDeltaMovement();
        this.setDeltaMovement(0, this.onGround() ? 0 : motion.y, 0);
        this.hasImpulse = false;
    }

    public boolean isNearWaking() {
        return this.isKnockedOut() && this.getMaxSleepingBar() > 0 && this.getSleepBarPercent() < WAKE_WARNING_PERCENT;
    }

    private void fallAsleepFromSedation() {
        this.setSleeping(true);
        if (this.isKnockedOut()) this.aggressiveTaming.knockOut();
    }

    private void tickSedationClient() {
        float tamingTarget = this.getTamingPercentage();
        float somnolenceTarget = this.smoothSomnolencePercent();
        if (!this.sedationDisplayPrimed) {
            this.sedationDisplayPrimed = true;
            this.tamingDisplay = tamingTarget;
            this.somnolenceDisplay = somnolenceTarget;
        }
        this.tamingDisplayO = this.tamingDisplay;
        this.somnolenceDisplayO = this.somnolenceDisplay;
        this.tamingDisplay = approachDisplay(this.tamingDisplay, tamingTarget);
        this.somnolenceDisplay = approachDisplay(this.somnolenceDisplay, somnolenceTarget);

        boolean knockedOut = this.isKnockedOut();
        if (knockedOut && !this.knockedOutOnClient && this.tickCount > 5) {
            this.sedatedCollapseAnimationState.start(this.tickCount);
        }
        if (!knockedOut) this.sedatedCollapseAnimationState.stop();
        this.knockedOutOnClient = knockedOut;
        this.restAnimationState.animateWhen(this.isRestPosed() || this.isSleeping(), this.tickCount);
        this.sedationAnim.update(this.isSleeping(), this.tickCount);

        boolean eating = knockedOut && !this.getTamingMeal().isEmpty();
        this.sedatedMealAnimationState.animateWhen(eating, this.tickCount);
        this.mealBobO = this.mealBob;
        this.mealBob = Mth.approach(this.mealBob, eating ? 1f : 0f, 0.2f);

        if (this.wakeTwitchTicks > 0) {
            this.wakeTwitchTicks--;
        } else if (!eating && this.isNearWaking() && this.random.nextFloat() < WAKE_TWITCH_CHANCE) {
            this.wakeTwitchTicks = WAKE_TWITCH_DURATION;
        }

        if (knockedOut) this.spawnSedationParticles();
    }

    private float smoothSomnolencePercent() {
        int max = this.getMaxSleepingBar();
        if (max <= 0) return 0f;
        int actual = this.getActualSleepingBar();
        if (actual != this.observedSomnolence) {
            if (actual > this.observedSomnolence) this.somnolenceRiseTick = this.tickCount;
            this.observedSomnolence = actual;
            this.somnolenceStepTick = this.tickCount;
        }
        float value = actual;
        int lossStart = Math.max(this.somnolenceStepTick, this.somnolenceRiseTick + SOMNOLENCE_LOSS_PAUSE);
        if (this.losesSomnolence() && this.tickCount > lossStart) {
            value -= Math.min(1f, (this.tickCount - lossStart) / (float) this.somnolenceLossInterval());
        }
        return Mth.clamp(value / max, 0f, 1f) * 100f;
    }

    private static float approachDisplay(float current, float target) {
        float next = current + (target - current) * 0.15f;
        return Mth.abs(target - next) < 0.05f ? target : next;
    }

    private void spawnSedationParticles() {
        Vec3 head = this.getSedationHeadPosition();
        int clock = this.tickCount + this.getId();
        if (clock % OWAggressiveTaming.DIZZY_STAR_INTERVAL == 0) {
            this.level().addParticle(OWParticles.DIZZY_STAR.get(), head.x, head.y, head.z,
                    this.getId(), this.dizzyStarIndex++, 0.0);
        }
        if (clock % 23 < 3 && !this.isNearWaking()) {
            this.level().addParticle(OWParticles.NAP_PARTICLES.get(),
                    head.x + (this.random.nextDouble() - 0.5) * 0.2, head.y,
                    head.z + (this.random.nextDouble() - 0.5) * 0.2, 0.0, 0.0, 0.0);
        }
    }

    public float getSpeed() {
        float base = (float) this.getAttributeBaseValue(Attributes.MOVEMENT_SPEED) * this.platformLoadFactor() * this.combatRushSpeedFactor();
        return this.sedationResponse == null ? base : base * this.sedationResponse.chaseSpeedFactor() * this.tamingSpeedFactor() * this.fleeSpeedFactor();
    }

    private static final ResourceLocation PLATFORM_LOAD_MODIFIER = ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "platform_load");

    public float platformLoadFactor() {
        net.tiew.operationWild.entity.platform.OWPlatform owned = this.getPlatform();
        return owned == null ? 1f : owned.loadSpeedFactor();
    }

    private void refreshPlatformLoadModifier() {
        if (this.level().isClientSide()) return;
        net.minecraft.world.entity.ai.attributes.AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) return;
        float factor = this.platformLoadFactor();
        if (factor >= 1f) {
            speed.removeModifier(PLATFORM_LOAD_MODIFIER);
        } else {
            speed.addOrUpdateTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(PLATFORM_LOAD_MODIFIER,
                    factor - 1.0, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    public float getDamage() {
        return (float) this.getAttributeBaseValue(Attributes.ATTACK_DAMAGE);
    }

    public float getCombatDamage() {
        return (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * this.tamingDamageFactor()
                * (this.isBerserkerEnraged() ? BERSERKER_RAGE_DAMAGE_FACTOR : 1f);
    }

    public float fleeSpeedFactor() {
        return this.isFleeingDanger() ? FLEE_SPEED_FACTOR : 1f;
    }

    public boolean isFleeingDanger() {
        if (this.isTame() || this.sedationResponse == null) return false;
        return this.sedationResponse.isRetreating() || this.isSedatedFleeing();
    }

    public float tamingSpeedFactor() {
        return this.isTamingEngaged() ? TAMING_SPEED_FACTOR : 1f;
    }

    public float tamingDamageFactor() {
        return this.isTamingEngaged() ? TAMING_DAMAGE_FACTOR : 1f;
    }

    private boolean isTamingEngaged() {
        if (this.sedationResponse == null || this.breakout == null || this.level().isClientSide()) return false;
        return !this.isSleeping() && !this.isVehicle() && this.isSedationAgitated();
    }

    public InteractionResult createFoodHealingSystem(Player player, ItemStack itemStack, boolean preferRawMeat, boolean preferCookedMeat, boolean preferVegetables, float healingMultiplier) {
        if (this.isTame() && !this.level().isClientSide() && !isBaby()) {
            Item item = itemStack.getItem();
            if (this.getHealth() < getMaxHealth()) {
                if (CARNIVOROUS_ENTITIES.contains(this.getType())) {
                    if (itemStack.is(ItemTags.MEAT)) {
                        itemStack.shrink(1);
                        boolean itemIsCookedMeat = itemStack.is(Tags.Items.FOODS_RAW_MEAT) || itemStack.is(Tags.Items.FOODS_RAW_FISH);
                        boolean itemIsRawMeat = itemStack.is(Tags.Items.FOODS_COOKED_MEAT) || itemStack.is(Tags.Items.FOODS_COOKED_FISH);
                        if (itemIsRawMeat) {
                            if (preferRawMeat) {
                                heal(4 * healingMultiplier);
                                healAmount = (int) (4 * healingMultiplier);
                                if (isQuestInProgress(DailyQuestRegistry.quest3) && !this.level().isClientSide()) {
                                    this.executeQuestProgression((byte) 2);
                                }
                            } else {
                                heal(2 * healingMultiplier);
                                healAmount = (int) (2 * healingMultiplier);
                                if (isQuestInProgress(DailyQuestRegistry.quest3) && !this.level().isClientSide()) {
                                    this.executeQuestProgression((byte) 2);
                                }
                            }
                        } else if (itemIsCookedMeat) {
                            if (preferCookedMeat) {
                                heal(4 * healingMultiplier);
                                healAmount = (int) (4 * healingMultiplier);
                                if (isQuestInProgress(DailyQuestRegistry.quest3) && !this.level().isClientSide()) {
                                    this.executeQuestProgression((byte) 2);
                                }
                            } else {
                                heal(2 * healingMultiplier);
                                healAmount = (int) (2 * healingMultiplier);
                                if (isQuestInProgress(DailyQuestRegistry.quest3) && !this.level().isClientSide()) {
                                    this.executeQuestProgression((byte) 2);
                                }
                            }
                        }
                        this.playSound(SoundEvents.CAMEL_EAT);
                        return InteractionResult.SUCCESS;
                    }
                    player.swing(InteractionHand.MAIN_HAND, true);
                    return InteractionResult.SUCCESS;
                }
                if (VEGETARIAN_ENTITIES.contains(this.getType())) {
                    if (itemStack.is(Tags.Items.FOODS_VEGETABLE)) {
                        if (preferRawMeat) {
                            itemStack.shrink(1);
                            this.heal(4 * healingMultiplier);
                            healAmount = (int) (4 * healingMultiplier);
                            if (isQuestInProgress(DailyQuestRegistry.quest3) && !this.level().isClientSide()) {
                                this.executeQuestProgression((byte) 2);
                            }
                            this.playSound(SoundEvents.CAMEL_EAT);
                            return InteractionResult.SUCCESS;
                        }
                    }
                    player.swing(InteractionHand.MAIN_HAND, true);
                    return InteractionResult.SUCCESS;
                }
            }
        }
        return InteractionResult.PASS;
    }

    private float vitalityRoll = -1f;

    private float vitalityRoll() {
        if (this.vitalityRoll < 0f) this.vitalityRoll = this.random.nextFloat();
        return this.vitalityRoll;
    }

    public void setRandomScale(float actualScale, double minPurcent, double maxPurcent) {
        float randomScaleMultiplicator = (float) (minPurcent + (this.vitalityRoll() * (maxPurcent - minPurcent)));
        float newScale = randomScaleMultiplicator * actualScale;
        this.setScale(newScale);
    }

    public void setRandomAttributes(OWEntity entity, double actualHealth, double actualDamage, double actualSpeed) {
        double randomHealthMultiplicator = 0.8 + (entity.vitalityRoll() * (1.2 - 0.8));
        double randomDamageMultiplicator = 0.9 + (Math.random() * (1.1 - 0.9));
        double randomSpeedMultiplicator = 0.85 + (Math.random() * (1.05 - 0.85));

        double newHealth = randomHealthMultiplicator * actualHealth;
        double newDamage = randomDamageMultiplicator * actualDamage;
        double newSpeed = randomSpeedMultiplicator * actualSpeed;

        entity.getAttribute(Attributes.MAX_HEALTH).setBaseValue(newHealth);
        entity.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(newDamage);
        entity.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(newSpeed);

        entity.setHealth(entity.getMaxHealth());
        entity.setDamageToClient((float) newDamage);

    }

    public void setTamedAttributes(OWEntity entity, double actualHealth) {
        double healthMultiplicator = 1;
        if (actualHealth >= 80) healthMultiplicator = 1.05;
        else if (actualHealth >= 70) healthMultiplicator = 1.1;
        else if (actualHealth >= 60) healthMultiplicator = 1.2;
        else healthMultiplicator = entity.isBaby() ? 1.0f : 1.3f;

        entity.getAttribute(Attributes.MAX_HEALTH).setBaseValue(entity.getAttributeBaseValue(Attributes.MAX_HEALTH) * healthMultiplicator);
    }

    public void upgradeAttributes(OWEntity entity, Holder<Attribute> attribute) {
        if (attribute == null) return;
        if (this.getLevelPoints() <= 0) return;
        if (attribute == Attributes.MAX_HEALTH) {
            entity.getAttribute(Attributes.MAX_HEALTH).setBaseValue(entity.getAttribute(attribute).getBaseValue() + (1 * getArchetype().getHealthMultiplier()));
        } else if (attribute == Attributes.ATTACK_DAMAGE) {
            entity.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(entity.getAttribute(attribute).getBaseValue() + (0.15 * getArchetype().getDamageMultiplier()));
            setDamageToClient(entity.getDamage());
        } else if (attribute == Attributes.MOVEMENT_SPEED) {
            entity.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(entity.getAttribute(attribute).getBaseValue() + (0.002 * getArchetype().getDamageMultiplier()));
        }

        this.setLevelPoints(this.getLevelPoints() - 1);
    }

    public void upgradeVitalEnergy() {
        if (this.getLevelPoints() <= 0) return;

        setVitalEnergyBonus(getVitalEnergyBonus()
                + VITAL_ENERGY_UPGRADE_STEP * getArchetype().getEnergyMultiplier());
        this.setLevelPoints(this.getLevelPoints() - 1);
    }

    public double chooseValueForUpgradingAttributes(double min, double max, Holder<Attribute> attributes) {
        double multiplicator = 1.0;
        if (attributes == Attributes.ATTACK_DAMAGE) multiplicator = 0.1;
        else if (attributes == Attributes.MOVEMENT_SPEED) multiplicator = 0.002;
        return OWUtils.generateRandomInterval(min * multiplicator, max * multiplicator);
    }

    public static final float MIN_TURN_STEP = 6.0f;

    public void turnTowards(Vec3 direction) {
        turnTowards(direction, this.getRotationSpeed());
    }

    public void turnTowards(Vec3 direction, float factor) {
        if (direction.horizontalDistanceSqr() < 1.0E-6) return;
        float wanted = (float) (Mth.atan2(direction.z, direction.x) * Mth.RAD_TO_DEG) - 90.0F;
        float delta = Mth.wrapDegrees(wanted - this.getYRot());
        float step = delta * Mth.clamp(factor, 0f, 1f);

        float floor = Math.min(MIN_TURN_STEP, Math.abs(delta));
        if (Math.abs(step) < floor) step = Math.signum(delta) * floor;

        float yaw = this.getYRot() + step;
        this.setYRot(yaw);
        this.yBodyRot = yaw;
        this.yHeadRot = yaw;
    }

    public void setLookAt(double targetX, double targetY, double targetZ) {
        if (this.isTame() || this.getControllingPassenger() != null) {
            this.lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3(targetX, targetY, targetZ));
            return;
        }
        this.turnTowards(new Vec3(targetX - this.getX(), 0.0, targetZ - this.getZ()));
    }

    public void lookAtPosition(Vec3 targetPos) {
        Vec3 lookVector = targetPos.subtract(this.position());
        double horizontalDistance = Math.sqrt(lookVector.x * lookVector.x + lookVector.z * lookVector.z);
        float yaw = (float) (Math.atan2(lookVector.z, lookVector.x) * 180.0 / Math.PI) - 90.0f;
        float pitch = (float) -(Math.atan2(lookVector.y, horizontalDistance) * 180.0 / Math.PI);

        this.setYRot(yaw);
        this.setXRot(pitch);
    }

    public void destroyingBlock(int radius, Block block) {
        BlockPos entityPos = this.blockPosition();
        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    BlockPos checkPos = entityPos.offset(x, y, z);
                    BlockState state = this.level().getBlockState(checkPos);

                    if (block instanceof AirBlock) this.level().destroyBlock(checkPos, true);
                    else if (state.getBlock().defaultBlockState().is(block)) {
                        this.level().destroyBlock(checkPos, true);
                    }
                }
            }
        }
    }

    public boolean getDayOrNightTimeInterval(int hour1, int hour2) {
        int hour1Convert = hour1 - 6;
        int hour2Convert = hour2 - 6;

        int hour1Converted = hour1Convert * 1000;
        int hour2Converted = hour2Convert * 1000;

        if (this.level().getDayTime() >= hour1Converted && this.level().getDayTime() < hour2Converted) {
            return true;
        }
        return false;
    }

    public boolean isEntityLookingAtThis(Entity entity, double threshold) {
        Vec3 lookVec = entity.getLookAngle();
        Vec3 toThisVec = new Vec3(this.getX() - entity.getX(), this.getY() - entity.getY(), this.getZ() - entity.getZ()).normalize();

        double dotProduct = lookVec.x * toThisVec.x + lookVec.y * toThisVec.y + lookVec.z * toThisVec.z;
        return dotProduct > threshold;
    }

    private boolean hasReachedEnergyLimit = false;

    private boolean wasInWaterWhileRidden = false;
    private boolean riddenBreaching = false;
    private static final double BREACH_MIN_RISE = 0.02D;
    private static final double BREACH_MAX_RISE = 0.9D;

    private long saddleShieldDisabledUntil = 0L;
    @Nullable
    private OWSaddleShield.Pose[] reportedShieldPoses;
    private long reportedShieldPoseTime;
    public long lastShieldPoseReport = Long.MIN_VALUE;

    public boolean hasReachedEnergyLimit() {
        return hasReachedEnergyLimit;
    }

    public void setHasReachedEnergyLimit(boolean hasReachedEnergyLimit) {
        this.hasReachedEnergyLimit = hasReachedEnergyLimit;
    }

    private boolean hasReachedAttackEnergyLimit = false;

    public boolean hasReachedAttackEnergyLimit() {
        return hasReachedAttackEnergyLimit;
    }

    public void setHasReachedAttackEnergyLimit(boolean hasReachedAttackEnergyLimit) {
        this.hasReachedAttackEnergyLimit = hasReachedAttackEnergyLimit;
    }

    public void resetState() {
        if (this.getTarget() != null) {
            this.setState(0);
        } else this.setState(0);
    }

    public long gameTime() {
        return this.level().getGameTime();
    }

    public void swing(InteractionHand hand) {
        this.setState(1);
        this.lastPlay = gameTime();
        super.swing(hand);
    }

    public void createAttackSystem(int attackTime) {
        if (this.getState() != 0) {
            if (this.getState() == 1) {
                if (this.gameTime() - this.lastPlay > attackTime) {
                    this.resetState();
                }
            }
        }
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new OWInventoryMenu(id, inventory, this.itemStackHandler);
    }

    protected void resetRiddenSpeed() {
        this.currentSpeed = 0f;
        this.targetSpeed = 0f;
    }

    protected void carryRiddenSpeed(float speed) {
        this.currentSpeed = speed;
    }

    @Nullable
    public OWSlideProfile slideProfile() {
        return null;
    }

    public final boolean canSlide() {
        return slideProfile() != null;
    }

    protected boolean canSlideNow() {
        return this.isTame() && !this.isBaby() && !this.isInWater() && !this.isInLava()
                && !this.isSitting() && !this.isCombo() && !this.isImmobile() && !this.isKnockedOut();
    }

    @Nullable
    protected SoundEvent slideVoice() {
        return null;
    }

    protected double slideRunReference() {
        return Math.max(0.05, this.getSpeed() * (vehicleRunSpeedMultiplier() / 1.75f));
    }

    public int getSlideTick() {
        return this.entityData.get(SLIDE_TICK);
    }

    void setSlideTick(int tick) {
        this.entityData.set(SLIDE_TICK, tick);
    }

    public boolean isSliding() {
        return getSlideTick() > 0;
    }

    public boolean isSlideMotionActive() {
        return slide.isMotionActive();
    }

    public void requestSlide() {
        slide.request();
    }

    public void endSlide() {
        slide.end();
    }

    public void clientRequestSlide() {
        slide.clientRequest();
    }

    public float slideBlend(float partialTick) {
        return slide.blend(partialTick);
    }

    public float slideSteer(float partialTick) {
        return slide.steer(partialTick);
    }

    public float slideImpact(float partialTick) {
        return slide.impact(partialTick);
    }

    public float slideSpeedFactor(float partialTick) {
        return slide.speedFactor(partialTick);
    }

    public float slideFovModifier() {
        return slide.fovModifier();
    }

    @Nullable
    public OWGlideProfile glideProfile() {
        return null;
    }

    public final boolean canGlide() {
        return glideProfile() != null;
    }

    public boolean canGlideNow() {
        return !this.isSitting() && !this.isKnockedOut() && !this.isImmobile() && !this.isInWater() && !this.isInLava()
                && !this.isSliding() && !this.isSedationWaking();
    }

    @Nullable
    public SoundEvent glideFlapSound() {
        return null;
    }

    public boolean isGlidingSynced() {
        return this.entityData.get(GLIDING);
    }

    void setGlidingSynced(boolean gliding) {
        this.entityData.set(GLIDING, gliding);
    }

    public int getGlideTakeoffSerial() {
        return this.entityData.get(GLIDE_TAKEOFF);
    }

    void bumpGlideTakeoff() {
        this.entityData.set(GLIDE_TAKEOFF, getGlideTakeoffSerial() + 1);
    }

    public boolean isGliding() {
        if (this.level().isClientSide() && this.isControlledByLocalInstance() && this.getControllingPassenger() instanceof Player) {
            return glide.isLocalGliding();
        }
        return isGlidingSynced();
    }

    public boolean isGlideMotionActive() {
        return glide.ownsMotion();
    }

    public void requestGlideTakeoff(Player rider) {
        glide.serverTakeoff(rider);
    }

    public void requestGlide(boolean start) {
        glide.serverSetGliding(start);
    }

    public float glideBlend(float partialTick) {
        return glide.blend(partialTick);
    }

    public float glideRoll(float partialTick) {
        return glide.roll(partialTick);
    }

    public float glideTilt(float partialTick) {
        return glide.tilt(partialTick);
    }

    public float glideFlapSeconds(float partialTick) {
        return glide.flapSeconds(partialTick);
    }

    public float glideLandSeconds(float partialTick) {
        return glide.landSeconds(partialTick);
    }

    public float glideFovModifier() {
        return glide.fovModifier();
    }

    protected boolean ownsRiddenMotion() {
        return false;
    }

    protected boolean keepsRunInertia() {
        return false;
    }

    protected float acceleratedRunSpeed() {
        return ((this.getSpeed() / 3) * ((this.vehicleRunSpeedMultiplier() * (0.5f + ((float) (Math.min(100, getAcceleration())) / 100))) / 2) * 1.75f);
    }

    protected void afterRiddenTick(Player player, float yawOBefore, float yawBefore, float bodyBefore) {
    }

    protected boolean absorbsFallDamage() {
        return false;
    }

    protected float runningEnergyCost() {
        return 0.65f;
    }

    private static final float RIDDEN_SPEED_RESPONSE = 0.3f;

    protected static final float RIDDEN_SWIM_ACCEL_RESPONSE = 0.09f;
    protected static final float RIDDEN_SWIM_BRAKE_RESPONSE = 0.055f;
    private static final double RIDDEN_SWIM_ASCEND_SPEED = 0.04D;
    private static final float RIDDEN_SWIM_SURFACE_FRACTION = 0.25f;

    protected static final float RIDDEN_BRAKE_RESPONSE = 0.16f;

    protected boolean brakesRidden() {
        return false;
    }

    protected float riddenSpeedResponse(boolean accelerating) {
        return RIDDEN_SPEED_RESPONSE;
    }

    private float lastRiddenSpeed = 0f;

    private static final float RIDDEN_REVERSE_SPEED_RATIO = 0.2f;

    private float currentStrafeSpeed = 0f;

    protected boolean canStrafeRidden() {
        return false;
    }

    public boolean ridesEvenlyAllWays() {
        return false;
    }

    protected float riddenReverseSpeed() {
        return this.getSpeed() * RIDDEN_REVERSE_SPEED_RATIO;
    }

    protected float riddenStrafeSpeed(Player player) {
        return this.getSpeed() * RIDDEN_REVERSE_SPEED_RATIO;
    }

    private Vec3 riddenStrafeMovement(Player player, double speedDivider) {
        float target = 0f;
        if (this.canStrafeRidden() && player.xxa != 0 && !this.isSitting() && !this.jumping
                && !OWStun.isStunned(this) && !net.tiew.operationWild.entity.misc.SlothStatus.isOutOfTime(this) && !this.isImmobile() && !this.brakesRidden()) {
            target = Math.signum(player.xxa) * this.riddenStrafeSpeed(player);
        }
        currentStrafeSpeed += (target - currentStrafeSpeed) * RIDDEN_SPEED_RESPONSE;
        if (Math.abs(currentStrafeSpeed) < 1.0e-4f) currentStrafeSpeed = 0f;
        if (currentStrafeSpeed == 0f) return Vec3.ZERO;
        float yaw = this.getYRot() * Mth.DEG_TO_RAD;
        double strafe = currentStrafeSpeed / speedDivider;
        return new Vec3(Mth.cos(yaw) * strafe, 0.0D, Mth.sin(yaw) * strafe);
    }

    public float getRiddenSpeedVehicle(Player player) {
        float speed = this.computeRiddenSpeed(player);
        this.lastRiddenSpeed = speed;
        return speed;
    }

    protected float stopRidden() {
        currentSpeed = 0f;
        targetSpeed = 0f;
        lastRiddenSpeed = 0f;
        currentStrafeSpeed = 0f;
        return 0f;
    }

    private float computeRiddenSpeed(Player player) {
        if (this.isSitting() || this.jumping || OWStun.isStunned(this) || net.tiew.operationWild.entity.misc.SlothStatus.isOutOfTime(this)) return 0.0f;
        if (this.brakesRidden()) {
            float glide = lastRiddenSpeed * (1f - RIDDEN_BRAKE_RESPONSE);
            if (Math.abs(glide) < 1.0e-3f) glide = 0f;
            targetSpeed = 0f;
            currentSpeed = glide;
            return glide;
        }

        final boolean evenly = this.ridesEvenlyAllWays();
        final boolean reversing = player.zza < 0 && (evenly || !isRunning());
        final boolean idle = player.zza == 0 && (!this.isCombo() || evenly && player.xxa != 0);

        if (!evenly && !reversing && !idle && !this.onGround() && !this.isInWater()) return this.getSpeed();

        if (!reversing && !idle && isCombo()) {
            if ((this instanceof BoaEntity || this instanceof KangarooEntity) && this.isTame() && player.zza == 0)
                return 0.0f;
            if (this instanceof KodiakEntity kodiak) {
                if (kodiak.getComboAttack() == 3) {
                    return (this.getSpeed() / 3) * (vehicleComboSpeedMultiplier() / 4);
                }
            }
            if (vehicleComboSpeedMultiplier() != -1) {
                if (isChangeSpeedDuringCombo()) {
                    targetSpeed = (this.getSpeed() / 3) * (vehicleComboSpeedMultiplier() / 3);
                    return targetSpeed;
                }
            }
        }

        float target;
        if (reversing) {
            target = -this.riddenReverseSpeed();
        } else if (idle) {
            target = 0f;
        } else if (isRunning()) {
            if (canIncreasesSpeedDuringSprint() && !keepsRunInertia()) {
                return acceleratedRunSpeed();
            }
            target = canIncreasesSpeedDuringSprint() ? acceleratedRunSpeed() : this.getSpeed() * (vehicleRunSpeedMultiplier() / 1.75f);
        } else {
            target = (this.getSpeed() / 3) * (vehicleWalkSpeedMultiplier() / 2);
        }

        targetSpeed = target;
        if (canIncreasesSpeedDuringSprint() && !keepsRunInertia()) {
            currentSpeed = target;
            return currentSpeed;
        }
        currentSpeed += (target - currentSpeed)
                * slide.handoffResponse(riddenSpeedResponse(Math.abs(target) > Math.abs(currentSpeed)));
        if (Math.abs(currentSpeed) < 1.0e-4f) currentSpeed = 0f;
        return currentSpeed;
    }

    protected boolean walksSeabed() {
        return false;
    }

    protected double riddenBuoyancy() {
        return -0.01D;
    }

    protected double breachLaunch() {
        return 1.0D;
    }

    protected double riddenAscendSpeed() {
        if (this.getFluidHeight(FluidTags.WATER) <= this.getBbHeight() * RIDDEN_SWIM_SURFACE_FRACTION) return 0.0D;
        return RIDDEN_SWIM_ASCEND_SPEED;
    }

    private void travelRidden(Player player, Vec3 travelVector) {
        Vec3 vec3 = this.getRiddenInput(player, travelVector);
        this.tickRidden(player, vec3);
        boolean ownsMotion = this.isLeapingVehicle() || slide.ownsMotion() || glide.ownsMotion() || this.ownsRiddenMotion();

        try {
            if (this.isControlledByLocalInstance()) {
                boolean inWater = this.isInWater();
                Vec3 currentMovement = this.getDeltaMovement();
                // Sortie de l'eau en montant : la bête garde tout l'élan qu'elle avait sous l'eau et
                // décrit un vrai saut, au lieu d'être plafonnée à 0,1 puis recalée sur sa vitesse de
                // terre, ce qui la stoppait net à la surface.
                if (inWater || this.onGround()) {
                    this.riddenBreaching = false;
                } else if (this.wasInWaterWhileRidden && currentMovement.y > BREACH_MIN_RISE) {
                    this.riddenBreaching = true;
                    double rise = Math.min(currentMovement.y * this.breachLaunch(), BREACH_MAX_RISE);
                    this.setDeltaMovement(currentMovement.x, rise, currentMovement.z);
                }
                if (!ownsMotion && this.riddenBreaching) {
                    this.wasInWaterWhileRidden = false;
                } else if (!ownsMotion) {
                    Vec3 lookDirection = Vec3.directionFromRotation(inWater && !this.walksSeabed() ? this.getXRot() : 0, this.getYRot()).normalize();
                    double speedDivider = inWater ? vehicleWaterSpeedDivider() : 1;
                    double speedPerTick = getRiddenSpeedVehicle(player) / speedDivider;
                    Vec3 strafe = this.riddenStrafeMovement(player, speedDivider);
                    double yMovement;
                    if (inWater && !this.walksSeabed()) {
                        yMovement = lookDirection.y * speedPerTick + riddenBuoyancy();
                        if (riddenAscendSpeed() != 0.0D && this.level().isClientSide()
                                && net.tiew.operationWild.client.OWClientHooks.isJumpKeyDown()) {
                            yMovement += riddenAscendSpeed();
                        }
                    } else {
                        yMovement = currentMovement.y;
                    }
                    this.setDeltaMovement(new Vec3(lookDirection.x * speedPerTick + strafe.x, yMovement, lookDirection.z * speedPerTick + strafe.z));
                    this.wasInWaterWhileRidden = inWater;
                }
                this.travel(ownsMotion ? Vec3.ZERO : vec3);

            } else if (this.level().isClientSide()) {
                this.calculateEntityAnimation(false);
                this.setDeltaMovement(Vec3.ZERO);
                this.tryCheckInsideBlocks();

            } else {
                if (this instanceof CrocodileEntity) {
                    Vec3 cur = this.getDeltaMovement();
                    double yVel;

                    if (this.isLeapingVehicle()) {
                        if (!this.onGround() && !this.isInWater() && !this.isNoGravity() && !this.hasEffect(MobEffects.LEVITATION)) {
                            yVel = Math.max(cur.y - this.getGravity(), this.leapingFallLimit());
                        } else {
                            yVel = cur.y;
                        }
                        this.setDeltaMovement(cur.x, yVel, cur.z);
                        this.move(MoverType.SELF, new Vec3(cur.x, yVel, cur.z));
                    } else if (!this.onGround() && !this.isInWater() && !this.isNoGravity() && !this.hasEffect(MobEffects.LEVITATION)) {
                        yVel = Math.max(cur.y - this.getGravity(), -0.08);
                        this.setDeltaMovement(0, yVel, 0);
                        this.move(MoverType.SELF, new Vec3(0, yVel, 0));
                    } else {
                        yVel = this.isInWater() ? 0.0 : cur.y;
                        this.setDeltaMovement(0, yVel, 0);
                    }

                    this.tryCheckInsideBlocks();
                } else {
                    this.setDeltaMovement(Vec3.ZERO);
                }
            }
        } catch (Exception e) {
            this.setRunning(false);
            this.setDeltaMovement(Vec3.ZERO);
            OW_LOGGER.warn("Mouvement de monture {} en echec, setRunning(false) applique", this.getName().getString(), e);
        }
    }

    @Override
    public boolean isControlledByLocalInstance() {
        if (this.getControllingPassenger() instanceof Player && !this.level().isClientSide()) {
            return false;
        }
        return super.isControlledByLocalInstance();
    }

    @Override
    public boolean canCollideWith(Entity entity) {
        return super.canCollideWith(entity);
    }

    @Override
    protected double getDefaultGravity() {
        return super.getDefaultGravity();
    }

    @Override
    public void aiStep() {
        if (this instanceof Submarine) {
            super.aiStep();
            return;
        }

        if (this.noJumpDelay > 0) {
            --this.noJumpDelay;
        }

        if (this.isControlledByLocalInstance()) {
            this.lerpSteps = 0;
            this.syncPacketPositionCodec(this.getX(), this.getY(), this.getZ());

            if (this.jumping && this.isAffectedByFluids()) {
                FluidType fluidType = this.getMaxHeightFluidType();
                double d3;
                if (!fluidType.isAir()) {
                    d3 = this.getFluidTypeHeight(fluidType);
                } else if (this.isInLava()) {
                    d3 = this.getFluidHeight(FluidTags.LAVA);
                } else {
                    d3 = this.getFluidHeight(FluidTags.WATER);
                }

                boolean flag = this.isInWater() && d3 > (double) 0.0F;
                double d4 = this.getFluidJumpThreshold();
                if (!flag || this.onGround() && !(d3 > d4)) {
                    if (!this.isInLava() || this.onGround() && !(d3 > d4)) {
                        if (fluidType.isAir() || this.onGround() && !(d3 > d4)) {
                            if ((this.onGround() || flag && d3 <= d4) && this.noJumpDelay == 0) {
                                this.jumpFromGround();
                                this.noJumpDelay = 10;
                            }
                        } else {
                            this.jumpInFluid(fluidType);
                        }
                    } else {
                        this.jumpInFluid((FluidType) NeoForgeMod.LAVA_TYPE.value());
                    }
                } else {
                    this.jumpInFluid((FluidType) NeoForgeMod.WATER_TYPE.value());
                }
            } else {
                this.noJumpDelay = 0;
            }
        }

        if (this.lerpSteps > 0) {
            this.lerpPositionAndRotationStep(this.lerpSteps, this.lerpX, this.lerpY, this.lerpZ, this.lerpYRot, this.lerpXRot);
            --this.lerpSteps;
        } else if (!this.isEffectiveAi()) {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.98));
        }

        if (this.lerpHeadSteps > 0) {
            this.lerpHeadRotationStep(this.lerpHeadSteps, this.lerpYHeadRot);
            --this.lerpHeadSteps;
        }

        Vec3 vec3 = this.getDeltaMovement();
        double d0 = vec3.x;
        double d1 = vec3.y;
        double d2 = vec3.z;
        if (java.lang.Math.abs(vec3.x) < 0.003) {
            d0 = (double) 0.0F;
        }

        if (java.lang.Math.abs(vec3.y) < 0.003) {
            d1 = (double) 0.0F;
        }

        if (java.lang.Math.abs(vec3.z) < 0.003) {
            d2 = (double) 0.0F;
        }

        this.setDeltaMovement(d0, d1, d2);
        this.level().getProfiler().push("ai");
        if (this.isImmobile() || this.isKnockedOut() || this.isSedationWaking()) {
            this.jumping = false;
            this.xxa = 0.0F;
            this.zza = 0.0F;
        } else if (this.isEffectiveAi()) {
            this.level().getProfiler().push("newAi");
            this.serverAiStep();
            this.level().getProfiler().pop();
        }

        this.level().getProfiler().pop();
        this.level().getProfiler().push("jump");
        if (this.jumping && this.isAffectedByFluids()) {
            FluidType fluidType = this.getMaxHeightFluidType();
            double d3;
            if (!fluidType.isAir()) {
                d3 = this.getFluidTypeHeight(fluidType);
            } else if (this.isInLava()) {
                d3 = this.getFluidHeight(FluidTags.LAVA);
            } else {
                d3 = this.getFluidHeight(FluidTags.WATER);
            }

            boolean flag = this.isInWater() && d3 > (double) 0.0F;
            double d4 = this.getFluidJumpThreshold();
            if (!flag || this.onGround() && !(d3 > d4)) {
                if (!this.isInLava() || this.onGround() && !(d3 > d4)) {
                    if (fluidType.isAir() || this.onGround() && !(d3 > d4)) {
                        if ((this.onGround() || flag && d3 <= d4) && this.noJumpDelay == 0) {
                            this.jumpFromGround();
                            this.noJumpDelay = 10;
                        }
                    } else {
                        this.jumpInFluid(fluidType);
                    }
                } else {
                    this.jumpInFluid((FluidType) NeoForgeMod.LAVA_TYPE.value());
                }
            } else {
                this.jumpInFluid((FluidType) NeoForgeMod.WATER_TYPE.value());
            }
        } else {
            this.noJumpDelay = 0;
        }

        this.level().getProfiler().pop();
        this.level().getProfiler().push("travel");
        this.xxa *= 0.98F;
        this.zza *= 0.98F;
        this.updateFallFlying();
        AABB aabb = this.getBoundingBox();
        Vec3 vec31 = new Vec3((double) this.xxa, (double) this.yya, (double) this.zza);
        if (this.hasEffect(MobEffects.SLOW_FALLING) || this.hasEffect(MobEffects.LEVITATION)) {
            this.resetFallDistance();
        }

        label111:
        {
            LivingEntity var17 = this.getControllingPassenger();
            if (var17 instanceof Player player) {
                if (this.isAlive()) {
                    this.travelRidden(player, vec31);
                    break label111;
                }
            }

            if (this.getControllingPassenger() == null) this.travel(vec31);
        }

        this.level().getProfiler().pop();
        this.level().getProfiler().push("freezing");
        if (!this.level().isClientSide && !this.isDeadOrDying()) {
            int i = this.getTicksFrozen();
            if (this.isInPowderSnow && this.canFreeze()) {
                this.setTicksFrozen(java.lang.Math.min(this.getTicksRequiredToFreeze(), i + 1));
            } else {
                this.setTicksFrozen(java.lang.Math.max(0, i - 2));
            }
        }

        this.removeFrost();
        this.tryAddFrost();
        if (!this.level().isClientSide && this.tickCount % 40 == 0 && this.isFullyFrozen() && this.canFreeze()) {
            this.hurt(this.damageSources().freeze(), 1.0F);
        }

        this.level().getProfiler().pop();
        this.level().getProfiler().push("push");
        if (this.autoSpinAttackTicks > 0) {
            --this.autoSpinAttackTicks;
            this.checkAutoSpinAttack(aabb, this.getBoundingBox());
        }

        this.pushEntities();
        this.level().getProfiler().pop();
        if (!this.level().isClientSide && this.isSensitiveToWater() && this.isInWaterRainOrBubble()) {
            this.hurt(this.damageSources().drown(), 1.0F);
        }


        if (!this.level().isClientSide() && this.isAutoPickup() && this.getInventory() != null) {
            List<ItemEntity> nearbyItems = this.level().getEntitiesOfClass(ItemEntity.class, this.getBoundingBox().inflate(1.5),
                    entity -> !entity.isRemoved() && !entity.getItem().isEmpty());
            for (ItemEntity itemEntity : nearbyItems) {
                absorbGroundItem(itemEntity);
            }
        }

    }

    public int[] autoPickupSlots() {
        return new int[]{1};
    }

    public boolean absorbGroundItem(ItemEntity itemEntity) {
        IItemHandler itemHandler = this.getInventory();
        if (itemHandler == null || itemEntity.isRemoved()) return false;
        ItemStack groundStack = itemEntity.getItem();
        if (groundStack.isEmpty()) return false;
        boolean absorbed = false;
        for (int slot : autoPickupSlots()) {
            if (slot < 0 || slot >= itemHandler.getSlots()) continue;
            ItemStack stack = itemHandler.getStackInSlot(slot);
            if (stack.isEmpty() || !ItemStack.isSameItemSameComponents(stack, groundStack)) continue;
            int amountToAdd = java.lang.Math.min(stack.getMaxStackSize() - stack.getCount(), groundStack.getCount());
            if (amountToAdd <= 0) continue;
            stack.grow(amountToAdd);
            groundStack.shrink(amountToAdd);
            absorbed = true;
            if (slot == 1) {
                this.setFoodCount(stack.getCount());
                if (!this.isFed()) this.setFed(true);
            }
            if (groundStack.isEmpty()) break;
        }
        if (!absorbed) return false;
        if (groundStack.isEmpty()) itemEntity.discard();
        else itemEntity.setItem(groundStack);
        this.playSound(SoundEvents.ITEM_PICKUP, 0.2F,
                ((this.getRandom().nextFloat() - this.getRandom().nextFloat()) * 0.7F + 1.0F) * 2.0F);
        return true;
    }

    public boolean canAttack() {
        return canAttack;
    }

    public void setCanAttack(boolean canAttack) {
        this.canAttack = canAttack;
    }

    private void updateFallFlying() {
        boolean flag = this.getSharedFlag(7);
        if (flag && !this.onGround() && !this.isPassenger() && !this.hasEffect(MobEffects.LEVITATION)) {
            ItemStack itemstack = this.getItemBySlot(EquipmentSlot.CHEST);
            flag = itemstack.canElytraFly(this) && itemstack.elytraFlightTick(this, this.fallFlyTicks);
        } else {
            flag = false;
        }

        if (!this.level().isClientSide) {
            this.setSharedFlag(7, flag);
        }

    }

    @Override
    public boolean doHurtTarget(Entity entity) {
        if (this.isSleeping() || this.isSedationWaking()) return false;
        if (this.isTame()) {
            this.setFighting(true);
            fightingTime = 200;
        }
        if (isQuestInProgress(DailyQuestRegistry.quest1) && !this.level().isClientSide()) {
            if (!isPilotRiding()) {
                this.executeQuestProgression((byte) 0);
            }
        }
        if (isQuestInProgress(DailyQuestRegistry.quest10) && entity instanceof LivingEntity living && living.getMaxHealth() > this.getMaxHealth() && !this.level().isClientSide()) {
            if (!isPilotRiding()) {
                this.executeQuestProgression((byte) 9);
            }
        }
        return super.doHurtTarget(entity);
    }

    @Override
    public boolean hurt(DamageSource damageSource, float amount) {
        Entity directEntity = damageSource.getDirectEntity();
        boolean sedative = directEntity instanceof TranquilizerArrow || directEntity instanceof SlingshotProjectile
                || directEntity instanceof TranquilizerWoodenStinger || directEntity instanceof TranquilizerDart;
        if (this.isRitualThrall()) sedative = false;
        if (sedative && !this.getValidTamingProjectiles().contains(directEntity.getType())) {
            if (!this.level().isClientSide()) this.shatterTamingProjectile(directEntity, damageSource);
            return false;
        }
        if (sedative && this.isKnockedOut()) {
            if (this.level().isClientSide()) return false;
            float headshotFactor = this.isSedativeHeadshot(directEntity) ? HEADSHOT_SOMNOLENCE_FACTOR : 1f;
            this.aggressiveTaming.onSedatedWhileKnockedOut(damageSource, this.sedativePower(directEntity, amount, headshotFactor));
            this.level().broadcastDamageEvent(this, damageSource);
            return true;
        }

        boolean isTankAndReduceDmg = this.isTank() && (damageSource.is(DamageTypes.MOB_ATTACK) || damageSource.is(DamageTypes.PLAYER_ATTACK) || damageSource.is(DamageTypes.GENERIC));
        boolean willTakeDamage = super.hurt(damageSource, amount * (isTankAndReduceDmg ? 0.8f : 1.0f));

        if (willTakeDamage) {
            if (sedative && this.usesAggressiveTaming() && !this.isTame()) {
                this.aggressiveTaming.onSedated(damageSource);
            }
            if (sedative) {
                if (isSleeping()) return false;
                float headshotFactor = this.isSedativeHeadshot(directEntity) ? HEADSHOT_SOMNOLENCE_FACTOR : 1f;
                this.setActualSleepingBarTo(this.getActualSleepingBar() + this.sedativePower(directEntity, amount, headshotFactor));
                if (getActualSleepingBar() >= getMaxSleepingBar()) {
                    fallAsleepFromSedation();
                    if (headshotFactor > 1f) OWAdvancementAwards.grant(damageSource.getEntity(), OWAdvancements.BULLSEYE);
                }
            } else if (this.isKnockedOut()) {
                this.aggressiveTaming.onHit(damageSource);
            }
            if (sedative) this.sedationResponse.onSedativeHit(damageSource);
        }

        lastVisibleTarget = (LivingEntity) damageSource.getEntity();
        quest10Progression = 0;
        this.setNap(false);
        fightingTime = 200;
        this.setFighting(true);
        hurtAmount = (int) amount;
        if (isQuestInProgress(DailyQuestRegistry.quest2) && !this.level().isClientSide()) {
            this.executeQuestProgression((byte) 1);
        }

        return willTakeDamage;
    }

    public void receiveSedativeShock(DamageSource source, int somnolence) {
        if (this.level().isClientSide() || !this.isAlive() || this.isRitualThrall() || this.getMaxSleepingBar() <= 0) return;
        int power = (int) (somnolence * this.sedativeResistanceFactor());
        if (this.isKnockedOut()) {
            this.aggressiveTaming.onShockedWhileKnockedOut(source, power);
            return;
        }
        if (this.isSleeping()) return;
        if (this.usesAggressiveTaming() && !this.isTame()) this.aggressiveTaming.onSedated(source);
        this.setActualSleepingBarTo(this.getActualSleepingBar() + power);
        if (this.getActualSleepingBar() >= this.getMaxSleepingBar()) this.fallAsleepFromSedation();
        this.sedationResponse.onSedativeHit(source);
    }

    private int sedativePower(Entity projectile, float amount, float headshotFactor) {
        float factor = headshotFactor * this.sedativeResistanceFactor();
        if (projectile instanceof TranquilizerWoodenStinger) {
            return (int) (TranquilizerWoodenStinger.TRANQUILIZER_EFFECTIVENESS * factor);
        }
        if (projectile instanceof TranquilizerDart dart) {
            return (int) (dart.getTranquilizerEffectiveness() * factor);
        }
        if (amount <= SEDATIVE_MIN_DAMAGE) return 0;
        int effectiveness = projectile instanceof TranquilizerArrow ? TranquilizerArrow.TRANQUILIZER_EFFECTIVENESS
                : projectile instanceof SlingshotProjectile ? SlingshotProjectile.TRANQUILIZER_EFFECTIVENESS : 0;
        return (int) (effectiveness * (amount / SEDATIVE_DAMAGE_DIVISOR) * factor);
    }

    public float sedativeResistanceFactor() {
        return 1f;
    }

    public List<EntityType<?>> getValidTamingProjectiles() {
        return List.of(OWEntityRegistry.TRANQUILIZER_ARROW.get(), OWEntityRegistry.TRANQUILIZER_WOODEN_STINGER.get(),
                OWEntityRegistry.SLINGSHOT_PROJECTILE.get(), OWEntityRegistry.TRANQUILIZER_DART.get());
    }

    private void shatterTamingProjectile(Entity projectile, DamageSource source) {
        ItemStack ammo = projectile instanceof TranquilizerArrow ? new ItemStack(OWItems.TRANQUILIZER_ARROW.get())
                : projectile instanceof TranquilizerWoodenStinger ? new ItemStack(OWItems.TRANQUILIZER_WOODEN_STINGER.get())
                : projectile instanceof TranquilizerDart ? new ItemStack(OWItems.TRANQUILIZER_DART.get())
                : new ItemStack(net.minecraft.world.item.Items.COBBLESTONE);
        if (this.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(new net.minecraft.core.particles.ItemParticleOption(ParticleTypes.ITEM, ammo),
                    projectile.getX(), projectile.getY(), projectile.getZ(), 10, 0.08, 0.08, 0.08, 0.08);
        }
        SoundEvent snap = projectile instanceof TranquilizerWoodenStinger ? SoundEvents.BAMBOO_BREAK
                : projectile instanceof TranquilizerDart ? SoundEvents.GLASS_BREAK
                : projectile instanceof TranquilizerArrow ? SoundEvents.ITEM_BREAK : null;
        float pitch = 0.9f + this.random.nextFloat() * 0.2f;
        this.level().playSound(null, projectile.getX(), projectile.getY(), projectile.getZ(), SoundEvents.SHIELD_BLOCK, SoundSource.NEUTRAL, 0.6f, pitch * 0.75f);
        if (snap != null) this.level().playSound(null, projectile.getX(), projectile.getY(), projectile.getZ(), snap, SoundSource.NEUTRAL, 1.0f, pitch);
        projectile.discard();

        if (this.isKnockedOut() || this.isSleeping() || this.isTame()) return;
        if (source.getEntity() instanceof LivingEntity shooter && shooter != this) this.setLastHurtByMob(shooter);
        this.setNap(false);
        fightingTime = 200;
        this.setFighting(true);
        if (this.usesAggressiveTaming()) this.aggressiveTaming.onSedated(source);
        this.sedationResponse.onSedativeHit(source);
    }

    @Override
    public boolean isPushedByFluid() {
        return !this.isKnockedOut() && super.isPushedByFluid();
    }

    public void spawnBabyOfParents(OWEntity partner1, OWEntity partner2, boolean spawnTwins) {
        Vec3 vec3 = this.blockPosition().getCenter();
        DifficultyInstance difficulty = level().getCurrentDifficultyAt(this.blockPosition());
        partner1.setAge((int) partner1.getMaxHealth() * 1800);
        partner2.setAge((int) partner2.getMaxHealth() * 1800);
        partner1.resetLove();
        partner2.resetLove();

        OWEntity entity = (OWEntity) partner1.getType().create(level());
        entity.finalizeSpawn((ServerLevelAccessor) level(), difficulty, MobSpawnType.BREEDING, null);

        float health = adaptHealthForBaby(RANDOM(2) ? partner1.getMaxHealth() : partner2.getMaxHealth());
        float damages = adaptDamagesForBaby(RANDOM(2) ? partner1.getDamage() : partner2.getDamage());
        float speed = adaptSpeedForBaby(RANDOM(2) ? partner1.getSpeed() : partner2.getSpeed());
        int variant = RANDOM(2) ? partner1.getTypeVariant() : partner2.getTypeVariant();

        entity.setBaby(true);
        entity.maxHealth = health;
        entity.maxMaturation = (int) (2000 * health + 10000 * this.getDamage());
        entity.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(damages);
        entity.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(speed);
        entity.setBaseHealth(health);
        entity.setDamageToClient(damages);
        entity.setBaseDamage(damages);
        entity.setBaseSpeed(speed);
        entity.setScale((partner1.getScale() + partner2.getScale()) / 2);
        entity.setHealth(1);
        entity.setVariant(entity, variant);
        entity.level().addFreshEntity(new ExperienceOrb(level(), this.getX(), this.getY(), this.getZ(), this.getRandom().nextInt(7) + 1));

        entity.moveTo(vec3.x(), vec3.y(), vec3.z(), Mth.wrapDegrees(level().random.nextFloat() * 360.0F), 0.0F);
        level().addFreshEntity(entity);
        OWAdvancementAwards.grant(partner1.getOwner(), OWAdvancements.HAPPY_EVENT);
        OWAdvancementAwards.grant(partner2.getOwner(), OWAdvancements.HAPPY_EVENT);

        if (spawnTwins) {
            OWAdvancementAwards.grant(partner1.getOwner(), OWAdvancements.TWO_FOR_ONE);
            OWAdvancementAwards.grant(partner2.getOwner(), OWAdvancements.TWO_FOR_ONE);
            OWEntity twin = (OWEntity) partner1.getType().create(level());
            twin.finalizeSpawn((ServerLevelAccessor) level(), difficulty, MobSpawnType.BREEDING, null);

            twin.setBaby(true);
            twin.maxHealth = health;
            twin.maxMaturation = (int) (2000 * health + 10000 * this.getDamage());
            twin.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(damages);
            twin.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(speed);
            twin.setBaseHealth(health);
            twin.setDamageToClient(damages);
            twin.setBaseDamage(damages);
            twin.setBaseSpeed(speed);
            twin.setScale((partner1.getScale() + partner2.getScale()) / 2);
            twin.setHealth(1);
            twin.setVariant(twin, variant);
            twin.level().addFreshEntity(new ExperienceOrb(level(), this.getX(), this.getY(), this.getZ(), this.getRandom().nextInt(7) + 1));

            twin.moveTo(vec3.x(), vec3.y(), vec3.z(), Mth.wrapDegrees(level().random.nextFloat() * 360.0F), 0.0F);
            level().addFreshEntity(twin);
        }

    }

    private float adaptHealthForBaby(float health) {
        if (health >= this.getAttribute(Attributes.MAX_HEALTH).getBaseValue() * 1.5)
            return (float) (this.getAttribute(Attributes.MAX_HEALTH).getBaseValue() * 1.5);
        return health;
    }

    private float adaptDamagesForBaby(float damages) {
        if (damages >= this.getAttribute(Attributes.ATTACK_DAMAGE).getBaseValue() * 1.35)
            return (float) (this.getAttribute(Attributes.ATTACK_DAMAGE).getBaseValue() * 1.35);
        return damages;
    }

    private float adaptSpeedForBaby(float speed) {
        if (speed >= this.getAttribute(Attributes.MOVEMENT_SPEED).getBaseValue() * 1.2)
            return (float) (this.getAttribute(Attributes.MOVEMENT_SPEED).getBaseValue() * 1.2);
        return speed;
    }

    public OWTeam resolvedTeam() {
        if (this.currentTeam != null) return this.currentTeam;
        if (this.level().isClientSide() || this.getServer() == null) return null;
        UUID owner = this.getOwnerUUID();
        if (owner == null) return null;
        this.currentTeam = OWTribesSavedData.get(this.getServer()).findTeamByMember(owner);
        return this.currentTeam;
    }

    public int getInitialTypeVariant() {
        return this.getTypeVariant();
    }

    public void setVariant(OWEntity entity, int variant) {
        if (entity instanceof KodiakEntity kodiak) {
            kodiak.setVariant(KodiakVariant.byId(variant));
            kodiak.setInitialVariant(KodiakVariant.byId(variant));
        }
    }

    public boolean isMoving() {
        return this.getDeltaMovement().horizontalDistanceSqr() != 0.0f;
    }

    @Override
    public void setTarget(@Nullable LivingEntity wanted) {
        LivingEntity target = this.sedationResponse == null ? wanted : this.sedationResponse.redirectTarget(wanted);
        boolean hasCamouflage = target != null && target.hasEffect(OWEffects.CAMOUFLAGE_EFFECT.getDelegate()) && target.isSteppingCarefully();

        if (target != null && target.isBaby()) {
            super.setTarget(null);
            return;
        }

        if (isSleeping() || isInResurrection()) {
            super.setTarget(null);
            return;
        }

        if (target != null && (this.isSedatedFleeing() || this.sedationResponse.blocksTarget(target))) {
            super.setTarget(null);
            return;
        }

        if (target instanceof TamableAnimal tamable && tamable.getOwnerUUID() != null && tamable.getOwnerUUID().equals(this.getOwnerUUID())) {
            super.setTarget(null);
            return;
        }

        if (target != null && this.isAlliedTo(target)) {
            super.setTarget(null);
            return;
        }

        if (target != null && this.hasLineOfSight(target) && !hasCamouflage) {
            lastVisibleTarget = target;
        }

        if (hasCamouflage) {
            if (lastVisibleTarget != null && lastVisibleTarget == target && this.hasLineOfSight(target)) {
                super.setTarget(target);
            } else {
                super.setTarget(null);
            }
            return;
        }

        if (!hasCamouflage && !isBaby()) {
            if (!isPilotRiding()) {
                setFighting(target != null);
            }
        }

        boolean retaliation = target != null && this.isTame() && !this.isPassenger() && target == this.getLastHurtByMob();

        if (this.isTame() && this.getCurrentMode() == Mode.Passive && !retaliation) {
            super.setTarget(null);
            return;
        }

        if (isPilotRiding() || (this.isSitting() && !retaliation)) {
            super.setTarget(null);
            return;
        }

        if (retaliation && this.isSitting() && !this.level().isClientSide()) {
            BlockPos spot = this.blockPosition();
            this.setSitting(false);
            this.sitReturnPos = spot;
        }

        if (target == null) {
            lastVisibleTarget = null;
        }

        super.setTarget(target);
    }

    public void forceSetTarget(@Nullable LivingEntity target) {
        try {
            java.lang.reflect.Field targetField = Mob.class.getDeclaredField("target");
            targetField.setAccessible(true);
            targetField.set(this, target);

            this.setTarget(null);
            this.setRunning(false);

            if (target == null) {
                this.lastVisibleTarget = null;
                this.setRunning(false);
                this.setFighting(false);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void resetBabyQuest(boolean win) {
        if (win) {
            this.actualMaturation += (float) OWUtils.generateRandomInterval(3600, 7200);
            this.setLevelPoints(this.getLevelPoints() + 1);
            this.level().addFreshEntity(new ExperienceOrb(level(), this.getX(), this.getY(), this.getZ(), this.getRandom().nextInt(7) + 1));
        }
        babyQuestIsInProgress = false;
        babyQuestProgressTimer = 0;
        choosenFood = null;
    }

    public float getMaxHeight() {
        return this.getBbHeight() / this.getScale();
    }

    public float getMaxWidth() {
        return this.getBbWidth() / this.getScale();
    }

    public boolean accelerationIsAtMax() {
        return this.getAcceleration() >= 100;
    }

    public float windRushTarget(Player rider) {
        if (!canIncreasesSpeedDuringSprint()) return 0f;
        if (this.getPassengers().indexOf(rider) != 0) return 0f;
        return this.isRunning() && accelerationIsAtMax() ? 1f : 0f;
    }

    public boolean keepsAccelerationDuringCombo() {
        return false;
    }

    public boolean isAttackLocked() {
        return isPanicking() || OWStun.isStunned(this);
    }

    public boolean canStartCombo() {
        return !isAttackLocked() && !isSliding();
    }

    public boolean canUseUltimate() {
        return !isAttackLocked() && !isGliding();
    }

    public boolean canFightInArena() {
        return true;
    }

    public boolean canRepresentTribe() {
        return true;
    }

    public float getChargeDisplay() {
        return Math.min(100f, this.getAcceleration());
    }

    public boolean showsChargeBar() {
        return canIncreasesSpeedDuringSprint();
    }

    public boolean isChargeBarFull() {
        return this.getAcceleration() >= 100;
    }

    public boolean isInMyTribe(UUID playerUuid) {
        if (playerUuid == null) return false;
        OWTeam t = this.resolvedTeam();
        return t != null && t.isMember(playerUuid);
    }

    public boolean canBeControlledBy(Player player) {
        if (player == null) return false;
        UUID id = player.getUUID();
        if (id.equals(this.getOwnerUUID())) return true;
        return this.isInMyTribe(id);
    }

    public boolean hasTribePermission(Player player, net.tiew.operationWild.team.OWTribePermission perm) {
        if (player == null) return false;
        UUID id = player.getUUID();
        if (id.equals(this.getOwnerUUID())) return true;
        net.tiew.operationWild.team.OWTeam t = this.resolvedTeam();
        if (t == null || !t.isMember(id)) return false;
        if (t.isChief(id)) return true;
        return t.hasPermissionBit(id, perm.bit());
    }

    public boolean canPilotAttacks(Player player) {
        if (player == null) return false;
        if (this.allowsUnownedPiloting()) return true;
        return this.hasTribePermission(player, net.tiew.operationWild.team.OWTribePermission.CONTROL);
    }

    protected boolean allowsUnownedPiloting() {
        return false;
    }

    public static int defaultPermissionsFor(net.tiew.operationWild.team.OWTeam team, java.util.UUID uuid) {
        if (team != null && team.isDeputy(uuid)) return net.tiew.operationWild.team.OWTribePermission.DEPUTY_DEFAULT;
        return net.tiew.operationWild.team.OWTribePermission.MEMBER_DEFAULT;
    }

    public int arenaTerrainMask() {
        return net.tiew.operationWild.core.OWArena.Terrain.TERRESTRIAL.bit();
    }

    @Nullable
    private static OWEntity tribeCarrierOf(@Nullable Entity entity) {
        if (entity instanceof OWEntity owE) return owE;
        if (entity instanceof BoaTailPart part && part.getParent() instanceof OWEntity parent) return parent;
        return null;
    }

    public static boolean shareTribe(@Nullable Entity a, @Nullable Entity b) {
        OWEntity first = tribeCarrierOf(a);
        OWEntity second = tribeCarrierOf(b);
        if (first == null || second == null || first == second) return false;
        if (first.level().isClientSide() || second.level().isClientSide()) return false;
        OWTeam teamA = first.resolvedTeam();
        if (teamA == null) return false;
        OWTeam teamB = second.resolvedTeam();
        return teamB != null && teamA.getTeamId() == teamB.getTeamId();
    }

    public boolean isUltimateFoe(net.minecraft.world.entity.LivingEntity living) {
        if (living == null || living == this || !living.isAlive()) return false;
        if (living instanceof Player player && (player.isCreative() || player.isSpectator())) return false;
        if (living.getVehicle() == this || this.hasPassenger(living)) return false;
        if (living instanceof net.minecraft.world.entity.decoration.ArmorStand) return false;
        net.minecraft.world.entity.LivingEntity owner = this.getOwner();
        if (owner != null && living == owner) return false;
        if (living instanceof net.minecraft.world.entity.TamableAnimal tamed && owner != null && tamed.isOwnedBy(owner)) return false;
        if (living instanceof OWEntity other && other.getVehicle() != null && other.getVehicle() == owner) return false;
        if (!this.isTame()) return living == this.getTarget() || living instanceof Player;
        if (shareTribe(this, living)) return false;
        return !this.isTameGrabAlly(living);
    }

    public boolean isUltimateAlly(net.minecraft.world.entity.LivingEntity living) {
        if (living == null || !living.isAlive() || living == this) return false;
        if (living instanceof Player player && player.isSpectator()) return false;
        net.minecraft.world.entity.LivingEntity owner = this.getOwner();
        if (owner != null && living == owner) return true;
        if (living instanceof net.minecraft.world.entity.TamableAnimal tamed && owner != null && tamed.isOwnedBy(owner)) return true;
        if (shareTribe(this, living)) return true;
        return this.isTameGrabAlly(living);
    }

    public boolean isTameGrabAlly(Entity target) {
        if (target == null || !this.isTame()) return false;

        if (target instanceof Player player) {
            return this.canBeControlledBy(player);
        }

        if (target instanceof OWEntity owE) {
            if (owE == this) return true;
            if (this.currentTeam != null && owE.currentTeam != null
                    && this.currentTeam.getTeamId() == owE.currentTeam.getTeamId()) return true;
            UUID myOwner = this.getOwnerUUID();
            UUID theirOwner = owE.getOwnerUUID();
            if (myOwner != null && myOwner.equals(theirOwner)) return true;
            return theirOwner != null && this.isInMyTribe(theirOwner);
        }

        return false;
    }

    @Override
    public void remove(net.minecraft.world.entity.Entity.RemovalReason reason) {
        if (!this.level().isClientSide
                && (reason == net.minecraft.world.entity.Entity.RemovalReason.KILLED
                || reason == net.minecraft.world.entity.Entity.RemovalReason.DISCARDED)) {
            net.minecraft.server.MinecraftServer srv = this.level().getServer();
            if (srv != null) {
                net.tiew.operationWild.team.OWReputationData.get(srv).removeEntity(this.getUUID());
                net.tiew.operationWild.waypoint.OWWaypointData.get(srv).remove(this.getUUID());
                net.tiew.operationWild.manuscript.OWManuscriptLedger.get(srv).forget(this.getUUID());
            }
        }
        super.remove(reason);
    }

    private static final float BANK_MAX_ANGLE = 34.0f;
    private static final float BANK_REFERENCE_YAW_RATE = 5.5f;
    private static final float BANK_SHARPNESS = 1.15f;
    private static final float BANK_RATE_SMOOTHING = 0.55f;
    private static final float BANK_RISE = 0.3f;
    private static final float BANK_FALL = 0.12f;
    private static final float BANK_CAMERA_SHARE = 0.4f;

    private static final float PITCH_MAX_ANGLE = 45.0f;
    private static final float PITCH_RISE = 0.22f;
    private static final float PITCH_FALL = 0.12f;
    private static final float FREE_PITCH_GAIN = 1.25f;

    private static final float LEAN_CRUISE_STEP = 0.1f;
    private static final float LEAN_IDLE_DRIVE = 0.3f;

    private static final float BANK_RATE_SMOOTHING_FREE = 0.25f;
    private static final float BANK_RISE_FREE = 0.15f;

    private static final float LEAN_STEP_SMOOTHING = 0.25f;
    private static final float LEAN_BLEND_STEP = 0.08f;

    private float bankRoll = 0f;
    private float bankRollPrev = 0f;
    private float bankYawRate = 0f;
    private float leanPitch = 0f;
    private float leanPitchPrev = 0f;
    private float leanStep = 0f;
    private float leanBlend = 0f;

    public float getBankRoll(float partialTick) {
        return Mth.lerp(partialTick, this.bankRollPrev, this.bankRoll);
    }

    public float getBankCameraRoll(float partialTick) {
        return this.getBankRoll(partialTick) * BANK_CAMERA_SHARE;
    }

    public float getRidePitch(float partialTick) {
        return Mth.lerp(partialTick, this.leanPitchPrev, this.leanPitch);
    }

    protected boolean canLean() {
        return false;
    }

    public boolean isRollingFigure() {
        return false;
    }

    public Vec3 riderCameraOffset(Player player, float eyeHeight, float partialTick) {
        return Vec3.ZERO;
    }

    public boolean riderCameraFollowsBodyTilt() {
        return false;
    }

    public org.joml.Matrix4f riderBoneMatrix() {
        return null;
    }

    public org.joml.Matrix4f riderBoneMatrix(Entity passenger) {
        return this.riderBoneMatrix();
    }

    @Nullable
    public org.joml.Quaternionf riderSurfaceRotation(float partialTick) {
        return null;
    }

    public boolean riderSeatIsFrameAccurate() {
        return true;
    }

    protected float bankMaxAngle() {
        return BANK_MAX_ANGLE;
    }

    protected float bankReferenceYawRate(boolean ridden) {
        return BANK_REFERENCE_YAW_RATE;
    }

    protected float pitchMaxAngle() {
        return PITCH_MAX_ANGLE;
    }

    protected boolean leanPitchWhenFree() {
        return true;
    }

    protected float freeLeanPitchTarget() {
        float maxPitch = this.pitchMaxAngle();
        if (!this.canLean() || !this.leanPitchWhenFree() || maxPitch <= 0f) return 0f;
        double dx = this.getX() - this.xOld;
        double dy = this.getY() - this.yOld;
        double dz = this.getZ() - this.zOld;
        float step = (float) java.lang.Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (step <= 1.0E-5f) return 0f;
        float drive = Mth.clamp(step / LEAN_CRUISE_STEP, LEAN_IDLE_DRIVE, 1f);
        double horizontal = java.lang.Math.sqrt(dx * dx + dz * dz);
        float slope = (float) java.lang.Math.toDegrees(java.lang.Math.atan2(-dy, horizontal));
        return Mth.clamp(slope * FREE_PITCH_GAIN, -maxPitch, maxPitch) * drive;
    }

    protected boolean leansOnServer() {
        return false;
    }

    protected LivingEntity leaningRider() {
        if (!this.canLean()) return null;
        return this.getControllingPassenger();
    }

    private void tickLean() {
        this.bankRollPrev = this.bankRoll;
        this.leanPitchPrev = this.leanPitch;

        float rollTarget = 0f;
        float pitchTarget = 0f;
        boolean lean = this.canLean();
        this.leanBlend = Mth.approach(this.leanBlend, lean ? 1f : 0f, LEAN_BLEND_STEP);

        if (lean || this.leanBlend > 0f) {
            double dx = this.getX() - this.xOld;
            double dy = this.getY() - this.yOld;
            double dz = this.getZ() - this.zOld;
            float step = (float) java.lang.Math.sqrt(dx * dx + dy * dy + dz * dz);

            this.leanStep += (step - this.leanStep) * LEAN_STEP_SMOOTHING;
            float drive = Mth.clamp(this.leanStep / LEAN_CRUISE_STEP, LEAN_IDLE_DRIVE, 1f);

            LivingEntity rider = lean ? this.leaningRider() : null;
            boolean ridden = rider != null;

            float yawRate = Mth.wrapDegrees(this.yBodyRot - this.yBodyRotO);
            this.bankYawRate += (yawRate - this.bankYawRate)
                    * (ridden ? BANK_RATE_SMOOTHING : BANK_RATE_SMOOTHING_FREE);

            float reference = this.bankReferenceYawRate(ridden);
            float normalized = Mth.clamp(java.lang.Math.abs(this.bankYawRate) / reference, 0f, 1f);
            float shaped = (float) java.lang.Math.pow(normalized, BANK_SHARPNESS);
            rollTarget = -java.lang.Math.signum(this.bankYawRate) * shaped * this.bankMaxAngle() * drive;

            float maxPitch = this.pitchMaxAngle();
            if (maxPitch > 0f) {
                if (ridden) {
                    pitchTarget = Mth.clamp(this.getRiddenRotation(rider).x, -maxPitch, maxPitch) * drive;
                } else if (this.leanPitchWhenFree() && step > 1.0E-5f) {
                    double horizontal = java.lang.Math.sqrt(dx * dx + dz * dz);
                    float slope = (float) java.lang.Math.toDegrees(java.lang.Math.atan2(-dy, horizontal));
                    pitchTarget = Mth.clamp(slope * FREE_PITCH_GAIN, -maxPitch, maxPitch) * drive;
                }
            }
            rollTarget *= this.leanBlend;
            pitchTarget *= this.leanBlend;
        } else {
            this.bankYawRate *= 0.5f;
            this.leanStep *= 0.5f;
        }

        float rise = this.getControllingPassenger() != null ? BANK_RISE : BANK_RISE_FREE;
        float rollResponse = java.lang.Math.abs(rollTarget) > 0.5f ? rise : BANK_FALL;
        this.bankRoll += (rollTarget - this.bankRoll) * rollResponse;
        if (java.lang.Math.abs(this.bankRoll) < 0.01f) this.bankRoll = 0f;

        float pitchResponse = java.lang.Math.abs(pitchTarget) > 0.5f ? PITCH_RISE : PITCH_FALL;
        this.leanPitch += (pitchTarget - this.leanPitch) * pitchResponse;
        if (java.lang.Math.abs(this.leanPitch) < 0.01f) this.leanPitch = 0f;
    }

    @Override
    public void tick() {
        super.tick();

        slide.tick();
        glide.tick();
        if (this.level().isClientSide() || this.leansOnServer()) this.tickLean();

        if (!this.level().isClientSide) {
            resolveTeamFromOwnerIfNeeded();
            equipDefaultSkinIfNeeded();
            if (this.level().getGameRules().getBoolean(OWGameRules.ANIMALS_NO_EFFORT)) {
                this.setVitalEnergy(0);
            }
            if (this.isTame() && this.getLevel() < 50) {
                if (this.getLevel() < 1) {
                    this.setLevel(1);
                    this.setXpStage(OWUtils.xpToNextLevel(1));
                }
                if (this.canLevelUp()) absorbNearbyXpOrbs();
            }
            if ((this.tickCount + this.getId()) % 100 == 0) {
                net.minecraft.server.MinecraftServer srv = this.level().getServer();
                if (srv != null) {
                    net.tiew.operationWild.team.OWReputationData rep = net.tiew.operationWild.team.OWReputationData.get(srv);
                    if (this.isTame() && this.getOwnerUUID() != null) rep.upsertEntity(this);
                    else rep.removeEntity(this.getUUID());
                }
            }
            if ((this.tickCount + this.getId()) % 20 == 0) {
                net.minecraft.server.MinecraftServer srv = this.level().getServer();
                if (srv != null) {
                    net.tiew.operationWild.waypoint.OWWaypointData.get(srv).upsert(this);
                    net.tiew.operationWild.manuscript.OWManuscriptLedger.get(srv).record(this);
                }
            }
            this.fearHandler.tick();
            if (this.usesAggressiveTaming()) this.aggressiveTaming.tick();
            this.sedationResponse.tick();
            if (this.usesAggressiveTaming()) this.breakout.tick();
            this.entityData.set(TAMING_FURY, this.usesAggressiveTaming() && this.feelsTamingFury());
            tickSecondaryCooldown();
        }

        if (this.isTame()) {
            this.setCustomName(Component.nullToEmpty(this.getNickname()));
        }

        if (this.level().isClientSide) {
            handleClientAnimationSync();
            tickSedationClient();
            tickSwimPose();
        }

        if (this.isCombo() && !keepsAccelerationDuringCombo()) {
            this.setAcceleration(0);
        }

        createTransitionAnimation("idleSit", transitionIdleSit, this.isSitting(), sitTransitionTicks());
        createTransitionAnimation("sitIdle", transitionSitIdle, !this.isSitting(), sitTransitionTicks());
        boolean napPose = this.isNapping() || (this.isSleeping() && !this.hasSedationAnimations());
        createTransitionAnimation("idleSleep", transitionIdleSleep, napPose, 20);
        createTransitionAnimation("sleepIdle", transitionSleepIdle, !napPose, 20);

        if (sittingCooldown > 0) sittingCooldown--;

        if (!this.level().isClientSide() && (this.foodGiven != this.syncedFoodGiven || this.foodWanted != this.syncedFoodWanted)) {
            this.syncedFoodGiven = this.foodGiven;
            this.syncedFoodWanted = this.foodWanted;
            PacketDistributor.sendToPlayersTrackingEntity(this, new OWFoodPacketClient(this.getId(), this.foodGiven, this.foodWanted));
        }

        comboSpeedMultiplier = this.isBerserkerEnraged() ? BERSERKER_RAGE_COMBO_SPEED : 1.0f;
        if (!this.level().isClientSide()) this.refreshCombatRush();

        if (!this.level().isClientSide()) {
            double dx = this.getX() - prevTickX;
            double dz = this.getZ() - prevTickZ;
            boolean isActuallyMoving = dx * dx + dz * dz > 0.00005;

            if (this.isRunning() && this.isDriven() && this.isTame() && isActuallyMoving) {
                boolean isCrocodileInWater = this instanceof CrocodileEntity crocodile && crocodile.isInWater();

                if (this instanceof KangarooEntity) return;

                setVitalEnergy(getVitalEnergy() + ((!isCrocodileInWater) ? runningEnergyCost() : 0.35f));
            }

            if (getVitalEnergy() < 0f) {
                setVitalEnergy(0f);
            } else if (!isRunning() && getVitalEnergy() > 0 && !isCombo() && !pausesEnergyRecovery()) {
                setVitalEnergy(Math.max(0f, getVitalEnergy() - getVitalEnergyRecuperation()));
            }

            prevTickX = this.getX();
            prevTickZ = this.getZ();
        }

        if (this.hasEffect(OWEffects.FEAR_EFFECT.getDelegate())) {
            this.setTarget(null);
        }

        if (this.isInResurrection() && !this.level().isClientSide()) {
            if (maxHealthBeforeResurrection > 0) {
                this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1);
            } else this.maxHealthBeforeResurrection = (float) this.getAttribute(Attributes.MAX_HEALTH).getValue();

            if (resurrectionTimer < getResurrectionMaxTimer()) {
                resurrectionTimer++;
            } else {
                this.setResurrection(false);
                this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(maxHealthBeforeResurrection);
                this.setHealth(maxHealthBeforeResurrection);
                this.resurrectionTimer = 0;
                this.setCanDropSoul(true);
            }
        }

        if (!this.level().isClientSide()) {
            syncGrowthState(false);
            syncEnergyLack();
        }

        if (this.isInResurrection() && tickCount % 10 == 0)
            OWUtils.spawnParticles(this, ParticleTypes.SOUL, 0, 0, 0, 25, this.getBbHeight() * this.getBbWidth());

        if (this.isTame()) {
            if (this.isUltimate()) {
            } else {
                if (ultimateCooldown >= 1) {
                    ultimateCooldown++;
                    if (ultimateCooldown >= 6000) ultimateCooldown = 0;
                }
            }
        }


        LivingEntity rider = this.getControllingPassenger();

        if (this.isTame()) {
            this.setActualSleepingBarTo(0);
            this.setTamingPercentage(100, 100);
        }

        float hitboxFactor = this.isBaby() ? babyHitboxFactor() : 1f;
        if (Math.abs(hitboxFactor - appliedHitboxFactor) > 0.01f) {
            appliedHitboxFactor = hitboxFactor;
            this.refreshDimensions();
        }

        if (!this.level().isClientSide() && this.isBaby()) {
            if (actualMaturation < maxMaturation) {
                actualMaturation++;
                setMaturationPercentage((int) this.actualMaturation, this.maxMaturation);
                float healthMultiplier = 0.1f + (0.9f * ((float) getMaturationPercentage() / 100));
                this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(maxHealth * healthMultiplier);
            } else if (actualMaturation >= maxMaturation) {
                this.setBaby(false);
                this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(maxHealth);
                this.setHealth(maxHealth);
                actualMaturation = 0;
            }
            if (isTame()) {
                if (delayBeforeBabyTask < DELAY_BEFORE_BABY_TASK_MAX) {
                    if (!babyQuestIsInProgress) delayBeforeBabyTask++;
                } else if (delayBeforeBabyTask >= DELAY_BEFORE_BABY_TASK_MAX) {
                    delayBeforeBabyTask = 0;
                    List<Integer> keys = new ArrayList<>(babyQuests.keySet());
                    List<String> values = new ArrayList<>(babyQuests.values());

                    choosenQuest = 0;
                    choosenQuestStr = values.get(choosenQuest);
                    if (choosenQuest == 0) {

                        choosenFood = VEGETARIAN_ENTITIES.contains(this.getType())
                                ? getRandomItemFromTag(Tags.Items.FOODS_VEGETABLE)
                                : getRandomItemFromTag(this.random.nextBoolean()
                                ? (this.random.nextBoolean() ? Tags.Items.FOODS_COOKED_MEAT : Tags.Items.FOODS_RAW_MEAT)
                                : (this.random.nextBoolean() ? Tags.Items.FOODS_COOKED_FISH : Tags.Items.FOODS_RAW_FISH));

                    }
                    babyQuestIsInProgress = true;
                }
            }
        }

        if (babyQuestIsInProgress) {
            babyQuestProgressTimer++;

            if (babyQuestProgressTimer >= 6000) {
                resetBabyQuest(false);
            }
        }

        if (!this.level().isClientSide()) this.tickSedationWakeLock();

        if (isSleeping() && !this.aggressiveTaming.isCollapsing()) {
            if (this.onGround()) {
                this.setDeltaMovement(0, 0, 0);
                this.hasImpulse = false;
                this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 255, false, false, false));
            }
        }

        if (this.isNapping()) {
            getNavigation().stop();
            getMoveControl().setWantedPosition(getX(), getY(), getZ(), 0);
            if (this.onGround()) {
                this.setDeltaMovement(0, 0, 0);
                this.hasImpulse = false;
                this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 255, false, false, false));
            }
        }

        if (!this.level().isClientSide() && this.somnolenceLossPause > 0) this.somnolenceLossPause--;
        if (!this.level().isClientSide() && this.somnolenceLossPause <= 0 && this.losesSomnolence() && tickCount % this.somnolenceLossInterval() == 0) {
            setActualSleepingBarTo(getActualSleepingBar() - 1);
        }

        if (isSleeping() && getActualSleepingBar() <= 0) {
            setSleeping(false);
        }

        if (this.getLevelPoints() < 0) {
            setLevelPoints(0);
        }

        if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            if (this.tickCount % 20 == 0) {
                long period = OWDailyQuests.computePeriodDay();
                if (period != this.lastQuestResetDay || this.activeQuest0 < 0) {
                    this.rerollDailyQuests();
                    this.resetDailyQuestProgress();
                    this.lastQuestResetDay = period;
                    this.dailyRerollAvailable = true;
                    this.setUpdatingQuests(!ownerHasSeenQuestPeriod(period));
                } else if (this.questReward0 == 0) {
                    this.questReward0 = rollQuestReward(this.activeQuest0);
                    this.questReward1 = rollQuestReward(this.activeQuest1);
                    this.questReward2 = rollQuestReward(this.activeQuest2);
                }

                if (this.questsAreUpdated() && ownerHasSeenQuestPeriod(period)) {
                    this.setUpdatingQuests(false);
                }
            }

            if (!(this.getControllingPassenger() instanceof ServerPlayer)) lastQuestSync = null;
            if (this.getControllingPassenger() instanceof ServerPlayer questRider) {
                OWQuestProgressToClient questSync = new OWQuestProgressToClient(this.getId(),
                        this.activeQuest0, this.activeQuest1, this.activeQuest2,
                        this.questReward0, this.questReward1, this.questReward2,
                        this.dailyRerollAvailable,
                        this.quest0Progression, this.quest1Progression, this.quest2Progression,
                        this.quest3Progression, this.quest4Progression, this.quest5Progression, this.quest6Progression, this.quest7Progression,
                        this.quest8Progression, this.quest9Progression, this.quest10Progression, this.quest0isLocked, this.quest1isLocked, this.quest2isLocked, this.quest3isLocked,
                        this.quest4isLocked, this.quest5isLocked, this.quest6isLocked, this.quest7isLocked, this.quest8isLocked, this.quest9isLocked, this.quest10isLocked);
                if (!questSync.equals(lastQuestSync) || questRider.getId() != lastQuestRiderId) {
                    lastQuestSync = questSync;
                    lastQuestRiderId = questRider.getId();
                    OWNetworkHandler.sendToClient(questSync, questRider);
                }
            }

            syncCombatTimers();
        }

        if (this.hasEffect(OWEffects.FEAR_EFFECT.getDelegate())) {
            this.setState(2);
            this.setRunning(true);
        }

        if (this.isTame() && this.getCurrentMode() == Mode.Aggressive && !this.level().isClientSide() && this.tickCount % 10 == 0) {
            LivingEntity owner = this.getOwner();
            if (owner != null && this.getTarget() == null) {
                for (Mob mob : this.level().getEntitiesOfClass(Mob.class, getBoundingBox().inflate(20),
                        m -> m != this && m.isAlive() && m.getTarget() == owner)) {
                    this.setTarget(mob);
                    if (this.getTarget() != null) break;
                }
            }
        }


        if (isQuestInProgress(DailyQuestRegistry.quest4) && !this.level().isClientSide()) {
            this.executeQuestProgression((byte) 3);
        }


        if (this.isFed()) {
            if (!this.isInFight() && this.getHealth() < this.getMaxHealth()) {
                if (tickCount % 60 == 0) {
                    if (this.level().isClientSide()) OWNetworkHandler.sendToServer(new ConsumeItemPacket(this.getId()));
                }
            }
        }


        if (rider != null) {
            LivingEntity attacker = rider.getLastAttacker();

            if (attacker != null) {
                if (attacker instanceof Mob mob) {
                    mob.setTarget((LivingEntity) rider.getRootVehicle());
                }
            }
        }

        if (this.isTame() && isPilotRiding()) {
            if (this.isInFight()) {
                if (fightingTime > 0) {
                    fightingTime--;
                    if (!this.level().isClientSide()) this.entityData.set(FIGHT_COOLDOWN, fightingTime);
                } else {
                    this.setFighting(false);
                    this.setTarget(null);
                }
            }
        }

        if (!this.level().isClientSide() && this.isTame()) tickFeeding();

        if (this.isNapping()) {
            getNavigation().stop();
            getMoveControl().setWantedPosition(getX(), getY(), getZ(), 0);
        }

        this.setFalling(!this.onGround() && !this.isUnderWater() && !this.isInWater() && this.getBlockY() - this.level().getHeightmapPos(Heightmap.Types.WORLD_SURFACE, new BlockPos((int) this.getX(), (int) this.getY(), (int) this.getZ())).getY() >= 3);

        if (isSitting()) {
            if (this.onGround()) {
                this.setDeltaMovement(0, 0, 0);
                this.hasImpulse = false;
                this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 5, 255, false, false, false));
            }
        }

        if (this.isTame() && !this.isInFight() && !this.isCombo()
                && tickCount % PASSIVE_REGEN_INTERVAL_TICKS == 0) {
            this.heal(PASSIVE_REGEN_AMOUNT);
            healAmount = 1;
            if (isQuestInProgress(DailyQuestRegistry.quest3) && !this.level().isClientSide()) {
                this.executeQuestProgression((byte) 2);
            }
        }
    }

    public int getComboPauseDelay() {
        return 2;
    }

    public int comboCardMaxTimer() {
        return net.tiew.operationWild.entity.attacks.OWAttacksHandler.getComboMaxTimer(this.getClass());
    }

    private Item getRandomItemFromTag(TagKey<Item> tag) {
        List<Item> items = BuiltInRegistries.ITEM.stream()
                .filter(item -> item.getDefaultInstance().is(tag))
                .toList();

        if (items.isEmpty()) {
            return Items.APPLE;
        }

        return items.get(this.random.nextInt(items.size()));
    }

    protected float comboTrackingDegreesPerTick() {
        return 360f;
    }

    public void createComboAttackSystem(int timeMax, int timeToHit, SoundEvent sound, double width, double height, double reach, boolean spawnBlurr, float backMultiplier) {
        if (this.isCombo()) {
            boolean isRided = this.getControllingPassenger() != null;
            if (this.getTarget() != null && !this.breakout.isStriking()) {
                float turnCap = comboTrackingDegreesPerTick();
                if (turnCap >= 360f) {
                    this.setLookAt(this.getTarget().getX(), this.getTarget().getY(), this.getTarget().getZ());
                } else {
                    this.lookAt(this.getTarget(), turnCap, turnCap);
                }
            }
            if (attackTimer < timeMax) attackTimer++;
            else {
                attackTimer = 0;
                setCombo(false, 0);
                return;
            }
            if (attackTimer == timeToHit) {
                boolean blockStrike = this.breakout.landStrike(sound);
                float d0 = (float) ((this.getCombatDamage() / MAX_ATTACKS_IN_COMBO) * (isTame() ? 1.0 : SAVAGE_ENTITY_DAMAGE_MULTIPLIER));
                boolean soft = this.isTame() && this.getComboAttack() < MAX_ATTACKS_IN_COMBO;
                float knockback = soft ? Math.min(backMultiplier, SOFT_COMBO_KNOCKBACK_CAP) : backMultiplier;
                this.softComboKnockback = soft;
                runStrike(blockStrike, () -> attackEntitiesInFront(d0, sound, width * (isRided ? 1 : 1.5f), height * (isRided ? 1 : 1.5f), reach * (isRided ? 1 : 1.5f), knockback));
                this.softComboKnockback = false;
                if (!blockStrike) this.breakout.comboImpact();

                if (spawnBlurr && !blockStrike) {
                    OWUtils.spawnBlurrParticle(this.level(), this, 1, 1, 1);
                }
            }

            applyComboModification(timeToHit);

            if (attackTimer == timeToHit + getComboPauseDelay()) {
                setPauseCombo(true);
            }
        }
    }

    public float stepPrevLimbSwing = Float.NaN;
    public long stepFrame = -1;
    public boolean stepLive;
    public long stepClockMs;

    public static final int COMBO_CLICK_BUFFER_TICKS = 4;
    public boolean showTiredMessage = true;
    private int bufferedComboClickTick = -1000;

    public void bufferComboClick() {
        this.bufferedComboClickTick = this.tickCount;
    }

    private void consumeBufferedComboClick() {
        if (this.tickCount - this.bufferedComboClickTick > COMBO_CLICK_BUFFER_TICKS) return;
        this.bufferedComboClickTick = -1000;
        if (this.playerContinueCombo || actualAttackNumber >= MAX_ATTACKS_IN_COMBO - 1 || !(this.getControllingPassenger() instanceof Player)) return;
        if (this.getVitalEnergy() > this.getVitalEnergyCapacity() - 5) return;
        this.playerContinueCombo = true;
        this.setVitalEnergy(this.getVitalEnergy() + 5);
    }

    public static final float SOFT_COMBO_KNOCKBACK_CAP = 0.45f;
    public static final float SOFT_COMBO_VANILLA_KNOCKBACK = 0.25f;
    public boolean softComboKnockback;
    public boolean suppressVanillaKnockback;

    public void applyComboModification(int timeToHit) {
        if (this instanceof KodiakEntity kodiak) {
            if (attackTimer == timeToHit) {
                float pitch = (float) (OWUtils.generateRandomInterval(1.15, 1.4));
                kodiak.level().playSound(null, kodiak.getX(), kodiak.getY(), kodiak.getZ(), OWSounds.LEG_HURT.get(), SoundSource.HOSTILE, 1.0f, pitch);
                if (getComboAttack() == 3) {
                    kodiak.createMiniShockwave();
                }
            }
        }
        if (this instanceof TigerEntity tigerCombo) {
            if (attackTimer == timeToHit) tigerCombo.createPawImpact();
        }
        if (this instanceof net.tiew.operationWild.entity.animals.terrestrial.ElephantEntity elephant) {
            if (attackTimer == Math.max(1, timeToHit - 7) && getComboAttack() != 3) {
                float pitch = (float) (OWUtils.generateRandomInterval(0.7, 0.85));
                elephant.level().playSound(null, elephant.getX(), elephant.getY(), elephant.getZ(), OWSounds.LEG_HURT.get(), SoundSource.HOSTILE, 1.2f, pitch);
            }
        }
        if (this instanceof CrocodileEntity crocodile) {
            if (attackTimer == 1) {
                float pitch = (float) (OWUtils.generateRandomInterval(1.1, 1.25));
                SoundEvent sound = RANDOM(2) ? OWSounds.CROCODILE_HIT_1.get() : OWSounds.CROCODILE_HIT_2.get();
                crocodile.level().playSound(null, crocodile.getX(), crocodile.getY(), crocodile.getZ(), sound, SoundSource.HOSTILE, 1.0f, pitch);
            }
            if (attackTimer == timeToHit - 3) {
                float pitch = (float) (OWUtils.generateRandomInterval(0.8, 1.0));
                crocodile.level().playSound(null, crocodile.getX(), crocodile.getY(), crocodile.getZ(), OWSounds.LEG_HURT.get(), SoundSource.HOSTILE, 1.0f, pitch);
            }
        }
        if (this instanceof KangarooEntity kangaroo) {
            if (attackTimer == timeToHit) {
                float pitch = (float) (OWUtils.generateRandomInterval(1.3, 1.65));
                kangaroo.level().playSound(null, kangaroo.getX(), kangaroo.getY(), kangaroo.getZ(), OWSounds.LEG_HURT.get(), SoundSource.HOSTILE, 1.0f, getComboAttack() == 3 ? pitch / 1.5f : pitch);

                if (getComboAttack() == 3) {
                    for (LivingEntity target : kangaroo.lastAttackHitEntities) {
                        Vec3 motion = target.getDeltaMovement();
                        OWUtils.launchResisted(this, target, motion.x * 0.3, 0.65, motion.z * 0.3);
                        target.hurtMarked = true;

                        if (kangaroo.level() instanceof ServerLevel serverLevel) {
                            Vec3 look = kangaroo.getLookAngle();
                            double spawnX = kangaroo.getX() + look.x * 1.5;
                            double spawnY = kangaroo.getY() + kangaroo.getBbHeight() * 0.5;
                            double spawnZ = kangaroo.getZ() + look.z * 1.5;

                            serverLevel.sendParticles(ParticleTypes.SWEEP_ATTACK,
                                    spawnX, spawnY, spawnZ,
                                    1, 0.0, 0.0, 0.0, 0.0);
                        }
                    }
                }
            }

            if (attackTimer == timeToHit + 21) {
                if (getComboAttack() == 3) {
                    boolean isRided = this.getControllingPassenger() != null;
                    float d0 = (float) ((this.getCombatDamage() / MAX_ATTACKS_IN_COMBO) * (isTame() ? 1.0 : SAVAGE_ENTITY_DAMAGE_MULTIPLIER));
                    runStrike(this.breakout.isBlockCombo(), () -> attackEntitiesInFront(d0, SoundEvents.PLAYER_ATTACK_STRONG, 3.0f * (isRided ? 1 : 1.5f), 3.0f * (isRided ? 1 : 1.5f), 1.5f * (isRided ? 1 : 1.5f), 0.5f));
                    kangaroo.createMiniShockwave();
                    kangaroo.fourthHitFired = true;
                }
            }
        }
        if (this instanceof net.tiew.operationWild.entity.animals.terrestrial.GorillaEntity gorilla) {
            if (attackTimer == timeToHit) {
                boolean clap = getComboAttack() == 3;
                float pitch = (float) (OWUtils.generateRandomInterval(0.95, 1.2));
                gorilla.level().playSound(null, gorilla.getX(), gorilla.getY(), gorilla.getZ(),
                        OWSounds.LEG_HURT.get(), SoundSource.HOSTILE, clap ? 0.6f : 1.0f,
                        clap ? pitch / 1.4f : pitch);

                if (clap) {
                    double clapY = gorilla.getY() + gorilla.getBbHeight() * 0.55;
                    gorilla.level().playSound(null, gorilla.getX(), clapY, gorilla.getZ(),
                            SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.HOSTILE, 1.3f,
                            (float) OWUtils.generateRandomInterval(0.7, 0.8));
                }
            }
        }
    }

    public void interruptCombo() {
        resetCombo(0);
        actualAttackNumber = 0;
    }

    public void onStunned() {
        interruptCombo();
        this.isChargingAttack = false;
    }

    public void resetCombo(int numberOfAttacks) {
        continueComboMaxTimer = 0;
        setPauseCombo(false);
        setCombo(false, numberOfAttacks);
        attackTimer = 0;
        playerContinueCombo = false;
        if (this instanceof net.tiew.operationWild.entity.animals.terrestrial.KangarooEntity kangaroo) {
            kangaroo.fourthHitFired = false;
        }
    }

    public void createCombo(int timeMax, int timeToHit, SoundEvent sound, double width, double height, double reach, boolean spawnBlurr, float backMultiplier) {
        if (!this.isAlive()) return;
        if (this.getTarget() != null && this.getTarget().getHealth() <= 0.0F) {
            this.setTarget(null);
        }
        if (isPauseCombo()) {
            continueComboMaxTimer++;
            if (!this.level().isClientSide()) consumeBufferedComboClick();

            if (this.playerContinueCombo && actualAttackNumber < (MAX_ATTACKS_IN_COMBO - 1)) {
                continueComboMaxTimer = 0;

                actualAttackNumber++;

                resetCombo(actualAttackNumber);
                setCombo(true, actualAttackNumber + 1);
                setPauseCombo(false);
            }

            int comboContinueWindow = timeMax - timeToHit;
            if (continueComboMaxTimer >= comboContinueWindow) {
                resetCombo(0);
                actualAttackNumber = 0;
            }
        } else {
            createComboAttackSystem(timeMax, timeToHit, sound, width, height, reach, spawnBlurr, backMultiplier);
        }
    }

    public void createTameAttackSystem(int timeMax, int timeToHit, SoundEvent sound, double width, double height, double reach, boolean spawnBlurr) {
        if (this.isAttacking()) {
            if (attackTimer < timeMax) attackTimer++;
            else {
                attackTimer = 0;
                setAttacking(false);
                return;
            }
            if (attackTimer == timeToHit) {
                attackEntitiesInFront(this.getCombatDamage(), sound, width, height, reach, 1.0f);
                if (spawnBlurr) OWUtils.spawnBlurrParticle(this.level(), this, 1, 1, 1);
            }
        }
    }

    public void attackEntitiesInFrontSimple(float attackDamage, SoundEvent sound, double width, double height, double reach, float knockbackMultiplier) {
        if (this.level().isClientSide()) {
            return;
        }

        Entity passenger = this.getControllingPassenger();
        float yawToUse = this.getYRot();
        Vec3 posToUse = this.position();

        if (passenger != null) {
            yawToUse = passenger.getYRot();
            posToUse = passenger.position();
        }

        float pitch = (float) OWUtils.generateRandomInterval(0.8, 1.1f);
        double yaw = Math.toRadians(yawToUse);
        double centerX = posToUse.x - Math.sin(yaw) * reach;
        double centerZ = posToUse.z + Math.cos(yaw) * reach;
        double centerY = posToUse.y;

        double extendedHeight = height * 2;

        AABB attackBox = withUnderfootReach(new AABB(
                centerX - width / 2, centerY - extendedHeight / 2, centerZ - width / 2,
                centerX + width / 2, centerY + extendedHeight / 2, centerZ + width / 2
        ));

        List<Entity> entitiesInRange = this.level().getEntities(
                this,
                attackBox,
                entity -> entity instanceof LivingEntity living && canStrikeReach(living)
        );

        boolean bossStruck = net.tiew.operationWild.entity.bosses.OWBossStrikes.strike(this, attackBox, attackDamage);
        if (blockStrikeInProgress && entitiesInRange.isEmpty() && !bossStruck) return;

        for (Entity entity : entitiesInRange) {
            if (entity instanceof LivingEntity livingEntity) {
                if (this.isAlliedTo(livingEntity)) {
                    continue;
                }

                if (livingEntity instanceof Player player && player.getVehicle() != null) {
                    continue;
                }

                boolean hurtResult = livingEntity.hurt(this.damageSources().mobAttack(this), attackDamage);

                if (hurtResult && !(livingEntity instanceof Player player && player.isCreative())) {
                    this.onSuccessfulHit(livingEntity);
                }

                if (knockbackMultiplier > 0 && hurtResult) {
                    if (!(livingEntity instanceof Player player && player.isCreative())) {
                        this.hurtAfterCombo(livingEntity, this.getComboAttack());

                        Vec3 knockbackDirection = livingEntity.position().subtract(this.position()).normalize();
                        Vec3 knockback = knockbackDirection.scale(knockbackMultiplier * 0.4);
                        OWUtils.addVelocityResisted(this, livingEntity, knockback.x, knockback.y * 0.3, knockback.z);
                    }
                }
            }
        }

        this.setFighting(true);
        fightingTime = 200;
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), sound, SoundSource.NEUTRAL, 1.0F, pitch);
    }

    public void createComboSimple(int timeMax, int timeToHit, SoundEvent sound, double width, double height, double reach, float backMultiplier) {
        if (!this.isAlive()) return;

        if (isPauseCombo()) {
            continueComboMaxTimer++;

            if (this.playerContinueCombo && actualAttackNumber < (MAX_ATTACKS_IN_COMBO - 1)) {
                continueComboMaxTimer = 0;

                actualAttackNumber++;

                resetCombo(actualAttackNumber);

                setCombo(true, actualAttackNumber + 1);


                setPauseCombo(false);
            }

            int comboContinueWindow = timeMax - timeToHit;
            if (continueComboMaxTimer >= comboContinueWindow) {
                resetCombo(0);
                actualAttackNumber = 0;
            }
        } else {
            if (this.isCombo()) {
                if (this.getTarget() != null && !this.breakout.isStriking()) {
                    this.setLookAt(this.getTarget().getX(), this.getTarget().getY(), this.getTarget().getZ());
                }

                if (attackTimer < timeMax) {
                    attackTimer++;
                } else {
                    attackTimer = 0;
                    setCombo(false, 0);
                    return;
                }

                if (attackTimer == timeToHit) {
                    boolean blockStrike = this.breakout.landStrike(sound);
                    boolean isRided = this.getControllingPassenger() != null;
                    runStrike(blockStrike, () -> attackEntitiesInFrontSimple(
                            (float) ((this.getCombatDamage() / MAX_ATTACKS_IN_COMBO) * (this.isVehicle() && !this.isTame() ? 1.0 : SAVAGE_ENTITY_DAMAGE_MULTIPLIER)),
                            sound,
                            width * (isRided ? 1 : 1.5f),
                            height * (isRided ? 1 : 1.5f),
                            reach * (isRided ? 1 : 1.5f),
                            backMultiplier
                    ));
                    if (!blockStrike) this.breakout.comboImpact();
                }

                applyComboModification(timeToHit);

                if (attackTimer == timeToHit + 2) {
                    setPauseCombo(true);
                }
            }
        }
    }

    public void setAttackAnimation(int animationId) {
        this.entityData.set(ATTACK_ANIMATION_ID, animationId);
        this.entityData.set(ATTACK_ANIMATION_TICK, this.tickCount);
    }

    public int getAttackAnimation() {
        return this.entityData.get(ATTACK_ANIMATION_ID);
    }

    public int getAttackAnimationTick() {
        return this.entityData.get(ATTACK_ANIMATION_TICK);
    }

    public boolean breakBlocksAround(Vec3 center, float radius, boolean square, float dropChance) {
        if (this.isBaby() || !net.neoforged.neoforge.event.EventHooks.canEntityGrief(this.level(), this) || level().isClientSide) {
            return false;
        }
        boolean flag = false;
        for (BlockPos blockpos : BlockPos.betweenClosed(Mth.floor(center.x - radius),
                Mth.floor(center.y - radius), Mth.floor(center.z - radius),
                Mth.floor(center.x + radius), Mth.floor(center.y + radius),
                Mth.floor(center.z + radius))) {
            BlockState blockstate = this.level().getBlockState(blockpos);

            if (blockstate.blocksMotion() && (blockstate.getBlock().getExplosionResistance() <= 15)
                    && (square || blockpos.distToCenterSqr(center.x, center.y, center.z) < radius * radius)) {
                Random random = new Random();
                if (random.nextFloat() <= dropChance) {
                    level().destroyBlock(blockpos, true);
                }
                flag = true;
            }
        }
        return flag;
    }

    private void handleClientAnimationSync() {
        int currentAnimId = getAttackAnimation();
        int animStartTick = getAttackAnimationTick();

        if (currentAnimId > 0) {
            switch (currentAnimId) {
                case 1:
                    if (!this.attackState.isStarted()) {
                        this.attackState.start(animStartTick);
                    }
                    break;
                case 2:
                    if (!this.attackState2.isStarted()) {
                        this.attackState.stop();
                        this.attackState2.start(animStartTick);
                    }
                    break;
                case 3:
                    if (!this.attackState3.isStarted()) {
                        this.attackState2.stop();
                        this.attackState3.start(animStartTick);
                    }
                    break;
            }
        } else {
            if (this.attackState.isStarted() || this.attackState2.isStarted() || this.attackState3.isStarted()) {
                this.attackState.stop();
                this.attackState2.stop();
                this.attackState3.stop();
            }
        }
    }

    public void setPauseCombo(boolean isCombo) {
        this.entityData.set(IS_COMBO_PAUSED, isCombo);
    }

    public boolean isPauseCombo() {
        return this.entityData.get(IS_COMBO_PAUSED);
    }

    public void setCombo(boolean isCombo, int numberOfAttacks) {
        if (isCombo && OWStun.isStunned(this)) return;
        if (isCombo && !isCombo(numberOfAttacks)) OWSkinEffects.onAttackStarted(this);
        this.entityData.set(IS_COMBO, isCombo);
        this.entityData.set(GET_COMBO_ATTACK, numberOfAttacks);
    }

    public boolean isCombo(int numberOfAttack) {
        return this.entityData.get(IS_COMBO) && this.entityData.get(GET_COMBO_ATTACK) == numberOfAttack;
    }

    public boolean isCombo() {
        return this.entityData.get(IS_COMBO);
    }

    public int getComboAttack() {
        return this.entityData.get(GET_COMBO_ATTACK);
    }

    public float calculateAnimatedYOffset(float animLength, float speedMultiplier, float heightMax, float heightMin, float amplitudeMultiplier) {
        float walkSpeed = this.walkAnimation.speed();
        float walkPos = this.walkAnimation.position();

        float animProgress = (walkPos * speedMultiplier / 20.0F) % animLength / animLength;
        float yOffset;

        if (animProgress < 0.24f / animLength) {
            float progress = animProgress / (0.24f / animLength);
            yOffset = heightMax + (heightMin - heightMax) * progress;
        } else if (animProgress < 0.4f / animLength) {
            yOffset = heightMin;
        } else if (animProgress < 0.56f / animLength) {
            float progress = (animProgress - (0.4f / animLength)) / ((0.56f - 0.4f) / animLength);
            yOffset = heightMin + (heightMax - heightMin) * progress;
        } else if (animProgress < 0.72f / animLength) {
            yOffset = heightMax;
        } else if (animProgress < 0.92f / animLength) {
            float progress = (animProgress - (0.72f / animLength)) / ((0.92f - 0.72f) / animLength);
            yOffset = heightMax + (heightMin - heightMax) * progress;
        } else if (animProgress < 1.12f / animLength) {
            yOffset = heightMin;
        } else if (animProgress < 1.28f / animLength) {
            float progress = (animProgress - (1.12f / animLength)) / ((1.28f - 1.12f) / animLength);
            yOffset = heightMin + (heightMax - heightMin) * progress;
        } else {
            yOffset = heightMax;
        }

        float amplitudeFactor = Math.min(1.0F, walkSpeed * amplitudeMultiplier);
        yOffset *= amplitudeFactor;
        yOffset /= 16.0F;

        return yOffset;
    }

    public void openChestAnimation(ChestBlockEntity chestBlockEntity) {
        if (chestBlockEntity.getLevel() != null && !chestBlockEntity.getLevel().isClientSide()) {
            chestBlockEntity.getLevel().playSound(
                    null,
                    chestBlockEntity.getBlockPos(),
                    SoundEvents.CHEST_OPEN,
                    SoundSource.BLOCKS,
                    0.5F,
                    chestBlockEntity.getLevel().random.nextFloat() * 0.1F + 0.9F
            );

            chestBlockEntity.getLevel().blockEvent(
                    chestBlockEntity.getBlockPos(),
                    chestBlockEntity.getBlockState().getBlock(),
                    1,
                    1
            );
        }
    }

    private static final int GROWTH_SYNC_INTERVAL = 10;
    private static final int ENERGY_LACK_RESEND_TICKS = 10;
    @Nullable private OWPacketSendToClient lastGrowthSync;
    private int lastGrowthSyncTick;
    @Nullable private OWQuestProgressToClient lastQuestSync;
    private int lastQuestRiderId = -1;
    private int lastSyncedResurrectionTimer = Integer.MIN_VALUE;
    private int lastSyncedAttackTimer = Integer.MIN_VALUE;
    private int lastEnergyLackSentTick = -1000;

    private OWPacketSendToClient growthPacket() {
        return new OWPacketSendToClient(this.getId(), this.actualMaturation, this.maxMaturation, this.delayBeforeBabyTask, this.choosenQuestStr, this.babyQuestIsInProgress, this.babyQuestProgressTimer, this.choosenFood);
    }

    private void syncGrowthState(boolean force) {
        OWPacketSendToClient packet = growthPacket();
        if (!force && packet.equals(lastGrowthSync)) return;
        boolean discreteChange = lastGrowthSync == null
                || !java.util.Objects.equals(packet.choosenQuestStr(), lastGrowthSync.choosenQuestStr())
                || packet.babyQuestIsInProgress() != lastGrowthSync.babyQuestIsInProgress()
                || packet.chooseFood() != lastGrowthSync.chooseFood()
                || packet.maxMaturation() != lastGrowthSync.maxMaturation();
        if (!force && !discreteChange && this.tickCount - lastGrowthSyncTick < GROWTH_SYNC_INTERVAL) return;
        lastGrowthSync = packet;
        lastGrowthSyncTick = this.tickCount;
        PacketDistributor.sendToPlayersTrackingEntity(this, packet);
    }

    private void syncEnergyLack() {
        if (!this.canShowVitalEnergyLack) return;
        this.canShowVitalEnergyLack = false;
        if (this.tickCount - lastEnergyLackSentTick < ENERGY_LACK_RESEND_TICKS) return;
        if (this.getControllingPassenger() instanceof ServerPlayer rider) {
            lastEnergyLackSentTick = this.tickCount;
            OWNetworkHandler.sendToClient(new net.tiew.operationWild.networking.packets.to_client.OWEnergyLackToClient(this.getId()), rider);
        }
    }

    private void syncCombatTimers() {
        if (this.resurrectionTimer != lastSyncedResurrectionTimer) {
            lastSyncedResurrectionTimer = this.resurrectionTimer;
            lastSyncedAttackTimer = this.attackTimer;
            PacketDistributor.sendToPlayersTrackingEntity(this, new OWEntityUtilsToClient(this.getId(), this.resurrectionTimer, this.attackTimer));
        } else if (this.attackTimer != lastSyncedAttackTimer && this.getControllingPassenger() instanceof ServerPlayer rider) {
            lastSyncedAttackTimer = this.attackTimer;
            OWNetworkHandler.sendToClient(new OWEntityUtilsToClient(this.getId(), this.resurrectionTimer, this.attackTimer), rider);
        }
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        OWNetworkHandler.sendToClient(growthPacket(), player);
        OWNetworkHandler.sendToClient(new OWEntityUtilsToClient(this.getId(), this.resurrectionTimer, this.attackTimer), player);
        OWNetworkHandler.sendToClient(new OWFoodPacketClient(this.getId(), this.foodGiven, this.foodWanted), player);
        if (this.currentTeam != null) {
            OWNetworkHandler.sendToClient(SyncOWTeamPacket.of(this.getId(), this.currentTeam), player);
        }
    }


    public void closeChestAnimation(ChestBlockEntity chestBlockEntity) {
        if (chestBlockEntity.getLevel() != null && !chestBlockEntity.getLevel().isClientSide()) {
            chestBlockEntity.getLevel().playSound(
                    null,
                    chestBlockEntity.getBlockPos(),
                    SoundEvents.CHEST_CLOSE,
                    SoundSource.BLOCKS,
                    0.5F,
                    chestBlockEntity.getLevel().random.nextFloat() * 0.1F + 0.9F
            );

            chestBlockEntity.getLevel().blockEvent(
                    chestBlockEntity.getBlockPos(),
                    chestBlockEntity.getBlockState().getBlock(),
                    1,
                    0
            );
        }
    }

    /**
     * Dans l'eau, le pas se mesure en trois dimensions : une bête qui pique droit vers le fond ou
     * remonte à la verticale ne parcourt presque rien à l'horizontale, et son animation de
     * déplacement s'éteignait alors qu'elle nageait à pleine vitesse.
     */
    @Override
    public void calculateEntityAnimation(boolean includeHeight) {
        super.calculateEntityAnimation(includeHeight || this.isInWater());
    }

    public void tickRidden(Player player, Vec3 vec3) {
        float yawOBefore = this.yRotO;
        float yawBefore = this.getYRot();
        float bodyBefore = this.yBodyRot;

        super.tickRidden(player, vec3);
        if (net.tiew.operationWild.entity.misc.SlothStatus.isOutOfTime(this)) {
            this.yRotO = yawOBefore;
            this.setYRot(yawBefore);
            this.yBodyRot = bodyBefore;
            player.resetFallDistance();
            return;
        }
        Vec2 vec2 = this.getRiddenRotation(player);
        smoothRotation(vec2, player);
        player.resetFallDistance();

        slide.afterRiddenRotation(player, yawOBefore, yawBefore, bodyBefore);
        glide.afterRiddenRotation(player, yawOBefore, yawBefore, bodyBefore);
        this.afterRiddenTick(player, yawOBefore, yawBefore, bodyBefore);
    }

    private void smoothRotation(Vec2 vec2, Player player) {
        targetYRot = vec2.y;

        float currentYRot = this.getYRot();
        float deltaRot = Mth.wrapDegrees(targetYRot - currentYRot);

        float newYRot = currentYRot + deltaRot * getRotationSpeed();

        if (player.zza == 0 && player.xxa == 0 && !this.isCombo() && getRotationSpeed() < 1.0f && !forceRiderLookBodyRotation()) {
            this.yHeadRot = newYRot;
            this.setXRot(vec2.x);
        } else {
            this.setRot(newYRot, vec2.x);
            this.yRotO = this.yBodyRot = this.yHeadRot = newYRot;
        }
    }

    protected boolean forceRiderLookBodyRotation() {
        return false;
    }

    protected boolean isSittingToggleLocked() {
        return false;
    }

    public Vec2 getRiddenRotation(LivingEntity livingEntity) {
        return new Vec2(livingEntity.getXRot() * 0.5F, livingEntity.getYRot());
    }

    @Override
    public float maxUpStep() {
        return this.getFirstPassenger() instanceof Player ? 1.0f : super.maxUpStep();
    }

    public final AnimationState attack1Combo = new AnimationState();
    public final AnimationState attack2Combo = new AnimationState();
    public final AnimationState attack3Combo = new AnimationState();

    public int attack1ComboTimer = 0;
    public int attack2ComboTimer = 0;
    public int attack3ComboTimer = 0;

    private final boolean[] comboWasActive = new boolean[4];

    protected int tickComboAnimation(int comboNumber, AnimationState state, int timer, int maxTimer, boolean active) {
        if (comboNumber < 1 || comboNumber >= comboWasActive.length) return timer;
        boolean was = comboWasActive[comboNumber];
        comboWasActive[comboNumber] = active;

        if (active) {
            if (!was) {
                state.start(this.tickCount);
                return maxTimer;
            }
            return Math.max(0, timer - 1);
        }
        if (timer > 0) return timer - 1;
        state.stop();
        return 0;
    }

    public Vec3 captureSeatPosition(Entity passenger, float partialTick) {
        float previous = this.seatPartialTick;
        this.seatPartialTick = Mth.clamp(partialTick, 0f, 1f);
        try {
            return captureSeatPosition(passenger);
        } finally {
            this.seatPartialTick = previous;
        }
    }

    public Vec3 captureSeatPosition(Entity passenger) {
        final double[] pos = new double[3];
        final boolean[] placed = {false};
        this.positionRider(passenger, (e, x, y, z) -> {
            pos[0] = x;
            pos[1] = y;
            pos[2] = z;
            placed[0] = true;
        });
        return placed[0] ? new Vec3(pos[0], pos[1], pos[2]) : null;
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction function) {
        if (!this.hasPassenger(passenger) || this.touchingUnloadedChunk()) return;
        double riderY = this.getY() + getBaseRiderYOffset() + getRiderAnimYOffset();
        passenger.fallDistance = 0f;
        function.accept(passenger, this.getX(), riderY, this.getZ());
    }

    protected double getBaseRiderYOffset() {
        return this.getBbHeight() * 0.75;
    }

    protected float getRiderAnimYOffset() {
        return 0f;
    }

    @javax.annotation.Nullable
    public LivingEntity getControllingPassenger() {
        if (this.hasEffect(OWEffects.FEAR_EFFECT.getDelegate())) return null;

        Entity entityRiding = this.getFirstPassenger();
        if (entityRiding != null && entityRiding instanceof LivingEntity living && living.zza == 0) {
        }
        if (entityRiding instanceof Mob) {
            return (Mob) entityRiding;
        } else {
            if (this.isRideEquipped()) {
                entityRiding = this.getFirstPassenger();
                if (entityRiding instanceof Player) {
                    return (Player) entityRiding;
                }
            }

            return null;
        }
    }

    @Override
    public boolean isInWall() {
        return false;
    }

    @Override
    public void die(DamageSource damageSource) {
        flushPlatform();
        super.die(damageSource);

        boolean questDeath = OWExpeditionManager.isExpedition(this.level());
        if (!this.level().isClientSide() && !questDeath) {
            net.minecraft.server.MinecraftServer srv = this.level().getServer();
            if (srv != null) {
                net.tiew.operationWild.waypoint.OWWaypointData.get(srv).remove(this.getUUID());
                net.tiew.operationWild.manuscript.OWManuscriptLedger.get(srv).forget(this.getUUID());
                net.tiew.operationWild.team.OWReputationData.get(srv).removeEntity(this.getUUID());
            }
        }

        ItemStack stack = this.itemStackHandler.getStackInSlot(1);

        if (!stack.isEmpty() && !this.level().isClientSide()) {
            this.spawnAtLocation(stack);
        }

        if (!this.level().isClientSide() && shouldDropSoulOnDeath() && !questDeath) {
            this.spawnAtLocation(this.captureSoul());
        }

        if (this.isInResurrection() && this.level().isClientSide()) {
            LivingEntity owner = this.getOwner();

            if (owner != null && owner instanceof Player) {
                owner.sendSystemMessage(Component.translatable("tooltip.resurrection_failed", this.getName().getString()).setStyle(Style.EMPTY.withBold(true).withColor(0xd94747)));
            }
        }
    }

    public float babyHitboxFactor() {
        float progress = Mth.clamp(this.getMaturationPercentage() / 100f, 0f, 1f);
        return BABY_HITBOX_MIN_FACTOR + (1f - BABY_HITBOX_MIN_FACTOR) * progress;
    }

    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        EntityDimensions base = this.getType().getDimensions();
        if (!this.isBaby()) return base;
        float factor = babyHitboxFactor();
        return EntityDimensions.scalable(Math.max(BABY_HITBOX_MIN_SIZE, base.width() * factor), Math.max(BABY_HITBOX_MIN_SIZE, base.height() * factor));
    }

    @Override
    public boolean killedEntity(ServerLevel level, LivingEntity target) {

        if (isQuestInProgress(DailyQuestRegistry.quest11) && !this.level().isClientSide()) {
            this.executeQuestProgression((byte) 10);
        }

        long currentTime = System.currentTimeMillis();
        if (lastKillTime == 0 || currentTime - lastKillTime > 250) {
            killCounter = 1;
        } else {
            killCounter++;
        }
        lastKillTime = currentTime;

        if (killCounter >= 5) {
            if (isQuestInProgress(DailyQuestRegistry.quest8) && !this.level().isClientSide()) {
                this.executeQuestProgression((byte) 7);
            }
            killCounter = 0;
        }

        if (lastKillTime2 == 0 || currentTime - lastKillTime2 > 5000) {
            killCounter2 = 1;
        } else {
            killCounter2++;
        }
        lastKillTime2 = currentTime;

        if (killCounter2 >= 10) {
            if (isQuestInProgress(DailyQuestRegistry.quest9) && !this.level().isClientSide()) {
                this.executeQuestProgression((byte) 8);
            }
            killCounter2 = 0;
        }

        if (isQuestInProgress(DailyQuestRegistry.quest7) && !this.level().isClientSide()) {
            this.executeQuestProgression((byte) 6);
        }

        return super.killedEntity(level, target);
    }

    private InteractionResult saveColor(Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        Item item = itemstack.getItem();
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(item);

        int newColor = switch (itemId.toString()) {
            case "minecraft:white_dye" -> 0xD7CEC5;
            case "minecraft:orange_dye" -> 0xD87F33;
            case "minecraft:magenta_dye" -> 0xB24CD8;
            case "minecraft:light_blue_dye" -> 0x6699D8;
            case "minecraft:yellow_dye" -> 0xE5E533;
            case "minecraft:lime_dye" -> 0x7FCC19;
            case "minecraft:pink_dye" -> 0xF27FA5;
            case "minecraft:gray_dye" -> 0x4C4C4C;
            case "minecraft:light_gray_dye" -> 0x999999;
            case "minecraft:cyan_dye" -> 0x4C7F99;
            case "minecraft:purple_dye" -> 0x7F3FB2;
            case "minecraft:blue_dye" -> 0x3366CC;
            case "minecraft:brown_dye" -> 0x664C33;
            case "minecraft:green_dye" -> 0x667F33;
            case "minecraft:red_dye" -> 0x993333;
            case "minecraft:black_dye" -> 0x191919;
            default -> -1;
        };

        if (newColor == -1) {
            return InteractionResult.PASS;
        }

        if (getNecklaceColor() != newColor) {
            setNecklaceColor(newColor);
            if (!player.isCreative()) itemstack.shrink(1);
            player.swing(hand, true);
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.isKnockedOut()) return InteractionResult.PASS;
        if (this.hasPassenger(player) && net.tiew.operationWild.event.OWItemUseRestrictions.isFreeRider(player, this)
                && net.tiew.operationWild.event.OWItemUseRestrictions.isUsableItem(player.getItemInHand(hand))) {
            return InteractionResult.PASS;
        }

        ItemStack itemstack = player.getItemInHand(hand);
        Item item = itemstack.getItem();

        if (isTame() && isBaby() && babyQuestIsInProgress && choosenQuest == 0 && !level().isClientSide()) {
            if (item == choosenFood) {
                resetBabyQuest(true);
                itemstack.shrink(1);
            }
            return InteractionResult.SUCCESS;
        }

        if (this.getHealth() < this.getMaxHealth() && this.isTame() && this.canEatFood(itemstack)) {
            if (!this.level().isClientSide()) {
                healWithFood(itemstack, 1.5f);
                itemstack.consume(1, player);
                this.playSound(SoundEvents.CAMEL_EAT, 1.0f, 1.0f);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide());
        }

        if (itemstack.is(Tags.Items.DYES) && isTame()) {
            saveColor(player, hand);
            return InteractionResult.SUCCESS;
        }

        if (this.isTame() && !isBaby() && !this.level().isClientSide() && hand == InteractionHand.MAIN_HAND) {
            if (player.isSteppingCarefully() && !this.isInResurrection()) {
                if (this.isSittingToggleLocked()) return InteractionResult.PASS;

                if (!this.hasTribePermission(player, net.tiew.operationWild.team.OWTribePermission.CONTROL))
                    return InteractionResult.PASS;
                if (this.getControllingPassenger() != null) return InteractionResult.PASS;
                if (this.sittingCooldown > 0) return InteractionResult.PASS;

                this.setSitting(!isSitting());
                this.sittingCooldown = 20;
                if (player instanceof ServerPlayer serverPlayer) {
                    if (!this.isSitting())
                        OWUtils.showMessage(serverPlayer, "tooltip.following", TextColor.fromRgb(0xFFFFFF), false);
                    else OWUtils.showMessage(serverPlayer, "tooltip.sitting", TextColor.fromRgb(0xFFFFFF), false);
                }

                return InteractionResult.SUCCESS;
            } else {
                if (!this.isSitting() && !this.isInSitTransition() && !this.isInResurrection() && !itemstack.is(Tags.Items.FOODS) && !this.isBaby()) {
                    if (!this.hasTribePermission(player, net.tiew.operationWild.team.OWTribePermission.CONTROL)) {
                        return InteractionResult.PASS;
                    }
                    player.startRiding(this);
                }
            }
        }

        return super.mobInteract(player, hand);
    }

    public void handleRunningEffects(int maxRunTime, SoundEvent soundEvent, float pitch, int[] runTimeSound) {
        if (this.isInWater()) return;
        if (((this.isRunning()) || getTarget() != null)) {
            if (this.level().isClientSide()) {
                if (this.getDeltaMovement().horizontalDistanceSqr() > 0.01) {
                    runTime++;
                    if (runTime >= maxRunTime) runTime = 0;
                    if ((runTime == runTimeSound[0] || runTime == runTimeSound[1]) && this.onGround()) {
                        this.level().playLocalSound(
                                this.getX(), this.getY(), this.getZ(),
                                soundEvent,
                                this.getSoundSource(),
                                0.8f, pitch,
                                false
                        );
                    }
                } else {
                    runTime = 0;
                }
            }
        }
    }

    @Override
    public PlayerTeam getTeam() {
        return super.getTeam();
    }

    @Override
    public boolean removeWhenFarAway(double v) {
        return false;
    }

    @Override
    public boolean checkSpawnRules(net.minecraft.world.level.LevelAccessor level, MobSpawnType spawnType) {
        return true;
    }

    @Override
    public boolean canBeLeashed() {
        return super.canBeLeashed();
    }

    public void setSaddle(boolean isSaddled) {
        this.entityData.set(SADDLED, isSaddled);
    }

    public void onSaddleEquipped(ItemStack saddle) {
    }

    public boolean requiresSaddleToRide() {
        return true;
    }

    public final boolean isRideEquipped() {
        return this.isSaddled() || !this.requiresSaddleToRide();
    }

    public boolean isSaddled() {
        return this.entityData.get(SADDLED);
    }

    private net.tiew.operationWild.entity.platform.OWPlatform platform;

    @Nullable
    public net.tiew.operationWild.entity.platform.OWPlatformProfile platformProfile() {
        return null;
    }

    @Nullable
    public Item acceptPlatform() {
        return null;
    }

    public boolean isPlatformItem(ItemStack stack) {
        Item item = acceptPlatform();
        return item != null && !stack.isEmpty() && stack.is(item);
    }

    public boolean hasPlatform() {
        return this.entityData.get(PLATFORM_EQUIPPED);
    }

    @Nullable
    @Override
    public net.tiew.operationWild.entity.platform.OWPlatform getPlatform() {
        if (!hasPlatform()) return null;
        return ensurePlatform();
    }

    @Nullable
    private net.tiew.operationWild.entity.platform.OWPlatform ensurePlatform() {
        if (platform == null) {
            net.tiew.operationWild.entity.platform.OWPlatformProfile profile = platformProfile();
            if (profile == null) return null;
            platform = new net.tiew.operationWild.entity.platform.OWPlatform(this, profile);
        }
        return platform;
    }

    public void setPlatformEquipped(boolean equipped, ItemStack stack) {
        if (this.level().isClientSide()) return;
        net.tiew.operationWild.entity.platform.OWPlatform owned = ensurePlatform();
        if (owned == null) return;
        this.entityData.set(PLATFORM_EQUIPPED, equipped);
        if (equipped) {
            owned.activate();
            owned.load(stack.getOrDefault(net.tiew.operationWild.component.OWDataComponentTypes.PLATFORM_BLOCKS.get(),
                    net.tiew.operationWild.entity.platform.OWPlatformBlocks.EMPTY));
        } else {
            owned.clear();
            owned.deactivate();
        }
        refreshPlatformLoadModifier();
        net.tiew.operationWild.entity.platform.OWPlatformEvents.broadcast(this, owned.snapshot(false));
    }

    private void refreshPlatformFromInventory() {
        if (platformProfile() == null) return;
        ItemStack stack = this.itemStackHandler.getStackInSlot(0);
        setPlatformEquipped(isPlatformItem(stack), stack);
    }

    @Override
    public float platformScale() {
        return this.getScale() * this.getScale();
    }

    @Override
    public boolean canBuildOnPlatform(Player player) {
        if (player.getAbilities().instabuild) return true;
        UUID owner = this.getOwnerUUID();
        if (owner == null) return false;
        if (owner.equals(player.getUUID())) return true;
        net.minecraft.server.MinecraftServer server = this.level().getServer();
        if (server == null) return false;
        net.tiew.operationWild.team.OWTribesSavedData tribes = net.tiew.operationWild.team.OWTribesSavedData.get(server);
        net.tiew.operationWild.team.OWTeam ownerTribe = tribes.findTeamByMember(owner);
        return ownerTribe != null && ownerTribe == tribes.findTeamByMember(player.getUUID());
    }

    @Override
    public void onPlatformChanged() {
        net.tiew.operationWild.entity.platform.OWPlatform owned = getPlatform();
        if (owned == null || this.level().isClientSide()) return;
        flushPlatform();
        refreshPlatformLoadModifier();
        net.tiew.operationWild.entity.platform.OWPlatformEvents.broadcast(this, owned.snapshot(false));
    }

    @Override
    public void flushPlatform() {
        net.tiew.operationWild.entity.platform.OWPlatform owned = getPlatform();
        if (owned == null || this.level().isClientSide()) return;
        ItemStack stack = this.itemStackHandler.getStackInSlot(0);
        if (isPlatformItem(stack)) {
            stack.set(net.tiew.operationWild.component.OWDataComponentTypes.PLATFORM_BLOCKS.get(), owned.snapshot(true));
        }
    }

    @Override
    public void receivePlatformBlocks(net.tiew.operationWild.entity.platform.OWPlatformBlocks blocks) {
        net.tiew.operationWild.entity.platform.OWPlatform owned = ensurePlatform();
        if (owned != null) owned.load(blocks);
    }

    @Override
    public net.minecraft.world.phys.AABB getBoundingBoxForCulling() {
        net.tiew.operationWild.entity.platform.OWPlatform owned = getPlatform();
        net.minecraft.world.phys.AABB box = super.getBoundingBoxForCulling();
        return owned == null ? box : box.minmax(owned.worldBounds());
    }

    @Override
    public boolean platformCollidable() {
        return !this.isKnockedOut();
    }

    @Nullable
    @Override
    public net.minecraft.world.entity.item.ItemEntity spawnAtLocation(net.minecraft.world.level.ItemLike item) {
        if (!this.level().isClientSide() && this.isDeadOrDying() && this.hasPlatform() && item.asItem() == this.acceptSaddle()) {
            flushPlatform();
            return super.spawnAtLocation(this.equippedSaddleStack().copy());
        }
        return super.spawnAtLocation(item);
    }

    public ItemStack equippedSaddleStack() {
        return this.itemStackHandler.getStackInSlot(0);
    }

    private static final float PLATFORM_BODY_TURN_SPEED = 6.0f;

    @Override
    protected net.minecraft.world.entity.ai.control.BodyRotationControl createBodyControl() {
        return new net.minecraft.world.entity.ai.control.BodyRotationControl(this) {
            @Override
            public void clientTick() {
                OWEntity self = OWEntity.this;
                if (self.hasPlatform()) {
                    self.yBodyRot = Mth.approachDegrees(self.yBodyRot, self.getYRot(), PLATFORM_BODY_TURN_SPEED);
                    self.yHeadRot = Mth.rotateIfNecessary(self.yHeadRot, self.yBodyRot, (float) self.getMaxHeadYRot());
                    return;
                }
                super.clientTick();
            }
        };
    }

    @Override
    public void push(Entity entity) {
        if (hasPlatform() && net.tiew.operationWild.entity.platform.OWPlatformPhysics.isOverPlatform(entity, this)) return;
        super.push(entity);
    }

    @Override
    protected void doPush(Entity entity) {
        if (hasPlatform() && net.tiew.operationWild.entity.platform.OWPlatformPhysics.isOverPlatform(entity, this)) return;
        super.doPush(entity);
    }

    public java.util.List<OWSaddleShield> saddleShields() {
        return java.util.List.of();
    }

    @Nullable
    public OWHeadHitbox headHitbox() {
        return OWHeadHitboxes.get(BuiltInRegistries.ENTITY_TYPE.getKey(this.getType()));
    }

    public java.util.Set<String> excludedHeadParts() {
        return java.util.Set.of();
    }

    public boolean hasStandardHeadPose() {
        return true;
    }

    public float headHitboxRootPitch() {
        return 0f;
    }

    public float modelRenderScale() {
        float scale = this.getScale();
        if (this instanceof BoaEntity) return scale;
        if (!this.isBaby()) return scale * scale;
        float babyScale = scale / 2.25f;
        return scale * (babyScale + (scale - babyScale) * this.getMaturationPercentage() / 100f);
    }

    public boolean isSedativeHeadshot(@Nullable Entity projectile) {
        if (projectile == null || this.isSleeping() || this.isNapping() || this.isSitting()
                || this.isPassenger() || this.deathTime > 0 || !this.hasStandardHeadPose()) return false;
        OWHeadHitbox hitbox = this.headHitbox();
        return hitbox != null && hitbox.isHeadshot(this, projectile, this.excludedHeadParts());
    }

    public boolean isSaddleShieldDisabled() {
        return this.level().getGameTime() < saddleShieldDisabledUntil;
    }

    public void disableSaddleShield(int ticks) {
        saddleShieldDisabledUntil = this.level().getGameTime() + ticks;
    }

    public void reportSaddleShieldPoses(OWSaddleShield.Pose[] poses) {
        this.reportedShieldPoses = poses;
        this.reportedShieldPoseTime = this.level().getGameTime();
    }

    @Nullable
    public OWSaddleShield.Pose reportedSaddleShieldPose(int index) {
        OWSaddleShield.Pose[] poses = this.reportedShieldPoses;
        if (poses == null || index >= poses.length) return null;
        if (this.level().getGameTime() - this.reportedShieldPoseTime > OWSaddleShield.POSE_REPORT_LIFETIME) return null;
        return poses[index];
    }

    public void setFed(boolean isFed) {
        this.entityData.set(IS_FED, isFed);
    }

    public boolean isFed() {
        return this.entityData.get(IS_FED);
    }

    public boolean isTame() {
        return (this.entityData.get(DATA_FLAGS_ID) & 4) != 0;
    }

    public void addTamingExperience(double experience, Player player) {
        if (!(player instanceof ServerPlayer serverPlayer)) return;

        net.tiew.operationWild.core.OWTamingXp.grantTamingXp(serverPlayer, experience);

        double total = net.tiew.operationWild.core.OWTamingXp.getTamingXp(serverPlayer);
        String advancement = selectTamingAdvancement(total);
        if (!advancement.isEmpty()) {
            serverPlayer.getServer().getCommands().performPrefixedCommand(serverPlayer.getServer().createCommandSourceStack().withSuppressedOutput(),
                    "advancement grant " + serverPlayer.getGameProfile().getName() + " only " + OperationWild.MOD_ID + ":" + advancement);
        }
    }

    private String selectTamingAdvancement(double tamingExperience) {
        if (tamingExperience >= 4000) return "legendary_adventurer";
        else if (tamingExperience >= 2700) return "professional_tamer";
        else if (tamingExperience >= 1500) return "renowned_tamer";
        else if (tamingExperience >= 300) return "novice_tamer";
        return "";
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 8) {
            if (this.level().isClientSide()) {
                for (int i = 0; i < 50; i++) {
                    OWUtils.spawnParticles(this, ParticleTypes.TOTEM_OF_UNDYING, 0, 0, 0, i, (double) i / 5);
                }
            }
        } else {
            super.handleEntityEvent(id);
        }
    }

    public boolean isRitualThrall() {
        return this.getPersistentData().hasUUID(net.tiew.operationWild.entity.resurrection.OWResurrectionRitual.TAG_RITUAL);
    }

    public void setTame(boolean tame, Player player) {
        if (this.level().isClientSide()) return;
        if (tame && this.isRitualThrall()) return;
        if (!tame) {
            this.entityData.set(DATA_FLAGS_ID, (byte) (this.entityData.get(DATA_FLAGS_ID) & -5));
            return;
        }

        this.applyTame(player.getUUID(), player.getName().getString());

        if (player instanceof ServerPlayer serverPlayer) {
            OWAdvancementAwards.grantTaming(serverPlayer, this.getType(), this.getTamingAdvancement());
        }

        if (this.getOwner() != null && !this.skipNameSelection) {
            boolean isOwnerNearby = this.getOwner().distanceTo(this) <= 20;

            if (isOwnerNearby) {
                OWNetworkHandler.sendToClient(new OpenChooseNameScreen(this.getId()), (ServerPlayer) player);
            } else
                this.setNickname(this.defaultNickname());
        }
    }

    public void setTameForAbsentOwner(UUID ownerId) {
        if (this.level().isClientSide()) return;
        if (this.isRitualThrall()) return;
        String ownerName = null;
        net.minecraft.server.MinecraftServer server = this.getServer();
        if (server != null && server.getProfileCache() != null) {
            ownerName = server.getProfileCache().get(ownerId).map(com.mojang.authlib.GameProfile::getName).orElse(null);
        }
        this.applyTame(ownerId, ownerName);
        if (!this.skipNameSelection) this.setNickname(this.defaultNickname());
    }

    private void applyTame(UUID ownerId, @Nullable String ownerName) {
        setNecklaceColor(0x993333);
        int levelPointsBonus = this.getHealth() < this.getMaxHealth() / 2 ? 0 : (int) ((this.getHealth() - (this.getMaxHealth() / 2)) / (this.getMaxHealth() / 10));
        if (!isBaby() && canLevelUp()) this.setLevelPoints(levelPointsBonus);
        this.entityData.set(DATA_FLAGS_ID, (byte) (this.entityData.get(DATA_FLAGS_ID) | 4));
        this.setTamedAttributes(this, this.getAttributeBaseValue(Attributes.MAX_HEALTH));
        this.navigation.recomputePath();
        this.setTarget(null);
        this.level().broadcastEntityEvent(this, (byte) 7);
        this.setSitting(false);
        this.setNap(false);

        this.setHealth(this.getMaxHealth());
        double pitch = OWUtils.generateRandomInterval(0.8, 1.0);
        this.playSound(OWSounds.TAME_SUCCESS.get(), 1.0f, (float) pitch);
        this.playSound(SoundEvents.TOTEM_USE);
        this.level().broadcastEntityEvent(this, (byte) 8);
        this.setOwnerUUID(ownerId);
        setCachedOwnerName(ownerName);
        this.setDamageToClient(this.getDamage());
        this.setCurrentMode(Mode.Passive);
        this.setPassive(true);
        int defaultSkin = this.getDefaultSkinIndex();
        if (this.getSkinIndex() == 0 && defaultSkin > 0) this.changeSkin(defaultSkin, false);
    }

    private String defaultNickname() {
        return this.getType().getDescription().getString();
    }

    public static void addExperienceCommand(OWEntity entity, int amount) {
        entity.gainLevelXp(amount);
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity living) {
        this.setRunning(false);
        net.tiew.operationWild.entity.platform.OWPlatform owned = this.getPlatform();
        if (owned != null && owned.isCollidable() && this.platformDismountOnDeck()) {
            Vec3 onDeck = owned.dismountPoint(living);
            if (onDeck != null) return onDeck;
        }
        return super.getDismountLocationForPassenger(living);
    }

    private ResourceLocation selectAdvancementByEntity() {
        return this.getTamingAdvancement();
    }

    public boolean shouldTryTeleportToOwner() {
        if (this.isBaby()) return false;
        if (!this.isFollowingOwner()) return false;
        LivingEntity livingentity = this.getOwner();
        return livingentity != null && this.distanceToSqr(this.getOwner()) >= (double) 432.0F;
    }

    @Override
    public int getEntityColor() {
        return 0x000000;
    }

    @Override
    public float getTheoreticalScale() {
        return 0;
    }

    @Override
    public double getTamingExperience() {
        return 0;
    }

    @Override
    public OWEntityConfig.Archetypes getArchetype() {
        return null;
    }

    @Override
    public OWEntityConfig.Category getCategory() {
        return OWEntityConfig.Category.of(getClass());
    }

    @Override
    public OWEntityConfig.Diet getDiet() {
        return null;
    }

    @Override
    public OWEntityConfig.Temperament getTemperament() {
        return null;
    }

    @Override
    public void hurtAfterCombo(LivingEntity entity, int comboAttack) {

    }

    protected void onSuccessfulHit(LivingEntity entity) {

    }

    @Override
    public float vehicleRunSpeedMultiplier() {
        return 0;
    }

    @Override
    public float vehicleWalkSpeedMultiplier() {
        return 0;
    }

    @Override
    public float vehicleComboSpeedMultiplier() {
        return 0;
    }

    @Override
    public float vehicleWaterSpeedDivider() {
        return 0;
    }

    protected boolean isLeapingVehicle() {
        return false;
    }

    protected double leapingFallLimit() {
        return -0.08;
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
        return null;
    }

    @Override
    public ResourceLocation getTamingAdvancement() {
        return ResourceLocation.fromNamespaceAndPath(OperationWild.MOD_ID, "");
    }

    @Override
    public float getMaxVitalEnergy() {
        return 0;
    }

    @Override
    public float getVitalEnergyRecuperation() {
        return 0;
    }

    public boolean isEnergyRecoveryBoosted() {
        return false;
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
        return false;
    }

    @Override
    public float getRotationSpeed() {
        return 0;
    }

    public enum Mode {
        Passive,
        Aggressive;
    }

    public Mode currentMode;

    public Mode getCurrentMode() {
        if (currentMode == null) currentMode = this.isPassive() ? Mode.Passive : Mode.Aggressive;
        return currentMode;
    }

    public void setCurrentMode(Mode mode) {
        this.currentMode = mode;
    }

    public void switchMode(Player player) {
        Component tooltipMode = null;
        if (currentMode == null) {
            currentMode = Mode.Passive;
        }

        switch (currentMode) {
            case Passive:
                currentMode = Mode.Aggressive;
                tooltipMode = Component.translatable("tooltip.modeAggressive");
                this.setPassive(false);
                break;
            case Aggressive:
                currentMode = Mode.Passive;
                tooltipMode = Component.translatable("tooltip.modePassive");
                this.setPassive(true);
                break;
        }
        if (player != null) {
            boolean isAggressive = currentMode == Mode.Aggressive;
            OWUtils.showMode((ServerPlayer) player, isAggressive);
        }

    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor levelAccessor, DifficultyInstance difficultyInstance, MobSpawnType mobSpawnType, @Nullable SpawnGroupData spawnGroupData) {
        setMaxSleepingBarTo((int) OWUtils.determinateMinAndMax(maxSleepBar, SOMNOLENCE_SPREAD_PERCENT));
        if (!(this instanceof Submarine)) {

            boolean isBoa = this instanceof BoaEntity;
            float[] scales = new float[]{0.95f, 1.05f};
            float[] boaScales = new float[]{0.9f, 1.15f};

            this.setRandomScale(this.averageScale, isBoa ? boaScales[0] : scales[0], isBoa ? boaScales[1] : scales[1]);
        } else {
            this.setScale(1.0f);
        }
        this.setGender(this.random.nextInt(2));
        return super.finalizeSpawn(levelAccessor, difficultyInstance, mobSpawnType, spawnGroupData);
    }

    @Override
    public boolean isFood(ItemStack itemStack) {
        return false;
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
        return null;
    }

    public void setAscentMissionValue(AscentMission mission, double $$0) {
        if (!this.level().isClientSide() && this.isTame()) {
            mission.setActualValue($$0);
        }
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        if (entity instanceof BoaTailPart tailPart) {
            Entity parent = tailPart.getParent();
            if (parent == this) return true;
            if (parent instanceof LivingEntity parentLiving) return this.isAlliedTo(parentLiving);
        }

        if (this.isTame() && this.getOwnerUUID() != null
                && entity instanceof TamableAnimal tamable
                && this.getOwnerUUID().equals(tamable.getOwnerUUID())) {
            return true;
        }

        OWTeam myTeam = this.resolvedTeam();
        if (myTeam != null) {
            if (entity instanceof OWEntity other) {
                OWTeam otherTeam = other.resolvedTeam();
                if (otherTeam != null && otherTeam.getTeamId() == myTeam.getTeamId()) return true;
            }
            if (entity instanceof Player player && myTeam.isMember(player.getUUID())) {
                return true;
            }
        }

        return super.isAlliedTo(entity);
    }

    protected boolean isBlockStrikeInProgress() {
        return blockStrikeInProgress;
    }

    private void runStrike(boolean blockStrike, Runnable strike) {
        this.blockStrikeInProgress = blockStrike;
        try {
            strike.run();
        } finally {
            this.blockStrikeInProgress = false;
        }
    }

    private AABB withUnderfootReach(AABB attackBox) {
        if (this.getControllingPassenger() != null) return attackBox;
        return attackBox.minmax(this.getBoundingBox().expandTowards(0.0, -UNDERFOOT_STRIKE_DEPTH, 0.0));
    }

    private boolean canStrikeReach(LivingEntity target) {
        if (!blockStrikeInProgress) return true;
        if (target.getClass() == this.getClass() && !(target instanceof OWEntity kin && kin.isTame())) return false;
        Vec3 from = new Vec3(this.getX(), this.getY() + this.getBbHeight() * 0.5, this.getZ());
        AABB box = target.getBoundingBox();
        Vec3 center = box.getCenter();
        Vec3[] aims = {center, target.getEyePosition(), new Vec3(center.x, box.minY + 0.1, center.z)};
        for (Vec3 aim : aims) {
            HitResult hit = this.level().clip(new ClipContext(from, aim, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            if (hit.getType() == HitResult.Type.MISS) return true;
        }
        return false;
    }

    protected AABB strikeBox(double width, double height, double reach) {
        double yaw = Math.toRadians(this.getYRot());

        double centerX = this.getX() - Math.sin(yaw) * reach;
        double centerZ = this.getZ() + Math.cos(yaw) * reach;
        double centerY = this.getY() + 0.5;

        double extendedHeight = height * 2;

        return withUnderfootReach(new AABB(
                centerX - width / 2, centerY - extendedHeight / 2, centerZ - width / 2,
                centerX + width / 2, centerY + extendedHeight / 2, centerZ + width / 2
        ));
    }

    public void attackEntitiesInFront(float attackDamage, SoundEvent sound, double width, double height, double reach, float $$1) {
        float pitch = (float) OWUtils.generateRandomInterval(0.8, 1.1f);
        AABB attackBox = strikeBox(width, height, reach);

        List<Entity> entitiesInRange = this.level().getEntities(
                this,
                attackBox,
                entity -> entity instanceof LivingEntity living && canStrikeReach(living)
        );

        this.lastAttackHitEntities.clear();
        boolean bossStruck = net.tiew.operationWild.entity.bosses.OWBossStrikes.strike(this, attackBox, attackDamage);
        if (blockStrikeInProgress && entitiesInRange.isEmpty() && !bossStruck) return;

        UUID ownerUUID = null;
        if (this instanceof TamableAnimal tamable) {
            ownerUUID = tamable.getOwnerUUID();
        }

        int entitiesProcessed = 0;
        for (Entity entity : entitiesInRange) {
            if (entity instanceof LivingEntity livingEntity) {
                entitiesProcessed++;

                if (ownerUUID != null && entity instanceof Player player && player.getUUID().equals(ownerUUID)) {
                    continue;
                }

                if (this.isAlliedTo(livingEntity)) {
                    continue;
                }

                if (ownerUUID != null && entity instanceof TamableAnimal otherTamable && otherTamable.getOwnerUUID() != null && otherTamable.getOwnerUUID().equals(ownerUUID)) {
                    continue;
                }

                if (livingEntity instanceof Player player && player.getVehicle() != null) {
                    continue;
                }

                if (this instanceof BoaEntity) {
                    if (livingEntity instanceof BoaTailPart boaTail) {
                        continue;
                    }
                }

                if (this.isAssassin() && OWUtils.RANDOM(10)) {

                    if (!this.level().isClientSide()) {
                        boolean hurtResult = livingEntity.hurt(this.damageSources().mobAttack(this), attackDamage *= 1.25f);
                        if (hurtResult && !(livingEntity instanceof Player p && p.isCreative())) {
                            this.onSuccessfulHit(livingEntity);
                            this.lastAttackHitEntities.add(livingEntity);
                        }
                    }

                    if ($$1 > 0) {
                        if (livingEntity instanceof Player player && player.isCreative()) {
                            return;
                        }
                        Vec3 knockbackDirection = livingEntity.position().subtract(this.position()).normalize();
                        Vec3 knockback = knockbackDirection.scale($$1 * 0.5);
                        OWUtils.addVelocityResisted(this, livingEntity, knockback.x, knockback.y * 0.3, knockback.z);
                    }

                    OWUtils.spawnParticles(livingEntity, ParticleTypes.CRIT, 0, 0.5, 0, 20, 3);
                    this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.NEUTRAL, 1.0F, pitch);
                } else {

                    float finalDamage = attackDamage;

                    boolean heartShot = false;
                    if (this instanceof BoaEntity boaHeart
                            && this.getControllingPassenger() instanceof Player heartRider
                            && boaHeart.isThermalHeartTarget(livingEntity)
                            && boaHeart.isLookingAtHeart(heartRider, livingEntity)) {
                        finalDamage *= net.tiew.operationWild.entity.attacks.OWAttacksConstants.Boa.THERMAL_HEART_MULT;
                        heartShot = true;
                    }

                    if (!this.level().isClientSide()) {
                        boolean hurtResult = livingEntity.hurt(this.damageSources().mobAttack(this), finalDamage);
                        if (hurtResult && !(livingEntity instanceof Player p && p.isCreative())) {
                            this.onSuccessfulHit(livingEntity);
                            this.lastAttackHitEntities.add(livingEntity);
                            if (heartShot && this instanceof BoaEntity boaBleed) {
                                boaBleed.spawnHeartBleed(livingEntity);
                                if (this.getControllingPassenger() instanceof net.minecraft.server.level.ServerPlayer sp) {
                                    net.tiew.operationWild.networking.OWNetworkHandler.sendToClient(
                                            new net.tiew.operationWild.networking.packets.to_client.HeartShotPacket(livingEntity.getId()), sp);
                                }
                            }
                        }
                    }

                    this.hurtAfterCombo(livingEntity, this.getComboAttack());

                    if ($$1 > 0) {
                        if (livingEntity instanceof Player player && player.isCreative()) {
                            return;
                        }
                        Vec3 knockbackDirection = livingEntity.position().subtract(this.position()).normalize();
                        Vec3 knockback = knockbackDirection.scale($$1 * 0.4);
                        OWUtils.addVelocityResisted(this, livingEntity, knockback.x, knockback.y * 0.3, knockback.z);
                    }

                    if (this.isTame() && isPilotRiding()) {
                        this.setFighting(true);
                    }
                }

                if (isQuestInProgress(DailyQuestRegistry.quest1) && !this.level().isClientSide()) {
                    this.executeQuestProgression((byte) 0);
                }
                if (isQuestInProgress(DailyQuestRegistry.quest10) && livingEntity.getMaxHealth() > this.getMaxHealth() && !this.level().isClientSide()) {
                    this.executeQuestProgression((byte) 9);
                }

                long currentTime = System.currentTimeMillis();
                if (lastHurtTime == 0 || currentTime - lastHurtTime > 5000) {
                    hitCounter = 1;
                } else {
                    hitCounter += (int) attackDamage;
                }
                lastHurtTime = currentTime;

                if (hitCounter >= 40) {
                    if (isQuestInProgress(DailyQuestRegistry.quest5)) {
                        this.executeQuestProgression((byte) 4);
                    }
                    hitCounter = 0;
                }
            }
        }

        fightingTime = 200;
        this.setFighting(true);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), sound, SoundSource.NEUTRAL, 1.0F, pitch);
    }

    public final Map<String, TransitionData> transitions = new HashMap<>();

    protected int sitTransitionTicks() {
        return 20;
    }

    public void createTransitionAnimation(String name, AnimationState animationState, boolean condition, int maxDuration) {
        if (this.level().isClientSide()) {
            TransitionData data = transitions.computeIfAbsent(name, k -> new TransitionData(animationState));

            if (condition && !data.shouldPlay) {
                data.animationState.start(this.tickCount);
                data.shouldPlay = true;
                data.timer = 0;
            }

            if (!condition) {
                if (data.shouldPlay) {
                    data.animationState.stop();
                    data.timer = 0;
                }
                data.shouldPlay = false;
            }

            if (data.shouldPlay && data.timer < maxDuration) {
                data.timer++;
            } else if (data.timer >= maxDuration) {
                data.animationState.stop();
            }

            if (this.tickCount < 60 && data.shouldPlay) {
                data.animationState.stop();
            }
        }
    }

    public static class TransitionData {
        AnimationState animationState;
        boolean shouldPlay = false;
        int timer = 0;

        TransitionData(AnimationState animationState) {
            this.animationState = animationState;
        }
    }

    public int getTypeVariant() {
        return this.entityData.get(VARIANT);
    }

    public void createIdleAnimation(boolean condition) {
        if (!condition) return;
        this.idleAnimationState.startIfStopped(this.tickCount);
    }

    public void createAttackAnimation(int maxDuration, boolean condition) {
        if (!condition) return;

        if ((this.getState() == 1 || this.isAttacking()) && this.isAlive() && this.attackAnimationTimeout <= 0) {
            this.attackAnimationTimeout = maxDuration;
            this.attackAnimationState.start(this.tickCount);
        } else --this.attackAnimationTimeout;

        if (this.getState() != 1 && !this.isAttacking()) {
            attackAnimationState.stop();
        }
    }

    public void createSitAnimation(boolean condition) {
        if (!condition) return;

        if (this.isSitting()) this.sittingAnimationState.startIfStopped(this.tickCount);
        else this.sittingAnimationState.stop();
    }

    public String getCachedOwnerName() {
        return this.entityData.get(CACHED_OWNER_NAME);
    }

    public void setCachedOwnerName(String name) {
        if (name != null && !name.isEmpty()) this.entityData.set(CACHED_OWNER_NAME, name);
    }

    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(SLIDE_TICK, 0);
        builder.define(GLIDING, false);
        builder.define(GLIDE_TAKEOFF, 0);
        builder.define(VARIANT, 0);
        builder.define(STATE, 0);
        builder.define(XP, 0f);
        builder.define(STAGE, 0);
        builder.define(LEVEL, 0);
        builder.define(LEVEL_POINTS, 0);
        builder.define(PISTE_NODE, 0);
        builder.define(PISTE_UNLOCKED, "0");
        builder.define(PISTE_LOCKED, "");
        builder.define(PISTE_CHOICES, "");
        builder.define(NECKLACE_COLOR, 0);
        builder.define(SCALE, 1.0f);
        builder.define(VITAL_ENERGY, 0.0f);
        builder.define(VITAL_ENERGY_BONUS, 0.0f);
        builder.define(COMBAT_RUSH, false);
        builder.define(BASE_HEALTH, 0.0f);
        builder.define(BASE_DAMAGE, 0.0f);
        builder.define(BASE_SPEED, 0.0f);
        builder.define(DAMAGE_TO_CLIENT, 0.0f);
        builder.define(ATTACK_ANIMATION_ID, 0);
        builder.define(ATTACK_ANIMATION_TICK, 0);
        builder.define(ACCELERATION, 0.0f);
        builder.define(NAPPING, false);
        builder.define(PREPARE_NAP, false);
        builder.define(IS_IN_FIGHT, false);
        builder.define(SITTING, false);
        builder.define(IS_ATTACKING, false);
        builder.define(IS_COMBO, false);
        builder.define(IS_COMBO_PAUSED, false);
        builder.define(GET_COMBO_ATTACK, 0);
        builder.define(SADDLED, false);
        builder.define(PLATFORM_EQUIPPED, false);
        builder.define(IS_FEMALE, false);
        builder.define(IS_RUNNING, false);
        builder.define(IS_PASSIVE, false);
        builder.define(BODY_Z_ROT, 0.0f);
        builder.define(BODY_X_ROT, 0.0f);
        builder.define(BODY_Y_ROT, 0.0f);
        builder.define(BODY_Y_OFFSET, 0.0f);
        builder.define(IS_FALLING, false);
        builder.define(IS_FED, false);
        builder.define(ITEM_FOOD, ItemStack.EMPTY);
        builder.define(FOOD_COUNT, 0);
        builder.define(AUTO_PICKUP, true);
        builder.define(SHOW_TRIBE_FLAG, true);
        builder.define(FOLLOW_OWNER, true);
        builder.define(AUTO_HEAL, true);
        builder.define(SECONDARY_ATTACK, 0);
        builder.define(SECONDARY_COOLDOWN, 0);
        builder.define(SECONDARY_COOLDOWN_TOTAL, 0);
        builder.define(ULTIMATE, false);
        builder.define(QUESTS_ARE_UPDATED, false);
        builder.define(TAMING_PERCENTAGE, 0);
        builder.define(MATURATION_PERCENTAGE, 0f);
        builder.define(IS_SLEEPING, false);
        builder.define(RE_UPDATED_QUESTS, false);
        builder.define(IS_IN_RESURRECTION, false);
        builder.define(IS_BABY, false);
        builder.define(CAN_DROP_SOUL, true);
        builder.define(ACTUAL_SLEEPING_BAR, 0);
        builder.define(MAX_SLEEPING_BAR, 0);
        builder.define(RESURRECTION_MAX_TIMER, 0);
        builder.define(NAME, "");
        builder.define(SKIN_INDEX, 0);
        builder.define(SKINS_UNLOCKED, "");
        builder.define(COSMETIC_QUEST_KILLS, 0);
        builder.define(FIGHT_COOLDOWN, 0);
        builder.define(CACHED_OWNER_NAME, "");
        builder.define(PANIC_LEVEL, 0.0f);
        builder.define(PANIC_BUCK, 0);
        builder.define(TAMING_HITS, 0);
        builder.define(TAMING_FURY, false);
        builder.define(TAMING_MEAL, ItemStack.EMPTY);
    }

    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.sitReturnPos != null) tag.putLong("OWSitReturn", this.sitReturnPos.asLong());

        if (!this.getActiveEffects().isEmpty()) {
            ListTag effectsTag = new ListTag();
            for (MobEffectInstance effect : this.getActiveEffects()) {
                CompoundTag effectTag = (CompoundTag) effect.save();
                effectsTag.add(effectTag);
            }
            tag.put("ActiveEffects", effectsTag);
        }

        if (level() != null && level().getServer() != null) {
            HolderLookup.Provider provider = level().getServer().registryAccess();
            flushPlatform();
            tag.put("ItemStackHandler", itemStackHandler.serializeNBT(provider));
        }
        tag.putFloat("XP", this.getXp());
        tag.putInt("getXpStage", this.getXpStage());
        tag.putInt("Level", this.getLevel());
        tag.putInt("getNecklaceColor", this.getNecklaceColor());
        tag.putInt("LevelPoints", this.getLevelPoints());
        tag.putFloat("VitalEnergyBonus", this.getVitalEnergyBonus());
        tag.putInt("PisteNode", this.getPisteCurrentNode());
        tag.putString("PisteUnlocked", this.entityData.get(PISTE_UNLOCKED));
        tag.putString("PisteLocked", this.entityData.get(PISTE_LOCKED));
        tag.putString("PisteChoices", this.entityData.get(PISTE_CHOICES));
        tag.putFloat("Scale", this.getScale());
        tag.putBoolean("isPassive", this.isPassive());
        tag.putBoolean("autoPickup", this.isAutoPickup());
        tag.putBoolean("showTribeFlag", this.isShowTribeFlag());
        tag.putBoolean("followOwner", this.isFollowingOwner());
        tag.putBoolean("autoHeal", this.isAutoHeal());
        tag.putInt("secondaryAttack", this.entityData.get(SECONDARY_ATTACK));
        tag.putInt("secondaryCooldown", this.entityData.get(SECONDARY_COOLDOWN));
        tag.putInt("secondaryCooldownTotal", this.entityData.get(SECONDARY_COOLDOWN_TOTAL));
        tag.putBoolean("isFemale", this.isFemale());
        tag.putBoolean("isPreparingNapping", this.isPreparingNapping());
        tag.putBoolean("isFed", this.isFed());
        tag.putBoolean("isSitting", this.isSitting());
        tag.putBoolean("isSaddled", this.isSaddled());
        tag.putBoolean("isBaby", this.isBaby());
        tag.putFloat("getBaseHealth", this.getBaseHealth());
        tag.putFloat("getBaseDamage", this.getBaseDamage());
        tag.putFloat("getBaseSpeed", this.getBaseSpeed());
        tag.putFloat("getDamageToClient", this.getDamageToClient());
        tag.putInt("getFoodCount", this.getFoodCount());
        tag.putBoolean("questsAreUpdated", this.questsAreUpdated());
        tag.putInt("getTamingPercentage", this.getTamingPercentage());
        tag.putFloat("getMaturationPercentage", this.getMaturationPercentage());
        tag.putBoolean("isSleeping", this.isSleeping());
        tag.putInt("getActualSleepingBar", this.getActualSleepingBar());
        tag.putInt("getMaxSleepingBar", this.getMaxSleepingBar());
        tag.putBoolean("canReUpdatedDailyQuests", this.canReUpdatedDailyQuests());
        tag.putBoolean("isInResurrection", this.isInResurrection());
        tag.putBoolean("canDropSoul", this.canDropSoul());
        tag.putInt("getResurrectionMaxTimer", this.getResurrectionMaxTimer());
        tag.putString("getNickname", this.getNickname());

        tag.putFloat("actualMaturation", this.actualMaturation);

        ItemStack foodStack = this.entityData.get(ITEM_FOOD);
        if (!foodStack.isEmpty() && level() != null) {
            CompoundTag itemTag = (CompoundTag) foodStack.save(level().registryAccess());
            tag.put("ItemFood", itemTag);
        }

        if (choosenFood != null) {
            ItemStack choosenFoodStack = choosenFood.getDefaultInstance();
            if (!choosenFoodStack.isEmpty() && level() != null) {
                CompoundTag itemTag = (CompoundTag) choosenFoodStack.save(level().registryAccess());
                tag.put("choosenFood", itemTag);
            }
        }

        if (currentMode != null) {
            tag.putString("CurrentMode", currentMode.name());
        }

        tag.putFloat("maxHealthBeforeResurrection", this.maxHealthBeforeResurrection);
        tag.putInt("resurrectionTimer", this.resurrectionTimer);
        tag.putFloat("maxMaturation", this.maxMaturation);
        tag.putFloat("actualMaturation", this.actualMaturation);
        tag.putFloat("maxHealth", this.maxHealth);
        tag.putInt("delayBeforeBabyTask", this.delayBeforeBabyTask);
        tag.putInt("choosenQuest", this.choosenQuest);
        tag.putString("choosenQuestStr", this.choosenQuestStr != null ? this.choosenQuestStr : "");
        tag.putInt("babyQuestProgressTimer", this.babyQuestProgressTimer);
        tag.putBoolean("babyQuestIsInProgress", this.babyQuestIsInProgress);
        tag.putInt("ultimateCooldown", this.ultimateCooldown);


        tag.putInt("quest0Progression", this.quest0Progression);
        tag.putInt("quest1Progression", this.quest1Progression);
        tag.putInt("quest2Progression", this.quest2Progression);
        tag.putInt("quest3Progression", this.quest3Progression);
        tag.putInt("quest4Progression", this.quest4Progression);
        tag.putInt("quest5Progression", this.quest5Progression);
        tag.putInt("quest6Progression", this.quest6Progression);
        tag.putInt("quest7Progression", this.quest7Progression);
        tag.putInt("quest8Progression", this.quest8Progression);
        tag.putInt("quest9Progression", this.quest9Progression);
        tag.putInt("quest10Progression", this.quest10Progression);
        tag.putLong("lastQuestResetDay", this.lastQuestResetDay);
        tag.putInt("activeQuest0", this.activeQuest0);
        tag.putInt("activeQuest1", this.activeQuest1);
        tag.putInt("activeQuest2", this.activeQuest2);
        tag.putInt("questReward0", this.questReward0);
        tag.putInt("questReward1", this.questReward1);
        tag.putInt("questReward2", this.questReward2);
        tag.putBoolean("dailyRerollAvailable", this.dailyRerollAvailable);

        tag.putBoolean("quest0isLocked", this.quest0isLocked);
        tag.putBoolean("quest1isLocked", this.quest1isLocked);
        tag.putBoolean("quest2isLocked", this.quest2isLocked);
        tag.putBoolean("quest3isLocked", this.quest3isLocked);
        tag.putBoolean("quest4isLocked", this.quest4isLocked);
        tag.putBoolean("quest5isLocked", this.quest5isLocked);
        tag.putBoolean("quest6isLocked", this.quest6isLocked);
        tag.putBoolean("quest7isLocked", this.quest7isLocked);
        tag.putBoolean("quest8isLocked", this.quest8isLocked);
        tag.putBoolean("quest9isLocked", this.quest9isLocked);
        tag.putBoolean("quest10isLocked", this.quest10isLocked);
        tag.putInt("skinIndex", this.getSkinIndex());
        tag.putString("SkinsUnlocked", this.entityData.get(SKINS_UNLOCKED));
        tag.putInt("CosmeticQuestKills", this.entityData.get(COSMETIC_QUEST_KILLS));

        tag.putString("cachedOwnerName", this.getCachedOwnerName());
        this.aggressiveTaming.save(tag);

    }

    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);

        if (tag.contains("ActiveEffects")) {
            ListTag effectsTag = tag.getList("ActiveEffects", 10);
            for (int i = 0; i < effectsTag.size(); i++) {
                CompoundTag effectTag = effectsTag.getCompound(i);
                MobEffectInstance effect = MobEffectInstance.load(effectTag);
                if (effect != null) {
                    this.addEffect(effect);
                }
            }
        }

        if (tag.contains("ItemStackHandler") && level() != null && level().getServer() != null) {
            HolderLookup.Provider provider = level().getServer().registryAccess();
            itemStackHandler.deserializeNBT(provider, tag.getCompound("ItemStackHandler"));
            refreshPlatformFromInventory();
        }
        this.entityData.set(XP, tag.getFloat("XP"));
        this.entityData.set(STAGE, tag.getInt("getXpStage"));
        this.entityData.set(LEVEL, tag.getInt("Level"));
        this.entityData.set(NECKLACE_COLOR, tag.getInt("getNecklaceColor"));
        this.entityData.set(LEVEL_POINTS, tag.getInt("LevelPoints"));
        this.setVitalEnergyBonus(tag.getFloat("VitalEnergyBonus"));
        if (DEBUG_RESET_PISTE) {
            this.entityData.set(PISTE_NODE, 0);
            this.entityData.set(PISTE_UNLOCKED, "0");
            this.entityData.set(PISTE_LOCKED, "");
            this.entityData.set(PISTE_CHOICES, "");
        } else {
            this.entityData.set(PISTE_NODE, tag.getInt("PisteNode"));
            this.entityData.set(PISTE_UNLOCKED, tag.contains("PisteUnlocked") ? tag.getString("PisteUnlocked") : "0");
            this.entityData.set(PISTE_LOCKED, tag.getString("PisteLocked"));
            this.entityData.set(PISTE_CHOICES, tag.getString("PisteChoices"));
        }
        this.entityData.set(SCALE, tag.getFloat("Scale"));
        this.entityData.set(IS_PASSIVE, tag.getBoolean("isPassive"));
        this.entityData.set(AUTO_PICKUP, tag.contains("autoPickup") ? tag.getBoolean("autoPickup") : true);
        this.entityData.set(SHOW_TRIBE_FLAG, !tag.contains("showTribeFlag") || tag.getBoolean("showTribeFlag"));
        this.entityData.set(FOLLOW_OWNER, !tag.contains("followOwner") || tag.getBoolean("followOwner"));
        this.entityData.set(AUTO_HEAL, !tag.contains("autoHeal") || tag.getBoolean("autoHeal"));
        this.entityData.set(SECONDARY_ATTACK, tag.getInt("secondaryAttack"));
        int savedCooldownTotal = tag.getInt("secondaryCooldownTotal");
        this.entityData.set(SECONDARY_COOLDOWN_TOTAL, Math.max(0, savedCooldownTotal));
        this.entityData.set(SECONDARY_COOLDOWN,
                Math.min(tag.getInt("secondaryCooldown"), Math.max(savedCooldownTotal, getSecondaryCooldownDuration())));
        this.entityData.set(IS_FEMALE, tag.getBoolean("isFemale"));
        this.entityData.set(SADDLED, tag.getBoolean("isSaddled"));
        this.entityData.set(IS_FED, tag.getBoolean("isFed"));
        this.entityData.set(PREPARE_NAP, tag.getBoolean("isPreparingNapping"));
        this.entityData.set(SITTING, tag.getBoolean("isSitting"));
        this.entityData.set(IS_BABY, tag.getBoolean("isBaby"));
        this.entityData.set(BASE_HEALTH, tag.getFloat("getBaseHealth"));
        this.entityData.set(BASE_DAMAGE, tag.getFloat("getBaseDamage"));
        this.entityData.set(BASE_SPEED, tag.getFloat("getBaseSpeed"));
        this.entityData.set(DAMAGE_TO_CLIENT, tag.getFloat("getDamageToClient"));
        this.entityData.set(FOOD_COUNT, tag.getInt("getFoodCount"));
        this.entityData.set(QUESTS_ARE_UPDATED, tag.getBoolean("questsAreUpdated"));
        this.entityData.set(TAMING_PERCENTAGE, tag.getInt("getTamingPercentage"));
        this.entityData.set(MATURATION_PERCENTAGE, tag.getFloat("getMaturationPercentage"));
        this.entityData.set(IS_SLEEPING, tag.getBoolean("isSleeping"));
        this.entityData.set(MAX_SLEEPING_BAR, tag.getInt("getMaxSleepingBar"));
        this.setActualSleepingBarTo(tag.getInt("getActualSleepingBar"));
        this.entityData.set(RE_UPDATED_QUESTS, tag.getBoolean("canReUpdatedDailyQuests"));
        this.entityData.set(IS_IN_RESURRECTION, tag.getBoolean("isInResurrection"));
        this.entityData.set(CAN_DROP_SOUL, tag.getBoolean("canDropSoul"));
        this.entityData.set(RESURRECTION_MAX_TIMER, tag.getInt("getResurrectionMaxTimer"));
        this.entityData.set(NAME, tag.getString("getNickname"));

        if (tag.contains("ItemFood", Tag.TAG_COMPOUND)) {
            CompoundTag itemTag = tag.getCompound("ItemFood");
            Optional<ItemStack> optionalStack = ItemStack.parse(level().registryAccess(), itemTag);
            optionalStack.ifPresent(stack -> this.entityData.set(ITEM_FOOD, stack));
        }

        if (tag.contains("choosenFood", Tag.TAG_COMPOUND)) {
            CompoundTag itemTag = tag.getCompound("choosenFood");
            Optional<ItemStack> optionalStack = ItemStack.parse(level().registryAccess(), itemTag);
            optionalStack.ifPresent(stack -> choosenFood = stack.getItem());
        }

        if (tag.contains("CurrentMode")) {
            currentMode = Mode.valueOf(tag.getString("CurrentMode"));
        }

        this.actualMaturation = tag.getFloat("actualMaturation");

        this.maxHealthBeforeResurrection = tag.getFloat("maxHealthBeforeResurrection");
        this.resurrectionTimer = tag.getInt("resurrectionTimer");
        this.maxHealth = tag.getFloat("maxHealth");
        this.maxMaturation = tag.getFloat("maxMaturation");
        this.actualMaturation = tag.getFloat("actualMaturation");
        this.delayBeforeBabyTask = tag.getInt("delayBeforeBabyTask");
        this.choosenQuest = tag.getInt("choosenQuest");
        this.choosenQuestStr = tag.getString("choosenQuestStr");
        this.babyQuestProgressTimer = tag.getInt("babyQuestProgressTimer");
        this.babyQuestIsInProgress = tag.getBoolean("babyQuestIsInProgress");
        this.ultimateCooldown = tag.getInt("ultimateCooldown");

        this.quest0Progression = tag.getInt("quest0Progression");
        this.quest1Progression = tag.getInt("quest1Progression");
        this.quest2Progression = tag.getInt("quest2Progression");
        this.quest3Progression = tag.getInt("quest3Progression");
        this.quest4Progression = tag.getInt("quest4Progression");
        this.quest5Progression = tag.getInt("quest5Progression");
        this.quest6Progression = tag.getInt("quest6Progression");
        this.quest7Progression = tag.getInt("quest7Progression");
        this.quest8Progression = tag.getInt("quest8Progression");
        this.quest9Progression = tag.getInt("quest9Progression");
        this.quest10Progression = tag.getInt("quest10Progression");
        this.lastQuestResetDay = tag.contains("lastQuestResetDay") ? tag.getLong("lastQuestResetDay") : Long.MIN_VALUE;
        this.activeQuest0 = tag.contains("activeQuest0") ? tag.getInt("activeQuest0") : -1;
        this.activeQuest1 = tag.contains("activeQuest1") ? tag.getInt("activeQuest1") : -1;
        this.activeQuest2 = tag.contains("activeQuest2") ? tag.getInt("activeQuest2") : -1;
        this.questReward0 = tag.getInt("questReward0");
        this.questReward1 = tag.getInt("questReward1");
        this.questReward2 = tag.getInt("questReward2");
        this.dailyRerollAvailable = !tag.contains("dailyRerollAvailable") || tag.getBoolean("dailyRerollAvailable");

        this.quest0isLocked = tag.getBoolean("quest0isLocked");
        this.quest1isLocked = tag.getBoolean("quest1isLocked");
        this.quest2isLocked = tag.getBoolean("quest2isLocked");
        this.quest3isLocked = tag.getBoolean("quest3isLocked");
        this.quest4isLocked = tag.getBoolean("quest4isLocked");
        this.quest5isLocked = tag.getBoolean("quest5isLocked");
        this.quest6isLocked = tag.getBoolean("quest6isLocked");
        this.quest7isLocked = tag.getBoolean("quest7isLocked");
        this.quest8isLocked = tag.getBoolean("quest8isLocked");
        this.quest9isLocked = tag.getBoolean("quest9isLocked");
        this.quest10isLocked = tag.getBoolean("quest10isLocked");
        this.entityData.set(SKIN_INDEX, tag.getInt("skinIndex"));
        this.entityData.set(SKINS_UNLOCKED, tag.contains("SkinsUnlocked") ? tag.getString("SkinsUnlocked") : "");
        this.entityData.set(COSMETIC_QUEST_KILLS, tag.getInt("CosmeticQuestKills"));

        this.setCachedOwnerName(tag.getString("cachedOwnerName"));
        this.aggressiveTaming.load(tag);
        this.sitReturnPos = tag.contains("OWSitReturn") ? BlockPos.of(tag.getLong("OWSitReturn")) : null;

    }

    private boolean teamResolvedFromOwner = false;

    public void resolveTeamFromOwnerIfNeeded() {
        if (teamResolvedFromOwner) return;
        if (this.level().isClientSide) return;
        net.minecraft.server.MinecraftServer server = this.level().getServer();
        if (server == null) return;
        if (this.getOwnerUUID() == null) return;
        teamResolvedFromOwner = true;
        net.tiew.operationWild.team.OWTribeManager.refreshEntityTeam(server, this);
    }
}
