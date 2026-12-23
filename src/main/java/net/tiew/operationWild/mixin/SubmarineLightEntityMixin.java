package net.tiew.operationWild.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import net.tiew.operationWild.entity.client.render.submarine.SubmarineLightRenderer;
import net.tiew.operationWild.entity.misc.Submarine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EntityRenderer.class)
public abstract class SubmarineLightEntityMixin {

    @ModifyReturnValue(method = "getPackedLightCoords", at = @At("RETURN"))
    private int ow$submarineLight(int original, Entity entity, float partialTick) {
        return SubmarineLightRenderer.brighten(original, entity.getLightProbePosition(partialTick), !(entity instanceof Submarine));
    }
}
