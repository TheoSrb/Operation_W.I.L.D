package net.tiew.operationWild.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.tiew.operationWild.block.custom.OilDepositBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelChunk.class)
public class LevelChunkOilMixin {

    @Inject(method = "promotePendingBlockEntity", at = @At("HEAD"), cancellable = true)
    private void ow$skipPlainOil(BlockPos pos, CompoundTag tag, CallbackInfoReturnable<BlockEntity> cir) {
        BlockState state = ((LevelChunk) (Object) this).getBlockState(pos);
        if (state.getBlock() instanceof OilDepositBlock && !state.getValue(OilDepositBlock.VENT)) cir.setReturnValue(null);
    }
}
