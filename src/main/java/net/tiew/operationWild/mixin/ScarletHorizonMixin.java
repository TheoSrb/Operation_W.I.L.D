package net.tiew.operationWild.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.LevelHeightAccessor;
import net.tiew.operationWild.event.OWFogEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientLevel.ClientLevelData.class)
public class ScarletHorizonMixin {

    @Inject(method = "getHorizonHeight", at = @At("RETURN"), cancellable = true)
    private void ow$hideVoidUnderScarletWater(LevelHeightAccessor level, CallbackInfoReturnable<Double> cir) {
        if (OWFogEvents.isInScarletWater() || OWFogEvents.isInGlacialWater()) cir.setReturnValue(-10000.0D);
    }
}
