package net.tiew.operationWild.entity.bosses;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsTargetGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

public class MayaGuardianEntity extends OWBossEntity {

    public static final double ARENA_RADIUS = 32.0;
    public static final int SPAWN_TICKS = 110;
    public static final int DEATH_TICKS = 100;
    private static final double RUN_SPEED_MODIFIER = 2.0;

    private static final EntityDataAccessor<Integer> DATA_SPAWN_TICKS = SynchedEntityData.defineId(MayaGuardianEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DATA_RUNNING = SynchedEntityData.defineId(MayaGuardianEntity.class, EntityDataSerializers.BOOLEAN);

    public final AnimationState spawnAnimationState = new AnimationState();
    public final AnimationState deathAnimationState = new AnimationState();
    public final AnimationState hurtAnimationState = new AnimationState();

    private float runBlend;
    private float runBlendO;
    private int dyingTicks;

    public MayaGuardianEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 800.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.2D)
                .add(Attributes.FOLLOW_RANGE, 48.0D)
                .add(Attributes.ATTACK_DAMAGE, 18.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ARMOR, 12.0D)
                .add(Attributes.STEP_HEIGHT, 1.5D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MoveTowardsTargetGoal(this, RUN_SPEED_MODIFIER, 48.0F));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 24.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SPAWN_TICKS, 0);
        builder.define(DATA_RUNNING, false);
    }

    @Override
    public double arenaRadius() {
        return ARENA_RADIUS;
    }

    public int getSpawnTicks() {
        return this.entityData.get(DATA_SPAWN_TICKS);
    }

    public boolean isEmerging() {
        return getSpawnTicks() > 0;
    }

    public boolean isRunning() {
        return this.entityData.get(DATA_RUNNING);
    }

    public float runBlend(float partialTick) {
        return Mth.lerp(partialTick, this.runBlendO, this.runBlend);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, @Nullable SpawnGroupData data) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, spawnType, data);
        this.entityData.set(DATA_SPAWN_TICKS, SPAWN_TICKS);
        return result;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            this.runBlendO = this.runBlend;
            this.runBlend = Mth.approach(this.runBlend, isRunning() ? 1f : 0f, 0.1f);
            int spawnTicks = getSpawnTicks();
            if (spawnTicks > 0 && !this.spawnAnimationState.isStarted()) {
                this.spawnAnimationState.start(this.tickCount - (SPAWN_TICKS - spawnTicks));
            }
            return;
        }
        if (isEmerging()) {
            this.entityData.set(DATA_SPAWN_TICKS, getSpawnTicks() - 1);
        }
        boolean running = !isEmerging() && this.getNavigation().isInProgress() && this.getMoveControl().getSpeedModifier() > 1.5;
        if (running != isRunning()) this.entityData.set(DATA_RUNNING, running);
    }

    @Override
    public void handleDamageEvent(DamageSource source) {
        super.handleDamageEvent(source);
        if (!isAlive() || isEmerging()) return;
        this.hurtAnimationState.start(this.tickCount);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isEmerging() && !isKillCommand(source)) return false;
        return super.hurt(source, amount);
    }

    @Override
    public boolean isImmobile() {
        return super.isImmobile() || isEmerging();
    }

    @Override
    protected void tickDeath() {
        this.dyingTicks++;
        if (this.level().isClientSide) {
            if (!this.deathAnimationState.isStarted()) {
                this.hurtAnimationState.stop();
                this.spawnAnimationState.stop();
                this.deathAnimationState.start(this.tickCount);
            }
            return;
        }
        if (this.dyingTicks >= DEATH_TICKS && !this.isRemoved()) {
            this.level().broadcastEntityEvent(this, (byte) 60);
            this.remove(RemovalReason.KILLED);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("SpawnTicks", getSpawnTicks());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(DATA_SPAWN_TICKS, tag.getInt("SpawnTicks"));
    }
}
