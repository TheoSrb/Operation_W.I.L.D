package net.tiew.operationWild.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.tiew.operationWild.entity.client.render.submarine.SubmarineLightRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockEntityRenderDispatcher.class)
public abstract class SubmarineLightBlockEntityMixin {

    @ModifyExpressionValue(method = "setupAndRender", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/LevelRenderer;getLightColor(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;)I"))
    private static int ow$submarineLight(int original, @Local(argsOnly = true) BlockEntity blockEntity) {
        return SubmarineLightRenderer.brighten(original, blockEntity.getBlockPos().getCenter(), true);
    }
}
