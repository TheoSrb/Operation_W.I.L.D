package net.tiew.operationWild.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelWriter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SeagrassBlock;
import net.minecraft.world.level.block.TallSeagrassBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.BlockGetter;

import java.util.function.Supplier;

public class OWAlgaeBlock extends SeagrassBlock {
    private final Supplier<? extends Block> tall;

    public OWAlgaeBlock(Supplier<? extends Block> tall, Properties properties) {
        super(properties);
        this.tall = tall;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Vec3 offset = state.getOffset(level, pos);
        return super.getShape(state, level, pos, context).move(offset.x, offset.y, offset.z);
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        if (level.getBlockState(pos.above()).is(Blocks.WATER)) placeTall(level, pos, this.tall.get());
    }

    public static void placeTall(LevelWriter level, BlockPos pos, Block tall) {
        BlockState lower = tall.defaultBlockState();
        level.setBlock(pos, lower, 2);
        level.setBlock(pos.above(), lower.setValue(TallSeagrassBlock.HALF, DoubleBlockHalf.UPPER), 2);
    }
}
