package net.tiew.operationWild.entity.animals.aquatic;

import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.tiew.operationWild.worldgen.biome.OWBiomes;
import net.tiew.operationWild.entity.OWSpawnConditions;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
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
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import net.tiew.operationWild.entity.breakout.OWBreakLevel;
import net.tiew.operationWild.entity.config.IOWRideable;
import net.tiew.operationWild.entity.config.OWEntityConfig;
import net.tiew.operationWild.entity.config.OWTargetLists;
import net.tiew.operationWild.entity.goals.abyss.HullLureGoal;
import net.tiew.operationWild.entity.variants.GoblinSharkVariant;
import net.tiew.operationWild.item.OWItems;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.List;

public class GoblinSharkEntity extends AbyssPredatorEntity implements IOWRideable {
    // ==================================================
    //              CONSTANTES PRINCIPALES
    // ==================================================

    public static final double TAMING_EXPERIENCE = 180.0;
    public static final int MAX_SOMNOLENCE = 4200;
    public static final int SOMNOLENCE_LOSS_INTERVAL = 2;
    public static final int SOMNOLENCE_LOSS_INTERVAL_ASLEEP = 4;
    public static final int FOOD_WANTED_MIN = 9;
    public static final int FOOD_WANTED_MAX = 13;
    public static final int ENTITY_COLOR = 0xB58A8C;

    public static final double BASE_HEALTH = 42.0;
    public static final double BASE_DAMAGE = 10.0;
    public static final double BASE_SPEED = 0.2;

    private static final double SPAWN_ROOM_RADIUS = 128.0;
    private static final int TERRITORY_SHIFT = 8;
    private static final long TERRITORY_SALT = 0x60B1L;
    private static final HullLureGoal.Senses SENSES = new HullLureGoal.Senses(80.0, 15.0, 12.0, 12.0, true);
    private static final float MAX_VITAL_ENERGY = 340f;
    private static final double RIDER_SIT_DEPTH = 0.6;
    private static final Vector3f SEAT_IN_BODY = new Vector3f(0f, -8f / 16f, -4.5f / 16f);
    private static final Vector3f REST_SEAT = new Vector3f(0f, 6f / 16f, -4.5f / 16f);
    private static final Vector3f JAW_IN_HEAD = new Vector3f(0f, 3f / 16f, -14f / 16f);
    private static final Vector3f REST_JAW = new Vector3f(0f, 17f / 16f, -26f / 16f);
    private static final float ROTATION_SPEED = 0.11f;
    private static final float WILD_ROTATION_SPEED = 0.085f;
    private static final float PITCH_MAX_ANGLE = 50f;
    private static final float BANK_MAX_ANGLE = 36f;
    private static final float WILD_BANK_REFERENCE_YAW_RATE = 3.2f;
    private static final double WILD_CRUISE_SPEED = 0.1;
    private static final double WILD_RUN_SPEED = 0.2;
    private static final double WILD_MAX_SPEED = 0.42;
    private static final float LAND_SPEED_FACTOR = 0.12f;
    private static final int SEDATION_WAKE_TICKS = 39;
    private static final int SIT_TRANSITION_TICKS = 26;
    private static final int GESTURE_TICKS = 80;
    private static final int BITE_COOLDOWN = 12;
    private static final int[] COMBO_ANIMATION_TICKS = {27, 27, 36};
    private static final float[] DRIFT_MAX_ANGLE = {0.6f, 1.05f, 1.5f};

    // ==================================================
    //            INTELLIGENCE ARTIFICIELLE
    // ==================================================

