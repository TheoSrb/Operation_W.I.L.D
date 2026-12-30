package net.tiew.operationWild.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.util.Mth;
import net.tiew.operationWild.event.OWFogEvents;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LightTexture.class)
public abstract class GlacialBlockLightMixin {

    @WrapOperation(method = "updateLightTexture(F)V", require = 0,
            at = @At(value = "INVOKE", target = "Lorg/joml/Vector3f;set(FFF)Lorg/joml/Vector3f;", ordinal = 0))
    private Vector3f ow$coolBlockLight(Vector3f color, float red, float green, float blue, Operation<Vector3f> original) {
        float cold = OWFogEvents.glacialCold();
        if (cold <= 0.0F) return original.call(color, red, green, blue);
        return original.call(color, Mth.lerp(cold, red, green * 0.86F), Mth.lerp(cold, green, Mth.lerp(0.55F, green, red)), Mth.lerp(cold, blue, red));
    }
}
