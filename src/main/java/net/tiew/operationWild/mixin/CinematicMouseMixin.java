package net.tiew.operationWild.mixin;

import net.minecraft.client.MouseHandler;
import net.tiew.operationWild.client.cinematic.OWCinematicPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public abstract class CinematicMouseMixin {

    @Inject(method = "turnPlayer", at = @At("HEAD"), cancellable = true)
    private void ow$holdLook(double movementTime, CallbackInfo ci) {
        if (OWCinematicPlayer.isLocked()) ci.cancel();
    }
}
