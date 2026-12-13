package net.tiew.operationWild.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.tiew.operationWild.entity.platform.OWPlatformPhysics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityPlatformBlocksMixin {

    @Shadow
    protected abstract void onInsideBlock(BlockState state);

    @Inject(method = "getOnPos(F)Lnet/minecraft/core/BlockPos;", at = @At("HEAD"), cancellable = true)
    private void ow$onPosOnPlatform(float yOffset, CallbackInfoReturnable<BlockPos> cir) {
        BlockPos pos = OWPlatformPhysics.platformOnPos((Entity) (Object) this, yOffset);
        if (pos != null) cir.setReturnValue(pos);
    }

    @Inject(method = "getInBlockState", at = @At("HEAD"), cancellable = true)
    private void ow$inBlockStateOnPlatform(CallbackInfoReturnable<BlockState> cir) {
        BlockState state = OWPlatformPhysics.platformInBlockState((Entity) (Object) this);
        if (state != null) cir.setReturnValue(state);
    }

    @Inject(method = "checkInsideBlocks", at = @At("TAIL"))
    private void ow$insidePlatformBlocks(CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        OWPlatformPhysics.forEachPlatformCellInside(self, (pos, state) -> {
            state.entityInside(self.level(), pos, self);
            this.onInsideBlock(state);
        });
    }
}
