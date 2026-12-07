package net.tiew.operationWild.mixin;

import net.minecraft.world.entity.Mob;
import net.tiew.operationWild.entity.misc.SlothMossFreeze;
import net.tiew.operationWild.entity.misc.SlothStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mob.class)
public abstract class SlothMossFreezeMobMixin {

    @Inject(method = "serverAiStep()V", at = @At("HEAD"), cancellable = true)
    private void ow$skipFrozenAi(CallbackInfo ci) {
        Mob self = (Mob) (Object) this;
        if (!SlothMossFreeze.isFrozen(self)) return;
        SlothMossFreeze.haltMob(self);
        ci.cancel();
    }

    @Inject(method = "tickHeadTurn(FF)F", at = @At("HEAD"), cancellable = true)
    private void ow$holdBodyControl(float yRot, float animStep, CallbackInfoReturnable<Float> cir) {
        if (SlothStatus.isOutOfTime((Mob) (Object) this)) cir.setReturnValue(animStep);
    }
}
