package net.tiew.operationWild.entity.misc;

import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import net.tiew.operationWild.advancements.OWAdvancements;
import net.tiew.operationWild.advancements.OWAdvancementAwards;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.entity.bosses.OWBossEntity;
import net.tiew.operationWild.entity.passives.OWAllies;
import net.tiew.operationWild.item.custom.PrimitiveLassoItem;
import net.tiew.operationWild.sound.OWSounds;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PrimitiveLassoEntity extends Projectile {

    public static final double GRIP_HEIGHT = 0.62;

    private static final double MIN_SPEED = 0.85;
    private static final double EXTRA_SPEED = 0.65;
    private static final double MIN_RANGE = 8.0;
    private static final double EXTRA_RANGE = 7.0;
    private static final double GRAVITY = 0.025;
    private static final float CATCH_MARGIN = 0.55f;
    private static final double RETURN_SPEED = 1.5;
    private static final double RETURN_REACH = 1.6;

    private static final float MAX_VOLUME = 9.0f;
    private static final float MAX_ROPE = 9.0f;
    private static final float MIN_ROPE = 1.8f;
    private static final float REEL_PER_TICK = 0.14f;
    private static final double SNAP_DISTANCE = 20.0;
    private static final double PULL_PER_BLOCK = 0.09;
    private static final double MAX_PULL = 0.32;
    private static final double MAX_PULL_SPEED = 0.6;
    private static final double HOP = 0.42;
    private static final int FOLLOW_INTERVAL = 10;

    private static final float CALM_HEALTH = 20f;
    private static final float ESCAPE_BUDGET = 24000f;
    private static final int MIN_ESCAPE_TICKS = 100;
    private static final int MAX_ESCAPE_TICKS = 1200;
    private static final int STRAIN_TICKS = 50;
    private static final int ESCAPE_WEAR = 4;

    private static final byte FLYING = 0;
    private static final byte HOLDING = 1;
    private static final byte RETURNING = 2;

    private static final EntityDataAccessor<Byte> DATA_STATE = SynchedEntityData.defineId(PrimitiveLassoEntity.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Integer> DATA_TARGET = SynchedEntityData.defineId(PrimitiveLassoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> DATA_ROPE = SynchedEntityData.defineId(PrimitiveLassoEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> DATA_STRAINED = SynchedEntityData.defineId(PrimitiveLassoEntity.class, EntityDataSerializers.BOOLEAN);

    private static final Map<UUID, PrimitiveLassoEntity> SERVER_LASSOS = new ConcurrentHashMap<>();
    private static final Map<UUID, PrimitiveLassoEntity> CLIENT_LASSOS = new ConcurrentHashMap<>();

    private double range = MIN_RANGE;
    private int escapeTicks = -1;

    public PrimitiveLassoEntity(EntityType<? extends PrimitiveLassoEntity> type, Level level) {
        super(type, level);
        this.noCulling = true;
    }

    public PrimitiveLassoEntity(Level level, Player owner, float power) {
        this(OWEntityRegistry.PRIMITIVE_LASSO.get(), level);
        this.setOwner(owner);
        this.setPos(owner.getX(), owner.getEyeY() + 0.1, owner.getZ());
        this.range = MIN_RANGE + EXTRA_RANGE * power;
        this.setDeltaMovement(owner.getLookAngle().scale(MIN_SPEED + EXTRA_SPEED * power));
        SERVER_LASSOS.put(owner.getUUID(), this);
    }

    private static Map<UUID, PrimitiveLassoEntity> lassos(Level level) {
        return level.isClientSide ? CLIENT_LASSOS : SERVER_LASSOS;
    }

    @Nullable
    public static PrimitiveLassoEntity activeOf(Player player) {
        PrimitiveLassoEntity lasso = lassos(player.level()).get(player.getUUID());
        return lasso != null && !lasso.isRemoved() && lasso.level() == player.level() ? lasso : null;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_STATE, FLYING);
        builder.define(DATA_TARGET, -1);
        builder.define(DATA_ROPE, MAX_ROPE);
        builder.define(DATA_STRAINED, false);
    }

    private byte state() {
        return this.entityData.get(DATA_STATE);
    }

    public boolean isHolding() {
        return this.state() == HOLDING;
    }

    public boolean isStrained() {
        return this.entityData.get(DATA_STRAINED);
    }

    public float getRope() {
        return this.entityData.get(DATA_ROPE);
    }

    @Nullable
    public Mob getTarget() {
        return this.level().getEntity(this.entityData.get(DATA_TARGET)) instanceof Mob mob ? mob : null;
    }

    public static boolean isTooBig(Entity entity) {
        return entity.getBbWidth() * entity.getBbWidth() * entity.getBbHeight() > MAX_VOLUME;
    }

    private static boolean canCatch(Player owner, Entity entity) {
        if (!(entity instanceof Mob mob) || !mob.isAlive() || mob.isPassenger() || mob.isVehicle()) return false;
        if (mob instanceof Submarine || mob instanceof OWBossEntity || mob.getType().is(Tags.EntityTypes.BOSSES)) return false;
        return OWAllies.sideOf(mob) == null || OWAllies.areAllies(owner, mob);
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return this.getOwner() instanceof Player owner && canCatch(owner, entity);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.getOwner() instanceof Player owner)) {
            if (!this.level().isClientSide) this.discard();
            return;
        }
        if (this.level().isClientSide) {
            CLIENT_LASSOS.put(owner.getUUID(), this);
            return;
        }
        if (!owner.isAlive() || owner.isSpectator() || owner.level() != this.level() || !PrimitiveLassoItem.isCarried(owner)) {
            this.discard();
            return;
        }
        switch (this.state()) {
            case FLYING -> this.tickFlying(owner);
            case HOLDING -> this.tickHolding(owner);
            default -> this.tickReturning(owner);
        }
    }

    private void tickFlying(Player owner) {
        Vec3 start = this.position();
        Vec3 end = start.add(this.getDeltaMovement());
        HitResult wall = this.level().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (wall.getType() != HitResult.Type.MISS) end = wall.getLocation();

        EntityHitResult hit = ProjectileUtil.getEntityHitResult(this.level(), this, start, end,
                this.getBoundingBox().expandTowards(end.subtract(start)).inflate(1.0 + CATCH_MARGIN), this::canHitEntity, CATCH_MARGIN);
        if (hit != null && hit.getEntity() instanceof Mob mob) {
            this.grab(owner, mob);
            return;
        }
        this.setPos(end);
        if (wall.getType() != HitResult.Type.MISS || this.distanceTo(owner) > this.range) {
            this.sound(OWSounds.CHAMELEON_TONGUE_MISS.get(), 0.6f, 1.0f);
            this.pullBack();
            return;
        }
        this.setDeltaMovement(this.getDeltaMovement().scale(this.isInWater() ? 0.85 : 0.99).add(0, -GRAVITY, 0));
    }

    private void grab(Player owner, Mob mob) {
        if (isTooBig(mob)) {
            owner.displayClientMessage(Component.translatable("message.ow.lasso.too_big", mob.getDisplayName()), true);
            this.sound(OWSounds.CHAMELEON_TONGUE_MISS.get(), 0.8f, 0.8f);
            this.pullBack();
            return;
        }
        if (mob instanceof Animal && !(mob instanceof TamableAnimal beast && beast.isTame())) OWAdvancementAwards.grant(owner, OWAdvancements.YEE_HAW);
        this.entityData.set(DATA_TARGET, mob.getId());
        this.entityData.set(DATA_STATE, HOLDING);
        this.entityData.set(DATA_ROPE, Mth.clamp(owner.distanceTo(mob), minRope(mob), MAX_ROPE));
        this.escapeTicks = escapeTime(owner, mob);
        this.setDeltaMovement(Vec3.ZERO);
        this.follow(mob);
        this.sound(OWSounds.CHAMELEON_TONGUE_STICK.get(), 1.0f, 0.9f);
        this.wear(owner, 1);
    }

    private static float minRope(Mob mob) {
        return MIN_ROPE + mob.getBbWidth();
    }

    private static int escapeTime(Player owner, Mob mob) {
        if (mob.getMaxHealth() <= CALM_HEALTH || mob.isBaby() || OWAllies.areAllies(owner, mob)) return -1;
        return Mth.clamp(Math.round(ESCAPE_BUDGET / mob.getMaxHealth()), MIN_ESCAPE_TICKS, MAX_ESCAPE_TICKS);
    }

    private void follow(Mob mob) {
        this.setPos(mob.getX(), mob.getY() + mob.getBbHeight() * GRIP_HEIGHT, mob.getZ());
    }

    private void tickHolding(Player owner) {
        Mob mob = this.getTarget();
        if (mob == null || !canCatch(owner, mob) || owner.distanceTo(mob) > SNAP_DISTANCE) {
            this.letGo();
            return;
        }
        this.follow(mob);
        boolean limp = mob instanceof OWEntity beast && beast.isKnockedOut();
        if (this.escapeTicks > 0 && !limp) {
            this.escapeTicks--;
            this.entityData.set(DATA_STRAINED, this.escapeTicks < STRAIN_TICKS);
            if (this.escapeTicks == 0) {
                owner.displayClientMessage(Component.translatable("message.ow.lasso.escaped", mob.getDisplayName()), true);
                this.wear(owner, ESCAPE_WEAR);
                this.letGo();
                return;
            }
        }

        float distance = owner.distanceTo(mob);
        float rope = this.getRope();
        if (PrimitiveLassoItem.isUsing(owner)) {
            rope = Math.max(minRope(mob), Math.min(rope, distance) - REEL_PER_TICK);
            this.entityData.set(DATA_ROPE, rope);
            if (this.tickCount % 8 == 0) this.sound(OWSounds.TARANTULA_WEB_REEL.get(), 0.35f, 1.1f);
        }
        if (distance > rope) this.pull(owner, mob, distance, rope);
        if (!limp && mob instanceof PathfinderMob walker && walker.getTarget() == null && distance > rope * 0.75f && this.tickCount % FOLLOW_INTERVAL == 0) {
            walker.getNavigation().moveTo(owner, 1.1);
        }
    }

    private void pull(Player owner, Mob mob, float distance, float rope) {
        Vec3 toward = owner.position().subtract(mob.position()).scale(1.0 / distance);
        Vec3 motion = mob.getDeltaMovement();
        double room = MAX_PULL_SPEED - motion.dot(toward);
        if (room <= 0) return;
        double strength = Math.min(room, Math.min(MAX_PULL, (distance - rope) * PULL_PER_BLOCK + 0.04));
        motion = motion.add(toward.scale(strength));
        if (mob.horizontalCollision && mob.onGround()) motion = new Vec3(motion.x, HOP, motion.z);
        mob.setDeltaMovement(motion);
        mob.hasImpulse = true;
        mob.checkSlowFallDistance();
    }

    private void tickReturning(Player owner) {
        Vec3 way = owner.getEyePosition().subtract(0, 0.4, 0).subtract(this.position());
        if (way.length() < RETURN_REACH || this.tickCount > 400) {
            this.discard();
            return;
        }
        this.setDeltaMovement(way.normalize().scale(Math.min(RETURN_SPEED, way.length())));
        this.setPos(this.position().add(this.getDeltaMovement()));
    }

    public void letGo() {
        this.sound(OWSounds.CHAMELEON_TONGUE_UNSTICK.get(), 0.9f, 1.0f);
        this.pullBack();
    }

    private void pullBack() {
        this.entityData.set(DATA_STATE, RETURNING);
        this.entityData.set(DATA_TARGET, -1);
        this.entityData.set(DATA_STRAINED, false);
        if (this.getOwner() instanceof LivingEntity owner && PrimitiveLassoItem.isUsing(owner)) owner.stopUsingItem();
    }

    private void wear(Player owner, int amount) {
        InteractionHand hand = PrimitiveLassoItem.carryingHand(owner);
        ItemStack stack = owner.getItemInHand(hand);
        stack.hurtAndBreak(amount, owner, LivingEntity.getSlotForHand(hand));
    }

    private void sound(SoundEvent sound, float volume, float pitch) {
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), sound, SoundSource.PLAYERS, volume, pitch);
    }

    @Override
    public void onRemovedFromLevel() {
        super.onRemovedFromLevel();
        lassos(this.level()).values().remove(this);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 96.0 * 96.0;
    }

    @Override
    public boolean canUsePortal(boolean allowPassengers) {
        return false;
    }
}
