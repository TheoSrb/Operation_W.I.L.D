package net.tiew.operationWild.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LevelRenderer;
import net.tiew.operationWild.event.OWFogEvents;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LevelRenderer.class)
public class AbyssSkyMixin {

    @WrapOperation(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;renderSky(Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;FLnet/minecraft/client/Camera;ZLjava/lang/Runnable;)V"))
    private void ow$hideSkyFromAbyss(LevelRenderer renderer, Matrix4f view, Matrix4f projection, float partialTick, Camera camera, boolean foggy, Runnable fogSetup, Operation<Void> original) {
        if (OWFogEvents.isInAbyssWater()) fogSetup.run();
        else original.call(renderer, view, projection, partialTick, camera, foggy, fogSetup);
    }
}
