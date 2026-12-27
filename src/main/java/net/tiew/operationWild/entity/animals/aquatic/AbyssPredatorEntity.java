package net.tiew.operationWild.entity.animals.aquatic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.goal.TryFindWaterGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.OWWaterEntity;
import net.tiew.operationWild.entity.config.IOWEntity;
import net.tiew.operationWild.entity.config.IOWTamable;
import net.tiew.operationWild.entity.config.OWEntityConfig;
import net.tiew.operationWild.entity.goals.abyss.HullLureGoal;
import net.tiew.operationWild.entity.goals.global.OWAttackGoal;
import net.tiew.operationWild.entity.goals.global.OWRoamSwimGoal;
import net.tiew.operationWild.entity.misc.SeaCrawlerEntity;
import net.tiew.operationWild.entity.misc.Submarine;
import net.tiew.operationWild.entity.skin.OWSkinFx;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.List;

public abstract class AbyssPredatorEntity extends OWWaterEntity implements IOWEntity, IOWTamable {
    // ==================================================
    //              CONSTANTES PRINCIPALES
    // ==================================================

    public static final int DEFAULT_SKIN_INDEX = 0;
    public static final int DRIFT_LEVELS = 3;

    private static final int ABYSS_MAX_DEPTH = 400;
    private static final int SPAWN_MIN_DEPTH = 3;
    private static final double MODEL_ORIGIN_Y = 1.501;
    private static final float AIR_PITCH_LIMIT = 65f;
    private static final int AIR_LOSS_OUT_OF_WATER = 2;
    private static final int AIR_GAIN_IN_WATER = 6;
    private static final int DRY_OUT_DAMAGE_INTERVAL = 20;
    private static final float DRY_OUT_DAMAGE = 1f;
    private static final float DRIFT_HOLD = 1.7f;
    private static final float DRIFT_STIFF = 0.13f;
    private static final float DRIFT_DAMP = 0.42f;
    private static final float DRIFT_LIMIT = 2f;
    private static final float DRIFT_MAX_STEP = 0.22f;
    private static final float RUN_BLEND_RATE = 0.1f;
    private static final float HUNT_BLEND_RATE = 0.12f;
    private static final float GESTURE_BLEND_RATE = 0.1f;
    private static final float FLOP_BLEND_RATE = 0.2f;
    private static final float GESTURE_STILL_SPEED = 0.35f;
    private static final int GESTURE_MIN_DELAY = 260;
    private static final int GESTURE_SPREAD = 420;
    private static final int GESTURE_FADE_TICKS = 10;
    private static final double SPLASH_MIN_SPEED = 0.18;

    private static final EntityDataAccessor<Boolean> HUNTING = SynchedEntityData.defineId(AbyssPredatorEntity.class, EntityDataSerializers.BOOLEAN);

    // ==================================================
    //             COMPTEURS ET ANIMATIONS
    // ==================================================

    public final AnimationState gestureAnimationState = new AnimationState();
    public final AnimationState flopAnimationState = new AnimationState();

    private int gestureCooldown = GESTURE_MIN_DELAY;
    private int gestureTicks = 0;

    // ==================================================
    //                VARIABLES PROPRES
    // ==================================================

    public volatile Matrix4f boneMatrix = null;
    public volatile Matrix4f jawMatrix = null;

    private int dryOutTicks = 0;
    private boolean rushing = false;
    private boolean sedatedOnLand = false;

    private float runBlend, runBlendO;
    private float huntBlend, huntBlendO;
    private float gestureBlend, gestureBlendO;
    private float flopBlend, flopBlendO;
    private float airPitch, airPitchO;
    private float swimCycle, swimCycleO;
    private final float[][] drift = new float[DRIFT_LEVELS][2];
    private final float[][] driftO = new float[DRIFT_LEVELS][2];
    private final float[][] driftVelocity = new float[DRIFT_LEVELS][2];
    private float driftYawO = Float.NaN;
    private float driftPitchO = 0f;
    private boolean clientWasInWater = true;
    private double clientRise = 0.0;

