package net.tiew.operationWild.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.tiew.operationWild.client.OWSpeciesPassivesClient;
import net.tiew.operationWild.client.SubmarineSonar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class SonarGlowMixin {

    @Inject(method = "shouldEntityAppearGlowing(Lnet/minecraft/world/entity/Entity;)Z", at = @At("HEAD"), cancellable = true)
    private void ow$sonarGlow(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (OWSpeciesPassivesClient.isSonarRevealed(entity) || SubmarineSonar.isRevealed(entity)) cir.setReturnValue(true);
    }
}
