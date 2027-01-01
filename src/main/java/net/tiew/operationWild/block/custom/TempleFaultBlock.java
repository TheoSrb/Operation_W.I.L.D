package net.tiew.operationWild.block.custom;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class TempleFaultBlock extends Block {

    private static final int REACH = 9;

    public TempleFaultBlock(Properties properties) {
        super(properties);
    }

    static List<BlockPos> find(ServerLevel level, BlockPos center) {
        List<BlockPos> wall = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-REACH, -REACH, -REACH), center.offset(REACH, REACH, REACH))) {
            if (level.getBlockState(pos).getBlock() instanceof TempleFaultBlock) wall.add(pos.immutable());
        }
        return wall;
    }

    static void giveWay(ServerLevel level, List<BlockPos> wall) {
        for (BlockPos pos : wall) {
            BlockState state = level.getBlockState(pos);
            if (!(state.getBlock() instanceof TempleFaultBlock)) continue;
            BlockState left = level.getFluidState(pos.below()).isEmpty() ? Blocks.AIR.defaultBlockState() : Blocks.WATER.defaultBlockState();
            level.setBlock(pos, left, Block.UPDATE_ALL);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state), pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 24, 0.4, 0.4, 0.4, 0.15);
        }
        if (!wall.isEmpty()) level.playSound(null, wall.getFirst(), SoundEvents.DECORATED_POT_SHATTER, SoundSource.BLOCKS, 2.4F, 0.4F);
    }
}
