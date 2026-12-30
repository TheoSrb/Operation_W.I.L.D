package net.tiew.operationWild.entity.animals.terrestrial;

import net.minecraft.core.BlockPos;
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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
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
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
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
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.core.OWTags;
import net.tiew.operationWild.effect.OWEffects;
import net.tiew.operationWild.entity.IOWCarriedCompanion;
import net.tiew.operationWild.entity.OWCarriedCompanions;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import net.tiew.operationWild.entity.breakout.OWBreakLevel;
import net.tiew.operationWild.entity.config.IOWEntity;
import net.tiew.operationWild.entity.config.IOWTamable;
import net.tiew.operationWild.entity.config.OWEntityConfig;
import net.tiew.operationWild.entity.goals.NapGoal;
import net.tiew.operationWild.entity.goals.global.OWBreedGoal;
import net.tiew.operationWild.entity.goals.global.OWRandomLookAroundGoal;
import net.tiew.operationWild.entity.goals.porcupine.PorcupineEscortGoal;
import net.tiew.operationWild.entity.skin.OWSkinFx;
import net.tiew.operationWild.entity.taming.OWSedationImpact;
import net.tiew.operationWild.entity.variants.PorcupineVariant;
import net.tiew.operationWild.team.OWTribePermission;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

public class PorcupineEntity extends OWEntity implements IOWEntity, IOWTamable, IOWCarriedCompanion {
    // ==================================================
    //              CONSTANTES PRINCIPALES
    // ==================================================

    public static final double TAMING_EXPERIENCE = 45.0;
    public static final int MAX_SOMNOLENCE = 120;
    public static final int SOMNOLENCE_LOSS_INTERVAL = 3;
    public static final int SOMNOLENCE_LOSS_INTERVAL_ASLEEP = 30;
    public static final int FOOD_WANTED_MIN = 3;
    public static final int FOOD_WANTED_MAX = 6;
    public static final int ENTITY_COLOR = 0x5A4348;

    public static final double BASE_HEALTH = 16.0;
    public static final double BASE_DAMAGE = 5.0;
    public static final double BASE_SPEED = 0.18;

    public static final double WALK_MS_PER_BLOCK = 1700.0;
    public static final double RUN_MS_PER_BLOCK = 300.0;

    private static final float MAX_VITAL_ENERGY = 240f;
    private static final float ROTATION_SPEED = 0.3f;
    private static final float FOOD_HEAL = 3f;
    private static final double CHASE_SPEED_MODIFIER = 3.6;
    private static final double CONTACT_MARGIN = 0.25;
    private static final float ESCORT_SPEED = 0.27f;
    private static final double ESCORT_RANGE = 48.0;
    private static final double ESCORT_COMBAT_LEASH = 16.0;
    private static final int TAKE_TOGGLE_COOLDOWN = 10;
    private static final float RUN_BLEND_STEP = 0.2f;
    private static final int WALK_CYCLE_MS = 1000;
    private static final int RUN_CYCLE_MS = 458;
    private static final int[] WALK_CONTACTS_MS = {0, 250, 500, 750};
    private static final int[] RUN_CONTACTS_MS = {0, 250};
    private static final double CULLING_MARGIN = 1.0;
    private static final int SEDATION_WAKE_TICKS = 52;
    private static final int SIT_TRANSITION_TICKS = 23;
    private static final int NAP_IN_TICKS = 23;
    private static final int NAP_OUT_TICKS = 22;
    private static final int IDLE_GESTURE_MIN_DELAY = 300;
    private static final int IDLE_GESTURE_MAX_DELAY = 760;
    private static final int FORAGE_GESTURE_TICKS = 103;
    private static final int THREAT_GESTURE_TICKS = 77;
    private static final int RATTLE_START_TICK = 15;
    private static final int RATTLE_END_TICK = 62;
    private static final int RATTLE_INTERVAL = 4;
    private static final int[] COMBO_ANIMATION_TICKS = {25, 25, 35};

    private static final EntityDataAccessor<Integer> ESCORTED = SynchedEntityData.defineId(PorcupineEntity.class, EntityDataSerializers.INT);

