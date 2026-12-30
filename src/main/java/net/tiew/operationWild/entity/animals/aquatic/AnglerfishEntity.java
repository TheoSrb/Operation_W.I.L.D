package net.tiew.operationWild.entity.animals.aquatic;

import net.tiew.operationWild.entity.OWSpawnConditions;
import net.minecraft.util.RandomSource;
import net.minecraft.core.BlockPos;
import net.tiew.operationWild.team.OWTribePermission;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.sounds.SoundSource;
import net.minecraft.nbt.CompoundTag;
import java.util.UUID;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.core.OWTags;
import net.tiew.operationWild.entity.IOWCarriedCompanion;
import net.tiew.operationWild.entity.OWCarriedCompanions;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import net.tiew.operationWild.entity.breakout.OWBreakLevel;
import net.tiew.operationWild.entity.config.OWEntityConfig;
import net.tiew.operationWild.entity.config.OWTargetLists;
import net.tiew.operationWild.entity.goals.abyss.AnglerfishEscortGoal;
import net.tiew.operationWild.entity.goals.abyss.HullLureGoal;
import net.tiew.operationWild.entity.variants.AnglerfishVariant;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.List;

public class AnglerfishEntity extends AbyssPredatorEntity implements IOWCarriedCompanion {
    // ==================================================
    //              CONSTANTES PRINCIPALES
    // ==================================================

    public static final double TAMING_EXPERIENCE = 45.0;
    public static final int MAX_SOMNOLENCE = 350;
    public static final int SOMNOLENCE_LOSS_INTERVAL = 1;
    public static final int SOMNOLENCE_LOSS_INTERVAL_ASLEEP = 3;
    public static final int FOOD_WANTED_MIN = 4;
    public static final int FOOD_WANTED_MAX = 7;
    public static final int ENTITY_COLOR = 0x6B4A3E;

    public static final double BASE_HEALTH = 16.0;
    public static final double BASE_DAMAGE = 6.0;
    public static final double BASE_SPEED = 0.18;

    private static final HullLureGoal.Senses SENSES = new HullLureGoal.Senses(20.0, 50.0, 8.0, 8.0, false);
    private static final double ESCORT_RANGE = 48.0;
    private static final int TAKE_TOGGLE_COOLDOWN = 10;
    private static final float MAX_VITAL_ENERGY = 240f;
    private static final Vector3f JAW_IN_HEAD = new Vector3f(0f, 1f / 16f, -8f / 16f);
    private static final Vector3f REST_JAW = new Vector3f(0f, 15f / 16f, -13f / 16f);
    private static final Vector3f LIGHT_IN_BONE = new Vector3f(0f, 1.5f / 16f, 0f);
    private static final Vector3f REST_LIGHT = new Vector3f(0f, 3f / 16f, -15.5f / 16f);
    private static final int LIGHT_POSE_LIFETIME = 3;
    private static final float DIM_LIGHT = 0.25f;
    private static final float LIGHT_BLEND_RATE = 0.04f;
    private static final float ROTATION_SPEED = 0.12f;
    private static final float ESCORT_ROTATION_SPEED = 0.2f;
    private static final float PITCH_MAX_ANGLE = 45f;
    private static final float BANK_MAX_ANGLE = 22f;
    private static final float BANK_REFERENCE_YAW_RATE = 4.5f;
    private static final double WILD_CRUISE_SPEED = 0.06;
    private static final double WILD_RUN_SPEED = 0.14;
    private static final double WILD_MAX_SPEED = 0.32;
    private static final double TAMED_MAX_SPEED = 0.6;
    private static final int SEDATION_WAKE_TICKS = 39;
    private static final int SIT_TRANSITION_TICKS = 26;
    private static final int GESTURE_TICKS = 110;
    private static final int BITE_COOLDOWN = 16;
    private static final int[] COMBO_ANIMATION_TICKS = {26, 26, 38};
    private static final float[] DRIFT_MAX_ANGLE = {0.6f, 1.0f, 1.0f};

    private static final EntityDataAccessor<Integer> ESCORTED = SynchedEntityData.defineId(AnglerfishEntity.class, EntityDataSerializers.INT);

    // ==================================================
    //                VARIABLES PROPRES
    // ==================================================

    public volatile Matrix4f lightMatrix = null;
    public int lightPoseTick = -100;

    private @Nullable UUID takenBy;
    private int takeCooldown;

    private float lightBlend = 1f;
    private float lightBlendO = 1f;

    // ==================================================
    //            INTELLIGENCE ARTIFICIELLE
    // ==================================================

