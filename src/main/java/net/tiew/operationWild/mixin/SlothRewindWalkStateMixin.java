package net.tiew.operationWild.mixin;

import net.minecraft.world.entity.WalkAnimationState;
import net.tiew.operationWild.entity.misc.SlothStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WalkAnimationState.class)
public class SlothRewindWalkStateMixin {

    @Shadow
    private float speed;

    @Shadow
    private float position;

    @Inject(method = "position(F)F", at = @At("HEAD"), cancellable = true)
    private void ow$interpolateBackwards(float partialTick, CallbackInfoReturnable<Float> cir) {
        if (SlothStatus.isRenderingFrozen()) cir.setReturnValue(this.position);
        else if (SlothStatus.isRenderingRewind()) cir.setReturnValue(this.position + this.speed * (1.0F - partialTick));
    }
}
