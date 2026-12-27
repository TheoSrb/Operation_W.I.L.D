package net.tiew.operationWild.mixin;

import net.tiew.operationWild.entity.client.render.OWShaderCompat;
import net.tiew.operationWild.event.OWFogEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.irisshaders.iris.uniforms.CommonUniforms", remap = false)
public class ShaderEyeInWaterMixin {
    private static final int IN_AIR = 0;
    private static final int IN_LAVA = 2;
    private static final int IN_VANILLA_FOG = 3;

    @Inject(method = "isEyeInWater", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void ow$keepEmbersRed(CallbackInfoReturnable<Integer> cir) {
        if (OWFogEvents.isInAbyssalLava()) cir.setReturnValue(IN_LAVA);
        else if (OWFogEvents.isInIncandescentWater()) cir.setReturnValue(OWShaderCompat.isPackNamed("eclipse") ? IN_VANILLA_FOG : IN_AIR);
    }
}
