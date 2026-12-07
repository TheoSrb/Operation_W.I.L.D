package net.tiew.operationWild.mixin;

import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.tiew.operationWild.entity.misc.SlothStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public abstract class SlothMossFreezeRendererMixin {

    @Inject(method = "getBob(Lnet/minecraft/world/entity/LivingEntity;F)F", at = @At("HEAD"), cancellable = true)
    private void ow$freezeBob(LivingEntity entity, float partialTick, CallbackInfoReturnable<Float> cir) {
        if (SlothStatus.isRenderingFrozen()) cir.setReturnValue(SlothStatus.frozenBob(entity));
    }
}
