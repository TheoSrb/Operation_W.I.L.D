package net.tiew.operationWild.entity.animals.terrestrial;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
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
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.entity.PartEntity;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.core.OWTags;
import net.tiew.operationWild.effect.OWEffects;
import net.tiew.operationWild.entity.OWClimberEntity;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants;
import net.tiew.operationWild.entity.breakout.OWBreakLevel;
import net.tiew.operationWild.entity.config.IOWEntity;
import net.tiew.operationWild.entity.config.IOWRideable;
import net.tiew.operationWild.entity.config.IOWTamable;
import net.tiew.operationWild.entity.config.OWEntityConfig;
import net.tiew.operationWild.entity.config.OWTargetLists;
import net.tiew.operationWild.entity.goals.NapGoal;
import net.tiew.operationWild.entity.insect.OWInsect;
import net.tiew.operationWild.entity.misc.CentipedeTrail;
import net.tiew.operationWild.entity.misc.MantisCling;
import net.tiew.operationWild.entity.OWSpawnConditions;
import net.tiew.operationWild.worldgen.biome.OWBiomes;
import net.tiew.operationWild.entity.goals.global.OWBreedGoal;
import net.tiew.operationWild.entity.goals.global.OWRandomLookAroundGoal;
import net.tiew.operationWild.entity.taming.OWSedationImpact;
import net.tiew.operationWild.entity.variants.CentipedeVariant;
import net.tiew.operationWild.item.OWItems;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.EnumSet;
import java.util.List;
import net.tiew.operationWild.entity.skin.OWSkinFx;

public class CentipedeEntity extends OWClimberEntity implements IOWEntity, IOWTamable, IOWRideable, OWInsect {
    // ==================================================
    //              CONSTANTES PRINCIPALES
    // ==================================================

    public static final double TAMING_EXPERIENCE = 200.0;
    public static final int MAX_SOMNOLENCE = 5000;
    public static final int SOMNOLENCE_LOSS_INTERVAL = 2;
    public static final int SOMNOLENCE_LOSS_INTERVAL_ASLEEP = 3;
    public static final int FOOD_WANTED_MIN = 12;
    public static final int FOOD_WANTED_MAX = 20;
    public static final int ENTITY_COLOR = 0x8F5943;
    public static final int DEFAULT_SKIN_INDEX = 1;
    public static final int NAP_IN_TICKS = 38;
    public static final int NAP_OUT_TICKS = 35;

    public static final double BASE_HEALTH = 34.0;
    public static final double BASE_DAMAGE = 7.0;
    public static final double BASE_SPEED = 0.17;
    public static final int MAX_RIDERS = 2;

    private static final double WALK_CYCLES_PER_BLOCK = 0.76;
    private static final double RUN_CYCLES_PER_BLOCK = 0.36;

    private static final float MAX_VITAL_ENERGY = 300f;
    private static final float ROTATION_SPEED = 0.14f;
    private static final float AI_STEP_JUMP_FACTOR = 0.5f;
    private static final double CHASE_SPEED_MODIFIER = 2.15;
    private static final double SAFE_FALL = 10.0;
    private static final double STRIKE_REACH = 2.7;
    private static final double LEAP_FACTOR = 0.85;
    private static final float AI_CLIMB_SPEED = 1.55f;
    private static final float[] LEG_PITCHES = {1.55f, 1.7f, 1.48f, 1.62f};
    private static final float[] LEG_REACHES = {0.6f, -0.2f, -1.0f, -1.8f};
    private static final float LEG_SPREAD = 0.8f;
    private static final float FRONT_SEAT_HEIGHT = 4.7f / 16f;
    private static final float FRONT_SEAT_DEPTH = 3f / 16f;
    private static final float BACK_SEAT_HEIGHT = 4.45f / 16f;
    private static final float BACK_SEAT_DEPTH = 3f / 16f;
    private static final float SPINE_REST_Y = 19f / 16f;
    private static final float BACK_SEAT_OFFSET = 18f / 16f;
    private static final int SEDATION_WAKE_TICKS = 45;
    private static final int SIT_TRANSITION_TICKS = 28;
    private static final int IDLE_GESTURE_MIN_DELAY = 360;
    private static final int IDLE_GESTURE_MAX_DELAY = 820;
    private static final int GROOM_GESTURE_TICKS = 100;
    private static final int THREAT_GESTURE_TICKS = 73;
    private static final float COIL_BLEND_STEP = 1f / 24f;
    private static final float RIDE_BLEND_STEP = 0.1f;
    private static final double SLOPE_REACH = 0.95;
    private static final double SLOPE_HEIGHT = 1.3;
    private static final double SLOPE_DEPTH = 1.6;
    private static final int SLOPE_AIR_GRACE = 3;
    private static final int[] PART_SEGMENTS = {2, 4, 6, 8};
    private static final double SPAWN_ROOM_RADIUS = 96.0;
    private static final int SPAWN_ROOM_LIMIT = 1;
    private static final int SPAWN_ODDS = 120;
    private static final int SPAWN_MIN_DEPTH = 8;

