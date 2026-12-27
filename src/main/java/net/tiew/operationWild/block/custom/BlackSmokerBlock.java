package net.tiew.operationWild.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.tiew.operationWild.block.OWBlockEntities;
import net.tiew.operationWild.block.entity.OilVentBlockEntity;
import org.jetbrains.annotations.Nullable;

public class BlackSmokerBlock extends Block implements EntityBlock {
    public BlackSmokerBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (level.getBlockState(pos.above()).isSolid()) return;
        OilDepositBlock.smokeColumn(level, pos, random);
        if (random.nextInt(3) == 0) {
            level.addParticle(ParticleTypes.SMALL_FLAME, pos.getX() + 0.3D + random.nextDouble() * 0.4D, pos.getY() + 1.05D, pos.getZ() + 0.3D + random.nextDouble() * 0.4D,
                    0.0D, 0.05D + random.nextDouble() * 0.05D, 0.0D);
        }
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new OilVentBlockEntity(pos, state);
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (!level.isClientSide || type != OWBlockEntities.OIL_VENT.get()) return null;
        return (tickLevel, pos, tickState, vent) -> OilVentBlockEntity.smoke(tickLevel, pos, tickState);
    }
}
