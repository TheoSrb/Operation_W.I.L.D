package net.tiew.operationWild.entity.animals.terrestrial;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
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
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.core.OWPlacedBlocks;
import net.tiew.operationWild.core.OWTags;
import net.tiew.operationWild.effect.OWEffects;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import net.tiew.operationWild.entity.breakout.OWBreakLevel;
import net.tiew.operationWild.entity.config.IOWEntity;
import net.tiew.operationWild.entity.config.IOWRideable;
import net.tiew.operationWild.entity.config.IOWTamable;
import net.tiew.operationWild.entity.config.OWEntityConfig;
import net.tiew.operationWild.entity.goals.NapGoal;
import net.tiew.operationWild.entity.goals.global.OWBreedGoal;
import net.tiew.operationWild.entity.goals.global.OWRandomLookAroundGoal;
import net.tiew.operationWild.entity.skin.OWSkinFx;
import net.tiew.operationWild.entity.taming.OWSedationImpact;
import net.tiew.operationWild.team.OWArenaManager;
import net.tiew.operationWild.entity.variants.MooseVariant;
import net.tiew.operationWild.item.OWItems;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.List;

public class MooseEntity extends OWEntity implements IOWEntity, IOWTamable, IOWRideable {
    // ==================================================
    //              CONSTANTES PRINCIPALES
    // ==================================================

    public static final double TAMING_EXPERIENCE = 190.0;
    public static final int MAX_SOMNOLENCE = 6000;
    public static final int SOMNOLENCE_LOSS_INTERVAL = 2;
    public static final int SOMNOLENCE_LOSS_INTERVAL_ASLEEP = 3;
    public static final int FOOD_WANTED_MIN = 9;
    public static final int FOOD_WANTED_MAX = 14;
    public static final int ENTITY_COLOR = 0x6B4E47;
    public static final int DEFAULT_SKIN_INDEX = 1;
    public static final int NAP_IN_TICKS = 31;
    public static final int NAP_OUT_TICKS = 29;

    public static final double BASE_HEALTH = 48.0;
    public static final double BASE_DAMAGE = 7.0;
    public static final double BASE_SPEED = 0.17;

    public static final double WALK_MS_PER_BLOCK = 1100.0;
    public static final double RUN_MS_PER_BLOCK = 215.0;

    private static final float MAX_VITAL_ENERGY = 350f;
    private static final float ROTATION_SPEED = 0.14f;
    private static final float AI_STEP_JUMP_FACTOR = 0.5f;
    private static final double CHASE_SPEED_MODIFIER = 5.2;
    private static final double STRIKE_REACH = 3.6;
    private static final float RUN_BLEND_STEP = 0.2f;
    private static final int WALK_CYCLE_MS = 1583;
    private static final int RUN_CYCLE_MS = 833;
    private static final int[] WALK_CONTACTS_MS = {396, 772, 1148, 1564};
    private static final int[] RUN_CONTACTS_MS = {400, 806};
    private static final float MODEL_ORIGIN_Y = 1.501f;
    private static final Vector3f RIDER_FEET_IN_BODY = new Vector3f(0f, -3f / 16f, -6.5f / 16f);
    private static final Vector3f REST_RIDER_FEET_MODEL = new Vector3f(0f, -7f / 16f, -5.5f / 16f);
    private static final double SWIM_DEPTH_RATIO = 0.67;
    private static final double SWIM_BUOYANCY = 0.35;
    private static final double SWIM_MAX_RISE = 0.16;
    private static final double CULLING_MARGIN = 2.0;
    private static final int SEDATION_WAKE_TICKS = 52;
    private static final int SIT_TRANSITION_TICKS = 31;
    private static final int IDLE_GESTURE_MIN_DELAY = 400;
    private static final int IDLE_GESTURE_MAX_DELAY = 900;
    private static final int IDLE_GESTURE_TICKS = 126;
    private static final int BELLOW_GESTURE_TICKS = 71;
    private static final int BELLOW_SOUND_TICK = 18;
    private static final int MOW_BLOCK_FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    private static final EntityDataAccessor<Integer> DATA_INITIAL_VARIANT = SynchedEntityData.defineId(MooseEntity.class, EntityDataSerializers.INT);

