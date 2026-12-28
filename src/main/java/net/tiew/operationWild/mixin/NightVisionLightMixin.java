package net.tiew.operationWild.mixin;

import net.minecraft.client.renderer.LightTexture;
import net.tiew.operationWild.client.NightVisionClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(LightTexture.class)
public abstract class NightVisionLightMixin {

    @ModifyArg(method = "updateLightTexture(F)V", index = 2, require = 0,
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/NativeImage;setPixelRGBA(III)V"))
    private int ow$amplifyLight(int color) {
        return NightVisionClient.amplify(color);
    }
}
