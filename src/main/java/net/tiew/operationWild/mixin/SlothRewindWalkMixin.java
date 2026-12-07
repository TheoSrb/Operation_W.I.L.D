package net.tiew.operationWild.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.tiew.operationWild.entity.misc.SlothStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class SlothRewindWalkMixin {

    @Inject(method = "tickHeadTurn(FF)F", at = @At("HEAD"), cancellable = true)
    private void ow$freezeBodyTurn(float yRot, float animStep, CallbackInfoReturnable<Float> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (SlothStatus.isOutOfTime(self) && !(self instanceof net.minecraft.world.entity.player.Player)) cir.setReturnValue(animStep);
    }

    @Inject(method = "updateWalkAnimation(F)V", at = @At("HEAD"), cancellable = true)
    private void ow$freezeWalk(float partialTick, CallbackInfo ci) {
        if (SlothStatus.isFrozenOnClient((LivingEntity) (Object) this)) ci.cancel();
    }

    @Inject(method = "updateWalkAnimation(F)V", at = @At("TAIL"))
    private void ow$walkBackwards(float partialTick, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!self.level().isClientSide() || !SlothStatus.isActive(self, SlothStatus.REWIND)) return;
        ((WalkAnimationStateAccessor) self.walkAnimation).ow$setPosition(self.walkAnimation.position() - 2.0F * self.walkAnimation.speed());
    }
}
