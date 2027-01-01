package net.tiew.operationWild.entity.misc;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.animals.terrestrial.TigerEntity;
import net.tiew.operationWild.quests.story.temple.OWTempleRuns;

import java.util.List;

public class TempleTigerEntity extends TigerEntity {

    private static final float SCALE = 1.5F;
    private static final double HEALTH = 260.0;
    private static final double DAMAGE = 11.0;
    private static final double SPEED = 0.23;
    private static final double RAGE_SPEED = 0.29;
    private static final double RAGE_DAMAGE = 14.0;
    private static final float RAGE_THRESHOLD = 0.5F;
    private static final int ROAR_INTERVAL = 320;
    private static final double ROAR_RADIUS = 9.0;
    private static final int LEAP_INTERVAL = 110;
    private static final double LEAP_MIN = 6.0;
    private static final double LEAP_MAX = 18.0;
    private static final float REST_HEAL = 0.05F;

    private final ServerBossEvent bossBar = new ServerBossEvent(Component.empty(), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_6);
    private boolean raging;
    private int roarTicks = ROAR_INTERVAL / 2;
    private int leapTicks = LEAP_INTERVAL;

    public TempleTigerEntity(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level, 1.0F, TigerEntity.MAX_SOMNOLENCE, TigerEntity.SOMNOLENCE_LOSS_INTERVAL);
    }

    public void prepare() {
        ServerLevel level = (ServerLevel) this.level();
        this.finalizeSpawn(level, level.getCurrentDifficultyAt(this.blockPosition()), MobSpawnType.EVENT, null);
        this.setScale(SCALE);
        base(Attributes.MAX_HEALTH, HEALTH);
        base(Attributes.ATTACK_DAMAGE, DAMAGE);
        base(Attributes.MOVEMENT_SPEED, SPEED);
        base(Attributes.FOLLOW_RANGE, 64.0);
        base(Attributes.KNOCKBACK_RESISTANCE, 0.9);
        this.setHealth(this.getMaxHealth());
        this.setPersistenceRequired();
    }

    private void base(Holder<Attribute> attribute, double value) {
        AttributeInstance instance = this.getAttribute(attribute);
        if (instance != null) instance.setBaseValue(value);
    }

    public void hunt(ServerPlayer player) {
        if (this.getTarget() == player) return;
        this.setNap(false);
        this.setSleeping(false);
        this.setLastHurtByMob(player);
        this.setTarget(player);
    }

    public void retreat(BlockPos lair) {
        this.setTarget(null);
        this.setLastHurtByMob(null);
        if (this.tickCount % 20 != 0) return;
        this.heal(this.getMaxHealth() * REST_HEAL);
        if (!this.blockPosition().closerThan(lair, 6.0)) this.getNavigation().moveTo(lair.getX() + 0.5, lair.getY(), lair.getZ() + 0.5, 1.4);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel level) || !this.isAlive()) return;
        this.bossBar.setName(this.getDisplayName());
        this.bossBar.setProgress(this.getHealth() / this.getMaxHealth());
        LivingEntity target = this.getTarget();
        if (target == null) return;
        if (!this.raging && this.getHealth() < this.getMaxHealth() * RAGE_THRESHOLD) enrage(level);
        if (--this.roarTicks <= 0 && this.distanceTo(target) < ROAR_RADIUS) roar(level);
        if (--this.leapTicks <= 0) leap(level, target);
        if (this.raging && this.tickCount % 5 == 0) {
            level.sendParticles(ParticleTypes.CRIMSON_SPORE, this.getX(), this.getY() + 1.4, this.getZ(), 4, 0.9, 0.6, 0.9, 0.02);
        }
    }

    private void enrage(ServerLevel level) {
        this.raging = true;
        base(Attributes.MOVEMENT_SPEED, RAGE_SPEED);
        base(Attributes.ATTACK_DAMAGE, RAGE_DAMAGE);
        this.bossBar.setOverlay(BossEvent.BossBarOverlay.NOTCHED_12);
        roar(level);
    }

    private void roar(ServerLevel level) {
        this.roarTicks = this.raging ? ROAR_INTERVAL / 2 : ROAR_INTERVAL;
        this.getNavigation().stop();
        level.playSound(null, this.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 2.5F, 0.75F);
        level.sendParticles(ParticleTypes.SONIC_BOOM, this.getX(), this.getY() + 1.5, this.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
        for (LivingEntity near : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(ROAR_RADIUS), entity -> entity != this && entity.isAlive())) {
            Vec3 away = near.position().subtract(this.position()).multiply(1.0, 0.0, 1.0).normalize().scale(1.1);
            near.push(away.x, 0.35, away.z);
            near.hurtMarked = true;
            near.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1));
        }
    }

    private void leap(ServerLevel level, LivingEntity target) {
        double distance = this.distanceTo(target);
        if (!this.onGround() || distance < LEAP_MIN || distance > LEAP_MAX || !this.hasLineOfSight(target)) return;
        this.leapTicks = this.raging ? LEAP_INTERVAL / 2 : LEAP_INTERVAL;
        Vec3 way = target.position().subtract(this.position());
        double push = Math.min(1.75, 0.35 + distance * 0.1);
        Vec3 flat = way.multiply(1.0, 0.0, 1.0).normalize().scale(push);
        this.setDeltaMovement(flat.x, 0.5 + Math.max(0.0, way.y) * 0.08, flat.z);
        this.hasImpulse = true;
        level.playSound(null, this.blockPosition(), SoundEvents.RAVAGER_ATTACK, SoundSource.HOSTILE, 1.6F, 0.8F);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        this.bossBar.removeAllPlayers();
        if (this.level() instanceof ServerLevel level) OWTempleRuns.tigerSlain(level);
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossBar.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossBar.removePlayer(player);
    }

    @Override
    public List<EntityType<?>> getValidTamingProjectiles() {
        return List.of();
    }

    @Override
    public void setTame(boolean tame, Player player) {
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    @Override
    public boolean shouldDropSoulOnDeath() {
        return false;
    }

    @Override
    public boolean isAlliedTo(Entity entity) {
        return entity == this;
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        return InteractionResult.PASS;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("TempleRage", this.raging);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.raging = tag.getBoolean("TempleRage");
    }
}
