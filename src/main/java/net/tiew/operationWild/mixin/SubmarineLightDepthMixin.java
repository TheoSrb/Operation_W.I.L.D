package net.tiew.operationWild.mixin;

import net.minecraft.client.renderer.LevelRenderer;
import net.tiew.operationWild.entity.client.render.submarine.SubmarineLightRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = LevelRenderer.class, priority = 1500)
public abstract class SubmarineLightDepthMixin {

    @Inject(method = "renderLevel", require = 0, at = @At(value = "CONSTANT", args = "stringValue=translucent"))
    private void ow$captureOpaqueDepth(CallbackInfo ci) {
        SubmarineLightRenderer.captureOpaqueDepth();
    }
}
