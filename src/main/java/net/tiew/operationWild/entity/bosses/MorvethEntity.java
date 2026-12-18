package net.tiew.operationWild.entity.bosses;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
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
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import org.jetbrains.annotations.Nullable;

public class MorvethEntity extends OWBossEntity {

    public static final double ARENA_RADIUS = 32.0;
    public static final int SPAWN_TICKS = 140;
    public static final int DEATH_TICKS = 110;

    private static final byte EVENT_TWITCH = 100;
    private static final byte EVENT_TASTE_AIR = 101;
    private static final byte EVENT_GROOM = 102;
    private static final int[] AMBIENT_TICKS = {54, 80, 90};

    private static final EntityDataAccessor<Integer> DATA_SPAWN_TICKS = SynchedEntityData.defineId(MorvethEntity.class, EntityDataSerializers.INT);

    public final AnimationState spawnAnimationState = new AnimationState();
    public final AnimationState deathAnimationState = new AnimationState();
    public final AnimationState hurtAnimationState = new AnimationState();
    public final AnimationState twitchAnimationState = new AnimationState();
    public final AnimationState tasteAirAnimationState = new AnimationState();
    public final AnimationState groomAnimationState = new AnimationState();

    private int dyingTicks;
    private int ambientCooldown = 200;
    private int ambientTicks;

    public MorvethEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 600.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.2D)
                .add(Attributes.FOLLOW_RANGE, 48.0D)
                .add(Attributes.ATTACK_DAMAGE, 14.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ARMOR, 8.0D)
                .add(Attributes.STEP_HEIGHT, 1.5D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 24.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_SPAWN_TICKS, 0);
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
            int spawnTicks = getSpawnTicks();
            if (spawnTicks > 0 && !this.spawnAnimationState.isStarted()) {
                this.spawnAnimationState.start(this.tickCount - (SPAWN_TICKS - spawnTicks));
            }
            return;
        }
        if (isEmerging()) {
            this.entityData.set(DATA_SPAWN_TICKS, getSpawnTicks() - 1);
            return;
        }
        if (this.ambientTicks > 0) {
            this.ambientTicks--;
            return;
        }
        if (!isAlive() || --this.ambientCooldown > 0) return;
        if (this.getTarget() != null || !this.getNavigation().isDone() || this.getDeltaMovement().horizontalDistanceSqr() > 1.0E-4) {
            this.ambientCooldown = 40;
            return;
        }
        int pick = this.random.nextInt(3);
        this.ambientTicks = AMBIENT_TICKS[pick];
        this.ambientCooldown = 300 + this.random.nextInt(400);
        this.level().broadcastEntityEvent(this, (byte) (EVENT_TWITCH + pick));
    }

    @Override
    public void handleEntityEvent(byte id) {
        switch (id) {
            case EVENT_TWITCH -> playAmbient(this.twitchAnimationState);
            case EVENT_TASTE_AIR -> playAmbient(this.tasteAirAnimationState);
            case EVENT_GROOM -> playAmbient(this.groomAnimationState);
            default -> super.handleEntityEvent(id);
        }
    }

    private void playAmbient(AnimationState state) {
        stopAmbient();
        state.start(this.tickCount);
    }

    private void stopAmbient() {
        this.twitchAnimationState.stop();
        this.tasteAirAnimationState.stop();
        this.groomAnimationState.stop();
    }

    @Override
    public void handleDamageEvent(DamageSource source) {
        super.handleDamageEvent(source);
        if (!isAlive() || isEmerging()) return;
        stopAmbient();
        this.hurtAnimationState.start(this.tickCount);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isEmerging() && !isKillCommand(source)) return false;
        boolean hurt = super.hurt(source, amount);
        if (hurt && !this.level().isClientSide) this.ambientTicks = 0;
        return hurt;
    }

    @Override
    public boolean isImmobile() {
        return super.isImmobile() || isEmerging() || this.ambientTicks > 0;
    }

    @Override
    protected void tickDeath() {
        this.dyingTicks++;
        if (this.level().isClientSide) {
            if (!this.deathAnimationState.isStarted()) {
                stopAmbient();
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