    // ==================================================
    //             COMPTEURS ET ANIMATIONS
    // ==================================================

    public final AnimationState idleGestureAnimationState = new AnimationState();
    public final AnimationState bellowAnimationState = new AnimationState();
    public final AnimationState napInState = new AnimationState();
    public final AnimationState napOutState = new AnimationState();

    private int idleGestureCooldown = IDLE_GESTURE_MIN_DELAY;
    private int idleGestureTicks = 0;
    private int bellowGestureTicks = 0;

    // ==================================================
    //                VARIABLES PROPRES
    // ==================================================

    public volatile Matrix4f boneMatrix = null;

    private float runBlend = 0f;
    private float runBlendO = 0f;
    private double gait = 0.0;
    private double gaitO = 0.0;

    // ==================================================
    //            INTELLIGENCE ARTIFICIELLE
    // ==================================================

    public MooseEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, BASE_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, BASE_SPEED)
                .add(Attributes.FOLLOW_RANGE, 28.0D)
                .add(Attributes.ATTACK_DAMAGE, BASE_DAMAGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.7D)
                .add(Attributes.JUMP_STRENGTH, 0.9D)
                .add(Attributes.STEP_HEIGHT, 1.0D)
                .add(Attributes.WATER_MOVEMENT_EFFICIENCY, 0.5D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();

        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MooseMeleeAttackGoal());
        this.goalSelector.addGoal(5, new NapGoal(this, 1f, 800, true));
        this.goalSelector.addGoal(10, new OWBreedGoal(this, 1.0D));
        this.goalSelector.addGoal(10, new RandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(11, new OWRandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_INITIAL_VARIANT, MooseVariant.DEFAULT.getId());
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
    public boolean hasSedationAnimations() {
        return true;
    }

    @Override
    public int sedationWakeTicks() {
        return SEDATION_WAKE_TICKS;
    }

    @Override
    public List<EntityType<?>> getValidTamingProjectiles() {
        return List.of(OWEntityRegistry.TRANQUILIZER_ARROW.get(), OWEntityRegistry.TRANQUILIZER_DART.get());
    }

    @Override
    public float sedatedFleeSpeed() {
        return 5f;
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
        return OWEntityConfig.Archetypes.TANK;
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
    public float vehicleRunSpeedMultiplier() {
        return 4.2f;
    }

    @Override
    public float vehicleWalkSpeedMultiplier() {
        return 2.0f;
    }

    @Override
    public float vehicleComboSpeedMultiplier() {
        return 3f;
    }

    @Override
    public float vehicleWaterSpeedDivider() {
        return 1.3f;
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
        return OWItems.MOOSE_SADDLE.get();
    }

    @Override
    public ResourceLocation getTamingAdvancement() {
        return OWAdvancements.MOOSE_TAMED_ADVANCEMENT;
    }

    @Override
    public float getMaxVitalEnergy() {
        return MAX_VITAL_ENERGY * (1f + this.getLevel() / 100f);
    }

    @Override
    public float getVitalEnergyRecuperation() {
        return 0.95f * (1 + ((float) this.getLevel() / 50));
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
    public boolean riderCameraFollowsBodyTilt() {
        return false;
    }

    @Override
    public Matrix4f riderBoneMatrix() {
        return this.boneMatrix;
    }

    @Override
    public float getRotationSpeed() {
        return ROTATION_SPEED;
    }

    @Override
    protected int sitTransitionTicks() {
        return SIT_TRANSITION_TICKS;
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel serverLevel, AgeableMob ageableMob) {
        return OWEntityRegistry.MOOSE.get().create(serverLevel);
    }

    @Override
    public boolean isFood(ItemStack itemStack) {
        return itemStack.is(OWTags.Items.MOOSE_FOOD);
    }

    @Override
    public Item favoriteFoodTier2() {
        return Items.SWEET_BERRIES;
    }

    @Override
    public Item favoriteFoodTier3() {
        return OWItems.ALPINE_BERRIES.get();
    }

    @Override
    public float getScale() {
        return super.getScale() <= 0 ? 1f : super.getScale();
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        if (isNapping() || isSleeping()) return null;
        return SoundEvents.COW_AMBIENT;
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.COW_HURT;
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return SoundEvents.COW_DEATH;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 320;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.62f;
    }

    @Override
    public void playStepSound(BlockPos blockPos, BlockState blockState) {
    }

    private void playHoofStep(boolean run) {
        BlockState blockState = this.getBlockStateOn();
        if (blockState.isAir()) return;

        SoundType soundtype = blockState.getSoundType(this.level(), this.getOnPos(), this);
        float pitchMod = 0.72f + this.random.nextFloat() * 0.12f;
        this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), soundtype.getStepSound(), this.getSoundSource(),
                soundtype.getVolume() * (run ? 0.5F : 0.32F), soundtype.getPitch() * pitchMod, false);
        this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.HORSE_STEP, this.getSoundSource(),
                run ? 0.2f : 0.1f, pitchMod, false);
    }

    // ==================================================
    //             CORPS DU FONCTIONNEMENT
    // ==================================================

    @Override
    public void tick() {
        super.tick();

        // ------------ FONCTIONNEMENT GLOBAL ------------

        boolean slam = this.getComboAttack() == 3;
        createCombo(slam ? OWAttacksConstants.Moose.SLAM_TIME_MAX : OWAttacksConstants.Moose.COMBO_TIME_MAX,
                comboHitTick(),
                slam ? SoundEvents.GOAT_RAM_IMPACT : SoundEvents.PLAYER_ATTACK_STRONG,
                OWAttacksConstants.Moose.COMBO_WIDTH, OWAttacksConstants.Moose.COMBO_HEIGHT,
                OWAttacksConstants.Moose.COMBO_REACH, slam,
                slam ? OWAttacksConstants.Moose.SLAM_KNOCKBACK : OWAttacksConstants.Moose.COMBO_KNOCKBACK);

        if (isPauseCombo() && slam) {
            resetCombo(0);
            actualAttackNumber = 0;
        }
        setTamingPercentage(this.foodGiven, this.foodWanted);

        if (this.level().isClientSide()) setupAnimationState();
        if (this.isInResurrection()) this.setSleeping(true);

        // ------------ FONCTIONNEMENT PROPRE ------------

        if (this.level().isClientSide()) tickGait();
    }

    private void mowWithCombo(ServerLevel serverLevel) {
        double scale = this.getScale();
        if (this.getComboAttack() == 3) {
            double radius = OWAttacksConstants.Moose.MOW_SLAM_RADIUS * scale;
            mow(serverLevel, this.position(), radius, (forward, side) -> forward * forward + side * side <= radius * radius);
            return;
        }
        double reach = this.getBbWidth() * 0.5 + OWAttacksConstants.Moose.MOW_SWEEP_REACH * scale;
        double halfWidth = OWAttacksConstants.Moose.MOW_SWEEP_HALF_WIDTH * scale;
        mow(serverLevel, this.position(), reach + halfWidth, (forward, side) -> forward >= -1.0 && forward <= reach && Math.abs(side) <= halfWidth);
    }

    private void mow(ServerLevel serverLevel, Vec3 centre, double radius, MowingShape shape) {
        if (!this.isTame() || OWArenaManager.isArena(serverLevel)) return;
        if (!serverLevel.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return;

        Vec3 forward = Vec3.directionFromRotation(0f, this.yBodyRot);
        AABB zone = new AABB(centre, centre).inflate(radius, 0, radius).expandTowards(0, this.getBbHeight(), 0).expandTowards(0, -1, 0);
        SoundType sound = null;
        for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(zone.minX, zone.minY, zone.minZ), BlockPos.containing(zone.maxX, zone.maxY, zone.maxZ))) {
            double dx = pos.getX() + 0.5 - centre.x;
            double dz = pos.getZ() + 0.5 - centre.z;
            if (!shape.covers(dx * forward.x + dz * forward.z, dx * forward.z - dz * forward.x)) continue;

            BlockState state = serverLevel.getBlockState(pos);
            if (!state.is(OWTags.Blocks.MOOSE_MOWABLE) || !cutHerb(serverLevel, pos.immutable(), state)) continue;
            sound = state.getSoundType(serverLevel, pos, this);
            float chance = state.hasProperty(DoublePlantBlock.HALF) ? OWAttacksConstants.Moose.MOW_TALL_FIBER_CHANCE : OWAttacksConstants.Moose.MOW_SHORT_FIBER_CHANCE;
            if (this.random.nextFloat() < chance) Block.popResource(serverLevel, pos.immutable(), new ItemStack(OWItems.PLANT_FIBER.get()));
        }
        if (sound == null) return;
        serverLevel.playSound(null, centre.x, centre.y, centre.z, sound.getBreakSound(), SoundSource.BLOCKS, 0.7f, 0.75f + this.random.nextFloat() * 0.2f);
    }

    private boolean cutHerb(ServerLevel serverLevel, BlockPos pos, BlockState state) {
        boolean tall = state.hasProperty(DoublePlantBlock.HALF);
        BlockPos base = tall && state.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
        if (OWPlacedBlocks.isProtectedFrom(serverLevel, base, this.getOwnerUUID())) return false;

        clearHerb(serverLevel, base, state);
        if (tall && serverLevel.getBlockState(base.above()).is(state.getBlock())) clearHerb(serverLevel, base.above(), state);
        return true;
    }

    private void clearHerb(ServerLevel serverLevel, BlockPos pos, BlockState state) {
        serverLevel.setBlock(pos, serverLevel.getFluidState(pos).createLegacyBlock(), MOW_BLOCK_FLAGS);
        serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state),
                pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5, 5, 0.25, 0.25, 0.25, 0.05);
        OWPlacedBlocks.get(serverLevel).forget(pos);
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
        gait += dx * forward.x + dz * forward.z < -0.3 * distance ? -distance : distance;
        if (this.onGround() && !this.isInWater()) tickLegSteps();
    }

    private void tickLegSteps() {
        boolean run = runBlend > 0.5f;
        double perBlock = run ? RUN_MS_PER_BLOCK : WALK_MS_PER_BLOCK;
        int cycle = run ? RUN_CYCLE_MS : WALK_CYCLE_MS;
        double from = Math.min(gaitO, gait) * perBlock;
        double to = Math.max(gaitO, gait) * perBlock;
        for (int contact : run ? RUN_CONTACTS_MS : WALK_CONTACTS_MS) {
            if (Math.floor((to - contact) / cycle) > Math.floor((from - contact) / cycle)) {
                playHoofStep(run);
                return;
            }
        }
    }

    private int comboHitTick() {
        return switch (this.getComboAttack()) {
            case 2 -> OWAttacksConstants.Moose.COMBO_HIT_TICK_2;
            case 3 -> OWAttacksConstants.Moose.SLAM_HIT_TICK;
            default -> OWAttacksConstants.Moose.COMBO_HIT_TICK_1;
        };
    }

    @Override
    public int getComboPauseDelay() {
        return getComboAttack() == 3 ? OWAttacksConstants.Moose.SLAM_RECOVERY : super.getComboPauseDelay();
    }

    @Override
    public int comboCardMaxTimer() {
        return comboHitTick() + getComboPauseDelay();
    }

    @Override
    public void applyComboModification(int timeToHit) {
        super.applyComboModification(timeToHit);
        if (attackTimer != timeToHit || !(this.level() instanceof ServerLevel level)) return;

        mowWithCombo(level);

        Vec3 forward = Vec3.directionFromRotation(0f, this.getYRot());
        double reach = (this.getComboAttack() == 3 ? 1.6 : 2.6) * this.getScale();
        double x = this.getX() + forward.x * reach;
        double z = this.getZ() + forward.z * reach;

        if (this.getComboAttack() == 3) {
            BlockState ground = this.getBlockStateOn();
            if (this.onGround() && !ground.isAir()) {
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground), x, this.getY() + 0.1, z, 30, 0.6, 0.1, 0.6, 0.15);
            }
            level.playSound(null, x, this.getY(), z, SoundEvents.RAVAGER_STEP, SoundSource.NEUTRAL, 1.2f, 0.7f);
        } else {
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.CRIT), x, this.getY() + 1.6, z, 7, 0.4, 0.3, 0.4, 0.25);
        }
    }

    @Override
    public void attackEntitiesInFront(float attackDamage, SoundEvent sound, double width, double height, double reach, float knockback) {
        float damage = this.getComboAttack() == 3 ? attackDamage * OWAttacksConstants.Moose.SLAM_DAMAGE_FACTOR : attackDamage;
        super.attackEntitiesInFront(damage, sound, width, height, reach, knockback);
    }

    private double swimDepth() {
        return SWIM_DEPTH_RATIO * this.getBbHeight();
    }

    @Override
    public double getFluidJumpThreshold() {
        return Math.max(super.getFluidJumpThreshold(), swimDepth());
    }

    @Override
    protected double riddenBuoyancy() {
        double sunk = this.getFluidHeight(FluidTags.WATER) - swimDepth();
        return Mth.clamp(sunk * SWIM_BUOYANCY, -SWIM_MAX_RISE, SWIM_MAX_RISE);
    }

    @Override
    protected float getJumpPower() {
        if (this.getControllingPassenger() != null) return super.getJumpPower();
        return super.getJumpPower() * AI_STEP_JUMP_FACTOR;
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
    public void die(DamageSource damageSource) {
        super.die(damageSource);
        if (!this.level().isClientSide() && this.isSaddled()) {
            this.spawnAtLocation(acceptSaddle());
        }
    }

    @Override
    public int arenaTerrainMask() {
        return net.tiew.operationWild.core.OWArena.Terrain.TERRESTRIAL.bit();
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        if (entity instanceof MooseEntity other && !other.isTame() && !this.isTame()) return true;
        return super.isAlliedTo(entity);
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction function) {
        if (!this.hasPassenger(passenger) || this.touchingUnloadedChunk()) return;

        Matrix4f bones = this.level().isClientSide() ? this.boneMatrix : null;
        Vector3f feet = bones != null
                ? bones.transformPosition(new Vector3f(RIDER_FEET_IN_BODY))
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
    public AABB getBoundingBoxForCulling() {
        return super.getBoundingBoxForCulling().inflate(CULLING_MARGIN);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().isEmpty();
    }

    private MooseVariant chooseMooseVariant() {
        int roll = this.random.nextInt(100);
        if (roll < 20) return MooseVariant.RUSSET;
        if (roll < 45) return MooseVariant.BLACK;
        return MooseVariant.DEFAULT;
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

            this.setVariant(chooseMooseVariant());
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
        createTransitionAnimation("mooseNapIn", napInState, napPose, NAP_IN_TICKS);
        createTransitionAnimation("mooseNapOut", napOutState, !napPose, NAP_OUT_TICKS);

        handleIdleGestures();
        setupComboAnimations();
    }

    private void handleIdleGestures() {
        if (idleGestureTicks > 0 && --idleGestureTicks <= 0) this.idleGestureAnimationState.stop();
        if (bellowGestureTicks > 0 && --bellowGestureTicks <= 0) this.bellowAnimationState.stop();
        if (bellowGestureTicks == BELLOW_GESTURE_TICKS - BELLOW_SOUND_TICK) {
            this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.COW_AMBIENT, SoundSource.NEUTRAL,
                    1.4f, 0.42f + this.random.nextFloat() * 0.06f, false);
        }
        if (!canPlayIdleGesture()) {
            stopIdleGestures();
            return;
        }
        if (idleGestureTicks > 0 || bellowGestureTicks > 0 || --idleGestureCooldown > 0) return;

        idleGestureCooldown = IDLE_GESTURE_MIN_DELAY + this.random.nextInt(IDLE_GESTURE_MAX_DELAY - IDLE_GESTURE_MIN_DELAY);
        if (this.random.nextInt(3) == 0) {
            this.bellowAnimationState.start(this.tickCount);
            bellowGestureTicks = BELLOW_GESTURE_TICKS;
        } else {
            this.idleGestureAnimationState.start(this.tickCount);
            idleGestureTicks = IDLE_GESTURE_TICKS;
        }
    }

    private void stopIdleGestures() {
        if (idleGestureTicks > 0) {
            idleGestureTicks = 0;
            this.idleGestureAnimationState.stop();
        }
        if (bellowGestureTicks > 0) {
            bellowGestureTicks = 0;
            this.bellowAnimationState.stop();
        }
    }

    public boolean canPlayIdleGesture() {
        return this.getTarget() == null && !this.isNapping() && !this.isSleeping() && !this.isSitting() && !this.isMoving()
                && !this.isInWater() && !this.isCombo() && !isKnockedOut() && !this.isVehicle();
    }

    private void setupComboAnimations() {
        setupComboAnimation(1, attack1Combo, attack1ComboTimer, (int) (26 / comboSpeedMultiplier));
        setupComboAnimation(2, attack2Combo, attack2ComboTimer, (int) (26 / comboSpeedMultiplier));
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

    // ==================================================
    //                    ACCESSEURS
    // ==================================================

    @Override
    public void setVariant(OWEntity entity, int variant) {
        if (entity instanceof MooseEntity moose) {
            moose.setVariant(MooseVariant.byId(variant));
            moose.setInitialVariant(MooseVariant.byId(variant));
        }
    }

    public MooseVariant getVariant() {
        return MooseVariant.byId(this.getTypeVariant() & 255);
    }

    public void setVariant(MooseVariant variant) {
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

    public MooseVariant getInitialVariant() {
        return MooseVariant.byId(this.entityData.get(DATA_INITIAL_VARIANT));
    }

    public void setInitialVariant(MooseVariant variant) {
        this.entityData.set(DATA_INITIAL_VARIANT, variant.getId());
    }

    public float runBlend(float partialTick) { return Mth.lerp(partialTick, runBlendO, runBlend); }

    public double gait(float partialTick) { return Mth.lerp(partialTick, gaitO, gait); }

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
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(DATA_INITIAL_VARIANT, tag.getInt("getInitialVariant"));
        this.entityData.set(VARIANT, tag.getInt("Variant"));
        this.foodGiven = tag.getInt("foodGiven");
        this.foodWanted = tag.getInt("foodWanted");
        if (this.getSkinIndex() != 0) { this.nbtRestoring = true; this.changeSkin(this.getSkinIndex(), false); this.nbtRestoring = false; }
    }

    @Override
    protected int getDefaultSkinIndex() { return DEFAULT_SKIN_INDEX; }

    private static final List<OWSedationImpact> SEDATION_IMPACTS = List.of(
            new OWSedationImpact(19, 0f, 10f, 0.8f),
            new OWSedationImpact(30, 8f, 0f, 0.6f)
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
        return 5;
    }

    @Override
    public int getMaxSpawnClusterSize() {
        return 2;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return !this.isTame() && !this.isBaby() && !this.isKnockedOut() && !this.isSleeping() && this.foodGiven == 0 && !this.hasCustomName();
    }

    class MooseMeleeAttackGoal extends MeleeAttackGoal {

        public MooseMeleeAttackGoal() {
            super(MooseEntity.this, CHASE_SPEED_MODIFIER, true);
        }

        @Override
        public boolean canUse() {
            if (MooseEntity.this.isSedatedFleeing()) return false;
            return super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            if (MooseEntity.this.isSedatedFleeing()) return false;
            return super.canContinueToUse();
        }

        @Override
        public void start() {
            super.start();
            MooseEntity.this.setRunning(true);
        }

        @Override
        public void stop() {
            super.stop();
            MooseEntity.this.setRunning(false);
        }

        @Override
        protected boolean canPerformAttack(LivingEntity entity) {
            double reach = STRIKE_REACH;
            return this.isTimeToAttack()
                    && this.mob.distanceToSqr(entity) <= reach * reach
                    && this.mob.getSensing().hasLineOfSight(entity);
        }

        @Override
        protected void checkAndPerformAttack(LivingEntity target) {
            if (this.mob.hasEffect(OWEffects.FRACTURE.getDelegate())) return;
            if (!this.canPerformAttack(target)) return;

            if (!MooseEntity.this.isCombo()) {
                MooseEntity.this.setCombo(true, 1);
            } else if (MooseEntity.this.isPauseCombo()) {
                MooseEntity.this.playerContinueCombo = true;
            }
        }
    }

    @FunctionalInterface
    private interface MowingShape {
        boolean covers(double forward, double side);
    }
}