    // ==================================================
    //             COMPTEURS ET ANIMATIONS
    // ==================================================

    public final AnimationState forageAnimationState = new AnimationState();
    public final AnimationState threatAnimationState = new AnimationState();
    public final AnimationState napInState = new AnimationState();
    public final AnimationState napOutState = new AnimationState();

    private int idleGestureCooldown = IDLE_GESTURE_MIN_DELAY;
    private int forageGestureTicks = 0;
    private int threatGestureTicks = 0;

    // ==================================================
    //                VARIABLES PROPRES
    // ==================================================

    private @Nullable UUID takenBy;
    private int takeCooldown;

    private float runBlend = 0f;
    private float runBlendO = 0f;
    private double gait = 0.0;
    private double gaitO = 0.0;

    // ==================================================
    //            INTELLIGENCE ARTIFICIELLE
    // ==================================================

    public PorcupineEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, BASE_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, BASE_SPEED)
                .add(Attributes.FOLLOW_RANGE, 24.0D)
                .add(Attributes.ATTACK_DAMAGE, BASE_DAMAGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.1D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 0.5D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();

        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new PorcupineMeleeAttackGoal());
        this.goalSelector.addGoal(3, new PorcupineEscortGoal(this));
        this.goalSelector.addGoal(5, new NapGoal(this, 1.2f, 1000, true));
        this.goalSelector.addGoal(10, new OWBreedGoal(this, 1.0D));
        this.goalSelector.addGoal(10, new RandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(11, new OWRandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ESCORTED, -1);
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
        return 3.5f;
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
        return List.of(OWEntityRegistry.TRANQUILIZER_ARROW.get(), OWEntityRegistry.TRANQUILIZER_WOODEN_STINGER.get(),
                OWEntityRegistry.SLINGSHOT_PROJECTILE.get(), OWEntityRegistry.TRANQUILIZER_DART.get());
    }

    @Override
    public float sedatedFleeSpeed() {
        return 4f;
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
        return OWEntityConfig.Archetypes.BERSERKER;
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
    public ResourceLocation getTamingAdvancement() {
        return OWAdvancements.PORCUPINE_TAMED_ADVANCEMENT;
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
        return ROTATION_SPEED;
    }

    @Override
    public float getSpeed() {
        float speed = super.getSpeed();
        return isEscorting() && this.getTarget() == null ? Math.max(speed, ESCORT_SPEED) : speed;
    }

    @Override
    protected int sitTransitionTicks() {
        return SIT_TRANSITION_TICKS;
    }

    @Override
    public boolean canStartNap() {
        return !isTaken() && super.canStartNap();
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
        return OWEntityRegistry.PORCUPINE.get().create(serverLevel);
    }

    @Override
    public boolean isFood(ItemStack itemStack) {
        return itemStack.is(OWTags.Items.PORCUPINE_FOOD);
    }

    @Override
    public Item favoriteFoodTier2() {
        return Items.PUMPKIN;
    }

    @Override
    public Item favoriteFoodTier3() {
        return Items.MELON_SLICE;
    }

    @Override
    public int tamingFoodTier(ItemStack stack) {
        return stack.is(Items.MELON) ? 3 : super.tamingFoodTier(stack);
    }

    @Override
    public float foodHealAmount(ItemStack food, boolean preferRawMeat, boolean preferCookedMeat) {
        return isFood(food) ? FOOD_HEAL : super.foodHealAmount(food, preferRawMeat, preferCookedMeat);
    }

    @Override
    public float getScale() {
        return super.getScale() <= 0 ? 1f : super.getScale();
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
    protected boolean canAddPassenger(Entity passenger) {
        return false;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        if (isNapping() || isSleeping()) return null;
        return SoundEvents.FOX_SNIFF;
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.RABBIT_HURT;
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return SoundEvents.RABBIT_DEATH;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 280;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.7f;
    }

    @Override
    protected float getSoundVolume() {
        return 0.6f;
    }

    @Override
    public void playStepSound(BlockPos blockPos, BlockState blockState) {
    }

    private void playPawStep(float pitchMod) {
        BlockState blockState = this.getBlockStateOn();
        if (blockState.isAir()) return;

        SoundType soundtype = blockState.getSoundType(this.level(), this.getOnPos(), this);
        this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), soundtype.getStepSound(), this.getSoundSource(),
                soundtype.getVolume() * 0.1F, soundtype.getPitch() * pitchMod, false);
    }

    // ==================================================
    //             CORPS DU FONCTIONNEMENT
    // ==================================================

    @Override
    public void tick() {
        super.tick();

        // ------------ FONCTIONNEMENT GLOBAL ------------

        boolean finisher = this.getComboAttack() == 3;
        createCombo(finisher ? OWAttacksConstants.Porcupine.FINISHER_TIME_MAX : OWAttacksConstants.Porcupine.COMBO_TIME_MAX,
                comboHitTick(),
                finisher ? SoundEvents.PLAYER_ATTACK_STRONG : SoundEvents.PLAYER_ATTACK_SWEEP,
                OWAttacksConstants.Porcupine.COMBO_WIDTH, OWAttacksConstants.Porcupine.COMBO_HEIGHT,
                OWAttacksConstants.Porcupine.COMBO_REACH, false,
                finisher ? OWAttacksConstants.Porcupine.FINISHER_KNOCKBACK : OWAttacksConstants.Porcupine.COMBO_KNOCKBACK);

        if (isPauseCombo() && finisher) {
            resetCombo(0);
            actualAttackNumber = 0;
        }
        setTamingPercentage(this.foodGiven, this.foodWanted);

        if (this.level().isClientSide()) setupAnimationState();
        if (this.isInResurrection()) this.setSleeping(true);

        // ------------ FONCTIONNEMENT PROPRE ------------

        if (this.level().isClientSide()) {
            tickGait();
            markEscortClient();
        } else {
            tickEscort();
        }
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
        double blocks = dx * forward.x + dz * forward.z < -0.3 * distance ? -distance : distance;
        gait += blocks * Mth.lerp(runBlend, WALK_MS_PER_BLOCK, RUN_MS_PER_BLOCK);
        if (this.onGround() && !this.isInWater()) tickPawSteps();
    }

    private void tickPawSteps() {
        boolean run = runBlend > 0.5f;
        int cycle = run ? RUN_CYCLE_MS : WALK_CYCLE_MS;
        double from = Math.min(gaitO, gait);
        double to = Math.max(gaitO, gait);
        for (int contact : run ? RUN_CONTACTS_MS : WALK_CONTACTS_MS) {
            if (Math.floor((to - contact) / cycle) > Math.floor((from - contact) / cycle)) {
                playPawStep(1.35f + this.random.nextFloat() * 0.25f);
                return;
            }
        }
    }

    private int comboHitTick() {
        return this.getComboAttack() == 3 ? OWAttacksConstants.Porcupine.FINISHER_HIT_TICK : OWAttacksConstants.Porcupine.COMBO_HIT_TICK;
    }

    @Override
    public void applyComboModification(int timeToHit) {
        super.applyComboModification(timeToHit);
        if (attackTimer != timeToHit || !(this.level() instanceof ServerLevel level)) return;

        boolean finisher = this.getComboAttack() == 3;
        Vec3 forward = Vec3.directionFromRotation(0f, this.getYRot());
        double x = this.getX() + forward.x * 0.8;
        double z = this.getZ() + forward.z * 0.8;
        level.sendParticles(OWSkinFx.tint(this, ParticleTypes.CRIT), x, this.getY() + 0.5, z, finisher ? 12 : 6, 0.25, 0.2, 0.25, 0.2);
        level.playSound(null, x, this.getY(), z, SoundEvents.ARROW_HIT, SoundSource.NEUTRAL, 0.5f, finisher ? 1.2f : 1.6f);
    }

    @Override
    public void attackEntitiesInFront(float attackDamage, SoundEvent sound, double width, double height, double reach, float knockback) {
        float damage = this.getComboAttack() == 3 ? attackDamage * OWAttacksConstants.Porcupine.FINISHER_DAMAGE_FACTOR : attackDamage;
        super.attackEntitiesInFront(damage, sound, width, height, reach, knockback);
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
    public int arenaTerrainMask() {
        return net.tiew.operationWild.core.OWArena.Terrain.TERRESTRIAL.bit();
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        if (entity instanceof PorcupineEntity other && !other.isTame() && !this.isTame()) return true;
        return super.isAlliedTo(entity);
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return super.getBoundingBoxForCulling().inflate(CULLING_MARGIN);
    }

    private PorcupineVariant choosePorcupineVariant() {
        int roll = this.random.nextInt(100);
        if (roll < 20) return PorcupineVariant.GREY;
        if (roll < 45) return PorcupineVariant.BROWN;
        return PorcupineVariant.DEFAULT;
    }

    @Override
    public void setVariant(OWEntity entity, int variant) {
        if (entity instanceof PorcupineEntity porcupine) porcupine.setVariant(PorcupineVariant.byId(variant));
    }

    public PorcupineVariant getVariant() {
        return PorcupineVariant.byId(this.getTypeVariant());
    }

    public void setVariant(PorcupineVariant variant) {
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
            this.setVariant(choosePorcupineVariant());
        }
        this.foodWanted = FOOD_WANTED_MIN + this.random.nextInt(FOOD_WANTED_MAX - FOOD_WANTED_MIN + 1);
        return data;
    }

    // ------------ ESCORTE DU MAÎTRE ------------

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (this.level().isClientSide() || this.isKnockedOut()) return super.mobInteract(player, hand);
        if (hand != InteractionHand.MAIN_HAND) return super.mobInteract(player, hand);
        if (!this.isTame() || this.isBaby() || this.isInResurrection()) return super.mobInteract(player, hand);

        if (isTaken()) {
            if (!player.isSteppingCarefully() || !player.getUUID().equals(this.takenBy)) return super.mobInteract(player, hand);
            dismountFromCarrier();
            return InteractionResult.SUCCESS;
        }

        if (player.isSteppingCarefully() || !player.getItemInHand(hand).isEmpty()) return super.mobInteract(player, hand);
        return take(player) ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }

    private boolean take(Player player) {
        if (this.takeCooldown > 0 || !this.hasTribePermission(player, OWTribePermission.CONTROL)) return false;
        if (OWCarriedCompanions.getCarried(player) != null) return false;

        this.setSitting(false);
        setNap(false);
        setSleeping(false);
        this.setTarget(null);
        this.takenBy = player.getUUID();
        this.takeCooldown = TAKE_TOGGLE_COOLDOWN;
        beginEscort(player);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.FOX_SNIFF, SoundSource.NEUTRAL, 0.9f, 0.9f);
        return true;
    }

    private void tickEscort() {
        if (this.takeCooldown > 0) this.takeCooldown--;
        if (!isTaken()) {
            releaseEscort();
            return;
        }
        Player carrier = this.level() instanceof ServerLevel serverLevel && serverLevel.getEntity(this.takenBy) instanceof Player player ? player : null;
        boolean dropped = carrier != null && (!carrier.isAlive() || carrier.isSpectator());
        if (dropped || !this.isTame() || this.isSitting() || this.isInResurrection() || this.isKnockedOut()) {
            this.takenBy = null;
            releaseEscort();
            return;
        }

        OWEntity current = OWCarriedCompanions.getAway(carrier);
        if (carrier == null || current != null && current != this || this.distanceToSqr(carrier) > ESCORT_RANGE * ESCORT_RANGE) {
            releaseEscort();
            return;
        }
        beginEscort(carrier);
        if (this.getTarget() != null && this.distanceToSqr(carrier) > ESCORT_COMBAT_LEASH * ESCORT_COMBAT_LEASH) this.setTarget(null);
    }

    private void beginEscort(Player carrier) {
        if (this.entityData.get(ESCORTED) != carrier.getId()) this.entityData.set(ESCORTED, carrier.getId());
        OWCarriedCompanions.markAway(carrier, this);
    }

    private void releaseEscort() {
        Player carrier = escorted();
        if (carrier != null) OWCarriedCompanions.clearAway(carrier, this);
        if (isEscorting()) this.entityData.set(ESCORTED, -1);
    }

    private void markEscortClient() {
        Player owner = escorted();
        if (owner == null) return;
        if (OWCarriedCompanions.getAway(owner) == null) OWCarriedCompanions.markAway(owner, this);
    }

    public boolean isTaken() {
        return this.takenBy != null;
    }

    public boolean isEscorting() {
        return this.entityData.get(ESCORTED) >= 0;
    }

    public @Nullable Player escorted() {
        return this.level().getEntity(this.entityData.get(ESCORTED)) instanceof Player player ? player : null;
    }

    @Override
    public boolean canFollowOwner(LivingEntity owner) {
        return !isEscorting() && (this.takenBy == null || this.takenBy.equals(owner.getUUID())) && super.canFollowOwner(owner);
    }

    @Override
    public boolean isCarried() {
        return false;
    }

    @Override
    public int awayCarrierId() {
        return this.entityData.get(ESCORTED);
    }

    @Override
    public boolean escortsCarrier() {
        return true;
    }

    @Override
    public void dismountFromCarrier() {
        this.takenBy = null;
        this.takeCooldown = TAKE_TOGGLE_COOLDOWN;
        releaseEscort();
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.FOX_SNIFF, SoundSource.NEUTRAL, 0.9f, 0.7f);
    }

    @Override
    public boolean isPushable() {
        return (!isEscorting() || this.getTarget() != null) && super.isPushable();
    }

    @Override
    public boolean isPickable() {
        return !isEscorting() && super.isPickable();
    }

    @Override
    public boolean canBeHitByProjectile() {
        return this.isAlive();
    }

    @Override
    public void remove(RemovalReason reason) {
        if (!this.level().isClientSide()) releaseEscort();
        super.remove(reason);
    }

    // ==================================================
    //                    ANIMATIONS
    // ==================================================

    private void setupAnimationState() {
        createIdleAnimation(true);
        createSitAnimation(true);

        boolean napPose = this.isNapping() || (this.isSleeping() && !this.hasSedationAnimations());
        createTransitionAnimation("porcupineNapIn", napInState, napPose, NAP_IN_TICKS);
        createTransitionAnimation("porcupineNapOut", napOutState, !napPose, NAP_OUT_TICKS);

        handleIdleGestures();
        setupComboAnimations();
    }

    private void handleIdleGestures() {
        if (forageGestureTicks > 0 && --forageGestureTicks <= 0) this.forageAnimationState.stop();
        if (threatGestureTicks > 0 && --threatGestureTicks <= 0) this.threatAnimationState.stop();
        if (!canPlayIdleGesture()) {
            stopIdleGestures();
            return;
        }
        if (threatGestureTicks > 0) rattleQuills(THREAT_GESTURE_TICKS - threatGestureTicks);
        if (forageGestureTicks > 0 || threatGestureTicks > 0 || --idleGestureCooldown > 0) return;

        idleGestureCooldown = IDLE_GESTURE_MIN_DELAY + this.random.nextInt(IDLE_GESTURE_MAX_DELAY - IDLE_GESTURE_MIN_DELAY);
        if (this.random.nextInt(4) == 0) {
            this.threatAnimationState.start(this.tickCount);
            threatGestureTicks = THREAT_GESTURE_TICKS;
        } else {
            this.forageAnimationState.start(this.tickCount);
            forageGestureTicks = FORAGE_GESTURE_TICKS;
        }
    }

    private void rattleQuills(int elapsed) {
        if (elapsed < RATTLE_START_TICK || elapsed > RATTLE_END_TICK || elapsed % RATTLE_INTERVAL != 0) return;
        this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.BAMBOO_HIT, this.getSoundSource(),
                0.25f, 1.7f + this.random.nextFloat() * 0.25f, false);
    }

    private void stopIdleGestures() {
        if (forageGestureTicks > 0) {
            forageGestureTicks = 0;
            this.forageAnimationState.stop();
        }
        if (threatGestureTicks > 0) {
            threatGestureTicks = 0;
            this.threatAnimationState.stop();
        }
    }

    public boolean canPlayIdleGesture() {
        return this.getTarget() == null && !this.isNapping() && !this.isSleeping() && !this.isSitting() && !this.isMoving()
                && !this.isInWater() && !this.isCombo() && !this.isKnockedOut();
    }

    private void setupComboAnimations() {
        attack1ComboTimer = tickComboAnimation(1, attack1Combo, attack1ComboTimer, comboAnimationTicks(1), this.isCombo(1));
        attack2ComboTimer = tickComboAnimation(2, attack2Combo, attack2ComboTimer, comboAnimationTicks(2), this.isCombo(2));
        attack3ComboTimer = tickComboAnimation(3, attack3Combo, attack3ComboTimer, comboAnimationTicks(3), this.isCombo(3));
    }

    private int comboAnimationTicks(int comboNumber) {
        return (int) (COMBO_ANIMATION_TICKS[comboNumber - 1] / comboSpeedMultiplier);
    }

    // ==================================================
    //                    ACCESSEURS
    // ==================================================

    public float runBlend(float partialTick) { return Mth.lerp(partialTick, runBlendO, runBlend); }

    public double gait(float partialTick) { return Mth.lerp(partialTick, gaitO, gait); }

    // ==================================================
    //               DONNÉES SAUVEGARDÉES
    // ==================================================

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Variant", this.getTypeVariant());
        tag.putInt("foodGiven", this.foodGiven);
        tag.putInt("foodWanted", this.foodWanted);
        if (this.takenBy != null) tag.putUUID("takenBy", this.takenBy);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(VARIANT, tag.getInt("Variant"));
        this.foodGiven = tag.getInt("foodGiven");
        this.foodWanted = tag.getInt("foodWanted");
        this.takenBy = tag.hasUUID("takenBy") ? tag.getUUID("takenBy") : null;
    }

    private static final List<OWSedationImpact> SEDATION_IMPACTS = List.of(
            new OWSedationImpact(17, 4f, 0f, 0.3f),
            new OWSedationImpact(24, 4f, -8f, 0.15f)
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

    @Override
    public boolean removeWhenFarAway(double distance) {
        return !this.isTame() && !this.isBaby() && !this.isKnockedOut() && !this.isSleeping() && this.foodGiven == 0 && !this.hasCustomName();
    }

    class PorcupineMeleeAttackGoal extends MeleeAttackGoal {

        public PorcupineMeleeAttackGoal() {
            super(PorcupineEntity.this, CHASE_SPEED_MODIFIER, true);
        }

        @Override
        public boolean canUse() {
            if (PorcupineEntity.this.isSedatedFleeing()) return false;
            return super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            if (PorcupineEntity.this.isSedatedFleeing()) return false;
            return super.canContinueToUse();
        }

        @Override
        public void start() {
            super.start();
            PorcupineEntity.this.setRunning(true);
        }

        @Override
        public void stop() {
            super.stop();
            PorcupineEntity.this.setRunning(false);
        }

        @Override
        public void tick() {
            super.tick();
            LivingEntity target = this.mob.getTarget();
            if (target == null) return;
            double contact = (this.mob.getBbWidth() + target.getBbWidth()) * 0.5 + CONTACT_MARGIN;
            if (this.mob.position().subtract(target.position()).horizontalDistanceSqr() < contact * contact) {
                this.mob.getNavigation().stop();
            }
        }

        @Override
        protected boolean canPerformAttack(LivingEntity entity) {
            double reach = OWAttacksConstants.Porcupine.MELEE_REACH * PorcupineEntity.this.getScale() + entity.getBbWidth() * 0.5;
            return this.isTimeToAttack()
                    && this.mob.distanceToSqr(entity) <= reach * reach
                    && this.mob.getSensing().hasLineOfSight(entity);
        }

        @Override
        protected void checkAndPerformAttack(LivingEntity target) {
            if (this.mob.hasEffect(OWEffects.FRACTURE.getDelegate())) return;
            if (!this.canPerformAttack(target)) return;

            if (!PorcupineEntity.this.isCombo()) {
                PorcupineEntity.this.setCombo(true, 1);
            } else if (PorcupineEntity.this.isPauseCombo()) {
                PorcupineEntity.this.playerContinueCombo = true;
            }
        }
    }
}
