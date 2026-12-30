package net.tiew.operationWild.block.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;
import java.util.EnumMap;
import java.util.Map;

public class HideRugBlock extends HorizontalDirectionalBlock {
    public static final EnumProperty<BedPart> PART = BlockStateProperties.BED_PART;

    public static final VoxelShape TIGER_HEAD = Shapes.or(
            Block.box(0.0, 0.0, 10.0, 16.0, 1.0, 16.0),
            Block.box(3.0, 0.0, 8.0, 13.0, 10.0, 15.0),
            Block.box(5.5, 0.0, 5.0, 10.5, 6.0, 8.0));
    public static final VoxelShape LION_HEAD = Shapes.or(
            Block.box(0.0, 0.0, 13.0, 16.0, 1.0, 16.0),
            Block.box(1.0, 0.0, 12.0, 15.0, 12.0, 16.0),
            Block.box(4.0, 0.0, 6.0, 12.0, 9.0, 12.0),
            Block.box(5.5, 0.0, 1.0, 10.5, 6.0, 6.0));
    private static final VoxelShape BODY = Block.box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0);

    private final MapCodec<HideRugBlock> codec;
    private final Map<Direction, VoxelShape> headShapes = new EnumMap<>(Direction.class);

    public HideRugBlock(VoxelShape headShape, Properties properties) {
        super(properties);
        this.codec = simpleCodec(copied -> new HideRugBlock(headShape, copied));
        VoxelShape shape = headShape;
        for (Direction direction : new Direction[]{Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST}) {
            this.headShapes.put(direction, shape);
            shape = rotateClockwise(shape);
        }
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(PART, BedPart.HEAD));
    }

    private static VoxelShape rotateClockwise(VoxelShape shape) {
        VoxelShape[] rotated = {Shapes.empty()};
        shape.forAllBoxes((minX, minY, minZ, maxX, maxY, maxZ) ->
                rotated[0] = Shapes.or(rotated[0], Shapes.box(1.0 - maxZ, minY, minX, 1.0 - minZ, maxY, maxX)));
        return rotated[0];
    }

    private static Direction towardsOtherPart(BlockState state) {
        Direction facing = state.getValue(FACING);
        return state.getValue(PART) == BedPart.HEAD ? facing.getOpposite() : facing;
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return this.codec;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(PART) == BedPart.HEAD ? this.headShapes.get(state.getValue(FACING)) : BODY;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockState head = this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
        BlockPos bodyPos = context.getClickedPos().relative(towardsOtherPart(head));
        boolean bodyFits = level.getBlockState(bodyPos).canBeReplaced(context)
                && level.getWorldBorder().isWithinBounds(bodyPos)
                && !level.isEmptyBlock(bodyPos.below());
        return bodyFits ? head : null;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide) return;
        level.setBlock(pos.relative(towardsOtherPart(state)), state.setValue(PART, BedPart.FOOT), Block.UPDATE_ALL);
        level.blockUpdated(pos, Blocks.AIR);
        state.updateNeighbourShapes(level, pos, Block.UPDATE_ALL);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return !level.isEmptyBlock(pos.below());
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (direction == towardsOtherPart(state)) {
            boolean paired = neighborState.is(this)
                    && neighborState.getValue(PART) != state.getValue(PART)
                    && neighborState.getValue(FACING) == state.getValue(FACING);
            return paired ? state : Blocks.AIR.defaultBlockState();
        }
        if (direction == Direction.DOWN && !state.canSurvive(level, pos)) return Blocks.AIR.defaultBlockState();
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && player.isCreative() && state.getValue(PART) == BedPart.FOOT) {
            BlockPos headPos = pos.relative(towardsOtherPart(state));
            BlockState head = level.getBlockState(headPos);
            if (head.is(this) && head.getValue(PART) == BedPart.HEAD) {
                level.setBlock(headPos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
                level.levelEvent(player, 2001, headPos, Block.getId(head));
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 20;
    }

    @Override
    public int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return 60;
    }
}
