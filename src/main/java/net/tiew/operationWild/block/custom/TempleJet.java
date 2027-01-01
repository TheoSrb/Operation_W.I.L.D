package net.tiew.operationWild.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

import java.util.function.Predicate;

public record TempleJet(BlockPos pos, Direction facing, int length, double halfWidth) {

    public static int measure(Level level, BlockPos pos, Direction facing, int longest) {
        int length = 0;
        while (length < longest) {
            BlockPos next = pos.relative(facing, length + 1);
            if (!level.isLoaded(next) || level.getBlockState(next).blocksMotion()) break;
            length++;
        }
        return length;
    }

    public Vec3 out() {
        return Vec3.atLowerCornerOf(facing.getNormal());
    }

    public AABB box() {
        Vec3 start = Vec3.atCenterOf(pos).add(out().scale(0.5));
        AABB line = new AABB(start, start.add(out().scale(length)));
        return line.inflate(facing.getAxis() == Direction.Axis.X ? 0.0 : halfWidth, facing.getAxis() == Direction.Axis.Y ? 0.0 : halfWidth, facing.getAxis() == Direction.Axis.Z ? 0.0 : halfWidth);
    }

    public void sweep(Level level, double speed, double thrust, Predicate<Entity> carried) {
        AABB box = box();
        for (Entity entity : level.getEntitiesOfClass(Entity.class, box, EntitySelector.NO_SPECTATORS)) {
            if (!carried.test(entity)) continue;
            Vec3 body = entity.getBoundingBox().getCenter();
            if (!box.contains(body) || isSheltered(level, body)) continue;
            if (entity instanceof Player player) {
                if (player.getAbilities().flying) continue;
                if (!level.isClientSide()) {
                    player.fallDistance = 0.0F;
                    continue;
                }
            }
            if (!entity.isControlledByLocalInstance()) continue;
            Vec3 motion = entity.getDeltaMovement();
            double lack = speed - motion.dot(out());
            if (lack > 0.0) entity.setDeltaMovement(motion.add(out().scale(Math.min(thrust, lack))));
            entity.fallDistance = 0.0F;
        }
    }

    private boolean isSheltered(Level level, Vec3 body) {
        double away = body.subtract(Vec3.atCenterOf(pos)).dot(out()) - 0.6;
        if (away <= 0.0) return false;
        ClipContext upstream = new ClipContext(body, body.subtract(out().scale(away)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty());
        return level.clip(upstream).getType() != HitResult.Type.MISS;
    }
}
