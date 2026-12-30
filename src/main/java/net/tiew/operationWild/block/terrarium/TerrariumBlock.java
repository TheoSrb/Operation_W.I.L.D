package net.tiew.operationWild.block.terrarium;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.jetbrains.annotations.Nullable;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public class TerrariumBlock extends BaseEntityBlock {

    public static final MapCodec<TerrariumBlock> CODEC = simpleCodec(TerrariumBlock::new);
    public static final BooleanProperty FLOOR = BooleanProperty.create("floor");

    private static final Map<BlockState, VoxelShape> COLLISIONS = new ConcurrentHashMap<>();

    public TerrariumBlock(Properties properties) {
        super(properties);
        BlockState state = this.stateDefinition.any().setValue(FLOOR, false);
        for (Direction direction : Direction.values()) state = state.setValue(property(direction), false);
        this.registerDefaultState(state);
    }

    public static BooleanProperty property(Direction direction) {
        return switch (direction) {
            case NORTH -> BlockStateProperties.NORTH;
            case SOUTH -> BlockStateProperties.SOUTH;
            case EAST -> BlockStateProperties.EAST;
            case WEST -> BlockStateProperties.WEST;
            case UP -> BlockStateProperties.UP;
            case DOWN -> BlockStateProperties.DOWN;
        };
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FLOOR);
        for (Direction direction : Direction.values()) builder.add(property(direction));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TerrariumBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return COLLISIONS.computeIfAbsent(state, TerrariumBlock::buildCollision);
    }

    private static VoxelShape buildCollision(BlockState state) {
        VoxelShape shape = Shapes.empty();
        if (!state.getValue(property(Direction.DOWN))) {
            double height = state.getValue(FLOOR) ? TerrariumBox.SUBSTRATE_TOP * 16 : TerrariumBox.BASE * 16;
            shape = Shapes.or(shape, Block.box(0, 0, 0, 16, height, 16));
        }
        if (!state.getValue(property(Direction.UP))) shape = Shapes.or(shape, Block.box(0, 15, 0, 16, 16, 16));
        if (!state.getValue(property(Direction.NORTH))) shape = Shapes.or(shape, Block.box(0, 0, 0, 16, 16, 1));
        if (!state.getValue(property(Direction.SOUTH))) shape = Shapes.or(shape, Block.box(0, 0, 15, 16, 16, 16));
        if (!state.getValue(property(Direction.WEST))) shape = Shapes.or(shape, Block.box(0, 0, 0, 1, 16, 16));
        if (!state.getValue(property(Direction.EAST))) shape = Shapes.or(shape, Block.box(15, 0, 0, 16, 16, 16));
        return shape;
    }

    @Override
    protected VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return Shapes.empty();
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1.0f;
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide() && !oldState.is(this)) level.scheduleTick(pos, this, 1);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide() || !(placer instanceof Player player)) return;
        TerrariumAssembly.rebuild(level, pos);
        TerrariumInteractions.restoreSubstrate(level, pos, player);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof TerrariumBlockEntity cell) {
            ItemStack soil = cell.takeSubstrate();
            if (!soil.isEmpty() && !player.hasInfiniteMaterials() && !player.getInventory().add(soil)) popResource(level, pos, soil);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        boolean removed = !newState.is(this);
        if (removed && level.getBlockEntity(pos) instanceof TerrariumBlockEntity cell) cell.dropContents();
        super.onRemove(state, level, pos, newState, movedByPiston);
        if (!removed || level.isClientSide()) return;
        for (Direction direction : Direction.values()) {
            BlockPos next = pos.relative(direction);
            if (level.getBlockState(next).is(this)) level.scheduleTick(next, this, 1);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        TerrariumAssembly.rebuild(level, pos);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.isEmpty()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (Block.byItem(stack.getItem()) instanceof TerrariumBlock) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        if (!player.mayBuild()) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide()) return ItemInteractionResult.SUCCESS;
        TerrariumInteractions.useItem((ServerLevel) level, pos, player, stack, hit);
        return ItemInteractionResult.CONSUME;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.mayBuild()) return InteractionResult.PASS;
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        TerrariumInteractions.useHand((ServerLevel) level, pos, player, hit);
        return InteractionResult.CONSUME;
    }
}