    public GoblinSharkEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, BASE_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, BASE_SPEED)
                .add(Attributes.FOLLOW_RANGE, 36.0D)
                .add(Attributes.ATTACK_DAMAGE, BASE_DAMAGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5D);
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
        return 12f;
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
        return OWBreakLevel.WOOD;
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
    public List<Class<?>> getFavoriteTargets() {
        return OWTargetLists.GOBLIN_SHARK;
    }

    @Override
    protected HullLureGoal.Senses hullSenses() {
        return SENSES;
    }

    @Override
    protected double biteReach() {
        return OWAttacksConstants.GoblinShark.MELEE_REACH;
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
        return 33.33f;
    }

    @Override
    protected float swimFastCycleTicks() {
        return 16.67f;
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
    public float vehicleRunSpeedMultiplier() {
        return 2.5f;
    }

    @Override
    public float vehicleWalkSpeedMultiplier() {
        return 2.0f;
    }

    @Override
    public float vehicleComboSpeedMultiplier() {
        return -1f;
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
    protected float runningEnergyCost() {
        return 0.45f;
    }

    @Override
    public Item acceptSaddle() {
        return OWItems.GOBLIN_SHARK_SADDLE.get();
    }

    @Override
    public ResourceLocation getTamingAdvancement() {
        return OWAdvancements.GOBLIN_SHARK_TAMED_ADVANCEMENT;
    }

    @Override
    public float getMaxVitalEnergy() {
        return MAX_VITAL_ENERGY * (1f + this.getLevel() / 100f);
    }

    @Override
    public float getVitalEnergyRecuperation() {
        return 1.1f * (1 + ((float) this.getLevel() / 50));
    }

    @Override
    public boolean riderCameraFollowsBodyTilt() {
        return false;
    }

    @Override
    public float getRotationSpeed() {
        return this.isVehicle() ? ROTATION_SPEED : WILD_ROTATION_SPEED;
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
        return ridden ? super.bankReferenceYawRate(true) : WILD_BANK_REFERENCE_YAW_RATE;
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
        return WILD_MAX_SPEED;
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
        return OWEntityRegistry.GOBLIN_SHARK.get().create(serverLevel);
    }

    @Override
    public boolean isFood(ItemStack itemStack) {
        return itemStack.is(OWTags.Items.GOBLIN_SHARK_FOOD);
    }

    @Override
    public Item favoriteFoodTier2() {
        return Items.PUFFERFISH;
    }

    @Override
    public Item favoriteFoodTier3() {
        return Items.SALMON;
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.GUARDIAN_HURT_LAND;
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return SoundEvents.GUARDIAN_DEATH_LAND;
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
    protected double getBaseRiderYOffset() {
        return modelHeight(REST_SEAT.y) - RIDER_SIT_DEPTH;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().isEmpty();
    }

    // ==================================================
    //             CORPS DU FONCTIONNEMENT
    // ==================================================

    @Override
    public void tick() {
        super.tick();

        boolean finisher = this.getComboAttack() == 3;
        createCombo(comboHitTick() + OWAttacksConstants.GoblinShark.COMBO_WINDOW, comboHitTick(), SoundEvents.PLAYER_ATTACK_SWEEP,
                OWAttacksConstants.GoblinShark.COMBO_WIDTH, OWAttacksConstants.GoblinShark.COMBO_HEIGHT,
                OWAttacksConstants.GoblinShark.COMBO_REACH, false,
                finisher ? OWAttacksConstants.GoblinShark.COMBO_FINISHER_KNOCKBACK : OWAttacksConstants.GoblinShark.COMBO_KNOCKBACK);
    }

    private int comboHitTick() {
        return this.getComboAttack() == 3 ? OWAttacksConstants.GoblinShark.COMBO_FINISHER_TIME_TO_HIT : OWAttacksConstants.GoblinShark.COMBO_TIME_TO_HIT;
    }

    @Override
    public int comboCardMaxTimer() {
        return comboHitTick() + 2;
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);
        if (!this.level().isClientSide() && this.isSaddled()) this.spawnAtLocation(acceptSaddle());
    }

    @Override
    public float getRiddenSpeedVehicle(Player player) {
        float speed = super.getRiddenSpeedVehicle(player);
        return isStranded() ? speed * LAND_SPEED_FACTOR : speed;
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction function) {
        if (!this.hasPassenger(passenger) || this.touchingUnloadedChunk()) return;

        float depth = (float) RIDER_SIT_DEPTH / this.modelRenderScale();
        Matrix4f bones = this.level().isClientSide() ? this.boneMatrix : null;
        Vector3f feet = bones != null
                ? bones.transformPosition(new Vector3f(SEAT_IN_BODY).add(0f, depth, 0f))
                : new Vector3f(REST_SEAT).add(0f, depth, 0f);

        passenger.fallDistance = 0f;
        Vec3 at = modelToWorld(feet);
        function.accept(passenger, at.x, at.y, at.z);
        if (passenger instanceof LivingEntity living) living.yBodyRot = this.yBodyRot;
    }

    private GoblinSharkVariant chooseGoblinSharkVariant() {
        int roll = this.random.nextInt(100);
        if (roll < 20) return GoblinSharkVariant.GREY;
        if (roll < 40) return GoblinSharkVariant.BROWN;
        if (roll < 60) return GoblinSharkVariant.PINK;
        return GoblinSharkVariant.DEFAULT;
    }

    @Override
    public void setVariant(OWEntity entity, int variant) {
        if (entity instanceof GoblinSharkEntity goblinShark) goblinShark.setVariant(GoblinSharkVariant.byId(variant));
    }

    public GoblinSharkVariant getVariant() {
        return GoblinSharkVariant.byId(this.getTypeVariant());
    }

    public void setVariant(GoblinSharkVariant variant) {
        this.entityData.set(VARIANT, variant.getId());
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor levelAccessor, DifficultyInstance difficultyInstance, MobSpawnType mobSpawnType, @Nullable SpawnGroupData spawnGroupData) {
        SpawnGroupData data = super.finalizeSpawn(levelAccessor, difficultyInstance, mobSpawnType, spawnGroupData);
        if (mobSpawnType != MobSpawnType.BREEDING) {
            rollNaturalAttributes(BASE_HEALTH, BASE_DAMAGE, BASE_SPEED);
            this.setVariant(chooseGoblinSharkVariant());
        }
        this.foodWanted = FOOD_WANTED_MIN + this.random.nextInt(FOOD_WANTED_MAX - FOOD_WANTED_MIN + 1);
        return data;
    }

    public static boolean checkGoblinSharkSpawnRules(EntityType<? extends Animal> type, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        if (!checkAbyssSpawnRules(type, level, spawnType, pos, random)) return false;
        if (spawnType != MobSpawnType.NATURAL) return true;
        Holder<Biome> biome = level.getBiome(pos);
        int territoryOneIn = biome.is(OWBiomes.INCANDESCENT_ABYSS_BIOME) ? 12 : biome.is(OWBiomes.OIL_ABYSS_BIOME) ? 7 : 1;
        return isInTerritory(level, pos, territoryOneIn) && OWSpawnConditions.hasRoom(level, spawnType, pos, GoblinSharkEntity.class, SPAWN_ROOM_RADIUS, 1);
    }

    private static boolean isInTerritory(ServerLevelAccessor level, BlockPos pos, int oneIn) {
        if (oneIn <= 1) return true;
        return WorldgenRandom.seedSlimeChunk(pos.getX() >> TERRITORY_SHIFT, pos.getZ() >> TERRITORY_SHIFT, level.getLevel().getSeed(), TERRITORY_SALT).nextInt(oneIn) == 0;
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
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(VARIANT, tag.getInt("Variant"));
    }

    @Override
    protected int experienceRewardMin() {
        return 5;
    }

    @Override
    protected int experienceRewardMax() {
        return 9;
    }
}
