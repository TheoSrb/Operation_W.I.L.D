package net.tiew.operationWild.entity.misc;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.OWEntityRegistry;
import net.tiew.operationWild.item.custom.GrapplingHookItem;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class GrapplingHookEntity extends Projectile {

    public static final double RANGE = 26.0;

    private static final double SPEED = 2.1;
    private static final double GRAVITY = 0.02;
    private static final double RETURN_SPEED = 2.4;
    private static final double SNAP_DISTANCE = RANGE + 14.0;
    private static final double WALL_GAP = 0.45;
    private static final double GRIP_ABOVE_FEET = 0.9;

    private static final byte FLYING = 0;
    private static final byte ANCHORED = 1;
    private static final byte RETURNING = 2;

    private static final EntityDataAccessor<Byte> DATA_STATE = SynchedEntityData.defineId(GrapplingHookEntity.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Direction> DATA_FACE = SynchedEntityData.defineId(GrapplingHookEntity.class, EntityDataSerializers.DIRECTION);

    private static final Map<UUID, GrapplingHookEntity> SERVER_HOOKS = new ConcurrentHashMap<>();
    private static final Map<UUID, GrapplingHookEntity> CLIENT_HOOKS = new ConcurrentHashMap<>();

    @Nullable
    private BlockPos anchor;
    private boolean released;

    public GrapplingHookEntity(EntityType<? extends GrapplingHookEntity> type, Level level) {
        super(type, level);
        this.noCulling = true;
    }

    public GrapplingHookEntity(Level level, Player owner) {
        this(OWEntityRegistry.GRAPPLING_HOOK.get(), level);
        this.setOwner(owner);
        this.setPos(owner.getX(), owner.getEyeY() - 0.05, owner.getZ());
        this.setDeltaMovement(owner.getLookAngle().scale(SPEED));
        SERVER_HOOKS.put(owner.getUUID(), this);
    }

    private static Map<UUID, GrapplingHookEntity> hooks(Level level) {
        return level.isClientSide ? CLIENT_HOOKS : SERVER_HOOKS;
    }

    @Nullable
    public static GrapplingHookEntity activeOf(Player player) {
        GrapplingHookEntity hook = hooks(player.level()).get(player.getUUID());
        return hook != null && !hook.isRemoved() && hook.level() == player.level() ? hook : null;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_STATE, FLYING);
        builder.define(DATA_FACE, Direction.UP);
    }

    public boolean isAnchored() {
        return !this.released && this.entityData.get(DATA_STATE) == ANCHORED;
    }

    public Direction getFace() {
        return this.entityData.get(DATA_FACE);
    }

    public Vec3 restingPoint(Player player) {
        Direction face = this.getFace();
        return switch (face) {
            case UP -> this.position().add(0, 0.1, 0);
            case DOWN -> this.position().subtract(0, player.getBbHeight() + 0.1, 0);
            default -> this.position().add(face.getStepX() * WALL_GAP, -GRIP_ABOVE_FEET, face.getStepZ() * WALL_GAP);
        };
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.getOwner() instanceof Player owner)) {
            if (!this.level().isClientSide) this.discard();
            return;
        }
        if (this.level().isClientSide) {
            CLIENT_HOOKS.put(owner.getUUID(), this);
            return;
        }
        if (!owner.isAlive() || owner.isSpectator() || owner.level() != this.level() || owner.isPassenger() || !GrapplingHookItem.isCarried(owner)) {
            this.discard();
            return;
        }
        switch (this.entityData.get(DATA_STATE)) {
            case FLYING -> this.tickFlying(owner);
            case ANCHORED -> this.tickAnchored(owner);
            default -> this.tickReturning(owner);
        }
    }

    private void tickFlying(Player owner) {
        Vec3 start = this.position();
        Vec3 end = start.add(this.getDeltaMovement());
        BlockHitResult hit = this.level().clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (hit.getType() != HitResult.Type.MISS) {
            this.bite(owner, hit);
            return;
        }
        this.setPos(end);
        if (this.distanceTo(owner) > RANGE) {
            this.pullBack();
            return;
        }
        this.setDeltaMovement(this.getDeltaMovement().scale(this.isInWater() ? 0.85 : 0.99).add(0, -GRAVITY, 0));
    }

    private void bite(Player owner, BlockHitResult hit) {
        this.setPos(hit.getLocation());
        this.setDeltaMovement(Vec3.ZERO);
        this.anchor = hit.getBlockPos().immutable();
        this.entityData.set(DATA_FACE, hit.getDirection());
        this.entityData.set(DATA_STATE, ANCHORED);
        this.sound(SoundEvents.CHAIN_PLACE, 1.0f, 0.8f);
        this.sound(this.level().getBlockState(this.anchor).getSoundType(this.level(), this.anchor, this).getHitSound(), 0.8f, 0.8f);
        InteractionHand hand = GrapplingHookItem.carryingHand(owner);
        owner.getItemInHand(hand).hurtAndBreak(1, owner, LivingEntity.getSlotForHand(hand));
    }

    private void tickAnchored(Player owner) {
        owner.resetFallDistance();
        boolean gone = this.anchor == null || this.level().getBlockState(this.anchor).getCollisionShape(this.level(), this.anchor).isEmpty();
        if (gone || this.distanceTo(owner) > SNAP_DISTANCE) this.letGo();
    }

    private void tickReturning(Player owner) {
        Vec3 way = owner.getEyePosition().subtract(0, 0.4, 0).subtract(this.position());
        if (way.length() < RETURN_SPEED || this.tickCount > 1200) {
            this.discard();
            return;
        }
        this.setPos(this.position().add(way.normalize().scale(RETURN_SPEED)));
    }

    public void letGo() {
        this.released = true;
        if (this.level().isClientSide) return;
        this.sound(SoundEvents.CHAIN_BREAK, 0.7f, 1.2f);
        this.pullBack();
    }

    private void pullBack() {
        this.tickCount = 0;
        this.entityData.set(DATA_STATE, RETURNING);
    }

    private void sound(SoundEvent sound, float volume, float pitch) {
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), sound, SoundSource.PLAYERS, volume, pitch);
    }

    @Override
    public void onRemovedFromLevel() {
        super.onRemovedFromLevel();
        hooks(this.level()).values().remove(this);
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
