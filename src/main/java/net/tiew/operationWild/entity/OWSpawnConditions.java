package net.tiew.operationWild.entity;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class OWSpawnConditions {

    private static final int TREE_GROUND_SCAN = 40;

    private OWSpawnConditions() {
    }

    public static boolean isBright(LevelAccessor level, BlockPos pos) {
        return level.getRawBrightness(pos, 0) > 8;
    }

    public static boolean isDry(LevelAccessor level, BlockPos pos) {
        return level.getFluidState(pos).isEmpty();
    }

    public static boolean onSturdyGround(LevelAccessor level, BlockPos pos) {
        BlockPos below = pos.below();
        BlockState ground = level.getBlockState(below);
        return ground.getFluidState().isEmpty() && ground.isFaceSturdy(level, below, Direction.UP);
    }

    public static boolean openGround(LevelAccessor level, BlockPos pos) {
        return onSturdyGround(level, pos) && isDry(level, pos) && isBright(level, pos);
    }

    public static boolean isNight(ServerLevelAccessor level) {
        return level.getLevel().isNight();
    }

    public static boolean onTreeBranch(LevelAccessor level, BlockPos pos, int minHeight) {
        if (!isDry(level, pos) || !level.getBlockState(pos.below()).is(BlockTags.LOGS)) return false;
        return heightAboveForestFloor(level, pos.below()) >= minHeight;
    }

    public static int heightAboveForestFloor(BlockGetter level, BlockPos from) {
        BlockPos.MutableBlockPos cursor = from.mutable();
        for (int depth = 1; depth <= TREE_GROUND_SCAN; depth++) {
            cursor.move(Direction.DOWN);
            BlockState state = level.getBlockState(cursor);
            if (state.isAir() || state.is(BlockTags.LOGS) || state.is(BlockTags.LEAVES) || state.is(Blocks.VINE)
                    || state.is(Blocks.COCOA) || state.is(BlockTags.REPLACEABLE)) {
                continue;
            }
            return depth;
        }
        return TREE_GROUND_SCAN;
    }

    public static boolean nearLogs(LevelAccessor level, BlockPos pos, int radius) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dy = -1; dy <= 3; dy++) {
                    cursor.setWithOffset(pos, dx, dy, dz);
                    if (level.getBlockState(cursor).is(BlockTags.LOGS)) return true;
                }
            }
        }
        return false;
    }

    public static int waterAbove(LevelAccessor level, BlockPos pos, int limit) {
        if (!level.getFluidState(pos).is(FluidTags.WATER)) return -1;
        BlockPos.MutableBlockPos cursor = pos.mutable();
        int depth = 0;
        while (depth < limit) {
            cursor.move(Direction.UP);
            if (!level.getFluidState(cursor).is(FluidTags.WATER)) break;
            depth++;
        }
        return depth;
    }

    public static boolean waterNearby(LevelAccessor level, BlockPos pos, int radius) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dy = -1; dy <= 0; dy++) {
                    cursor.setWithOffset(pos, dx, dy, dz);
                    if (level.getFluidState(cursor).is(FluidTags.WATER)) return true;
                }
            }
        }
        return false;
    }

    public static <T extends OWEntity> boolean hasRoom(ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, Class<T> species, double radius, int limit) {
        if (spawnType != MobSpawnType.NATURAL) return true;
        return level.getEntitiesOfClass(species, new AABB(pos).inflate(radius), other -> !other.isTame()).size() < limit;
    }

    public static BlockPos seafloorBelow(LevelAccessor level, BlockPos pos, int limit) {
        BlockPos.MutableBlockPos cursor = pos.mutable();
        for (int depth = 0; depth < limit; depth++) {
            cursor.move(Direction.DOWN);
            if (level.getFluidState(cursor).is(FluidTags.WATER) && level.getBlockState(cursor).getCollisionShape(level, cursor).isEmpty()) continue;
            return level.getBlockState(cursor).isFaceSturdy(level, cursor, Direction.UP) ? cursor.above().immutable() : null;
        }
        return null;
    }
}
