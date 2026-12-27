package net.tiew.operationWild.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public abstract class AbyssMistBlock extends Block implements LiquidBlockContainer {
    public static final int TILES = 4;
    public static final double SURFACE_HEIGHT = 0.75D;
    public static final BooleanProperty SURFACE = BooleanProperty.create("surface");
    public static final IntegerProperty TILE_X = IntegerProperty.create("tile_x", 0, TILES - 1);
    public static final IntegerProperty TILE_Z = IntegerProperty.create("tile_z", 0, TILES - 1);

    protected AbyssMistBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(SURFACE, true).setValue(TILE_X, 0).setValue(TILE_Z, 0));
    }

    protected abstract ParticleOptions wisp();

    protected abstract int wispChance();

    public BlockState at(BlockPos pos, boolean surface) {
        return this.defaultBlockState().setValue(SURFACE, surface)
                .setValue(TILE_X, Math.floorMod(pos.getX(), TILES)).setValue(TILE_Z, Math.floorMod(pos.getZ(), TILES));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SURFACE, TILE_X, TILE_Z);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        FluidState fluid = context.getLevel().getFluidState(pos);
        if (!fluid.is(Fluids.WATER) || !fluid.isSource()) return null;
        return at(pos, !context.getLevel().getBlockState(pos.above()).is(this));
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        return direction == Direction.UP ? state.setValue(SURFACE, !neighbor.is(this)) : state;
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return Fluids.WATER.getSource(false);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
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
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(SURFACE) || random.nextInt(wispChance()) != 0) return;
        level.addParticle(wisp(), pos.getX() + random.nextDouble(), pos.getY() + 0.7D + random.nextDouble() * 0.35D, pos.getZ() + random.nextDouble(),
                (random.nextDouble() - 0.5D) * 0.02D, 0.002D + random.nextDouble() * 0.005D, (random.nextDouble() - 0.5D) * 0.02D);
    }
}
