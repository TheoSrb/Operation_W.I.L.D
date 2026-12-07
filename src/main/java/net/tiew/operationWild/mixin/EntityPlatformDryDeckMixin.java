package net.tiew.operationWild.mixin;

import net.minecraft.world.entity.Entity;
import net.tiew.operationWild.entity.platform.OWPlatformPhysics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityPlatformDryDeckMixin {

    @Inject(method = "updateFluidHeightAndDoFluidPushing()V", at = @At("HEAD"), cancellable = true)
    private void ow$keepDeckDry(CallbackInfo ci) {
        if (OWPlatformPhysics.standsOnDryDeck((Entity) (Object) this)) ci.cancel();
    }
}
