package net.tiew.operationWild.mixin;

import net.minecraft.world.entity.Entity;
import net.tiew.operationWild.entity.platform.OWPlatformPhysics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityPlatformPushMixin {

    @Inject(method = "push(Lnet/minecraft/world/entity/Entity;)V", at = @At("HEAD"), cancellable = true)
    private void ow$noPushOnPlatform(Entity other, CallbackInfo ci) {
        if (OWPlatformPhysics.ignoresPush((Entity) (Object) this, other)) ci.cancel();
    }
}
