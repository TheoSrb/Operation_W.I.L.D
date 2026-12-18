package net.tiew.operationWild.entity.misc;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.animals.terrestrial.FennecEntity;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants.Fennec;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public final class FennecPounce {

    public record Flight(List<Vec3> path, @Nullable BlockHitResult block, @Nullable LivingEntity entity, Vec3 end) {
        public boolean hitsEntity() { return entity != null; }
    }

    private static final double SIDE_OFFSET = 0.3;
    private static final double DROP_FROM_EYE = 0.2;
    private static final double ENTITY_INFLATE = 0.35;
    private static final double WATER_DRAG = 0.75;

    private FennecPounce() {
    }

    public static Vec3 origin(Player player, float partialTick) {
        float yaw = player.getViewYRot(partialTick) * Mth.DEG_TO_RAD;
        Vec3 right = new Vec3(-Mth.cos(yaw), 0, -Mth.sin(yaw));
        return player.getEyePosition(partialTick).add(right.scale(SIDE_OFFSET)).subtract(0, DROP_FROM_EYE, 0);
    }

    public static Vec3 velocity(Player player, float partialTick, float charge) {
        float pitch = player.getViewXRot(partialTick) - Fennec.POUNCE_LIFT_DEGREES;
        Vec3 look = Vec3.directionFromRotation(pitch, player.getViewYRot(partialTick));
        return look.scale(Mth.lerp(Mth.clamp(charge, 0f, 1f), Fennec.POUNCE_SPEED_MIN, Fennec.POUNCE_SPEED_MAX));
    }

    public static Vec3 nextVelocity(Level level, Vec3 position, Vec3 velocity) {
        double drag = level.getFluidState(BlockPos.containing(position)).isEmpty() ? Fennec.POUNCE_DRAG : WATER_DRAG;
        return velocity.scale(drag).subtract(0, Fennec.POUNCE_GRAVITY, 0);
    }

    public static @Nullable HitResult stepHit(Level level, FennecEntity fennec, Player carrier, Vec3 from, Vec3 velocity) {
        return stepHit(level, fennec, from, velocity, candidate -> isTarget(fennec, carrier, candidate));
    }

    public static @Nullable HitResult stepHit(Level level, FennecEntity fennec, Vec3 from, Vec3 velocity, Predicate<Entity> filter) {
        Vec3 to = from.add(velocity);
        BlockHitResult block = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, fennec));
        Vec3 end = block.getType() == HitResult.Type.MISS ? to : block.getLocation();
        EntityHitResult entity = ProjectileUtil.getEntityHitResult(level, fennec, from, end,
                new AABB(from, end).inflate(1.0), filter, (float) ENTITY_INFLATE);
        if (entity != null) return entity;
        return block.getType() == HitResult.Type.MISS ? null : block;
    }

    public static boolean isTarget(FennecEntity fennec, Player carrier, Entity candidate) {
        if (!(candidate instanceof LivingEntity living) || !living.isAlive() || living.isSpectator() || !living.canBeHitByProjectile()) return false;
        if (candidate == fennec || candidate == carrier || candidate.isPassengerOfSameVehicle(carrier)) return false;
        if (candidate.getVehicle() == carrier || carrier.getVehicle() == candidate) return false;
        if (fennec.isAlliedTo(candidate) || carrier.isAlliedTo(candidate)) return false;
        return !(candidate instanceof Player player) || !player.isCreative();
    }

    public static Flight simulate(Level level, FennecEntity fennec, Player carrier, Vec3 origin, Vec3 velocity) {
        List<Vec3> path = new ArrayList<>();
        Vec3 position = origin;
        Vec3 motion = velocity;
        path.add(position);
        for (int tick = 0; tick < Fennec.POUNCE_MAX_FLIGHT_TICKS; tick++) {
            HitResult hit = stepHit(level, fennec, carrier, position, motion);
            if (hit instanceof EntityHitResult entityHit) {
                path.add(entityHit.getLocation());
                return new Flight(path, null, (LivingEntity) entityHit.getEntity(), entityHit.getLocation());
            }
            if (hit instanceof BlockHitResult blockHit) {
                path.add(blockHit.getLocation());
                return new Flight(path, blockHit, null, blockHit.getLocation());
            }
            position = position.add(motion);
            motion = nextVelocity(level, position, motion);
            path.add(position);
            if (position.y < level.getMinBuildHeight() - 8) break;
        }
        return new Flight(path, null, null, position);
    }
}
