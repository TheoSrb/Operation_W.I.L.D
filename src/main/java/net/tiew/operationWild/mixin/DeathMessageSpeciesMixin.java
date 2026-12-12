package net.tiew.operationWild.mixin;

import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.tiew.operationWild.entity.misc.OWDeathMessages;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DamageSource.class)
public abstract class DeathMessageSpeciesMixin {

    @Inject(method = "getLocalizedDeathMessage", at = @At("HEAD"), cancellable = true)
    private void ow$speciesDeathMessage(LivingEntity killed, CallbackInfoReturnable<Component> cir) {
        Component message = OWDeathMessages.forKill((DamageSource) (Object) this, killed);
        if (message != null) cir.setReturnValue(message);
    }
}
