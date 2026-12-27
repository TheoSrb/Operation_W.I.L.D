package net.tiew.operationWild.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.tiew.operationWild.block.OWBlockEntities;
import net.tiew.operationWild.block.custom.OilDepositBlock;
import net.tiew.operationWild.particle.OWParticles;

public class OilVentBlockEntity extends BlockEntity {
    private static final double REACH = 56.0D;

    public OilVentBlockEntity(BlockPos pos, BlockState state) {
        super(OWBlockEntities.OIL_VENT.get(), pos, state);
    }

    public static void smoke(Level level, BlockPos pos, BlockState state) {
        int reserve = state.hasProperty(OilDepositBlock.RESERVE) ? state.getValue(OilDepositBlock.RESERVE) : OilDepositBlock.MAX_RESERVE;
        if ((level.getGameTime() + pos.hashCode()) % (6 - reserve) != 0) return;
        if (level.getNearestPlayer(pos.getX(), pos.getY(), pos.getZ(), REACH, null) == null || level.getBlockState(pos.above()).isSolid()) return;
        RandomSource random = level.random;
        double spread = 0.12D * reserve;
        level.addAlwaysVisibleParticle(OWParticles.OIL_SMOKE.get(), true, pos.getX() + 0.5D + (random.nextDouble() - 0.5D) * spread, pos.getY() + 1.1D, pos.getZ() + 0.5D + (random.nextDouble() - 0.5D) * spread,
                0.0D, 0.03D + 0.022D * reserve + random.nextDouble() * 0.015D, 0.0D);
    }
}
