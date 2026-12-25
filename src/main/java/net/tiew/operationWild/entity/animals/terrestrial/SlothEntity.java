package net.tiew.operationWild.entity.animals.terrestrial;

import com.mojang.math.Axis;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.core.OWTags;
import net.tiew.operationWild.core.OWUtils;
import net.tiew.operationWild.effect.OWEffects;
import net.tiew.operationWild.entity.IOWCarriedCompanion;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants.Sloth;
import net.tiew.operationWild.entity.breakout.OWBreakLevel;
import net.tiew.operationWild.entity.config.IOWEntity;
import net.tiew.operationWild.entity.config.IOWTamable;
import net.tiew.operationWild.entity.config.OWEntityConfig;
import net.tiew.operationWild.entity.goals.NapGoal;
import net.tiew.operationWild.entity.goals.global.OWBreedGoal;
import net.tiew.operationWild.entity.goals.global.OWHurtByTargetGoal;
import net.tiew.operationWild.entity.goals.global.OWPanicGoal;
import net.tiew.operationWild.entity.goals.global.OWRandomLookAroundGoal;
import net.tiew.operationWild.entity.misc.SlothMossBallEntity;
import net.tiew.operationWild.entity.attacks.OWPistePassives;
import net.tiew.operationWild.entity.misc.SlothRewind;
import net.tiew.operationWild.entity.misc.SlothRewindDialEntity;
import net.tiew.operationWild.entity.taming.OWSedationImpact;
import net.tiew.operationWild.entity.variants.SlothVariant;
import net.tiew.operationWild.sound.OWSounds;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;

import java.util.List;
import java.util.UUID;
import net.tiew.operationWild.entity.skin.OWSkinFx;

public class SlothEntity extends OWEntity implements IOWEntity, IOWTamable, IOWCarriedCompanion {

    // ==================================================
    //              CONSTANTES PRINCIPALES
    // ==================================================

    public static final double TAMING_EXPERIENCE = 60.0;
    public static final int MAX_SOMNOLENCE = 110;
    public static final int SOMNOLENCE_LOSS_INTERVAL = 3;
    public static final int ENTITY_COLOR = 0x756657;
    public static final int DEFAULT_SKIN_INDEX = 0;

    public static final int CLIMB_TICKS = 18;
    public static final float CARRIED_SCALE = 0.62f;
    public static final float CROUCH_BLEND = 0.35f;

    private static final int SEDATION_WAKE_TICKS = 60;
    private static final int SOMNOLENCE_LOSS_INTERVAL_ASLEEP = 40;
    public static final int FOOD_WANTED_MIN = 4;
    public static final int FOOD_WANTED_MAX = 7;
    private static final float MAX_VITAL_ENERGY = 220f;

    private static final double CARRY_LEFT = 0.2;
    private static final double CARRY_DEPTH = -0.16;
    private static final double CARRY_UP = 0.18;
    private static final float CARRY_ROLL = 14f;
    private static final double CLIMB_ARC = 0.7;
    private static final double HOP_ARC = 0.45;
    private static final double HOP_DISTANCE = 1.2;
    private static final int CARRY_TOGGLE_COOLDOWN = 10;
    public static final int AMMO_SLOT = 2;
    private static final double HUNTER_RELEASE_RANGE = 24.0;
    private static final int NAP_COOLDOWN_AFTER_DISMOUNT = 200;
    private static final int CARRIER_RESTORE_TIMEOUT = 600;
    private static final double CARRIER_RESTORE_RANGE = 8.0;
    private static final int SIT_TRANSITION_TICKS = 30;
    private static final int IDLE_GESTURE_TICKS = 60;
    private static final int IDLE_GESTURE_MIN_DELAY = 500;
    private static final int IDLE_GESTURE_MAX_DELAY = 1100;
    private static final double HAND_UP = 0.18;
    private static final double HAND_LEFT = 0.38;
    private static final double HAND_FORWARD = 0.12;
    private static final double BACK_MOSS_UP = 0.05;
    private static final double BACK_MOSS_BEHIND = 0.42;