    // ==================================================
    //            INTELLIGENCE ARTIFICIELLE
    // ==================================================

    protected AbyssPredatorEntity(EntityType<? extends TamableAnimal> entityType, Level level, float scale, int maxSleepBar, int sleepBarDownSpeed) {
        super(entityType, level, scale, maxSleepBar, sleepBarDownSpeed);
        this.moveControl = new OWSwimMoveControl(this);
        this.setPathfindingMalus(PathType.WATER, 0.0F);
        this.lookControl = new SmoothSwimmingLookControl(this, 10);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();

        this.goalSelector.addGoal(0, new TryFindWaterGoal(this));
        this.goalSelector.addGoal(2, new BiteGoal());
        this.goalSelector.addGoal(3, new HullLureGoal(this, hullSenses()));
        this.goalSelector.addGoal(8, new OWRoamSwimGoal(this, 1.0D, 10, 14, 6) {
            @Override
            public boolean canUse() {
                return canRoam() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return canRoam() && super.canContinueToUse();
            }
        });
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(HUNTING, false);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new WaterBoundPathNavigation(this, level);
    }

    protected boolean canRoam() {
        return true;
    }

    // ==================================================
    //               MÉTHODES PRINCIPALES
    // ==================================================

    protected abstract HullLureGoal.Senses hullSenses();

    protected abstract double biteReach();

    protected abstract int biteCooldown();

    protected abstract Vector3f jawInHead();

    protected abstract Vector3f restJaw();

    protected abstract float swimCycleTicks();

    protected abstract float swimFastCycleTicks();

    protected abstract int gestureLength();

    protected abstract float driftMaxAngle(int level);

    @Override
    public boolean usesAggressiveTaming() {
        return true;
    }

    @Override
    public boolean hasSedationAnimations() {
        return true;
    }

    @Override
    public List<EntityType<?>> getValidTamingProjectiles() {
        return List.of(OWEntityRegistry.TRANQUILIZER_ARROW.get(), OWEntityRegistry.TRANQUILIZER_WOODEN_STINGER.get(),
                OWEntityRegistry.SLINGSHOT_PROJECTILE.get(), OWEntityRegistry.TRANQUILIZER_DART.get());
    }

