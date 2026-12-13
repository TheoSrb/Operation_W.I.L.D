package net.tiew.operationWild.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.tiew.operationWild.effect.OWStun;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LivingEntity.class)
public abstract class StunImmobileMixin {

    @Shadow
    protected abstract boolean isImmobile();

    @Redirect(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isImmobile()Z"))
    private boolean ow$freezeWhenStunned(LivingEntity self) {
        return this.isImmobile() || (!(self instanceof Player) && (OWStun.isStunned(self) || net.tiew.operationWild.effect.OWTrance.isEntranced(self)));
    }
}
