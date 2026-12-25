package net.tiew.operationWild.mixin;

import net.minecraft.world.entity.Entity;
import net.tiew.operationWild.client.SubmarineSonar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class SonarEchoMixin {

    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void ow$renderDistantEcho(double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
        if (SubmarineSonar.isRevealed((Entity) (Object) this)) cir.setReturnValue(true);
    }

    @Inject(method = "getTeamColor", at = @At("HEAD"), cancellable = true)
    private void ow$echoColor(CallbackInfoReturnable<Integer> cir) {
        Entity entity = (Entity) (Object) this;
        if (entity.level().isClientSide && SubmarineSonar.isRevealed(entity)) cir.setReturnValue(SubmarineSonar.getEchoColor());
    }
}
