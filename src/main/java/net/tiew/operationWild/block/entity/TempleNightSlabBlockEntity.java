package net.tiew.operationWild.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.tiew.operationWild.block.OWBlockEntities;
import net.tiew.operationWild.block.custom.TempleNight;
import net.tiew.operationWild.block.custom.TempleNightSlabBlock;

public class TempleNightSlabBlockEntity extends BlockEntity {

    private static final int CHECK_TICKS = 5;
    private static final double REACH = 5.2;

    public TempleNightSlabBlockEntity(BlockPos pos, BlockState state) {
        super(OWBlockEntities.TEMPLE_NIGHT_SLAB.get(), pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, TempleNightSlabBlockEntity slab) {
        if (level.getGameTime() % CHECK_TICKS != 0) return;
        Vec3 center = Vec3.atCenterOf(pos);
        boolean seen = level.players().stream().anyMatch(player -> !player.isSpectator() && TempleNight.carriesLight(player) && player.position().closerThan(center, REACH));
        if (seen == state.getValue(TempleNightSlabBlock.SEEN)) return;
        level.setBlock(pos, state.setValue(TempleNightSlabBlock.SEEN, seen), Block.UPDATE_ALL);
        if (seen) level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.4F, 0.6F);
    }
}