    @Override
    public float sedatedFleeSpeed() {
        return this.getSwimSpeed();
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
    protected boolean canLean() {
        return super.canLean() && !this.isKnockedOut();
    }

    @Override
    public Matrix4f riderBoneMatrix() {
        return this.boneMatrix;
    }

    @Override
    public float getScale() {
        return super.getScale() <= 0 ? 1f : super.getScale();
    }

    @Override
    public int getMaxAirSupply() {
        return 300;
    }

    @Override
    protected int increaseAirSupply(int currentAir) {
        return currentAir;
    }

    @Override
    public int getMaxDepth() {
        return ABYSS_MAX_DEPTH;
    }

    @Override
    public float getSwimSpeed() {
        return this.getSpeed() * 11;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    public void playStepSound(BlockPos blockPos, BlockState blockState) {
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    // ==================================================
    //             CORPS DU FONCTIONNEMENT
    // ==================================================

    @Override
    public void tick() {
        super.tick();

        // ------------ FONCTIONNEMENT GLOBAL ------------

        setTamingPercentage(this.foodGiven, this.foodWanted);
        if (this.isInResurrection()) this.setSleeping(true);

        // ------------ FONCTIONNEMENT PROPRE ------------

        if (this.level().isClientSide()) {
            tickClientBlends();
            tickClientDrift();
            tickClientWater();
            setupAnimationState();
            return;
        }

        boolean hunting = this.getTarget() != null;
        if (hunting != isHunting()) this.entityData.set(HUNTING, hunting);
        if (!this.isVehicle()) this.setRunning(hunting || this.rushing || this.getState() == 2);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide()) return;

        if (this.isInWater()) {
            this.dryOutTicks = 0;
            if (this.getAirSupply() < this.getMaxAirSupply()) {
                this.setAirSupply(Math.min(this.getAirSupply() + AIR_GAIN_IN_WATER, this.getMaxAirSupply()));
            }
            return;
        }

        int air = this.getAirSupply() - AIR_LOSS_OUT_OF_WATER;
        if (air > 0) {
            this.setAirSupply(air);
            this.dryOutTicks = 0;
            return;
        }
        this.setAirSupply(0);
        if (++this.dryOutTicks >= DRY_OUT_DAMAGE_INTERVAL) {
            this.dryOutTicks = 0;
            this.hurt(this.damageSources().dryOut(), DRY_OUT_DAMAGE);
        }
    }

    public boolean huntsHull(Submarine submarine) {
        return !(submarine instanceof SeaCrawlerEntity) && submarine.isAlive() && submarine.isInWater()
                && !submarine.isPassenger() && !submarine.isHiddenFrom(this);
    }

    private @Nullable LivingEntity resolvePrey(LivingEntity target) {
        if (target.getRootVehicle() instanceof Submarine submarine) {
            if (!huntsHull(submarine)) return null;
            boolean noticed = target == submarine || this.isTame() || target == this.getLastHurtByMob()
                    || this.distanceTo(submarine) <= hullSenses().rangeTo(submarine);
            return noticed ? submarine : null;
        }
        return this.isTame() || target.isInWater() ? target : null;
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        super.setTarget(target == null ? null : resolvePrey(target));
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        return super.canAttack(target) && resolvePrey(target) != null;
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        if (!this.isTame()) {
            if (entity instanceof SeaCrawlerEntity) return true;
            if (entity.getClass() == this.getClass() && !((AbyssPredatorEntity) entity).isTame()) return true;
        }
        return super.isAlliedTo(entity);
    }

    @Override
    public boolean canStartCombo() {
        return super.canStartCombo() && !isStranded();
    }

    @Override
    public void setCombo(boolean isCombo, int numberOfAttacks) {
        if (isCombo && !canStartCombo()) return;
        super.setCombo(isCombo, numberOfAttacks);
    }

    @Override
    public void applyComboModification(int timeToHit) {
        super.applyComboModification(timeToHit);
        if (attackTimer != timeToHit || !(this.level() instanceof net.minecraft.server.level.ServerLevel level)) return;

        boolean finisher = this.getComboAttack() == 3;
        Vec3 jaw = jawPosition();
        level.sendParticles(OWSkinFx.tint(this, ParticleTypes.BUBBLE), jaw.x, jaw.y, jaw.z, finisher ? 18 : 9, 0.3, 0.3, 0.3, 0.1);
        level.playSound(null, jaw.x, jaw.y, jaw.z, SoundEvents.FOX_BITE, SoundSource.NEUTRAL, 0.9f,
                (finisher ? 0.7f : 0.95f + this.random.nextFloat() * 0.1f) * this.getVoicePitch());
    }

    @Override
    public boolean hurt(DamageSource damageSource, float amount) {
        boolean hurt = super.hurt(damageSource, amount);
        if (hurt && !this.level().isClientSide() && !this.isTame() && this.isSitting()) this.setSitting(false);
        return hurt;
    }

    // ------------ RENDU CÔTÉ CLIENT ------------

    private void tickClientBlends() {
        runBlendO = runBlend;
        runBlend = Mth.approach(runBlend, this.isRunning() || this.getState() == 2 ? 1f : 0f, RUN_BLEND_RATE);

        huntBlendO = huntBlend;
        huntBlend = Mth.approach(huntBlend, isHunting() ? 1f : 0f, HUNT_BLEND_RATE);

        swimCycleO = swimCycle;
        swimCycle += Mth.lerp(runBlend, 1f / swimCycleTicks(), 1f / swimFastCycleTicks());
        if (swimCycle >= 2f) {
            swimCycle -= 2f;
            swimCycleO -= 2f;
        }

        tickGesture();

        flopBlendO = flopBlend;
        flopBlend = Mth.approach(flopBlend, isStranded() && !this.isKnockedOut() && !this.isSitting() ? 1f : 0f, FLOP_BLEND_RATE);

        if (!this.isKnockedOut()) this.sedatedOnLand = !this.isInWater();

        double dx = this.getX() - this.xOld;
        double dy = this.getY() - this.yOld;
        double dz = this.getZ() - this.zOld;
        double speed = Math.min(Math.sqrt(dx * dx + dy * dy + dz * dz), 2.0);

        airPitchO = airPitch;
        boolean flying = !this.isInWater() && !this.onGround() && speed > 0.1 && !this.isKnockedOut();
        float wanted = flying ? Mth.clamp((float) Math.toDegrees(Math.atan2(-dy, Math.sqrt(dx * dx + dz * dz))), -AIR_PITCH_LIMIT, AIR_PITCH_LIMIT) : 0f;
        airPitch += (wanted - airPitch) * (flying ? 0.3f : 0.2f);
    }

    private void tickGesture() {
        boolean calm = this.isInWater() && !this.isVehicle() && !isHunting() && !this.isKnockedOut() && !this.isSitting()
                && !this.isCombo() && this.walkAnimation.speed() < GESTURE_STILL_SPEED;
        if (gestureTicks > 0) {
            gestureTicks = calm ? gestureTicks - 1 : Math.min(gestureTicks - 1, GESTURE_FADE_TICKS);
        } else if (calm && --gestureCooldown <= 0) {
            gestureTicks = gestureLength();
            gestureCooldown = GESTURE_MIN_DELAY + this.random.nextInt(GESTURE_SPREAD);
            this.gestureAnimationState.start(this.tickCount);
        }
        gestureBlendO = gestureBlend;
        gestureBlend = Mth.approach(gestureBlend, gestureTicks > GESTURE_FADE_TICKS ? 1f : 0f, GESTURE_BLEND_RATE);
        if (gestureTicks <= 0 && gestureBlend <= 0f) this.gestureAnimationState.stop();
    }

    private static float softLimit(float angle, float limit) {
        return limit * (float) Math.tanh(angle / limit);
    }

    private void tickClientDrift() {
        float yaw = this.yBodyRot;
        float pitch = this.getRidePitch(1f);
        float stepYaw = 0f;
        float stepPitch = 0f;
        if (!Float.isNaN(this.driftYawO)) {
            stepYaw = Mth.clamp(Mth.wrapDegrees(yaw - this.driftYawO) * Mth.DEG_TO_RAD, -DRIFT_MAX_STEP, DRIFT_MAX_STEP);
            stepPitch = Mth.clamp((pitch - this.driftPitchO) * Mth.DEG_TO_RAD, -DRIFT_MAX_STEP, DRIFT_MAX_STEP);
        }
        this.driftYawO = yaw;
        this.driftPitchO = pitch;

        float parentPitch = 0f;
        float parentYaw = 0f;
        for (int i = 0; i < DRIFT_LEVELS; i++) {
            float[] angle = this.drift[i];
            float[] velocity = this.driftVelocity[i];
            this.driftO[i][0] = angle[0];
            this.driftO[i][1] = angle[1];
            angle[0] -= stepPitch * DRIFT_HOLD;
            angle[1] -= stepYaw * DRIFT_HOLD;
            velocity[0] = velocity[0] * (1f - DRIFT_DAMP) + (parentPitch - angle[0]) * DRIFT_STIFF;
            velocity[1] = velocity[1] * (1f - DRIFT_DAMP) + (parentYaw - angle[1]) * DRIFT_STIFF;
            angle[0] = Mth.clamp(angle[0] + velocity[0], -DRIFT_LIMIT, DRIFT_LIMIT);
            angle[1] = Mth.clamp(angle[1] + velocity[1], -DRIFT_LIMIT, DRIFT_LIMIT);
            parentPitch = angle[0];
            parentYaw = angle[1];
        }
    }

    private void tickClientWater() {
        boolean inWater = this.isInWater();
        double rise = this.getY() - this.yOld;
        if (inWater != clientWasInWater && this.tickCount > 5) {
            double force = Math.max(Math.abs(rise), Math.abs(clientRise));
            if (force > SPLASH_MIN_SPEED) splashSurface(inWater, (float) Math.min(1.0, force / 0.6));
        }
        clientWasInWater = inWater;
        clientRise = rise;
    }

    private void splashSurface(boolean entering, float force) {
        double surface = surfaceY();
        double size = this.getBbWidth() / 1.9;
        int count = (int) ((30 + 60 * force) * size);
        for (int i = 0; i < count; i++) {
            double angle = this.random.nextDouble() * Math.PI * 2.0;
            double distance = (0.4 + this.random.nextDouble() * 1.7) * size;
            double x = this.getX() + Math.cos(angle) * distance;
            double z = this.getZ() + Math.sin(angle) * distance;
            double lift = (0.15 + this.random.nextDouble() * 0.4) * force;
            this.level().addParticle(OWSkinFx.tint(this, ParticleTypes.SPLASH), x, surface + 0.1, z, Math.cos(angle) * 0.2, lift, Math.sin(angle) * 0.2);
            if (entering && i % 2 == 0) this.level().addParticle(OWSkinFx.tint(this, ParticleTypes.BUBBLE), x, surface - 0.4 - this.random.nextDouble(), z, 0, -0.15, 0);
        }
        this.level().playLocalSound(this.getX(), surface, this.getZ(), entering ? SoundEvents.PLAYER_SPLASH_HIGH_SPEED : SoundEvents.DOLPHIN_JUMP,
                SoundSource.NEUTRAL, (0.5f + 0.5f * force) * (float) size, 0.8f + this.random.nextFloat() * 0.2f, false);
    }

    private double surfaceY() {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = Mth.floor(this.getY()) + 2; y >= Mth.floor(this.getY()) - 4; y--) {
            pos.set(this.getBlockX(), y, this.getBlockZ());
            if (this.level().getFluidState(pos).is(FluidTags.WATER)) return y + this.level().getFluidState(pos).getHeight(this.level(), pos);
        }
        return this.getY();
    }

    public Vec3 jawPosition() {
        Matrix4f jaw = this.level().isClientSide() ? this.jawMatrix : null;
        return modelToWorld(jaw != null ? jaw.transformPosition(new Vector3f(jawInHead())) : new Vector3f(restJaw()));
    }

    public Vec3 modelToWorld(Vector3f model) {
        return modelToWorld(model, this.position(), this.yBodyRot);
    }

    protected Vec3 modelToWorld(Vector3f model, Vec3 origin, float bodyYaw) {
        double scale = this.modelRenderScale();
        double yaw = Math.toRadians(bodyYaw);
        double cos = Math.cos(yaw);
        double sin = Math.sin(yaw);
        return origin.add((model.x * cos + model.z * sin) * scale, (MODEL_ORIGIN_Y - model.y) * scale, (model.x * sin - model.z * cos) * scale);
    }

    protected double modelHeight(float modelY) {
        return (MODEL_ORIGIN_Y - modelY) * this.modelRenderScale();
    }

    protected void rollNaturalAttributes(double health, double damage, double speed) {
        this.setRandomAttributes(this, health, damage, speed);
        this.setBaseHealth((float) health * 1.3f);
        this.setBaseDamage((float) damage);
        this.setBaseSpeed((float) speed);
        this.setHealth(this.getMaxHealth());
    }

    public static boolean checkAbyssSpawnRules(EntityType<? extends Animal> type, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return isOpenWaterSpawn(level, pos, SPAWN_MIN_DEPTH);
    }

    @Override
    public boolean checkSpawnRules(LevelAccessor level, MobSpawnType spawnType) {
        return true;
    }

    // ==================================================
    //                    ANIMATIONS
    // ==================================================

    private void setupAnimationState() {
        createIdleAnimation(true);
        createSitAnimation(true);
        if (flopBlend > 0f) this.flopAnimationState.startIfStopped(this.tickCount);
        else this.flopAnimationState.stop();
        setupComboAnimations();
    }

    protected abstract int comboAnimationTicks(int comboNumber);

    private void setupComboAnimations() {
        attack1ComboTimer = tickComboAnimation(1, attack1Combo, attack1ComboTimer, comboAnimationTicks(1), this.isCombo(1));
        attack2ComboTimer = tickComboAnimation(2, attack2Combo, attack2ComboTimer, comboAnimationTicks(2), this.isCombo(2));
        attack3ComboTimer = tickComboAnimation(3, attack3Combo, attack3ComboTimer, comboAnimationTicks(3), this.isCombo(3));
    }

    public float swimCycle(float partialTick) { return Mth.positiveModulo(Mth.lerp(partialTick, swimCycleO, swimCycle), 2f); }

    public float runBlend(float partialTick) { return Mth.lerp(partialTick, runBlendO, runBlend); }

    public float huntBlend(float partialTick) { return Mth.lerp(partialTick, huntBlendO, huntBlend); }

    public float gestureBlend(float partialTick) { return Mth.lerp(partialTick, gestureBlendO, gestureBlend); }

    public float flopBlend(float partialTick) { return Mth.lerp(partialTick, flopBlendO, flopBlend); }

    public float airPitch(float partialTick) { return Mth.lerp(partialTick, airPitchO, airPitch); }

    public float driftPitch(int level, float partialTick) { return softLimit(Mth.lerp(partialTick, driftO[level][0], drift[level][0]), driftMaxAngle(level)); }

    public float driftYaw(int level, float partialTick) { return softLimit(Mth.lerp(partialTick, driftO[level][1], drift[level][1]), driftMaxAngle(level)); }

    // ==================================================
    //                    ACCESSEURS
    // ==================================================

    public boolean isHunting() { return this.entityData.get(HUNTING); }

    public void setRushing(boolean rushing) { this.rushing = rushing; }

    public boolean isSedatedOnLand() { return this.sedatedOnLand; }

    public boolean isStranded() { return !this.isInWater() && this.onGround(); }

    // ==================================================
    //               DONNÉES SAUVEGARDÉES
    // ==================================================

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("foodGiven", this.foodGiven);
        tag.putInt("foodWanted", this.foodWanted);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.foodGiven = tag.getInt("foodGiven");
        this.foodWanted = tag.getInt("foodWanted");
        if (this.getSkinIndex() != 0) { this.nbtRestoring = true; this.changeSkin(this.getSkinIndex(), false); this.nbtRestoring = false; }
    }

