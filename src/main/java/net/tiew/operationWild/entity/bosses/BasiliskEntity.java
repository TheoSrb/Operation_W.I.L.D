package net.tiew.operationWild.entity.bosses;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class BasiliskEntity extends OWBossEntity {

    public static final double ARENA_RADIUS = 28.0;
    public static final int EMERGE_TICKS = 180;
    public static final int ROAR_TICK = 124;
    public static final int DEATH_TICKS = 140;

    private static final EntityDataAccessor<Integer> DATA_EMERGE_TICKS = SynchedEntityData.defineId(BasiliskEntity.class, EntityDataSerializers.INT);

    public final AnimationState emergeAnimationState = new AnimationState();
    public final AnimationState deathAnimationState = new AnimationState();

    private boolean staged;
    private int dyingTicks;

    public BasiliskEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 400.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.24D)
                .add(Attributes.FOLLOW_RANGE, 40.0D)
                .add(Attributes.ATTACK_DAMAGE, 12.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ARMOR, 6.0D)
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
        builder.define(DATA_EMERGE_TICKS, 0);
    }

    @Override
    public double arenaRadius() {
        return ARENA_RADIUS;
    }

    public void stage() {
        this.staged = true;
        this.setNoAi(true);
        this.setNoGravity(true);
        this.setInvulnerable(true);
    }

    public void emerge() {
        this.entityData.set(DATA_EMERGE_TICKS, EMERGE_TICKS);
    }

    public boolean isEmerging() {
        return this.entityData.get(DATA_EMERGE_TICKS) > 0;
    }

    public boolean isWaitingToEmerge() {
        return isEmerging() && !this.emergeAnimationState.isStarted();
    }

    @Override
    public boolean shouldBeSaved() {
        return !this.staged && super.shouldBeSaved();
    }

    @Override
    public void tick() {
        super.tick();
        int emerging = this.entityData.get(DATA_EMERGE_TICKS);
        if (emerging <= 0) return;
        if (!this.level().isClientSide) {
            this.entityData.set(DATA_EMERGE_TICKS, emerging - 1);
        } else if (emerging > 10 && !this.emergeAnimationState.isStarted()) {
            this.emergeAnimationState.start(this.tickCount - (EMERGE_TICKS - emerging));
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return (!isEmerging() || isKillCommand(source)) && super.hurt(source, amount);
    }

    @Override
    public boolean isImmobile() {
        return super.isImmobile() || isEmerging();
    }

    @Override
    protected void tickDeath() {
        this.dyingTicks++;
        if (this.level().isClientSide) {
            this.deathAnimationState.startIfStopped(this.tickCount);
        } else if (this.dyingTicks >= DEATH_TICKS && !this.isRemoved()) {
            this.level().broadcastEntityEvent(this, (byte) 60);
            this.remove(RemovalReason.KILLED);
        }
    }
}