    private static final EntityDataAccessor<Integer> DATA_INITIAL_VARIANT = SynchedEntityData.defineId(CentipedeEntity.class, EntityDataSerializers.INT);

    // ==================================================
    //             COMPTEURS ET ANIMATIONS
    // ==================================================

    public final AnimationState groomAnimationState = new AnimationState();
    public final AnimationState threatAnimationState = new AnimationState();
    public final AnimationState napInState = new AnimationState();
    public final AnimationState napOutState = new AnimationState();

    private int idleGestureCooldown = IDLE_GESTURE_MIN_DELAY;
    private int groomGestureTicks = 0;
    private int threatGestureTicks = 0;

    // ==================================================
    //                VARIABLES PROPRES
    // ==================================================

    public volatile Matrix4f boneMatrix = null;
    public volatile Matrix4f backSeatMatrix = null;
    public volatile Matrix4f calmMatrix = null;
    public volatile Matrix4f backCalmMatrix = null;

    private final CentipedeTrail trail = new CentipedeTrail();
    private final CentipedePart[] parts;
    private float coil = 0f;
    private float coilO = 0f;
    private float rideBlend = 0f;
    private float rideBlendO = 0f;
    private double stride = GAIT_ORIGIN;
    private double strideO = GAIT_ORIGIN;
    private boolean huntsOnSurfaces = false;

    // ==================================================
    //            INTELLIGENCE ARTIFICIELLE
    // ==================================================

