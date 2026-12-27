package net.tiew.operationWild.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.entity.animals.aquatic.ColossalSquidEntity;
import net.tiew.operationWild.entity.misc.Submarine;
import net.tiew.operationWild.item.OWItems;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class AbyssalLavaBlock extends Block implements LiquidBlockContainer, BucketPickup {
    public static final int REACH = 2;
    public static final int FLOW_DELAY = 60;
    public static final BooleanProperty SURFACE = BooleanProperty.create("surface");
    public static final BooleanProperty FALLING = BooleanProperty.create("falling");
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final IntegerProperty FLOW = IntegerProperty.create("flow", 0, REACH);
    public static final IntegerProperty TILE_X = AbyssMistBlock.TILE_X;
    public static final IntegerProperty TILE_Z = AbyssMistBlock.TILE_Z;
    private static final int[] HEIGHTS = {14, 9, 5};
    private static final double DRAG = 0.5D;
    private static final double BUOYANCY = 0.055D;
    private static final int POP_CHANCE = 160;
    private static final int EMBER_CHANCE = 140;
    private static final int SOUND_CHANCE = 260;
    private static final int FIZZ_EVENT = 1501;

    public AbyssalLavaBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(SURFACE, true).setValue(FALLING, false).setValue(WATERLOGGED, false)
                .setValue(FLOW, 0).setValue(TILE_X, 0).setValue(TILE_Z, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SURFACE, FALLING, WATERLOGGED, FLOW, TILE_X, TILE_Z);
    }

    public static BlockState at(BlockPos pos, boolean surface, boolean falling) {
        return poured(pos, surface, falling, true, falling ? 1 : 0);
    }

    public static BlockState spring(BlockPos pos, boolean surface) {
        return poured(pos, surface, true, true, 0);
    }

    public static BlockState source(LevelReader level, BlockPos pos) {
        return poured(pos, !isLava(level.getBlockState(pos.above())), false, isFlooded(level, pos), 0);
    }

    private static BlockState poured(BlockPos pos, boolean surface, boolean falling, boolean flooded, int flow) {
        int across = falling ? pos.getX() + pos.getZ() : pos.getX();
        int along = falling ? pos.getY() : pos.getZ();
        return OWBlocks.ABYSSAL_LAVA.get().defaultBlockState().setValue(SURFACE, surface).setValue(FALLING, falling).setValue(WATERLOGGED, flooded).setValue(FLOW, flow)
                .setValue(TILE_X, Math.floorMod(across, AbyssMistBlock.TILES)).setValue(TILE_Z, Math.floorMod(along, AbyssMistBlock.TILES));
    }

    public static boolean isLava(BlockState state) {
        return state.getBlock() instanceof AbyssalLavaBlock;
    }

    public static boolean isSource(BlockState state) {
        return isLava(state) && state.getValue(FLOW) == 0;
    }

    public static int height(BlockState state) {
        return state.getValue(SURFACE) && !state.getValue(FALLING) ? HEIGHTS[state.getValue(FLOW)] : 16;
    }

    public static boolean touches(AABB body, BlockPos pos, BlockState state) {
        return isLava(state) && body.intersects(volume(pos, state));
    }

    public static boolean contains(Level level, Vec3 point) {
        BlockPos pos = BlockPos.containing(point);
        BlockState state = level.getBlockState(pos);
        return isLava(state) && volume(pos, state).contains(point);
    }

    private static AABB volume(BlockPos pos, BlockState state) {
        return new AABB(pos).setMaxY(pos.getY() + height(state) / 16.0D);
    }

    private static boolean isFlooded(LevelReader level, BlockPos pos) {
        FluidState fluid = level.getFluidState(pos);
        return fluid.is(FluidTags.WATER) && fluid.isSource();
    }

    private static BlockState drained(BlockState state) {
        return (state.getValue(WATERLOGGED) ? Blocks.WATER : Blocks.AIR).defaultBlockState();
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        return source(context.getLevel(), context.getClickedPos());
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        level.scheduleTick(pos, this, FLOW_DELAY);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        level.scheduleTick(pos, this, FLOW_DELAY);
        return direction == Direction.UP ? state.setValue(SURFACE, !isLava(neighbor)) : state;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(FLOW) != 0) {
            BlockState fed = fed(state, level, pos);
            if (fed != state) {
                level.setBlock(pos, fed == null ? drained(state) : fed, UPDATE_ALL);
                if (fed == null) return;
                state = fed;
            }
        }
        BlockPos below = pos.below();
        BlockState under = level.getBlockState(below);
        if (canFlood(level, below, under)) {
            flood(level, below, under, true, 1);
            return;
        }
        if (isLava(under) && (state.getValue(FLOW) != 0 || state.getValue(FALLING))) return;
        int next = state.getValue(FALLING) ? 1 : state.getValue(FLOW) + 1;
        if (next > REACH) return;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos beside = pos.relative(side);
            BlockState target = level.getBlockState(beside);
            if (canFlood(level, beside, target)) flood(level, beside, target, false, next);
        }
    }

    private static @Nullable BlockState fed(BlockState state, ServerLevel level, BlockPos pos) {
        boolean surface = state.getValue(SURFACE);
        boolean flooded = state.getValue(WATERLOGGED);
        if (isLava(level.getBlockState(pos.above()))) return state.getValue(FALLING) ? state : poured(pos, surface, true, flooded, 1);
        int nearest = REACH;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos beside = pos.relative(side);
            BlockState neighbor = level.getBlockState(beside);
            if (!isLava(neighbor)) continue;
            BlockState under = level.getBlockState(beside.below());
            if ((neighbor.getValue(FLOW) != 0 || neighbor.getValue(FALLING)) && (isLava(under) || canFlood(level, beside.below(), under))) continue;
            nearest = Math.min(nearest, neighbor.getValue(FALLING) ? 0 : neighbor.getValue(FLOW));
        }
        if (nearest >= REACH) return null;
        BlockState spread = poured(pos, surface, false, flooded, nearest + 1);
        return spread == state ? state : spread;
    }

    private static boolean canFlood(LevelReader level, BlockPos pos, BlockState state) {
        if (isLava(state) || state.is(Blocks.LAVA) || level.isOutsideBuildHeight(pos)) return false;
        if (state.isAir() || state.is(Blocks.WATER)) return true;
        if (state.getBlock() instanceof DoorBlock || state.is(BlockTags.SIGNS) || state.is(BlockTags.PORTALS)) return false;
        return !state.is(Blocks.LADDER) && !state.is(Blocks.SUGAR_CANE) && !state.is(Blocks.STRUCTURE_VOID) && !state.blocksMotion();
    }

    private static void flood(ServerLevel level, BlockPos pos, BlockState replaced, boolean falling, int flow) {
        if (!replaced.isAir() && !replaced.is(Blocks.WATER)) level.levelEvent(FIZZ_EVENT, pos, 0);
        level.setBlock(pos, poured(pos, !isLava(level.getBlockState(pos.above())), falling, isFlooded(level, pos), flow), UPDATE_ALL);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(Items.BUCKET) || !isSource(state) || !level.mayInteract(player, pos)) return super.useItemOn(stack, state, level, pos, player, hand, hit);
        ItemStack filled = this.pickupBlock(player, level, pos, state);
        level.playSound(player, pos, SoundEvents.BUCKET_FILL_LAVA, SoundSource.BLOCKS, 1.0F, 0.85F);
        player.awardStat(Stats.ITEM_USED.get(Items.BUCKET));
        player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, filled));
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public ItemStack pickupBlock(@Nullable Player player, LevelAccessor level, BlockPos pos, BlockState state) {
        if (!isSource(state)) return ItemStack.EMPTY;
        level.setBlock(pos, drained(state), UPDATE_ALL_IMMEDIATE);
        level.gameEvent(player, GameEvent.FLUID_PICKUP, pos);
        return new ItemStack(OWItems.CRUSTED_LAVA_BUCKET.get());
    }

    @Override
    public Optional<SoundEvent> getPickupSound() {
        return Optional.of(SoundEvents.BUCKET_FILL_LAVA);
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return new ItemStack(OWItems.CRUSTED_LAVA_BUCKET.get());
    }

    @Override
    public @Nullable PathType getBlockPathType(BlockState state, BlockGetter level, BlockPos pos, @Nullable Mob mob) {
        return PathType.LAVA;
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : Fluids.EMPTY.defaultFluidState();
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return isSource(state) && context.isHoldingItem(Items.BUCKET) ? box(0.0D, 0.0D, 0.0D, 16.0D, height(state), 16.0D) : Shapes.empty();
    }

    @Override
    protected VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return state.getValue(SURFACE) || state.getValue(FALLING) ? Shapes.empty() : Shapes.block();
    }

    @Override
    protected boolean skipRendering(BlockState state, BlockState adjacent, Direction side) {
        if (!adjacent.is(this)) return super.skipRendering(state, adjacent, side);
        return side.getAxis().isVertical() || (state.getValue(FALLING) ? adjacent.getValue(FALLING) : height(adjacent) >= Math.min(height(state), HEIGHTS[0]));
    }

    @Override
    public boolean canPlaceLiquid(@Nullable Player player, BlockGetter level, BlockPos pos, BlockState state, Fluid fluid) {
        return false;
    }

    @Override
    public boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluid) {
        return false;
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (entity.getRootVehicle() instanceof Submarine || entity instanceof ColossalSquidEntity) return;
        if (!touches(entity.getBoundingBox(), pos, state)) return;
        if (pos.equals(entity.blockPosition())) {
            entity.setDeltaMovement(entity.getDeltaMovement().multiply(DRAG, DRAG, DRAG).add(0.0D, state.getValue(WATERLOGGED) ? 0.0D : BUOYANCY, 0.0D));
            entity.resetFallDistance();
        }
        entity.lavaHurt();
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(SURFACE) || level.getBlockState(pos.above()).isSolid()) return;
        double x = pos.getX() + random.nextDouble();
        double y = pos.getY() + height(state) / 16.0D + 0.05D;
        double z = pos.getZ() + random.nextDouble();
        if (random.nextInt(POP_CHANCE) == 0) {
            level.addParticle(ParticleTypes.LAVA, x, y, z, 0.0D, 0.0D, 0.0D);
            level.playLocalSound(x, y, z, SoundEvents.LAVA_POP, SoundSource.BLOCKS, 0.2F + random.nextFloat() * 0.2F, 0.7F + random.nextFloat() * 0.15F, false);
        }
        if (random.nextInt(EMBER_CHANCE) == 0) level.addParticle(ParticleTypes.SMALL_FLAME, x, y, z, 0.0D, 0.02D + random.nextDouble() * 0.05D, 0.0D);
        if (random.nextInt(SOUND_CHANCE) == 0) level.playLocalSound(x, y, z, SoundEvents.LAVA_AMBIENT, SoundSource.BLOCKS, 0.3F + random.nextFloat() * 0.2F, 0.6F + random.nextFloat() * 0.15F, false);
    }
}