    private static final EntityDataAccessor<Integer> DATA_INITIAL_VARIANT = SynchedEntityData.defineId(SlothEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CLIMB_TIMER = SynchedEntityData.defineId(SlothEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CLIMB_MOUNTING = SynchedEntityData.defineId(SlothEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> MOSS_LOADED = SynchedEntityData.defineId(SlothEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> MOSS_THROW_TIMER = SynchedEntityData.defineId(SlothEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MOSS_RELOAD_TIMER = SynchedEntityData.defineId(SlothEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MOSS_REFUSE_TIMER = SynchedEntityData.defineId(SlothEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MOSS_COOLDOWN = SynchedEntityData.defineId(SlothEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MOSS_HITS = SynchedEntityData.defineId(SlothEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> REWIND_TIMER = SynchedEntityData.defineId(SlothEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> HAS_AMMO = SynchedEntityData.defineId(SlothEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<ItemStack> RELOAD_ITEM = SynchedEntityData.defineId(SlothEntity.class, EntityDataSerializers.ITEM_STACK);

    // ==================================================
    //             COMPTEURS ET ANIMATIONS
    // ==================================================

    public final AnimationState backIdleAnimationState = new AnimationState();
    public final AnimationState climbOnAnimationState = new AnimationState();
    public final AnimationState jumpOffAnimationState = new AnimationState();
    public final AnimationState mossThrowAnimationState = new AnimationState();
    public final AnimationState mossReloadAnimationState = new AnimationState();
    public final AnimationState mossRefuseAnimationState = new AnimationState();
    public final AnimationState rewindDrawAnimationState = new AnimationState();
    public final AnimationState rewindPushAnimationState = new AnimationState();
    public final AnimationState yawnAnimationState = new AnimationState();
    public final AnimationState napInState = new AnimationState();
    public final AnimationState napOutState = new AnimationState();

    private int idleGestureTicks = 0;
    private int idleGestureCooldown = IDLE_GESTURE_MIN_DELAY;

    // ==================================================
    //                VARIABLES PROPRES
    // ==================================================

    public float crouchAmount = 0f;
    public float crouchAmountO = 0f;

    public float gripBlend = 1f;
    public float gripLastAge = Float.NaN;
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

    private int lastClimbTimer = 0;
    private int lastThrowTimer = 0;
    private int lastReloadTimer = 0;
    private int lastRefuseTimer = 0;
    private int lastRewindTimer = 0;

    private int carryCooldown = 0;
    private int napCooldown = 0;
    private Vec3 climbStart = null;
    private Vec3 hopTarget = null;
    private float hopYaw = 0f;
    private int climbCarrierId = -1;
    private UUID pendingCarrier = null;
    private int pendingCarrierTicks = 0;
    private int rewindDialId = -1;

    public SlothEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
    }

    // ==================================================
    //            INTELLIGENCE ARTIFICIELLE
    // ==================================================

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, 18.0)
                .add(Attributes.MOVEMENT_SPEED, 0.11D)
                .add(Attributes.FOLLOW_RANGE, 16.0D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.2D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();

        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new OWPanicGoal(this, 1.8f, 1.0, 0) {
            @Override
            protected boolean shouldPanic() {
                return !SlothEntity.this.isTame() && SlothEntity.this.getLastHurtByMob() != null;
            }
        });
        this.goalSelector.addGoal(3, new SlothMeleeAttackGoal());
        this.goalSelector.addGoal(5, new NapGoal(this, 1.2f, 1400, true, true));
        this.goalSelector.addGoal(10, new OWBreedGoal(this, 1.0D));
        this.goalSelector.addGoal(10, new RandomStrollGoal(this, 0.6D) {
            @Override
            public boolean canUse() {
                return !SlothEntity.this.isCarried() && !SlothEntity.this.isClimbing() && super.canUse();
            }
        });
        this.goalSelector.addGoal(11, new OWRandomLookAroundGoal(this));

        this.targetSelector.addGoal(1, new OWHurtByTargetGoal(this) {
            @Override
            public boolean canUse() {
                return SlothEntity.this.isTame() && !SlothEntity.this.isCarried() && super.canUse();
            }
        });
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_INITIAL_VARIANT, -1);
        builder.define(CLIMB_TIMER, 0);
        builder.define(CLIMB_MOUNTING, true);
        builder.define(MOSS_LOADED, false);
        builder.define(MOSS_THROW_TIMER, 0);
        builder.define(MOSS_RELOAD_TIMER, 0);
        builder.define(MOSS_REFUSE_TIMER, 0);
        builder.define(MOSS_COOLDOWN, 0);
        builder.define(MOSS_HITS, 0);
        builder.define(REWIND_TIMER, 0);
        builder.define(RELOAD_ITEM, ItemStack.EMPTY);
        builder.define(HAS_AMMO, false);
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
        return 1.6f;
    }

    @Override
    public double napParticleHeight() { return 0.35; }

    @Override
    public double napParticleForward() { return 0.55; }

    @Override
    public double getTamingExperience() {
        return TAMING_EXPERIENCE;
    }

    @Override
    public boolean hasStandardHeadPose() {
        return !this.isClimbing() && !this.isCarried();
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
        return 1.6f;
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
        return OWEntityConfig.Archetypes.NORMAL;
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
    public ResourceLocation getTamingAdvancement() {
        return OWAdvancements.SLOTH_TAMED_ADVANCEMENT;
    }

    @Override
    public float getMaxVitalEnergy() {
        return MAX_VITAL_ENERGY * (1f + this.getLevel() / 100f);
    }

    @Override
    public float getVitalEnergyRecuperation() {
        return 0.2f * (1 + ((float) this.getLevel() / 50));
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
        return 0.12f;
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
        return OWEntityRegistry.SLOTH.get().create(serverLevel);
    }

    @Override
    public boolean isFood(ItemStack itemStack) {
        return itemStack.is(OWTags.Items.SLOTH_FOOD);
    }

    @Override
    public Item favoriteFoodTier2() {
        return Items.AZALEA_LEAVES;
    }

    @Override
    public Item favoriteFoodTier3() {
        return Items.FLOWERING_AZALEA_LEAVES;
    }

    @Override
    public float getScale() {
        return super.getScale() <= 0 ? 1f : super.getScale();
    }

    @Override
    protected int sitTransitionTicks() {
        return SIT_TRANSITION_TICKS;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        if (isNapping() || isSleeping()) return null;
        return OWSounds.SLOTH_AMBIENT.get();
    }

    @Override
    public int getAmbientSoundInterval() {
        return 400;
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource damageSource) {
        return OWSounds.SLOTH_HURT.get();
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return OWSounds.SLOTH_DEATH.get();
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.95f;
    }

    private long lastStepSoundMs = 0L;

    @Override
    public void playStepSound(BlockPos blockPos, BlockState blockState) {
    }

    private void playStepSoundFromAnimation(float pitchMod) {
        if (!this.level().isClientSide()) return;
        if (!this.onGround() || this.isInWater() || this.isPassenger()) return;
        if (this.getDeltaMovement().horizontalDistanceSqr() < 0.0001) return;

        long now = this.stepClockMs;
        if (now - lastStepSoundMs < 250L) return;
        lastStepSoundMs = now;

        BlockState blockState = this.getBlockStateOn();
        if (blockState.isAir()) return;

        SoundType soundtype = blockState.getSoundType(this.level(), this.blockPosition(), this);
        this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), soundtype.getStepSound(),
                this.getSoundSource(), soundtype.getVolume() * 0.08F, soundtype.getPitch() * pitchMod, false);
    }

    public void onLeftFootDown() {
        playStepSoundFromAnimation(0.9f);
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

        boolean finisher = this.getComboAttack() == 3;
        createCombo(finisher ? Sloth.FINISHER_TIME_MAX : Sloth.COMBO_TIME_MAX,
                finisher ? Sloth.FINISHER_TIME_TO_HIT : Sloth.COMBO_TIME_TO_HIT,
                finisher ? SoundEvents.PLAYER_ATTACK_KNOCKBACK : SoundEvents.PLAYER_ATTACK_WEAK,
                Sloth.COMBO_WIDTH, Sloth.COMBO_HEIGHT, Sloth.COMBO_REACH, finisher,
                finisher ? Sloth.FINISHER_KNOCKBACK : Sloth.COMBO_KNOCKBACK);
        if (isPauseCombo() && getComboAttack() == 3) {
            resetCombo(0);
            actualAttackNumber = 0;
        }

        if (carryCooldown > 0) carryCooldown--;
        if (napCooldown > 0) napCooldown--;

        setTamingPercentage(this.foodGiven, this.foodWanted);

        if (this.level().isClientSide()) {
            setupAnimationState();
            tickClientEffects();
        }
        if (this.isInResurrection()) this.setSleeping(true);

        // ------------ FONCTIONNEMENT PROPRE ------------

        if (!this.level().isClientSide()) {
            tickTimers();
            handleCarrierClimb();
            handleCarrierRestore();
            handleMossThrow();
            handleMossReload();
            boolean stocked = isMossAmmo(this.getInventory().getStackInSlot(AMMO_SLOT));
            this.entityData.set(HAS_AMMO, stocked);
            if (!stocked && isMossLoaded() && getMossThrowTimer() <= 0) this.entityData.set(MOSS_LOADED, false);
            handleRewind();
            if (this.isTame()) SlothRewind.record(this);

            if (isCarried() && (!this.isTame() || this.isInResurrection())) dismountFromCarrier();
        }
    }

    private void tickTimers() {
        if (getMossRefuseTimer() > 0) this.entityData.set(MOSS_REFUSE_TIMER, getMossRefuseTimer() - 1);
        if (getMossCooldown() > 0) this.entityData.set(MOSS_COOLDOWN, getMossCooldown() - 1);
    }

    private void tickClientEffects() {
        int throwTimer = getMossThrowTimer();
        if (throwTimer > 0 && isCarried() && Sloth.MOSS_THROW_TICKS - throwTimer == Sloth.MOSS_GRAB_TICK) {
            Vec3 back = backMossPosition(1f);
            BlockParticleOption moss = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MOSS_BLOCK.defaultBlockState());
            for (int i = 0; i < 8; i++) {
                this.level().addParticle(OWSkinFx.tint(this, moss), back.x, back.y, back.z,
                        (this.random.nextDouble() - 0.5) * 0.15, this.random.nextDouble() * 0.12, (this.random.nextDouble() - 0.5) * 0.15);
            }
        }
        int reload = getMossReloadTimer();
        if (reload > 0 && reload == Sloth.MOSS_RELOAD_TICKS / 3 && isCarried()) {
            Vec3 back = backMossPosition(1f);
            for (int i = 0; i < 6; i++) {
                this.level().addParticle(ParticleTypes.HAPPY_VILLAGER, back.x + (this.random.nextDouble() - 0.5) * 0.4,
                        back.y + this.random.nextDouble() * 0.3, back.z + (this.random.nextDouble() - 0.5) * 0.4, 0, 0.02, 0);
            }
        }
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
    protected boolean pausesEnergyRecovery() {
        return getMossThrowTimer() > 0 || isRewinding();
    }

    @Override
    protected double followOwnerSpeedFactor() {
        return 13;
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
        if (carryCooldown > 0 || isClimbing()) return InteractionResult.PASS;
        if (!this.hasTribePermission(player, net.tiew.operationWild.team.OWTribePermission.CONTROL)) return InteractionResult.PASS;
        if (!player.getPassengers().isEmpty()) return InteractionResult.PASS;

        if (isNapping() || isSleeping()) {
            setNap(false);
            setSleeping(false);
        }

        return beginClimb(player) ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    private boolean beginClimb(Player carrier) {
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
                OWSounds.SLOTH_CLIMB.get(), SoundSource.NEUTRAL, 0.8f, (float) OWUtils.generateRandomInterval(0.9, 1.05));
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

        this.entityData.set(CLIMB_TIMER, --remaining);
        float progress = 1f - remaining / (float) CLIMB_TICKS;
        Vec3 from = climbStart == null ? this.position() : climbStart;
        Vec3 to = mounting
                ? carryPose(carrier, carrier.isCrouching() ? 1f : 0f, 1f).position()
                : (hopTarget == null ? this.position() : hopTarget);

        double eased = progress * progress * (3 - 2 * progress);
        double arc = (mounting ? CLIMB_ARC : HOP_ARC) * 4.0 * progress * (1 - progress);
        this.setPos(from.lerp(to, eased).add(0, arc, 0));

        if (mounting) {
            double dx = carrier.getX() - this.getX(), dz = carrier.getZ() - this.getZ();
            float toward = dx * dx + dz * dz > 1.0e-4 ? (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90f : this.getYRot();
            float settle = Mth.clamp((progress - 0.45f) / 0.55f, 0f, 1f);
            this.setYRot(Mth.rotLerp(settle, toward, carrier.yBodyRot));
            if (remaining % 6 == 0) {
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                        OWSounds.SLOTH_CLIMB.get(), SoundSource.NEUTRAL, 0.5f, (float) OWUtils.generateRandomInterval(1.0, 1.2));
            }
        } else {
            this.setYRot(hopYaw + 180f * (float) eased);
        }
        this.yBodyRot = this.getYRot();
        this.setYHeadRot(this.getYRot());

        if (remaining > 0) return;

        abortClimb();
        if (!mounting) {
            this.setDeltaMovement(0, -0.1, 0);
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                    OWSounds.SLOTH_HOP.get(), SoundSource.NEUTRAL, 0.9f, 0.85f);
            return;
        }
        if (!carrier.getPassengers().isEmpty()) return;
        if (!this.startRiding(carrier, true)) return;

        syncPassengersToCarrier(carrier);
        shakeOffHunters();
        this.level().playSound(null, carrier.getX(), carrier.getY(), carrier.getZ(),
                SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.NEUTRAL, 0.8f, (float) OWUtils.generateRandomInterval(0.8, 0.95));
        this.level().playSound(null, carrier.getX(), carrier.getY(), carrier.getZ(),
                OWSounds.SLOTH_AMBIENT.get(), SoundSource.NEUTRAL, 0.6f, 1.05f);
    }

    private void abortClimb() {
        this.entityData.set(CLIMB_TIMER, 0);
        this.noPhysics = false;
        this.climbStart = null;
        this.hopTarget = null;
        this.climbCarrierId = -1;
    }

    public float climbPitchDegrees(float partialTicks) {
        int timer = this.entityData.get(CLIMB_TIMER);
        if (timer <= 0) return 0f;
        float progress = Mth.clamp(1f - (timer - partialTicks) / CLIMB_TICKS, 0f, 1f);
        if (this.entityData.get(CLIMB_MOUNTING)) {
            float t = Mth.clamp((progress - 0.3f) / 0.7f, 0f, 1f);
            return -90f * t * t * (3f - 2f * t);
        }
        float t = Mth.clamp(progress / 0.6f, 0f, 1f);
        return -90f * (1f - t * t * (3f - 2f * t));
    }

    public float climbScaleBlend(float partialTicks) {
        int timer = this.entityData.get(CLIMB_TIMER);
        if (timer <= 0) return isCarried() ? 1f : 0f;
        float progress = Mth.clamp(1f - (timer - partialTicks) / CLIMB_TICKS, 0f, 1f);
        float eased = progress * progress * (3f - 2f * progress);
        return this.entityData.get(CLIMB_MOUNTING) ? eased : 1f - eased;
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
        if (this.startRiding(carrier, true)) {
            syncPassengersToCarrier(carrier);
            shakeOffHunters();
        }
    }

    @Override
    public void dismountFromCarrier() {
        Player carrier = getCarrier();
        cancelMossThrow();
        cancelRewind();
        Vec3 start = carrier == null ? this.position() : carryPose(carrier, this.crouchAmount, 1f).position();
        this.stopRiding();
        carryCooldown = CARRY_TOGGLE_COOLDOWN + CLIMB_TICKS;
        napCooldown = NAP_COOLDOWN_AFTER_DISMOUNT;

        if (carrier == null) return;
        syncPassengersToCarrier(carrier);

        float yaw = carrier.yBodyRot * Mth.DEG_TO_RAD;
        Vec3 behind = new Vec3(carrier.getX() + Mth.sin(yaw) * HOP_DISTANCE, carrier.getY(), carrier.getZ() - Mth.cos(yaw) * HOP_DISTANCE);
        boolean free = this.level().noCollision(this, this.getDimensions(this.getPose()).makeBoundingBox(behind));
        this.hopTarget = free ? behind : carrier.position();
        this.hopYaw = carrier.yBodyRot;
        this.climbStart = start;
        this.climbCarrierId = carrier.getId();
        this.setPos(start);
        this.setDeltaMovement(Vec3.ZERO);
        this.noPhysics = true;
        this.entityData.set(CLIMB_MOUNTING, false);
        this.entityData.set(CLIMB_TIMER, CLIMB_TICKS);

        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                OWSounds.SLOTH_CLIMB.get(), SoundSource.NEUTRAL, 0.8f, 0.95f);
    }

    private static void syncPassengersToCarrier(Player carrier) {
        if (carrier instanceof ServerPlayer serverPlayer) {
            serverPlayer.connection.send(new ClientboundSetPassengersPacket(serverPlayer));
        }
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
        return napCooldown <= 0 && !isClimbing() && !isCarried();
    }

    public static ChameleonEntity.PerchPose carryPose(Player carrier, float crouch, float partialTicks) {
        ChameleonEntity.PerchPose back = ChameleonEntity.perchPose(carrier, 0f, crouch, partialTicks);
        float scale = carrier.getScale();
        Vec3 position = back.transform(CARRY_LEFT * scale, CARRY_DEPTH * scale, CARRY_UP * scale);
        Quaternionf rotation = new Quaternionf(back.rotation()).mul(Axis.YP.rotationDegrees(CARRY_ROLL));
        return new ChameleonEntity.PerchPose(position, rotation, back.yaw());
    }

    public ChameleonEntity.PerchPose currentCarryPose(Player carrier, float partialTicks) {
        return carryPose(carrier, Mth.lerp(partialTicks, crouchAmountO, crouchAmount), partialTicks);
    }

    public Vec3 handPosition(float partialTicks) {
        Player carrier = getCarrier();
        if (carrier == null) return this.getPosition(partialTicks).add(0, this.getBbHeight() * 0.7, 0);
        float yaw = ChameleonEntity.renderedBodyYaw(carrier, partialTicks) * Mth.DEG_TO_RAD;
        Vec3 forward = new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw));
        Vec3 left = new Vec3(Mth.cos(yaw), 0, Mth.sin(yaw));
        double scale = carrier.getScale();
        return carrier.getPosition(partialTicks)
                .add(0, (carrier.getBbHeight() + HAND_UP) * scale, 0)
                .add(left.scale(HAND_LEFT * scale))
                .add(forward.scale(HAND_FORWARD * scale));
    }

    public Vec3 backMossPosition(float partialTicks) {
        Player carrier = getCarrier();
        if (carrier == null) return this.getPosition(partialTicks).add(0, this.getBbHeight(), 0);
        return currentCarryPose(carrier, partialTicks).transform(0, BACK_MOSS_BEHIND * CARRIED_SCALE, BACK_MOSS_UP);
    }

    @Override
    public void rideTick() {
        super.rideTick();

        Player carrier = getCarrier();
        if (carrier == null) return;

        this.getNavigation().stop();

        this.crouchAmountO = this.crouchAmount;
        this.crouchAmount += ((carrier.isCrouching() ? 1f : 0f) - this.crouchAmount) * CROUCH_BLEND;

        ChameleonEntity.PerchPose pose = carryPose(carrier, this.crouchAmount, 1f);
        this.setPos(pose.position());
        float yaw = pose.yaw();
        this.setYRot(yaw);
        this.yBodyRot = yaw;
        this.setYHeadRot(yaw);
        this.fallDistance = 0f;
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target != null && (isCarried() || isClimbing() || isNapping() || isSedatedFleeing())) return;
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
        return !isCarried() && super.isPushable();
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

    private void shakeOffHunters() {
        for (Mob hunter : this.level().getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(HUNTER_RELEASE_RANGE))) {
            if (hunter.getTarget() == this) hunter.setTarget(null);
        }
    }

    @Override
    public void die(DamageSource damageSource) {
        cancelMossThrow();
        cancelRewind();
        if (isCarried()) this.stopRiding();
        super.die(damageSource);
    }

    @Override
    public int arenaTerrainMask() {
        return net.tiew.operationWild.core.OWArena.Terrain.TERRESTRIAL.bit();
    }

    public boolean isAlly(@Nullable Entity target) {
        if (target == null || target == this) return true;
        if (target.getRootVehicle() == this.getRootVehicle()) return true;
        if (this.isAlliedTo(target)) return true;
        UUID owner = this.getOwnerUUID();
        if (owner == null) return false;
        if (target instanceof Player player && owner.equals(player.getUUID())) return true;
        if (target instanceof TamableAnimal tamable && owner.equals(tamable.getOwnerUUID())) return true;
        Player ownerPlayer = this.level().getPlayerByUUID(owner);
        return ownerPlayer != null && target.isAlliedTo(ownerPlayer);
    }

    public static boolean isBoss(Entity entity) {
        return entity instanceof net.tiew.operationWild.entity.bosses.OWBossEntity
                || entity.getType().is(net.neoforged.neoforge.common.Tags.EntityTypes.BOSSES);
    }

    public boolean canThrowMoss() {
        return isCarried() && getMossThrowTimer() <= 0 && getMossCooldown() <= 0 && getMossRefuseTimer() <= 0
                && getMossReloadTimer() <= 0 && isMossLoaded() && !isRewinding();
    }

    public boolean hasMossAmmo() {
        if (isMossLoaded() || getMossReloadTimer() > 0) return true;
        return this.level().isClientSide() ? this.entityData.get(HAS_AMMO) : isMossAmmo(this.getInventory().getStackInSlot(AMMO_SLOT));
    }

    @Override
    public int[] autoPickupSlots() {
        return new int[]{1, AMMO_SLOT};
    }

    public static boolean isMossAmmo(ItemStack stack) {
        return !stack.isEmpty() && stack.is(OWTags.Items.SLOTH_MOSS_AMMO);
    }

    public void useMossBall() {
        if (this.level().isClientSide()) return;

        Player carrier = getCarrier();
        if (carrier == null || carrier.getVehicle() != null) return;
        if (getMossThrowTimer() > 0 || getMossCooldown() > 0 || getMossRefuseTimer() > 0 || isRewinding() || SlothRewind.isReplaying(carrier)) return;
        if (getMossReloadTimer() > 0) return;

        if (!isMossLoaded()) {
            refuseMoss();
            return;
        }

        float cost = Sloth.MOSS_ENERGY;
        if (getVitalEnergy() > getVitalEnergyCapacity() - cost) {
            canShowVitalEnergyLack = true;
            return;
        }
        setVitalEnergy(getVitalEnergy() + cost);
        this.entityData.set(MOSS_THROW_TIMER, Sloth.MOSS_THROW_TICKS);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                OWSounds.SLOTH_CLIMB.get(), SoundSource.NEUTRAL, 0.45f, 1.3f);
    }

