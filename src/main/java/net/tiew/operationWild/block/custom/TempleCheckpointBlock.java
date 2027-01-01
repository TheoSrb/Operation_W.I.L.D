package net.tiew.operationWild.block.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class TempleCheckpointBlock extends Block {

    public TempleCheckpointBlock(Properties properties) {
        super(properties);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (entity instanceof ServerPlayer player && TempleGates.plays(player) && TempleRevival.remember(player, pos)) TempleWelcome.enter(player, pos);
        super.stepOn(level, pos, state, entity);
    }
}