    @Override
    protected int getDefaultSkinIndex() { return DEFAULT_SKIN_INDEX; }

    private class BiteGoal extends OWAttackGoal {

        private BiteGoal() {
            super(AbyssPredatorEntity.this, AbyssPredatorEntity.this.getSpeed() * 11f, AbyssPredatorEntity.this.biteCooldown(), AbyssPredatorEntity.this.biteReach(), false);
        }

        @Override
        public boolean canUse() {
            return canHunt() && super.canUse();
        }

        @Override
        public boolean canContinueToUse() {
            if (!canHunt()) return false;
            LivingEntity target = getTarget();
            if (target != null && target.isAlive() && canReach(target)) return true;
            return super.canContinueToUse();
        }

        @Override
        public void tick() {
            super.tick();
            LivingEntity target = getTarget();
            if (target == null || this.ticksUntilNextAttack > 0 || !canReach(target) || !getSensing().hasLineOfSight(target)) return;
            this.performAttack(target);
            this.ticksUntilNextAttack = this.attackCooldown;
        }

        private boolean canReach(LivingEntity target) {
            double margin = this.attackRange - getBbWidth() * 0.5;
            return getBoundingBox().inflate(margin).intersects(target.getBoundingBox());
        }

        private boolean canHunt() {
            return isInWater() && !isVehicle() && !isSitting() && !isKnockedOut() && !isSedatedFleeing();
        }
    }
}