    public CentipedeEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
        this.parts = new CentipedePart[PART_SEGMENTS.length];
        for (int i = 0; i < PART_SEGMENTS.length; i++) this.parts[i] = new CentipedePart(this, PART_SEGMENTS[i]);
        this.setId(ENTITY_COUNTER.getAndAdd(this.parts.length + 1) + 1);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createLivingAttributes()
                .add(Attributes.MAX_HEALTH, BASE_HEALTH)
                .add(Attributes.MOVEMENT_SPEED, BASE_SPEED)
                .add(Attributes.FOLLOW_RANGE, 36.0D)
                .add(Attributes.ATTACK_DAMAGE, BASE_DAMAGE)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6D)
                .add(Attributes.JUMP_STRENGTH, 0.9D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();

        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new CentipedeSurfaceHuntGoal());
        this.goalSelector.addGoal(2, new CentipedeMeleeAttackGoal());
        this.goalSelector.addGoal(5, new NapGoal(this, 1f, 800, true));
        this.goalSelector.addGoal(10, new OWBreedGoal(this, 1.0D));
        this.goalSelector.addGoal(10, new RandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(11, new OWRandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_INITIAL_VARIANT, CentipedeVariant.DEFAULT.getId());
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
        return 8.5f;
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
        return OWEntityConfig.Archetypes.MARAUDER;
    }

    @Override
    public OWEntityConfig.Diet getDiet() {
        return OWEntityConfig.Diet.CARNIVOROUS;
    }

    @Override
    public OWEntityConfig.Temperament getTemperament() {
        return OWEntityConfig.Temperament.AGGRESSIVE;
    }

    @Override
    public List<Class<?>> getFavoriteTargets() {
        return OWTargetLists.CENTIPEDE;
    }

    @Override
    public float vehicleRunSpeedMultiplier() {
        return 3.0f;
    }

    @Override
    public float vehicleWalkSpeedMultiplier() {
        return 1.7f;
    }

    @Override
    public float vehicleComboSpeedMultiplier() {
        return -1f;
    }

    @Override
    public float vehicleWaterSpeedDivider() {
        return 2.6f;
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
        return OWItems.CENTIPEDE_SADDLE.get();
    }

    @Override
    public ResourceLocation getTamingAdvancement() {
        return OWAdvancements.CENTIPEDE_TAMED_ADVANCEMENT;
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
    public boolean riderCameraFollowsBodyTilt() {
        return false;
    }

    @Override
    public Matrix4f riderBoneMatrix() {
        return this.calmMatrix;
    }

    @Override
    public Matrix4f riderBoneMatrix(Entity passenger) {
        return this.getPassengers().indexOf(passenger) > 0 ? this.backCalmMatrix : this.calmMatrix;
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
        return OWEntityRegistry.CENTIPEDE.get().create(serverLevel);
    }

    @Override
    public boolean isFood(ItemStack itemStack) {
        return itemStack.is(OWTags.Items.CENTIPEDE_FOOD);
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
        if (isNapping() || isSleeping()) return null;
        return SoundEvents.SILVERFISH_AMBIENT;
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.SPIDER_HURT;
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return SoundEvents.SPIDER_DEATH;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 240;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.62f;
    }

    @Override
    public void playStepSound(BlockPos blockPos, BlockState blockState) {
    }

    @Override
    protected void tickGait() {
        strideO = stride;
        super.tickGait();
        stride = this.nextStride();
    }

    private double nextStride() {
        float run = runBlend * runBlend * (3f - 2f * runBlend);
        return strideO + (gait - gaitO) * Mth.lerp(run, WALK_CYCLES_PER_BLOCK, RUN_CYCLES_PER_BLOCK);
    }

    @Override
    protected void tickLegSteps() {
        boolean running = runBlend > 0.5f;
        int feet = running ? 3 : 4;
        double after = this.nextStride();
        for (int leg = 0; leg < feet; leg++) {
            double contact = (double) leg / feet;
            if (Math.floor(strideO * 2 - contact) != Math.floor(after * 2 - contact)) this.playLegStep(leg, running);
        }
    }

    private void playLegStep(int leg, boolean running) {
        Vector3f normal = orientation.transform(new Vector3f(0f, 1f, 0f));
        Vector3f foot = orientation.transform(new Vector3f(leg % 2 == 0 ? LEG_SPREAD : -LEG_SPREAD, 0f, LEG_REACHES[leg]));
        double base = Math.abs(normal.y) > 0.5f ? this.getBbHeight() * 0.5 : this.getBbWidth() * 0.5;
        Vec3 under = this.getBoundingBox().getCenter().subtract(new Vec3(normal).scale(base + 0.3));
        Vec3 at = under.add(foot.x, foot.y, foot.z);
        BlockPos pos = BlockPos.containing(at);
        BlockState blockState = this.level().getBlockState(pos);
        if (blockState.isAir()) {
            pos = BlockPos.containing(under);
            blockState = this.level().getBlockState(pos);
            if (blockState.isAir()) return;
        }
        SoundType soundtype = blockState.getSoundType(this.level(), pos, this);
        this.level().playLocalSound(at.x, at.y, at.z, soundtype.getStepSound(), this.getSoundSource(),
                soundtype.getVolume() * (running ? 0.16F : 0.13F), soundtype.getPitch() * (LEG_PITCHES[leg] + this.random.nextFloat() * 0.08f), false);
    }

    // ==================================================
    //             CORPS DU FONCTIONNEMENT
    // ==================================================

    @Override
    public void tick() {
        super.tick();

        // ------------ FONCTIONNEMENT GLOBAL ------------

        boolean crusher = this.getComboAttack() == 3;
        createCombo(crusher ? OWAttacksConstants.Centipede.CRUSH_TIME_MAX : OWAttacksConstants.Centipede.COMBO_TIME_MAX,
                comboHitTick(),
                crusher ? SoundEvents.PLAYER_ATTACK_KNOCKBACK : SoundEvents.PLAYER_ATTACK_SWEEP,
                OWAttacksConstants.Centipede.COMBO_WIDTH, OWAttacksConstants.Centipede.COMBO_HEIGHT,
                OWAttacksConstants.Centipede.COMBO_REACH, this.getComboAttack() == 2 && !this.isClinging(),
                crusher ? OWAttacksConstants.Centipede.CRUSH_KNOCKBACK : OWAttacksConstants.Centipede.COMBO_KNOCKBACK);

        if (isPauseCombo() && crusher) {
            resetCombo(0);
            actualAttackNumber = 0;
        }
        setTamingPercentage(this.foodGiven, this.foodWanted);

        if (this.level().isClientSide()) setupAnimationState();
        if (this.isInResurrection()) this.setSleeping(true);

        // ------------ FONCTIONNEMENT PROPRE ------------

        if (this.level().isClientSide()) tickClingClient();
        else tickClingServer();
        tickBody();
    }

    private int comboHitTick() {
        return switch (this.getComboAttack()) {
            case 2 -> OWAttacksConstants.Centipede.COMBO_HIT_TICK_2;
            case 3 -> OWAttacksConstants.Centipede.CRUSH_HIT_TICK;
            default -> OWAttacksConstants.Centipede.COMBO_HIT_TICK_1;
        };
    }

    @Override
    public int comboCardMaxTimer() {
        return comboHitTick() + getComboPauseDelay();
    }

    @Override
    public void applyComboModification(int timeToHit) {
        super.applyComboModification(timeToHit);
        if (attackTimer != timeToHit || !(this.level() instanceof ServerLevel level)) return;

        boolean clinging = this.isClinging();
        Vec3 forward = clinging ? this.surfaceAxis(0f, 0f, 1f) : Vec3.directionFromRotation(0f, this.getYRot());
        Vec3 up = clinging ? this.surfaceAxis(0f, 1f, 0f) : new Vec3(0, 1, 0);
        Vec3 foot = (clinging ? this.surfaceContact() : this.position()).add(forward.scale(1.8 * this.getScale()));
        Vec3 low = foot.add(up.scale(0.15));
        Vec3 middle = foot.add(up.scale(0.4));
        Vec3 high = foot.add(up.scale(0.6));

        if (this.getComboAttack() == 3) {
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.POOF), low.x, low.y, low.z, 10, 0.5, 0.05, 0.5, 0.04);
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, high.x, high.y, high.z, 1, 0.0, 0.0, 0.0, 0.0);
            level.playSound(null, foot.x, foot.y, foot.z, SoundEvents.GENERIC_SMALL_FALL, SoundSource.HOSTILE, 1.0f, 0.8f);
        } else {
            level.sendParticles(OWSkinFx.tint(this, ParticleTypes.CRIT), middle.x, middle.y, middle.z, 6, 0.3, 0.15, 0.3, 0.25);
        }
    }

    @Override
    protected float getJumpPower() {
        if (this.getControllingPassenger() != null) return super.getJumpPower();
        return super.getJumpPower() * AI_STEP_JUMP_FACTOR;
    }

    // ------------ ESCALADE ET BOND ------------

    @Override
    protected void playLeapSound() {
        this.playSound(SoundEvents.SPIDER_STEP, 0.7f, 0.7f + this.random.nextFloat() * 0.1f);
    }

    @Override
    public double clingLeapFactor() {
        return LEAP_FACTOR;
    }

    @Override
    public AABB clingGripBox(AABB box) {
        return new AABB(box.minX, box.minY + CLING_STEP_HEIGHT, box.minZ, box.maxX, box.minY + CLING_STEP_HEIGHT + 0.2, box.maxZ);
    }

    @Override
    protected boolean drivesOwnCling() {
        return this.huntsOnSurfaces;
    }

    @Override
    public float clingSpeed(boolean running) {
        if (!this.huntsOnSurfaces) return super.clingSpeed(running);
        return (float) this.getAttributeValue(Attributes.MOVEMENT_SPEED) * AI_CLIMB_SPEED;
    }

    // ------------ CORPS ARTICULÉ ------------

    private void tickBody() {
        coilO = coil;
        boolean coiled = this.isSitting() || this.isNapping() || this.isSleeping() || this.isKnockedOut();
        coil = Mth.approach(coil, coiled ? 1f : 0f, COIL_BLEND_STEP);
        rideBlendO = rideBlend;
        rideBlend = Mth.approach(rideBlend, this.isVehicle() ? 1f : 0f, RIDE_BLEND_STEP);

        boolean client = this.level().isClientSide();
        Vec3 contact = client ? this.position().add(this.surfaceOffset(1f)) : this.isClinging() ? this.surfaceContact() : this.position();
        Quaternionf frame = client ? new Quaternionf(orientation) : this.isClinging() ? this.targetOrientation() : yawRotation(this.yBodyRot);
        float scale = this.modelRenderScale();
        trail.tick(contact, frame, scale, this.slopeAhead());
        for (CentipedePart part : this.parts) {
            part.follow(trail.middle(part.segment).add(trail.up(part.segment).scale(0.35 * scale)), scale);
        }
    }

    public Quaternionf spineBend(int joint, float partialTick) {
        float weight = 1f - Mth.lerp(partialTick, coilO, coil);
        return new Quaternionf().slerp(trail.bend(joint, partialTick), weight);
    }

    private float slopeAhead() {
        if (this.clingMode() != MantisCling.FREE || this.isInWater()) return CentipedeTrail.NO_SLOPE;
        if (!this.onGround() && !cling.isDescending() && airborneTicks > SLOPE_AIR_GRACE) return CentipedeTrail.NO_SLOPE;
        Vec3 ahead = Vec3.directionFromRotation(0f, this.yBodyRot).scale(SLOPE_REACH);
        Vec3 from = this.position().add(ahead.x, SLOPE_HEIGHT, ahead.z);
        BlockHitResult hit = this.level().clip(new ClipContext(from, from.subtract(0, SLOPE_HEIGHT + SLOPE_DEPTH, 0),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        double drop = hit.getType() == HitResult.Type.MISS ? SLOPE_DEPTH : this.getY() - hit.getLocation().y;
        return (float) Math.atan2(drop, SLOPE_REACH);
    }

    public float spineLean(float partialTick) {
        return trail.lean(partialTick) * (1f - Mth.lerp(partialTick, coilO, coil));
    }

    public float rideBlend(float partialTick) { return Mth.lerp(partialTick, rideBlendO, rideBlend); }

    public double stride(float partialTick) { return Mth.lerp(partialTick, strideO, stride); }

    public CentipedeTrail trail() { return trail; }

    public boolean hurtPart(DamageSource source, float amount) {
        Entity attacker = source.getEntity();
        if (attacker == this || attacker != null && this.hasPassenger(attacker)) return false;
        return this.hurt(source, amount);
    }

    @Override
    public boolean isMultipartEntity() {
        return true;
    }

    @Override
    public PartEntity<?>[] getParts() {
        return this.parts;
    }

    @Override
    public void setId(int id) {
        super.setId(id);
        if (this.parts == null) return;
        for (int i = 0; i < this.parts.length; i++) this.parts[i].setId(id + i + 1);
    }

    @Override
    protected int calculateFallDamage(float distance, float multiplier) {
        return super.calculateFallDamage(distance - (float) SAFE_FALL, multiplier);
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
        if (entity instanceof CentipedeEntity other && !other.isTame() && !this.isTame()) return true;
        return super.isAlliedTo(entity);
    }

    @Override
    protected Vector3f seatFeet(Entity passenger) {
        boolean back = this.getPassengers().indexOf(passenger) > 0;
        float height = back ? BACK_SEAT_HEIGHT : FRONT_SEAT_HEIGHT;
        float depth = back ? BACK_SEAT_DEPTH : FRONT_SEAT_DEPTH;
        Matrix4f bones = !this.level().isClientSide() ? null : back ? this.backSeatMatrix : this.boneMatrix;
        return bones != null
                ? bones.transformPosition(new Vector3f(0f, height, depth))
                : new Vector3f(0f, SPINE_REST_Y + height, depth + (back ? BACK_SEAT_OFFSET : 0f));
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return this.getPassengers().size() < MAX_RIDERS;
    }

    private CentipedeVariant chooseCentipedeVariant() {
        int roll = this.random.nextInt(100);
        if (roll < 15) return CentipedeVariant.ORANGE;
        if (roll < 35) return CentipedeVariant.RED;
        if (roll < 55) return CentipedeVariant.GREEN;
        return CentipedeVariant.DEFAULT;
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

            this.setVariant(chooseCentipedeVariant());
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
        createTransitionAnimation("centipedeNapIn", napInState, napPose, NAP_IN_TICKS);
        createTransitionAnimation("centipedeNapOut", napOutState, !napPose, NAP_OUT_TICKS);

        handleIdleGestures();
        setupComboAnimations();
    }

    private void handleIdleGestures() {
        if (groomGestureTicks > 0 && --groomGestureTicks <= 0) this.groomAnimationState.stop();
        if (threatGestureTicks > 0 && --threatGestureTicks <= 0) this.threatAnimationState.stop();
        if (!canPlayIdleGesture()) {
            stopIdleGestures();
            return;
        }
        if (groomGestureTicks > 0 || threatGestureTicks > 0 || --idleGestureCooldown > 0) return;

        idleGestureCooldown = IDLE_GESTURE_MIN_DELAY + this.random.nextInt(IDLE_GESTURE_MAX_DELAY - IDLE_GESTURE_MIN_DELAY);
        if (this.random.nextInt(3) == 0) {
            this.threatAnimationState.start(this.tickCount);
            threatGestureTicks = THREAT_GESTURE_TICKS;
            this.level().playLocalSound(this.getX(), this.getY(), this.getZ(), SoundEvents.SPIDER_AMBIENT, SoundSource.NEUTRAL,
                    0.8f, 0.55f + this.random.nextFloat() * 0.08f, false);
        } else {
            this.groomAnimationState.start(this.tickCount);
            groomGestureTicks = GROOM_GESTURE_TICKS;
        }
    }

    @Override
    protected boolean hasLegsInAir() {
        return !this.isClinging() && airborneTicks > 4;
    }

    private void stopIdleGestures() {
        if (groomGestureTicks > 0) {
            groomGestureTicks = 0;
            this.groomAnimationState.stop();
        }
        if (threatGestureTicks > 0) {
            threatGestureTicks = 0;
            this.threatAnimationState.stop();
        }
    }

    public boolean canPlayIdleGesture() {
        return this.getTarget() == null && !this.isNapping() && !this.isSleeping() && !this.isSitting() && !this.isMoving()
                && !this.isInWater() && !this.isCombo() && !isKnockedOut() && !this.isVehicle();
    }

    private void setupComboAnimations() {
        setupComboAnimation(1, attack1Combo, attack1ComboTimer, (int) (19 / comboSpeedMultiplier));
        setupComboAnimation(2, attack2Combo, attack2ComboTimer, (int) (19 / comboSpeedMultiplier));
        setupComboAnimation(3, attack3Combo, attack3ComboTimer, (int) (31 / comboSpeedMultiplier));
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
        if (entity instanceof CentipedeEntity centipede) {
            centipede.setVariant(CentipedeVariant.byId(variant));
            centipede.setInitialVariant(CentipedeVariant.byId(variant));
        }
    }

    public CentipedeVariant getVariant() {
        return CentipedeVariant.byId(this.getTypeVariant() & 255);
    }

    public void setVariant(CentipedeVariant variant) {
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

    public CentipedeVariant getInitialVariant() {
        return CentipedeVariant.byId(this.entityData.get(DATA_INITIAL_VARIANT));
    }

    public void setInitialVariant(CentipedeVariant variant) {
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
            new OWSedationImpact(19, 0f, 0f, 0.6f),
            new OWSedationImpact(32, 0f, -6f, 0.9f)
    );

    @Override
    public List<OWSedationImpact> sedationImpacts() {
        return SEDATION_IMPACTS;
    }

    @Override
    protected int experienceRewardMin() {
        return 4;
    }

    @Override
    protected int experienceRewardMax() {
        return 8;
    }

    class CentipedeMeleeAttackGoal extends MeleeAttackGoal {

        public CentipedeMeleeAttackGoal() {
            super(CentipedeEntity.this, CHASE_SPEED_MODIFIER, true);
        }

        @Override
        public boolean canUse() {
            if (CentipedeEntity.this.isSedatedFleeing()) return false;
            return super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            if (CentipedeEntity.this.isSedatedFleeing()) return false;
            return super.canContinueToUse();
        }

        @Override
        public void start() {
            super.start();
            CentipedeEntity.this.setRunning(true);
        }

        @Override
        public void stop() {
            super.stop();
            CentipedeEntity.this.setRunning(false);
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

            CentipedeEntity.this.strike();
        }
    }

    private void strike() {
        if (!this.isCombo()) this.setCombo(true, 1);
        else if (this.isPauseCombo()) this.playerContinueCombo = true;
    }

    class CentipedeSurfaceHuntGoal extends Goal {

        private static final int REPATH_TICKS = 10;
        private static final int GIVE_UP_TICKS = 400;
        private static final int REST_TICKS = 60;
        private static final double DROP_REACH = 3.2;
        private static final double POUNCE_REACH = 6.0;
        private static final double DETOUR_LIFT = 0.8;

        private int nextLook = 0;
        private int fruitless = 0;
        private int restUntil = 0;
        private boolean blocked = false;

        public CentipedeSurfaceHuntGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }

        private boolean mayHunt() {
            LivingEntity prey = getTarget();
            return prey != null && prey.isAlive() && !isVehicle() && !isInWater() && !isSedatedFleeing() && !isSitting()
                    && !isKnockedOut() && !isSleeping() && !isNapping() && !hasEffect(OWEffects.FRACTURE.getDelegate());
        }

        @Override
        public boolean canUse() {
            if (!mayHunt() || !onGround() || tickCount < restUntil || tickCount < nextLook) return false;
            nextLook = tickCount + REPATH_TICKS;
            return isOutOfReach(getTarget());
        }

        @Override
        public boolean canContinueToUse() {
            if (!mayHunt() || fruitless > GIVE_UP_TICKS) return false;
            if (cling.mode() != MantisCling.FREE) return true;
            if (tickCount >= nextLook) {
                nextLook = tickCount + REPATH_TICKS;
                blocked = isOutOfReach(getTarget());
            }
            return blocked;
        }

        private boolean isOutOfReach(LivingEntity prey) {
            if (distanceToSqr(prey) <= STRIKE_REACH * STRIKE_REACH && getSensing().hasLineOfSight(prey)) return false;
            Path path = getNavigation().createPath(prey, 1);
            return path == null || !path.canReach();
        }

        @Override
        public void start() {
            blocked = true;
            fruitless = 0;
            getNavigation().stop();
            huntsOnSurfaces = true;
            setRunning(true);
        }

        @Override
        public void stop() {
            if (fruitless > GIVE_UP_TICKS) restUntil = tickCount + REST_TICKS;
            huntsOnSurfaces = false;
            cling.release();
            setRunning(false);
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity prey = getTarget();
            if (prey == null) return;
            fruitless++;
            getLookControl().setLookAt(prey, 30f, 30f);

            Vec3 from = getBoundingBox().getCenter();
            Vec3 to = prey.getBoundingBox().getCenter().subtract(from);
            boolean seen = getSensing().hasLineOfSight(prey);
            if (seen && to.length() <= STRIKE_REACH && isTimeToStrike()) {
                strike();
                fruitless = 0;
            }

            int mode = cling.mode();
            boolean leap = false;
            Vec3 look = to.normalize();
            if (mode == MantisCling.CLING) {
                Vec3 into = new Vec3(cling.surface().getStepX(), cling.surface().getStepY(), cling.surface().getStepZ());
                double behind = to.dot(into);
                if (cling.surface() == Direction.UP) {
                    leap = seen && to.horizontalDistance() < DROP_REACH;
                } else {
                    leap = seen && behind < -1.0 && to.y < 1.0 && to.length() < POUNCE_REACH;
                    if (!leap) {
                        Vec3 along = to.subtract(into.scale(behind));
                        if (behind > 0) along = along.add(0, behind * DETOUR_LIFT + 1.0, 0);
                        look = along.lengthSqr() < 0.25 ? new Vec3(0, 1, 0) : along.normalize();
                    }
                }
            } else if (mode == MantisCling.FREE) {
                getMoveControl().setWantedPosition(prey.getX(), getY(), prey.getZ(), CHASE_SPEED_MODIFIER);
                if (horizontalCollision) look = new Vec3(look.x, Math.max(look.y, 0.4), look.z).normalize();
            }
            float yaw = (float) (Mth.atan2(look.z, look.x) * Mth.RAD_TO_DEG) - 90f;
            float pitch = (float) -(Math.asin(Mth.clamp(look.y, -1.0, 1.0)) * Mth.RAD_TO_DEG);
            cling.tick(new MantisCling.Input(1f, 0f, yaw, pitch, leap, true));
        }

        private boolean isTimeToStrike() {
            return !isCombo() || isPauseCombo();
        }
    }

    public static boolean checkCentipedeSpawnRules(EntityType<CentipedeEntity> type, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        if (!OWSpawnConditions.onSturdyGround(level, pos) || !OWSpawnConditions.isDry(level, pos)) return false;
        if (level.canSeeSky(pos) || level.getMaxLocalRawBrightness(pos) > 0 || isAbyss(level, pos)) return false;
        if (pos.getY() > level.getHeight(Heightmap.Types.WORLD_SURFACE, pos.getX(), pos.getZ()) - SPAWN_MIN_DEPTH) return false;
        if (spawnType == MobSpawnType.NATURAL && random.nextInt(SPAWN_ODDS) != 0) return false;
        return OWSpawnConditions.hasRoom(level, spawnType, pos, CentipedeEntity.class, SPAWN_ROOM_RADIUS, SPAWN_ROOM_LIMIT);
    }

    private static boolean isAbyss(ServerLevelAccessor level, BlockPos pos) {
        Holder<Biome> biome = level.getBiome(pos);
        return biome.is(OWBiomes.BIOLOGICAL_ABYSS_BIOME) || biome.is(OWBiomes.OIL_ABYSS_BIOME)
                || biome.is(OWBiomes.MIDNIGHT_ABYSS_BIOME) || biome.is(OWBiomes.INCANDESCENT_ABYSS_BIOME);
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, MobSpawnType spawnType) {
        return true;
    }

    @Override
    public int getMaxSpawnClusterSize() {
        return 1;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return !this.isTame() && !this.isBaby() && !this.isKnockedOut() && !this.isSleeping() && this.foodGiven == 0 && !this.hasCustomName();
    }
}
