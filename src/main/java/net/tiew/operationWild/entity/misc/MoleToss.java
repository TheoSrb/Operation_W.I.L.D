package net.tiew.operationWild.entity.misc;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.entity.animals.terrestrial.MoleEntity;
import net.tiew.operationWild.entity.attacks.OWAttacksConstants.Mole;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public final class MoleToss {

    public enum Tier { SOFT, MEDIUM, HARD, BLOCKED }

    public record Flight(List<Vec3> path, @Nullable BlockHitResult block, @Nullable LivingEntity entity, Vec3 end, Vec3 direction) {
        public boolean hitsBlock() { return block != null; }
        public boolean hitsEntity() { return entity != null; }
    }

    public record Cell(BlockPos pos, BlockState state, int ticks, Tier tier, List<BlockPos> sides) {
        public Cell(BlockPos pos, BlockState state, int ticks, Tier tier) {
            this(pos, state, ticks, tier, List.of());
        }
    }

    private static final double SIDE_OFFSET = 0.36;
    private static final double DROP_FROM_EYE = 0.32;
    private static final float AIM_LIFT_DEGREES = 7f;
    private static final double ENTITY_INFLATE = 0.3;
    private static final double WATER_DRAG = 0.75;

    private MoleToss() {
    }

    public static Vec3 origin(Player player, float partialTick) {
        float yaw = player.getViewYRot(partialTick) * Mth.DEG_TO_RAD;
        Vec3 right = new Vec3(-Mth.cos(yaw), 0, -Mth.sin(yaw));
        return player.getEyePosition(partialTick).add(right.scale(SIDE_OFFSET)).subtract(0, DROP_FROM_EYE, 0);
    }

    public static Vec3 velocity(Player player, float partialTick, float charge) {
        float pitch = player.getViewXRot(partialTick) - AIM_LIFT_DEGREES;
        float yaw = player.getViewYRot(partialTick);
        Vec3 look = Vec3.directionFromRotation(pitch, yaw);
        return look.scale(Mth.lerp(Mth.clamp(charge, 0f, 1f), Mole.TOSS_SPEED_MIN, Mole.TOSS_SPEED_MAX));
    }

    public static int blockBudget(float charge) {
        return Mole.TOSS_BLOCKS_MIN + Math.round(Mth.clamp(charge, 0f, 1f) * (Mole.TOSS_BLOCKS_MAX - Mole.TOSS_BLOCKS_MIN));
    }

    public static Vec3 nextVelocity(Level level, Vec3 position, Vec3 velocity) {
        double drag = level.getFluidState(BlockPos.containing(position)).isEmpty() ? Mole.TOSS_DRAG : WATER_DRAG;
        return velocity.scale(drag).subtract(0, Mole.TOSS_GRAVITY, 0);
    }

    public static @Nullable HitResult stepHit(Level level, MoleEntity mole, Player thrower, Vec3 from, Vec3 velocity) {
        Vec3 to = from.add(velocity);
        BlockHitResult block = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mole));
        Vec3 end = block.getType() == HitResult.Type.MISS ? to : block.getLocation();
        EntityHitResult entity = ProjectileUtil.getEntityHitResult(level, mole, from, end,
                new AABB(from, end).inflate(1.0), candidate -> isTarget(mole, thrower, candidate), (float) ENTITY_INFLATE);
        if (entity != null) return entity;
        return block.getType() == HitResult.Type.MISS ? null : block;
    }

    public static boolean isTarget(MoleEntity mole, Player thrower, Entity candidate) {
        if (!(candidate instanceof LivingEntity living) || !living.isAlive() || living.isSpectator() || !living.canBeHitByProjectile()) return false;
        if (candidate == mole || candidate == thrower || candidate.isPassengerOfSameVehicle(thrower)) return false;
        if (candidate.getVehicle() == thrower || thrower.getVehicle() == candidate) return false;
        if (mole.isAlliedTo(candidate) || thrower.isAlliedTo(candidate)) return false;
        return !(candidate instanceof Player player) || !player.isCreative();
    }

    public static Flight simulate(Level level, MoleEntity mole, Player thrower, Vec3 origin, Vec3 velocity) {
        List<Vec3> path = new ArrayList<>();
        Vec3 position = origin;
        Vec3 motion = velocity;
        path.add(position);
        for (int tick = 0; tick < Mole.TOSS_MAX_FLIGHT_TICKS; tick++) {
            HitResult hit = stepHit(level, mole, thrower, position, motion);
            if (hit instanceof EntityHitResult entityHit) {
                path.add(entityHit.getLocation());
                return new Flight(path, null, (LivingEntity) entityHit.getEntity(), entityHit.getLocation(), motion.normalize());
            }
            if (hit instanceof BlockHitResult blockHit) {
                path.add(blockHit.getLocation());
                return new Flight(path, blockHit, null, blockHit.getLocation(), motion.normalize());
            }
            position = position.add(motion);
            motion = nextVelocity(level, position, motion);
            path.add(position);
            if (position.y < level.getMinBuildHeight() - 8) break;
        }
        return new Flight(path, null, null, position, motion.normalize());
    }

    public static List<Cell> tunnel(Level level, BlockHitResult hit, Vec3 direction, int budget, int moleLevel) {
        return tunnel(level, hit, direction, budget, moleLevel, false);
    }

    public static List<Cell> tunnel(Level level, BlockHitResult hit, Vec3 direction, int budget, int moleLevel, boolean wide) {
        List<Cell> cells = new ArrayList<>();
        Vec3 dir = direction.lengthSqr() < 1.0e-6 ? Vec3.atLowerCornerOf(hit.getDirection().getOpposite().getNormal()) : direction.normalize();
        Vec3 start = hit.getLocation().add(dir.scale(0.05));
        BlockPos first = hit.getBlockPos();
        BlockPos[] offsets = wide ? wideOffsets(hit, dir) : new BlockPos[0];
        java.util.Set<BlockPos> claimed = new java.util.HashSet<>();
        int walked = 0;
        int dug = 0;
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        BlockPos last = null;
        for (double t = 0; dug < budget && walked < budget * 3; t += 0.2) {
            Vec3 point = t == 0 ? Vec3.atCenterOf(first) : start.add(dir.scale(t));
            cursor.set(point.x, point.y, point.z);
            if (cursor.equals(last)) continue;
            last = cursor.immutable();
            walked++;
            if (claimed.contains(last)) continue;
            BlockState state = level.getBlockState(cursor);
            boolean passable = state.isAir() || state.getCollisionShape(level, cursor).isEmpty() && state.getFluidState().isEmpty();
            if (!passable && !canDrill(level, cursor, state)) {
                cells.add(new Cell(last, state, 0, Tier.BLOCKED));
                break;
            }
            claimed.add(last);
            List<BlockPos> sides = sides(level, last, offsets, claimed);
            int sideTicks = 0;
            for (BlockPos side : sides) sideTicks = Math.max(sideTicks, drillTicks(level, side, level.getBlockState(side), moleLevel));
            if (passable) {
                boolean soft = !state.isAir() && canDrill(level, cursor, state);
                if (soft || !sides.isEmpty()) {
                    int ticks = Math.max(soft ? 2 : 0, sideTicks);
                    cells.add(new Cell(last, state, Math.max(2, ticks), soft ? Tier.SOFT : tierOf(ticks), sides));
                    if (!sides.isEmpty()) dug++;
                }
                continue;
            }
            int ticks = Math.max(drillTicks(level, cursor, state, moleLevel), sideTicks);
            cells.add(new Cell(last, state, ticks, tierOf(ticks), sides));
            dug++;
        }
        return cells;
    }

    private static BlockPos[] wideOffsets(BlockHitResult hit, Vec3 dir) {
        Direction.Axis main = Direction.getNearest(dir.x, dir.y, dir.z).getAxis();
        Direction.Axis first = main == Direction.Axis.Y ? Direction.Axis.X : Direction.Axis.Y;
        Direction.Axis second = main == Direction.Axis.Z ? Direction.Axis.X : Direction.Axis.Z;
        Vec3 inBlock = hit.getLocation().subtract(Vec3.atLowerCornerOf(hit.getBlockPos()));
        BlockPos a = step(first, inBlock);
        BlockPos b = step(second, inBlock);
        return new BlockPos[]{a, b, a.offset(b)};
    }

    private static BlockPos step(Direction.Axis axis, Vec3 inBlock) {
        boolean positive = Mth.frac(inBlock.get(axis)) >= 0.5;
        return BlockPos.ZERO.relative(Direction.fromAxisAndDirection(axis, positive ? Direction.AxisDirection.POSITIVE : Direction.AxisDirection.NEGATIVE));
    }

    private static List<BlockPos> sides(Level level, BlockPos center, BlockPos[] offsets, java.util.Set<BlockPos> claimed) {
        if (offsets.length == 0) return List.of();
        List<BlockPos> sides = new ArrayList<>(offsets.length);
        for (BlockPos offset : offsets) {
            BlockPos side = center.offset(offset);
            if (claimed.contains(side)) continue;
            BlockState state = level.getBlockState(side);
            if (state.isAir() || !canDrill(level, side, state)) continue;
            claimed.add(side);
            sides.add(side);
        }
        return sides;
    }

    public static boolean canDrill(Level level, BlockPos pos, BlockState state) {
        if (state.isAir() || !state.getFluidState().isEmpty()) return false;
        float hardness = state.getDestroySpeed(level, pos);
        if (hardness < 0f || hardness > Mole.TOSS_MAX_HARDNESS) return false;
        if (state.is(BlockTags.NEEDS_DIAMOND_TOOL) || state.is(BlockTags.WITHER_IMMUNE) && hardness > 1f) return false;
        return level.getBlockEntity(pos) == null;
    }

    public static int drillTicks(Level level, BlockPos pos, BlockState state, int moleLevel) {
        float hardness = Math.max(0f, state.getDestroySpeed(level, pos));
        float ticks = (Mole.TOSS_DRILL_BASE_TICKS + hardness * Mole.TOSS_DRILL_TICKS_PER_HARDNESS) / (1f + moleLevel / 50f);
        return Math.max(2, Mth.ceil(ticks));
    }

    public static Tier tierOf(int ticks) {
        if (ticks <= Mole.TOSS_SOFT_TICKS) return Tier.SOFT;
        if (ticks <= Mole.TOSS_MEDIUM_TICKS) return Tier.MEDIUM;
        return Tier.HARD;
    }

    public static ItemStack virtualTool(BlockState state) {
        if (state.is(BlockTags.MINEABLE_WITH_PICKAXE)) return new ItemStack(Items.IRON_PICKAXE);
        if (state.is(BlockTags.MINEABLE_WITH_SHOVEL)) return new ItemStack(Items.IRON_SHOVEL);
        if (state.is(BlockTags.MINEABLE_WITH_AXE)) return new ItemStack(Items.IRON_AXE);
        if (state.is(BlockTags.MINEABLE_WITH_HOE)) return new ItemStack(Items.IRON_HOE);
        return ItemStack.EMPTY;
    }
}
