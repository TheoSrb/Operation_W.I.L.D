package net.tiew.operationWild.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;

public class TempleChannelBlock extends Block {

    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final int LIGHT = 11;

    public TempleChannelBlock(Properties properties) {
        super(properties);
        BlockState state = this.stateDefinition.any().setValue(LIT, false);
        for (Direction direction : Direction.Plane.HORIZONTAL) state = state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(direction), false);
        this.registerDefaultState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PipeBlock.NORTH, PipeBlock.EAST, PipeBlock.SOUTH, PipeBlock.WEST, LIT);
    }

    public BlockState joined(BlockGetter level, BlockPos pos) {
        BlockState state = this.defaultBlockState();
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            state = state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(direction), TempleEmbers.joins(level, pos, direction));
        }
        return state;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.joined(context.getLevel(), context.getClickedPos());
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return direction.getAxis().isHorizontal() ? state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(direction), TempleEmbers.joins(level, pos, direction)) : state;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        if (old.is(this) || state.getValue(LIT) || !(level instanceof ServerLevel server)) return;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos side = TempleEmbers.reach(level, pos, direction);
            if (side != null && level.getBlockState(side).getValue(LIT)) {
                TempleEmbers.light(server, pos);
                return;
            }
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(LIT)) TempleEmbers.flow(level, pos);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(LIT)) return;
        if (random.nextInt(4) == 0) level.addParticle(ParticleTypes.SMALL_FLAME, pos.getX() + 0.3 + random.nextDouble() * 0.4, pos.getY() + 1.0, pos.getZ() + 0.3 + random.nextDouble() * 0.4, 0.0, 0.01, 0.0);
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos end = TempleEmbers.reach(level, pos, direction);
            if (end == null || end.getY() >= pos.getY() - 1) continue;
            for (int i = 0; i < 3; i++) {
                level.addParticle(ParticleTypes.FALLING_LAVA, pos.getX() + 0.5 + direction.getStepX() * 0.6 + (random.nextDouble() - 0.5) * 0.3, pos.getY() + 0.8,
                        pos.getZ() + 0.5 + direction.getStepZ() * 0.6 + (random.nextDouble() - 0.5) * 0.3, 0.0, 0.0, 0.0);
            }
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.isCreative()) return InteractionResult.PASS;
        if (level instanceof ServerLevel server) {
            if (state.getValue(LIT)) TempleEmbers.smother(server, pos);
            else TempleEmbers.light(server, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
