package net.tiew.operationWild.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.block.OWBlockEntities;
import net.tiew.operationWild.block.custom.TempleGates;
import net.tiew.operationWild.block.custom.TempleHearthBlock;

public class TempleHearthBlockEntity extends BlockEntity {

    private static final int CHECK_TICKS = 3;
    private static final double REACH = 7.0;

    public TempleHearthBlockEntity(BlockPos pos, BlockState state) {
        super(OWBlockEntities.TEMPLE_HEARTH.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, TempleHearthBlockEntity hearth) {
        if (!(level instanceof ServerLevel server) || level.getGameTime() % CHECK_TICKS != 0 || TempleHearthBlock.isLit(level, pos)) return;
        if (server.players().stream().anyMatch(player -> TempleGates.plays(player) && player.position().closerThan(Vec3.atCenterOf(pos), REACH))) TempleHearthBlock.kindle(server, pos);
    }
}