    public AnglerfishEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, BASE_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, BASE_SPEED)
                .add(Attributes.FOLLOW_RANGE, 24.0D)
                .add(Attributes.ATTACK_DAMAGE, BASE_DAMAGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.0D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(3, new AnglerfishEscortGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ESCORTED, -1);
    }

    @Override
    protected boolean canRoam() {
        return !(this.isTame() && this.isFollowingOwner());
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
        return 4f;
    }

    @Override
    public double getTamingExperience() {
        return TAMING_EXPERIENCE;
    }

    @Override
    public int sedationWakeTicks() {
        return SEDATION_WAKE_TICKS;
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
        return OWEntityConfig.Archetypes.SCOUT;
    }

    @Override
    public List<Class<?>> getFavoriteTargets() {
        return OWTargetLists.ANGLERFISH;
    }

    @Override
    protected HullLureGoal.Senses hullSenses() {
        return SENSES;
    }

    @Override
    protected double biteReach() {
        return OWAttacksConstants.Anglerfish.MELEE_REACH;
    }

    @Override
    protected int biteCooldown() {
        return BITE_COOLDOWN;
    }

    @Override
    protected Vector3f jawInHead() {
        return JAW_IN_HEAD;
    }

    @Override
    protected Vector3f restJaw() {
        return REST_JAW;
    }

    @Override
    protected float swimCycleTicks() {
        return 26.67f;
    }

    @Override
    protected float swimFastCycleTicks() {
        return 13.33f;
    }

    @Override
    protected int gestureLength() {
        return GESTURE_TICKS;
    }

    @Override
    protected float driftMaxAngle(int level) {
        return DRIFT_MAX_ANGLE[level];
    }

    @Override
    public ResourceLocation getTamingAdvancement() {
        return OWAdvancements.ANGLERFISH_TAMED_ADVANCEMENT;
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
    public float getRotationSpeed() {
        return isEscorting() ? ESCORT_ROTATION_SPEED : ROTATION_SPEED;
    }

    @Override
    protected float pitchMaxAngle() {
        return PITCH_MAX_ANGLE;
    }

    @Override
    protected float bankMaxAngle() {
        return BANK_MAX_ANGLE;
    }

    @Override
    protected float bankReferenceYawRate(boolean ridden) {
        return BANK_REFERENCE_YAW_RATE;
    }

    @Override
    protected int sitTransitionTicks() {
        return SIT_TRANSITION_TICKS;
    }

    @Override
    protected double wildCruiseSpeed() {
        return this.isRunning() ? WILD_RUN_SPEED : WILD_CRUISE_SPEED;
    }

    @Override
    protected double wildMaxSpeed() {
        return this.isTame() ? TAMED_MAX_SPEED : WILD_MAX_SPEED;
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
        return OWEntityRegistry.ANGLERFISH.get().create(serverLevel);
    }

    @Override
    public boolean isFood(ItemStack itemStack) {
        return itemStack.is(OWTags.Items.ANGLERFISH_FOOD);
    }

    @Override
    public Item favoriteFoodTier2() {
        return Items.TROPICAL_FISH;
    }

    @Override
    public Item favoriteFoodTier3() {
        return Items.SALMON;
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.PUFFER_FISH_HURT;
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return SoundEvents.PUFFER_FISH_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.6f;
    }

    @Override
    protected float getSoundVolume() {
        return 0.7f;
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

    // ==================================================
    //             CORPS DU FONCTIONNEMENT
    // ==================================================

    @Override
    public void tick() {
        super.tick();

        if (this.level().isClientSide()) {
            tickLight();
            markEscortClient();
        } else {
            tickEscort();
        }

        boolean finisher = this.getComboAttack() == 3;
        createCombo(comboHitTick() + OWAttacksConstants.Anglerfish.COMBO_WINDOW, comboHitTick(), SoundEvents.PLAYER_ATTACK_SWEEP,
                OWAttacksConstants.Anglerfish.COMBO_WIDTH, OWAttacksConstants.Anglerfish.COMBO_HEIGHT,
                OWAttacksConstants.Anglerfish.COMBO_REACH, false,
                finisher ? OWAttacksConstants.Anglerfish.COMBO_FINISHER_KNOCKBACK : OWAttacksConstants.Anglerfish.COMBO_KNOCKBACK);
    }

    private int comboHitTick() {
        return this.getComboAttack() == 3 ? OWAttacksConstants.Anglerfish.COMBO_FINISHER_TIME_TO_HIT : OWAttacksConstants.Anglerfish.COMBO_TIME_TO_HIT;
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
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.BUCKET_FILL_FISH, SoundSource.NEUTRAL, 0.6f, 1.3f);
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
        if (carrier != null && (current == null || current == this) && this.distanceToSqr(carrier) <= ESCORT_RANGE * ESCORT_RANGE) beginEscort(carrier);
        else releaseEscort();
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

    public boolean isTaken() {
        return this.takenBy != null;
    }

    private void markEscortClient() {
        Player owner = escorted();
        if (owner == null) return;
        OWEntity current = OWCarriedCompanions.getAway(owner);
        if (current == null) OWCarriedCompanions.markAway(owner, this);
    }

    public boolean isEscorting() {
        return this.entityData.get(ESCORTED) >= 0;
    }

    public @Nullable Player escorted() {
        return this.level().getEntity(this.entityData.get(ESCORTED)) instanceof Player player ? player : null;
    }

    public @Nullable LivingEntity escortedInWater() {
        Player owner = escorted();
        return owner != null && owner.getRootVehicle().isInWater() ? owner : null;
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
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.BUCKET_EMPTY_FISH, SoundSource.NEUTRAL, 0.6f, 1.2f);
    }

    @Override
    public boolean isPushable() {
        return !isEscorting() && super.isPushable();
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

    // ------------ LEURRE LUMINEUX ------------

    public Vec3 lightPosition(float partialTick) {
        Matrix4f pose = this.tickCount - this.lightPoseTick <= LIGHT_POSE_LIFETIME ? this.lightMatrix : null;
        Vector3f model = pose != null ? pose.transformPosition(new Vector3f(LIGHT_IN_BONE)) : new Vector3f(REST_LIGHT);
        return modelToWorld(model, this.getPosition(partialTick), Mth.rotLerp(partialTick, this.yBodyRotO, this.yBodyRot));
    }

    public float lightPower(float partialTick) {
        float age = this.tickCount + partialTick + this.getId() * 7f;
        float breath = 0.94f + 0.06f * Mth.sin(age * 0.09f) * Mth.sin(age * 0.023f);
        return Mth.lerp(partialTick, this.lightBlendO, this.lightBlend) * breath;
    }

    private void tickLight() {
        this.lightBlendO = this.lightBlend;
        float wanted = !this.isAlive() ? 0f : this.isKnockedOut() || this.isInResurrection() ? DIM_LIGHT : 1f;
        this.lightBlend = Mth.approach(this.lightBlend, wanted, LIGHT_BLEND_RATE);
    }

    private AnglerfishVariant chooseAnglerfishVariant() {
        int roll = this.random.nextInt(100);
        if (roll < 15) return AnglerfishVariant.PINK;
        if (roll < 30) return AnglerfishVariant.RED;
        if (roll < 45) return AnglerfishVariant.GREY;
        if (roll < 65) return AnglerfishVariant.BLACK;
        return AnglerfishVariant.DEFAULT;
    }

    @Override
    public void setVariant(OWEntity entity, int variant) {
        if (entity instanceof AnglerfishEntity anglerfish) anglerfish.setVariant(AnglerfishVariant.byId(variant));
    }

    public AnglerfishVariant getVariant() {
        return AnglerfishVariant.byId(this.getTypeVariant());
    }

    public void setVariant(AnglerfishVariant variant) {
        this.entityData.set(VARIANT, variant.getId());
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor levelAccessor, DifficultyInstance difficultyInstance, MobSpawnType mobSpawnType, @Nullable SpawnGroupData spawnGroupData) {
        SpawnGroupData data = super.finalizeSpawn(levelAccessor, difficultyInstance, mobSpawnType, spawnGroupData);
        if (mobSpawnType != MobSpawnType.BREEDING) {
            rollNaturalAttributes(BASE_HEALTH, BASE_DAMAGE, BASE_SPEED);
            this.setVariant(chooseAnglerfishVariant());
        }
        this.foodWanted = FOOD_WANTED_MIN + this.random.nextInt(FOOD_WANTED_MAX - FOOD_WANTED_MIN + 1);
        return data;
    }

    public static boolean checkAnglerfishSpawnRules(EntityType<? extends Animal> type, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return checkAbyssSpawnRules(type, level, spawnType, pos, random) && OWSpawnConditions.hasRoom(level, spawnType, pos, AnglerfishEntity.class, 128.0, 6);
    }

    // ==================================================
    //                    ANIMATIONS
    // ==================================================

    @Override
    protected int comboAnimationTicks(int comboNumber) {
        return (int) (COMBO_ANIMATION_TICKS[comboNumber - 1] / comboSpeedMultiplier);
    }

    // ==================================================
    //               DONNÉES SAUVEGARDÉES
    // ==================================================

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Variant", this.getTypeVariant());
        if (this.takenBy != null) tag.putUUID("takenBy", this.takenBy);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(VARIANT, tag.getInt("Variant"));
        this.takenBy = tag.hasUUID("takenBy") ? tag.getUUID("takenBy") : null;
    }

    @Override
    protected int experienceRewardMin() {
        return 1;
    }

    @Override
    protected int experienceRewardMax() {
        return 3;
    }
}
