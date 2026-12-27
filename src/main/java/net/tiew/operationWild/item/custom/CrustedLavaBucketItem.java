package net.tiew.operationWild.item.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.SolidBucketItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.tiew.operationWild.block.OWBlocks;
import net.tiew.operationWild.block.custom.AbyssalLavaBlock;
import org.jetbrains.annotations.Nullable;

public class CrustedLavaBucketItem extends SolidBucketItem {
    public CrustedLavaBucketItem(Properties properties) {
        super(OWBlocks.ABYSSAL_LAVA.get(), SoundEvents.BUCKET_EMPTY_LAVA, properties);
    }

    @Override
    public boolean emptyContents(@Nullable Player player, Level level, BlockPos pos, @Nullable BlockHitResult result) {
        BlockState target = level.getBlockState(pos);
        if (!level.isInWorldBounds(pos) || !target.isAir() && !target.is(Blocks.WATER)) return false;
        if (!level.isClientSide) level.setBlock(pos, AbyssalLavaBlock.source(level, pos), 3);
        level.gameEvent(player, GameEvent.FLUID_PLACE, pos);
        level.playSound(player, pos, SoundEvents.BUCKET_EMPTY_LAVA, SoundSource.BLOCKS, 1.0F, 0.85F);
        return true;
    }
}
