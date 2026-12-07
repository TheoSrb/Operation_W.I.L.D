package net.tiew.operationWild.mixin;

import net.minecraft.world.entity.AnimationState;
import net.tiew.operationWild.entity.misc.SlothStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnimationState.class)
public class SlothRewindAnimationMixin {

    @Shadow
    private long accumulatedTime;

    @ModifyVariable(method = "updateTime(FF)V", at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private float ow$playBackwards(float speed) {
        if (SlothStatus.isRenderingFrozen()) return 0.0F;
        return SlothStatus.isRenderingRewind() ? -speed : speed;
    }

    @Inject(method = "start(I)V", at = @At("HEAD"), cancellable = true)
    private void ow$holdStart(int tick, CallbackInfo ci) {
        if (SlothStatus.isTickingFrozen()) ci.cancel();
    }

    @Inject(method = "startIfStopped(I)V", at = @At("HEAD"), cancellable = true)
    private void ow$holdStartIfStopped(int tick, CallbackInfo ci) {
        if (SlothStatus.isTickingFrozen()) ci.cancel();
    }

    @Inject(method = "stop()V", at = @At("HEAD"), cancellable = true)
    private void ow$holdStop(CallbackInfo ci) {
        if (SlothStatus.isTickingFrozen()) ci.cancel();
    }

    @Inject(method = "updateTime(FF)V", at = @At("TAIL"))
    private void ow$clampRewind(float ageInTicks, float speed, CallbackInfo ci) {
        if (this.accumulatedTime < 0L) this.accumulatedTime = 0L;
    }
}
