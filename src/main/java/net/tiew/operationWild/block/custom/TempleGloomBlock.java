package net.tiew.operationWild.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class TempleGloomBlock extends Block {

    public static final IntegerProperty DENSITY = IntegerProperty.create("density", 0, 3);

    public TempleGloomBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(DENSITY, 3));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(DENSITY);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1.0F;
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    protected boolean skipRendering(BlockState state, BlockState near, Direction side) {
        return near.is(this) && near.getValue(DENSITY) >= state.getValue(DENSITY) && (side.getAxis() == Direction.Axis.Y || near.getValue(DENSITY).equals(state.getValue(DENSITY)));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(DENSITY) > 0 || random.nextInt(3) != 0) return;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (!level.getBlockState(pos.relative(side)).isAir()) continue;
            level.addParticle(ParticleTypes.LARGE_SMOKE, pos.getX() + 0.5 + side.getStepX() * 0.6, pos.getY() + random.nextDouble() * 0.6, pos.getZ() + random.nextDouble(), side.getStepX() * 0.02, -0.03, side.getStepZ() * 0.02);
        }
    }
}