    private void refuseMoss() {
        this.entityData.set(MOSS_REFUSE_TIMER, Sloth.MOSS_REFUSE_TICKS);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), OWSounds.SLOTH_REFUSE.get(), SoundSource.NEUTRAL, 0.8f,
                (float) OWUtils.generateRandomInterval(0.95, 1.1));
    }

    private void handleMossThrow() {
        int timer = getMossThrowTimer();
        if (timer <= 0) return;

        Player carrier = getCarrier();
        if (carrier == null) {
            cancelMossThrow();
            return;
        }

        this.entityData.set(MOSS_THROW_TIMER, --timer);
        int elapsed = Sloth.MOSS_THROW_TICKS - timer;

        if (elapsed == Sloth.MOSS_GRAB_TICK) {
            this.entityData.set(MOSS_LOADED, false);
            Vec3 back = backMossPosition(1f);
            this.level().playSound(null, back.x, back.y, back.z, OWSounds.SLOTH_MOSS_GRAB.get(), SoundSource.NEUTRAL, 0.9f,
                    (float) OWUtils.generateRandomInterval(0.95, 1.15));
        }

        if (elapsed == Sloth.MOSS_RELEASE_TICK && this.level() instanceof ServerLevel level) {
            Vec3 hand = handPosition(1f);
            Vec3 target = aimPoint(carrier);
            SlothMossBallEntity.launch(level, this, carrier, hand, target);
            ItemStack ammo = this.getInventory().getStackInSlot(AMMO_SLOT);
            if (isMossAmmo(ammo)) ammo.shrink(1);
            this.level().playSound(null, hand.x, hand.y, hand.z, OWSounds.SLOTH_MOSS_THROW.get(), SoundSource.NEUTRAL, 0.8f,
                    (float) OWUtils.generateRandomInterval(0.9, 1.05));
        }

        if (timer <= 0) this.entityData.set(MOSS_COOLDOWN, Sloth.MOSS_COOLDOWN_TICKS);
    }

    public Vec3 aimPoint(Player carrier) {
        Vec3 eye = carrier.getEyePosition();
        Vec3 look = carrier.getViewVector(1f);
        Vec3 far = eye.add(look.scale(Sloth.MOSS_AIM_RANGE));
        HitResult block = this.level().clip(new ClipContext(eye, far, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, carrier));
        Vec3 end = block.getType() == HitResult.Type.MISS ? far : block.getLocation();
        AABB sweep = carrier.getBoundingBox().expandTowards(end.subtract(eye)).inflate(1.0);
        EntityHitResult entity = net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(this.level(), carrier, eye, end, sweep,
                e -> e instanceof LivingEntity && e.isAlive() && !e.isSpectator() && !isAlly(e));
        if (entity != null) {
            Entity hit = entity.getEntity();
            Vec3 aim = hit.position().add(0, hit.getBbHeight() * 0.45, 0);
            Vec3 velocity = new Vec3(hit.getX() - hit.xo, 0, hit.getZ() - hit.zo);
            if (velocity.lengthSqr() > 0.64) velocity = velocity.normalize().scale(0.8);
            Vec3 from = handPosition(1f);
            for (int i = 0; i < 2; i++) {
                double flat = Math.sqrt((aim.x - from.x) * (aim.x - from.x) + (aim.z - from.z) * (aim.z - from.z));
                int ticks = Mth.clamp((int) Math.round(6 + flat * 0.9), Sloth.MOSS_FLIGHT_MIN_TICKS, Sloth.MOSS_FLIGHT_MAX_TICKS);
                aim = hit.position().add(0, hit.getBbHeight() * 0.45, 0).add(velocity.scale(ticks));
            }
            return aim;
        }
        if (block.getType() == HitResult.Type.MISS) {
            HitResult ground = this.level().clip(new ClipContext(far, far.add(0, -Sloth.MOSS_AIM_RANGE, 0),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, carrier));
            if (ground.getType() != HitResult.Type.MISS) return ground.getLocation();
        }
        return end;
    }

    private void cancelMossThrow() {
        if (getMossThrowTimer() > 0 && Sloth.MOSS_THROW_TICKS - getMossThrowTimer() < Sloth.MOSS_GRAB_TICK) {
            setVitalEnergy(Math.max(0f, getVitalEnergy() - Sloth.MOSS_ENERGY));
        } else if (getMossThrowTimer() > 0 && Sloth.MOSS_THROW_TICKS - getMossThrowTimer() < Sloth.MOSS_RELEASE_TICK) {
            this.entityData.set(MOSS_LOADED, true);
        }
        this.entityData.set(MOSS_THROW_TIMER, 0);
        this.entityData.set(MOSS_RELOAD_TIMER, 0);
        this.entityData.set(RELOAD_ITEM, ItemStack.EMPTY);
    }

    private void handleMossReload() {
        int reload = getMossReloadTimer();
        boolean ready = getMossThrowTimer() <= 0 && !isRewinding() && !isKnockedOut() && !isSleeping() && !isNapping() && !isClimbing();
        if (reload > 0) {
            if (!ready) {
                this.entityData.set(MOSS_RELOAD_TIMER, 0);
                this.entityData.set(RELOAD_ITEM, ItemStack.EMPTY);
                return;
            }
            this.entityData.set(MOSS_RELOAD_TIMER, --reload);
            if (reload % Sloth.MOSS_RELOAD_SOUND_INTERVAL == 0 && reload > 0) {
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(), OWSounds.SLOTH_EAT.get(), SoundSource.NEUTRAL, 0.55f,
                        (float) OWUtils.generateRandomInterval(0.9, 1.1));
            }
            if (reload == Sloth.MOSS_RELOAD_TICKS / 3) {
                Vec3 back = backMossPosition(1f);
                this.level().playSound(null, back.x, back.y, back.z, OWSounds.SLOTH_MOSS_RELOAD.get(), SoundSource.NEUTRAL, 0.9f, 1.0f);
            }
            if (reload > 0) return;
            ItemStack ammo = this.getInventory().getStackInSlot(AMMO_SLOT);
            if (isMossAmmo(ammo)) this.entityData.set(MOSS_LOADED, true);
            this.entityData.set(RELOAD_ITEM, ItemStack.EMPTY);
            return;
        }
        if (!ready || isMossLoaded()) return;
        ItemStack ammo = this.getInventory().getStackInSlot(AMMO_SLOT);
        if (!isMossAmmo(ammo)) return;
        this.entityData.set(RELOAD_ITEM, ammo.copyWithCount(1));
        this.entityData.set(MOSS_RELOAD_TIMER, Sloth.MOSS_RELOAD_TICKS);
    }

    public void onMossBallHit(int victims) {
        if (victims <= 0 || this.level().isClientSide()) return;
        int hits = Math.min(Sloth.REWIND_HITS_REQUIRED, getMossHits() + 1);
        this.entityData.set(MOSS_HITS, hits);
        Player carrier = getCarrier();
        if (carrier != null) {
            this.level().playSound(null, carrier.getX(), carrier.getY(), carrier.getZ(), SoundEvents.EXPERIENCE_ORB_PICKUP,
                    SoundSource.NEUTRAL, 0.35f, 0.7f + hits * 0.12f);
        }
    }

    public boolean activateRewind() {
        if (this.level().isClientSide() || !(this.level() instanceof ServerLevel level)) return false;
        Player carrier = getCarrier();
        if (carrier == null || carrier.getVehicle() != null) return false;
        if (getMossHits() < Sloth.REWIND_HITS_REQUIRED || isRewinding()) return false;

        if (OWPistePassives.has(this, OWPistePassives.SELF_REWIND)) {
            if (!SlothRewind.startSelf(carrier, this)) return false;
            cancelMossThrow();
            this.entityData.set(MOSS_HITS, 0);
            this.entityData.set(REWIND_TIMER, Sloth.REWIND_STRIKE_TICKS);
            return true;
        }

        cancelMossThrow();
        this.entityData.set(MOSS_HITS, 0);
        this.entityData.set(REWIND_TIMER, Sloth.REWIND_DRAW_TICKS + Sloth.REWIND_STRIKE_TICKS);
        SlothRewindDialEntity dial = SlothRewindDialEntity.spawn(level, this, carrier);
        rewindDialId = dial.getId();
        this.level().playSound(null, carrier.getX(), carrier.getY(), carrier.getZ(), OWSounds.SLOTH_REWIND_DRAW.get(),
                SoundSource.NEUTRAL, 1.0f, 0.9f);
        return true;
    }

    public boolean canRewindCarrierDeath() {
        return !this.level().isClientSide() && this.isTame() && isCarried() && getCarrier() != null
                && OWPistePassives.has(this, OWPistePassives.SELF_REWIND)
                && getMossHits() >= Sloth.REWIND_HITS_REQUIRED && !isRewinding();
    }

    public void consumeDeathRewind() {
        cancelMossThrow();
        this.entityData.set(MOSS_HITS, 0);
        this.entityData.set(REWIND_TIMER, Sloth.REWIND_STRIKE_TICKS);
    }

    private void handleRewind() {
        int timer = getRewindTimer();
        if (timer <= 0) return;
        if (getCarrier() == null) {
            cancelRewind();
            return;
        }
        this.entityData.set(REWIND_TIMER, --timer);
        if (timer == Sloth.REWIND_STRIKE_TICKS && this.level().getEntity(rewindDialId) instanceof SlothRewindDialEntity dial) {
            dial.strike();
        }
        if (timer <= 0) rewindDialId = -1;
    }

    private void cancelRewind() {
        if (getRewindTimer() > 0 && getRewindTimer() > Sloth.REWIND_STRIKE_TICKS
                && this.level().getEntity(rewindDialId) instanceof SlothRewindDialEntity dial) {
            dial.fade();
        }
        this.entityData.set(REWIND_TIMER, 0);
        rewindDialId = -1;
    }

    // ==================================================
    //                    ANIMATIONS
    // ==================================================

    private void setupAnimationState() {
        boolean carried = isCarried();
        boolean resting = isNapping() || isSleeping();

        if (carried) this.backIdleAnimationState.startIfStopped(this.tickCount);
        else this.backIdleAnimationState.stop();

        int climbTimer = this.entityData.get(CLIMB_TIMER);
        if (climbTimer > lastClimbTimer) {
            if (isClimbMounting()) this.climbOnAnimationState.start(this.tickCount);
            else this.jumpOffAnimationState.start(this.tickCount);
        }
        if (climbTimer <= 0) {
            this.climbOnAnimationState.stop();
            this.jumpOffAnimationState.stop();
        }
        lastClimbTimer = climbTimer;

        lastThrowTimer = restartOnRise(this.mossThrowAnimationState, getMossThrowTimer(), lastThrowTimer);
        lastReloadTimer = restartOnRise(this.mossReloadAnimationState, getMossReloadTimer(), lastReloadTimer);
        lastRefuseTimer = restartOnRise(this.mossRefuseAnimationState, getMossRefuseTimer(), lastRefuseTimer);

        int rewind = getRewindTimer();
        if (rewind > lastRewindTimer) {
            if (rewind <= Sloth.REWIND_STRIKE_TICKS) {
                this.rewindDrawAnimationState.stop();
                this.rewindPushAnimationState.start(this.tickCount);
            } else {
                this.rewindPushAnimationState.stop();
                this.rewindDrawAnimationState.start(this.tickCount);
            }
        }
        if (rewind == Sloth.REWIND_STRIKE_TICKS && lastRewindTimer > Sloth.REWIND_STRIKE_TICKS) {
            this.rewindDrawAnimationState.stop();
            this.rewindPushAnimationState.start(this.tickCount);
        }
        if (rewind <= 0) {
            this.rewindDrawAnimationState.stop();
            this.rewindPushAnimationState.stop();
        }
        lastRewindTimer = rewind;

        createIdleAnimation(true);
        createSitAnimation(!carried);

        boolean napPose = isNapping() || (isSleeping() && !hasSedationAnimations());
        createTransitionAnimation("slothNapIn", napInState, napPose, 40);
        createTransitionAnimation("slothNapOut", napOutState, !napPose, 40);
        if (resting && carried) {
            this.napInState.stop();
            this.napOutState.stop();
        }

        handleIdleGestures();
        setupComboAnimations();
    }

    private int restartOnRise(AnimationState state, int timer, int lastTimer) {
        if (timer > lastTimer) state.start(this.tickCount);
        else if (timer <= 0) state.stop();
        return timer;
    }

    private void handleIdleGestures() {
        if (idleGestureTicks > 0 && --idleGestureTicks <= 0) this.yawnAnimationState.stop();
        if (!canPlayIdleGesture()) {
            if (idleGestureTicks > 0) {
                idleGestureTicks = 0;
                this.yawnAnimationState.stop();
            }
            return;
        }
        if (idleGestureTicks > 0 || --idleGestureCooldown > 0) return;

        idleGestureCooldown = IDLE_GESTURE_MIN_DELAY + this.random.nextInt(IDLE_GESTURE_MAX_DELAY - IDLE_GESTURE_MIN_DELAY);
        this.yawnAnimationState.start(this.tickCount);
        idleGestureTicks = IDLE_GESTURE_TICKS;
    }

    public boolean canPlayIdleGesture() {
        return this.getTarget() == null && !this.isNapping() && !this.isSleeping() && !this.isMoving()
                && !this.isInWater() && !this.isCombo() && !isKnockedOut() && !isClimbing()
                && getMossThrowTimer() <= 0 && getMossReloadTimer() <= 0 && !isRewinding();
    }

    private void setupComboAnimations() {
        setupComboAnimation(1, attack1Combo, attack1ComboTimer, (int) (24 / comboSpeedMultiplier));
        setupComboAnimation(2, attack2Combo, attack2ComboTimer, (int) (22 / comboSpeedMultiplier));
        setupComboAnimation(3, attack3Combo, attack3ComboTimer, (int) (21 / comboSpeedMultiplier));
    }

    private void setupComboAnimation(int comboNumber, AnimationState animationState, int timer, int maxTimer) {
        timer = tickComboAnimation(comboNumber, animationState, timer, maxTimer, this.isCombo(comboNumber));

        switch (comboNumber) {
            case 1: attack1ComboTimer = timer; break;
            case 2: attack2ComboTimer = timer; break;
            case 3: attack3ComboTimer = timer; break;
        }
    }

    public boolean isMossInHand() {
        int timer = getMossThrowTimer();
        if (timer <= 0) return false;
        int elapsed = Sloth.MOSS_THROW_TICKS - timer;
        return elapsed >= Sloth.MOSS_GRAB_TICK && elapsed < Sloth.MOSS_RELEASE_TICK;
    }

    public float reloadProgress(float partialTicks) {
        int reload = getMossReloadTimer();
        if (reload <= 0) return 0f;
        return Mth.clamp(1f - (reload - partialTicks) / Sloth.MOSS_RELOAD_TICKS, 0f, 1f);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor levelAccessor, DifficultyInstance difficultyInstance, MobSpawnType mobSpawnType, @Nullable SpawnGroupData spawnGroupData) {
        if (mobSpawnType != MobSpawnType.BREEDING) {
            this.setRandomAttributes(this, this.getAttributeBaseValue(Attributes.MAX_HEALTH), this.getAttributeBaseValue(Attributes.ATTACK_DAMAGE), this.getAttributeBaseValue(Attributes.MOVEMENT_SPEED));
            this.setBaseHealth((float) this.getAttributeBaseValue(Attributes.MAX_HEALTH) * 1.3f);
            this.setBaseDamage((float) this.getAttributeBaseValue(Attributes.ATTACK_DAMAGE));
            this.setBaseSpeed((float) this.getAttributeBaseValue(Attributes.MOVEMENT_SPEED));

            SlothVariant variant = this.random.nextInt(3) == 0 ? SlothVariant.GREY : SlothVariant.DEFAULT;
            this.setVariant(variant);
            this.setInitialVariant(variant);
        }
        this.foodWanted = FOOD_WANTED_MIN + this.random.nextInt(FOOD_WANTED_MAX - FOOD_WANTED_MIN + 1);
        return super.finalizeSpawn(levelAccessor, difficultyInstance, mobSpawnType, spawnGroupData);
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
        if (entity instanceof SlothEntity sloth) {
            sloth.setVariant(SlothVariant.byId(variant));
            sloth.setInitialVariant(SlothVariant.byId(variant));
        }
    }

    public SlothVariant getVariant() { return SlothVariant.byId(this.getTypeVariant() & 255); }

    public void setVariant(SlothVariant variant) { this.entityData.set(VARIANT, variant.getId() & 255); }

    @Override
    public void changeSkin(int skinIndex, boolean playingEffects) {
        super.changeSkin(skinIndex, playingEffects);
        this.setVariant(getInitialVariant());
    }

    @Override
    public void changeSkinSilent(int skinIndex) { changeSkin(skinIndex, false); }

    @Override
    public int getInitialTypeVariant() { return this.getInitialVariant().getId(); }

    public SlothVariant getInitialVariant() { return SlothVariant.byId(Math.max(0, this.entityData.get(DATA_INITIAL_VARIANT))); }

    public void setInitialVariant(SlothVariant variant) { this.entityData.set(DATA_INITIAL_VARIANT, variant.getId()); }

    public boolean isMossLoaded() { return this.entityData.get(MOSS_LOADED); }

    public int getMossThrowTimer() { return this.entityData.get(MOSS_THROW_TIMER); }

    public int getMossReloadTimer() { return this.entityData.get(MOSS_RELOAD_TIMER); }

    public int getMossRefuseTimer() { return this.entityData.get(MOSS_REFUSE_TIMER); }

    public int getMossCooldown() { return this.entityData.get(MOSS_COOLDOWN); }

    public int getMossHits() { return this.entityData.get(MOSS_HITS); }
    public boolean hasAmmoInSlot() { return this.level().isClientSide() ? this.entityData.get(HAS_AMMO) : isMossAmmo(this.getInventory().getStackInSlot(AMMO_SLOT)); }

    public int getRewindTimer() { return this.entityData.get(REWIND_TIMER); }

    public boolean isRewinding() { return getRewindTimer() > 0; }

    public ItemStack getReloadItem() { return this.entityData.get(RELOAD_ITEM); }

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
        tag.putBoolean("mossLoaded", this.isMossLoaded());
        tag.putInt("mossHits", this.getMossHits());

        Player carrier = getCarrier();
        if (carrier != null) tag.putUUID("backCarrier", carrier.getUUID());
        else if (pendingCarrier != null) tag.putUUID("backCarrier", pendingCarrier);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(DATA_INITIAL_VARIANT, tag.getInt("getInitialVariant"));
        this.entityData.set(VARIANT, tag.getInt("Variant"));
        this.foodGiven = tag.getInt("foodGiven");
        this.foodWanted = tag.getInt("foodWanted");
        this.entityData.set(MOSS_LOADED, tag.getBoolean("mossLoaded"));
        this.entityData.set(MOSS_HITS, Mth.clamp(tag.getInt("mossHits"), 0, Sloth.REWIND_HITS_REQUIRED));
        this.pendingCarrier = tag.hasUUID("backCarrier") ? tag.getUUID("backCarrier") : null;
        this.pendingCarrierTicks = 0;
        if (this.getSkinIndex() != 0) { this.nbtRestoring = true; this.changeSkin(this.getSkinIndex(), false); this.nbtRestoring = false; }
    }

    @Override
    protected int getDefaultSkinIndex() { return DEFAULT_SKIN_INDEX; }

    private static final List<OWSedationImpact> SEDATION_IMPACTS = List.of(
            new OWSedationImpact(18, -2.0f, 4.0f, 0.9f)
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

    class SlothMeleeAttackGoal extends MeleeAttackGoal {

        public SlothMeleeAttackGoal() {
            super(SlothEntity.this, 1.3, true);
        }

        @Override
        public boolean canUse() {
            if (SlothEntity.this.isSedatedFleeing() || SlothEntity.this.isCarried() || SlothEntity.this.isClimbing()) return false;
            return super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            if (SlothEntity.this.isSedatedFleeing() || SlothEntity.this.isCarried() || SlothEntity.this.isClimbing()) return false;
            return super.canContinueToUse();
        }

        @Override
        protected boolean canPerformAttack(LivingEntity entity) {
            double reach = Sloth.MELEE_REACH * SlothEntity.this.getScale() + entity.getBbWidth() * 0.5;
            return this.isTimeToAttack()
                    && this.mob.distanceToSqr(entity) <= reach * reach
                    && this.mob.getSensing().hasLineOfSight(entity);
        }

        @Override
        protected void checkAndPerformAttack(LivingEntity target) {
            if (this.mob.hasEffect(OWEffects.FRACTURE.getDelegate())) return;
            if (!this.canPerformAttack(target)) return;

            if (!SlothEntity.this.isCombo()) {
                SlothEntity.this.setCombo(true, 1);
            } else if (SlothEntity.this.isPauseCombo()) {
                SlothEntity.this.playerContinueCombo = true;
            }
        }
    }
}
