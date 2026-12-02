package net.tiew.operationWild.entity.breakout;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.CommonHooks;
import net.tiew.operationWild.core.OWPlacedBlocks;
import net.tiew.operationWild.entity.OWEntity;
import net.tiew.operationWild.team.OWArenaManager;
import org.jetbrains.annotations.Nullable;

public final class OWRammer {

    private static final double BASE_REACH = 1.0;
    private static final double REACH_PER_SPEED = 3.0;
    private static final double MAX_REACH = 2.8;
    private static final double CONTACT_REACH = 1.0;
    private static final double CONTACT_PER_SPEED = 0.6;
    private static final double CONTACT_INSET = 0.22;
    private static final double SIDE_MARGIN = 0.15;
    private static final double RIDER_HEADROOM = 1.1;
    private static final double STEP_HEIGHT = 1.0;
    private static final int MAX_BLOCKS_PER_TICK = 36;
    private static final float[] TIER_LOSS = {0f, 0.02f, 0.06f, 0.15f, 0.22f, 0.3f};
    private static final float MAX_LOSS_PER_TICK = 0.2f;

    private final OWEntity entity;

    public OWRammer(OWEntity entity) {
        this.entity = entity;
    }

    public record Result(float speedLoss, @Nullable BlockPos hardBlock) {
    }

    private static final Result NOTHING = new Result(0f, null);

    public Result ram(ServerLevel level, double speed) {
        Vec3 forward = Vec3.directionFromRotation(0f, entity.getYRot());
        AABB body = entity.getBoundingBox();
        double reach = Math.min(MAX_REACH, BASE_REACH + speed * REACH_PER_SPEED);
        AABB sweep = body.inflate(SIDE_MARGIN, 0.0, SIDE_MARGIN)
                .expandTowards(forward.x * reach, 0.0, forward.z * reach);

        double inset = entity.getBbWidth() * CONTACT_INSET;
        double contactReach = inset + CONTACT_REACH + speed * CONTACT_PER_SPEED;
        AABB contact = new AABB(body.minX + inset, body.minY, body.minZ + inset, body.maxX - inset, body.maxY, body.maxZ - inset)
                .move(forward.x * contactReach, 0.0, forward.z * contactReach);

        int floorY = Mth.floor(body.minY + 0.05);
        int topY = Mth.floor(body.maxY - 0.05);
        int clearY = entity.isVehicle() ? Mth.floor(body.maxY + RIDER_HEADROOM) : topY;
        boolean arena = OWArenaManager.isArena(level);

        BlockPos hard = null;
        float loss = 0f;
        int broken = 0;
        float layer = Math.max(1f, Mth.ceil(entity.getBbWidth()) * (topY - floorY + 1));

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = Mth.floor(sweep.minX); x <= Mth.floor(sweep.maxX); x++) {
            for (int z = Mth.floor(sweep.minZ); z <= Mth.floor(sweep.maxZ); z++) {
                if (!isOnPath(x, z, forward, reach)) continue;
                boolean wall = hasWall(level, pos, x, z, floorY, topY);
                for (int y = clearY; y >= floorY; y--) {
                    if (y == floorY && !wall) continue;
                    pos.set(x, y, z);
                    BlockState state = level.getBlockState(pos);
                    if (!OWBlockToughness.isObstacle(state, level, pos)) continue;

                    int tier = OWBlockToughness.tierOf(state, level, pos);
                    boolean breakable = !arena && OWBreakLevel.canBreak(entity.effectiveBlockBreakLevel(), tier)
                            && CommonHooks.canEntityDestroy(level, pos, entity);
                    if (!breakable) {
                        if (y <= topY && touches(state, level, pos, contact)) hard = pos.immutable();
                        continue;
                    }
                    if (broken >= MAX_BLOCKS_PER_TICK) continue;
                    broken++;
                    loss += TIER_LOSS[Mth.clamp(tier, 0, TIER_LOSS.length - 1)] / layer;
                    level.destroyBlock(pos, level.random.nextFloat() < OWBreakout.BLOCK_DROP_CHANCE, entity);
                    OWPlacedBlocks.get(level).forget(pos);
                }
            }
        }
        if (hard == null && broken == 0) return NOTHING;
        return new Result(Math.min(MAX_LOSS_PER_TICK, loss), hard);
    }

    private boolean isOnPath(int x, int z, Vec3 forward, double reach) {
        double dx = x + 0.5 - entity.getX();
        double dz = z + 0.5 - entity.getZ();
        double half = entity.getBbWidth() * 0.5;
        double along = dx * forward.x + dz * forward.z;
        if (along < 0.0 || along > half + reach + 0.5) return false;
        double across = Math.abs(dx * -forward.z + dz * forward.x);
        return across <= half + 0.5 + SIDE_MARGIN;
    }

    private static boolean hasWall(ServerLevel level, BlockPos.MutableBlockPos pos, int x, int z, int floorY, int topY) {
        pos.set(x, floorY, z);
        VoxelShape foot = level.getBlockState(pos).getCollisionShape(level, pos);
        if (!foot.isEmpty() && foot.max(net.minecraft.core.Direction.Axis.Y) > STEP_HEIGHT) return true;
        for (int y = floorY + 1; y <= topY; y++) {
            pos.set(x, y, z);
            if (OWBlockToughness.isObstacle(level.getBlockState(pos), level, pos)) return true;
        }
        return false;
    }

    private static boolean touches(BlockState state, ServerLevel level, BlockPos pos, AABB contact) {
        VoxelShape shape = state.getCollisionShape(level, pos);
        return !shape.isEmpty() && shape.bounds().move(pos).intersects(contact);
    }
}
